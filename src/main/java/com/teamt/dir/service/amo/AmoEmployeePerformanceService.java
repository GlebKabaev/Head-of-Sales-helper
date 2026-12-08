package com.teamt.dir.service.amo;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.SalesPipelinesMetricsDto;
import com.teamt.dir.dto.amocrm.AmoWinLosePipelineStatusDto;
import com.teamt.dir.dto.amocrm.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AmoEmployeePerformanceService {

    private final AmoApiService amoApiService;
    private final AmoSalesPipelinesMetricsService amoSalesPipelinesMetricsService;

    private final Clock clock = Clock.systemUTC();

    public List<EmployeePerformanceDto> build(
            String baseUrl,
            String key,
            LocalDate startDate,
            LocalDate endDate,
            Map<Long, BigDecimal> targetsByUserId,
            List<AmoWinLosePipelineStatusDto> winLosePipelineStatusDtoList
    ) {
        long from = toEpochSecondStartUtc(startDate);
        long to = toEpochSecondEndUtc(endDate);

        List<UserDto> users = amoApiService.getAllUsersById(baseUrl, key, targetsByUserId.keySet().toArray(new Long[0]));
        List<Long> userIds = users.stream().map(UserDto::getId).filter(Objects::nonNull).toList();

        // bulk fetch
        List<LeadDto> leadsCreated = amoApiService.getLeadsCreatedAtBetween(baseUrl, key, from, to);
        List<LeadDto> leadsUpdated = amoApiService.getLeadsUpdatedAtBetween(baseUrl, key, from, to);//.stream().filter(x -> x.getClosedAt() == null || x.getUpdatedAt() <= x.getClosedAt()).toList();

        // ✅ метрики по воронкам (и revenue по каждой)
        Map<Long, List<SalesPipelinesMetricsDto>> pipelinesMetricsByUserId =
                amoSalesPipelinesMetricsService.build(baseUrl, key, leadsCreated, leadsUpdated, userIds, winLosePipelineStatusDtoList);

        List<TaskDto> tasksUpdated = amoApiService.getTasksUpdatedAtBetween(baseUrl, key, from, to);
        List<TaskDto> openTasks = amoApiService.getOpenTasks(baseUrl, key);

        // ✅ мапа id -> name для типов задач (для everyTaskCount)
        Map<Integer, String> taskTypeNamesById = extractTaskTypeNamesById(
                amoApiService.getTaskTypes(baseUrl, key)
        );

        List<ContactDto> contactsCreated = amoApiService.getContactsCreatedAtBetween(baseUrl, key, from, to);
        List<CompanyDto> companiesCreated = amoApiService.getCompaniesCreatedAtBetween(baseUrl, key, from, to);

        // groupings
        Map<Long, List<LeadDto>> leadsCreatedByResponsible = leadsCreated.stream()
                .filter(l -> !Boolean.TRUE.equals(l.getIsDeleted()))
                .filter(l -> l.getResponsibleUserId() != null)
                .collect(Collectors.groupingBy(LeadDto::getResponsibleUserId));

        Map<Long, List<LeadDto>> leadsUpdatedByResponsible = leadsUpdated.stream()
                .filter(l -> !Boolean.TRUE.equals(l.getIsDeleted()))
                .filter(l -> l.getResponsibleUserId() != null)
                .collect(Collectors.groupingBy(LeadDto::getResponsibleUserId));

        Map<Long, List<TaskDto>> tasksUpdatedByResponsible = tasksUpdated.stream()
                .filter(t -> t.getResponsibleUserId() != null)
                .collect(Collectors.groupingBy(TaskDto::getResponsibleUserId));

        Map<Long, List<TaskDto>> openTasksByResponsible = openTasks.stream()
                .filter(t -> t.getResponsibleUserId() != null)
                .collect(Collectors.groupingBy(TaskDto::getResponsibleUserId));

        Map<Long, List<ContactDto>> contactsByResponsible = contactsCreated.stream()
                .filter(c -> !Boolean.TRUE.equals(c.getIsDeleted()))
                .filter(c -> c.getResponsibleUserId() != null)
                .collect(Collectors.groupingBy(ContactDto::getResponsibleUserId));

        Map<Long, List<CompanyDto>> companiesByResponsible = companiesCreated.stream()
                .filter(c -> !Boolean.TRUE.equals(c.getIsDeleted()))
                .filter(c -> c.getResponsibleUserId() != null)
                .collect(Collectors.groupingBy(CompanyDto::getResponsibleUserId));

        Map<Long, List<TaskDto>> tasksOnLeads = tasksUpdated.stream()
                .filter(t -> "leads".equalsIgnoreCase(t.getEntityType()))
                .filter(t -> t.getEntityId() != null)
                .collect(Collectors.groupingBy(TaskDto::getEntityId));

        long now = Instant.now(clock).getEpochSecond();

        List<EmployeePerformanceDto> result = new ArrayList<>();

        for (UserDto u : users) {
            Long userId = u.getId();
            if (userId == null) continue;

            List<LeadDto> createdResponsible = leadsCreatedByResponsible.getOrDefault(userId, List.of());
            List<LeadDto> updatedResponsible = leadsUpdatedByResponsible.getOrDefault(userId, List.of());

            List<TaskDto> updatedTasksUser = tasksUpdatedByResponsible.getOrDefault(userId, List.of());
            List<TaskDto> openTasksUser = openTasksByResponsible.getOrDefault(userId, List.of());

            List<SalesPipelinesMetricsDto> salesPipelinesMetrics =
                    pipelinesMetricsByUserId.getOrDefault(userId, List.of());

            // ✅ totalRevenue = сумма revenue по воронкам
            BigDecimal totalRevenue = salesPipelinesMetrics.stream()
                    .map(SalesPipelinesMetricsDto::getPipelineRevenue)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal targetRevenue = targetsByUserId.getOrDefault(userId, BigDecimal.ZERO);

            double quotaAchievementPercentage = targetRevenue.compareTo(BigDecimal.ZERO) > 0
                    ? totalRevenue.divide(targetRevenue, new MathContext(10, RoundingMode.HALF_UP))
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue()
                    : 0.0;

            // tasks metrics
            List<TaskDto> completedTasks = updatedTasksUser.stream()
                    .filter(t -> Boolean.TRUE.equals(t.getIsCompleted()))
                    .toList();

            long totalTasksCompleted = completedTasks.size();

            // ✅ считаем ВСЕ типы выполненных задач; в map кладём только те, где count > 0
            // (т.е. не проставляем мусорные типы с нулями)
            Map<String, Integer> everyTaskCount = toEveryTaskCount(completedTasks, taskTypeNamesById);

            long overdueTasksCount = openTasksUser.stream()
                    .filter(t -> t.getCompleteTill() != null && t.getCompleteTill() < now)
                    .count();
            // speed metrics
            // Double avgResponseTimeHours = computeAvgFirstResponseHours(createdResponsible, tasksOnLeads);
            // Double avgDealCycleDays = computeAvgDealCycleDays(updatedResponsible);
            // Double avgTaskCompletionTimeHours = computeAvgTaskCompletionHours(completedTasks);

            int newContactsCreated = contactsByResponsible.getOrDefault(userId, List.of()).size();
            int newCompaniesCreated = companiesByResponsible.getOrDefault(userId, List.of()).size();

            Double avgDealsAdded = computeAvgDealsAddedPerDay(createdResponsible, startDate, endDate);

            long cutoffTwoWeeks = Instant.now().minus(14, ChronoUnit.DAYS).getEpochSecond();
            int staleLeadsOverTwoWeeks = amoApiService.getNotClosedLeadsUpdatedAtBefore(baseUrl, key, cutoffTwoWeeks, userId, winLosePipelineStatusDtoList).size();

            long cutoffOneMonth = Instant.now().minus(30, ChronoUnit.DAYS).getEpochSecond();
            int staleLeadsOverOneMonth = amoApiService.getNotClosedLeadsUpdatedAtBefore(baseUrl, key, cutoffOneMonth, userId, winLosePipelineStatusDtoList).size();

            result.add(EmployeePerformanceDto.builder()
                    .employeeId(userId)
                    .fullName(u.getName())
                    .startDate(startDate)
                    .endDate(endDate)

                    .totalRevenue(totalRevenue)
                    .targetRevenue(targetRevenue)
                    .quotaAchievementPercentage(quotaAchievementPercentage)

                    .totalTasksCompleted(totalTasksCompleted)
                    .everyTaskCount(everyTaskCount)
                    .overdueTasksCount(overdueTasksCount)

                    //.avgResponseTimeHours(avgResponseTimeHours)
                    //.avgDealCycleDays(avgDealCycleDays)
                    //.avgTaskCompletionTimeHours(avgTaskCompletionTimeHours)

                    .newContactsCreated(newContactsCreated)
                    .newCompaniesCreated(newCompaniesCreated)

                    .avgDealsAdded(avgDealsAdded)

                    .salesPipelinesMetrics(salesPipelinesMetrics)

                    .staleLeadsOverTwoWeeks(staleLeadsOverTwoWeeks)
                    .staleLeadsOverMonth(staleLeadsOverOneMonth)

                    .build()
            );
        }

        return result;
    }

    private static Map<Integer, String> extractTaskTypeNamesById(AmoTaskTypeDto taskTypes) {
        if (taskTypes == null || taskTypes.getEmbedded() == null || taskTypes.getEmbedded().getTaskTypes() == null) {
            return Map.of();
        }

        Map<Integer, String> map = new HashMap<>();
        for (AmoTaskTypeDto.TaskTypeDto tt : taskTypes.getEmbedded().getTaskTypes()) {
            if (tt == null || tt.getId() == null) continue;
            map.put(tt.getId().intValue(), tt.getName());
        }
        return map;
    }

    private static Map<String, Integer> toEveryTaskCount(
            List<TaskDto> completedTasks,
            Map<Integer, String> taskTypeNamesById
    ) {
        if (completedTasks == null || completedTasks.isEmpty()) {
            return Map.of();
        }

        Map<String, Integer> raw = completedTasks.stream()
                .collect(Collectors.toMap(
                        t -> resolveTaskTypeName(t.getTaskTypeId(), taskTypeNamesById),
                        t -> 1,
                        Integer::sum
                ));

        // сортируем по убыванию, чтобы в выдаче было читаемо
        return raw.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private static String resolveTaskTypeName(Integer taskTypeId, Map<Integer, String> taskTypeNamesById) {
        if (taskTypeId == null) return "Без типа";

        String name = (taskTypeNamesById != null) ? taskTypeNamesById.get(taskTypeId) : null;
        if (name == null || name.isBlank()) {
            return "task_type_" + taskTypeId;
        }
        return name;
    }

    // helpers (оставил твои как есть)
    private static Double computeAvgFirstResponseHours(
            List<LeadDto> leadsCreatedInPeriod,
            Map<Long, List<TaskDto>> tasksByLeadId
    ) {
        List<Double> diffs = new ArrayList<>();

        for (LeadDto lead : leadsCreatedInPeriod) {
            if (lead.getId() == null || lead.getCreatedAt() == null) continue;

            long leadCreatedAt = lead.getCreatedAt();
            Long leadClosedAtObj = lead.getClosedAt();
            long leadClosedAt = (leadClosedAtObj != null ? leadClosedAtObj : 0L);

            List<TaskDto> tasks = tasksByLeadId.getOrDefault(lead.getId(), List.of());

            OptionalLong firstTaskCreatedAt = tasks.stream()
                    .map(TaskDto::getCreatedAt)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .filter(ts -> ts >= leadCreatedAt)
                    .filter(ts -> leadClosedAt <= 0 || ts <= leadClosedAt)
                    .min();

            if (firstTaskCreatedAt.isPresent()) {
                long deltaSec = firstTaskCreatedAt.getAsLong() - leadCreatedAt;
                if (deltaSec >= 0) diffs.add(deltaSec / 3600.0);
            }
        }

        return diffs.isEmpty() ? null : diffs.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private static Double computeAvgDealCycleDays(List<LeadDto> closedLeadsInPeriod) {
        List<Double> cycles = closedLeadsInPeriod.stream()
                .filter(l -> l.getCreatedAt() != null && l.getClosedAt() != null && l.getClosedAt() > 0)
                .map(l -> (l.getClosedAt() - l.getCreatedAt()) / 86400.0)
                .filter(v -> v >= 0)
                .toList();

        return cycles.isEmpty() ? null : cycles.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private static Double computeAvgTaskCompletionHours(List<TaskDto> completedTasks) {
        List<Double> diffs = completedTasks.stream()
                .filter(t -> t.getCreatedAt() != null && t.getUpdatedAt() != null)
                .map(t -> (t.getUpdatedAt() - t.getCreatedAt()) / 3600.0)
                .filter(v -> v >= 0)
                .toList();

        return diffs.isEmpty() ? null : diffs.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }


    private static Double computeAvgDealsAddedPerDay(
            List<LeadDto> leadsCreatedInPeriod,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) return null;

        long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        if (days <= 0) return null;

        long dealsAdded = (leadsCreatedInPeriod == null ? 0L : leadsCreatedInPeriod.stream()
                .filter(l -> !Boolean.TRUE.equals(l.getIsDeleted()))
                .map(LeadDto::getId)
                .filter(Objects::nonNull)
                .distinct()
                .count());

        double avg = dealsAdded / (double) days;

        // округляем до 2 знаков, чтобы в отчётах было читабельно
        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static long toEpochSecondStartUtc(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
    }

    private static long toEpochSecondEndUtc(LocalDate date) {
        return date.plusDays(1).atStartOfDay(ZoneOffset.UTC).minusSeconds(1).toEpochSecond();
    }
}

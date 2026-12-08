package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.SalesPipelinesMetricsDto;
import com.teamt.dir.dto.bitrix.BitrixDealDto;
import com.teamt.dir.dto.bitrix.BitrixTaskDto;
import com.teamt.dir.dto.bitrix.BitrixUserDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class BitrixEmployeeMetricsCalculator {

    public EmployeePerformanceDto build(
            BitrixUserDto user,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal targetRevenue,
            BitrixEmployeePerformanceData.UserData userData,
            List<SalesPipelinesMetricsDto> salesPipelinesMetrics,
            OffsetDateTime now
    ) {
        List<BitrixDealDto> createdDeals = safeDeals(userData.getDealsCreated());
        List<BitrixDealDto> updatedDeals = safeDeals(userData.getDealsUpdated());
        List<BitrixDealDto> allUserDealsLatest = BitrixEntityMergeSupport.unionDistinctDeals(createdDeals, updatedDeals);

        List<BitrixTaskDto> updatedTasks = safeTasks(userData.getTasksUpdated());
        List<BitrixTaskDto> completedTasks = updatedTasks.stream()
                .filter(BitrixEmployeeMetricsCalculator::isCompletedTask)
                .toList();

        List<SalesPipelinesMetricsDto> pipelinesMetrics = salesPipelinesMetrics == null
                ? List.of()
                : salesPipelinesMetrics;

        BigDecimal resolvedTargetRevenue = targetRevenue == null ? BigDecimal.ZERO : targetRevenue;
        BigDecimal totalRevenue = sumRevenue(pipelinesMetrics);

        return EmployeePerformanceDto.builder()
                .employeeId(user.getId())
                .fullName(buildFullName(user))
                .startDate(startDate)
                .endDate(endDate)
                .totalRevenue(totalRevenue)
                .targetRevenue(resolvedTargetRevenue)
                .quotaAchievementPercentage(computeQuotaAchievementPercentage(totalRevenue, resolvedTargetRevenue))
                .totalTasksCompleted((long) completedTasks.size())
                .everyTaskCount(toEveryTaskCount(updatedTasks))
                .overdueTasksCount(countOverdueTasks(userData.getOpenTasks(), now))
                .staleLeadsOverTwoWeeks(userData.getStaleDealsOverTwoWeeks())
                .staleLeadsOverMonth(userData.getStaleDealsOverMonth())
                .avgResponseTimeHours(null)
                .avgDealCycleDays(computeAvgDealCycleDays(allUserDealsLatest))
                .avgTaskCompletionTimeHours(computeAvgTaskCompletionTimeHours(completedTasks))
                .newContactsCreated(userData.getContactsCreatedCount())
                .newCompaniesCreated(userData.getCompaniesCreatedCount())
                .salesPipelinesMetrics(pipelinesMetrics)
                .avgDealsAdded(computeAvgDealsAddedPerDay(createdDeals, startDate, endDate))
                .build();
    }

    static String buildFullName(BitrixUserDto user) {
        if (user == null) {
            return null;
        }

        String firstName = trimToNull(user.getName());
        String lastName = trimToNull(user.getLastName());

        if (firstName == null && lastName == null) {
            return null;
        }
        if (firstName == null) {
            return lastName;
        }
        if (lastName == null) {
            return firstName;
        }
        return firstName + " " + lastName;
    }

    static Map<String, Integer> toEveryTaskCount(List<BitrixTaskDto> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return Map.of();
        }

        Map<String, Integer> raw = new HashMap<>();
        for (BitrixTaskDto task : tasks) {
            String bucket = resolveTaskStatusName(task == null ? null : task.getStatus());
            raw.merge(bucket, 1, Integer::sum);
        }

        return raw.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(
                        LinkedHashMap::new,
                        (map, entry) -> map.put(entry.getKey(), entry.getValue()),
                        LinkedHashMap::putAll
                );
    }

    static String resolveTaskStatusName(String status) {
        if (status == null || status.isBlank()) {
            return "Без статуса";
        }

        return switch (status.trim()) {
            case "1" -> "Новая";
            case "2" -> "Ждет выполнения";
            case "3" -> "Выполняется";
            case "4" -> "Ждет контроля";
            case "5" -> "Завершена";
            case "6" -> "Отложена";
            case "7" -> "Отклонена";
            default -> "status_" + status.trim();
        };
    }

    static boolean isCompletedTask(BitrixTaskDto task) {
        if (task == null) {
            return false;
        }
        if ("5".equals(trimToNull(task.getStatus()))) {
            return true;
        }
        return task.getClosedDate() != null;
    }

    static Double computeAvgDealsAddedPerDay(
            List<BitrixDealDto> dealsCreatedInPeriod,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            return null;
        }

        long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        if (days <= 0) {
            return null;
        }

        long dealsAdded = safeDeals(dealsCreatedInPeriod).stream()
                .map(BitrixDealDto::getId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        double avg = dealsAdded / (double) days;
        return BigDecimal.valueOf(avg)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    static Double computeAvgDealCycleDays(List<BitrixDealDto> deals) {
        List<Double> cycles = safeDeals(deals).stream()
                .filter(Objects::nonNull)
                .filter(d -> "Y".equalsIgnoreCase(trimToNull(d.getClosed())))
                .map(BitrixEmployeeMetricsCalculator::computeDealCycleDays)
                .filter(Objects::nonNull)
                .filter(v -> v >= 0)
                .toList();

        return cycles.isEmpty()
                ? null
                : cycles.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    static Double computeAvgTaskCompletionTimeHours(List<BitrixTaskDto> completedTasks) {
        List<Double> diffs = safeTasks(completedTasks).stream()
                .map(BitrixEmployeeMetricsCalculator::computeTaskCompletionHours)
                .filter(Objects::nonNull)
                .filter(v -> v >= 0)
                .toList();

        return diffs.isEmpty()
                ? null
                : diffs.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    static long countOverdueTasks(List<BitrixTaskDto> openTasks, OffsetDateTime now) {
        return safeTasks(openTasks).stream()
                .filter(task -> task.getDeadline() != null)
                .filter(task -> now != null && task.getDeadline().isBefore(now))
                .count();
    }

    static BigDecimal sumRevenue(List<SalesPipelinesMetricsDto> salesPipelinesMetrics) {
        return (salesPipelinesMetrics == null ? List.<SalesPipelinesMetricsDto>of() : salesPipelinesMetrics).stream()
                .map(SalesPipelinesMetricsDto::getPipelineRevenue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static double computeQuotaAchievementPercentage(BigDecimal totalRevenue, BigDecimal targetRevenue) {
        BigDecimal safeTotalRevenue = totalRevenue == null ? BigDecimal.ZERO : totalRevenue;
        BigDecimal safeTargetRevenue = targetRevenue == null ? BigDecimal.ZERO : targetRevenue;

        if (safeTargetRevenue.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }

        return safeTotalRevenue.divide(safeTargetRevenue, new MathContext(10, RoundingMode.HALF_UP))
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    private static Double computeDealCycleDays(BitrixDealDto deal) {
        if (deal == null) {
            return null;
        }

        OffsetDateTime createdAt = deal.getDateCreate();
        OffsetDateTime finishedAt = deal.getDateModify();

        if (createdAt == null || finishedAt == null) {
            return null;
        }

        long seconds = finishedAt.toEpochSecond() - createdAt.toEpochSecond();
        if (seconds < 0) {
            return null;
        }

        return seconds / 86400.0;
    }

    private static Double computeTaskCompletionHours(BitrixTaskDto task) {
        if (task == null || task.getCreatedDate() == null) {
            return null;
        }

        OffsetDateTime completedAt = task.getClosedDate() != null
                ? task.getClosedDate()
                : task.getChangedDate();

        if (completedAt == null) {
            return null;
        }

        long seconds = completedAt.toEpochSecond() - task.getCreatedDate().toEpochSecond();
        if (seconds < 0) {
            return null;
        }

        return seconds / 3600.0;
    }

    private static List<BitrixDealDto> safeDeals(List<BitrixDealDto> deals) {
        return deals == null ? List.of() : deals;
    }

    private static List<BitrixTaskDto> safeTasks(List<BitrixTaskDto> tasks) {
        return tasks == null ? List.of() : tasks;
    }

    private static String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}

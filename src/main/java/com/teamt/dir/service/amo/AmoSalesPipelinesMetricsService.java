package com.teamt.dir.service.amo;

import com.teamt.dir.dto.SalesPipelinesMetricsDto;
import com.teamt.dir.dto.amocrm.LeadDto;
import com.teamt.dir.dto.amocrm.LossReasonDto;
import com.teamt.dir.dto.amocrm.Pipeline;
import com.teamt.dir.dto.amocrm.PipelineDto;
import com.teamt.dir.dto.amocrm.AmoWinLosePipelineStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AmoSalesPipelinesMetricsService {
    private final AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService;

    /**
     * Небольшой контейнер, чтобы одним запросом к /leads/pipelines получить и названия воронок,
     * и список статусов (этапов) внутри каждой воронки.
     */
    private static class PipelinesMeta {
        private final Map<Long, String> pipelineNames;
        private final Map<Long, List<Pipeline.Status>> pipelineStatuses;

        private PipelinesMeta(Map<Long, String> pipelineNames, Map<Long, List<Pipeline.Status>> pipelineStatuses) {
            this.pipelineNames = pipelineNames;
            this.pipelineStatuses = pipelineStatuses;
        }
    }

    public Map<Long, List<SalesPipelinesMetricsDto>> build(
            String baseUrl,
            String key,
            List<LeadDto> leadsCreated,
            List<LeadDto> leadsUpdated,
            Collection<Long> userIds,
            List<AmoWinLosePipelineStatusDto> winLosePipelineStatusDtoList
    ) {
        if (userIds == null || userIds.isEmpty()) return Collections.emptyMap();

        Set<Long> userIdSet = userIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, List<LeadDto>> createdByResponsible = safe(leadsCreated).stream()
                .filter(l -> !Boolean.TRUE.equals(l.getIsDeleted()))
                .filter(l -> l.getResponsibleUserId() != null && userIdSet.contains(l.getResponsibleUserId()))
                .collect(Collectors.groupingBy(LeadDto::getResponsibleUserId));

        // Используем leadsUpdated как "обновлённые/закрытые/изменённые".
        Map<Long, List<LeadDto>> updatedByResponsible = safe(leadsUpdated).stream()
                .filter(l -> !Boolean.TRUE.equals(l.getIsDeleted()))
                .filter(l -> l.getResponsibleUserId() != null && userIdSet.contains(l.getResponsibleUserId()))
                .collect(Collectors.groupingBy(LeadDto::getResponsibleUserId));

        PipelinesMeta pipelinesMeta = loadPipelinesMeta(baseUrl, key);
        Map<Long, String> pipelineNames = pipelinesMeta.pipelineNames;
        Map<Long, List<Pipeline.Status>> pipelineStatuses = pipelinesMeta.pipelineStatuses;

        List<LossReasonDto> allLossReasons = loadLossReasons(baseUrl, key);
        Map<Long, AmoWinLosePipelineStatusDto> winLoseByPipeline = buildWinLoseByPipeline(winLosePipelineStatusDtoList);

        Map<Long, List<SalesPipelinesMetricsDto>> result = new HashMap<>(userIdSet.size());
        for (Long userId : userIdSet) {
            List<LeadDto> createdResponsible = createdByResponsible.getOrDefault(userId, List.of());
            List<LeadDto> updatedResponsible = updatedByResponsible.getOrDefault(userId, List.of());
            result.put(userId, buildForUser(createdResponsible, updatedResponsible, pipelineNames, pipelineStatuses, winLoseByPipeline, allLossReasons));
        }

        return result;
    }

    private PipelinesMeta loadPipelinesMeta(String baseUrl, String key) {
        PipelineDto dto = amoApiSalesPipelinesMetricsService.getAllPipelines(baseUrl, key);

        List<Pipeline> pipelines = (dto != null
                && dto.getEmbedded() != null
                && dto.getEmbedded().getPipelines() != null)
                ? dto.getEmbedded().getPipelines()
                : Collections.emptyList();

        if (pipelines.isEmpty()) {
            return new PipelinesMeta(Collections.emptyMap(), Collections.emptyMap());
        }

        Comparator<Pipeline> order = Comparator
                .comparing(Pipeline::getSort, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(Pipeline::getId);

        Map<Long, Pipeline> bestById = pipelines.stream()
                .filter(Objects::nonNull)
                .filter(p -> p.getId() != null)
                .filter(p -> !Boolean.TRUE.equals(p.getIsArchive())) // если архивные нужны — убери эту строку
                .sorted(order)
                .collect(Collectors.toMap(
                        Pipeline::getId,
                        Function.identity(),
                        (a, b) -> hasText(a.getName()) ? a : b,
                        LinkedHashMap::new
                ));

        LinkedHashMap<Long, String> names = new LinkedHashMap<>();
        LinkedHashMap<Long, List<Pipeline.Status>> statusesByPipelineId = new LinkedHashMap<>();
        for (Pipeline p : bestById.values()) {
            names.put(p.getId(), hasText(p.getName()) ? p.getName().trim() : "Pipeline " + p.getId());

            List<Pipeline.Status> statuses = (p.getEmbedded() != null && p.getEmbedded().getStatuses() != null)
                    ? p.getEmbedded().getStatuses()
                    : List.of();

            // сортируем статусы по sort, затем по id
            List<Pipeline.Status> sortedStatuses = safe(statuses).stream()
                    .filter(Objects::nonNull)
                    .filter(s -> s.getId() != null)
                    .sorted(Comparator
                            .comparing(Pipeline.Status::getSort, Comparator.nullsLast(Integer::compareTo))
                            .thenComparing(Pipeline.Status::getId))
                    .toList();

            statusesByPipelineId.put(p.getId(), sortedStatuses);
        }

        return new PipelinesMeta(names, statusesByPipelineId);
    }

    private List<LossReasonDto> loadLossReasons(String baseUrl, String key) {
        try {
            List<LossReasonDto> reasons = amoApiSalesPipelinesMetricsService.getAllLossReasons(baseUrl, key);

            return safe(reasons).stream()
                    .filter(Objects::nonNull)
                    .filter(r -> r.getId() != null)
                    .sorted(Comparator
                            .comparing(LossReasonDto::getSort, Comparator.nullsLast(Integer::compareTo))
                            .thenComparing(LossReasonDto::getId))
                    .toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    private static boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private List<SalesPipelinesMetricsDto> buildForUser(
            List<LeadDto> createdResponsible,
            List<LeadDto> updatedResponsible,
            Map<Long, String> pipelineNames,
            Map<Long, List<Pipeline.Status>> pipelineStatuses,
            Map<Long, AmoWinLosePipelineStatusDto> winLoseByPipeline,
            List<LossReasonDto> allLossReasons
    ) {
        // Дедуп по id (берём самую свежую версию в рамках каждого списка)
        List<LeadDto> createdDistinct = distinctLatestById(createdResponsible);
        List<LeadDto> updatedDistinct = distinctLatestById(updatedResponsible);

        Map<Long, List<LeadDto>> createdByPipeline = createdDistinct.stream()
                .filter(l -> l.getPipelineId() != null)
                .collect(Collectors.groupingBy(LeadDto::getPipelineId));

        Map<Long, List<LeadDto>> updatedByPipeline = updatedDistinct.stream()
                .filter(l -> l.getPipelineId() != null)
                .collect(Collectors.groupingBy(LeadDto::getPipelineId));

        // Актуальные версии лидов для пользователя в целом (нужно, чтобы корректно учитывать перемещения между воронками)
        List<LeadDto> allLatestForUser = unionDistinctByIdPreferLatest(createdDistinct, updatedDistinct);

        Set<Long> pipelineIds = new LinkedHashSet<>();
        pipelineIds.addAll(createdByPipeline.keySet());
        pipelineIds.addAll(updatedByPipeline.keySet());

        List<SalesPipelinesMetricsDto> result = new ArrayList<>(pipelineIds.size());

        for (Long pipelineId : pipelineIds) {
            List<LeadDto> created = createdByPipeline.getOrDefault(pipelineId, List.of());
            List<LeadDto> updated = updatedByPipeline.getOrDefault(pipelineId, List.of());

            int totalLeadsCreated = created.size();

            AmoWinLosePipelineStatusDto winLose = winLoseByPipeline.get(pipelineId);
            Long winStatusId = winLose != null ? winLose.getWinStatusId() : null;
            Long loseStatusId = winLose != null ? winLose.getLoseStatusId() : null;

            // Собираем "самую актуальную" версию лида по id (updated переопределяет created, если свежее)
            Map<Long, LeadDto> latestById = new HashMap<>();
            mergeLatestById(latestById, created);
            mergeLatestById(latestById, updated);

            // Active deals считаем по актуальному состоянию лидов, созданных в период
            int activeDealsCount = (int) created.stream()
                    .map(l -> l.getId() == null ? l : latestById.getOrDefault(l.getId(), l))
                    .filter(l -> isActiveDeal(l, winStatusId, loseStatusId))
                    .count();

            // Won/Lost: НЕ требуем closed_at, только status_id.
            // Берём множество лидов в пайплайне (created + updated), дедуп уже сделан по id/свежести.
            List<LeadDto> allInPipelineDistinct = unionDistinctByIdPreferLatest(created, updated);

            // ✅ "Этап -> сколько лидов" (распределение по статусам внутри воронки)
            // Берём актуальные версии лидов по пользователю и фильтруем по pipelineId,
            // чтобы не было перекосов, если лид сменил воронку в течение периода.
            Map<String, Double> stageConversionRate = computeStageLeadCounts(
                    allLatestForUser.stream()
                            .filter(l -> Objects.equals(l.getPipelineId(), pipelineId))
                            .toList(),
                    pipelineStatuses != null ? pipelineStatuses.get(pipelineId) : null
            );

            List<LeadDto> wonLeads = winStatusId == null
                    ? List.of()
                    : allInPipelineDistinct.stream()
                    .filter(l -> Objects.equals(l.getStatusId(), winStatusId))
                    .toList();

            List<LeadDto> lostLeads = loseStatusId == null
                    ? List.of()
                    : allInPipelineDistinct.stream()
                    .filter(l -> Objects.equals(l.getStatusId(), loseStatusId))
                    .toList();

            int wonDealsCount = wonLeads.size();
            int lostDealsCount = lostLeads.size();

            double winRate = (wonDealsCount + lostDealsCount) > 0
                    ? (wonDealsCount * 100.0) / (wonDealsCount + lostDealsCount)
                    : 0.0;

            double conversionRate = totalLeadsCreated > 0
                    ? (wonDealsCount * 100.0) / totalLeadsCreated
                    : 0.0;

            BigDecimal pipelineRevenue = wonLeads.stream()
                    .map(LeadDto::getPrice)
                    .filter(Objects::nonNull)
                    .map(BigDecimal::valueOf)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal avgDealAmount = computeAvgWonDealAmount(wonLeads);

            // ✅ Подсчёт статистики по причинам отказа (проценты от lostLeads внутри пайплайна)
            Map<String, Double> rejectionReasonsStats = computeRejectionReasonsStats(lostLeads, allLossReasons);

            result.add(SalesPipelinesMetricsDto.builder()
                    .productName(pipelineNames.getOrDefault(pipelineId, "Pipeline " + pipelineId))
                    .totalLeadsCreated(totalLeadsCreated)
                    .activeDealsCount(activeDealsCount)
                    .wonDealsCount(wonDealsCount)
                    .lostDealsCount(lostDealsCount)
                    .winRate(winRate)
                    .conversionRate(conversionRate)
                    .pipelineRevenue(pipelineRevenue)
                    .rejectionReasonsStats(rejectionReasonsStats)
                    .avgDealAmount(avgDealAmount)
                    .stageConversionRate(stageConversionRate)
                    .build());
        }

        result.sort(Comparator.comparing(SalesPipelinesMetricsDto::getProductName,
                Comparator.nullsLast(String::compareToIgnoreCase)));

        return result;
    }

    private static Map<String, Double> computeRejectionReasonsStats(
            List<LeadDto> lostLeads,
            List<LossReasonDto> allLossReasons
    ) {
        List<LeadDto> safeLost = lostLeads == null ? List.of() : lostLeads;
        List<LossReasonDto> reasons = allLossReasons == null ? List.of() : allLossReasons;

        long totalLost = safeLost.size();

        Map<Long, Long> countByReasonId = safeLost.stream()
                .map(LeadDto::getLossReasonId)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Set<Long> knownReasonIds = reasons.stream()
                .map(LossReasonDto::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        long unknownCount = safeLost.stream()
                .filter(l -> l.getLossReasonId() == null || !knownReasonIds.contains(l.getLossReasonId()))
                .count();

        LinkedHashMap<String, Double> result = new LinkedHashMap<>();

        for (LossReasonDto r : reasons) {
            if (r == null || r.getId() == null) continue;

            String name = hasText(r.getName()) ? r.getName().trim() : ("LossReason " + r.getId());
            String key = name;
            if (result.containsKey(key)) {
                key = name + " (" + r.getId() + ")";
            }

            long count = countByReasonId.getOrDefault(r.getId(), 0L);
            double percent = totalLost > 0 ? (count * 100.0) / totalLost : 0.0;
            result.put(key, percent);
        }

        if (unknownCount > 0) {
            String key = "Не указано";
            if (result.containsKey(key)) key = "Не указано (прочее)";
            double percent = totalLost > 0 ? (unknownCount * 100.0) / totalLost : 0.0;
            result.put(key, percent);
        }

        return result;
    }

    private static Map<Long, AmoWinLosePipelineStatusDto> buildWinLoseByPipeline(List<AmoWinLosePipelineStatusDto> list) {
        return safe(list).stream()
                .filter(Objects::nonNull)
                .filter(x -> x.getPipelineId() != null)
                .collect(Collectors.toMap(
                        AmoWinLosePipelineStatusDto::getPipelineId,
                        x -> x,
                        (a, b) -> b
                ));
    }

    private static boolean isActiveDeal(LeadDto lead, Long winStatusId, Long loseStatusId) {
        if (lead == null) return false;

        // closed_at — признак завершённости (но теперь WON может быть и без него)
        if (lead.getClosedAt() != null) return false;

        Long statusId = lead.getStatusId();
        if (statusId == null) return true;

        if (winStatusId != null && Objects.equals(statusId, winStatusId)) return false;
        if (loseStatusId != null && Objects.equals(statusId, loseStatusId)) return false;

        return true;
    }

    private static BigDecimal computeAvgWonDealAmount(List<LeadDto> wonLeads) {
        List<BigDecimal> prices = wonLeads.stream()
                .map(LeadDto::getPrice) // Integer
                .filter(Objects::nonNull)
                .map(BigDecimal::valueOf)
                .toList();

        if (prices.isEmpty()) return null;

        BigDecimal sum = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(prices.size()), new MathContext(10, RoundingMode.HALF_UP));
    }

    private static <T> List<T> safe(List<T> list) {
        return list == null ? List.of() : list;
    }

    /**
     * Распределение лидов по этапам (статусам) внутри воронки.
     *
     * В SalesPipelinesMetricsDto поле называется stageConversionRate, но по факту сюда кладём:
     * "Название этапа" -> "количество лидов на этом этапе".
     *
     * Если нужны именно проценты, можно легко поменять значение на (count * 100 / total).
     */
    private static Map<String, Double> computeStageLeadCounts(
            List<LeadDto> leadsInPipelineLatest,
            List<Pipeline.Status> pipelineStatuses
    ) {
        List<LeadDto> leads = leadsInPipelineLatest == null ? List.of() : leadsInPipelineLatest;
        List<Pipeline.Status> statuses = pipelineStatuses == null ? List.of() : pipelineStatuses;

        if (leads.isEmpty() && statuses.isEmpty()) {
            return null;
        }

        Map<Long, Long> countByStatusId = leads.stream()
                .map(LeadDto::getStatusId)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Set<Long> knownStatusIds = statuses.stream()
                .map(Pipeline.Status::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        LinkedHashMap<String, Double> result = new LinkedHashMap<>();

        // 1) Сначала выводим все известные этапы в правильном порядке (по sort)
        for (Pipeline.Status s : statuses) {
            if (s == null || s.getId() == null) continue;

            String name = hasText(s.getName()) ? s.getName().trim() : ("Stage " + s.getId());
            String key = name;
            if (result.containsKey(key)) {
                key = name + " (" + s.getId() + ")";
            }

            long count = countByStatusId.getOrDefault(s.getId(), 0L);
            result.put(key, (double) count);
        }

        // 2) Если попались статусы, которых нет в списке статусов воронки — добавим их в конце
        List<Long> unknownStatusIds = countByStatusId.keySet().stream()
                .filter(id -> !knownStatusIds.contains(id))
                .sorted()
                .toList();

        for (Long unknownId : unknownStatusIds) {
            String key = "Неизвестный этап (" + unknownId + ")";
            result.put(key, (double) countByStatusId.getOrDefault(unknownId, 0L));
        }

        return result.isEmpty() ? null : result;
    }

    /**
     * Дедуп по lead.id, оставляя самую "свежую" версию:
     * updatedAt (max) -> closedAt (max) -> createdAt (max).
     */
    private static List<LeadDto> distinctLatestById(List<LeadDto> leads) {
        if (leads == null || leads.isEmpty()) return List.of();

        Map<Long, LeadDto> byId = new LinkedHashMap<>();
        List<LeadDto> nullId = new ArrayList<>();

        for (LeadDto l : leads) {
            if (l == null) continue;
            if (l.getId() == null) {
                nullId.add(l);
                continue;
            }
            byId.merge(l.getId(), l, AmoSalesPipelinesMetricsService::pickLatest);
        }

        if (byId.isEmpty()) return nullId;
        if (nullId.isEmpty()) return new ArrayList<>(byId.values());

        List<LeadDto> res = new ArrayList<>(byId.size() + nullId.size());
        res.addAll(byId.values());
        res.addAll(nullId);
        return res;
    }

    private static void mergeLatestById(Map<Long, LeadDto> target, List<LeadDto> leads) {
        for (LeadDto l : safe(leads)) {
            if (l == null || l.getId() == null) continue;
            target.merge(l.getId(), l, AmoSalesPipelinesMetricsService::pickLatest);
        }
    }

    private static List<LeadDto> unionDistinctByIdPreferLatest(List<LeadDto> a, List<LeadDto> b) {
        Map<Long, LeadDto> byId = new LinkedHashMap<>();
        List<LeadDto> nullId = new ArrayList<>();

        for (LeadDto l : safe(a)) {
            if (l == null) continue;
            if (l.getId() == null) nullId.add(l);
            else byId.merge(l.getId(), l, AmoSalesPipelinesMetricsService::pickLatest);
        }
        for (LeadDto l : safe(b)) {
            if (l == null) continue;
            if (l.getId() == null) nullId.add(l);
            else byId.merge(l.getId(), l, AmoSalesPipelinesMetricsService::pickLatest);
        }

        List<LeadDto> res = new ArrayList<>(byId.size() + nullId.size());
        res.addAll(byId.values());
        res.addAll(nullId);
        return res;
    }

    private static LeadDto pickLatest(LeadDto x, LeadDto y) {
        if (x == null) return y;
        if (y == null) return x;

        long xu = nvl(x.getUpdatedAt());
        long yu = nvl(y.getUpdatedAt());
        if (xu != yu) return yu > xu ? y : x;

        long xc = nvl(x.getClosedAt());
        long yc = nvl(y.getClosedAt());
        if (xc != yc) return yc > xc ? y : x;

        long xcr = nvl(x.getCreatedAt());
        long ycr = nvl(y.getCreatedAt());
        if (xcr != ycr) return ycr > xcr ? y : x;

        // если одинаково — пусть "y" перезапишет
        return y;
    }

    private static long nvl(Long v) {
        return v == null ? Long.MIN_VALUE : v;
    }
}

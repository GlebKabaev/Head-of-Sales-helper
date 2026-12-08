package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.SalesPipelinesMetricsDto;
import com.teamt.dir.dto.bitrix.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BitrixSalesPipelinesMetricsService {

    private final BitrixApiService bitrixApiService;

    private record PipelinesMeta(
            Map<Long, String> pipelineNames,
            Map<Long, List<BitrixStatusDto>> pipelineStatuses,
            Map<String, Long> stageIdToPipelineId
    ) {
    }

    public Map<Long, List<SalesPipelinesMetricsDto>> build(
            String baseUrl,
            List<BitrixDealDto> dealsCreated,
            List<BitrixDealDto> dealsUpdated,
            Collection<Long> userIds,
            List<BitrixWinLosePipelineStatusDto> winLosePipelineStatusDtoList
    ) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Set<Long> userIdSet = userIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        PipelinesMeta pipelinesMeta = loadPipelinesMeta(baseUrl);

        Map<Long, List<BitrixDealDto>> createdByResponsible = safe(dealsCreated).stream()
                .filter(Objects::nonNull)
                .filter(deal -> deal.getAssignedById() != null && userIdSet.contains(deal.getAssignedById()))
                .collect(Collectors.groupingBy(BitrixDealDto::getAssignedById));

        Map<Long, List<BitrixDealDto>> updatedByResponsible = safe(dealsUpdated).stream()
                .filter(Objects::nonNull)
                .filter(deal -> deal.getAssignedById() != null && userIdSet.contains(deal.getAssignedById()))
                .collect(Collectors.groupingBy(BitrixDealDto::getAssignedById));

        Map<Long, List<SalesPipelinesMetricsDto>> result = new HashMap<>(userIdSet.size());
        for (Long userId : userIdSet) {
            result.put(
                    userId,
                    buildForUser(
                            createdByResponsible.getOrDefault(userId, List.of()),
                            updatedByResponsible.getOrDefault(userId, List.of()),
                            pipelinesMeta.pipelineNames(),
                            pipelinesMeta.pipelineStatuses(),
                            pipelinesMeta.stageIdToPipelineId(),
                            winLosePipelineStatusDtoList
                    )
            );
        }

        return result;
    }

    private PipelinesMeta loadPipelinesMeta(String baseUrl) {
        List<BitrixDealCategoryDto> rawFunnels = safe(bitrixApiService.getDealFunnels(baseUrl));

        List<BitrixDealCategoryDto> funnels = rawFunnels.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparing(BitrixDealCategoryDto::getSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(BitrixDealCategoryDto::getId, Comparator.nullsLast(Integer::compareTo)))
                .toList();

        LinkedHashMap<Long, String> pipelineNames = new LinkedHashMap<>();
        LinkedHashMap<Long, List<BitrixStatusDto>> pipelineStatuses = new LinkedHashMap<>();
        LinkedHashMap<String, Long> stageIdToPipelineId = new LinkedHashMap<>();

        boolean hasDefaultFunnel = funnels.stream()
                .anyMatch(funnel -> funnel.getId() != null && funnel.getId() == 0);

        for (BitrixDealCategoryDto funnel : funnels) {
            Long pipelineId = funnel.getId() == null ? null : funnel.getId().longValue();
            if (pipelineId == null) {
                continue;
            }

            String pipelineName = hasText(funnel.getName())
                    ? funnel.getName().trim()
                    : "Pipeline " + pipelineId;

            List<BitrixStatusDto> statuses = sortStatuses(
                    bitrixApiService.getDealStagesByCategoryId(baseUrl, funnel.getId())
            );

            pipelineNames.put(pipelineId, pipelineName);
            pipelineStatuses.put(pipelineId, statuses);

            for (BitrixStatusDto status : statuses) {
                String statusId = trimToNull(status.getSTATUS_ID());
                if (statusId != null) {
                    stageIdToPipelineId.put(statusId, pipelineId);
                }
            }
        }

        if (!hasDefaultFunnel) {
            List<BitrixStatusDto> defaultStatuses = sortStatuses(bitrixApiService.getDealStagesByCategoryId(baseUrl, 0));
            if (!defaultStatuses.isEmpty()) {
                pipelineNames.putIfAbsent(0L, "Default");
                pipelineStatuses.putIfAbsent(0L, defaultStatuses);

                for (BitrixStatusDto status : defaultStatuses) {
                    String statusId = trimToNull(status.getSTATUS_ID());
                    if (statusId != null) {
                        stageIdToPipelineId.putIfAbsent(statusId, 0L);
                    }
                }
            }
        }

        return new PipelinesMeta(pipelineNames, pipelineStatuses, stageIdToPipelineId);
    }

    private List<SalesPipelinesMetricsDto> buildForUser(
            List<BitrixDealDto> createdResponsible,
            List<BitrixDealDto> updatedResponsible,
            Map<Long, String> pipelineNames,
            Map<Long, List<BitrixStatusDto>> pipelineStatuses,
            Map<String, Long> stageIdToPipelineId,
            List<BitrixWinLosePipelineStatusDto> winLosePipelineStatusDtoList
    ) {
        List<BitrixDealDto> createdDistinct = BitrixEntityMergeSupport.distinctLatestDeals(createdResponsible);
        List<BitrixDealDto> updatedDistinct = BitrixEntityMergeSupport.distinctLatestDeals(updatedResponsible);

        Map<Long, List<BitrixDealDto>> createdByPipeline = createdDistinct.stream()
                .map(deal -> new AbstractMap.SimpleEntry<>(resolvePipelineId(deal.getStageId(), stageIdToPipelineId), deal))
                .filter(entry -> entry.getKey() != null)
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));

        Map<Long, List<BitrixDealDto>> updatedByPipeline = updatedDistinct.stream()
                .map(deal -> new AbstractMap.SimpleEntry<>(resolvePipelineId(deal.getStageId(), stageIdToPipelineId), deal))
                .filter(entry -> entry.getKey() != null)
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));

        List<BitrixDealDto> allLatestForUser = BitrixEntityMergeSupport.unionDistinctDeals(createdDistinct, updatedDistinct);

        Set<Long> pipelineIds = new LinkedHashSet<>();
        pipelineIds.addAll(createdByPipeline.keySet());
        pipelineIds.addAll(updatedByPipeline.keySet());

        List<SalesPipelinesMetricsDto> result = new ArrayList<>(pipelineIds.size());

        for (Long pipelineId : pipelineIds) {
            List<BitrixDealDto> created = createdByPipeline.getOrDefault(pipelineId, List.of());
            List<BitrixDealDto> updated = updatedByPipeline.getOrDefault(pipelineId, List.of());
            List<BitrixStatusDto> statusesInPipeline = pipelineStatuses.getOrDefault(pipelineId, List.of());

            Set<String> winStatusIds = resolveWinStatusIds(winLosePipelineStatusDtoList);
            Set<String> loseStatusIds = resolveLoseStatusIds(winLosePipelineStatusDtoList);

            Map<Long, BitrixDealDto> latestById = new HashMap<>();
            BitrixEntityMergeSupport.mergeLatestDealsById(latestById, created);
            BitrixEntityMergeSupport.mergeLatestDealsById(latestById, updated);

            int totalLeadsCreated = created.size();
            int activeDealsCount = (int) created.stream()
                    .map(deal -> deal.getId() == null ? deal : latestById.getOrDefault(deal.getId(), deal))
                    .filter(deal -> isActiveDeal(deal, winStatusIds, loseStatusIds))
                    .count();

            List<BitrixDealDto> allInPipelineDistinct = BitrixEntityMergeSupport.unionDistinctDeals(created, updated);
            List<BitrixDealDto> latestInPipeline = allLatestForUser.stream()
                    .filter(deal -> Objects.equals(resolvePipelineId(deal.getStageId(), stageIdToPipelineId), pipelineId))
                    .toList();

            List<BitrixDealDto> wonDeals = allInPipelineDistinct.stream()
                    .filter(deal -> hasText(deal.getStageId()) && winStatusIds.contains(deal.getStageId()))
                    .toList();
            List<BitrixDealDto> lostDeals = allInPipelineDistinct.stream()
                    .filter(deal -> hasText(deal.getStageId()) && loseStatusIds.contains(deal.getStageId()))
                    .toList();

            int wonDealsCount = wonDeals.size();
            int lostDealsCount = lostDeals.size();
            double winRate = (wonDealsCount + lostDealsCount) > 0
                    ? (wonDealsCount * 100.0) / (wonDealsCount + lostDealsCount)
                    : 0.0;
            double conversionRate = totalLeadsCreated > 0
                    ? (wonDealsCount * 100.0) / totalLeadsCreated
                    : 0.0;

            result.add(SalesPipelinesMetricsDto.builder()
                    .productName(pipelineNames.getOrDefault(pipelineId, "Pipeline " + pipelineId))
                    .totalLeadsCreated(totalLeadsCreated)
                    .activeDealsCount(activeDealsCount)
                    .wonDealsCount(wonDealsCount)
                    .lostDealsCount(lostDealsCount)
                    .winRate(winRate)
                    .conversionRate(conversionRate)
                    .pipelineRevenue(sumOpportunity(wonDeals))
                    .rejectionReasonsStats(Collections.emptyMap())
                    .avgDealAmount(computeAvgWonDealAmount(wonDeals))
                    .stageConversionRate(computeStageLeadCounts(latestInPipeline, statusesInPipeline))
                    .build());
        }

        result.sort(Comparator.comparing(
                SalesPipelinesMetricsDto::getProductName,
                Comparator.nullsLast(String::compareToIgnoreCase)
        ));

        return result;
    }

    private static Set<String> resolveWinStatusIds(List<BitrixWinLosePipelineStatusDto> winLoseDto) {
        return safe(winLoseDto).stream()
                .filter(Objects::nonNull)
                .flatMap(dto -> safe(dto.getWinStatusIds()).stream())
                .filter(BitrixSalesPipelinesMetricsService::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static Set<String> resolveLoseStatusIds(List<BitrixWinLosePipelineStatusDto> winLoseDto) {
        return safe(winLoseDto).stream()
                .filter(Objects::nonNull)
                .flatMap(dto -> safe(dto.getLoseStatusIds()).stream())
                .filter(BitrixSalesPipelinesMetricsService::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }


    private static boolean isActiveDeal(BitrixDealDto deal, Set<String> winStatusIds, Set<String> loseStatusIds) {
        if (deal == null) {
            return false;
        }
        if ("Y".equalsIgnoreCase(trimToNull(deal.getClosed()))) {
            return false;
        }

        String stageId = trimToNull(deal.getStageId());
        if (stageId == null) {
            return true;
        }
        if (winStatusIds.contains(stageId)) {
            return false;
        }
        return !loseStatusIds.contains(stageId);
    }

    private static Map<String, Double> computeStageLeadCounts(
            List<BitrixDealDto> dealsInPipelineLatest,
            List<BitrixStatusDto> pipelineStatuses
    ) {
        List<BitrixDealDto> deals = dealsInPipelineLatest == null ? List.of() : dealsInPipelineLatest;
        List<BitrixStatusDto> statuses = pipelineStatuses == null ? List.of() : pipelineStatuses;

        if (deals.isEmpty() && statuses.isEmpty()) {
            return null;
        }

        Map<String, Long> countByStatusId = deals.stream()
                .map(BitrixDealDto::getStageId)
                .filter(BitrixSalesPipelinesMetricsService::hasText)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Set<String> knownStatusIds = statuses.stream()
                .map(BitrixStatusDto::getSTATUS_ID)
                .filter(BitrixSalesPipelinesMetricsService::hasText)
                .collect(Collectors.toSet());

        LinkedHashMap<String, Double> result = new LinkedHashMap<>();
        for (BitrixStatusDto status : statuses) {
            if (status == null || !hasText(status.getSTATUS_ID())) {
                continue;
            }

            String name = hasText(status.getNAME())
                    ? status.getNAME().trim()
                    : "Stage " + status.getSTATUS_ID();

            String key = result.containsKey(name)
                    ? name + " (" + status.getSTATUS_ID() + ")"
                    : name;

            long count = countByStatusId.getOrDefault(status.getSTATUS_ID(), 0L);
            result.put(key, (double) count);
        }

        List<String> unknownStatusIds = countByStatusId.keySet().stream()
                .filter(id -> !knownStatusIds.contains(id))
                .sorted()
                .toList();

        for (String unknownId : unknownStatusIds) {
            result.put("Неизвестный этап (" + unknownId + ")", (double) countByStatusId.getOrDefault(unknownId, 0L));
        }

        return result.isEmpty() ? null : result;
    }

    private static BigDecimal sumOpportunity(List<BitrixDealDto> deals) {
        return safe(deals).stream()
                .map(BitrixDealDto::getOpportunity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal computeAvgWonDealAmount(List<BitrixDealDto> wonDeals) {
        List<BigDecimal> prices = safe(wonDeals).stream()
                .map(BitrixDealDto::getOpportunity)
                .filter(Objects::nonNull)
                .toList();

        if (prices.isEmpty()) {
            return null;
        }

        BigDecimal sum = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(prices.size()), new MathContext(10, RoundingMode.HALF_UP));
    }

    private static List<BitrixStatusDto> sortStatuses(List<BitrixStatusDto> statuses) {
        return safe(statuses).stream()
                .filter(Objects::nonNull)
                .filter(status -> hasText(status.getSTATUS_ID()))
                .sorted(Comparator
                        .comparing(BitrixSalesPipelinesMetricsService::parseStatusSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(BitrixStatusDto::getSTATUS_ID, Comparator.nullsLast(String::compareTo)))
                .toList();
    }

    private static Integer parseStatusSort(BitrixStatusDto status) {
        if (status == null || !hasText(status.getSORT())) {
            return null;
        }
        try {
            return Integer.parseInt(status.getSORT().trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Long resolvePipelineId(String stageId, Map<String, Long> stageIdToPipelineId) {
        String normalizedStageId = trimToNull(stageId);
        if (normalizedStageId == null) {
            return null;
        }

        Long direct = stageIdToPipelineId.get(normalizedStageId);
        if (direct != null) {
            return direct;
        }

        if (normalizedStageId.startsWith("C")) {
            int colonIndex = normalizedStageId.indexOf(':');
            if (colonIndex > 1) {
                String numberPart = normalizedStageId.substring(1, colonIndex);
                try {
                    return Long.parseLong(numberPart);
                } catch (Exception ignored) {
                    // no-op
                }
            }
        }

        return 0L;
    }

    private static <T> List<T> safe(List<T> list) {
        return list == null ? List.of() : list;
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static String trimToNull(String value) {
        if (!hasText(value)) {
            return null;
        }
        return value.trim();
    }
}

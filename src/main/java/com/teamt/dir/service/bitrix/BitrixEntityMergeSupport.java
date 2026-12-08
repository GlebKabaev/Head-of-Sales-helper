package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.bitrix.BitrixDealDto;
import com.teamt.dir.dto.bitrix.BitrixTaskDto;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class BitrixEntityMergeSupport {

    private BitrixEntityMergeSupport() {
    }

    static List<BitrixDealDto> distinctLatestDeals(List<BitrixDealDto> deals) {
        if (deals == null || deals.isEmpty()) {
            return List.of();
        }

        Map<Long, BitrixDealDto> byId = new LinkedHashMap<>();
        List<BitrixDealDto> withoutId = new ArrayList<>();

        for (BitrixDealDto deal : deals) {
            if (deal == null) {
                continue;
            }

            if (deal.getId() == null) {
                withoutId.add(deal);
                continue;
            }

            byId.merge(deal.getId(), deal, BitrixEntityMergeSupport::pickLatestDeal);
        }

        List<BitrixDealDto> result = new ArrayList<>(byId.values());
        result.addAll(withoutId);
        return result;
    }

    static List<BitrixDealDto> unionDistinctDeals(List<BitrixDealDto> first, List<BitrixDealDto> second) {
        Map<Long, BitrixDealDto> byId = new LinkedHashMap<>();
        List<BitrixDealDto> withoutId = new ArrayList<>();

        mergeDeals(byId, withoutId, first);
        mergeDeals(byId, withoutId, second);

        List<BitrixDealDto> result = new ArrayList<>(byId.values());
        result.addAll(withoutId);
        return result;
    }

    static void mergeLatestDealsById(Map<Long, BitrixDealDto> target, List<BitrixDealDto> deals) {
        if (target == null || deals == null || deals.isEmpty()) {
            return;
        }

        for (BitrixDealDto deal : deals) {
            if (deal == null || deal.getId() == null) {
                continue;
            }
            target.merge(deal.getId(), deal, BitrixEntityMergeSupport::pickLatestDeal);
        }
    }

    static List<BitrixTaskDto> distinctLatestTasks(List<BitrixTaskDto> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return List.of();
        }

        Map<String, BitrixTaskDto> byId = new LinkedHashMap<>();
        List<BitrixTaskDto> withoutId = new ArrayList<>();

        for (BitrixTaskDto task : tasks) {
            if (task == null) {
                continue;
            }

            String taskId = trimToNull(task.getId());
            if (taskId == null) {
                withoutId.add(task);
                continue;
            }

            byId.merge(taskId, task, BitrixEntityMergeSupport::pickLatestTask);
        }

        List<BitrixTaskDto> result = new ArrayList<>(byId.values());
        result.addAll(withoutId);
        return result;
    }

    private static void mergeDeals(
            Map<Long, BitrixDealDto> byId,
            List<BitrixDealDto> withoutId,
            List<BitrixDealDto> deals
    ) {
        if (deals == null || deals.isEmpty()) {
            return;
        }

        for (BitrixDealDto deal : deals) {
            if (deal == null) {
                continue;
            }

            if (deal.getId() == null) {
                withoutId.add(deal);
            } else {
                byId.merge(deal.getId(), deal, BitrixEntityMergeSupport::pickLatestDeal);
            }
        }
    }

    private static BitrixDealDto pickLatestDeal(BitrixDealDto left, BitrixDealDto right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }

        int modifyCompare = compareNullable(left.getDateModify(), right.getDateModify());
        if (modifyCompare != 0) {
            return modifyCompare < 0 ? right : left;
        }

        int createCompare = compareNullable(left.getDateCreate(), right.getDateCreate());
        if (createCompare != 0) {
            return createCompare < 0 ? right : left;
        }

        return right;
    }

    private static BitrixTaskDto pickLatestTask(BitrixTaskDto left, BitrixTaskDto right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }

        int changedCompare = compareNullable(left.getChangedDate(), right.getChangedDate());
        if (changedCompare != 0) {
            return changedCompare < 0 ? right : left;
        }

        int closedCompare = compareNullable(left.getClosedDate(), right.getClosedDate());
        if (closedCompare != 0) {
            return closedCompare < 0 ? right : left;
        }

        int createdCompare = compareNullable(left.getCreatedDate(), right.getCreatedDate());
        if (createdCompare != 0) {
            return createdCompare < 0 ? right : left;
        }

        return right;
    }

    private static int compareNullable(OffsetDateTime left, OffsetDateTime right) {
        if (left == null && right == null) {
            return 0;
        }
        if (left == null) {
            return -1;
        }
        if (right == null) {
            return 1;
        }
        return left.compareTo(right);
    }

    private static String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}

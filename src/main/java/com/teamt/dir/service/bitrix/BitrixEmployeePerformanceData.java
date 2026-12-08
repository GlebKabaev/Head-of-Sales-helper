package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.bitrix.BitrixDealDto;
import com.teamt.dir.dto.bitrix.BitrixTaskDto;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
final class BitrixEmployeePerformanceData {

    private final Map<Long, UserData> userDataByUserId;
    private final List<BitrixDealDto> allDealsCreated;
    private final List<BitrixDealDto> allDealsUpdated;

    BitrixEmployeePerformanceData(
            Map<Long, UserData> userDataByUserId,
            List<BitrixDealDto> allDealsCreated,
            List<BitrixDealDto> allDealsUpdated
    ) {
        this.userDataByUserId = userDataByUserId;
        this.allDealsCreated = allDealsCreated;
        this.allDealsUpdated = allDealsUpdated;
    }

    UserData getUserData(Long userId) {
        UserData userData = userDataByUserId.get(userId);
        return userData != null ? userData : UserData.empty();
    }

    @Getter
    static final class UserData {

        private static final UserData EMPTY = new UserData(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                0,
                0,
                0,
                0
        );

        private final List<BitrixDealDto> dealsCreated;
        private final List<BitrixDealDto> dealsUpdated;
        private final List<BitrixTaskDto> tasksUpdated;
        private final List<BitrixTaskDto> openTasks;
        private final int contactsCreatedCount;
        private final int companiesCreatedCount;
        private final int staleDealsOverTwoWeeks;
        private final int staleDealsOverMonth;

        UserData(
                List<BitrixDealDto> dealsCreated,
                List<BitrixDealDto> dealsUpdated,
                List<BitrixTaskDto> tasksUpdated,
                List<BitrixTaskDto> openTasks,
                int contactsCreatedCount,
                int companiesCreatedCount,
                int staleDealsOverTwoWeeks,
                int staleDealsOverMonth
        ) {
            this.dealsCreated = dealsCreated;
            this.dealsUpdated = dealsUpdated;
            this.tasksUpdated = tasksUpdated;
            this.openTasks = openTasks;
            this.contactsCreatedCount = contactsCreatedCount;
            this.companiesCreatedCount = companiesCreatedCount;
            this.staleDealsOverTwoWeeks = staleDealsOverTwoWeeks;
            this.staleDealsOverMonth = staleDealsOverMonth;
        }

        static UserData empty() {
            return EMPTY;
        }
    }
}

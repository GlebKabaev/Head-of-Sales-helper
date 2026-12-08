package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.bitrix.BitrixCompanyDto;
import com.teamt.dir.dto.bitrix.BitrixContactDto;
import com.teamt.dir.dto.bitrix.BitrixDealDto;
import com.teamt.dir.dto.bitrix.BitrixTaskDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BitrixEmployeePerformanceDataLoader {

    private final BitrixApiService bitrixApiService;

    public BitrixEmployeePerformanceData load(
            String baseUrl,
            List<Long> userIds,
            OffsetDateTime from,
            OffsetDateTime to,
            OffsetDateTime now
    ) {
        if (userIds == null || userIds.isEmpty()) {
            return new BitrixEmployeePerformanceData(Map.of(), List.of(), List.of());
        }

        Map<Long, BitrixEmployeePerformanceData.UserData> userDataByUserId = new HashMap<>();
        List<BitrixDealDto> allDealsCreated = new ArrayList<>();
        List<BitrixDealDto> allDealsUpdated = new ArrayList<>();

        for (Long userId : userIds) {
            if (userId == null) {
                continue;
            }

            int userIdInt = Math.toIntExact(userId);

            List<BitrixDealDto> createdDeals = BitrixEntityMergeSupport.distinctLatestDeals(
                    safeDeals(bitrixApiService.getAllCreatedDealByUserId(baseUrl, userIdInt, from, to))
            );
            List<BitrixDealDto> updatedDeals = BitrixEntityMergeSupport.distinctLatestDeals(
                    safeDeals(bitrixApiService.getDealsUpdatedAtBetween(baseUrl, userIdInt, from, to))
            );
            List<BitrixTaskDto> updatedTasks = BitrixEntityMergeSupport.distinctLatestTasks(
                    safeTasks(bitrixApiService.getTasksUpdatedAtBetween(baseUrl, userIdInt, from, to))
            );
            List<BitrixTaskDto> openTasks = BitrixEntityMergeSupport.distinctLatestTasks(
                    safeTasks(bitrixApiService.getOpenTasks(baseUrl, userIdInt))
            );

            List<BitrixContactDto> contactsCreated = safeContacts(
                    bitrixApiService.getContactsCreatedAtBetween(baseUrl, userIdInt, from, to)
            );
            List<BitrixCompanyDto> companiesCreated = safeCompanies(
                    bitrixApiService.getCompaniesCreatedAtBetween(baseUrl, userIdInt, from, to)
            );

            int staleDealsOverTwoWeeks = safeDeals(
                    bitrixApiService.getNotClosedDealsUpdatedBefore(baseUrl, userIdInt, now.minusDays(14))
            ).size();
            int staleDealsOverMonth = safeDeals(
                    bitrixApiService.getNotClosedDealsUpdatedBefore(baseUrl, userIdInt, now.minusDays(30))
            ).size();

            userDataByUserId.put(
                    userId,
                    new BitrixEmployeePerformanceData.UserData(
                            createdDeals,
                            updatedDeals,
                            updatedTasks,
                            openTasks,
                            contactsCreated.size(),
                            companiesCreated.size(),
                            staleDealsOverTwoWeeks,
                            staleDealsOverMonth
                    )
            );

            allDealsCreated.addAll(createdDeals);
            allDealsUpdated.addAll(updatedDeals);
        }

        return new BitrixEmployeePerformanceData(userDataByUserId, allDealsCreated, allDealsUpdated);
    }

    private static List<BitrixDealDto> safeDeals(List<BitrixDealDto> deals) {
        return deals == null ? List.of() : deals;
    }

    private static List<BitrixTaskDto> safeTasks(List<BitrixTaskDto> tasks) {
        return tasks == null ? List.of() : tasks;
    }

    private static List<BitrixContactDto> safeContacts(List<BitrixContactDto> contacts) {
        return contacts == null ? List.of() : contacts;
    }

    private static List<BitrixCompanyDto> safeCompanies(List<BitrixCompanyDto> companies) {
        return companies == null ? List.of() : companies;
    }
}

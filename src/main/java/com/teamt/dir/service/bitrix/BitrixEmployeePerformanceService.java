package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.SalesPipelinesMetricsDto;
import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.dto.bitrix.BitrixUserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BitrixEmployeePerformanceService {

    private final BitrixApiService bitrixApiService;
    private final BitrixEmployeePerformanceDataLoader dataLoader;
    private final BitrixEmployeeMetricsCalculator metricsCalculator;
    private final BitrixSalesPipelinesMetricsService bitrixSalesPipelinesMetricsService;

    private final Clock clock = Clock.systemUTC();

    public List<EmployeePerformanceDto> build(
            BitrixSendRequestDto bitrixSendRequestDto
    ) {
        String baseUrl = bitrixSendRequestDto.getTargetDto().url();
        LocalDate startDate = bitrixSendRequestDto.getTargetDto().startDate();
        LocalDate endDate = bitrixSendRequestDto.getTargetDto().endDate();
        Map<Long, BigDecimal> targetsByUserId = bitrixSendRequestDto.getTargetDto().targetRevenue();


        if (targetsByUserId == null || targetsByUserId.isEmpty()) {
            return List.of();
        }

        List<Long> requestedUserIds = targetsByUserId.keySet().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (requestedUserIds.isEmpty()) {
            return List.of();
        }

        List<BitrixUserDto> users = safeUsers(
                bitrixApiService.getAllUsersById(baseUrl, requestedUserIds.toArray(new Long[0]))
        );

        List<Long> actualUserIds = users.stream()
                .map(BitrixUserDto::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (actualUserIds.isEmpty()) {
            return List.of();
        }

        OffsetDateTime from = toOffsetDateTimeStartUtc(startDate);
        OffsetDateTime to = toOffsetDateTimeEndUtc(endDate);
        OffsetDateTime now = OffsetDateTime.now(clock);

        BitrixEmployeePerformanceData rawData = dataLoader.load(baseUrl, actualUserIds, from, to, now);

        Map<Long, List<SalesPipelinesMetricsDto>> pipelinesMetricsByUserId =
                bitrixSalesPipelinesMetricsService.build(
                        baseUrl,
                        rawData.getAllDealsCreated(),
                        rawData.getAllDealsUpdated(),
                        actualUserIds,
                        bitrixSendRequestDto.getWinLoseDtoList()
                );

        List<EmployeePerformanceDto> result = new ArrayList<>(users.size());
        for (BitrixUserDto user : users) {
            Long userId = user.getId();
            if (userId == null) {
                continue;
            }

            result.add(
                    metricsCalculator.build(
                            user,
                            startDate,
                            endDate,
                            targetsByUserId.getOrDefault(userId, BigDecimal.ZERO),
                            rawData.getUserData(userId),
                            pipelinesMetricsByUserId.getOrDefault(userId, List.of()),
                            now
                    )
            );
        }

        result.sort(Comparator.comparing(
                EmployeePerformanceDto::getFullName,
                Comparator.nullsLast(String::compareToIgnoreCase)
        ));

        return result;
    }

    private static OffsetDateTime toOffsetDateTimeStartUtc(LocalDate date) {
        return date.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private static OffsetDateTime toOffsetDateTimeEndUtc(LocalDate date) {
        return date.plusDays(1).atStartOfDay().minusNanos(1).atOffset(ZoneOffset.UTC);
    }

    private static List<BitrixUserDto> safeUsers(List<BitrixUserDto> users) {
        return users == null ? List.of() : users;
    }
}

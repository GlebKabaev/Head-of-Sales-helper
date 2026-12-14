package com.teamt.dir.service.AiService;

import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.service.bitrix.BitrixEmployeePerformanceService;
import com.teamt.dir.service.report.EmployeeReportFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BitrixAiService {

    private final BitrixEmployeePerformanceService performanceService;
    private final EmployeeReportFormatter formatter;

    public String getData(BitrixSendRequestDto request) {
        return formatter.format(performanceService.build(request));
    }
}

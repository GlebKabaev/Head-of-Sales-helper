package com.teamt.dir.service.AiService;

import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.service.ChatGptService;
import com.teamt.dir.service.bitrix.BitrixEmployeePerformanceService;
import com.teamt.dir.service.report.EmployeeReportFormatter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BitrixAiService {

    private final BitrixEmployeePerformanceService performanceService;
    private final EmployeeReportFormatter formatter;
    private final ChatGptService chatGptService;
    private final String prompt;

    public BitrixAiService(BitrixEmployeePerformanceService performanceService,
                           EmployeeReportFormatter formatter,
                           ChatGptService chatGptService,
                           @Value("${app.prompt}") String prompt) {
        this.performanceService = performanceService;
        this.formatter = formatter;
        this.chatGptService = chatGptService;
        this.prompt = prompt;
    }

    public String getData(BitrixSendRequestDto request) {
        return formatter.format(performanceService.build(request));
    }

    public String analyzePerformance(BitrixSendRequestDto request) {
        String report = getData(request);
        if (report.isBlank()) {
            return "Нет данных для анализа за выбранный период.";
        }
        return chatGptService.send(prompt + "\n" + report);
    }
}

package com.teamt.dir.service.AiService;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.amocrm.AmoWinLosePipelineStatusDto;
import com.teamt.dir.dto.amocrm.AmoRevenueTargetDto;
import com.teamt.dir.dto.amocrm.AmoSendRequest;
import com.teamt.dir.dto.amocrm.Pipeline;
import com.teamt.dir.dto.amocrm.RequestAmoDto;
import com.teamt.dir.dto.amocrm.UserDto;
import com.teamt.dir.service.ChatGptService;
import com.teamt.dir.service.report.EmployeeReportFormatter;
import com.teamt.dir.service.amo.AmoApiService;
import com.teamt.dir.service.amo.AmoApiSalesPipelinesMetricsService;
import com.teamt.dir.service.amo.AmoEmployeePerformanceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AmoAiService {

    private static final String AMO_API_URL = "https://%s.amocrm.ru/api/v4";

    private final String prompt;
    private final ChatGptService chatGptService;
    private final EmployeeReportFormatter formatter;
    private final AmoEmployeePerformanceService amoEmployeePerformanceService;
    private final AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService;
    private final AmoApiService amoApiService;

    public AmoAiService(
            @Value("${app.prompt}") String prompt,
            ChatGptService chatGptService,
            EmployeeReportFormatter formatter,
            AmoEmployeePerformanceService amoEmployeePerformanceService,
            AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService,
            AmoApiService amoApiService
    ) {
        this.prompt = prompt;
        this.chatGptService = chatGptService;
        this.formatter = formatter;
        this.amoEmployeePerformanceService = amoEmployeePerformanceService;
        this.amoApiSalesPipelinesMetricsService = amoApiSalesPipelinesMetricsService;
        this.amoApiService = amoApiService;
    }

    public String send(AmoSendRequest dto) {
        return chatGptService.send(getPrompt(dto));
    }

    public String getPrompt(AmoSendRequest dto) {
        return prompt + "\n" + getData(dto);
    }

    public String getData(AmoSendRequest dto) {
        return formatter.format(getEmployeePerformance(dto));
    }

    public List<Pipeline> amoPipelines(RequestAmoDto dto) {
        return amoApiSalesPipelinesMetricsService
                .getAllPipelines(dto.getDomain(), dto.getKey())
                .getEmbedded()
                .getPipelines()
                .stream()
                .filter(x -> Boolean.FALSE.equals(x.getIsArchive()))
                .toList();
    }

    public List<UserDto> getUsers(RequestAmoDto dto) {
        return amoApiService.getAllUsers(
                String.format(AMO_API_URL, dto.getDomain()),
                dto.getKey()
        );
    }

    private List<EmployeePerformanceDto> getEmployeePerformance(AmoSendRequest dto) {
        AmoRevenueTargetDto targetDto = dto.getTargetDto();
        List<AmoWinLosePipelineStatusDto> winLoseDtoList = dto.getWinLoseDtoList();

        return amoEmployeePerformanceService.build(
                String.format(AMO_API_URL, targetDto.domain()),
                targetDto.key(),
                targetDto.startDate(),
                targetDto.endDate(),
                targetDto.targetRevenue(),
                winLoseDtoList
        );
    }
}

package com.teamt.dir.service.AiService;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.bitrix.BitrixRevenueTargetDto;
import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.service.ChatGptService;
import com.teamt.dir.service.bitrix.BitrixEmployeePerformanceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BitrixAiService extends AbstractAiService {

    private final BitrixEmployeePerformanceService bitrixEmployeePerformanceService;

    public BitrixAiService(
            @Value("${app.prompt}") String prompt,
            ChatGptService chatGptService,
            BitrixEmployeePerformanceService bitrixEmployeePerformanceService
    ) {
        super(prompt, chatGptService);
        this.bitrixEmployeePerformanceService = bitrixEmployeePerformanceService;
    }
//
//    public String send(BitrixRevenueTargetDto dto) {
//        return chatGptService.send(getPrompt(dto));
//    }

    //    public String getPrompt(BitrixRevenueTargetDto dto) {
//        List<EmployeePerformanceDto> employees = bitrixEmployeePerformanceService.build(
//                dto.url(),
//                dto.startDate(),
//                dto.endDate(),
//                dto.targetRevenue()
//        );
//
//        return buildPrompt(employees);
//    }
//
    public String getData(BitrixSendRequestDto bitrixSendRequestDto) {
        List<EmployeePerformanceDto> employees = bitrixEmployeePerformanceService.build(
                bitrixSendRequestDto

        );

        return convertToText(employees);
    }


}
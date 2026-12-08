package com.teamt.dir.controller;

import com.teamt.dir.dto.bitrix.BitrixRevenueTargetDto;
import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.service.AiService.BitrixAiService;
import com.teamt.dir.service.bitrix.BitrixApiService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/ai/bitrix")
@CrossOrigin(origins = "*")
public class BitrixDirectorController {
    private final BitrixAiService aiService;


    //    @PostMapping("/effective")
//    @Operation(summary = "Оценка эффективности всех сотрудников")
//    public String bitrixSend(@Parameter(description = "Период расчета и целевая выручка по каждому менеджеру") @RequestBody BitrixRevenueTargetDto dto) {
//        return aiService.send(dto);
//    }
//
//    @PostMapping("/user")
//    @Operation(summary = "Получение всех сотрудников")
//    public List<BitrixUserDto> getUsers(@Parameter(description = "WebHook url") @RequestBody RequestWebHookDto requestWebHookDto) {
//        return bitrixApiService.getAllUsers(requestWebHookDto.getWebhook());
//    }
//
//
//
//
//
//
//
//
    @PostMapping("/data")
    @Hidden
    @Operation(summary = "Получение промта для отправки")
    public String getPrompt(@Parameter(description = "Период расчета , целевая выручка по каждому менеджеру") @RequestBody BitrixSendRequestDto dto) {
        return aiService.getData(dto);
    }

}


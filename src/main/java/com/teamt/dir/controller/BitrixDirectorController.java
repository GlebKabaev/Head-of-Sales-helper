package com.teamt.dir.controller;

import com.teamt.dir.dto.RequestWebHookDto;
import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.dto.bitrix.BitrixUserDto;
import com.teamt.dir.service.AiService.BitrixAiService;
import com.teamt.dir.service.bitrix.BitrixApiService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai/bitrix")
@CrossOrigin(origins = "*")
public class BitrixDirectorController {
    private final BitrixAiService aiService;
    private final BitrixApiService bitrixApiService;

    @PostMapping("/user")
    @Operation(summary = "Получение сотрудников для выбора участников отчёта")
    public List<BitrixUserDto> getUsers(@RequestBody RequestWebHookDto request) {
        if (request.getWebhook() == null || request.getWebhook().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите вебхук Битрикс24");
        }
        return bitrixApiService.getAllUsers(request.getWebhook());
    }

    @PostMapping("/data")
    @Hidden
    @Operation(summary = "Получение отчёта по сотрудникам")
    public String getData(@Parameter(description = "Период расчёта и целевая выручка по каждому менеджеру") @RequestBody BitrixSendRequestDto dto) {
        return aiService.getData(dto);
    }

    @PostMapping("/effective")
    @Operation(summary = "Получение анализа эффективности сотрудников Битрикс24")
    public String analyzePerformance(@RequestBody BitrixSendRequestDto request) {
        return aiService.analyzePerformance(request);
    }

}

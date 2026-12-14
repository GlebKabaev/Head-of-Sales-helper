package com.teamt.dir.controller;

import com.teamt.dir.dto.bitrix.BitrixSendRequestDto;
import com.teamt.dir.service.AiService.BitrixAiService;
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

    @PostMapping("/data")
    @Hidden
    @Operation(summary = "Получение отчёта по сотрудникам")
    public String getData(@Parameter(description = "Период расчёта и целевая выручка по каждому менеджеру") @RequestBody BitrixSendRequestDto dto) {
        return aiService.getData(dto);
    }

}

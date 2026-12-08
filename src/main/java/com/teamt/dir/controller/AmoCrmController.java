package com.teamt.dir.controller;

import com.teamt.dir.dto.amocrm.*;
import com.teamt.dir.service.AiService.AmoAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/ai/amo")
@CrossOrigin(origins = "*")
public class AmoCrmController {
    private final AmoAiService aiService;

    @PostMapping("/effective")
    @Operation(summary = "Оценка эффективности всех сотрудников")
    public String amoSend(@Parameter(description = "Период расчета и целевая выручка по каждому менеджеру") @RequestBody AmoSendRequest dto) {
        return aiService.send(dto);
    }

    @PostMapping("/user")
    @Operation(summary = "Получение всех сотрудников")
    public List<UserDto> getUsers(@Parameter(description = "ключ +базовый url ") @RequestBody RequestAmoDto amoDto) {
        return aiService.getUsers(amoDto);
    }

    @PostMapping("/pipeline")
    @Operation(summary = "Получение всех воронок и их статусов")
    public List<Pipeline> pipelineDto(@RequestBody RequestAmoDto requestAmoDto) {
        return aiService.amoPipelines(requestAmoDto);
    }

    @PostMapping("/data")
    @Operation(summary = "Получение данных для анализа")
    public String getData(@Parameter(description = "Период расчета и целевая выручка по каждому менеджеру вместе с массивом ") @RequestBody AmoSendRequest dto) {
        return aiService.getData(dto);
    }

}


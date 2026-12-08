package com.teamt.dir.dto.bitrix;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record BitrixRevenueTargetDto(
        @Schema(description = "Webhook Url", example = "https://b24-zbln3j.bitrix24.ru/rest/1/qw12ertyas3dfgh4")
        String url,
        @Schema(
                description = "Дата начала периода, за который установлены целевые показатели выручки",
                example = "2026-01-12",
                type = "string",
                format = "date"
        )
        LocalDate startDate,
        @Schema(
                description = "Дата окончания периода, за который установлены целевые показатели выручки",
                example = "2026-02-18",
                type = "string",
                format = "date"
        )
        LocalDate endDate,
        @Schema(
                description = "Целевая выручка по каждому менеджеру (или подразделению), где ключ — идентификатор (например, ID менеджера), значение — сумма в валюте",
                example = "{ \"1\": 12500.00, \"15\": 18750.50, \"17\": 22000.75 }",
                implementation = Map.class
        )
        Map<Long, BigDecimal> targetRevenue
) {
}
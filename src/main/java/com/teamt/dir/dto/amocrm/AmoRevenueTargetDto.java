package com.teamt.dir.dto.amocrm;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record AmoRevenueTargetDto(
        @Schema(description = "Домен в amoCRM", example = "domain")
        String domain,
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
        Map<Long, BigDecimal> targetRevenue,
        @Schema(
                description = "Долгосрочный ключ ",
                example = "{87b623859b6nv934018610987bd5xc8o2356b48723698765v19b78cb4x7632578465v987262252242228c22272g2224u235i1757c}"
        )
        String key
) {
}
package com.teamt.dir.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@ToString
public class SalesPipelinesMetricsDto {
    private String productName;

    private Integer totalLeadsCreated; // Кол-во созданных лидов (где createdBy == employeeId)
    private Integer activeDealsCount;  // Активные сделки (незавершенные leads с responsibleUserId == employeeId)
    private Integer wonDealsCount;     // Выигранные сделки (closed с положительным status)
    private Integer lostDealsCount;    // Проигранные сделки (closed с lossReasonId)

    private Double winRate;        // % выигрыша (wonDealsCount / (wonDealsCount + lostDealsCount) * 100)
    private Double conversionRate; // Конверсия (wonDealsCount / totalLeadsCreated * 100)

    // ✅ Новое поле: выручка по воронке (сумма price выигранных сделок в этой воронке)
    private BigDecimal pipelineRevenue;

    private Map<String, Double> stageConversionRate;
    private BigDecimal avgDealAmount;

    private Map<String, Double> rejectionReasonsStats;
}

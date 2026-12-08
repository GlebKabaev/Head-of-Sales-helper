package com.teamt.dir.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@ToString
public class EmployeePerformanceDto {
    private Long employeeId;
    private String fullName;

    private LocalDate startDate;
    private LocalDate endDate;

    // employee-level финансы (✅ totalRevenue будет суммой по списку воронок)
    private BigDecimal totalRevenue;
    private BigDecimal targetRevenue;
    private Double quotaAchievementPercentage;

    // активности
    private Long totalTasksCompleted;
    private Map<String, Integer> everyTaskCount;
    private Long overdueTasksCount;

    private Integer staleLeadsOverTwoWeeks; // TODO
    private Integer staleLeadsOverMonth;    // TODO

    // скорость
    private Double avgResponseTimeHours;
    private Double avgDealCycleDays;
    private Double avgTaskCompletionTimeHours;

    // сущности
    private Integer newContactsCreated;
    private Integer newCompaniesCreated;

    // ✅ всё по воронкам живёт здесь
    private List<SalesPipelinesMetricsDto> salesPipelinesMetrics;
    private Double avgDealsAdded;
}

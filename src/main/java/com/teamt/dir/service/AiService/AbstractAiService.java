package com.teamt.dir.service.AiService;


import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.SalesPipelinesMetricsDto;
import com.teamt.dir.service.ChatGptService;
import org.springframework.beans.factory.annotation.Value;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;

public abstract class AbstractAiService {

    protected final String prompt;
    protected final ChatGptService chatGptService;

    protected AbstractAiService(
            @Value("${app.prompt}") String prompt,
            ChatGptService chatGptService
    ) {
        this.prompt = prompt;
        this.chatGptService = chatGptService;
    }

    protected String buildPrompt(List<EmployeePerformanceDto> employees) {
        return prompt + "\n" + convertToText(employees);
    }

    protected String sendToAi(List<EmployeePerformanceDto> employees) {
        return chatGptService.send(buildPrompt(employees));
    }

    protected String convertToText(List<EmployeePerformanceDto> emps) {
        if (emps == null || emps.isEmpty()) {
            return "";
        }

        final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        final Locale LOCALE = Locale.US;

        StringJoiner result = new StringJoiner("\n\n---\n\n");

        for (EmployeePerformanceDto emp : emps) {
            StringBuilder sb = new StringBuilder();

            sb.append("## ").append(emp.getFullName() != null ? emp.getFullName() : "Без имени")
                    .append("\n\n")
                    .append("**ID:** `").append(emp.getEmployeeId() != null ? emp.getEmployeeId() : "—").append("`")
                    .append("\n\n");

            sb.append("**Период аналитики:** ")
                    .append(emp.getStartDate() != null ? emp.getStartDate().format(DATE_FORMATTER) : "—")
                    .append(" — ")
                    .append(emp.getEndDate() != null ? emp.getEndDate().format(DATE_FORMATTER) : "—")
                    .append("\n\n");

            sb.append("### Финансы\n")
                    .append("- **Общая выручка:** ").append(emp.getTotalRevenue() != null ? emp.getTotalRevenue() : "—").append("\n")
                    .append("- **План продаж:** ").append(emp.getTargetRevenue() != null ? emp.getTargetRevenue() : "—").append("\n")
                    .append("- **Выполнение плана:** ")
                    .append(emp.getQuotaAchievementPercentage() != null
                            ? String.format(LOCALE, "%.2f%%", emp.getQuotaAchievementPercentage())
                            : "—")
                    .append("\n\n");

            sb.append("### Воронки (метрики по pipeline)\n");
            List<SalesPipelinesMetricsDto> pipelines = emp.getSalesPipelinesMetrics();

            if (pipelines == null || pipelines.isEmpty()) {
                sb.append("- _нет данных по воронкам_\n\n");
            } else {
                for (int idx = 0; idx < pipelines.size(); idx++) {
                    SalesPipelinesMetricsDto p = pipelines.get(idx);

                    sb.append("#### ").append(idx + 1).append(") ")
                            .append(p.getProductName() != null ? p.getProductName() : "Без названия")
                            .append("\n");

                    sb.append("- **Выручка:** ").append(p.getPipelineRevenue() != null ? p.getPipelineRevenue() : "0").append("\n")
                            .append("- **Создано лидов:** ").append(p.getTotalLeadsCreated() != null ? p.getTotalLeadsCreated() : 0).append("\n")
                            .append("- **Активные сделки:** ").append(p.getActiveDealsCount() != null ? p.getActiveDealsCount() : 0).append("\n")
                            .append("- **Выигранные сделки:** ").append(p.getWonDealsCount() != null ? p.getWonDealsCount() : 0).append("\n")
                            .append("- **Проигранные сделки:** ").append(p.getLostDealsCount() != null ? p.getLostDealsCount() : 0).append("\n")
                            .append("- **WinRate:** ").append(p.getWinRate() != null ? String.format(LOCALE, "%.2f%%", p.getWinRate()) : "0.00%").append("\n")
                            .append("- **Конверсия:** ").append(p.getConversionRate() != null ? String.format(LOCALE, "%.2f%%", p.getConversionRate()) : "0.00%").append("\n")
                            .append("- **Средний чек:** ").append(p.getAvgDealAmount() != null ? p.getAvgDealAmount() : "—").append("\n");

                    Map<String, Double> stages = p.getStageConversionRate();
                    if (stages == null || stages.isEmpty()) {
                        sb.append("- **Этапы:** _нет данных_\n");
                    } else {
                        List<Map.Entry<String, Double>> nonZeroStages = stages.entrySet().stream()
                                .filter(e -> e.getValue() != null && e.getValue() > 0)
                                .toList();

                        if (nonZeroStages.isEmpty()) {
                            sb.append("- **Этапы:** _нет данных_\n");
                        } else {
                            sb.append("- **Этапы (лидов на этапе):**\n");
                            for (Map.Entry<String, Double> e : nonZeroStages) {
                                double v = e.getValue();
                                String formattedCount = (Math.floor(v) == v)
                                        ? String.valueOf((long) v)
                                        : String.format(LOCALE, "%.2f", v);

                                sb.append("  - ").append(e.getKey()).append(": ").append(formattedCount).append("\n");
                            }
                        }
                    }

                    Map<String, Double> reasons = p.getRejectionReasonsStats();
                    if (reasons == null || reasons.isEmpty()) {
                        sb.append("- **Причины отказа:** _нет данных_\n");
                    } else {
                        List<Map.Entry<String, Double>> nonZero = reasons.entrySet().stream()
                                .filter(e -> e.getValue() != null && e.getValue() > 0)
                                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                                .toList();

                        if (nonZero.isEmpty()) {
                            sb.append("- **Причины отказа:** _нет данных_\n");
                        } else {
                            sb.append("- **Причины отказа:**\n");
                            for (Map.Entry<String, Double> e : nonZero) {
                                sb.append("  - ").append(e.getKey())
                                        .append(": ")
                                        .append(String.format(LOCALE, "%.2f%%", e.getValue()))
                                        .append("\n");
                            }
                        }
                    }

                    sb.append("\n");
                }
            }

            sb.append("### Активность\n")
                    .append("- **Завершено задач:** ").append(emp.getTotalTasksCompleted() != null ? emp.getTotalTasksCompleted() : 0).append("\n")
                    .append("- **Просроченные задачи:** ").append(emp.getOverdueTasksCount() != null ? emp.getOverdueTasksCount() : 0).append("\n")
                    .append("- **Простаивающих лидов (более двух недель):** ").append(emp.getStaleLeadsOverTwoWeeks() != null ? emp.getStaleLeadsOverTwoWeeks() : 0).append("\n")
                    .append("- **Простаивающих лидов (более месяца):** ").append(emp.getStaleLeadsOverMonth() != null ? emp.getStaleLeadsOverMonth() : 0).append("\n");

            Map<String, Integer> taskCounts = emp.getEveryTaskCount();
            if (taskCounts == null || taskCounts.isEmpty()
                    || taskCounts.values().stream().noneMatch(v -> v != null && v > 0)) {
                sb.append("- **Задачи по типам:** _нет данных_\n\n");
            } else {
                sb.append("- **Тип завершенных задач:**\n");
                for (Map.Entry<String, Integer> e : taskCounts.entrySet()) {
                    Integer cnt = e.getValue();
                    if (cnt == null || cnt <= 0) continue;
                    sb.append("  - ").append(e.getKey()).append(": ").append(cnt).append("\n");
                }
                sb.append("\n");
            }

            sb.append("### Создано сущностей\n")
                    .append("- **Контакты:** ").append(emp.getNewContactsCreated() != null ? emp.getNewContactsCreated() : 0).append("\n")
                    .append("- **Компании:** ").append(emp.getNewCompaniesCreated() != null ? emp.getNewCompaniesCreated() : 0).append("\n")
                    .append("- **Среднее число добавленных сделок в день:** ")
                    .append(emp.getAvgDealsAdded() != null ? String.format(LOCALE, "%.2f", emp.getAvgDealsAdded()) : "—")
                    .append("\n");

            result.add(sb.toString().trim());
        }

        return result.toString();
    }
}
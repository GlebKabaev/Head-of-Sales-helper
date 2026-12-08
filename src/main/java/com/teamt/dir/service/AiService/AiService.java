package com.teamt.dir.service.AiService;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.amocrm.AmoWinLosePipelineStatusDto;
import com.teamt.dir.dto.amocrm.*;
import com.teamt.dir.dto.bitrix.BitrixRevenueTargetDto;
import com.teamt.dir.service.ChatGptService;
import com.teamt.dir.service.amo.AmoApiService;
import com.teamt.dir.service.amo.AmoApiSalesPipelinesMetricsService;
import com.teamt.dir.service.amo.AmoEmployeePerformanceService;
import com.teamt.dir.service.bitrix.BitrixEmployeePerformanceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.teamt.dir.dto.SalesPipelinesMetricsDto;


import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;


//TODO:распараллелить обращение к api
@Service
public class AiService {
    private final String prompt;
    private final ChatGptService chatGptService;
    private final BitrixEmployeePerformanceService bitrixEmployeePerformanceService;
    private final AmoEmployeePerformanceService amoEmployeePerformanceService;
    private final AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService;
    private final String url = "https://%s.amocrm.ru/api/v4";
    private final AmoApiService amoApiService;

    public AiService(@Value("${app.prompt}") String prompt, ChatGptService chatGptService, BitrixEmployeePerformanceService employeePerformanceService, AmoEmployeePerformanceService amoEmployeePerformanceService, AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService, AmoApiService amoApiService) {
        this.prompt = prompt;
        this.chatGptService = chatGptService;
        this.bitrixEmployeePerformanceService = employeePerformanceService;
        this.amoEmployeePerformanceService = amoEmployeePerformanceService;
        this.amoApiSalesPipelinesMetricsService = amoApiSalesPipelinesMetricsService;
        this.amoApiService = amoApiService;

    }


//    public String bitrixSend(BitrixRevenueTargetDto dto) {
//
//        return chatGptService.send(getPrompt(dto));
//    }

//    public String getPrompt(BitrixRevenueTargetDto dto) {
//
//        List<EmployeePerformanceDto> emps = bitrixEmployeePerformanceService.build(dto.url(), dto.startDate(), dto.endDate(), dto.targetRevenue());
//
//        return prompt + "\n" + convertToText(emps);
//    }

    public String amoSend(AmoSendRequest dto) {


        return chatGptService.send(getPrompt(dto));
    }

    public String getData(AmoSendRequest amoSendRequestDto) {
        AmoRevenueTargetDto dto = amoSendRequestDto.getTargetDto();
        List<AmoWinLosePipelineStatusDto> winLosePipelineStatusDto = amoSendRequestDto.getWinLoseDtoList();
        List<EmployeePerformanceDto> emps = amoEmployeePerformanceService.build(String.format(url, dto.domain()), dto.key(), dto.startDate(), dto.endDate(), dto.targetRevenue(), winLosePipelineStatusDto);
        return convertToText(emps);
    }

    public String getPrompt(AmoSendRequest amoSendRequestDto) {
        return prompt + "\n" + getData(amoSendRequestDto);
    }

    public List<Pipeline> amoPipelines(RequestAmoDto dto) {
        return amoApiSalesPipelinesMetricsService.getAllPipelines(dto.getDomain(), dto.getKey()).getEmbedded().getPipelines().stream()
                .filter(x -> x.getIsArchive().equals(false)).toList();

    }

    public List<UserDto> getUsers(RequestAmoDto dto) {
        return amoApiService.getAllUsers(String.format(url, dto.getDomain()), dto.getKey());
    }


    private String convertToText(List<EmployeePerformanceDto> emps) {
        if (emps == null || emps.isEmpty()) {
            return "";
        }

        final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        final java.util.Locale LOCALE = java.util.Locale.US;

        StringJoiner result = new StringJoiner("\n\n---\n\n"); // разделитель между сотрудниками

        for (EmployeePerformanceDto emp : emps) {
            StringBuilder sb = new StringBuilder();

            // Заголовок сотрудника
            sb.append("## ").append(emp.getFullName() != null ? emp.getFullName() : "Без имени")
                    .append("\n\n")
                    .append("**ID:** `").append(emp.getEmployeeId() != null ? emp.getEmployeeId() : "—").append("`")
                    .append("\n\n");

            // Период
            sb.append("**Период аналитики:** ")
                    .append(emp.getStartDate() != null ? emp.getStartDate().format(DATE_FORMATTER) : "—")
                    .append(" — ")
                    .append(emp.getEndDate() != null ? emp.getEndDate().format(DATE_FORMATTER) : "—")
                    .append("\n\n");

            // Финансы
            sb.append("### Финансы\n")
                    .append("- **Общая выручка:** ").append(emp.getTotalRevenue() != null ? emp.getTotalRevenue() : "—").append("\n")
                    .append("- **План продаж:** ").append(emp.getTargetRevenue() != null ? emp.getTargetRevenue() : "—").append("\n")
                    .append("- **Выполнение плана:** ")
                    .append(emp.getQuotaAchievementPercentage() != null
                            ? String.format(LOCALE, "%.2f%%", emp.getQuotaAchievementPercentage())
                            : "—")
                    .append("\n\n");

            // Воронки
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
                            .append("- **Выигранные лиды:** ").append(p.getWonDealsCount() != null ? p.getWonDealsCount() : 0).append("\n")
                            .append("- **Проигранные:** ").append(p.getLostDealsCount() != null ? p.getLostDealsCount() : 0).append("\n")
                            .append("- **WinRate:** ").append(p.getWinRate() != null ? String.format(LOCALE, "%.2f%%", p.getWinRate()) : "0.00%").append("\n")
                            .append("- **Конверсия:** ").append(p.getConversionRate() != null ? String.format(LOCALE, "%.2f%%", p.getConversionRate()) : "0.00%").append("\n")
                            .append("- **Средний чек:** ").append(p.getAvgDealAmount() != null ? p.getAvgDealAmount() : "—").append("\n");

                    // Этапы (лидов на этапе)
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

                    // Причины отказа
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

            // Активность
            sb.append("### Активность\n")
                    .append("- **Завершено задач:** ").append(emp.getTotalTasksCompleted() != null ? emp.getTotalTasksCompleted() : 0).append("\n")
                    .append("- **Просроченные задачи:** ").append(emp.getOverdueTasksCount() != null ? emp.getOverdueTasksCount() : 0).append("\n")
                    .append("- **Простаивающих лидов (более двух недель):** ").append(emp.getStaleLeadsOverTwoWeeks() != null ? emp.getStaleLeadsOverTwoWeeks() : 0).append("\n")
                    // ⚠️ у тебя тут было два раза getStaleLeadsOverTwoWeeks()
                    .append("- **Простаивающих лидов (более месяца):** ").append(emp.getStaleLeadsOverTwoWeeks() != null ? emp.getStaleLeadsOverTwoWeeks() : 0).append("\n");

            // Типы задач (> 0)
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

            // Создано сущностей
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

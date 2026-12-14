package com.teamt.dir.controller.diagnostics;

import com.teamt.dir.dto.amocrm.*;
import com.teamt.dir.service.amo.AmoApiSalesPipelinesMetricsService;
import com.teamt.dir.service.amo.AmoApiService;
import io.swagger.v3.oas.annotations.Hidden;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test/amo")
@Hidden
public class AmoDiagnosticsController {

    private final AmoApiService amoApiService;
    private final AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService;

    @PostMapping("/users")
    public List<UserDto> users(@RequestBody RequestAmoDto requestAmoDto) {
        return amoApiService.getAllUsers(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    /**
     * Все сделки, созданные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/leads/created")
    public List<LeadDto> amoLeadsCreated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L; // 2025-01-15 00:00:00 (пример)
        long to = 1797638399L; // 2026-12-18 23:59:59 (пример)
        return amoApiService.getLeadsCreatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Все сделки, закрытые в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/leads/closed")
    public List<LeadDto> amoLeadsClosed(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getLeadsUpdatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Все задачи, измененные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/tasks/updated")
    public List<TaskDto> amoTasksUpdated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getTasksUpdatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Все открытые задачи (is_completed=0).
     */
    @PostMapping("/tasks/open")
    public List<TaskDto> amoOpenTasks(@RequestBody RequestAmoDto requestAmoDto) {
        return amoApiService.getOpenTasks(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    /**
     * Контакты, созданные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/contacts/created")
    public List<ContactDto> amoContactsCreated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getContactsCreatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Компании, созданные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/companies/created")
    public List<CompanyDto> amoCompaniesCreated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getCompaniesCreatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    @PostMapping("/pipeline")
    public PipelineDto pipelineDto(@RequestBody RequestAmoDto requestAmoDto) {

        return amoApiSalesPipelinesMetricsService.getAllPipelines(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    @PostMapping("/tasks")
    public AmoTaskTypeDto amoTaskTypeDto(@RequestBody RequestAmoDto requestAmoDto) {
        return amoApiService.getTaskTypes(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    @PostMapping("/loss")
    public List<LossReasonDto> lossReasons(@RequestBody RequestAmoDto requestAmoDto) {

        return amoApiSalesPipelinesMetricsService.getAllLossReasons(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    @PostMapping("/leadsbefore")
    public List<LeadDto> leadsBefore(@RequestBody RequestAmoDto requestAmoDto) {
        long cutoff = Instant.now().minus(14, ChronoUnit.DAYS).getEpochSecond();
        List<AmoWinLosePipelineStatusDto> winLoseDtoList = List.of(
                AmoWinLosePipelineStatusDto.builder()
                        .pipelineId(24354L)
                        .loseStatusId(143L)
                        .winStatusId(10643059L)
                        .build(),
                AmoWinLosePipelineStatusDto.builder()
                        .pipelineId(8762926L)
                        .loseStatusId(143L)
                        .winStatusId(70905462L)
                        .build(),
                AmoWinLosePipelineStatusDto.builder()
                        .pipelineId(7926586L)
                        .loseStatusId(143L)
                        .winStatusId(65124118L)
                        .build(),
                AmoWinLosePipelineStatusDto.builder()
                        .pipelineId(4918624L)
                        .loseStatusId(143L)
                        .winStatusId(44497933L)
                        .build()
        );

        return amoApiService.getNotClosedLeadsUpdatedAtBefore(requestAmoDto.getDomain(), requestAmoDto.getKey(), cutoff, 3638877, winLoseDtoList);

    }
    @PostMapping("/statuses")
    public List<StatusDto> stats(@RequestBody RequestAmoDto requestAmoDto) {

        return amoApiService.getAllStatuses(requestAmoDto.getDomain(), requestAmoDto.getKey());

    }
}

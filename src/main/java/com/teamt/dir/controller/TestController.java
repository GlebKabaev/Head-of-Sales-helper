package com.teamt.dir.controller;

import com.teamt.dir.dto.EmployeePerformanceDto;
import com.teamt.dir.dto.RequestWebHookDto;
import com.teamt.dir.dto.amocrm.AmoWinLosePipelineStatusDto;
import com.teamt.dir.dto.amocrm.RequestAmoDto;
import com.teamt.dir.dto.bitrix.*;
import com.teamt.dir.dto.bitrix.BitrixRevenueTargetDto;
import com.teamt.dir.dto.amocrm.*;
import com.teamt.dir.service.amo.AmoApiService;
import com.teamt.dir.service.bitrix.BitrixApiService;
import com.teamt.dir.service.bitrix.BitrixEmployeePerformanceService;
import com.teamt.dir.service.amo.AmoApiSalesPipelinesMetricsService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
@Hidden
public class TestController {

    private final BitrixApiService bitrixApiService;
    private final BitrixEmployeePerformanceService employeePerformanceService;
    private final AmoApiService amoApiService;
    private final AmoApiSalesPipelinesMetricsService amoApiSalesPipelinesMetricsService;

    // ---------------- BITRIX ----------------

//    @PostMapping("/bitrix/tst")
//    public List<EmployeePerformanceDto> test(@RequestBody BitrixRevenueTargetDto dto) {
//        return employeePerformanceService.build(dto.url(), dto.startDate(), dto.endDate(), dto.targetRevenue());
//    }

    @PostMapping("/bitrix/user")
    public List<BitrixUserDto> get(@RequestBody RequestWebHookDto requestWebHookDto) {
        return bitrixApiService.getAllUsers(requestWebHookDto.getWebhook());
    }

    @PostMapping("/bitrix/deal/{id}")
    public List<BitrixDealDto> deal(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2025-01-15T00:00:00+03:00");
        OffsetDateTime e = OffsetDateTime.parse("2027-01-17T23:59:59+03:00");
        return bitrixApiService.getAllDealByUserId(requestWebHookDto.getWebhook(), id, s, e);
    }

    @PostMapping("/bitrix/lead/{id}")
    public List<BitrixLeadDto> lead(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2025-01-15T00:00:00+03:00");
        OffsetDateTime e = OffsetDateTime.parse("2027-01-17T23:59:59+03:00");
        return bitrixApiService.getAllLeadByUserId(requestWebHookDto.getWebhook(), id, s, e);
    }

    @PostMapping("/bitrix/contact/{id}")
    public List<BitrixContactDto> contact(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        return bitrixApiService.getAllContactByUserId(requestWebHookDto.getWebhook(), id);
    }

    @PostMapping("/bitrix/company/{id}")
    public List<BitrixCompanyDto> company(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2025-01-15T00:00:00+03:00");
        OffsetDateTime e = OffsetDateTime.parse("2027-01-17T23:59:59+03:00");
        return bitrixApiService.getAllCompanyByUserId(requestWebHookDto.getWebhook(), id, s, e);
    }

    @PostMapping("/bitrix/task/{id}")
    public List<BitrixTaskDto> task(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2026-01-16T20:41:59+03:00");
        return bitrixApiService.getAllTaskByUserId(requestWebHookDto.getWebhook(), id, s);
    }

//    @PostMapping("/bitrix/activity/{id}")
//    public List<BitrixActivityDto> activity(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
//        return bitrixApiService.getAllActivityByUserId(requestWebHookDto.getWebhook(), id);
//    }

    // ---------------- AMO ----------------

    @PostMapping("/amo/users")
    public List<UserDto> users(@RequestBody RequestAmoDto requestAmoDto) {
        return amoApiService.getAllUsers(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    /**
     * Все сделки, созданные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/amo/leads/created")
    public List<LeadDto> amoLeadsCreated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L; // 2025-01-15 00:00:00 (пример)
        long to = 1797638399L; // 2026-12-18 23:59:59 (пример)
        return amoApiService.getLeadsCreatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Все сделки, закрытые в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/amo/leads/closed")
    public List<LeadDto> amoLeadsClosed(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getLeadsUpdatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Все задачи, измененные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/amo/tasks/updated")
    public List<TaskDto> amoTasksUpdated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getTasksUpdatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Все открытые задачи (is_completed=0).
     */
    @PostMapping("/amo/tasks/open")
    public List<TaskDto> amoOpenTasks(@RequestBody RequestAmoDto requestAmoDto) {
        return amoApiService.getOpenTasks(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    /**
     * Контакты, созданные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/amo/contacts/created")
    public List<ContactDto> amoContactsCreated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getContactsCreatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    /**
     * Компании, созданные в период.
     * from/to — unix timestamp (seconds).
     */
    @PostMapping("/amo/companies/created")
    public List<CompanyDto> amoCompaniesCreated(@RequestBody RequestAmoDto requestAmoDto) {
        long from = 1736899200L;
        long to = 1797638399L;
        return amoApiService.getCompaniesCreatedAtBetween(requestAmoDto.getDomain(), requestAmoDto.getKey(), from, to);
    }

    @PostMapping("/amo/pipeline")
    public PipelineDto pipelineDto(@RequestBody RequestAmoDto requestAmoDto) {

        return amoApiSalesPipelinesMetricsService.getAllPipelines(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    @PostMapping("/amo/tasks")
    public AmoTaskTypeDto amoTaskTypeDto(@RequestBody RequestAmoDto requestAmoDto) {
        return amoApiService.getTaskTypes(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    @PostMapping("/amo/loss")
    public List<LossReasonDto> lossReasons(@RequestBody RequestAmoDto requestAmoDto) {

        return amoApiSalesPipelinesMetricsService.getAllLossReasons(requestAmoDto.getDomain(), requestAmoDto.getKey());
    }

    @PostMapping("/amo/leadsbefore")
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

        return amoApiService.getNotClosedLeadsUpdatedAtBefore(requestAmoDto.getDomain(), requestAmoDto.getKey(), cutoff, 3638877,winLoseDtoList);

    }
    @PostMapping("/amo/statuses")
    public List<StatusDto> stats(@RequestBody RequestAmoDto requestAmoDto) {

        return amoApiService.getAllStatuses(requestAmoDto.getDomain(), requestAmoDto.getKey());

    }

}

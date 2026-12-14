package com.teamt.dir.controller.diagnostics;

import com.teamt.dir.dto.RequestWebHookDto;
import com.teamt.dir.dto.bitrix.*;
import com.teamt.dir.service.bitrix.BitrixApiService;
import io.swagger.v3.oas.annotations.Hidden;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test/bitrix")
@Hidden
public class BitrixDiagnosticsController {

    private final BitrixApiService bitrixApiService;

    @PostMapping("/user")
    public List<BitrixUserDto> get(@RequestBody RequestWebHookDto requestWebHookDto) {
        return bitrixApiService.getAllUsers(requestWebHookDto.getWebhook());
    }

    @PostMapping("/deal/{id}")
    public List<BitrixDealDto> deal(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2025-01-15T00:00:00+03:00");
        OffsetDateTime e = OffsetDateTime.parse("2027-01-17T23:59:59+03:00");
        return bitrixApiService.getAllDealByUserId(requestWebHookDto.getWebhook(), id, s, e);
    }

    @PostMapping("/lead/{id}")
    public List<BitrixLeadDto> lead(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2025-01-15T00:00:00+03:00");
        OffsetDateTime e = OffsetDateTime.parse("2027-01-17T23:59:59+03:00");
        return bitrixApiService.getAllLeadByUserId(requestWebHookDto.getWebhook(), id, s, e);
    }

    @PostMapping("/contact/{id}")
    public List<BitrixContactDto> contact(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        return bitrixApiService.getAllContactByUserId(requestWebHookDto.getWebhook(), id);
    }

    @PostMapping("/company/{id}")
    public List<BitrixCompanyDto> company(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2025-01-15T00:00:00+03:00");
        OffsetDateTime e = OffsetDateTime.parse("2027-01-17T23:59:59+03:00");
        return bitrixApiService.getAllCompanyByUserId(requestWebHookDto.getWebhook(), id, s, e);
    }

    @PostMapping("/task/{id}")
    public List<BitrixTaskDto> task(@RequestBody RequestWebHookDto requestWebHookDto, @PathVariable("id") Integer id) {
        OffsetDateTime s = OffsetDateTime.parse("2026-01-16T20:41:59+03:00");
        return bitrixApiService.getAllTaskByUserId(requestWebHookDto.getWebhook(), id, s);
    }
}

package com.teamt.dir.service.bitrix;

import com.teamt.dir.DirectorApplication;
import com.teamt.dir.dto.bitrix.*;
import com.teamt.dir.service.AiService.BitrixAiService;
import com.teamt.dir.service.ChatGptService;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = DirectorApplication.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "app.prompt=test prompt"
})
class BitrixAiServiceIntegrationTest {

    @Value("${my.webhook:}")
    private String webhook;

    @Autowired
    private BitrixAiService bitrixAiService;

    @Autowired
    private BitrixApiService bitrixApiService;

    @MockitoBean
    private ChatGptService chatGptService;

    @Test
    @DisplayName("Smoke: BitrixAiService.getData")
    void getData_smoke() {
        assumeWebhookFilled();

        Long userId1 = 15452L;
        Long userId2 = 34280L;

        BitrixRevenueTargetDto dto = new BitrixRevenueTargetDto(
                webhook,
                LocalDate.now(ZoneOffset.UTC).minusDays(10),
                LocalDate.now(ZoneOffset.UTC),
                Map.of(userId1, BigDecimal.valueOf(100_000),userId2,BigDecimal.valueOf(100_000))
        );
        List<BitrixWinLosePipelineStatusDto> bitrixWinLosePipelineStatusDtoList = List.of(
                BitrixWinLosePipelineStatusDto.builder()
                        .pipelineId(0L)
                        .loseStatusIds(List.of("LOSE", "1", "2", "5", "13", "10", "12"))
                        .winStatusIds(List.of("UC_NG89JD"))
                        .build()
        );

        BitrixSendRequestDto bitrixSendRequestDto = BitrixSendRequestDto.builder()
                .targetDto(dto)
                .winLoseDtoList(bitrixWinLosePipelineStatusDtoList)
                .build();

        String result = assertDoesNotThrow(() -> bitrixAiService.getData(bitrixSendRequestDto));

        assertNotNull(result);

        System.out.println("\n===== BitrixAiService.getData result =====");
        System.out.println(result);
        System.out.println("==========================================\n");
    }

    private void assumeWebhookFilled() {
        Assumptions.assumeTrue(
                !webhook.isBlank(),
                "Заполни my.webhook"
        );
    }

}
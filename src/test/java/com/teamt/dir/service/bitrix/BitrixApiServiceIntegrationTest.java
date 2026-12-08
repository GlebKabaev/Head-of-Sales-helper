package com.teamt.dir.service.bitrix;

import com.teamt.dir.DirectorApplication;
import com.teamt.dir.dto.bitrix.BitrixDealCategoryDto;
import com.teamt.dir.dto.bitrix.BitrixUserDto;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = DirectorApplication.class)
@ActiveProfiles("test")
class BitrixApiServiceIntegrationTest {

    /**
     * Вставь сюда base webhook URL БЕЗ конечного метода.
     *
     * Пример:
     * https://your-domain.bitrix24.ru/rest/1/your_webhook_key
     */
    @Value("${my.webhook:}")
    private String webhook;

    @Autowired
    private BitrixApiService bitrixApiService;

    @Test
    @DisplayName("Smoke: getAllUsers")
    void getAllUsers_smoke() {
        assumeWebhookFilled();

        List<BitrixUserDto> users = assertDoesNotThrow(
                () -> bitrixApiService.getAllUsers(webhook)
        );

        assertNotNull(users);
        printCount("users", users);
    }

    @Test
    @DisplayName("Smoke: getAllUsersById")
    void getAllUsersById_smoke() {
        assumeWebhookFilled();

        Long userId = getAnyUserIdOrSkip();

        List<BitrixUserDto> users = assertDoesNotThrow(
                () -> bitrixApiService.getAllUsersById(webhook, new Long[]{userId})
        );

        assertNotNull(users);
        printCount("users by id", users);
    }

    @Test
    @DisplayName("Smoke: getAllDealByUserId")
    void getAllDealByUserId_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);

        var deals = assertDoesNotThrow(
                () -> bitrixApiService.getAllDealByUserId(webhook, userId, from, to)
        );

        assertNotNull(deals);
        printCount("deals", deals);
    }

//    @Test
//    @DisplayName("Smoke: getAllLeadByUserId")
//    void getAllLeadByUserId_smoke() {
//        assumeWebhookFilled();
//
//        int userId = getAnyUserIdOrSkip().intValue();
//        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
//        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);
//
//        var leads = assertDoesNotThrow(
//                () -> bitrixApiService.getAllLeadByUserId(webhook, userId, from, to)
//        );
//
//        assertNotNull(leads);
//        printCount("leads", leads);
//    }

    @Test
    @DisplayName("Smoke: getAllContactByUserId")
    void getAllContactByUserId_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();

        var contacts = assertDoesNotThrow(
                () -> bitrixApiService.getAllContactByUserId(webhook, userId)
        );

        assertNotNull(contacts);
        printCount("contacts", contacts);
    }

    @Test
    @DisplayName("Smoke: getAllCompanyByUserId")
    void getAllCompanyByUserId_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);

        var companies = assertDoesNotThrow(
                () -> bitrixApiService.getAllCompanyByUserId(webhook, userId, from, to)
        );

        assertNotNull(companies);
        printCount("companies", companies);
    }

    @Test
    @DisplayName("Smoke: getAllTaskByUserId")
    void getAllTaskByUserId_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime closedDate = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);

        var tasks = assertDoesNotThrow(
                () -> bitrixApiService.getAllTaskByUserId(webhook, userId, closedDate)
        );

        assertNotNull(tasks);
        printCount("tasks", tasks);
    }

//    @Test
//    @DisplayName("Smoke: getAllActivityByUserId")
//    void getAllActivityByUserId_smoke() {
//        assumeWebhookFilled();
//
//        int userId = getAnyUserIdOrSkip().intValue();
//
//        var activities = assertDoesNotThrow(
//                () -> bitrixApiService.getAllActivityByUserId(webhook, userId)
//        );
//
//        assertNotNull(activities);
//        printCount("activities", activities);
//    }

    @Test
    @DisplayName("Smoke: getTasksUpdatedAtBetween")
    void getTasksUpdatedAtBetween_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);

        var tasks = assertDoesNotThrow(
                () -> bitrixApiService.getTasksUpdatedAtBetween(webhook, userId, from, to)
        );

        assertNotNull(tasks);
        printCount("tasks updated between", tasks);
    }

    @Test
    @DisplayName("Smoke: getOpenTasks")
    void getOpenTasks_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();

        var tasks = assertDoesNotThrow(
                () -> bitrixApiService.getOpenTasks(webhook, userId)
        );

        assertNotNull(tasks);
        printCount("open tasks", tasks);
    }

    @Test
    @DisplayName("Smoke: getDealsUpdatedAtBetween")
    void getDealsUpdatedAtBetween_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);

        var deals = assertDoesNotThrow(
                () -> bitrixApiService.getDealsUpdatedAtBetween(webhook, userId, from, to)
        );

        assertNotNull(deals);
        printCount("deals updated between", deals);
    }

    @Test
    @DisplayName("Smoke: getNotClosedDealsUpdatedBefore")
    void getNotClosedDealsUpdatedBefore_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime before = OffsetDateTime.now(ZoneOffset.UTC).minusDays(14);

        var deals = assertDoesNotThrow(
                () -> bitrixApiService.getNotClosedDealsUpdatedBefore(webhook, userId, before)
        );

        assertNotNull(deals);
        printCount("not closed deals updated before", deals);
    }

    @Test
    @DisplayName("Smoke: getContactsCreatedAtBetween")
    void getContactsCreatedAtBetween_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);

        var contacts = assertDoesNotThrow(
                () -> bitrixApiService.getContactsCreatedAtBetween(webhook, userId, from, to)
        );

        assertNotNull(contacts);
        printCount("contacts created between", contacts);
    }

    @Test
    @DisplayName("Smoke: getCompaniesCreatedAtBetween")
    void getCompaniesCreatedAtBetween_smoke() {
        assumeWebhookFilled();

        int userId = getAnyUserIdOrSkip().intValue();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);

        var companies = assertDoesNotThrow(
                () -> bitrixApiService.getCompaniesCreatedAtBetween(webhook, userId, from, to)
        );

        assertNotNull(companies);
        printCount("companies created between", companies);
    }

    @Test
    @DisplayName("Smoke: getDealFunnels")
    void getDealFunnels_smoke() {
        assumeWebhookFilled();

        List<BitrixDealCategoryDto> funnels = assertDoesNotThrow(
                () -> bitrixApiService.getDealFunnels(webhook)
        );

        assertNotNull(funnels);
        printCount("funnels", funnels);
    }

    @Test
    @DisplayName("Smoke: getDealStagesByCategoryId default")
    void getDealStagesByCategoryId_default_smoke() {
        assumeWebhookFilled();

        var stages = assertDoesNotThrow(
                () -> bitrixApiService.getDealStagesByCategoryId(webhook, 0)
        );

        assertNotNull(stages);
        printCount("default funnel stages", stages);
    }

    @Test
    @DisplayName("Smoke: getDealStagesByCategoryId first funnel")
    void getDealStagesByCategoryId_firstFunnel_smoke() {
        assumeWebhookFilled();

        List<BitrixDealCategoryDto> funnels = bitrixApiService.getDealFunnels(webhook);
        Assumptions.assumeFalse(funnels.isEmpty(), "В Bitrix нет воронок для проверки");

        Integer categoryId = funnels.getFirst().getId();

        var stages = assertDoesNotThrow(
                () -> bitrixApiService.getDealStagesByCategoryId(webhook, categoryId)
        );

        assertNotNull(stages);
        printCount("first funnel stages", stages);
    }

    private void assumeWebhookFilled() {
        Assumptions.assumeTrue(
                !webhook.isBlank(),
                "Заполни константу WEBHOOK"
        );
    }

    private Long getAnyUserIdOrSkip() {
        List<BitrixUserDto> users = bitrixApiService.getAllUsers(webhook);
        Assumptions.assumeFalse(users.isEmpty(), "В Bitrix нет пользователей employee для проверки");
        Assumptions.assumeTrue(users.getFirst().getId() != null, "У первого пользователя нет ID");
        return users.getFirst().getId();
    }

    private void printCount(String entityName, Collection<?> entities) {
        System.out.println(entityName + " count = " + entities.size());
    }
}

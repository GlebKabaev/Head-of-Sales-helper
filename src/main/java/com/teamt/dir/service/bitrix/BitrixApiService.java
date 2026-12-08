package com.teamt.dir.service.bitrix;

import com.teamt.dir.dto.bitrix.*;
import com.teamt.dir.exception.ExternalServiceException;
import com.teamt.dir.service.RestService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class BitrixApiService {

    private static final int BITRIX_PAGE_SIZE = 50;
    private static final int MAX_PAGES = 300;

    private final RestService restService;

    public List<BitrixUserDto> getAllUsers(String url) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixUserDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/user.get",
                request -> request.addFilter("USER_TYPE", "employee"),
                typeRef,
                Function.identity()
        );
    }

    public List<BitrixUserDto> getAllUsersById(String url, Long[] idList) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixUserDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/user.get",
                request -> {
                    request.addFilter("USER_TYPE", "employee");
                    request.addFilter("ID", idList);
                },
                typeRef,
                Function.identity()
        );
    }

    public List<BitrixDealDto> getAllDealByUserId(String url, int userId,
                                                  OffsetDateTime startDate,
                                                  OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixDealDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.deal.list",
                request -> {
                    request.addFilter("ASSIGNED_BY_ID", userId);
                    request.addFilter(">=DATE_CREATE", startDate);
                    request.addFilter("<=DATE_CREATE", endDate);
                },
                typeRef,
                Function.identity()
        );
    }
    public List<BitrixDealDto> getAllCreatedDealByUserId(String url, int userId,
                                                  OffsetDateTime startDate,
                                                  OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixDealDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.deal.list",
                request -> {
                    request.addFilter("CREATED_BY_ID", userId);
                    request.addFilter(">=DATE_CREATE", startDate);
                    request.addFilter("<=DATE_CREATE", endDate);
                },
                typeRef,
                Function.identity()
        );
    }

    public List<BitrixLeadDto> getAllLeadByUserId(String url, int userId,
                                                  OffsetDateTime startDate,
                                                  OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixLeadDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.lead.list",
                request -> {
                    request.addFilter("ASSIGNED_BY_ID", userId);
                    request.addFilter(">=DATE_CREATE", startDate);
                    request.addFilter("<=DATE_CREATE", endDate);
                },
                typeRef,
                Function.identity()
        );
    }

    public List<BitrixContactDto> getAllContactByUserId(String url, int userId) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixContactDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.contact.list",
                request -> request.addFilter("ASSIGNED_BY_ID", userId),
                typeRef,
                Function.identity()
        );
    }

    public List<BitrixCompanyDto> getAllCompanyByUserId(String url, int userId,
                                                        OffsetDateTime startDate,
                                                        OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixCompanyDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.company.list",
                request -> {
                    request.addFilter("ASSIGNED_BY_ID", userId);
                    request.addFilter(">=DATE_CREATE", startDate);
                    request.addFilter("<=DATE_CREATE", endDate);
                },
                typeRef,
                Function.identity()
        );
    }

    public List<BitrixTaskDto> getAllTaskByUserId(String url, int userId,
                                                  OffsetDateTime closedDate) {
        ParameterizedTypeReference<BitrixResponseDto<BitrixTaskResultDto>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/tasks.task.list",
                request -> {
                    request.addFilter("RESPONSIBLE_ID", userId);
                    request.addFilter(">=CLOSED_DATE", closedDate);
                },
                typeRef,
                result -> result != null && result.getTasks() != null
                        ? result.getTasks()
                        : List.of()
        );
    }

//    public List<BitrixActivityDto> getAllActivityByUserId(String url, int userId) {
//        ParameterizedTypeReference<BitrixResponseDto<List<BitrixActivityDto>>> typeRef =
//                new ParameterizedTypeReference<>() {
//                };
//
//        return fetchAllPages(
//                url,
//                "/crm.activity.list",
//                request -> request.addFilter("RESPONSIBLE_ID", userId),
//                typeRef,
//                Function.identity()
//        );
//    }

    /** Задачи, изменённые в указанный период. */
    public List<BitrixTaskDto> getTasksUpdatedAtBetween(String url, int userId,
                                                        OffsetDateTime startDate,
                                                        OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<BitrixTaskResultDto>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/tasks.task.list",
                request -> {
                    request.addFilter("RESPONSIBLE_ID", userId);
                    request.addFilter(">=CHANGED_DATE", startDate);
                    request.addFilter("<=CHANGED_DATE", endDate);
                },
                typeRef,
                result -> result != null && result.getTasks() != null
                        ? result.getTasks()
                        : List.of()
        );
    }

    /** Открытые (незавершённые) задачи пользователя. */
    public List<BitrixTaskDto> getOpenTasks(String url, int userId) {
        ParameterizedTypeReference<BitrixResponseDto<BitrixTaskResultDto>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/tasks.task.list",
                request -> {
                    request.addFilter("RESPONSIBLE_ID", userId);
                    request.addFilter("!=STATUS", "5");
                },
                typeRef,
                result -> result != null && result.getTasks() != null
                        ? result.getTasks()
                        : List.of()
        );
    }

    /** Сделки, изменённые в указанный период. */
    public List<BitrixDealDto> getDealsUpdatedAtBetween(String url, int userId,
                                                        OffsetDateTime startDate,
                                                        OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixDealDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.deal.list",
                request -> {
                    request.addFilter("ASSIGNED_BY_ID", userId);
                    request.addFilter(">=DATE_MODIFY", startDate);
                    request.addFilter("<=DATE_MODIFY", endDate);
                },
                typeRef,
                Function.identity()
        );
    }

    /** Незакрытые сделки, изменённые до указанной даты (для анализа «залежавшихся» лидов). */
    public List<BitrixDealDto> getNotClosedDealsUpdatedBefore(String url, int userId,
                                                              OffsetDateTime beforeDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixDealDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.deal.list",
                request -> {
                    request.addFilter("ASSIGNED_BY_ID", userId);
                    request.addFilter("CLOSED", "N");
                    request.addFilter("<=DATE_MODIFY", beforeDate);
                },
                typeRef,
                Function.identity()
        );
    }

    /** Контакты, созданные в указанный период. */
    public List<BitrixContactDto> getContactsCreatedAtBetween(String url, int userId,
                                                              OffsetDateTime startDate,
                                                              OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixContactDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        try {
            return fetchAllPages(
                    url,
                    "/crm.contact.list",
                    request -> {
                        request.addFilter("ASSIGNED_BY_ID", userId);
                        request.addFilter(">=DATE_CREATE", startDate);
                        request.addFilter("<=DATE_CREATE", endDate);
                    },
                    typeRef,
                    Function.identity()
            );
        } catch (ExternalServiceException e) {
            return List.of();
        }
    }

    /** Компании, созданные в указанный период. */
    public List<BitrixCompanyDto> getCompaniesCreatedAtBetween(String url, int userId,
                                                               OffsetDateTime startDate,
                                                               OffsetDateTime endDate) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixCompanyDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        try {
            return fetchAllPages(
                    url,
                    "/crm.company.list",
                    request -> {
                        request.addFilter("ASSIGNED_BY_ID", userId);
                        request.addFilter(">=DATE_CREATE", startDate);
                        request.addFilter("<=DATE_CREATE", endDate);
                    },
                    typeRef,
                    Function.identity()
            );
        } catch (ExternalServiceException e) {
            return List.of();
        }
    }

    /** Все воронки сделок. */
    public List<BitrixDealCategoryDto> getDealFunnels(String url) {
        ParameterizedTypeReference<BitrixResponseDto<BitrixDealFunnelsResultDto>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.category.list.json",
                request -> request.addParam("entityTypeId", 2),
                typeRef,
                result -> result != null && result.getCategories() != null
                        ? result.getCategories()
                        : List.of()
        );
    }

    /** Стадии конкретной воронки сделок. Для default-воронки categoryId = 0. */
    public List<BitrixStatusDto> getDealStagesByCategoryId(String url, Integer categoryId) {
        ParameterizedTypeReference<BitrixResponseDto<List<BitrixStatusDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        return fetchAllPages(
                url,
                "/crm.status.list",
                request -> {
                    String entityId = (categoryId == null || categoryId == 0)
                            ? "DEAL_STAGE"
                            : "DEAL_STAGE_" + categoryId;
                    request.addFilter("ENTITY_ID", entityId);
                },
                typeRef,
                Function.identity()
        );
    }

    private <R, T> List<T> fetchAllPages(String url,
                                         String methodPath,
                                         Consumer<BitrixRequestDto> requestCustomizer,
                                         ParameterizedTypeReference<BitrixResponseDto<R>> typeRef,
                                         Function<R, List<T>> resultExtractor) {
        List<T> allItems = new ArrayList<>();
        int start = 0;
        int pageNumber = 0;

        while (true) {
            if (pageNumber >= MAX_PAGES) {
                throw new IllegalStateException(
                        "Bitrix pagination exceeded max pages limit: " + MAX_PAGES +
                                ". Check that the 'start' parameter is sent correctly."
                );
            }

            BitrixRequestDto request = BitrixRequestDto.builder().build();
            requestCustomizer.accept(request);
            request.addParam("start", start);

            BitrixResponseDto<R> response = restService.post(url + methodPath, request, typeRef);
            List<T> page = extractPage(response, resultExtractor);

            if (page.isEmpty()) {
                break;
            }

            allItems.addAll(page);

            if (page.size() < BITRIX_PAGE_SIZE) {
                break;
            }

            start += BITRIX_PAGE_SIZE;
            pageNumber++;
        }

        return allItems;
    }

    private <R, T> List<T> extractPage(BitrixResponseDto<R> response,
                                       Function<R, List<T>> resultExtractor) {
        if (response == null || response.getResult() == null) {
            return List.of();
        }

        List<T> result = resultExtractor.apply(response.getResult());
        return result != null ? result : List.of();
    }
}

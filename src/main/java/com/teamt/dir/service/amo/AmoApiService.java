package com.teamt.dir.service.amo;

import com.teamt.dir.dto.amocrm.AmoWinLosePipelineStatusDto;
import com.teamt.dir.dto.amocrm.StatusDto;
import com.teamt.dir.dto.amocrm.*;
import com.teamt.dir.service.RestService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AmoApiService {

    private static final int LIMIT = 250; // amoCRM max 250
    private static final int MAX_PAGES_GUARD = 100_000;

    private final RestService restService;

    public List<UserDto> getAllUsers(String baseUrl, String key) {
        ParameterizedTypeReference<AmoResponseDto<UserDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        return fetchAllPages(baseUrl, "/users", "users", typeRef, headers, Map.of());
    }

    public List<UserDto> getAllUsersById(String baseUrl, String key, Long[] usersId) {
        if (usersId == null || usersId.length == 0) {
            return Collections.emptyList();
        }

        Map<String, String> headers = Map.of("Authorization", key);
        ParameterizedTypeReference<UserDto> typeRef = new ParameterizedTypeReference<>() {
        };

        // чтобы не дергать один и тот же id несколько раз и сохранить порядок
        Set<Long> uniqueIds = new LinkedHashSet<>(Arrays.asList(usersId));

        List<UserDto> result = new ArrayList<>(uniqueIds.size());

        for (Long id : uniqueIds) {
            if (id == null) continue;

            String url = buildUrl(baseUrl, "/users/" + id, Map.of());

            // если restService.get кидает исключения на 404/403 — можно обернуть в try/catch
            UserDto user = restService.get(url, typeRef, headers);
            if (user != null) {
                result.add(user);
            }
        }

        return result;
    }


    /** Все сделки созданные в период. */
    public List<LeadDto> getLeadsCreatedAtBetween(String baseUrl, String key, long from, long to) {
        ParameterizedTypeReference<AmoResponseDto<LeadDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[created_at][from]", from);
        qp.put("filter[created_at][to]", to);

        return fetchAllPages(baseUrl, "/leads", "leads", typeRef, headers, qp);
    }

    /** Все сделки, закрытые в период. */
    public List<LeadDto> getLeadsUpdatedAtBetween(String baseUrl, String key, long from, long to) {
        ParameterizedTypeReference<AmoResponseDto<LeadDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[updated_at][from]", from);
        qp.put("filter[updated_at][to]", to);
        long EPS = 2;
        long ONE_YEAR_SEC = 31536000;
        return fetchAllPages(baseUrl, "/leads", "leads", typeRef, headers, qp)
                .stream()
                // ✅ оставляем открытые; закрытые — только если не редактировались после закрытия
                .filter(l -> l.getClosedAt() == null || l.getUpdatedAt() <= l.getClosedAt() + EPS)
                .filter(l -> l.getUpdatedAt() - l.getCreatedAt() <= ONE_YEAR_SEC)
                .toList();
    }

    /** Все задачи, изменённые в период. */
    public List<TaskDto> getTasksUpdatedAtBetween(String baseUrl, String key, long from, long to) {
        ParameterizedTypeReference<AmoResponseDto<TaskDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[updated_at][from]", from);
        qp.put("filter[updated_at][to]", to);

        return fetchAllPages(baseUrl, "/tasks", "tasks", typeRef, headers, qp);
    }

    /** Все открытые задачи. */
    public List<TaskDto> getOpenTasks(String baseUrl, String key) {
        ParameterizedTypeReference<AmoResponseDto<TaskDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[is_completed]", 0);

        return fetchAllPages(baseUrl, "/tasks", "tasks", typeRef, headers, qp);
    }

    public List<ContactDto> getContactsCreatedAtBetween(String baseUrl, String key, long from, long to) {
        ParameterizedTypeReference<AmoResponseDto<ContactDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[created_at][from]", from);
        qp.put("filter[created_at][to]", to);

        return fetchAllPages(baseUrl, "/contacts", "contacts", typeRef, headers, qp);
    }

    public List<StatusDto> getAllStatuses(String url, String key) {
        ParameterizedTypeReference<AmoResponseDto<AmoResponseDto<StatusDto>>> typeRef =
                new ParameterizedTypeReference<>() {
                };

        Map<String, String> headers = Map.of("Authorization", key);

        AmoResponseDto<AmoResponseDto<StatusDto>> resp =
                restService.get(url + "/leads/pipelines", typeRef, headers);

        return resp.getEmbedded()
                .getOrDefault("pipelines", List.of())
                .stream()
                .flatMap(pipeline -> pipeline.getEmbedded()
                        .getOrDefault("statuses", List.of())
                        .stream())
                .toList();
    }

    public List<LeadDto> getNotClosedLeadsUpdatedAtBefore(String baseUrl, String key, long to, long responsibleId, List<AmoWinLosePipelineStatusDto> winLosePipelineStatusDtoList) {
        ParameterizedTypeReference<AmoResponseDto<LeadDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        List<StatusDto> statusDtoList = getAllStatuses(baseUrl, key);
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[updated_at][to]", to);
        qp.put("filter[responsible_user_id]", responsibleId);

        Set<Long> statusIdSet = new HashSet<>();
        for (AmoWinLosePipelineStatusDto winLosePipelineStatusDto : winLosePipelineStatusDtoList) {
            statusIdSet.add(winLosePipelineStatusDto.getWinStatusId());
            statusIdSet.add(winLosePipelineStatusDto.getLoseStatusId());
        }

        int idx = 0;
        for (StatusDto status : statusDtoList) {
            long statusId = status.getId();
            long pipelineId = status.getPipelineId();

            if (!statusIdSet.contains(statusId)) {
                qp.put("filter[statuses][" + idx + "][pipeline_id]", pipelineId);
                qp.put("filter[statuses][" + idx + "][status_id]", statusId);
                idx++;
            }
        }

        return fetchAllPages(baseUrl, "/leads", "leads", typeRef, headers, qp).stream().filter(x -> x.getClosedAt() == null).toList();
    }

    public List<CompanyDto> getCompaniesCreatedAtBetween(String baseUrl, String key, long from, long to) {
        ParameterizedTypeReference<AmoResponseDto<CompanyDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        Map<String, Object> qp = new LinkedHashMap<>();
        qp.put("filter[created_at][from]", from);
        qp.put("filter[created_at][to]", to);

        return fetchAllPages(baseUrl, "/companies", "companies", typeRef, headers, qp);
    }

    public AmoTaskTypeDto getTaskTypes(String baseUrl, String key) {
        Map<String, String> headers = Map.of("Authorization", key);
        ParameterizedTypeReference<AmoTaskTypeDto> typeRef = new ParameterizedTypeReference<>() {
        };

        return restService.get(baseUrl + "/account?with=task_types", typeRef, headers);
    }

    // -------------------- pagination core --------------------

    private <T> List<T> fetchAllPages(
            String baseUrl,
            String path,
            String embeddedKey,
            ParameterizedTypeReference<AmoResponseDto<T>> typeRef,
            Map<String, String> headers,
            Map<String, Object> queryParams
    ) {
        List<T> result = new ArrayList<>();
        int page = 1;

        for (int guard = 0; guard < MAX_PAGES_GUARD; guard++) {
            Map<String, Object> qp = new LinkedHashMap<>();
            if (queryParams != null) qp.putAll(queryParams);

            // ✅ ВАЖНО: реально добавляем limit/page
            qp.put("limit", LIMIT);
            qp.put("page", page);

            String url = buildUrl(baseUrl, path, qp);

            AmoResponseDto<T> response = restService.get(url, typeRef, headers);
            List<T> chunk = (response != null && response.getEmbedded() != null)
                    ? response.getEmbedded().get(embeddedKey)
                    : null;

            if (chunk == null || chunk.isEmpty()) break;

            result.addAll(chunk);

            if (chunk.size() < LIMIT) break; // последняя страница

            page++;
        }

        return result;
    }

    /**
     * ✅ Строим URL так, чтобы КЛЮЧИ query params не кодировались.
     * amoCRM иногда “капризничает” к filter%5Bcreated_at%5D...
     * Поэтому оставляем: filter[created_at][from]=..., а кодируем только значения.
     */
    private String buildUrl(String baseUrl, String path, Map<String, ?> params) {
        StringBuilder sb = new StringBuilder();

        if (baseUrl.endsWith("/") && path.startsWith("/")) {
            sb.append(baseUrl, 0, baseUrl.length() - 1).append(path);
        } else if (!baseUrl.endsWith("/") && !path.startsWith("/")) {
            sb.append(baseUrl).append("/").append(path);
        } else {
            sb.append(baseUrl).append(path);
        }

        if (params == null || params.isEmpty()) return sb.toString();

        List<String> parts = new ArrayList<>();

        for (Map.Entry<String, ?> e : params.entrySet()) {
            String key = e.getKey();
            Object v = e.getValue();
            if (key == null || v == null) continue;

            if (v instanceof Collection<?> col) {
                for (Object x : col) {
                    if (x == null) continue;
                    parts.add(key + "=" + encode(String.valueOf(x)));
                }
            } else {
                parts.add(key + "=" + encode(String.valueOf(v)));
            }
        }

        sb.append("?").append(String.join("&", parts));
        return sb.toString();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

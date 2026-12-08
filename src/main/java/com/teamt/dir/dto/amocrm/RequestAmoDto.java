package com.teamt.dir.dto.amocrm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO для запроса к AmoCRM")
public class RequestAmoDto {

    @Schema(
            description = "API-ключ для авторизации в AmoCRM",
            example = "abc123xyz"
    )
    private String key;

    @Schema(
            description = "домен AmoCRM",
            example = "domain"
    )
    private String domain;
}

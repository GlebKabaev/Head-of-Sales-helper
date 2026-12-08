package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "DTO для представления пользователя Bitrix24")
public class BitrixUserDto {
    @Schema(description = "Уникальный идентификатор пользователя", example = "12345")
    @JsonProperty("ID")
    private Long id;

    @Schema(description = "Флаг активности пользователя", example = "true")
    @JsonProperty("ACTIVE")
    private Boolean active;

    @Schema(description = "Имя пользователя", example = "Иван")
    @JsonProperty("NAME")
    private String name;

    @Schema(description = "Фамилия пользователя", example = "Иванов")
    @JsonProperty("LAST_NAME")
    private String lastName;

    @Schema(description = "Электронная почта пользователя", example = "ivanov@example.com")
    @JsonProperty("EMAIL")
    private String email;
}

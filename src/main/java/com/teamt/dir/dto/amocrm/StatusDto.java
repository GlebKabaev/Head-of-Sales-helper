package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class StatusDto {

    @Schema(description = "Идентификатор статуса.", example = "111")
    private Long id;

    @Schema(description = "Название статуса.", example = "Первичный контакт")
    private String name;

    @Schema(description = "Порядок сортировки статуса.", example = "20")
    private Integer sort;

    @JsonProperty("is_editable")
    @Schema(description = "Можно ли редактировать статус.", example = "true")
    private Boolean isEditable;

    @JsonProperty("pipeline_id")
    @Schema(description = "ID воронки, которой принадлежит статус.", example = "123456")
    private Long pipelineId;

    @Schema(description = "Цвет статуса.", example = "#FFCC00", nullable = true)
    private String color;

    @Schema(description = "Тип статуса.", example = "0", nullable = true)
    private Integer type;

    @JsonProperty("account_id")
    @Schema(description = "ID аккаунта AmoCRM.", example = "999999")
    private Long accountId;
}
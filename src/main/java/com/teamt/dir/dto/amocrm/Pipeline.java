package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "Pipeline", description = "Воронка (pipeline) в AmoCRM.")
public class Pipeline {

    @Schema(description = "Идентификатор воронки.", example = "123456")
    private Long id;

    @Schema(description = "Название воронки.", example = "Продажи")
    private String name;

    @Schema(description = "Порядок сортировки (чем меньше — тем выше).", example = "10")
    private Integer sort;

    @JsonProperty("is_main")
    @Schema(description = "Признак основной воронки аккаунта.", example = "true")
    private Boolean isMain;

    @JsonProperty("is_unsorted_on")
    @Schema(description = "Включён ли режим 'Неразобранное' для воронки.", example = "false")
    private Boolean isUnsortedOn;

    @JsonProperty("is_archive")
    @Schema(description = "Признак, что воронка архивирована.", example = "false")
    private Boolean isArchive;

    @JsonProperty("account_id")
    @Schema(description = "ID аккаунта AmoCRM.", example = "999999")
    private Long accountId;

    @JsonProperty("_embedded")
    @Schema(description = "Вложенные данные воронки (статусы) в поле _embedded.", nullable = true)
    private PipelineEmbedded embedded;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(name = "PipelineEmbedded", description = "Секция _embedded внутри конкретной воронки.")
    public static class PipelineEmbedded {

        @Schema(description = "Список статусов (stages) воронки.", nullable = true)
        private List<Status> statuses;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(name = "PipelineStatus", description = "Статус (stage) воронки AmoCRM.")
    public static class Status {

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
}

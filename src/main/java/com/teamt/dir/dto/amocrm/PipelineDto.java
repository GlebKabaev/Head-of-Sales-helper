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
@Schema(
        name = "PipelineDto",
        description = "Ответ AmoCRM со списком воронок (pipelines) и их статусами в поле _embedded."
)
public class PipelineDto {

    @JsonProperty("_embedded")
    @Schema(description = "Вложенные данные ответа AmoCRM (объект _embedded).", nullable = true)
    private Embedded embedded;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(
            name = "PipelineDtoEmbedded",
            description = "Секция _embedded на верхнем уровне ответа."
    )
    public static class Embedded {

        @Schema(description = "Список воронок (pipelines).", nullable = true)
        private List<Pipeline> pipelines; // <-- Pipeline отдельный класс
    }
}

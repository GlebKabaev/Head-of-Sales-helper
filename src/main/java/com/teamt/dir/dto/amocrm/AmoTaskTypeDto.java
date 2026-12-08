package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AmoTaskTypeDto {
    @JsonProperty("_embedded")
    private EmbeddedDto embedded;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EmbeddedDto {

        @JsonProperty("task_types")
        private List<TaskTypeDto> taskTypes;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TaskTypeDto {

        @JsonProperty("id")
        private Long id;

        @JsonProperty("name")
        private String name;
    }
}


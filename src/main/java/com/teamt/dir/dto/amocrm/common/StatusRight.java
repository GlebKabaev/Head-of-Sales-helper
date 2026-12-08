package com.teamt.dir.dto.amocrm.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
class StatusRight {
    @JsonProperty("entity_type")
    private String entityType;

    @JsonProperty("pipeline_id")
    private Long pipelineId;

    @JsonProperty("status_id")
    private Long statusId;

    private SmallRights rights;
}
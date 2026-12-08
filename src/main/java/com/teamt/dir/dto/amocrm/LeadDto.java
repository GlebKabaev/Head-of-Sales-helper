package com.teamt.dir.dto.amocrm;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.teamt.dir.dto.amocrm.common.EmbeddedLead;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadDto {
    private Long id;
    private String name;
    private Integer price;

    @JsonProperty("responsible_user_id")
    private Long responsibleUserId;

    @JsonProperty("group_id")
    private Integer groupId;

    @JsonProperty("status_id")
    private Long statusId;

    @JsonProperty("pipeline_id")
    private Long pipelineId;

    @JsonProperty("loss_reason_id")
    private Long lossReasonId;

    @JsonProperty("created_by")
    private Long createdBy;

    @JsonProperty("updated_by")
    private Long updatedBy;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;

    @JsonProperty("closed_at")
    private Long closedAt;

    @JsonProperty("closest_task_at")
    private Long closestTaskAt;

    @JsonProperty("is_deleted")
    private Boolean isDeleted;

    @JsonProperty("custom_fields_values")
    private Object customFieldsValues; // flexible: can be List<CustomFieldValue> or JsonNode

    private Integer score;

    @JsonProperty("account_id")
    private Long accountId;

    @JsonProperty("labor_cost")
    private Integer laborCost;


    @JsonProperty("_embedded")
    private EmbeddedLead embedded;
}


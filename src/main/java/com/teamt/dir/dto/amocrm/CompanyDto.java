package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.teamt.dir.dto.amocrm.common.EmbeddedCompany;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CompanyDto {
    private Long id;
    private String name;

    @JsonProperty("responsible_user_id")
    private Long responsibleUserId;

    @JsonProperty("group_id")
    private Integer groupId;

    @JsonProperty("created_by")
    private Long createdBy;

    @JsonProperty("updated_by")
    private Long updatedBy;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;

    @JsonProperty("closest_task_at")
    private Long closestTaskAt;

    @JsonProperty("is_deleted")
    private Boolean isDeleted;

    @JsonProperty("custom_fields_values")
    private Object customFieldsValues;

    @JsonProperty("account_id")
    private Long accountId;


    @JsonProperty("_embedded")
    private EmbeddedCompany embedded;
}

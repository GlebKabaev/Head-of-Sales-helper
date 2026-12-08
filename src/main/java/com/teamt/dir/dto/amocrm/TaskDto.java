package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.teamt.dir.dto.amocrm.common.TaskResultDto;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class TaskDto {

    private Long id;

    @JsonProperty("created_by")
    private Long createdBy;

    @JsonProperty("updated_by")
    private Long updatedBy;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;

    @JsonProperty("responsible_user_id")
    private Long responsibleUserId;

    @JsonProperty("group_id")
    private Long groupId;

    @JsonProperty("entity_id")
    private Long entityId;

    @JsonProperty("entity_type")
    private String entityType;

    private Integer duration;

    @JsonProperty("is_completed")
    private Boolean isCompleted;

    @JsonProperty("task_type_id")
    private Integer taskTypeId;

    private String text;

    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<TaskResultDto> result;

    @JsonProperty("complete_till")
    private Long completeTill;

    @JsonProperty("account_id")
    private Long accountId;


    // getters / setters
}

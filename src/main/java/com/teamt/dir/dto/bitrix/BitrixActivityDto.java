package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import tools.jackson.databind.JsonNode;

import java.time.OffsetDateTime;
import java.util.List;
@Data
public class BitrixActivityDto {

    @JsonProperty("ID")
    private String id;

    @JsonProperty("OWNER_ID")
    private String ownerId;

    @JsonProperty("OWNER_TYPE_ID")
    private String ownerTypeId;

    @JsonProperty("TYPE_ID")
    private String typeId;

    @JsonProperty("PROVIDER_ID")
    private String providerId;

    @JsonProperty("PROVIDER_TYPE_ID")
    private String providerTypeId;

    @JsonProperty("PROVIDER_GROUP_ID")
    private String providerGroupId;

    @JsonProperty("ASSOCIATED_ENTITY_ID")
    private String associatedEntityId;

    @JsonProperty("SUBJECT")
    private String subject;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("CREATED")
    private OffsetDateTime created;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("LAST_UPDATED")
    private OffsetDateTime lastUpdated;

    @JsonProperty("START_TIME")
    private String startTime;

    @JsonProperty("END_TIME")
    private String endTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("DEADLINE")
    private OffsetDateTime deadline;

    private Boolean completed;

    @JsonProperty("STATUS")
    private String status;

    @JsonProperty("RESPONSIBLE_ID")
    private String responsibleId;

    @JsonProperty("PRIORITY")
    private String priority;

    @JsonProperty("NOTIFY_TYPE")
    private String notifyType;

    @JsonProperty("NOTIFY_VALUE")
    private String notifyValue;

    @JsonProperty("DESCRIPTION")
    private String description;

    @JsonProperty("DESCRIPTION_TYPE")
    private String descriptionType;

    @JsonProperty("DIRECTION")
    private String direction;

    @JsonProperty("LOCATION")
    private String location;

    @JsonProperty("ORIGINATOR_ID")
    private String originatorId;

    @JsonProperty("ORIGIN_ID")
    private String originId;

    @JsonProperty("AUTHOR_ID")
    private String authorId;

    @JsonProperty("EDITOR_ID")
    private String editorId;

    @JsonProperty("PROVIDER_PARAMS")
    private JsonNode providerParams;

    @JsonProperty("PROVIDER_DATA")
    private Object providerData;

    @JsonProperty("RESULT_MARK")
    private String resultMark;

    @JsonProperty("RESULT_VALUE")
    private String resultValue;

    @JsonProperty("RESULT_SUM")
    private String resultSum;

    @JsonProperty("RESULT_CURRENCY_ID")
    private String resultCurrencyId;

    @JsonProperty("RESULT_STATUS")
    private String resultStatus;

    @JsonProperty("RESULT_STREAM")
    private String resultStream;

    @JsonProperty("RESULT_SOURCE_ID")
    private String resultSourceId;

    @JsonProperty("AUTOCOMPLETE_RULE")
    private String autoCompleteRule;

    @JsonProperty("COMPLETED")
    public void setCompleted(String value) {
        this.completed = "Y".equalsIgnoreCase(value);
    }
}

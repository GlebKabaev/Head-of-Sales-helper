package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

@Data
public class BitrixTaskDto {
    @JsonProperty("id")
    private String id;

    @JsonProperty("parentId")
    private String parentId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("mark")
    private String mark; // может быть "P", "N", null и т.д.

    @JsonProperty("priority")
    private String priority; // "0" = low, "1" = normal, "2" = high

    private Boolean multitask;
    private Boolean notViewed;
    private Boolean replicate;
    private Boolean allowChangeDeadline;
    private Boolean allowTimeTracking;
    private Boolean taskControl;
    private Boolean addInReport;
    private Boolean matchWorkTime;
    private Boolean subordinate;
    private Boolean isMuted;
    private Boolean isPinned;
    private Boolean isPinnedInGroup;
    private Boolean descriptionInBbcode;
    private Boolean favorite;

    @JsonProperty("stageId")
    private String stageId;

    @JsonProperty("sprintId")
    private String sprintId;

    @JsonProperty("backlogId")
    private String backlogId;

    @JsonProperty("createdBy")
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("createdDate")
    private OffsetDateTime createdDate;

    @JsonProperty("responsibleId")
    private String responsibleId;

    @JsonProperty("changedBy")
    private String changedBy;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("changedDate")
    private OffsetDateTime changedDate;

    @JsonProperty("statusChangedBy")
    private String statusChangedBy;

    @JsonProperty("closedBy")
    private String closedBy;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("closedDate")
    private OffsetDateTime closedDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("activityDate")
    private OffsetDateTime activityDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("dateStart")
    private OffsetDateTime dateStart;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("deadline")
    private OffsetDateTime deadline;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("startDatePlan")
    private OffsetDateTime startDatePlan;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("endDatePlan")
    private OffsetDateTime endDatePlan;

    @JsonProperty("guid")
    private String guid;

    @JsonProperty("xmlId")
    private String xmlId;

    @JsonProperty("commentsCount")
    private Integer commentsCount;

    @JsonProperty("serviceCommentsCount")
    private Integer serviceCommentsCount;

    @JsonProperty("forkedByTemplateId")
    private String forkedByTemplateId;

    @JsonProperty("timeEstimate")
    private String timeEstimate; // в секундах, строка по API

    @JsonProperty("timeSpentInLogs")
    private String timeSpentInLogs;

    @JsonProperty("forumTopicId")
    private String forumTopicId;

    @JsonProperty("forumId")
    private String forumId;

    @JsonProperty("siteId")
    private String siteId;

    @JsonProperty("exchangeModified")
    private String exchangeModified;

    @JsonProperty("exchangeId")
    private String exchangeId;

    @JsonProperty("outlookVersion")
    private String outlookVersion;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("viewedDate")
    private OffsetDateTime viewedDate;

    @JsonProperty("sorting")
    private String sorting;

    @JsonProperty("durationFact")
    private String durationFact;

    @JsonProperty("flowId")
    private String flowId;

    @JsonProperty("chatId")
    private String chatId;

    @JsonProperty("status")
    private String status; // "1" = new, "2" = in progress, "5" = completed и т.д.

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("statusChangedDate")
    private OffsetDateTime statusChangedDate;

    @JsonProperty("durationPlan")
    private String durationPlan;

    @JsonProperty("durationType")
    private String durationType; // "hours", "days"

    @JsonProperty("favorite")
    private void parseFavorite(String value) {
        this.favorite = "Y".equals(value);
    }

    @JsonProperty("groupId")
    private String groupId;

    @JsonProperty("auditors")
    private List<String> auditors;

    @JsonProperty("accomplices")
    private List<String> accomplices;

    @JsonProperty("newCommentsCount")
    private Integer newCommentsCount;

    @JsonProperty("group")
    private List<?> group; // пустой массив в примере — оставлен как Object

    @JsonProperty("accomplicesData")
    private List<?> accomplicesData;

    @JsonProperty("auditorsData")
    private List<?> auditorsData;

    @JsonProperty("subStatus")
    private String subStatus;

    // --- Y/N setters ---
    @JsonProperty("multitask")
    private void parseMultitask(String value) {
        this.multitask = "Y".equals(value);
    }

    @JsonProperty("notViewed")
    private void parseNotViewed(String value) {
        this.notViewed = "Y".equals(value);
    }

    @JsonProperty("replicate")
    private void parseReplicate(String value) {
        this.replicate = "Y".equals(value);
    }

    @JsonProperty("allowChangeDeadline")
    private void parseAllowChangeDeadline(String value) {
        this.allowChangeDeadline = "Y".equals(value);
    }

    @JsonProperty("allowTimeTracking")
    private void parseAllowTimeTracking(String value) {
        this.allowTimeTracking = "Y".equals(value);
    }

    @JsonProperty("taskControl")
    private void parseTaskControl(String value) {
        this.taskControl = "Y".equals(value);
    }

    @JsonProperty("addInReport")
    private void parseAddInReport(String value) {
        this.addInReport = "Y".equals(value);
    }

    @JsonProperty("matchWorkTime")
    private void parseMatchWorkTime(String value) {
        this.matchWorkTime = "Y".equals(value);
    }

    @JsonProperty("subordinate")
    private void parseSubordinate(String value) {
        this.subordinate = "Y".equals(value);
    }

    @JsonProperty("isMuted")
    private void parseIsMuted(String value) {
        this.isMuted = "Y".equals(value);
    }

    @JsonProperty("isPinned")
    private void parseIsPinned(String value) {
        this.isPinned = "Y".equals(value);
    }

    @JsonProperty("isPinnedInGroup")
    private void parseIsPinnedInGroup(String value) {
        this.isPinnedInGroup = "Y".equals(value);
    }

    @JsonProperty("descriptionInBbcode")
    private void parseDescriptionInBbcode(String value) {
        this.descriptionInBbcode = "Y".equals(value);
    }

    // --- Y/N getters for serialization back to "Y"/"N" ---
    @JsonProperty("multitask")
    private String serializeMultitask() {
        return multitask != null ? (multitask ? "Y" : "N") : null;
    }

    @JsonProperty("favorite")
    private String serializeFavorite() {
        return favorite != null ? (favorite ? "Y" : "N") : null;
    }
}

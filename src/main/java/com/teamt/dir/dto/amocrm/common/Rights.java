package com.teamt.dir.dto.amocrm.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Rights {
    private EntityRights leads;
    private EntityRights contacts;
    private EntityRights companies;
    private TaskRights tasks;

    @JsonProperty("mail_access")
    private Boolean mailAccess;

    @JsonProperty("catalog_access")
    private Boolean catalogAccess;

    @JsonProperty("files_access")
    private Boolean filesAccess;

    @JsonProperty("status_rights")
    private List<StatusRight> statusRights;

    @JsonProperty("catalog_rights")
    private List<CatalogRight> catalogRights;

    @JsonProperty("custom_fields_rights")
    private Object customFieldsRights;

    @JsonProperty("oper_day_reports_view_access")
    private Boolean operDayReportsViewAccess;

    @JsonProperty("oper_day_user_tracking")
    private Boolean operDayUserTracking;

    @JsonProperty("is_admin")
    private Boolean isAdmin;

    @JsonProperty("is_free")
    private Boolean isFree;

    @JsonProperty("is_active")
    private Boolean isActive;

    @JsonProperty("group_id")
    private Integer groupId;

    @JsonProperty("role_id")
    private Long roleId;
}
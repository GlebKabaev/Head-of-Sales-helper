package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class BitrixContactDto {
    //TODO: исправить время
    @JsonProperty("ID")
    private String id;

    @JsonProperty("POST")
    private String position;

    @JsonProperty("COMMENTS")
    private String comments;

    @JsonProperty("HONORIFIC")
    private String honorific;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("SECOND_NAME")
    private String secondName;

    @JsonProperty("LAST_NAME")
    private String lastName;

    @JsonProperty("PHOTO")
    private String photoUrl;

    @JsonProperty("LEAD_ID")
    private String leadId;

    @JsonProperty("TYPE_ID")
    private String typeId;

    @JsonProperty("SOURCE_ID")
    private String sourceId;

    @JsonProperty("SOURCE_DESCRIPTION")
    private String sourceDescription;

    @JsonProperty("COMPANY_ID")
    private String companyId;

    @JsonProperty("BIRTHDATE")
    private String birthdate;  // Оставлено как String из-за пустых значений ("") в API

    private Boolean exportEnabled;
    private Boolean hasPhone;
    private Boolean hasEmail;
    private Boolean hasImol;
    private Boolean opened;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("DATE_CREATE")
    private String dateCreate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("DATE_MODIFY")
    private String dateModify;

    @JsonProperty("ASSIGNED_BY_ID")
    private String assignedById;

    @JsonProperty("CREATED_BY_ID")
    private String createdById;

    @JsonProperty("MODIFY_BY_ID")
    private String modifyById;

    @JsonProperty("ORIGINATOR_ID")
    private String originatorId;

    @JsonProperty("ORIGIN_ID")
    private String originId;

    @JsonProperty("ORIGIN_VERSION")
    private String originVersion;

    @JsonProperty("ADDRESS")
    private String address;

    @JsonProperty("ADDRESS_2")
    private String addressLine2;

    @JsonProperty("ADDRESS_CITY")
    private String addressCity;

    @JsonProperty("ADDRESS_POSTAL_CODE")
    private String postalCode;

    @JsonProperty("ADDRESS_REGION")
    private String addressRegion;

    @JsonProperty("ADDRESS_PROVINCE")
    private String addressProvince;

    @JsonProperty("ADDRESS_COUNTRY")
    private String addressCountry;

    @JsonProperty("ADDRESS_LOC_ADDR_ID")
    private String addressLocAddrId;

    @JsonProperty("UTM_SOURCE")
    private String utmSource;

    @JsonProperty("UTM_MEDIUM")
    private String utmMedium;

    @JsonProperty("UTM_CAMPAIGN")
    private String utmCampaign;

    @JsonProperty("UTM_CONTENT")
    private String utmContent;

    @JsonProperty("UTM_TERM")
    private String utmTerm;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("LAST_COMMUNICATION_TIME")
    private String lastCommunicationTime;

    @JsonProperty("LAST_ACTIVITY_BY")
    private String lastActivityBy;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("LAST_ACTIVITY_TIME")
    private String lastActivityTime;
}

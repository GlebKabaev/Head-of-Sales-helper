package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;


//TODO: со временем разобраться
@Data
public class BitrixLeadDto {
    @JsonProperty("ID")
    private String id;

    @JsonProperty("TITLE")
    private String title;

    @JsonProperty("HONORIFIC")
    private String honorific;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("SECOND_NAME")
    private String secondName;

    @JsonProperty("LAST_NAME")
    private String lastName;

    @JsonProperty("COMPANY_TITLE")
    private String companyTitle;

    @JsonProperty("COMPANY_ID")
    private String companyId;

    @JsonProperty("CONTACT_ID")
    private String contactId;

    private Boolean isReturnCustomer;
    private Boolean isManualOpportunity;
    private Boolean hasPhone;
    private Boolean hasEmail;
    private Boolean hasImol;
    private Boolean opened;

    @JsonProperty("BIRTHDATE")
    private String birthdate;

    @JsonProperty("SOURCE_ID")
    private String sourceId;

    @JsonProperty("SOURCE_DESCRIPTION")
    private String sourceDescription;

    @JsonProperty("STATUS_ID")
    private String statusId;

    @JsonProperty("STATUS_DESCRIPTION")
    private String statusDescription;

    @JsonProperty("POST")
    private String post;

    @JsonProperty("COMMENTS")
    private String comments;

    @JsonProperty("CURRENCY_ID")
    private String currencyId;

    @JsonProperty("OPPORTUNITY")
    private BigDecimal opportunity;

    @JsonProperty("ASSIGNED_BY_ID")
    private String assignedById;

    @JsonProperty("CREATED_BY_ID")
    private String createdById;

    @JsonProperty("MODIFY_BY_ID")
    private String modifyById;

    @JsonProperty("DATE_CREATE")
    private String dateCreate;

    @JsonProperty("DATE_MODIFY")
    private String dateModify;

    @JsonProperty("DATE_CLOSED")
    private String dateClosed;

    @JsonProperty("STATUS_SEMANTIC_ID")
    private String statusSemanticId;

    @JsonProperty("ORIGINATOR_ID")
    private String originatorId;

    @JsonProperty("ORIGIN_ID")
    private String originId;

    @JsonProperty("MOVED_BY_ID")
    private String movedById;

    @JsonProperty("MOVED_TIME")
    private String movedTime;

    @JsonProperty("ADDRESS")
    private String address;

    @JsonProperty("ADDRESS_2")
    private String address2;

    @JsonProperty("ADDRESS_CITY")
    private String addressCity;

    @JsonProperty("ADDRESS_POSTAL_CODE")
    private String addressPostalCode;

    @JsonProperty("ADDRESS_REGION")
    private String addressRegion;

    @JsonProperty("ADDRESS_PROVINCE")
    private String addressProvince;

    @JsonProperty("ADDRESS_COUNTRY")
    private String addressCountry;

    @JsonProperty("ADDRESS_COUNTRY_CODE")
    private String addressCountryCode;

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

    @JsonProperty("LAST_COMMUNICATION_TIME")
    private String lastCommunicationTime;

    @JsonProperty("LAST_ACTIVITY_BY")
    private String lastActivityBy;

    @JsonProperty("LAST_ACTIVITY_TIME")
    private String lastActivityTime;


    @JsonProperty("IS_RETURN_CUSTOMER")
    private void parseIsReturnCustomer(String value) {
        this.isReturnCustomer = "Y".equals(value);
    }

    @JsonProperty("IS_MANUAL_OPPORTUNITY")
    private void parseIsManualOpportunity(String value) {
        this.isManualOpportunity = "Y".equals(value);
    }

    @JsonProperty("HAS_PHONE")
    private void parseHasPhone(String value) {
        this.hasPhone = "Y".equals(value);
    }

    @JsonProperty("HAS_EMAIL")
    private void parseHasEmail(String value) {
        this.hasEmail = "Y".equals(value);
    }

    @JsonProperty("HAS_IMOL")
    private void parseHasImol(String value) {
        this.hasImol = "Y".equals(value);
    }

    @JsonProperty("OPENED")
    private void parseOpened(String value) {
        this.opened = "Y".equals(value);
    }

}

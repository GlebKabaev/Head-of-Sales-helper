package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class BitrixCompanyDto {

    @JsonProperty("ID")
    private String id;

    @JsonProperty("COMPANY_TYPE")
    private String companyType; // e.g., "CUSTOMER", "PARTNER", etc.

    @JsonProperty("TITLE")
    private String title;

    @JsonProperty("LOGO")
    private String logoUrl;

    @JsonProperty("LEAD_ID")
    private String leadId;

    private Boolean hasPhone;
    private Boolean hasEmail;
    private Boolean hasImol;
    private Boolean opened;
    private Boolean isMyCompany;

    @JsonProperty("ASSIGNED_BY_ID")
    private String assignedById;

    @JsonProperty("CREATED_BY_ID")
    private String createdById;

    @JsonProperty("MODIFY_BY_ID")
    private String modifyById;

    @JsonProperty("BANKING_DETAILS")
    private String bankingDetails;

    @JsonProperty("INDUSTRY")
    private String industry; // e.g., "IT"

    @JsonProperty("REVENUE")
    private BigDecimal revenue; // может быть "0" → BigDecimal.ZERO

    @JsonProperty("CURRENCY_ID")
    private String currencyId; // e.g., "RUB"

    @JsonProperty("EMPLOYEES")
    private String employees; // e.g., "EMPLOYEES_1" — код категории

    @JsonProperty("COMMENTS")
    private String comments;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("DATE_CREATE")
    private OffsetDateTime dateCreate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("DATE_MODIFY")
    private OffsetDateTime dateModify;

    @JsonProperty("ORIGINATOR_ID")
    private String originatorId;

    @JsonProperty("ORIGIN_ID")
    private String originId;

    @JsonProperty("ORIGIN_VERSION")
    private String originVersion;

    // Фактический адрес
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
    @JsonProperty("ADDRESS_COUNTRY_CODE")
    private String addressCountryCode;
    @JsonProperty("ADDRESS_LOC_ADDR_ID")
    private String addressLocAddrId;

    // Юридический адрес
    @JsonProperty("ADDRESS_LEGAL")
    private String legalAddress;

    // Регистрационный адрес
    @JsonProperty("REG_ADDRESS")
    private String regAddress;
    @JsonProperty("REG_ADDRESS_2")
    private String regAddressLine2;
    @JsonProperty("REG_ADDRESS_CITY")
    private String regAddressCity;
    @JsonProperty("REG_ADDRESS_POSTAL_CODE")
    private String regPostalCode;
    @JsonProperty("REG_ADDRESS_REGION")
    private String regAddressRegion;
    @JsonProperty("REG_ADDRESS_PROVINCE")
    private String regAddressProvince;
    @JsonProperty("REG_ADDRESS_COUNTRY")
    private String regAddressCountry;
    @JsonProperty("REG_ADDRESS_COUNTRY_CODE")
    private String regAddressCountryCode;
    @JsonProperty("REG_ADDRESS_LOC_ADDR_ID")
    private String regAddressLocAddrId;

    // UTM-метки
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

    @JsonProperty("LAST_ACTIVITY_BY")
    private String lastActivityBy;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("LAST_ACTIVITY_TIME")
    private OffsetDateTime lastActivityTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    @JsonProperty("LAST_COMMUNICATION_TIME")
    private OffsetDateTime lastCommunicationTime;

    // --- Кастомные сеттеры для Y/N полей ---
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

    @JsonProperty("IS_MY_COMPANY")
    private void parseIsMyCompany(String value) {
        this.isMyCompany = "Y".equals(value);
    }

    // --- Кастомные геттеры для сериализации обратно в Y/N ---
    @JsonProperty("HAS_PHONE")
    private String serializeHasPhone() {
        return hasPhone != null ? (hasPhone ? "Y" : "N") : null;
    }

    @JsonProperty("OPENED")
    private String serializeOpened() {
        return opened != null ? (opened ? "Y" : "N") : null;
    }

    @JsonProperty("IS_MY_COMPANY")
    private String serializeIsMyCompany() {
        return isMyCompany != null ? (isMyCompany ? "Y" : "N") : null;
    }
}

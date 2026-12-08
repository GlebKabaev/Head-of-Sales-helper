package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BitrixDealDto {

    @JsonProperty("ID")
    private Long id;

    @JsonProperty("TITLE")
    private String title;

    @JsonProperty("OPPORTUNITY")
    private BigDecimal opportunity;

    @JsonProperty("BEGINDATE")
    private String beginDate;

    @JsonProperty("CLOSEDATE")
    private String closeDate;

    @JsonProperty("MOVED_TIME")
    private String movedTime;

    @JsonProperty("LAST_ACTIVITY_TIME")
    private String lastActivityTime;

    @JsonProperty("LAST_COMMUNICATION_TIME")
    private String lastCommunicationTime;

    @JsonProperty("ASSIGNED_BY_ID")
    private Long assignedById;

    @JsonProperty("STAGE_ID")
    private String stageId;

    @JsonProperty("CURRENCY_ID")
    private String currencyId;

    @JsonProperty("CLOSED")
    private String closed;

    @JsonProperty("OPENED")
    private String opened;

    @JsonProperty("DATE_CREATE")
    private String dateCreateRaw;

    @JsonProperty("DATE_MODIFY")
    private String dateModifyRaw;

    public OffsetDateTime getDateCreate() {
        return parseBitrixDate(dateCreateRaw);
    }

    public OffsetDateTime getDateModify() {
        return parseBitrixDate(dateModifyRaw);
    }

    public OffsetDateTime getCloseDateAsOffsetDateTime() {
        return parseBitrixDate(closeDate);
    }

    private static OffsetDateTime parseBitrixDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        try {
            return OffsetDateTime.parse(raw);
        } catch (Exception ignored) {
        }

        try {
            LocalDateTime localDateTime = LocalDateTime.parse(
                    raw,
                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
            );
            return localDateTime.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        } catch (Exception ignored) {
        }

        return null;
    }
}
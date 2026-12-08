package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

@Data
public class BitrixDealCategoryDto {
    private Integer id;
    private String name;
    private Integer sort;
    private Boolean isDefault;

    @JsonSetter("isDefault")
    public void setIsDefault(String value) {
        if (value == null) {
            this.isDefault = null;
            return;
        }

        this.isDefault = switch (value.trim().toUpperCase()) {
            case "Y", "YES", "TRUE", "1" -> true;
            case "N", "NO", "FALSE", "0" -> false;
            default -> null;
        };
    }
}
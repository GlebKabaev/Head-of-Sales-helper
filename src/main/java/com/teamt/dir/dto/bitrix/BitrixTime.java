package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class BitrixTime {
    private double duration;
    @JsonProperty("date_start")
    private String dateStart;
}

package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BitrixResponseDto<T> {
    private T result;
    private int total;
    private BitrixTime time;
}

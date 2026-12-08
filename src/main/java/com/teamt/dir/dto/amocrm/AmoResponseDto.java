package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AmoResponseDto<T> {

    @JsonProperty("_embedded")
    private Map<String, List<T>> embedded;

}
package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Builder
@Data
public class BitrixRequestDto {

    @Builder.Default
    @JsonProperty("filter")
    private Map<String, Object> filter = new HashMap<>();

    @Builder.Default
    @JsonIgnore
    private Map<String, Object> params = new HashMap<>();

    public void addFilter(String key, Object value) {
        if (this.filter == null) {
            this.filter = new HashMap<>();
        }
        this.filter.put(key, value);
    }

    public void addParam(String key, Object value) {
        if (this.params == null) {
            this.params = new HashMap<>();
        }
        this.params.put(key, value);
    }

    @JsonAnyGetter
    public Map<String, Object> jsonParams() {
        return params != null ? params : Map.of();
    }
}

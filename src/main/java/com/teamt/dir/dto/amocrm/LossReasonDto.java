package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LossReasonDto {

    private Long id;
    private String name;
    private Integer sort;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;
}

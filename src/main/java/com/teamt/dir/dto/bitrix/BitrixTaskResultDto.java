package com.teamt.dir.dto.bitrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
/*
Специально для метода tasks.task ибо там result является объектом, а не массивом объектов
 */

@Data
public class BitrixTaskResultDto {
    @JsonProperty("tasks")
    private List<BitrixTaskDto> tasks;
}

package com.teamt.dir.dto.amocrm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Запрос на отправку данных")
public class AmoSendRequest {

    @Schema(description = "Период расчета и целевая выручка по каждому менеджеру")
    private AmoRevenueTargetDto targetDto;

    @Schema(description = "Список статусов win/lose для воронок")
    private List<AmoWinLosePipelineStatusDto> winLoseDtoList;
}


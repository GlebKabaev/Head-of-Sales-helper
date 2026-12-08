package com.teamt.dir.dto.bitrix;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Запрос на отправку данных")
public class BitrixSendRequestDto {

    @Schema(description = "Период расчета и целевая выручка по каждому менеджеру")
    private BitrixRevenueTargetDto  targetDto;
    @Schema(description = "Список статусов win/lose для воронок")
    private List<BitrixWinLosePipelineStatusDto> winLoseDtoList;
}

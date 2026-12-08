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
@Schema(description = "DTO статусов выигрыша/проигрыша для конкретного пайплайна")
public class BitrixWinLosePipelineStatusDto {

    @Schema(description = "ID пайплайна", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long pipelineId;

    @Schema(description = "ID статусов проигрыша (lose)", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> loseStatusIds;

    @Schema(description = "ID статусов выигрыша (win)", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> winStatusIds;
}
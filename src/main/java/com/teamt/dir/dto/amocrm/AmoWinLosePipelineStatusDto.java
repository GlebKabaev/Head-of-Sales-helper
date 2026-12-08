package com.teamt.dir.dto.amocrm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "dto статусов выигрыша/проигрыша для конкретного пайплайна")
public class AmoWinLosePipelineStatusDto {

    @Schema(description = "ID пайплайна", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long pipelineId;

    @Schema(description = "ID статуса проигрыша (lose)", example = "143", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long loseStatusId;

    @Schema(description = "ID статуса выигрыша (win)", example = "142", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long winStatusId;
}
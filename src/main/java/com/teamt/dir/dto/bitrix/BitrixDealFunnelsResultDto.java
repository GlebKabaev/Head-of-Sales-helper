package com.teamt.dir.dto.bitrix;

import lombok.Data;
import java.util.List;

@Data
public class BitrixDealFunnelsResultDto {
    private List<BitrixDealCategoryDto> categories;
}
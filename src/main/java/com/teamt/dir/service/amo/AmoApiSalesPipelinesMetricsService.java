package com.teamt.dir.service.amo;

import com.teamt.dir.dto.amocrm.AmoResponseDto;
import com.teamt.dir.dto.amocrm.LossReasonDto;
import com.teamt.dir.dto.amocrm.PipelineDto;
import com.teamt.dir.service.RestService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AmoApiSalesPipelinesMetricsService {
    private final RestService restService;

    public PipelineDto getAllPipelines(String url, String key) {
        ParameterizedTypeReference<PipelineDto> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);

        return restService.get(url + "/leads/pipelines", typeRef, headers);
    }

    public List<LossReasonDto> getAllLossReasons(String url, String key) {
        ParameterizedTypeReference<AmoResponseDto<LossReasonDto>> typeRef = new ParameterizedTypeReference<>() {
        };
        Map<String, String> headers = Map.of("Authorization", key);
        return restService.get(url + "/leads/loss_reasons", typeRef, headers).getEmbedded().get("loss_reasons");

    }

}

package com.teamt.dir.service;

import com.teamt.dir.exception.ExternalServiceException;
import com.teamt.dir.exception.IntegrationError;
import com.teamt.dir.exception.IntegrationErrorCollector;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.OffsetDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RestService {
    private final RestClient client = RestClient.create();
    private final IntegrationErrorCollector errorCollector;


    public <T, R> R post(String uri, T requestDto, ParameterizedTypeReference<R> responseType) throws ExternalServiceException {
        try {
            return client.post()
                    .uri(uri)
                    .body(requestDto)
                    .retrieve()
                    .body(responseType);
        } catch (RestClientResponseException e) {
            IntegrationError error = new IntegrationError(
                    "crm",
                    uri,
                    e.getStatusCode().value(),
                    e.getMessage(),
                    e.getResponseBodyAsString(),
                    OffsetDateTime.now()
            );
            errorCollector.add(error);
            throw new ExternalServiceException(error, e);
        } catch (RestClientException e) {
            IntegrationError error = new IntegrationError(
                    "crm",
                    uri,
                    0,
                    e.getMessage(),
                    null,
                    OffsetDateTime.now()
            );
            errorCollector.add(error);
            throw new ExternalServiceException(error, e);
        }
    }

    public <R> R get (
            String uri,
            ParameterizedTypeReference<R> responseType,
            Map<String, String> headers
    )throws ExternalServiceException{
        RestClient.RequestHeadersSpec<?> request = client
                .get()
                .uri(uri);

        if (headers != null && !headers.isEmpty()) {
            headers.forEach(request::header);
        }
        try {

            return request.retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw new RuntimeException("HTTP error " + res.getStatusCode());
                    })
                    .body(responseType);
        } catch (RestClientResponseException e) {
            IntegrationError error = new IntegrationError(
                    "bitrix",
                    uri,
                    e.getStatusCode().value(),
                    e.getMessage(),
                    e.getResponseBodyAsString(),
                    OffsetDateTime.now()
            );
            errorCollector.add(error);
            throw new ExternalServiceException(error, e);
        } catch (RestClientException e) {
            IntegrationError error = new IntegrationError(
                    "bitrix",
                    uri,
                    0,
                    e.getMessage(),
                    null,
                    OffsetDateTime.now()
            );
            errorCollector.add(error);
            throw new ExternalServiceException(error, e);
        }
    }

}
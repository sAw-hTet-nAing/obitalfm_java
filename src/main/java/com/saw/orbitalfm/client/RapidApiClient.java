package com.saw.orbitalfm.client;

import com.saw.orbitalfm.config.RapidApiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class RapidApiClient {

    private final RestClient restClient;
    private final RapidApiProperties rapidApiProperties;

    public RapidApiClient(RapidApiProperties rapidApiProperties) {

        this.rapidApiProperties = rapidApiProperties;

        this.restClient = RestClient.builder()
                .baseUrl(rapidApiProperties.getBaseUrl())
                .defaultHeader("X-RapidAPI-Key", rapidApiProperties.getKey())
                .defaultHeader("X-RapidAPI-Host", rapidApiProperties.getHost())
                .build();
    }

    public <T> T get(String uri, ParameterizedTypeReference<T> responseType) {
        return restClient.get()
                .uri(uri)
                .retrieve()
                .body(responseType);
    }

    public void sleepForRateLimit() {

        if (rapidApiProperties.getRateLimitDelayMs() <= 0) {
            return;
        }

        try {
            Thread.sleep(rapidApiProperties.getRateLimitDelayMs());
        } catch (InterruptedException e) {
            log.error("Interrupted while sleeping for rate limit", e);
            Thread.currentThread().interrupt();
        }
    }


}

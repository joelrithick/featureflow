package com.featureflow.rolloutservice.client;

import com.featureflow.rolloutservice.config.FlagServiceConfig;
import com.featureflow.rolloutservice.dto.FlagDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class FlagServiceClient {

    private static final Logger log = LoggerFactory.getLogger(FlagServiceClient.class);

    private final RestTemplate restTemplate;
    private final FlagServiceConfig config;

    public FlagServiceClient(RestTemplate restTemplate, FlagServiceConfig config) {
        this.restTemplate = restTemplate;
        this.config = config;
    }

    @CircuitBreaker(name = "flagService", fallbackMethod = "getFlagFallback")
    public FlagDto getFlag(String flagKey) {
        String url = config.getFlagServiceBaseUrl() + "/api/flags/" + flagKey;
        log.debug("Calling flag-service: {}", url);
        return restTemplate.getForObject(url, FlagDto.class);
    }

    public FlagDto getFlagFallback(String flagKey, Throwable t) {
        log.warn("Circuit breaker fallback for flag {}: {}", flagKey, t.getMessage());
        return null;
    }
}

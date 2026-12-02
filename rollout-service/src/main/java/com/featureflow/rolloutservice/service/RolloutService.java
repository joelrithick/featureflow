package com.featureflow.rolloutservice.service;

import com.featureflow.rolloutservice.client.FlagServiceClient;
import com.featureflow.rolloutservice.config.RabbitMQConfig;
import com.featureflow.rolloutservice.dto.EvaluationRequest;
import com.featureflow.rolloutservice.dto.EvaluationResponse;
import com.featureflow.rolloutservice.dto.FlagDto;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@Service
public class RolloutService {

    private static final Logger log = LoggerFactory.getLogger(RolloutService.class);

    private final FlagServiceClient flagServiceClient;
    private final RabbitTemplate rabbitTemplate;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public RolloutService(FlagServiceClient flagServiceClient,
                          RabbitTemplate rabbitTemplate,
                          CircuitBreakerRegistry circuitBreakerRegistry) {
        this.flagServiceClient = flagServiceClient;
        this.rabbitTemplate = rabbitTemplate;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    public EvaluationResponse evaluate(EvaluationRequest request) {
        String flagKey = request.getFlagKey();
        String userId = request.getUserId();
        String cbState = circuitBreakerRegistry.circuitBreaker("flagService").getState().name();

        FlagDto flag = flagServiceClient.getFlag(flagKey);

        if (flag == null) {
            log.warn("Flag {} unavailable (circuit breaker open or flag-service down), defaulting to disabled", flagKey);
            return EvaluationResponse.builder()
                .flagKey(flagKey)
                .userId(userId)
                .enabled(false)
                .reason("FLAG_SERVICE_UNAVAILABLE")
                .circuitBreakerState(cbState)
                .build();
        }

        if (!flag.isEnabled()) {
            publishEvaluation(flagKey, userId, false);
            return EvaluationResponse.builder()
                .flagKey(flagKey)
                .userId(userId)
                .enabled(false)
                .reason("FLAG_DISABLED")
                .circuitBreakerState(cbState)
                .build();
        }

        if (flag.getRolloutPercentage() >= 100) {
            publishEvaluation(flagKey, userId, true);
            return EvaluationResponse.builder()
                .flagKey(flagKey)
                .userId(userId)
                .enabled(true)
                .reason("FULL_ROLLOUT")
                .circuitBreakerState(cbState)
                .build();
        }

        boolean inRollout = isUserInRollout(flagKey, userId, flag.getRolloutPercentage());
        publishEvaluation(flagKey, userId, inRollout);

        return EvaluationResponse.builder()
            .flagKey(flagKey)
            .userId(userId)
            .enabled(inRollout)
            .reason(inRollout ? "IN_ROLLOUT" : "NOT_IN_ROLLOUT")
            .circuitBreakerState(cbState)
            .build();
    }

    /**
     * Deterministic SHA-256 bucketing: hash(flagKey + ":" + userId) % 100 < rolloutPercentage
     * Same user always gets the same result for the same flag and rollout percentage.
     */
    private boolean isUserInRollout(String flagKey, String userId, int rolloutPercentage) {
        try {
            String input = flagKey + ":" + userId;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            // Use first 4 bytes as unsigned int, mod 100
            long bucket = (Byte.toUnsignedInt(hash[0]) << 24
                | Byte.toUnsignedInt(hash[1]) << 16
                | Byte.toUnsignedInt(hash[2]) << 8
                | Byte.toUnsignedInt(hash[3])) & 0xFFFFFFFFL;
            int userBucket = (int) (bucket % 100);
            log.debug("User {} bucket {} for flag {} (rollout {}%)", userId, userBucket, flagKey, rolloutPercentage);
            return userBucket < rolloutPercentage;
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 not available", e);
            return false;
        }
    }

    private void publishEvaluation(String flagKey, String userId, boolean result) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("flagKey", flagKey);
            event.put("userId", userId);
            event.put("result", result);
            event.put("eventType", RabbitMQConfig.ROUTING_KEY_EVALUATED);
            event.put("timestamp", System.currentTimeMillis());
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_EVALUATED, event);
        } catch (Exception e) {
            log.warn("Failed to publish evaluation event for flag {}: {}", flagKey, e.getMessage());
        }
    }
}

package com.featureflow.flagservice.service;

import com.featureflow.flagservice.config.RabbitMQConfig;
import com.featureflow.flagservice.dto.FlagRequest;
import com.featureflow.flagservice.dto.FlagResponse;
import com.featureflow.flagservice.entity.FeatureFlag;
import com.featureflow.flagservice.exception.DuplicateFlagKeyException;
import com.featureflow.flagservice.exception.FlagNotFoundException;
import com.featureflow.flagservice.repository.FeatureFlagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FlagService {

    private static final Logger log = LoggerFactory.getLogger(FlagService.class);

    private final FeatureFlagRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public FlagService(FeatureFlagRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public FlagResponse createFlag(FlagRequest request) {
        if (repository.existsByFlagKey(request.getFlagKey())) {
            throw new DuplicateFlagKeyException(request.getFlagKey());
        }
        FeatureFlag flag = FeatureFlag.builder()
            .flagKey(request.getFlagKey())
            .name(request.getName())
            .description(request.getDescription())
            .enabled(request.isEnabled())
            .rolloutPercentage(request.getRolloutPercentage())
            .build();
        flag = repository.save(flag);
        publishEvent(RabbitMQConfig.ROUTING_KEY_CREATED, flag);
        log.info("Created flag: {}", flag.getFlagKey());
        return toResponse(flag);
    }

    public List<FlagResponse> getAllFlags() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public FlagResponse getFlagByKey(String flagKey) {
        return toResponse(findOrThrow(flagKey));
    }

    @Transactional
    public FlagResponse updateFlag(String flagKey, FlagRequest request) {
        FeatureFlag flag = findOrThrow(flagKey);
        boolean wasEnabled = flag.isEnabled();

        flag.setName(request.getName());
        flag.setDescription(request.getDescription());
        flag.setEnabled(request.isEnabled());
        flag.setRolloutPercentage(request.getRolloutPercentage());
        flag = repository.save(flag);

        String routingKey = RabbitMQConfig.ROUTING_KEY_UPDATED;
        if (!wasEnabled && flag.isEnabled())       routingKey = RabbitMQConfig.ROUTING_KEY_ENABLED;
        else if (wasEnabled && !flag.isEnabled())  routingKey = RabbitMQConfig.ROUTING_KEY_DISABLED;

        publishEvent(routingKey, flag);
        log.info("Updated flag: {}", flagKey);
        return toResponse(flag);
    }

    @Transactional
    public FlagResponse toggleFlag(String flagKey) {
        FeatureFlag flag = findOrThrow(flagKey);
        flag.setEnabled(!flag.isEnabled());
        flag = repository.save(flag);
        String routingKey = flag.isEnabled()
            ? RabbitMQConfig.ROUTING_KEY_ENABLED
            : RabbitMQConfig.ROUTING_KEY_DISABLED;
        publishEvent(routingKey, flag);
        log.info("Toggled flag {} to {}", flagKey, flag.isEnabled());
        return toResponse(flag);
    }

    @Transactional
    public void deleteFlag(String flagKey) {
        FeatureFlag flag = findOrThrow(flagKey);
        repository.delete(flag);
        log.info("Deleted flag: {}", flagKey);
    }

    private FeatureFlag findOrThrow(String flagKey) {
        return repository.findByFlagKey(flagKey)
            .orElseThrow(() -> new FlagNotFoundException(flagKey));
    }

    private void publishEvent(String routingKey, FeatureFlag flag) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("flagKey", flag.getFlagKey());
            event.put("name", flag.getName());
            event.put("enabled", flag.isEnabled());
            event.put("rolloutPercentage", flag.getRolloutPercentage());
            event.put("eventType", routingKey);
            event.put("timestamp", System.currentTimeMillis());
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, event);
            log.debug("Published event {} for flag {}", routingKey, flag.getFlagKey());
        } catch (Exception e) {
            log.warn("Failed to publish event {} for flag {}: {}", routingKey, flag.getFlagKey(), e.getMessage());
        }
    }

    private FlagResponse toResponse(FeatureFlag flag) {
        return FlagResponse.builder()
            .id(flag.getId())
            .flagKey(flag.getFlagKey())
            .name(flag.getName())
            .description(flag.getDescription())
            .enabled(flag.isEnabled())
            .rolloutPercentage(flag.getRolloutPercentage())
            .createdAt(flag.getCreatedAt())
            .updatedAt(flag.getUpdatedAt())
            .build();
    }
}

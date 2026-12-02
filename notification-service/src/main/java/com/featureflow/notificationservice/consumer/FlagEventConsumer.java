package com.featureflow.notificationservice.consumer;

import com.featureflow.notificationservice.config.RabbitMQConfig;
import com.featureflow.notificationservice.entity.Notification;
import com.featureflow.notificationservice.entity.Notification.Severity;
import com.featureflow.notificationservice.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FlagEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(FlagEventConsumer.class);

    private final NotificationRepository repository;

    public FlagEventConsumer(NotificationRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleFlagEvent(Map<String, Object> payload) {
        try {
            String eventType = (String) payload.get("eventType");
            String flagKey   = (String) payload.get("flagKey");
            String name      = (String) payload.getOrDefault("name", flagKey);

            // Skip evaluated events — handled by rollout-service, not notifications
            if ("flag.evaluated".equals(eventType)) return;

            Notification notification = buildNotification(eventType, flagKey, name, payload);
            if (notification != null) {
                repository.save(notification);
                log.info("Saved notification: type={} flag={} severity={}",
                    eventType, flagKey, notification.getSeverity());
            }
        } catch (Exception e) {
            log.error("Failed to process flag event notification: {}", e.getMessage(), e);
            throw e;
        }
    }

    private Notification buildNotification(String eventType, String flagKey, String name,
                                            Map<String, Object> payload) {
        return switch (eventType) {
            case "flag.created" -> Notification.builder()
                .flagKey(flagKey)
                .eventType(eventType)
                .title("New feature flag created")
                .message("Feature flag '" + name + "' (" + flagKey + ") was created.")
                .severity(Severity.INFO)
                .build();

            case "flag.enabled" -> Notification.builder()
                .flagKey(flagKey)
                .eventType(eventType)
                .title("Feature flag enabled")
                .message("Feature flag '" + name + "' (" + flagKey + ") was enabled. "
                    + "Rollout: " + payload.getOrDefault("rolloutPercentage", 0) + "%")
                .severity(Severity.WARNING)
                .build();

            case "flag.disabled" -> Notification.builder()
                .flagKey(flagKey)
                .eventType(eventType)
                .title("Feature flag disabled")
                .message("Feature flag '" + name + "' (" + flagKey + ") was disabled.")
                .severity(Severity.WARNING)
                .build();

            case "flag.updated" -> Notification.builder()
                .flagKey(flagKey)
                .eventType(eventType)
                .title("Feature flag updated")
                .message("Feature flag '" + name + "' (" + flagKey + ") configuration was updated.")
                .severity(Severity.INFO)
                .build();

            default -> {
                log.debug("No notification rule for event type: {}", eventType);
                yield null;
            }
        };
    }
}

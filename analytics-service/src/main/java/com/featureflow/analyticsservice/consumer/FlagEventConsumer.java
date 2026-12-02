package com.featureflow.analyticsservice.consumer;

import com.featureflow.analyticsservice.document.FlagEvaluation;
import com.featureflow.analyticsservice.document.FlagEvent;
import com.featureflow.analyticsservice.repository.FlagEvaluationRepository;
import com.featureflow.analyticsservice.repository.FlagEventRepository;
import com.featureflow.analyticsservice.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class FlagEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(FlagEventConsumer.class);

    private final FlagEvaluationRepository evaluationRepository;
    private final FlagEventRepository eventRepository;

    public FlagEventConsumer(FlagEvaluationRepository evaluationRepository,
                              FlagEventRepository eventRepository) {
        this.evaluationRepository = evaluationRepository;
        this.eventRepository = eventRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_EVALUATED)
    public void handleEvaluationEvent(Map<String, Object> payload) {
        try {
            FlagEvaluation eval = new FlagEvaluation();
            eval.setFlagKey((String) payload.get("flagKey"));
            eval.setUserId((String) payload.get("userId"));
            eval.setResult(Boolean.TRUE.equals(payload.get("result")));
            eval.setEventType((String) payload.get("eventType"));
            Object ts = payload.get("timestamp");
            eval.setTimestamp(ts instanceof Long
                ? Instant.ofEpochMilli((Long) ts)
                : Instant.now());
            evaluationRepository.save(eval);
            log.info("Recorded evaluation: flag={} user={} result={}",
                eval.getFlagKey(), eval.getUserId(), eval.isResult());
        } catch (Exception e) {
            log.error("Failed to process evaluation event: {}", e.getMessage(), e);
            throw e; // rethrow so RabbitMQ sends to DLQ after retries
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_FLAG_EVENTS)
    public void handleFlagLifecycleEvent(Map<String, Object> payload) {
        try {
            String eventType = (String) payload.get("eventType");
            // Skip evaluated events routed here via flag.* wildcard — handled by dedicated queue
            if ("flag.evaluated".equals(eventType)) return;

            FlagEvent event = new FlagEvent();
            event.setFlagKey((String) payload.get("flagKey"));
            event.setEventType(eventType);
            event.setName((String) payload.get("name"));
            Object enabled = payload.get("enabled");
            event.setEnabled(Boolean.TRUE.equals(enabled));
            Object pct = payload.get("rolloutPercentage");
            if (pct instanceof Integer) event.setRolloutPercentage((Integer) pct);
            Object ts = payload.get("timestamp");
            event.setTimestamp(ts instanceof Long
                ? Instant.ofEpochMilli((Long) ts)
                : Instant.now());
            eventRepository.save(event);
            log.info("Recorded flag event: type={} flag={}", eventType, event.getFlagKey());
        } catch (Exception e) {
            log.error("Failed to process flag lifecycle event: {}", e.getMessage(), e);
            throw e;
        }
    }
}

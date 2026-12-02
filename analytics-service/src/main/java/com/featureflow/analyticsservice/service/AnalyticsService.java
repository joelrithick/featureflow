package com.featureflow.analyticsservice.service;

import com.featureflow.analyticsservice.document.FlagEvaluation;
import com.featureflow.analyticsservice.document.FlagEvent;
import com.featureflow.analyticsservice.dto.FlagStats;
import com.featureflow.analyticsservice.dto.TopFlag;
import com.featureflow.analyticsservice.repository.FlagEvaluationRepository;
import com.featureflow.analyticsservice.repository.FlagEventRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final FlagEvaluationRepository evaluationRepository;
    private final FlagEventRepository eventRepository;
    private final MongoTemplate mongoTemplate;

    public AnalyticsService(FlagEvaluationRepository evaluationRepository,
                             FlagEventRepository eventRepository,
                             MongoTemplate mongoTemplate) {
        this.evaluationRepository = evaluationRepository;
        this.eventRepository = eventRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public FlagStats getStatsForFlag(String flagKey) {
        long total = evaluationRepository.countByFlagKey(flagKey);
        long enabled = evaluationRepository.countByFlagKeyAndResult(flagKey, true);
        long disabled = total - enabled;
        double adoptionRate = total == 0 ? 0.0 : Math.round((enabled * 100.0 / total) * 100.0) / 100.0;

        return FlagStats.builder()
            .flagKey(flagKey)
            .totalEvaluations(total)
            .enabledCount(enabled)
            .disabledCount(disabled)
            .adoptionRate(adoptionRate)
            .build();
    }

    public List<FlagStats> getAllFlagStats() {
        // Aggregate by flagKey
        GroupOperation group = Aggregation.group("flagKey")
            .count().as("totalEvaluations")
            .sum(ConditionalOperators.when(Criteria.where("result").is(true)).then(1).otherwise(0)).as("enabledCount");

        ProjectionOperation project = Aggregation.project("totalEvaluations", "enabledCount")
            .and("_id").as("flagKey");

        Aggregation agg = Aggregation.newAggregation(group, project);

        List<Map> results = mongoTemplate.aggregate(agg, "flag_evaluations", Map.class).getMappedResults();

        return results.stream().map(r -> {
            String fk = (String) r.get("flagKey");
            long total = ((Number) r.get("totalEvaluations")).longValue();
            long enabled = ((Number) r.get("enabledCount")).longValue();
            double rate = total == 0 ? 0.0 : Math.round((enabled * 100.0 / total) * 100.0) / 100.0;
            return FlagStats.builder()
                .flagKey(fk)
                .totalEvaluations(total)
                .enabledCount(enabled)
                .disabledCount(total - enabled)
                .adoptionRate(rate)
                .build();
        }).collect(Collectors.toList());
    }

    public List<TopFlag> getTopFlags(int limit) {
        return getAllFlagStats().stream()
            .sorted((a, b) -> Long.compare(b.getTotalEvaluations(), a.getTotalEvaluations()))
            .limit(limit)
            .map(s -> new TopFlag(s.getFlagKey(), s.getTotalEvaluations(), s.getAdoptionRate()))
            .collect(Collectors.toList());
    }

    public List<FlagEvaluation> getRecentEvaluations(String flagKey) {
        return evaluationRepository.findByFlagKeyOrderByTimestampDesc(flagKey);
    }

    public List<FlagEvent> getEventHistory(String flagKey) {
        return eventRepository.findByFlagKeyOrderByTimestampDesc(flagKey);
    }

    public Map<String, Object> getSummary() {
        long totalEvaluations = evaluationRepository.count();
        long last24hEvaluations = evaluationRepository.countByTimestampAfter(
            Instant.now().minus(24, ChronoUnit.HOURS));
        long totalFlagEvents = eventRepository.count();

        return Map.of(
            "totalEvaluations", totalEvaluations,
            "evaluationsLast24h", last24hEvaluations,
            "totalFlagEvents", totalFlagEvents,
            "timestamp", Instant.now().toString()
        );
    }
}

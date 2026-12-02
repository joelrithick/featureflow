package com.featureflow.analyticsservice.controller;

import com.featureflow.analyticsservice.document.FlagEvaluation;
import com.featureflow.analyticsservice.document.FlagEvent;
import com.featureflow.analyticsservice.dto.FlagStats;
import com.featureflow.analyticsservice.dto.TopFlag;
import com.featureflow.analyticsservice.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Feature flag usage analytics from MongoDB")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get overall analytics summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/flags")
    @Operation(summary = "Get stats for all flags")
    public ResponseEntity<List<FlagStats>> getAllFlagStats() {
        return ResponseEntity.ok(analyticsService.getAllFlagStats());
    }

    @GetMapping("/flags/{flagKey}")
    @Operation(summary = "Get stats for a specific flag")
    public ResponseEntity<FlagStats> getFlagStats(@PathVariable String flagKey) {
        return ResponseEntity.ok(analyticsService.getStatsForFlag(flagKey));
    }

    @GetMapping("/flags/{flagKey}/evaluations")
    @Operation(summary = "Get recent evaluations for a flag")
    public ResponseEntity<List<FlagEvaluation>> getRecentEvaluations(@PathVariable String flagKey) {
        return ResponseEntity.ok(analyticsService.getRecentEvaluations(flagKey));
    }

    @GetMapping("/flags/{flagKey}/events")
    @Operation(summary = "Get lifecycle event history for a flag")
    public ResponseEntity<List<FlagEvent>> getEventHistory(@PathVariable String flagKey) {
        return ResponseEntity.ok(analyticsService.getEventHistory(flagKey));
    }

    @GetMapping("/top")
    @Operation(summary = "Get top flags by evaluation count")
    public ResponseEntity<List<TopFlag>> getTopFlags(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(analyticsService.getTopFlags(limit));
    }
}

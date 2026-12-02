package com.featureflow.rolloutservice.controller;

import com.featureflow.rolloutservice.dto.EvaluationRequest;
import com.featureflow.rolloutservice.dto.EvaluationResponse;
import com.featureflow.rolloutservice.service.RolloutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rollout")
@Tag(name = "Rollout", description = "Evaluate feature flags per user with circuit breaker")
public class RolloutController {

    private final RolloutService rolloutService;

    public RolloutController(RolloutService rolloutService) {
        this.rolloutService = rolloutService;
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate a feature flag for a specific user")
    public ResponseEntity<EvaluationResponse> evaluate(@Valid @RequestBody EvaluationRequest request) {
        return ResponseEntity.ok(rolloutService.evaluate(request));
    }

    @GetMapping("/evaluate")
    @Operation(summary = "Evaluate a feature flag for a specific user (GET)")
    public ResponseEntity<EvaluationResponse> evaluateGet(
            @RequestParam String flagKey,
            @RequestParam String userId) {
        EvaluationRequest request = new EvaluationRequest(flagKey, userId);
        return ResponseEntity.ok(rolloutService.evaluate(request));
    }
}

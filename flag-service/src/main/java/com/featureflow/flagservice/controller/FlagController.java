package com.featureflow.flagservice.controller;

import com.featureflow.flagservice.dto.FlagRequest;
import com.featureflow.flagservice.dto.FlagResponse;
import com.featureflow.flagservice.service.FlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flags")
@Tag(name = "Feature Flags", description = "Manage feature flag lifecycle")
public class FlagController {

    private final FlagService flagService;

    public FlagController(FlagService flagService) {
        this.flagService = flagService;
    }

    @PostMapping
    @Operation(summary = "Create a new feature flag")
    public ResponseEntity<FlagResponse> createFlag(@Valid @RequestBody FlagRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flagService.createFlag(request));
    }

    @GetMapping
    @Operation(summary = "Get all feature flags")
    public ResponseEntity<List<FlagResponse>> getAllFlags() {
        return ResponseEntity.ok(flagService.getAllFlags());
    }

    @GetMapping("/{flagKey}")
    @Operation(summary = "Get a feature flag by key")
    public ResponseEntity<FlagResponse> getFlagByKey(@PathVariable String flagKey) {
        return ResponseEntity.ok(flagService.getFlagByKey(flagKey));
    }

    @PutMapping("/{flagKey}")
    @Operation(summary = "Update a feature flag")
    public ResponseEntity<FlagResponse> updateFlag(
            @PathVariable String flagKey,
            @Valid @RequestBody FlagRequest request) {
        return ResponseEntity.ok(flagService.updateFlag(flagKey, request));
    }

    @PatchMapping("/{flagKey}/toggle")
    @Operation(summary = "Toggle flag enabled/disabled")
    public ResponseEntity<FlagResponse> toggleFlag(@PathVariable String flagKey) {
        return ResponseEntity.ok(flagService.toggleFlag(flagKey));
    }

    @DeleteMapping("/{flagKey}")
    @Operation(summary = "Delete a feature flag")
    public ResponseEntity<Void> deleteFlag(@PathVariable String flagKey) {
        flagService.deleteFlag(flagKey);
        return ResponseEntity.noContent().build();
    }
}

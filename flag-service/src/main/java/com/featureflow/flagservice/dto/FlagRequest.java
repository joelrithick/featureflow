package com.featureflow.flagservice.dto;

import jakarta.validation.constraints.*;

public class FlagRequest {

    @NotBlank(message = "Flag key is required")
    @Pattern(
        regexp = "^[a-z0-9][a-z0-9-]*[a-z0-9]$|^[a-z0-9]$",
        message = "Flag key must be lowercase alphanumeric with hyphens (e.g. ai-code-review)"
    )
    private String flagKey;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private boolean enabled = false;

    @Min(value = 0, message = "Rollout percentage must be at least 0")
    @Max(value = 100, message = "Rollout percentage must be at most 100")
    private int rolloutPercentage = 0;

    public FlagRequest() {}

    public FlagRequest(String flagKey, String name, String description, boolean enabled, int rolloutPercentage) {
        this.flagKey = flagKey;
        this.name = name;
        this.description = description;
        this.enabled = enabled;
        this.rolloutPercentage = rolloutPercentage;
    }

    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public int getRolloutPercentage() { return rolloutPercentage; }
    public void setRolloutPercentage(int rolloutPercentage) { this.rolloutPercentage = rolloutPercentage; }
}

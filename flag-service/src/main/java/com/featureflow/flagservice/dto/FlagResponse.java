package com.featureflow.flagservice.dto;

import java.time.Instant;

public class FlagResponse {
    private Long id;
    private String flagKey;
    private String name;
    private String description;
    private boolean enabled;
    private int rolloutPercentage;
    private Instant createdAt;
    private Instant updatedAt;

    public FlagResponse() {}

    public FlagResponse(Long id, String flagKey, String name, String description,
                        boolean enabled, int rolloutPercentage, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.flagKey = flagKey;
        this.name = name;
        this.description = description;
        this.enabled = enabled;
        this.rolloutPercentage = rolloutPercentage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String flagKey;
        private String name;
        private String description;
        private boolean enabled;
        private int rolloutPercentage;
        private Instant createdAt;
        private Instant updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder flagKey(String flagKey) { this.flagKey = flagKey; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder enabled(boolean enabled) { this.enabled = enabled; return this; }
        public Builder rolloutPercentage(int rolloutPercentage) { this.rolloutPercentage = rolloutPercentage; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }

        public FlagResponse build() {
            FlagResponse r = new FlagResponse();
            r.id = this.id;
            r.flagKey = this.flagKey;
            r.name = this.name;
            r.description = this.description;
            r.enabled = this.enabled;
            r.rolloutPercentage = this.rolloutPercentage;
            r.createdAt = this.createdAt;
            r.updatedAt = this.updatedAt;
            return r;
        }
    }
}

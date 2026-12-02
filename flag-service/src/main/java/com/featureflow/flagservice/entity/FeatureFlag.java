package com.featureflow.flagservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "feature_flags")
public class FeatureFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flag_key", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Flag key is required")
    @Pattern(
        regexp = "^[a-z0-9][a-z0-9-]*[a-z0-9]$|^[a-z0-9]$",
        message = "Flag key must be lowercase alphanumeric with hyphens (e.g. ai-code-review)"
    )
    private String flagKey;

    @Column(nullable = false, length = 150)
    @NotBlank(message = "Name is required")
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(name = "rollout_percentage", nullable = false)
    @Min(value = 0, message = "Rollout percentage must be at least 0")
    @Max(value = 100, message = "Rollout percentage must be at most 100")
    private int rolloutPercentage = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public FeatureFlag() {}

    public FeatureFlag(Long id, String flagKey, String name, String description,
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
        private boolean enabled = false;
        private int rolloutPercentage = 0;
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

        public FeatureFlag build() {
            FeatureFlag f = new FeatureFlag();
            f.id = this.id;
            f.flagKey = this.flagKey;
            f.name = this.name;
            f.description = this.description;
            f.enabled = this.enabled;
            f.rolloutPercentage = this.rolloutPercentage;
            f.createdAt = this.createdAt;
            f.updatedAt = this.updatedAt;
            return f;
        }
    }
}

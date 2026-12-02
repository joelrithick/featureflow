package com.featureflow.analyticsservice.dto;

public class FlagStats {
    private String flagKey;
    private long totalEvaluations;
    private long enabledCount;
    private long disabledCount;
    private double adoptionRate;

    public FlagStats() {}

    public static Builder builder() { return new Builder(); }

    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }

    public long getTotalEvaluations() { return totalEvaluations; }
    public void setTotalEvaluations(long totalEvaluations) { this.totalEvaluations = totalEvaluations; }

    public long getEnabledCount() { return enabledCount; }
    public void setEnabledCount(long enabledCount) { this.enabledCount = enabledCount; }

    public long getDisabledCount() { return disabledCount; }
    public void setDisabledCount(long disabledCount) { this.disabledCount = disabledCount; }

    public double getAdoptionRate() { return adoptionRate; }
    public void setAdoptionRate(double adoptionRate) { this.adoptionRate = adoptionRate; }

    public static class Builder {
        private String flagKey;
        private long totalEvaluations;
        private long enabledCount;
        private long disabledCount;
        private double adoptionRate;

        public Builder flagKey(String v) { this.flagKey = v; return this; }
        public Builder totalEvaluations(long v) { this.totalEvaluations = v; return this; }
        public Builder enabledCount(long v) { this.enabledCount = v; return this; }
        public Builder disabledCount(long v) { this.disabledCount = v; return this; }
        public Builder adoptionRate(double v) { this.adoptionRate = v; return this; }

        public FlagStats build() {
            FlagStats s = new FlagStats();
            s.flagKey = this.flagKey;
            s.totalEvaluations = this.totalEvaluations;
            s.enabledCount = this.enabledCount;
            s.disabledCount = this.disabledCount;
            s.adoptionRate = this.adoptionRate;
            return s;
        }
    }
}

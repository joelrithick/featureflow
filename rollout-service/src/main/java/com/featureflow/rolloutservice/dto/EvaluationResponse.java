package com.featureflow.rolloutservice.dto;

public class EvaluationResponse {
    private String flagKey;
    private String userId;
    private boolean enabled;
    private String reason;
    private String circuitBreakerState;

    public EvaluationResponse() {}

    public static Builder builder() { return new Builder(); }

    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getCircuitBreakerState() { return circuitBreakerState; }
    public void setCircuitBreakerState(String circuitBreakerState) { this.circuitBreakerState = circuitBreakerState; }

    public static class Builder {
        private String flagKey;
        private String userId;
        private boolean enabled;
        private String reason;
        private String circuitBreakerState;

        public Builder flagKey(String v) { this.flagKey = v; return this; }
        public Builder userId(String v) { this.userId = v; return this; }
        public Builder enabled(boolean v) { this.enabled = v; return this; }
        public Builder reason(String v) { this.reason = v; return this; }
        public Builder circuitBreakerState(String v) { this.circuitBreakerState = v; return this; }

        public EvaluationResponse build() {
            EvaluationResponse r = new EvaluationResponse();
            r.flagKey = this.flagKey;
            r.userId = this.userId;
            r.enabled = this.enabled;
            r.reason = this.reason;
            r.circuitBreakerState = this.circuitBreakerState;
            return r;
        }
    }
}

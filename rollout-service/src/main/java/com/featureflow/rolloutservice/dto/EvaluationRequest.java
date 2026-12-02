package com.featureflow.rolloutservice.dto;

public class EvaluationRequest {
    private String flagKey;
    private String userId;

    public EvaluationRequest() {}

    public EvaluationRequest(String flagKey, String userId) {
        this.flagKey = flagKey;
        this.userId = userId;
    }

    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}

package com.featureflow.analyticsservice.dto;

public class TopFlag {
    private String flagKey;
    private long evaluationCount;
    private double adoptionRate;

    public TopFlag() {}

    public TopFlag(String flagKey, long evaluationCount, double adoptionRate) {
        this.flagKey = flagKey;
        this.evaluationCount = evaluationCount;
        this.adoptionRate = adoptionRate;
    }

    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }

    public long getEvaluationCount() { return evaluationCount; }
    public void setEvaluationCount(long evaluationCount) { this.evaluationCount = evaluationCount; }

    public double getAdoptionRate() { return adoptionRate; }
    public void setAdoptionRate(double adoptionRate) { this.adoptionRate = adoptionRate; }
}

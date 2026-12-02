package com.featureflow.analyticsservice.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "flag_evaluations")
public class FlagEvaluation {

    @Id
    private String id;

    @Indexed
    private String flagKey;

    private String userId;
    private boolean result;
    private String eventType;

    @Indexed
    private Instant timestamp;

    public FlagEvaluation() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public boolean isResult() { return result; }
    public void setResult(boolean result) { this.result = result; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}

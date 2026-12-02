package com.featureflow.notificationservice.dto;

import com.featureflow.notificationservice.entity.Notification;

import java.time.Instant;

public class NotificationResponse {
    private Long id;
    private String flagKey;
    private String eventType;
    private String title;
    private String message;
    private Notification.Severity severity;
    private boolean read;
    private Instant createdAt;

    public NotificationResponse() {}

    public static NotificationResponse from(Notification n) {
        NotificationResponse r = new NotificationResponse();
        r.id = n.getId();
        r.flagKey = n.getFlagKey();
        r.eventType = n.getEventType();
        r.title = n.getTitle();
        r.message = n.getMessage();
        r.severity = n.getSeverity();
        r.read = n.isRead();
        r.createdAt = n.getCreatedAt();
        return r;
    }

    public Long getId() { return id; }
    public String getFlagKey() { return flagKey; }
    public String getEventType() { return eventType; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public Notification.Severity getSeverity() { return severity; }
    public boolean isRead() { return read; }
    public Instant getCreatedAt() { return createdAt; }
}

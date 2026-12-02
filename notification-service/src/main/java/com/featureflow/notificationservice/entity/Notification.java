package com.featureflow.notificationservice.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flag_key", nullable = false, length = 100)
    private String flagKey;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity;

    @Column(nullable = false)
    private boolean read = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum Severity { INFO, WARNING, CRITICAL }

    public Notification() {}

    public static Builder builder() { return new Builder(); }

    public Long getId() { return id; }
    public String getFlagKey() { return flagKey; }
    public void setFlagKey(String flagKey) { this.flagKey = flagKey; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static class Builder {
        private String flagKey;
        private String eventType;
        private String title;
        private String message;
        private Severity severity;
        private boolean read = false;

        public Builder flagKey(String v) { this.flagKey = v; return this; }
        public Builder eventType(String v) { this.eventType = v; return this; }
        public Builder title(String v) { this.title = v; return this; }
        public Builder message(String v) { this.message = v; return this; }
        public Builder severity(Severity v) { this.severity = v; return this; }
        public Builder read(boolean v) { this.read = v; return this; }

        public Notification build() {
            Notification n = new Notification();
            n.flagKey = this.flagKey;
            n.eventType = this.eventType;
            n.title = this.title;
            n.message = this.message;
            n.severity = this.severity;
            n.read = this.read;
            return n;
        }
    }
}

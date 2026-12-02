package com.featureflow.flagservice.dto;

import java.time.Instant;
import java.util.List;

public class ErrorResponse {
    private int status;
    private String error;
    private String message;
    private List<String> details;
    private Instant timestamp;

    public ErrorResponse() {}

    public ErrorResponse(int status, String error, String message, List<String> details, Instant timestamp) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.details = details;
        this.timestamp = timestamp;
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private int status;
        private String error;
        private String message;
        private List<String> details;
        private Instant timestamp;

        public Builder status(int status) { this.status = status; return this; }
        public Builder error(String error) { this.error = error; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder details(List<String> details) { this.details = details; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }

        public ErrorResponse build() {
            ErrorResponse r = new ErrorResponse();
            r.status = this.status;
            r.error = this.error;
            r.message = this.message;
            r.details = this.details;
            r.timestamp = this.timestamp;
            return r;
        }
    }
}

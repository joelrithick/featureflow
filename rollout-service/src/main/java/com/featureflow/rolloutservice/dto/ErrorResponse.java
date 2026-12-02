package com.featureflow.rolloutservice.dto;

import java.time.Instant;
import java.util.List;

public class ErrorResponse {
    private int status;
    private String error;
    private String message;
    private List<String> details;
    private Instant timestamp;

    public ErrorResponse() {}

    public static Builder builder() { return new Builder(); }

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

    public static class Builder {
        private int status;
        private String error;
        private String message;
        private List<String> details;
        private Instant timestamp;

        public Builder status(int v) { this.status = v; return this; }
        public Builder error(String v) { this.error = v; return this; }
        public Builder message(String v) { this.message = v; return this; }
        public Builder details(List<String> v) { this.details = v; return this; }
        public Builder timestamp(Instant v) { this.timestamp = v; return this; }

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

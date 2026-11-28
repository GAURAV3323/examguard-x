package com.examguard.security.event;

public class SecurityThreatEvent {

    private String username;
    private String eventType;
    private String resource;
    private Long resourceId;
    private String ipAddress;
    private int failedAttempts;
    private String severity;
    private long timestamp;

    public SecurityThreatEvent() {
    }

    public SecurityThreatEvent(
            String username,
            String eventType,
            String resource,
            Long resourceId,
            String ipAddress,
            int failedAttempts,
            String severity,
            long timestamp) {

        this.username = username;
        this.eventType = eventType;
        this.resource = resource;
        this.resourceId = resourceId;
        this.ipAddress = ipAddress;
        this.failedAttempts = failedAttempts;
        this.severity = severity;
        this.timestamp = timestamp;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
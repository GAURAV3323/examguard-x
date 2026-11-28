package com.examguard.security.kafka;

import java.time.LocalDateTime;

public class SecurityEvent {

    private String eventType;
    private String identifier;
    private Long paperId;
    private String ipAddress;
    private String message;
    private LocalDateTime timestamp;

    public SecurityEvent() {
    }

    public SecurityEvent(
            String eventType,
            String identifier,
            Long paperId,
            String ipAddress,
            String message,
            LocalDateTime timestamp) {

        this.eventType = eventType;
        this.identifier = identifier;
        this.paperId = paperId;
        this.ipAddress = ipAddress;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public Long getPaperId() {
        return paperId;
    }

    public void setPaperId(Long paperId) {
        this.paperId = paperId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
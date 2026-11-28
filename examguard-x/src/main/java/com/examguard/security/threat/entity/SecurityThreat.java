package com.examguard.security.threat.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "security_threats")
public class SecurityThreat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==============================
    // THREAT INFORMATION
    // ==============================

    private String threatType;

    private String severity;

    @Column(length = 2000)
    private String description;

    private String source;

    // ==============================
    // USER / SECURITY INFORMATION
    // ==============================

    private String username;

    private String eventType;

    private String ipAddress;

    private int failedAttempts;

    private int riskScore;

    // ==============================
    // RESOURCE INFORMATION
    // ==============================

    private String resource;

    private Long resourceId;

    private Long userId;

    private Long examId;

    private Long paperId;

    // ==============================
    // TIMESTAMP / STATUS
    // ==============================

    private LocalDateTime detectedAt;

    private boolean resolved = false;

    private LocalDateTime resolvedAt;

    // ==============================
    // CONSTRUCTOR
    // ==============================

    public SecurityThreat() {
    }

    // ==============================
    // ID
    // ==============================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // ==============================
    // THREAT TYPE
    // ==============================

    public String getThreatType() {
        return threatType;
    }

    public void setThreatType(String threatType) {
        this.threatType = threatType;
    }

    // ==============================
    // SEVERITY
    // ==============================

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    // ==============================
    // DESCRIPTION
    // ==============================

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // ==============================
    // SOURCE
    // ==============================

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    // ==============================
    // USERNAME
    // ==============================

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // ==============================
    // EVENT TYPE
    // ==============================

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    // ==============================
    // IP ADDRESS
    // ==============================

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    // ==============================
    // FAILED ATTEMPTS
    // ==============================

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    // ==============================
    // RISK SCORE
    // ==============================

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    // ==============================
    // RESOURCE
    // ==============================

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    // ==============================
    // RESOURCE ID
    // ==============================

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    // ==============================
    // USER ID
    // ==============================

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    // ==============================
    // EXAM ID
    // ==============================

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    // ==============================
    // PAPER ID
    // ==============================

    public Long getPaperId() {
        return paperId;
    }

    public void setPaperId(Long paperId) {
        this.paperId = paperId;
    }

    // ==============================
    // DETECTED AT
    // ==============================

    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }

    public void setDetectedAt(LocalDateTime detectedAt) {
        this.detectedAt = detectedAt;
    }

    // ==============================
    // RESOLVED
    // ==============================

    public boolean isResolved() {
        return resolved;
    }

    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    // ==============================
    // RESOLVED AT
    // ==============================

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
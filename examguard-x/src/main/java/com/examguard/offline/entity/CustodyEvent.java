
package com.examguard.offline.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "custody_events")
public class CustodyEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Watermark record ID is required")
    @Positive(message = "Watermark record ID must be positive")
    @Column(nullable = false)
    private Long watermarkRecordId;

    @NotBlank(message = "Event type is required")
    @Size(max = 30, message = "Event type cannot exceed 30 characters")
    @Column(nullable = false, length = 30)
    private String eventType;

    @Size(max = 100, message = "Performed by cannot exceed 100 characters")
    @Column(length = 100)
    private String performedBy;

    @Size(max = 255, message = "Location cannot exceed 255 characters")
    @Column(length = 255)
    private String location;

    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    @Column(length = 1000)
    private String remarks;

    @Column(nullable = false)
    private LocalDateTime eventTime;

    // Hash of the previous custody event
    @Column(length = 64)
    private String previousHash;

    // SHA-256 hash of this custody event
    @Column(length = 64)
    private String eventHash;

    public CustodyEvent() {
    }

    @PrePersist
    protected void onCreate() {
        if (eventTime == null) {
            eventTime = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWatermarkRecordId() {
        return watermarkRecordId;
    }

    public void setWatermarkRecordId(Long watermarkRecordId) {
        this.watermarkRecordId = watermarkRecordId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public void setPreviousHash(String previousHash) {
        this.previousHash = previousHash;
    }

    public String getEventHash() {
        return eventHash;
    }

    public void setEventHash(String eventHash) {
        this.eventHash = eventHash;
    }
}

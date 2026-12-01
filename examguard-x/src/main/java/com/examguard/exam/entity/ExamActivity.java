
package com.examguard.exam.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_activities")
public class ExamActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_attempt_id", nullable = false)
    private ExamAttempt examAttempt;

    private String studentId;

    private String activityType;

    private String ipAddress;

    private Integer tabSwitchCount = 0;

    private Integer failedLoginAttempts = 0;

    private Integer examAccessCount = 0;

    private Integer answerSubmissionCount = 0;

    private Double averageSubmissionIntervalSeconds = 0.0;

    private Integer ipChangeCount = 0;

    private Double sessionDurationMinutes = 0.0;

    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public ExamAttempt getExamAttempt() {
        return examAttempt;
    }

    public void setExamAttempt(ExamAttempt examAttempt) {
        this.examAttempt = examAttempt;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Integer getTabSwitchCount() {
        return tabSwitchCount;
    }

    public void setTabSwitchCount(Integer tabSwitchCount) {
        this.tabSwitchCount = tabSwitchCount;
    }

    public Integer getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(Integer failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public Integer getExamAccessCount() {
        return examAccessCount;
    }

    public void setExamAccessCount(Integer examAccessCount) {
        this.examAccessCount = examAccessCount;
    }

    public Integer getAnswerSubmissionCount() {
        return answerSubmissionCount;
    }

    public void setAnswerSubmissionCount(Integer answerSubmissionCount) {
        this.answerSubmissionCount = answerSubmissionCount;
    }

    public Double getAverageSubmissionIntervalSeconds() {
        return averageSubmissionIntervalSeconds;
    }

    public void setAverageSubmissionIntervalSeconds(Double value) {
        this.averageSubmissionIntervalSeconds = value;
    }

    public Integer getIpChangeCount() {
        return ipChangeCount;
    }

    public void setIpChangeCount(Integer ipChangeCount) {
        this.ipChangeCount = ipChangeCount;
    }

    public Double getSessionDurationMinutes() {
        return sessionDurationMinutes;
    }

    public void setSessionDurationMinutes(Double sessionDurationMinutes) {
        this.sessionDurationMinutes = sessionDurationMinutes;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}

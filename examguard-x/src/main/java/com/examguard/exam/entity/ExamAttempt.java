package com.examguard.exam.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam_attempts")
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Student who is attempting the exam
    private Long studentId;

    private String studentEmail;

    // Exam being attempted
    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private OnlineExam exam;

    private LocalDateTime startedAt;

    private LocalDateTime submittedAt;

    private Integer score;

    @Enumerated(EnumType.STRING)
    private AttemptStatus status;

    @PrePersist
    protected void onCreate() {

        if (status == null) {
            status = AttemptStatus.IN_PROGRESS;
        }

        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public OnlineExam getExam() {
        return exam;
    }

    public void setExam(OnlineExam exam) {
        this.exam = exam;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public void setSubmittedAt(
            LocalDateTime submittedAt) {

        this.submittedAt = submittedAt;
    }
}


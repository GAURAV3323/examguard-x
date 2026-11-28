package com.examguard.paper.dto;

import com.examguard.paper.entity.PaperStatus;

import java.time.LocalDateTime;

public class QuestionPaperResponse {

    private Long id;
    private String title;
    private String subject;
    private String examName;
    private PaperStatus status;
    private LocalDateTime createdAt;
    private String content;

    public QuestionPaperResponse(
            Long id,
            String title,
            String subject,
            String examName,
            PaperStatus status,
            LocalDateTime createdAt,
            String content) {

        this.id = id;
        this.title = title;
        this.subject = subject;
        this.examName = examName;
        this.status = status;
        this.createdAt = createdAt;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public String getExamName() {
        return examName;
    }

    public PaperStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getContent() {
        return content;
    }
}
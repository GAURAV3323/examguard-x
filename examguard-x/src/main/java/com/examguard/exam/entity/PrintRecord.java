
package com.examguard.exam.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "print_records")
public class PrintRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private OnlineExam exam;

    @Column(nullable = false)
    private Long authorizedBy;

    @Column(nullable = false)
    private String authorizedPerson;

    @Column(nullable = false)
    private Integer copies;

    @Column(nullable = false)
    private String distributionLocation;

    @Column(nullable = false)
    private String status;

    private LocalDateTime printedAt;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = "AUTHORIZED";
        }
    }

    public Long getId() {
        return id;
    }

    public OnlineExam getExam() {
        return exam;
    }

    public void setExam(OnlineExam exam) {
        this.exam = exam;
    }

    public Long getAuthorizedBy() {
        return authorizedBy;
    }

    public void setAuthorizedBy(Long authorizedBy) {
        this.authorizedBy = authorizedBy;
    }

    public String getAuthorizedPerson() {
        return authorizedPerson;
    }

    public void setAuthorizedPerson(String authorizedPerson) {
        this.authorizedPerson = authorizedPerson;
    }

    public Integer getCopies() {
        return copies;
    }

    public void setCopies(Integer copies) {
        this.copies = copies;
    }

    public String getDistributionLocation() {
        return distributionLocation;
    }

    public void setDistributionLocation(String distributionLocation) {
        this.distributionLocation = distributionLocation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getPrintedAt() {
        return printedAt;
    }

    public void setPrintedAt(LocalDateTime printedAt) {
        this.printedAt = printedAt;
    }
}

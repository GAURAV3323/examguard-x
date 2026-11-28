package com.examguard.paper.controller;

import com.examguard.audit.service.AuditLogService;
import com.examguard.paper.dto.QuestionPaperResponse;
import com.examguard.paper.entity.QuestionPaper;
import com.examguard.paper.service.QuestionPaperService;
import com.examguard.security.kafka.SecurityEvent;
import com.examguard.security.kafka.SecurityEventProducer;
import com.examguard.security.threat.service.SecurityThreatService;
import com.examguard.security.zerotrust.ZeroTrustAccessService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/papers")
public class QuestionPaperController {

    private final QuestionPaperService questionPaperService;
    private final AuditLogService auditLogService;
    private final ZeroTrustAccessService zeroTrustAccessService;
    private final SecurityThreatService securityThreatService;
    private final SecurityEventProducer securityEventProducer;

    public QuestionPaperController(
            QuestionPaperService questionPaperService,
            AuditLogService auditLogService,
            ZeroTrustAccessService zeroTrustAccessService,
            SecurityThreatService securityThreatService,
            SecurityEventProducer securityEventProducer) {

        this.questionPaperService = questionPaperService;
        this.auditLogService = auditLogService;
        this.zeroTrustAccessService = zeroTrustAccessService;
        this.securityThreatService = securityThreatService;
        this.securityEventProducer = securityEventProducer;
    }

    // ==========================================
    // CREATE PAPER
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAMINER')")
    @PostMapping
    public QuestionPaper createPaper(
            @Valid @RequestBody QuestionPaper questionPaper,
            Principal principal,
            HttpServletRequest request) {

        QuestionPaper savedPaper =
                questionPaperService.createPaper(questionPaper);

        auditLogService.createLog(
                null,
                principal.getName(),
                "CREATE_PAPER",
                "QUESTION_PAPER",
                savedPaper.getId(),
                request.getRemoteAddr(),
                "SUCCESS"
        );

        return savedPaper;
    }

    // ==========================================
    // GET ALL PAPERS
    // ==========================================

    @GetMapping
    public List<QuestionPaper> getAllPapers() {

        return questionPaperService.getAllPapers();
    }

    // ==========================================
    // GET PAPER BY ID
    // ==========================================

    @GetMapping("/{id}")
    public QuestionPaper getPaperById(
            @PathVariable Long id) {

        return questionPaperService.getPaperById(id);
    }

    // ==========================================
    // GET DECRYPTED PAPER CONTENT
    // ==========================================

    @GetMapping("/{id}/content")
    public QuestionPaperResponse getDecryptedContent(
            @PathVariable Long id,
            Authentication authentication,
            Principal principal,
            HttpServletRequest request) {

        QuestionPaper paper =
                questionPaperService.getPaperById(id);

        boolean accessAllowed =
                zeroTrustAccessService.canAccessPaper(
                        authentication,
                        paper
                );

        String identifier =
                principal.getName();

        // ==========================================
        // ACCESS DENIED
        // ==========================================

        if (!accessAllowed) {

            securityThreatService.recordFailedAccess(
                    identifier
            );

            boolean suspicious =
                    securityThreatService
                            .isSuspicious(identifier);

            String auditStatus =
                    suspicious
                            ? "SUSPICIOUS"
                            : "DENIED";

            auditLogService.createLog(
                    null,
                    principal.getName(),
                    "ACCESS_PAPER_CONTENT",
                    "QUESTION_PAPER",
                    id,
                    request.getRemoteAddr(),
                    auditStatus
            );

            // ==========================================
            // THREAT DETECTED
            // ==========================================

            if (suspicious) {

                auditLogService.createLog(
                        null,
                        principal.getName(),
                        "THREAT_DETECTED",
                        "SECURITY_SYSTEM",
                        id,
                        request.getRemoteAddr(),
                        "ALERT"
                );

                // Send event to Kafka
                SecurityEvent securityEvent =
                        new SecurityEvent(
                                "THREAT_DETECTED",
                                identifier,
                                id,
                                request.getRemoteAddr(),
                                "Repeated unauthorized access attempt",
                                java.time.LocalDateTime.now()
                        );

                securityEventProducer.publishSecurityEvent(
                        securityEvent
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    suspicious
                            ? "Suspicious activity detected"
                            : "Zero-Trust access denied"
            );
        }

        // ==========================================
        // ACCESS ALLOWED
        // ==========================================

        String content =
                questionPaperService
                        .decryptPaperContent(id);

        auditLogService.createLog(
                null,
                principal.getName(),
                "ACCESS_PAPER_CONTENT",
                "QUESTION_PAPER",
                id,
                request.getRemoteAddr(),
                "SUCCESS"
        );

        return new QuestionPaperResponse(
                paper.getId(),
                paper.getTitle(),
                paper.getSubject(),
                paper.getExamName(),
                paper.getStatus(),
                paper.getCreatedAt(),
                content
        );
    }

    // ==========================================
    // VERIFY PAPER INTEGRITY
    // ==========================================

    @GetMapping("/{id}/integrity")
    public Map<String, Object> verifyIntegrity(
            @PathVariable Long id,
            Principal principal,
            HttpServletRequest request) {

        boolean integrityValid =
                questionPaperService
                        .verifyPaperIntegrity(id);

        auditLogService.createLog(
                null,
                principal.getName(),
                "VERIFY_PAPER_INTEGRITY",
                "QUESTION_PAPER",
                id,
                request.getRemoteAddr(),
                integrityValid
                        ? "SUCCESS"
                        : "FAILED"
        );

        return Map.of(
                "paperId", id,
                "integrityValid", integrityValid,
                "message",
                integrityValid
                        ? "Question paper integrity verified successfully"
                        : "Question paper integrity verification failed"
        );
    }

    // ==========================================
    // UPDATE PAPER
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAMINER')")
    @PutMapping("/{id}")
    public QuestionPaper updatePaper(
            @PathVariable Long id,
            @Valid @RequestBody QuestionPaper questionPaper) {

        return questionPaperService.updatePaper(
                id,
                questionPaper
        );
    }

    // ==========================================
    // SUBMIT PAPER
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAMINER')")
    @PostMapping("/{id}/submit")
    public QuestionPaper submitForApproval(
            @PathVariable Long id,
            Principal principal,
            HttpServletRequest request) {

        QuestionPaper paper =
                questionPaperService
                        .submitForApproval(id);

        auditLogService.createLog(
                null,
                principal.getName(),
                "SUBMIT_PAPER",
                "QUESTION_PAPER",
                paper.getId(),
                request.getRemoteAddr(),
                "SUCCESS"
        );

        return paper;
    }

    // ==========================================
    // APPROVE PAPER
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/{id}/approve")
    public QuestionPaper approvePaper(
            @PathVariable Long id,
            Principal principal,
            HttpServletRequest request) {

        QuestionPaper paper =
                questionPaperService
                        .approvePaper(id);

        auditLogService.createLog(
                null,
                principal.getName(),
                "APPROVE_PAPER",
                "QUESTION_PAPER",
                paper.getId(),
                request.getRemoteAddr(),
                "SUCCESS"
        );

        return paper;
    }

    // ==========================================
    // RELEASE PAPER
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/{id}/release")
    public QuestionPaper releasePaper(
            @PathVariable Long id,
            Principal principal,
            HttpServletRequest request) {

        QuestionPaper paper =
                questionPaperService
                        .releasePaper(id);

        auditLogService.createLog(
                null,
                principal.getName(),
                "RELEASE_PAPER",
                "QUESTION_PAPER",
                paper.getId(),
                request.getRemoteAddr(),
                "SUCCESS"
        );

        return paper;
    }
}
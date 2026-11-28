package com.examguard.audit.controller;

import com.examguard.audit.service.AuditLogService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(
            AuditLogService auditLogService) {

        this.auditLogService = auditLogService;
    }

    // ==========================================
    // VERIFY AUDIT CHAIN
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER', 'INVESTIGATOR')")
    @GetMapping("/verify")
    public Map<String, Object> verifyAuditChain() {

        boolean valid =
                auditLogService.verifyAuditChain();

        return Map.of(
                "valid", valid,
                "message",
                valid
                        ? "Audit log integrity verified successfully"
                        : "Audit log integrity verification failed"
        );
    }

    // ==========================================
    // GET ALL AUDIT LOGS
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER', 'INVESTIGATOR')")
    @GetMapping
    public Object getAllLogs() {

        return auditLogService.getAllLogs();
    }
}
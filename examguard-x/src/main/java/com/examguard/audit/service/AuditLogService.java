package com.examguard.audit.service;

import com.examguard.audit.entity.AuditLog;
import com.examguard.audit.repository.AuditLogRepository;
import com.examguard.security.integrity.IntegrityService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final IntegrityService integrityService;

    public AuditLogService(
            AuditLogRepository auditLogRepository,
            IntegrityService integrityService) {

        this.auditLogRepository = auditLogRepository;
        this.integrityService = integrityService;
    }

    // ==========================================
    // CREATE AUDIT LOG
    // ==========================================

    public AuditLog createLog(
            Long userId,
            String userEmail,
            String action,
            String resource,
            Long resourceId,
            String ipAddress,
            String status) {

        AuditLog auditLog = new AuditLog();

        auditLog.setUserId(userId);
        auditLog.setUserEmail(userEmail);
        auditLog.setAction(action);
        auditLog.setResource(resource);
        auditLog.setResourceId(resourceId);
        auditLog.setIpAddress(ipAddress);
        auditLog.setStatus(status);

        // Get the previous audit record
        String previousHash =
                auditLogRepository
                        .findTopByOrderByIdDesc()
                        .map(AuditLog::getRecordHash)
                        .orElse("GENESIS");

        auditLog.setPreviousHash(previousHash);

        // Build data for hashing
        String dataToHash =
                String.valueOf(userId)
                        + "|"
                        + userEmail
                        + "|"
                        + action
                        + "|"
                        + resource
                        + "|"
                        + resourceId
                        + "|"
                        + ipAddress
                        + "|"
                        + status
                        + "|"
                        + previousHash;

        // Generate SHA-256 hash
        String recordHash =
                integrityService.generateHash(
                        dataToHash
                );

        auditLog.setRecordHash(recordHash);

        return auditLogRepository.save(auditLog);
    }

    // ==========================================
    // GET ALL AUDIT LOGS
    // ==========================================

    public List<AuditLog> getAllLogs() {

        return auditLogRepository.findAll();
    }

    // ==========================================
    // VERIFY AUDIT CHAIN
    // ==========================================

    public boolean verifyAuditChain() {

        List<AuditLog> logs =
                auditLogRepository.findAll();

        // Empty audit table = valid
        if (logs.isEmpty()) {
            return true;
        }

        String previousHash = "GENESIS";

        for (AuditLog log : logs) {

            // --------------------------------------
            // 1. Check previous hash
            // --------------------------------------

            if (!previousHash.equals(
                    log.getPreviousHash())) {

                return false;
            }

            // --------------------------------------
            // 2. Recreate original data
            // --------------------------------------

            String dataToHash =
                    String.valueOf(log.getUserId())
                            + "|"
                            + log.getUserEmail()
                            + "|"
                            + log.getAction()
                            + "|"
                            + log.getResource()
                            + "|"
                            + log.getResourceId()
                            + "|"
                            + log.getIpAddress()
                            + "|"
                            + log.getStatus()
                            + "|"
                            + log.getPreviousHash();

            // --------------------------------------
            // 3. Generate hash again
            // --------------------------------------

            String calculatedHash =
                    integrityService.generateHash(
                            dataToHash
                    );

            // --------------------------------------
            // 4. Compare hashes
            // --------------------------------------

            if (!calculatedHash.equals(
                    log.getRecordHash())) {

                return false;
            }

            // --------------------------------------
            // 5. Current hash becomes next previous
            // --------------------------------------

            previousHash =
                    log.getRecordHash();
        }

        return true;
    }
}
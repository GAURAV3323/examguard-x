package com.examguard.security.kafka;

import com.examguard.security.threat.entity.SecurityThreat;
import com.examguard.security.threat.repository.SecurityThreatRepository;
import com.examguard.security.threat.service.SecurityThreatService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SecurityEventConsumer {

    private final ObjectMapper objectMapper;
    private final SecurityThreatRepository securityThreatRepository;
    private final SecurityThreatService securityThreatService;

    public SecurityEventConsumer(
            ObjectMapper objectMapper,
            SecurityThreatRepository securityThreatRepository,
            SecurityThreatService securityThreatService) {

        this.objectMapper = objectMapper;
        this.securityThreatRepository =
                securityThreatRepository;
        this.securityThreatService =
                securityThreatService;
    }

    // ==========================================
    // CONSUME SECURITY EVENT
    // ==========================================

    @KafkaListener(
            topics = KafkaTopicConfig.SECURITY_EVENTS_TOPIC,
            groupId = "examguard-security-group"
    )
    public void consumeSecurityEvent(
            String eventJson) {

        try {

            // ==========================================
            // CONVERT JSON → SECURITY EVENT
            // ==========================================

            SecurityEvent event =
                    objectMapper.readValue(
                            eventJson,
                            SecurityEvent.class
                    );

            System.out.println(
                    "=========================================="
            );

            System.out.println(
                    "🚨 EXAMGUARD SECURITY EVENT RECEIVED"
            );

            System.out.println(
                    "Event Type : "
                            + event.getEventType()
            );

            System.out.println(
                    "Identifier : "
                            + event.getIdentifier()
            );

            System.out.println(
                    "Paper ID   : "
                            + event.getPaperId()
            );

            System.out.println(
                    "IP Address : "
                            + event.getIpAddress()
            );

            System.out.println(
                    "Message    : "
                            + event.getMessage()
            );

            System.out.println(
                    "Timestamp  : "
                            + event.getTimestamp()
            );

            // ==========================================
            // GET FAILED ATTEMPTS FROM REDIS
            // ==========================================

            int failedAttempts =
                    securityThreatService
                            .getFailedAttempts(
                                    event.getIdentifier()
                            );

            // ==========================================
            // CALCULATE RISK SCORE
            // ==========================================

            int riskScore =
                    calculateRiskScore(
                            failedAttempts
                    );

            // ==========================================
            // DETERMINE SEVERITY
            // ==========================================

            String severity =
                    calculateSeverity(
                            riskScore
                    );

            // ==========================================
            // CREATE SECURITY THREAT
            // ==========================================

            SecurityThreat threat =
                    new SecurityThreat();

            threat.setUsername(
                    event.getIdentifier()
            );

            threat.setEventType(
                    event.getEventType()
            );

            threat.setResource(
                    "QUESTION_PAPER"
            );

            threat.setResourceId(
                    event.getPaperId()
            );

            threat.setIpAddress(
                    event.getIpAddress()
            );

            threat.setFailedAttempts(
                    failedAttempts
            );

            threat.setRiskScore(
                    riskScore
            );

            threat.setSeverity(
                    severity
            );

            threat.setDetectedAt(
                    event.getTimestamp() != null
                            ? event.getTimestamp()
                            : LocalDateTime.now()
            );

            // ==========================================
            // SAVE TO MYSQL
            // ==========================================

            SecurityThreat savedThreat =
                    securityThreatRepository.save(
                            threat
                    );

            System.out.println(
                    "✅ Security threat saved."
            );

            System.out.println(
                    "Threat ID  : "
                            + savedThreat.getId()
            );

            System.out.println(
                    "Risk Score : "
                            + savedThreat.getRiskScore()
            );

            System.out.println(
                    "Severity   : "
                            + savedThreat.getSeverity()
            );

            System.out.println(
                    "=========================================="
            );

        } catch (Exception exception) {

            System.err.println(
                    "❌ Failed to process security event"
            );

            exception.printStackTrace();
        }
    }

    // ==========================================
    // RISK SCORE
    // ==========================================

    private int calculateRiskScore(
            int failedAttempts) {

        if (failedAttempts >= 10) {
            return 100;
        }

        if (failedAttempts >= 8) {
            return 90;
        }

        if (failedAttempts >= 6) {
            return 75;
        }

        if (failedAttempts >= 5) {
            return 60;
        }

        return 30;
    }

    // ==========================================
    // SEVERITY
    // ==========================================

    private String calculateSeverity(
            int riskScore) {

        if (riskScore >= 90) {
            return "CRITICAL";
        }

        if (riskScore >= 75) {
            return "HIGH";
        }

        if (riskScore >= 60) {
            return "MEDIUM";
        }

        return "LOW";
    }
}
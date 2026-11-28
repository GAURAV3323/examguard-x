package com.examguard.security.event;

import com.examguard.security.threat.entity.SecurityThreat;
import com.examguard.security.threat.repository.SecurityThreatRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ThreatProcessingService {

    private final SecurityThreatRepository securityThreatRepository;

    public ThreatProcessingService(
            SecurityThreatRepository securityThreatRepository) {

        this.securityThreatRepository =
                securityThreatRepository;
    }

    // ==========================================
    // PROCESS SECURITY THREAT
    // ==========================================

    public void processThreat(SecurityThreatEvent event) {

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "🔍 PROCESSING SECURITY THREAT"
        );

        System.out.println(
                "User: " + event.getUsername()
        );

        System.out.println(
                "Event: " + event.getEventType()
        );

        System.out.println(
                "Failed Attempts: "
                        + event.getFailedAttempts()
        );

        System.out.println(
                "Severity: " + event.getSeverity()
        );

        // ==========================================
        // CALCULATE RISK SCORE
        // ==========================================

        int riskScore =
                calculateRiskScore(event);

        System.out.println(
                "Risk Score: " + riskScore + "/100"
        );

        // ==========================================
        // SAVE THREAT TO MYSQL
        // ==========================================

        SecurityThreat threat =
                new SecurityThreat();

        threat.setUsername(
                event.getUsername()
        );

        threat.setEventType(
                event.getEventType()
        );

        threat.setResource(
                event.getResource()
        );

        threat.setResourceId(
                event.getResourceId()
        );

        threat.setIpAddress(
                event.getIpAddress()
        );

        threat.setFailedAttempts(
                event.getFailedAttempts()
        );

        threat.setSeverity(
                event.getSeverity()
        );

        threat.setRiskScore(
                riskScore
        );

        threat.setDetectedAt(
                LocalDateTime.now()
        );

        securityThreatRepository.save(threat);

        System.out.println(
                "✅ Security threat saved to MySQL"
        );

        // ==========================================
        // RISK LEVEL
        // ==========================================

        if (riskScore >= 80) {

            System.out.println(
                    "🚨 CRITICAL SECURITY THREAT"
            );

        } else if (riskScore >= 50) {

            System.out.println(
                    "⚠️ HIGH SECURITY RISK"
            );

        } else {

            System.out.println(
                    "ℹ️ LOW SECURITY RISK"
            );
        }

        System.out.println(
                "=========================================="
        );
    }

    // ==========================================
    // CALCULATE RISK SCORE
    // ==========================================

    private int calculateRiskScore(
            SecurityThreatEvent event) {

        int score = 0;

        // Failed attempts
        score += Math.min(
                event.getFailedAttempts() * 15,
                60
        );

        // Severity
        if ("HIGH".equalsIgnoreCase(
                event.getSeverity())) {

            score += 30;

        } else if ("MEDIUM".equalsIgnoreCase(
                event.getSeverity())) {

            score += 20;
        }

        return Math.min(score, 100);
    }
}
package com.examguard.security.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class SecurityThreatConsumer {

    private final ThreatProcessingService threatProcessingService;

    public SecurityThreatConsumer(
            ThreatProcessingService threatProcessingService) {

        this.threatProcessingService =
                threatProcessingService;
    }

    // ==========================================
    // CONSUME SECURITY THREAT EVENTS
    // ==========================================

    @KafkaListener(
            topics = "examguard-security-threats",
            groupId = "examguard-security-group"
    )
    public void consumeThreat(
            SecurityThreatEvent event) {

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "🚨 EXAMGUARD-X SECURITY THREAT RECEIVED"
        );

        System.out.println(
                "Username: " + event.getUsername()
        );

        System.out.println(
                "Event Type: " + event.getEventType()
        );

        System.out.println(
                "Resource: " + event.getResource()
        );

        System.out.println(
                "Resource ID: " + event.getResourceId()
        );

        System.out.println(
                "IP Address: " + event.getIpAddress()
        );

        System.out.println(
                "Failed Attempts: "
                        + event.getFailedAttempts()
        );

        System.out.println(
                "Severity: " + event.getSeverity()
        );

        System.out.println(
                "Timestamp: " + event.getTimestamp()
        );

        System.out.println(
                "=========================================="
        );

        // Send event to threat processing service
        threatProcessingService.processThreat(event);
    }
}
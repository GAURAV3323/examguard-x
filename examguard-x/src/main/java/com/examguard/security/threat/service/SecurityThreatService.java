package com.examguard.security.threat.service;

import com.examguard.security.threat.entity.SecurityThreat;
import com.examguard.security.threat.repository.SecurityThreatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SecurityThreatService {

    private final SecurityThreatRepository securityThreatRepository;

    public SecurityThreatService(SecurityThreatRepository securityThreatRepository) {
        this.securityThreatRepository = securityThreatRepository;
    }

    // Tracks failed attempts in memory for the current application session.
    private final ConcurrentMap<String, AtomicInteger> failedAttempts = new ConcurrentHashMap<>();

    // Number of failed attempts after which activity is considered suspicious.
    private static final int SUSPICIOUS_THRESHOLD = 5;

    // Record a failed access attempt. Persist a threat once when the threshold is reached.
    public void recordFailedAccess(String email) {
        if (email == null || email.isBlank()) {
            return;
        }

        String identifier = email.trim().toLowerCase();
        int attempts = failedAttempts
                .computeIfAbsent(identifier, key -> new AtomicInteger(0))
                .incrementAndGet();

        // Save one threat record when the count first reaches the threshold.
        if (attempts == SUSPICIOUS_THRESHOLD) {
            SecurityThreat threat = new SecurityThreat();
            threat.setThreatType("SUSPICIOUS_LOGIN");
            threat.setSeverity("HIGH");
            threat.setDescription("Repeated failed login attempts reached the suspicious activity threshold.");
            threat.setSource("Authentication");
            threat.setUsername(identifier);
            threat.setEventType("FAILED_LOGIN");
            threat.setIpAddress("UNKNOWN");
            threat.setFailedAttempts(attempts);
            threat.setRiskScore(75);
            threat.setResource("Authentication");
            threat.setDetectedAt(LocalDateTime.now());
            threat.setResolved(false);

            securityThreatRepository.save(threat);
        }
    }

    public int getFailedAttempts(String email) {
        if (email == null || email.isBlank()) {
            return 0;
        }

        AtomicInteger attempts = failedAttempts.get(email.trim().toLowerCase());
        return attempts == null ? 0 : attempts.get();
    }

    public boolean isSuspicious(String email) {
        return getFailedAttempts(email) >= SUSPICIOUS_THRESHOLD;
    }

    public void resetFailedAttempts(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        failedAttempts.remove(email.trim().toLowerCase());
    }
}

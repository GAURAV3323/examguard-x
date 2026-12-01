
package com.examguard.security.threat.service;

import com.examguard.security.threat.entity.SecurityThreat;
import com.examguard.security.threat.repository.SecurityThreatRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class SecurityThreatService {

    private final SecurityThreatRepository securityThreatRepository;
    private final StringRedisTemplate redisTemplate;

    private static final int SUSPICIOUS_THRESHOLD = 5;
    private static final String KEY_PREFIX = "examguard:failed-login:";

    private static final Duration COUNTER_TTL =
            Duration.ofHours(24);

    public SecurityThreatService(
            SecurityThreatRepository securityThreatRepository,
            StringRedisTemplate redisTemplate) {

        this.securityThreatRepository = securityThreatRepository;
        this.redisTemplate = redisTemplate;
    }

    public void recordFailedAccess(String email) {

        if (email == null || email.isBlank()) {
            return;
        }

        String identifier = email.trim().toLowerCase();
        String key = KEY_PREFIX + identifier;

        Long count = redisTemplate.opsForValue().increment(key);

        if (count == null) {
            throw new IllegalStateException(
                    "Could not update failed-login counter in Redis"
            );
        }

        // Set expiry only when the counter is first created.
        if (count == 1) {
            redisTemplate.expire(key, COUNTER_TTL);
        }

        System.out.println(
                "FAILED LOGIN COUNT IN REDIS: " + count
        );

        if (count == SUSPICIOUS_THRESHOLD) {
            saveSuspiciousThreat(identifier, count.intValue());
        }
    }

    private void saveSuspiciousThreat(
            String identifier,
            int attempts) {

        try {
            SecurityThreat threat = new SecurityThreat();

            threat.setThreatType("SUSPICIOUS_LOGIN");
            threat.setSeverity("HIGH");

            threat.setDescription(
                    "Repeated failed login attempts reached the suspicious activity threshold."
            );

            threat.setSource("Authentication");
            threat.setUsername(identifier);
            threat.setEventType("FAILED_LOGIN");
            threat.setIpAddress("UNKNOWN");
            threat.setFailedAttempts(attempts);
            threat.setRiskScore(75);
            threat.setResource("Authentication");
            threat.setDetectedAt(LocalDateTime.now());
            threat.setResolved(false);

            SecurityThreat savedThreat =
                    securityThreatRepository.save(threat);

            System.out.println(
                    "SECURITY THREAT SAVED. ID: "
                            + savedThreat.getId()
            );

        } catch (Exception e) {
            System.err.println(
                    "FAILED TO SAVE SECURITY THREAT:"
            );
            throw new RuntimeException(e);
        }
    }

    public int getFailedAttempts(String email) {

        if (email == null || email.isBlank()) {
            return 0;
        }

        String key = KEY_PREFIX + email.trim().toLowerCase();

        String value = redisTemplate.opsForValue().get(key);

        if (value == null) {
            return 0;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Invalid failed-login counter in Redis",
                    e
            );
        }
    }

    public boolean isSuspicious(String email) {
        return getFailedAttempts(email) >= SUSPICIOUS_THRESHOLD;
    }

    public void resetFailedAttempts(String email) {

        if (email == null || email.isBlank()) {
            return;
        }

        String key = KEY_PREFIX + email.trim().toLowerCase();

        redisTemplate.delete(key);
    }
}

package com.examguard.security.threat;

import com.examguard.security.threat.entity.SecurityThreat;
import com.examguard.security.threat.repository.SecurityThreatRepository;
import com.examguard.security.threat.service.SecurityThreatService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/security/threat-status")
public class SecurityThreatController {

    private final SecurityThreatService securityThreatService;
    private final SecurityThreatRepository securityThreatRepository;

    public SecurityThreatController(
            SecurityThreatService securityThreatService,
            SecurityThreatRepository securityThreatRepository) {
        this.securityThreatService = securityThreatService;
        this.securityThreatRepository = securityThreatRepository;
    }

    @GetMapping("/status")
    public Map<String, Object> getThreatStatus(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Map.of(
                    "authenticated", false,
                    "suspicious", false,
                    "failedAttempts", 0
            );
        }

        String identifier = authentication.getName();
        int failedAttempts = securityThreatService.getFailedAttempts(identifier);
        boolean suspicious = securityThreatService.isSuspicious(identifier);

        return Map.of(
                "authenticated", true,
                "identifier", identifier,
                "failedAttempts", failedAttempts,
                "suspicious", suspicious
        );
    }

    @GetMapping("/all")
    public List<SecurityThreat> getAllThreats() {
        return securityThreatRepository.findAllByOrderByDetectedAtDesc();
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getSecurityDashboard() {
        List<SecurityThreat> threats = securityThreatRepository.findAll();

        long criticalThreats = countBySeverity(threats, "CRITICAL");
        long highThreats = countBySeverity(threats, "HIGH");
        long mediumThreats = countBySeverity(threats, "MEDIUM");
        long lowThreats = countBySeverity(threats, "LOW");

        double averageRiskScore = threats.stream()
                .mapToInt(SecurityThreat::getRiskScore)
                .average()
                .orElse(0.0);

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalThreats", threats.size());
        dashboard.put("criticalThreats", criticalThreats);
        dashboard.put("highThreats", highThreats);
        dashboard.put("mediumThreats", mediumThreats);
        dashboard.put("lowThreats", lowThreats);
        dashboard.put("averageRiskScore", averageRiskScore);
        return dashboard;
    }

    private long countBySeverity(List<SecurityThreat> threats, String severity) {
        return threats.stream()
                .filter(threat -> severity.equalsIgnoreCase(threat.getSeverity()))
                .count();
    }

    @PostMapping("/reset")
    public Map<String, Object> resetThreatStatus(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Map.of(
                    "success", false,
                    "message", "User is not authenticated"
            );
        }

        securityThreatService.resetFailedAttempts(authentication.getName());
        return Map.of(
                "success", true,
                "message", "Threat counter reset successfully"
        );
    }
}

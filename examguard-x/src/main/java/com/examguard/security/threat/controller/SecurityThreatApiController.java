package com.examguard.security.threat.controller;

import com.examguard.security.threat.entity.SecurityThreat;
import com.examguard.security.threat.repository.SecurityThreatRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/security/threats")
public class SecurityThreatApiController {

    private final SecurityThreatRepository securityThreatRepository;

    public SecurityThreatApiController(
            SecurityThreatRepository securityThreatRepository) {

        this.securityThreatRepository =
                securityThreatRepository;
    }

    // ==========================================
    // GET ALL THREATS
    // ==========================================

    @GetMapping
    public List<SecurityThreat> getAllThreats() {

        return securityThreatRepository
                .findAllByOrderByDetectedAtDesc();
    }

    // ==========================================
    // GET THREATS BY USER
    // ==========================================

    @GetMapping("/user/{username}")
    public List<SecurityThreat> getThreatsByUser(
            @PathVariable String username) {

        return securityThreatRepository
                .findByUsernameOrderByDetectedAtDesc(
                        username
                );
    }

    // ==========================================
    // GET THREATS BY SEVERITY
    // ==========================================

    @GetMapping("/severity/{severity}")
    public List<SecurityThreat> getThreatsBySeverity(
            @PathVariable String severity) {

        return securityThreatRepository
                .findBySeverityOrderByDetectedAtDesc(
                        severity
                );
    }
}
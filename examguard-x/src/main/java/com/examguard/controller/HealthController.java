
package com.examguard.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public Map<String, Object> health() {

        return Map.of(
                "application", "ExamGuard-X",
                "status", "UP",
                "message", "Spring Boot backend is running",
                "service", "Secure Examination Paper Management System"
        );
    }
}

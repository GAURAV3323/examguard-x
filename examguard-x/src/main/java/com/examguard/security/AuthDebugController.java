package com.examguard.security;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthDebugController {

    @GetMapping("/api/debug/auth")
    public Map<String, Object> checkAuthentication(
            Authentication authentication) {

        if (authentication == null) {
            return Map.of(
                    "authenticated", false,
                    "message", "Authentication is NULL"
            );
        }

        return Map.of(
                "authenticated",
                authentication.isAuthenticated(),

                "name",
                authentication.getName(),

                "authorities",
                authentication.getAuthorities()
                        .stream()
                        .map(Object::toString)
                        .toList()
        );
    }
}
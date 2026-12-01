
package com.examguard.auth.controller;

import com.examguard.auth.dto.LoginRequest;
import com.examguard.auth.dto.LoginResponse;
import com.examguard.auth.dto.MfaVerifyRequest;
import com.examguard.auth.service.AuthService;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // STUDENT REGISTRATION
    @PostMapping("/register")
    public String registerStudent(
            @RequestBody Map<String, String> request) {

        return authService.registerStudent(
                request.get("name"),
                request.get("email"),
                request.get("password")
        );
    }

    // PASSWORD LOGIN
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        authService.login(request);
        return "MFA code generated. Check application console.";
    }

    // VERIFY MFA
    @PostMapping("/verify-mfa")
    public LoginResponse verifyMfa(
            @RequestBody MfaVerifyRequest request) {

        return authService.verifyMfa(
                request.getEmail(),
                request.getCode()
        );
    }
}

package com.examguard.auth.service;

import com.examguard.auth.dto.LoginRequest;
import com.examguard.auth.dto.LoginResponse;
import com.examguard.auth.mfa.MfaService;
import com.examguard.auth.security.JwtService;
import com.examguard.security.threat.service.SecurityThreatService;
import com.examguard.user.entity.User;
import com.examguard.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MfaService mfaService;
    private final SecurityThreatService securityThreatService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            MfaService mfaService,
            SecurityThreatService securityThreatService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mfaService = mfaService;
        this.securityThreatService = securityThreatService;
    }

    // PASSWORD LOGIN
    public String login(LoginRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new RuntimeException("Invalid email or password");
        }

        String identifier = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(request.getEmail().trim())
                .orElseThrow(() -> {
                    securityThreatService.recordFailedAccess(identifier);
                    return new RuntimeException("Invalid email or password");
                });

        // Check account status
        if (!user.isActive()) {
            securityThreatService.recordFailedAccess(identifier);
            throw new RuntimeException("User account is inactive");
        }

        // Check password
        if (request.getPassword() == null
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            securityThreatService.recordFailedAccess(identifier);
            throw new RuntimeException("Invalid email or password");
        }

        // Reset the in-memory failed-attempt counter after successful password authentication.
        securityThreatService.resetFailedAttempts(identifier);

        // Generate MFA code
        String mfaCode = mfaService.generateCode();
        user.setMfaCode(mfaCode);
        user.setMfaCodeExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);

        // Prototype MFA code output (replace with email/SMS delivery in a production system).
        System.out.println("=================================");
        System.out.println("MFA CODE FOR " + user.getEmail() + " : " + mfaCode);
        System.out.println("=================================");

        return "MFA code generated. Check application console.";
    }

    // VERIFY MFA
    public LoginResponse verifyMfa(String email, String enteredCode) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isActive()) {
            throw new RuntimeException("User account is inactive");
        }

        // Check whether MFA verification is pending
        if (user.getMfaCode() == null || user.getMfaCodeExpiry() == null) {
            throw new RuntimeException("No MFA verification is pending");
        }

        // Check MFA expiry
        if (LocalDateTime.now().isAfter(user.getMfaCodeExpiry())) {
            user.setMfaCode(null);
            user.setMfaCodeExpiry(null);
            userRepository.save(user);
            throw new RuntimeException("MFA code has expired");
        }

        // Check MFA code
        if (!mfaService.verifyCode(user.getMfaCode(), enteredCode)) {
            throw new RuntimeException("Invalid MFA code");
        }

        // MFA success: generate JWT
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        // Remove the used MFA code
        user.setMfaCode(null);
        user.setMfaCodeExpiry(null);
        userRepository.save(user);

        return new LoginResponse(
                "Login successful",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                token
        );
    }
}

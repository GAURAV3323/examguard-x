
package com.examguard.auth.service;

import com.examguard.auth.dto.LoginRequest;
import com.examguard.auth.dto.LoginResponse;
import com.examguard.auth.mfa.MfaService;
import com.examguard.auth.security.JwtService;
import com.examguard.security.threat.service.SecurityThreatService;
import com.examguard.user.entity.User;
import com.examguard.user.entity.UserRole;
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

    // STUDENT REGISTRATION
    public String registerStudent(
            String name,
            String email,
            String password) {

        if (name == null || name.isBlank()) {
            throw new RuntimeException("Name is required");
        }

        if (email == null || email.isBlank()
                || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new RuntimeException("Enter a valid email address");
        }

        if (password == null || password.length() < 8) {
            throw new RuntimeException("Password must contain at least 8 characters");
        }

        String cleanEmail = email.trim().toLowerCase();

        if (userRepository.findByEmail(cleanEmail).isPresent()) {
            throw new RuntimeException("An account with this email already exists");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(cleanEmail);
        user.setPassword(passwordEncoder.encode(password));

        // Public registration can ONLY create STUDENT accounts.
        user.setRole(UserRole.STUDENT);
        user.setActive(true);

        userRepository.save(user);

        return "Student account created successfully. You can now log in.";
    }

    // PASSWORD LOGIN
    public String login(LoginRequest request) {

        if (request == null || request.getEmail() == null
                || request.getEmail().isBlank()) {
            throw new RuntimeException("Invalid email or password");
        }

        String identifier = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(request.getEmail().trim())
                .orElseThrow(() -> {
                    securityThreatService.recordFailedAccess(identifier);
                    return new RuntimeException("Invalid email or password");
                });

        if (!user.isActive()) {
            securityThreatService.recordFailedAccess(identifier);
            throw new RuntimeException("User account is inactive");
        }

        if (request.getPassword() == null
                || !passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            securityThreatService.recordFailedAccess(identifier);
            throw new RuntimeException("Invalid email or password");
        }

        securityThreatService.resetFailedAttempts(identifier);

        String mfaCode = mfaService.generateCode();

        user.setMfaCode(mfaCode);
        user.setMfaCodeExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);

        System.out.println("=================================");
        System.out.println("MFA CODE FOR " + user.getEmail() + " : " + mfaCode);
        System.out.println("=================================");

        return "MFA code generated. Check application console.";
    }

    // VERIFY MFA
    public LoginResponse verifyMfa(
            String email,
            String enteredCode) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isActive()) {
            throw new RuntimeException("User account is inactive");
        }

        if (user.getMfaCode() == null
                || user.getMfaCodeExpiry() == null) {
            throw new RuntimeException("No MFA verification is pending");
        }

        if (LocalDateTime.now().isAfter(user.getMfaCodeExpiry())) {
            user.setMfaCode(null);
            user.setMfaCodeExpiry(null);
            userRepository.save(user);
            throw new RuntimeException("MFA code has expired");
        }

        if (!mfaService.verifyCode(user.getMfaCode(), enteredCode)) {
            throw new RuntimeException("Invalid MFA code");
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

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

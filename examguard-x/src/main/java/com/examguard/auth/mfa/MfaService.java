package com.examguard.auth.mfa;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class MfaService {

    private final SecureRandom secureRandom =
            new SecureRandom();

    /**
     * Generates a 6-digit MFA verification code.
     */
    public String generateCode() {

        int code =
                100000 + secureRandom.nextInt(900000);

        return String.valueOf(code);
    }

    /**
     * Verifies whether the entered MFA code
     * matches the generated code.
     */
    public boolean verifyCode(
            String generatedCode,
            String enteredCode) {

        if (generatedCode == null
                || enteredCode == null) {

            return false;
        }

        return generatedCode.equals(enteredCode);
    }
}
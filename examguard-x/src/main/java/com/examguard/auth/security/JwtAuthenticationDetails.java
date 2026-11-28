package com.examguard.auth.security;

public class JwtAuthenticationDetails {

    private final boolean mfaVerified;

    public JwtAuthenticationDetails(boolean mfaVerified) {
        this.mfaVerified = mfaVerified;
    }

    public boolean isMfaVerified() {
        return mfaVerified;
    }
}

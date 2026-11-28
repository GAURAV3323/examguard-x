package com.examguard.security.zerotrust;

import com.examguard.paper.entity.PaperStatus;
import com.examguard.paper.entity.QuestionPaper;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class ZeroTrustAccessService {

    public boolean canAccessPaper(
            Authentication authentication,
            QuestionPaper paper) {

        // ==========================================
        // 1. AUTHENTICATION MUST EXIST
        // ==========================================

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return false;
        }

        // ==========================================
        // 2. PAPER MUST EXIST
        // ==========================================

        if (paper == null) {
            return false;
        }

        // ==========================================
        // 3. MFA VERIFICATION
        // ==========================================
        //
        // Your JwtAuthenticationFilter already verifies
        // the JWT's mfaVerified claim before creating
        // the authenticated user.
        //
        // Therefore we do not check
        // JwtAuthenticationDetails here.
        //

        // ==========================================
        // 4. GET USER ROLE
        // ==========================================

        String role =
                authentication.getAuthorities()
                        .stream()
                        .map(authority ->
                                authority.getAuthority())
                        .findFirst()
                        .orElse("");

        // ==========================================
        // 5. ROLE + PAPER STATUS RULES
        // ==========================================

        // ADMIN
        if (role.equals("ROLE_ADMIN")) {

            return true;
        }

        // EXAMINER
        if (role.equals("ROLE_EXAMINER")) {

            return paper.getStatus() == PaperStatus.DRAFT
                    || paper.getStatus()
                    == PaperStatus.PENDING_APPROVAL;
        }

        // EXAM OFFICER
        if (role.equals("ROLE_EXAM_OFFICER")) {

            return paper.getStatus() == PaperStatus.APPROVED
                    || paper.getStatus()
                    == PaperStatus.RELEASED;
        }

        // INVESTIGATOR
        if (role.equals("ROLE_INVESTIGATOR")) {

            return paper.getStatus() == PaperStatus.RELEASED
                    || paper.getStatus()
                    == PaperStatus.LOCKED;
        }

        // Unknown role
        return false;
    }
}
package com.examguard.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(
            JwtService jwtService) {

        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        System.out.println(
                "JWT FILTER -> "
                        + request.getMethod()
                        + " "
                        + request.getRequestURI()
        );

        // ==========================================
        // CHECK AUTHORIZATION HEADER
        // ==========================================

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            System.out.println(
                    "JWT FILTER -> No Bearer token found"
            );

            filterChain.doFilter(
                    request,
                    response
            );

            return;
        }

        String token =
                authorizationHeader.substring(7);

        try {

            // ==========================================
            // EXTRACT JWT INFORMATION
            // ==========================================

            String email =
                    jwtService.extractEmail(token);

            String role =
                    jwtService.extractRole(token);

            boolean mfaVerified =
                    jwtService.isMfaVerified(token);

            System.out.println(
                    "JWT FILTER -> Email: "
                            + email
            );

            System.out.println(
                    "JWT FILTER -> Role: "
                            + role
            );

            System.out.println(
                    "JWT FILTER -> MFA: "
                            + mfaVerified
            );

            // ==========================================
            // MFA CHECK
            // ==========================================

            if (!mfaVerified) {

                System.out.println(
                        "JWT FILTER -> MFA NOT VERIFIED"
                );

                filterChain.doFilter(
                        request,
                        response
                );

                return;
            }

            // ==========================================
            // CREATE AUTHENTICATION
            // ==========================================

            if (email != null
                    && role != null
                    && SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {

                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority(
                                "ROLE_" + role
                        );

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(authority)
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(
                                authentication
                        );

                System.out.println(
                        "JWT FILTER -> AUTHENTICATED"
                );

                System.out.println(
                        "JWT FILTER -> Authority: ROLE_"
                                + role
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "=========================================="
            );

            System.out.println(
                    "JWT FILTER -> INVALID TOKEN"
            );

            System.out.println(
                    "JWT FILTER -> "
                            + e.getClass().getName()
            );

            System.out.println(
                    "JWT FILTER -> "
                            + e.getMessage()
            );

            System.out.println(
                    "=========================================="
            );

            SecurityContextHolder
                    .clearContext();
        }

        // ==========================================
        // CONTINUE FILTER CHAIN
        // ==========================================

        filterChain.doFilter(
                request,
                response
        );
    }
}
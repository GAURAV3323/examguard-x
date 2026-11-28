package com.examguard.user.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private boolean active;

    // ==========================================
    // MFA FIELDS
    // ==========================================

    private String mfaCode;

    private LocalDateTime mfaCodeExpiry;

    // ==========================================
    // DEFAULT VALUES
    // ==========================================

    @PrePersist
    protected void onCreate() {

        if (role == null) {
            role = UserRole.EXAMINER;
        }

        active = true;
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getMfaCode() {
        return mfaCode;
    }

    public void setMfaCode(String mfaCode) {
        this.mfaCode = mfaCode;
    }

    public LocalDateTime getMfaCodeExpiry() {
        return mfaCodeExpiry;
    }

    public void setMfaCodeExpiry(
            LocalDateTime mfaCodeExpiry) {

        this.mfaCodeExpiry = mfaCodeExpiry;
    }
}
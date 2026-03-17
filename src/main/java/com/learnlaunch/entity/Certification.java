package com.learnlaunch.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Certification — earned by a User, optionally linked to a Course.
 *
 * Can be:
 *  - Platform-issued (earned by completing a Course on LearnLaunch)
 *  - Externally uploaded (e.g. AWS, Google certs uploaded by the user)
 */
@Entity
@Table(name = "certifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;                       // e.g. "Spring Boot Mastery Certificate"

    private String issuingOrganization;         // e.g. "LearnLaunch" or "AWS"

    private String credentialId;                // External credential ID

    private String credentialUrl;               // Link to verify the cert

    private LocalDate issueDate;

    private LocalDate expiryDate;               // null = does not expire

    @Column(nullable = false)
    @Builder.Default
    private boolean platformIssued = false;     // true = issued by LearnLaunch on course completion

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ── Relationships ────────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")             // Nullable — external certs have no linked course
    private Course course;

    // ── Lifecycle Hook ───────────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
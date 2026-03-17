package com.learnlaunch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JobApplication — join entity between User (Learner) and Job.
 *
 * Tracks:
 *  - Application status lifecycle (APPLIED → SHORTLISTED → ACCEPTED/REJECTED)
 *  - Cover letter
 *  - Resume URL at time of application
 *  - When applied and last updated
 */
@Entity
@Table(name = "job_applications",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "job_id"})  // One application per user per job
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(length = 2000)
    private String coverLetter;

    private String resumeUrl;                   // Snapshot of resume at application time

    private String mentorNotes;                 // Internal notes by Mentor/Admin

    @Column(nullable = false, updatable = false)
    private LocalDateTime appliedAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // ── Lifecycle Hooks ──────────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        this.appliedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Nested Enum ─────────────────────────────────────────────────────────

    public enum ApplicationStatus {
        APPLIED,        // Just submitted
        UNDER_REVIEW,   // Mentor is reviewing
        SHORTLISTED,    // Selected for next round
        INTERVIEW,      // Interview scheduled
        ACCEPTED,       // Got the job!
        REJECTED,       // Not selected
        WITHDRAWN       // Applicant withdrew
    }
}
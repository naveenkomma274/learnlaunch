package com.learnlaunch.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Job — a Job or Internship posting on the LearnLaunch board.
 * Posted by Mentors or Admins. Applied to by Learners.
 */
@Entity
@Table(name = "jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;                       // e.g. "Junior Java Developer"

    @NotBlank
    @Column(nullable = false)
    private String companyName;

    @Column(length = 3000)
    private String description;

    private String location;                    // e.g. "Hyderabad" or "Remote"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private JobType jobType = JobType.FULL_TIME;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private WorkMode workMode = WorkMode.ON_SITE;

    private String salaryRange;                 // e.g. "₹6–10 LPA" (optional)

    private LocalDate applicationDeadline;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;              // false = closed/expired

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // ── Relationships ────────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by", nullable = false)
    private User postedBy;                      // Mentor/Admin who posted

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<JobApplication> applications = new ArrayList<>();

    // ── Lifecycle Hooks ──────────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Nested Enums ─────────────────────────────────────────────────────────

    public enum JobType {
        FULL_TIME,
        PART_TIME,
        INTERNSHIP,
        CONTRACT,
        FREELANCE
    }

    public enum WorkMode {
        ON_SITE,
        REMOTE,
        HYBRID
    }
}
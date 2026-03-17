package com.learnlaunch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Extended user profile info — OneToOne with User.
 * Keeps User table lean (auth only) and Profile table rich (career info).
 */
@Entity
@Table(name = "user_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String bio;

    private String headline;                    // e.g. "Full Stack Developer | Open to Work"

    private String location;                    // e.g. "Hyderabad, India"

    private String linkedInUrl;

    private String githubUrl;

    private String portfolioUrl;

    private String profilePictureUrl;

    @Column(length = 1000)
    private String careerGoals;                 // What the learner wants to achieve

    private Integer experienceYears;            // Total years of experience

    @Enumerated(EnumType.STRING)
    private AvailabilityStatus availability;    // Job seeking status

    // ── Nested Enum ─────────────────────────────────────────────────────────

    public enum AvailabilityStatus {
        ACTIVELY_LOOKING,
        OPEN_TO_OPPORTUNITIES,
        NOT_LOOKING
    }
}
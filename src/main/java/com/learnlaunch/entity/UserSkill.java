package com.learnlaunch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UserSkill — join entity between User and Skill.
 *
 * Tracks:
 *  - Proficiency level (BEGINNER / INTERMEDIATE / EXPERT)
 *  - When the skill was added
 *  - Whether the skill is verified (e.g. backed by a certification)
 */
@Entity
@Table(name = "user_skills",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "skill_id"})   // One entry per user per skill
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProficiencyLevel proficiencyLevel = ProficiencyLevel.BEGINNER;

    @Column(nullable = false)
    @Builder.Default
    private boolean verified = false;           // true if backed by a Certification

    @Column(nullable = false, updatable = false)
    private LocalDateTime addedAt;

    // ── Lifecycle Hook ───────────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        this.addedAt = LocalDateTime.now();
    }

    // ── Nested Enum ─────────────────────────────────────────────────────────

    public enum ProficiencyLevel {
        BEGINNER,
        INTERMEDIATE,
        EXPERT
    }
}
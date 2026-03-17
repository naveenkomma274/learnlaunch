package com.learnlaunch.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Skill — master list of skills in the platform.
 * e.g. "Java", "Spring Boot", "SQL", "Machine Learning"
 *
 * Admin manages this list.
 * Learners assign skills to themselves via UserSkill.
 */
@Entity
@Table(name = "skills",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "name")
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;                        // e.g. "Spring Boot"

    private String category;                    // e.g. "Backend", "Frontend", "DevOps"

    private String iconUrl;                     // Optional skill badge icon

    // ── Relationships ────────────────────────────────────────────────────────

    @OneToMany(mappedBy = "skill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<UserSkill> userSkills = new ArrayList<>();
}
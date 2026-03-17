package com.learnlaunch.repository;

import com.learnlaunch.entity.UserSkill;
import com.learnlaunch.entity.UserSkill.ProficiencyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    // Get a specific user-skill entry
    Optional<UserSkill> findByUserIdAndSkillId(Long userId, Long skillId);

    // Check if user already has this skill
    boolean existsByUserIdAndSkillId(Long userId, Long skillId);

    // All skills for a user
    List<UserSkill> findByUserId(Long userId);

    // All verified skills for a user (backed by certification)
    List<UserSkill> findByUserIdAndVerifiedTrue(Long userId);

    // Skills by proficiency level for a user
    List<UserSkill> findByUserIdAndProficiencyLevel(Long userId, ProficiencyLevel level);

    // All users who have a specific skill (for job matching)
    List<UserSkill> findBySkillId(Long skillId);
}
package com.learnlaunch.repository;

import com.learnlaunch.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Prevent duplicate skill names
    boolean existsByNameIgnoreCase(String name);

    // Find by exact name
    Optional<Skill> findByNameIgnoreCase(String name);

    // Filter by category (e.g. "Backend", "Frontend")
    List<Skill> findByCategory(String category);

    // Search by keyword
    List<Skill> findByNameContainingIgnoreCase(String keyword);
}
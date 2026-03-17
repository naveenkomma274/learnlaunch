package com.learnlaunch.repository;

import com.learnlaunch.entity.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {

    // Public listing — only published paths
    List<LearningPath> findByPublishedTrue();

    // Mentor — their own paths
    List<LearningPath> findByCreatedById(Long mentorId);

    // Filter by target role
    List<LearningPath> findByPublishedTrueAndTargetRoleContainingIgnoreCase(String targetRole);

    // Search by title
    List<LearningPath> findByPublishedTrueAndTitleContainingIgnoreCase(String keyword);
}
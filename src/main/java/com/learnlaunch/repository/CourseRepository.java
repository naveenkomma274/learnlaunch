package com.learnlaunch.repository;

import com.learnlaunch.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // List only published courses (public view)
    List<Course> findByPublishedTrue();

    // Mentor — see all courses they created
    List<Course> findByCreatedById(Long mentorId);

    // Filter by category
    List<Course> findByPublishedTrueAndCategory(String category);

    // Filter by difficulty
    List<Course> findByPublishedTrueAndDifficultyLevel(String difficultyLevel);

    // Search by title keyword
    List<Course> findByPublishedTrueAndTitleContainingIgnoreCase(String keyword);

    // Get all courses enrolled by a specific user
    @Query("SELECT e.course FROM Enrollment e WHERE e.user.id = :userId")
    List<Course> findEnrolledCoursesByUserId(@Param("userId") Long userId);
}
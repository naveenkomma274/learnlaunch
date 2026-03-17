package com.learnlaunch.repository;

import com.learnlaunch.entity.Enrollment;
import com.learnlaunch.entity.Enrollment.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Get a specific enrollment
    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);

    // Check if already enrolled
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    // All enrollments for a user
    List<Enrollment> findByUserId(Long userId);

    // All enrollments for a user filtered by status
    List<Enrollment> findByUserIdAndStatus(Long userId, EnrollmentStatus status);

    // All enrollments for a course (mentor view)
    List<Enrollment> findByCourseId(Long courseId);

    // Count total learners in a course
    long countByCourseId(Long courseId);

    // Count completed courses for a user
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.user.id = :userId AND e.status = 'COMPLETED'")
    long countCompletedByUserId(@Param("userId") Long userId);
}
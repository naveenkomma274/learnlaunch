package com.learnlaunch.repository;

import com.learnlaunch.entity.JobApplication;
import com.learnlaunch.entity.JobApplication.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // Check for duplicate application
    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    // Get specific application
    Optional<JobApplication> findByUserIdAndJobId(Long userId, Long jobId);

    // Learner — all my applications
    List<JobApplication> findByUserId(Long userId);

    // Learner — my applications filtered by status
    List<JobApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status);

    // Mentor — all applications for a specific job posting
    List<JobApplication> findByJobId(Long jobId);

    // Mentor — applications for a job filtered by status
    List<JobApplication> findByJobIdAndStatus(Long jobId, ApplicationStatus status);

    // Count total applications for a job
    long countByJobId(Long jobId);
}
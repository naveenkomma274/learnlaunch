package com.learnlaunch.repository;

import com.learnlaunch.entity.Job;
import com.learnlaunch.entity.Job.JobType;
import com.learnlaunch.entity.Job.WorkMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Public board — active listings only
    List<Job> findByActiveTrue();

    // Filter active jobs by type (FULL_TIME, INTERNSHIP etc.)
    List<Job> findByActiveTrueAndJobType(JobType jobType);

    // Filter active jobs by work mode (REMOTE, ON_SITE etc.)
    List<Job> findByActiveTrueAndWorkMode(WorkMode workMode);

    // Filter by location
    List<Job> findByActiveTrueAndLocationContainingIgnoreCase(String location);

    // Search by title or company
    List<Job> findByActiveTrueAndTitleContainingIgnoreCase(String keyword);
    List<Job> findByActiveTrueAndCompanyNameContainingIgnoreCase(String company);

    // Mentor — their own postings
    List<Job> findByPostedById(Long mentorId);
}
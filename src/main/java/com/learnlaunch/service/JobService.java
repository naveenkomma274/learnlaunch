package com.learnlaunch.service;

import com.learnlaunch.dto.job.JobRequest;
import com.learnlaunch.dto.job.JobResponse;
import com.learnlaunch.entity.Job;
import com.learnlaunch.entity.User;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.exception.UnauthorizedException;
import com.learnlaunch.repository.JobApplicationRepository;
import com.learnlaunch.repository.JobRepository;
import com.learnlaunch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository            jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository           userRepository;

    // ── Create Job Posting (Mentor / Admin) ───────────────────────────────────

    @Transactional
    public JobResponse createJob(JobRequest request, String posterEmail) {
        User poster = findUserByEmail(posterEmail);

        Job job = Job.builder()
                .title(request.getTitle())
                .companyName(request.getCompanyName())
                .description(request.getDescription())
                .location(request.getLocation())
                .jobType(request.getJobType())
                .workMode(request.getWorkMode())
                .salaryRange(request.getSalaryRange())
                .applicationDeadline(request.getApplicationDeadline())
                .active(true)
                .postedBy(poster)
                .build();

        return toResponse(jobRepository.save(job));
    }

    // ── Get All Active Jobs (Public) ──────────────────────────────────────────

    public List<JobResponse> getAllActiveJobs() {
        return jobRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Job by ID (Public) ────────────────────────────────────────────────

    public JobResponse getJobById(Long jobId) {
        return toResponse(findJobById(jobId));
    }

    // ── Get My Posted Jobs (Mentor) ───────────────────────────────────────────

    public List<JobResponse> getMyPostedJobs(String mentorEmail) {
        User mentor = findUserByEmail(mentorEmail);
        return jobRepository.findByPostedById(mentor.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Filter Jobs ───────────────────────────────────────────────────────────

    public List<JobResponse> filterJobs(String jobType, String workMode,
                                        String location, String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return jobRepository
                    .findByActiveTrueAndTitleContainingIgnoreCase(keyword)
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        if (jobType != null && !jobType.isBlank()) {
            return jobRepository
                    .findByActiveTrueAndJobType(Job.JobType.valueOf(jobType.toUpperCase()))
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        if (workMode != null && !workMode.isBlank()) {
            return jobRepository
                    .findByActiveTrueAndWorkMode(Job.WorkMode.valueOf(workMode.toUpperCase()))
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        if (location != null && !location.isBlank()) {
            return jobRepository
                    .findByActiveTrueAndLocationContainingIgnoreCase(location)
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        return getAllActiveJobs();
    }

    // ── Update Job (Owning Mentor / Admin) ────────────────────────────────────

    @Transactional
    public JobResponse updateJob(Long jobId, JobRequest request,
                                 String requesterEmail) {
        Job  job       = findJobById(jobId);
        User requester = findUserByEmail(requesterEmail);

        boolean isOwner = job.getPostedBy().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to update this job posting.");
        }

        job.setTitle(request.getTitle());
        job.setCompanyName(request.getCompanyName());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setJobType(request.getJobType());
        job.setWorkMode(request.getWorkMode());
        job.setSalaryRange(request.getSalaryRange());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setActive(request.isActive());

        return toResponse(jobRepository.save(job));
    }

    // ── Delete Job (Admin only) ────────────────────────────────────────────────

    @Transactional
    public void deleteJob(Long jobId, String requesterEmail) {
        User requester = findUserByEmail(requesterEmail);
        if (!requester.getRole().name().equals("ADMIN")) {
            throw new UnauthorizedException("Only admins can delete job postings.");
        }
        jobRepository.delete(findJobById(jobId));
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    Job findJobById(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job", "id", jobId));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email));
    }

    public JobResponse toResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .companyName(job.getCompanyName())
                .description(job.getDescription())
                .location(job.getLocation())
                .jobType(job.getJobType())
                .workMode(job.getWorkMode())
                .salaryRange(job.getSalaryRange())
                .applicationDeadline(job.getApplicationDeadline())
                .active(job.isActive())
                .createdAt(job.getCreatedAt())
                .postedById(job.getPostedBy().getId())
                .postedByName(job.getPostedBy().getFullName())
                .totalApplications(jobApplicationRepository.countByJobId(job.getId()))
                .build();
    }
}
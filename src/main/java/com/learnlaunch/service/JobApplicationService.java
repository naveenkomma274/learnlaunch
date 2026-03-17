package com.learnlaunch.service;

import com.learnlaunch.dto.job.ApplicationStatusUpdateRequest;
import com.learnlaunch.dto.job.JobApplicationRequest;
import com.learnlaunch.dto.job.JobApplicationResponse;
import com.learnlaunch.entity.Job;
import com.learnlaunch.entity.JobApplication;
import com.learnlaunch.entity.User;
import com.learnlaunch.exception.DuplicateResourceException;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.exception.UnauthorizedException;
import com.learnlaunch.repository.JobApplicationRepository;
import com.learnlaunch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final JobService               jobService;
    private final UserRepository           userRepository;

    // ── Apply for Job (Learner) ───────────────────────────────────────────────

    @Transactional
    public JobApplicationResponse applyForJob(Long jobId,
                                              JobApplicationRequest request,
                                              String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);
        Job  job     = jobService.findJobById(jobId);

        if (!job.isActive()) {
            throw new RuntimeException(
                    "This job posting is no longer active.");
        }

        if (jobApplicationRepository.existsByUserIdAndJobId(
                learner.getId(), jobId)) {
            throw new DuplicateResourceException(
                    "You have already applied for: " + job.getTitle());
        }

        JobApplication application = JobApplication.builder()
                .user(learner)
                .job(job)
                .coverLetter(request.getCoverLetter())
                .resumeUrl(request.getResumeUrl())
                .status(JobApplication.ApplicationStatus.APPLIED)
                .build();

        return toResponse(jobApplicationRepository.save(application));
    }

    // ── Get My Applications (Learner) ─────────────────────────────────────────

    public List<JobApplicationResponse> getMyApplications(String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);
        return jobApplicationRepository.findByUserId(learner.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Applications for a Job (Mentor / Admin) ───────────────────────────

    public List<JobApplicationResponse> getApplicationsForJob(Long jobId,
                                                              String requesterEmail) {
        User requester = findUserByEmail(requesterEmail);
        Job  job       = jobService.findJobById(jobId);

        // Only the job poster or admin can view all applications
        boolean isPoster = job.getPostedBy().getId().equals(requester.getId());
        boolean isAdmin  = requester.getRole().name().equals("ADMIN");

        if (!isPoster && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to view applications for this job.");
        }

        return jobApplicationRepository.findByJobId(jobId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Single Application ────────────────────────────────────────────────

    public JobApplicationResponse getApplicationById(Long applicationId,
                                                     String requesterEmail) {
        User           requester   = findUserByEmail(requesterEmail);
        JobApplication application = findApplicationById(applicationId);

        boolean isApplicant = application.getUser().getId().equals(requester.getId());
        boolean isPoster    = application.getJob().getPostedBy()
                .getId().equals(requester.getId());
        boolean isAdmin     = requester.getRole().name().equals("ADMIN");

        if (!isApplicant && !isPoster && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to view this application.");
        }

        return toResponse(application);
    }

    // ── Update Application Status (Mentor / Admin) ────────────────────────────

    @Transactional
    public JobApplicationResponse updateApplicationStatus(
            Long applicationId,
            ApplicationStatusUpdateRequest request,
            String requesterEmail) {

        User           requester   = findUserByEmail(requesterEmail);
        JobApplication application = findApplicationById(applicationId);

        boolean isPoster = application.getJob().getPostedBy()
                .getId().equals(requester.getId());
        boolean isAdmin  = requester.getRole().name().equals("ADMIN");

        if (!isPoster && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to update this application status.");
        }

        application.setStatus(request.getStatus());
        if (request.getMentorNotes() != null) {
            application.setMentorNotes(request.getMentorNotes());
        }

        return toResponse(jobApplicationRepository.save(application));
    }

    // ── Withdraw Application (Learner) ────────────────────────────────────────

    @Transactional
    public JobApplicationResponse withdrawApplication(Long applicationId,
                                                      String learnerEmail) {
        User           learner     = findUserByEmail(learnerEmail);
        JobApplication application = findApplicationById(applicationId);

        if (!application.getUser().getId().equals(learner.getId())) {
            throw new UnauthorizedException(
                    "You can only withdraw your own applications.");
        }

        if (application.getStatus() == JobApplication.ApplicationStatus.ACCEPTED) {
            throw new RuntimeException(
                    "Cannot withdraw an already accepted application.");
        }

        application.setStatus(JobApplication.ApplicationStatus.WITHDRAWN);
        return toResponse(jobApplicationRepository.save(application));
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email));
    }

    private JobApplication findApplicationById(Long id) {
        return jobApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "JobApplication", "id", id));
    }

    private JobApplicationResponse toResponse(JobApplication app) {
        return JobApplicationResponse.builder()
                .id(app.getId())
                .status(app.getStatus())
                .coverLetter(app.getCoverLetter())
                .resumeUrl(app.getResumeUrl())
                .appliedAt(app.getAppliedAt())
                .updatedAt(app.getUpdatedAt())
                // Job info
                .jobId(app.getJob().getId())
                .jobTitle(app.getJob().getTitle())
                .companyName(app.getJob().getCompanyName())
                // Applicant info
                .applicantId(app.getUser().getId())
                .applicantName(app.getUser().getFullName())
                .applicantEmail(app.getUser().getEmail())
                .build();
    }
}
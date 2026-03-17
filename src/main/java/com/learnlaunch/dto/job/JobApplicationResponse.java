package com.learnlaunch.dto.job;

import com.learnlaunch.entity.JobApplication.ApplicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class JobApplicationResponse {

    private Long id;
    private ApplicationStatus status;
    private String coverLetter;
    private String resumeUrl;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    // Job info (flattened)
    private Long jobId;
    private String jobTitle;
    private String companyName;

    // Applicant info (for mentor view)
    private Long applicantId;
    private String applicantName;
    private String applicantEmail;
}
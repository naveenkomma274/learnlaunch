package com.learnlaunch.dto.skill;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class CertificationResponse {

    private Long id;
    private String title;
    private String issuingOrganization;
    private String credentialId;
    private String credentialUrl;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private boolean platformIssued;
    private LocalDateTime createdAt;

    // Linked course info (null for external certs)
    private Long courseId;
    private String courseTitle;
}
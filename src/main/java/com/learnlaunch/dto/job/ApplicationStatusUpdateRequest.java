package com.learnlaunch.dto.job;

import com.learnlaunch.entity.JobApplication.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private ApplicationStatus status;

    private String mentorNotes;         // Optional internal notes
}
package com.learnlaunch.dto.job;

import com.learnlaunch.entity.Job.JobType;
import com.learnlaunch.entity.Job.WorkMode;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class JobRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Company name is required")
    private String companyName;

    private String description;
    private String location;
    private JobType jobType;
    private WorkMode workMode;
    private String salaryRange;
    private LocalDate applicationDeadline;
    private boolean active = true;
}
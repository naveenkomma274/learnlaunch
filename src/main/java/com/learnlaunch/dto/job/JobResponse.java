package com.learnlaunch.dto.job;

import com.learnlaunch.entity.Job.JobType;
import com.learnlaunch.entity.Job.WorkMode;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class JobResponse {

    private Long id;
    private String title;
    private String companyName;
    private String description;
    private String location;
    private JobType jobType;
    private WorkMode workMode;
    private String salaryRange;
    private LocalDate applicationDeadline;
    private boolean active;
    private LocalDateTime createdAt;

    // Poster info
    private Long postedById;
    private String postedByName;

    // Stats
    private long totalApplications;
}
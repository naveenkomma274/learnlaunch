package com.learnlaunch.dto.course;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CourseResponse {

    private Long id;
    private String title;
    private String description;
    private String category;
    private String difficultyLevel;
    private Integer durationHours;
    private String thumbnailUrl;
    private boolean published;
    private LocalDateTime createdAt;

    // Mentor info (flattened — no entity exposure)
    private Long mentorId;
    private String mentorName;

    // Aggregated stats
    private long totalEnrollments;
}
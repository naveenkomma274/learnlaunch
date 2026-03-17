package com.learnlaunch.dto.course;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class LearningPathResponse {

    private Long id;
    private String title;
    private String description;
    private String targetRole;
    private String thumbnailUrl;
    private boolean published;
    private LocalDateTime createdAt;

    // Mentor info
    private Long mentorId;
    private String mentorName;

    // Ordered courses in this path
    private List<CourseResponse> courses;

    // Computed
    private Integer totalDurationHours;
    private int totalCourses;
}
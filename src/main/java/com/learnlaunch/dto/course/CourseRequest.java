package com.learnlaunch.dto.course;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseRequest {

    @NotBlank(message = "Course title is required")
    private String title;

    private String description;
    private String category;
    private String difficultyLevel;     // BEGINNER / INTERMEDIATE / ADVANCED
    private Integer durationHours;
    private String thumbnailUrl;
    private boolean published;
}
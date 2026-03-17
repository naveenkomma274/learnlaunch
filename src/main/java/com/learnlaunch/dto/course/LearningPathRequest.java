package com.learnlaunch.dto.course;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class LearningPathRequest {

    @NotBlank(message = "Learning path title is required")
    private String title;

    private String description;
    private String targetRole;
    private String thumbnailUrl;
    private boolean published;

    // Ordered list of course IDs to include in this path
    private List<Long> courseIds;
}
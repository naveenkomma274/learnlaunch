package com.learnlaunch.dto.skill;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SkillRequest {

    @NotBlank(message = "Skill name is required")
    private String name;

    private String category;
    private String iconUrl;
}
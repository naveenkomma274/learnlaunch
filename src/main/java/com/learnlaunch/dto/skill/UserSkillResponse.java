package com.learnlaunch.dto.skill;

import com.learnlaunch.entity.UserSkill.ProficiencyLevel;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserSkillResponse {

    private Long id;
    private Long skillId;
    private String skillName;
    private String skillCategory;
    private ProficiencyLevel proficiencyLevel;
    private boolean verified;
    private LocalDateTime addedAt;
}
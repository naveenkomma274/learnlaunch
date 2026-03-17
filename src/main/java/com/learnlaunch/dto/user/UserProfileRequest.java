package com.learnlaunch.dto.user;

import com.learnlaunch.entity.UserProfile.AvailabilityStatus;
import lombok.Data;

@Data
public class UserProfileRequest {

    private String bio;
    private String headline;
    private String location;
    private String linkedInUrl;
    private String githubUrl;
    private String portfolioUrl;
    private String profilePictureUrl;
    private String careerGoals;
    private Integer experienceYears;
    private AvailabilityStatus availability;
}
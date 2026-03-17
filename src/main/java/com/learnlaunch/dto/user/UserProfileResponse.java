package com.learnlaunch.dto.user;

import com.learnlaunch.entity.Role;
import com.learnlaunch.entity.UserProfile.AvailabilityStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserProfileResponse {

    // From User entity
    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private LocalDateTime memberSince;

    // From UserProfile entity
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

    // Summary stats (populated by service)
    private long coursesEnrolled;
    private long coursesCompleted;
    private long skillsCount;
    private long certificationsCount;
}
package com.learnlaunch.service;

import com.learnlaunch.dto.user.UserProfileRequest;
import com.learnlaunch.dto.user.UserProfileResponse;
import com.learnlaunch.entity.User;
import com.learnlaunch.entity.UserProfile;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.exception.UnauthorizedException;
import com.learnlaunch.repository.CertificationRepository;
import com.learnlaunch.repository.EnrollmentRepository;
import com.learnlaunch.repository.UserProfileRepository;
import com.learnlaunch.repository.UserRepository;
import com.learnlaunch.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository          userRepository;
    private final UserProfileRepository   userProfileRepository;
    private final EnrollmentRepository    enrollmentRepository;
    private final UserSkillRepository     userSkillRepository;
    private final CertificationRepository certificationRepository;

    // ── Get My Profile ────────────────────────────────────────────────────────

    public UserProfileResponse getMyProfile(String email) {
        User user = findUserByEmail(email);
        return buildResponse(user);
    }

    // ── Update My Profile ─────────────────────────────────────────────────────

    @Transactional
    public UserProfileResponse updateMyProfile(String email, UserProfileRequest request) {
        User user = findUserByEmail(email);

        // Get existing profile or create a new one
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElse(UserProfile.builder().user(user).build());

        // Apply updates from request
        profile.setBio(request.getBio());
        profile.setHeadline(request.getHeadline());
        profile.setLocation(request.getLocation());
        profile.setLinkedInUrl(request.getLinkedInUrl());
        profile.setGithubUrl(request.getGithubUrl());
        profile.setPortfolioUrl(request.getPortfolioUrl());
        profile.setProfilePictureUrl(request.getProfilePictureUrl());
        profile.setCareerGoals(request.getCareerGoals());
        profile.setExperienceYears(request.getExperienceYears());
        profile.setAvailability(request.getAvailability());

        userProfileRepository.save(profile);

        return buildResponse(user);
    }

    // ── Get Any User by ID (Admin only) ──────────────────────────────────────

    public UserProfileResponse getUserById(Long userId, String requesterEmail) {
        User requester = findUserByEmail(requesterEmail);

        // Only ADMIN can view other users' profiles
        if (!requester.getRole().name().equals("ADMIN") &&
                !requester.getId().equals(userId)) {
            throw new UnauthorizedException(
                    "You are not authorized to view this profile.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return buildResponse(user);
    }

    // ── Get All Users (Admin only) ────────────────────────────────────────────

    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Builds a UserProfileResponse by combining:
     *  - User entity fields (id, name, email, role)
     *  - UserProfile entity fields (bio, headline, etc.) — may be null if not set yet
     *  - Aggregated stats (courses enrolled/completed, skills count, certs count)
     */
    private UserProfileResponse buildResponse(User user) {
        UserProfile profile = userProfileRepository
                .findByUserId(user.getId())
                .orElse(null);

        long coursesEnrolled  = enrollmentRepository.countByCourseId(user.getId());
        long coursesCompleted = enrollmentRepository.countCompletedByUserId(user.getId());
        long skillsCount      = userSkillRepository.findByUserId(user.getId()).size();
        long certsCount       = certificationRepository.findByUserId(user.getId()).size();

        return UserProfileResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .memberSince(user.getCreatedAt())
                // Profile fields — safe null checks
                .bio(profile != null ? profile.getBio() : null)
                .headline(profile != null ? profile.getHeadline() : null)
                .location(profile != null ? profile.getLocation() : null)
                .linkedInUrl(profile != null ? profile.getLinkedInUrl() : null)
                .githubUrl(profile != null ? profile.getGithubUrl() : null)
                .portfolioUrl(profile != null ? profile.getPortfolioUrl() : null)
                .profilePictureUrl(profile != null ? profile.getProfilePictureUrl() : null)
                .careerGoals(profile != null ? profile.getCareerGoals() : null)
                .experienceYears(profile != null ? profile.getExperienceYears() : null)
                .availability(profile != null ? profile.getAvailability() : null)
                // Stats
                .coursesEnrolled(coursesEnrolled)
                .coursesCompleted(coursesCompleted)
                .skillsCount(skillsCount)
                .certificationsCount(certsCount)
                .build();
    }
}
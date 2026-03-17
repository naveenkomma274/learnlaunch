package com.learnlaunch.service;

import com.learnlaunch.dto.skill.SkillRequest;
import com.learnlaunch.dto.skill.SkillResponse;
import com.learnlaunch.dto.skill.UserSkillRequest;
import com.learnlaunch.dto.skill.UserSkillResponse;
import com.learnlaunch.entity.Skill;
import com.learnlaunch.entity.User;
import com.learnlaunch.entity.UserSkill;
import com.learnlaunch.exception.DuplicateResourceException;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.repository.SkillRepository;
import com.learnlaunch.repository.UserRepository;
import com.learnlaunch.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository     skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final UserRepository      userRepository;

    // ── Create Skill (Admin only) ─────────────────────────────────────────────

    @Transactional
    public SkillResponse createSkill(SkillRequest request) {
        if (skillRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(
                    "Skill already exists: " + request.getName());
        }

        Skill skill = Skill.builder()
                .name(request.getName())
                .category(request.getCategory())
                .iconUrl(request.getIconUrl())
                .build();

        return toSkillResponse(skillRepository.save(skill));
    }

    // ── Get All Skills (Public) ───────────────────────────────────────────────

    public List<SkillResponse> getAllSkills() {
        return skillRepository.findAll()
                .stream()
                .map(this::toSkillResponse)
                .collect(Collectors.toList());
    }

    // ── Get Skills by Category (Public) ──────────────────────────────────────

    public List<SkillResponse> getSkillsByCategory(String category) {
        return skillRepository.findByCategory(category)
                .stream()
                .map(this::toSkillResponse)
                .collect(Collectors.toList());
    }

    // ── Search Skills (Public) ────────────────────────────────────────────────

    public List<SkillResponse> searchSkills(String keyword) {
        return skillRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::toSkillResponse)
                .collect(Collectors.toList());
    }

    // ── Assign Skill to Self (Learner) ────────────────────────────────────────

    @Transactional
    public UserSkillResponse assignSkill(UserSkillRequest request, String learnerEmail) {
        User  learner = findUserByEmail(learnerEmail);
        Skill skill   = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Skill", "id", request.getSkillId()));

        if (userSkillRepository.existsByUserIdAndSkillId(
                learner.getId(), skill.getId())) {
            throw new DuplicateResourceException(
                    "You already have the skill: " + skill.getName());
        }

        UserSkill userSkill = UserSkill.builder()
                .user(learner)
                .skill(skill)
                .proficiencyLevel(request.getProficiencyLevel())
                .verified(false)
                .build();

        return toUserSkillResponse(userSkillRepository.save(userSkill));
    }

    // ── Update Skill Proficiency (Learner) ────────────────────────────────────

    @Transactional
    public UserSkillResponse updateSkillProficiency(Long skillId,
                                                    UserSkillRequest request,
                                                    String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);

        UserSkill userSkill = userSkillRepository
                .findByUserIdAndSkillId(learner.getId(), skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "UserSkill", "skillId", skillId));

        userSkill.setProficiencyLevel(request.getProficiencyLevel());
        return toUserSkillResponse(userSkillRepository.save(userSkill));
    }

    // ── Get My Skills (Learner) ───────────────────────────────────────────────

    public List<UserSkillResponse> getMySkills(String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);
        return userSkillRepository.findByUserId(learner.getId())
                .stream()
                .map(this::toUserSkillResponse)
                .collect(Collectors.toList());
    }

    // ── Remove Skill from Profile (Learner) ───────────────────────────────────

    @Transactional
    public void removeSkill(Long skillId, String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);

        UserSkill userSkill = userSkillRepository
                .findByUserIdAndSkillId(learner.getId(), skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "UserSkill", "skillId", skillId));

        userSkillRepository.delete(userSkill);
    }

    // ── Mark Skill as Verified (internal — called by CertificationService) ───

    @Transactional
    public void verifySkillIfExists(Long userId, String skillName) {
        skillRepository.findByNameIgnoreCase(skillName).ifPresent(skill ->
                userSkillRepository.findByUserIdAndSkillId(userId, skill.getId())
                        .ifPresent(userSkill -> {
                            userSkill.setVerified(true);
                            userSkillRepository.save(userSkill);
                        })
        );
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email));
    }

    public SkillResponse toSkillResponse(Skill skill) {
        return SkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .category(skill.getCategory())
                .iconUrl(skill.getIconUrl())
                .build();
    }

    private UserSkillResponse toUserSkillResponse(UserSkill us) {
        return UserSkillResponse.builder()
                .id(us.getId())
                .skillId(us.getSkill().getId())
                .skillName(us.getSkill().getName())
                .skillCategory(us.getSkill().getCategory())
                .proficiencyLevel(us.getProficiencyLevel())
                .verified(us.isVerified())
                .addedAt(us.getAddedAt())
                .build();
    }
}
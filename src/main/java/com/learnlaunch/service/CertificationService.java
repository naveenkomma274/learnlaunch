package com.learnlaunch.service;

import com.learnlaunch.dto.skill.CertificationRequest;
import com.learnlaunch.dto.skill.CertificationResponse;
import com.learnlaunch.entity.Certification;
import com.learnlaunch.entity.Course;
import com.learnlaunch.entity.User;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.exception.UnauthorizedException;
import com.learnlaunch.repository.CertificationRepository;
import com.learnlaunch.repository.CourseRepository;
import com.learnlaunch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificationService {

    private final CertificationRepository certificationRepository;
    private final UserRepository          userRepository;
    private final CourseRepository        courseRepository;
    private final SkillService            skillService;

    // ── Upload External Certification (Learner) ───────────────────────────────

    @Transactional
    public CertificationResponse uploadCertification(CertificationRequest request,
                                                     String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);

        Certification cert = Certification.builder()
                .title(request.getTitle())
                .issuingOrganization(request.getIssuingOrganization())
                .credentialId(request.getCredentialId())
                .credentialUrl(request.getCredentialUrl())
                .issueDate(request.getIssueDate())
                .expiryDate(request.getExpiryDate())
                .platformIssued(false)              // External — uploaded by user
                .user(learner)
                .build();

        Certification saved = certificationRepository.save(cert);

        // Auto-verify any matching skill on the learner's profile
        // e.g. cert title "AWS Solutions Architect" → verifies "AWS" skill if present
        skillService.verifySkillIfExists(learner.getId(), request.getTitle());

        return toResponse(saved);
    }

    // ── Get My Certifications (Learner) ───────────────────────────────────────

    public List<CertificationResponse> getMyCertifications(String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);
        return certificationRepository.findByUserId(learner.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Certification by ID ───────────────────────────────────────────────

    public CertificationResponse getCertificationById(Long certId, String requesterEmail) {
        User          requester = findUserByEmail(requesterEmail);
        Certification cert      = findCertById(certId);

        // Only the owner or admin can view a specific certification
        boolean isOwner = cert.getUser().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to view this certification.");
        }

        return toResponse(cert);
    }

    // ── Delete Certification (Owner or Admin) ─────────────────────────────────

    @Transactional
    public void deleteCertification(Long certId, String requesterEmail) {
        User          requester = findUserByEmail(requesterEmail);
        Certification cert      = findCertById(certId);

        boolean isOwner = cert.getUser().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to delete this certification.");
        }

        certificationRepository.delete(cert);
    }

    // ── Issue Platform Certification on Course Completion (internal) ──────────

    /**
     * Called automatically when a Learner completes a Course (progress = 100%).
     * Issues a platform certificate and marks any related skill as verified.
     */
    @Transactional
    public CertificationResponse issuePlatformCertification(Long userId, Long courseId) {
        User   user   = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", courseId));

        // Avoid issuing duplicate platform certs
        if (certificationRepository.findByUserIdAndCourseId(userId, courseId).isPresent()) {
            return toResponse(
                    certificationRepository.findByUserIdAndCourseId(userId, courseId).get());
        }

        Certification cert = Certification.builder()
                .title(course.getTitle() + " — Certificate of Completion")
                .issuingOrganization("LearnLaunch")
                .platformIssued(true)
                .user(user)
                .course(course)
                .build();

        Certification saved = certificationRepository.save(cert);

        // Auto-verify skill matching the course category
        if (course.getCategory() != null) {
            skillService.verifySkillIfExists(userId, course.getCategory());
        }

        return toResponse(saved);
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email));
    }

    private Certification findCertById(Long certId) {
        return certificationRepository.findById(certId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certification", "id", certId));
    }

    private CertificationResponse toResponse(Certification cert) {
        return CertificationResponse.builder()
                .id(cert.getId())
                .title(cert.getTitle())
                .issuingOrganization(cert.getIssuingOrganization())
                .credentialId(cert.getCredentialId())
                .credentialUrl(cert.getCredentialUrl())
                .issueDate(cert.getIssueDate())
                .expiryDate(cert.getExpiryDate())
                .platformIssued(cert.isPlatformIssued())
                .createdAt(cert.getCreatedAt())
                .courseId(cert.getCourse() != null ? cert.getCourse().getId() : null)
                .courseTitle(cert.getCourse() != null ? cert.getCourse().getTitle() : null)
                .build();
    }
}
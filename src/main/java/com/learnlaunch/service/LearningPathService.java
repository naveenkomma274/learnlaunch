package com.learnlaunch.service;

import com.learnlaunch.dto.course.CourseResponse;
import com.learnlaunch.dto.course.LearningPathRequest;
import com.learnlaunch.dto.course.LearningPathResponse;
import com.learnlaunch.entity.Course;
import com.learnlaunch.entity.LearningPath;
import com.learnlaunch.entity.User;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.exception.UnauthorizedException;
import com.learnlaunch.repository.CourseRepository;
import com.learnlaunch.repository.LearningPathRepository;
import com.learnlaunch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LearningPathService {

    private final LearningPathRepository learningPathRepository;
    private final CourseRepository       courseRepository;
    private final UserRepository         userRepository;
    private final CourseService          courseService;

    // ── Create Learning Path (Mentor / Admin) ─────────────────────────────────

    @Transactional
    public LearningPathResponse createLearningPath(LearningPathRequest request,
                                                   String mentorEmail) {
        User mentor = findUserByEmail(mentorEmail);

        // Resolve ordered course list from IDs
        List<Course> courses = resolveOrderedCourses(request.getCourseIds());

        LearningPath path = LearningPath.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .targetRole(request.getTargetRole())
                .thumbnailUrl(request.getThumbnailUrl())
                .published(request.isPublished())
                .createdBy(mentor)
                .courses(courses)
                .build();

        return toResponse(learningPathRepository.save(path));
    }

    // ── Get All Published Learning Paths (Public) ─────────────────────────────

    public List<LearningPathResponse> getAllPublishedPaths() {
        return learningPathRepository.findByPublishedTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Learning Path by ID (Public) ─────────────────────────────────────

    public LearningPathResponse getLearningPathById(Long id) {
        LearningPath path = findPathById(id);
        return toResponse(path);
    }

    // ── Update Learning Path (Owning Mentor / Admin) ──────────────────────────

    @Transactional
    public LearningPathResponse updateLearningPath(Long id, LearningPathRequest request,
                                                   String requesterEmail) {
        LearningPath path      = findPathById(id);
        User         requester = findUserByEmail(requesterEmail);

        boolean isOwner = path.getCreatedBy().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to update this learning path.");
        }

        List<Course> courses = resolveOrderedCourses(request.getCourseIds());

        path.setTitle(request.getTitle());
        path.setDescription(request.getDescription());
        path.setTargetRole(request.getTargetRole());
        path.setThumbnailUrl(request.getThumbnailUrl());
        path.setPublished(request.isPublished());
        path.setCourses(courses);

        return toResponse(learningPathRepository.save(path));
    }

    // ── Delete Learning Path (Admin only) ─────────────────────────────────────

    @Transactional
    public void deleteLearningPath(Long id, String requesterEmail) {
        User requester = findUserByEmail(requesterEmail);
        if (!requester.getRole().name().equals("ADMIN")) {
            throw new UnauthorizedException("Only admins can delete learning paths.");
        }
        learningPathRepository.delete(findPathById(id));
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private LearningPath findPathById(Long id) {
        return learningPathRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "LearningPath", "id", id));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email));
    }

    /**
     * Resolves an ordered list of course IDs into Course entities.
     * Maintains the exact order specified by the mentor.
     */
    private List<Course> resolveOrderedCourses(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return new ArrayList<>();
        return courseIds.stream()
                .map(courseId -> courseRepository.findById(courseId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Course", "id", courseId)))
                .collect(Collectors.toList());
    }

    private LearningPathResponse toResponse(LearningPath path) {
        List<CourseResponse> courseResponses = path.getCourses()
                .stream()
                .map(courseService::toResponse)
                .collect(Collectors.toList());

        int totalHours = path.getCourses().stream()
                .mapToInt(c -> c.getDurationHours() != null ? c.getDurationHours() : 0)
                .sum();

        return LearningPathResponse.builder()
                .id(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .targetRole(path.getTargetRole())
                .thumbnailUrl(path.getThumbnailUrl())
                .published(path.isPublished())
                .createdAt(path.getCreatedAt())
                .mentorId(path.getCreatedBy().getId())
                .mentorName(path.getCreatedBy().getFullName())
                .courses(courseResponses)
                .totalCourses(courseResponses.size())
                .totalDurationHours(totalHours)
                .build();
    }
}
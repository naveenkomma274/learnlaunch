package com.learnlaunch.service;

import com.learnlaunch.dto.course.CourseRequest;
import com.learnlaunch.dto.course.CourseResponse;
import com.learnlaunch.dto.course.EnrollmentResponse;
import com.learnlaunch.entity.Course;
import com.learnlaunch.entity.Enrollment;
import com.learnlaunch.entity.Enrollment.EnrollmentStatus;
import com.learnlaunch.entity.User;
import com.learnlaunch.exception.DuplicateResourceException;
import com.learnlaunch.exception.ResourceNotFoundException;
import com.learnlaunch.exception.UnauthorizedException;
import com.learnlaunch.repository.CourseRepository;
import com.learnlaunch.repository.EnrollmentRepository;
import com.learnlaunch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository     courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository       userRepository;

    // ── Create Course (Mentor / Admin) ────────────────────────────────────────

    @Transactional
    public CourseResponse createCourse(CourseRequest request, String mentorEmail) {
        User mentor = findUserByEmail(mentorEmail);

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .difficultyLevel(request.getDifficultyLevel())
                .durationHours(request.getDurationHours())
                .thumbnailUrl(request.getThumbnailUrl())
                .published(request.isPublished())
                .createdBy(mentor)
                .build();

        return toResponse(courseRepository.save(course));
    }

    // ── Get All Published Courses (Public) ────────────────────────────────────

    public List<CourseResponse> getAllPublishedCourses() {
        return courseRepository.findByPublishedTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Course By ID ──────────────────────────────────────────────────────

    public CourseResponse getCourseById(Long courseId) {
        Course course = findCourseById(courseId);
        return toResponse(course);
    }

    // ── Get My Created Courses (Mentor) ───────────────────────────────────────

    public List<CourseResponse> getMyCourses(String mentorEmail) {
        User mentor = findUserByEmail(mentorEmail);
        return courseRepository.findByCreatedById(mentor.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Update Course (Mentor who owns it / Admin) ────────────────────────────

    @Transactional
    public CourseResponse updateCourse(Long courseId, CourseRequest request,
                                       String requesterEmail) {
        Course course    = findCourseById(courseId);
        User   requester = findUserByEmail(requesterEmail);

        boolean isOwner = course.getCreatedBy().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException(
                    "You are not authorized to update this course.");
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        course.setDifficultyLevel(request.getDifficultyLevel());
        course.setDurationHours(request.getDurationHours());
        course.setThumbnailUrl(request.getThumbnailUrl());
        course.setPublished(request.isPublished());

        return toResponse(courseRepository.save(course));
    }

    // ── Delete Course (Admin only) ────────────────────────────────────────────

    @Transactional
    public void deleteCourse(Long courseId, String requesterEmail) {
        User requester = findUserByEmail(requesterEmail);
        if (!requester.getRole().name().equals("ADMIN")) {
            throw new UnauthorizedException("Only admins can delete courses.");
        }
        Course course = findCourseById(courseId);
        courseRepository.delete(course);
    }

    // ── Enroll in Course (Learner) ────────────────────────────────────────────

    @Transactional
    public EnrollmentResponse enrollInCourse(Long courseId, String learnerEmail) {
        User   learner = findUserByEmail(learnerEmail);
        Course course  = findCourseById(courseId);

        if (!course.isPublished()) {
            throw new RuntimeException("Cannot enroll in an unpublished course.");
        }

        if (enrollmentRepository.existsByUserIdAndCourseId(learner.getId(), courseId)) {
            throw new DuplicateResourceException(
                    "You are already enrolled in: " + course.getTitle());
        }

        Enrollment enrollment = Enrollment.builder()
                .user(learner)
                .course(course)
                .progressPercent(0)
                .status(EnrollmentStatus.IN_PROGRESS)
                .build();

        return toEnrollmentResponse(enrollmentRepository.save(enrollment));
    }

    // ── Update Progress (Learner) ─────────────────────────────────────────────

    @Transactional
    public EnrollmentResponse updateProgress(Long courseId, Integer progressPercent,
                                             String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);

        Enrollment enrollment = enrollmentRepository
                .findByUserIdAndCourseId(learner.getId(), courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrollment", "courseId", courseId));

        if (progressPercent < 0 || progressPercent > 100) {
            throw new RuntimeException("Progress must be between 0 and 100.");
        }

        enrollment.setProgressPercent(progressPercent);

        if (progressPercent == 100) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        return toEnrollmentResponse(enrollmentRepository.save(enrollment));
    }

    // ── Get My Enrollments (Learner) ──────────────────────────────────────────

    public List<EnrollmentResponse> getMyEnrollments(String learnerEmail) {
        User learner = findUserByEmail(learnerEmail);
        return enrollmentRepository.findByUserId(learner.getId())
                .stream()
                .map(this::toEnrollmentResponse)
                .collect(Collectors.toList());
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private Course findCourseById(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course", "id", courseId));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email));
    }

    public CourseResponse toResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .category(course.getCategory())
                .difficultyLevel(course.getDifficultyLevel())
                .durationHours(course.getDurationHours())
                .thumbnailUrl(course.getThumbnailUrl())
                .published(course.isPublished())
                .createdAt(course.getCreatedAt())
                .mentorId(course.getCreatedBy().getId())
                .mentorName(course.getCreatedBy().getFullName())
                .totalEnrollments(enrollmentRepository.countByCourseId(course.getId()))
                .build();
    }

    private EnrollmentResponse toEnrollmentResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
                .enrollmentId(enrollment.getId())
                .courseId(enrollment.getCourse().getId())
                .courseTitle(enrollment.getCourse().getTitle())
                .courseThumbnailUrl(enrollment.getCourse().getThumbnailUrl())
                .progressPercent(enrollment.getProgressPercent())
                .status(enrollment.getStatus())
                .enrolledAt(enrollment.getEnrolledAt())
                .completedAt(enrollment.getCompletedAt())
                .build();
    }
}
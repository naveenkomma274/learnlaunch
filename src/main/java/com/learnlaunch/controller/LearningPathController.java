package com.learnlaunch.controller;

import com.learnlaunch.dto.course.LearningPathRequest;
import com.learnlaunch.dto.course.LearningPathResponse;
import com.learnlaunch.service.LearningPathService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * LearningPathController
 *
 * GET    /api/learning-paths          → All published paths (public)
 * GET    /api/learning-paths/{id}     → Single path with courses (public)
 * POST   /api/learning-paths          → Create path (MENTOR / ADMIN)
 * PUT    /api/learning-paths/{id}     → Update path (MENTOR / ADMIN)
 * DELETE /api/learning-paths/{id}     → Delete path (ADMIN)
 */
@RestController
@RequestMapping("/api/learning-paths")
@RequiredArgsConstructor
public class LearningPathController {

    private final LearningPathService learningPathService;

    @GetMapping
    public ResponseEntity<List<LearningPathResponse>> getAllPaths() {
        return ResponseEntity.ok(learningPathService.getAllPublishedPaths());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningPathResponse> getPathById(@PathVariable Long id) {
        return ResponseEntity.ok(learningPathService.getLearningPathById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MENTOR','ADMIN')")
    public ResponseEntity<LearningPathResponse> createPath(
            @Valid @RequestBody LearningPathRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(learningPathService.createLearningPath(
                        request, userDetails.getUsername()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MENTOR','ADMIN')")
    public ResponseEntity<LearningPathResponse> updatePath(
            @PathVariable Long id,
            @Valid @RequestBody LearningPathRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                learningPathService.updateLearningPath(
                        id, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePath(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        learningPathService.deleteLearningPath(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
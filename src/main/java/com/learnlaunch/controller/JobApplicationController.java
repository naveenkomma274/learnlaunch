package com.learnlaunch.controller;

import com.learnlaunch.dto.job.ApplicationStatusUpdateRequest;
import com.learnlaunch.dto.job.JobApplicationResponse;
import com.learnlaunch.service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * JobApplicationController
 *
 * GET  /api/applications/me          -> My applications (LEARNER)
 * GET  /api/applications/{id}        -> Single application (owner/MENTOR/ADMIN)
 * PUT  /api/applications/{id}/status -> Update status (MENTOR/ADMIN)
 * PUT  /api/applications/{id}/withdraw -> Withdraw application (LEARNER)
 */
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<JobApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                jobApplicationService.getMyApplications(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getApplicationById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                jobApplicationService.getApplicationById(
                        id, userDetails.getUsername()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MENTOR','ADMIN')")
    public ResponseEntity<JobApplicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                jobApplicationService.updateApplicationStatus(
                        id, request, userDetails.getUsername()));
    }

    @PutMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<JobApplicationResponse> withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                jobApplicationService.withdrawApplication(
                        id, userDetails.getUsername()));
    }
}
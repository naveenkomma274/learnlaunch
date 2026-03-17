package com.learnlaunch.controller;

import com.learnlaunch.dto.user.UserProfileRequest;
import com.learnlaunch.dto.user.UserProfileResponse;
import com.learnlaunch.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UserProfileController — profile management endpoints.
 *
 * GET  /api/users/me        → My own profile (any authenticated user)
 * PUT  /api/users/me        → Update my profile (any authenticated user)
 * GET  /api/users/{id}      → Any user's profile (Admin only)
 * GET  /api/users           → All users (Admin only)
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    // ── GET /api/users/me ─────────────────────────────────────────────────────

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserProfileResponse response =
                userProfileService.getMyProfile(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    // ── PUT /api/users/me ─────────────────────────────────────────────────────

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UserProfileRequest request) {

        UserProfileResponse response =
                userProfileService.updateMyProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(response);
    }

    // ── GET /api/users/{id} ───────────────────────────────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> getUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        UserProfileResponse response =
                userProfileService.getUserById(id, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    // ── GET /api/users ────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        return ResponseEntity.ok(userProfileService.getAllUsers());
    }
}
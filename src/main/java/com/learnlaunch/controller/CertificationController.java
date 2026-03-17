package com.learnlaunch.controller;

import com.learnlaunch.dto.skill.CertificationRequest;
import com.learnlaunch.dto.skill.CertificationResponse;
import com.learnlaunch.service.CertificationService;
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
 * CertificationController
 *
 * POST   /api/certifications           → Upload external cert (LEARNER)
 * GET    /api/certifications/me        → My certifications (LEARNER)
 * GET    /api/certifications/{id}      → Single cert (owner / ADMIN)
 * DELETE /api/certifications/{id}      → Delete cert (owner / ADMIN)
 */
@RestController
@RequestMapping("/api/certifications")
@RequiredArgsConstructor
public class CertificationController {

    private final CertificationService certificationService;

    @PostMapping
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<CertificationResponse> uploadCertification(
            @Valid @RequestBody CertificationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(certificationService.uploadCertification(
                        request, userDetails.getUsername()));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<CertificationResponse>> getMyCertifications(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                certificationService.getMyCertifications(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CertificationResponse> getCertificationById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                certificationService.getCertificationById(
                        id, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertification(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        certificationService.deleteCertification(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
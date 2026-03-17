package com.learnlaunch.controller;

import com.learnlaunch.dto.skill.SkillRequest;
import com.learnlaunch.dto.skill.SkillResponse;
import com.learnlaunch.dto.skill.UserSkillRequest;
import com.learnlaunch.dto.skill.UserSkillResponse;
import com.learnlaunch.service.SkillService;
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
 * SkillController
 *
 * GET    /api/skills                  → All skills (public)
 * GET    /api/skills/search?q=        → Search skills (public)
 * GET    /api/skills/category/{cat}   → Filter by category (public)
 * POST   /api/skills                  → Create skill (ADMIN)
 * POST   /api/skills/assign           → Assign skill to self (LEARNER)
 * PUT    /api/skills/{id}/proficiency  → Update proficiency (LEARNER)
 * GET    /api/skills/me               → My skills (LEARNER)
 * DELETE /api/skills/{id}/remove      → Remove skill from profile (LEARNER)
 */
@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    // ── Public endpoints ──────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<SkillResponse>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    @GetMapping("/search")
    public ResponseEntity<List<SkillResponse>> searchSkills(
            @RequestParam String q) {
        return ResponseEntity.ok(skillService.searchSkills(q));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<SkillResponse>> getByCategory(
            @PathVariable String category) {
        return ResponseEntity.ok(skillService.getSkillsByCategory(category));
    }

    // ── Admin endpoints ───────────────────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SkillResponse> createSkill(
            @Valid @RequestBody SkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(skillService.createSkill(request));
    }

    // ── Learner endpoints ─────────────────────────────────────────────────────

    @GetMapping("/me")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<UserSkillResponse>> getMySkills(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                skillService.getMySkills(userDetails.getUsername()));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<UserSkillResponse> assignSkill(
            @Valid @RequestBody UserSkillRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(skillService.assignSkill(request, userDetails.getUsername()));
    }

    @PutMapping("/{id}/proficiency")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<UserSkillResponse> updateProficiency(
            @PathVariable Long id,
            @Valid @RequestBody UserSkillRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                skillService.updateSkillProficiency(
                        id, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}/remove")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<Void> removeSkill(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        skillService.removeSkill(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
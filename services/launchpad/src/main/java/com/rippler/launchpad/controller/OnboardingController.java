package com.rippler.launchpad.controller;

import com.rippler.launchpad.model.dto.OnboardRepositoryRequest;
import com.rippler.launchpad.model.dto.OnboardRepositoryResponse;
import com.rippler.launchpad.model.enums.RepositoryStatus;
import com.rippler.launchpad.service.OnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for repository onboarding operations
 */
@RestController
@RequestMapping("/api/v1/repositories")
@RequiredArgsConstructor
@Slf4j
public class OnboardingController {
    
    private final OnboardingService onboardingService;
    
    /**
     * Onboard a new repository
     */
    @PostMapping
    public ResponseEntity<OnboardRepositoryResponse> onboardRepository(
            @Valid @RequestBody OnboardRepositoryRequest request) {
        log.info("POST /api/v1/repositories - Onboarding repository: {}/{}", 
            request.getRepositoryOwner(), request.getRepositoryName());
        
        try {
            OnboardRepositoryResponse response = onboardingService.onboardRepository(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Failed to onboard repository: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get repository by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<OnboardRepositoryResponse> getRepository(@PathVariable UUID id) {
        log.info("GET /api/v1/repositories/{}", id);
        OnboardRepositoryResponse response = onboardingService.getRepository(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get repository by owner and name
     */
    @GetMapping("/owner/{owner}/name/{name}")
    public ResponseEntity<OnboardRepositoryResponse> getRepositoryByOwnerAndName(
            @PathVariable String owner, 
            @PathVariable String name) {
        log.info("GET /api/v1/repositories/owner/{}/name/{}", owner, name);
        OnboardRepositoryResponse response = onboardingService.getRepository(owner, name);
        return ResponseEntity.ok(response);
    }
    
    /**
     * List all repositories
     */
    @GetMapping
    public ResponseEntity<List<OnboardRepositoryResponse>> listRepositories(
            @RequestParam(required = false) String owner,
            @RequestParam(required = false) RepositoryStatus status) {
        log.info("GET /api/v1/repositories - owner: {}, status: {}", owner, status);
        
        List<OnboardRepositoryResponse> responses;
        if (owner != null) {
            responses = onboardingService.listRepositoriesByOwner(owner);
        } else if (status != null) {
            responses = onboardingService.listRepositoriesByStatus(status);
        } else {
            responses = onboardingService.listRepositories();
        }
        
        return ResponseEntity.ok(responses);
    }
    
    /**
     * Update repository status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OnboardRepositoryResponse> updateStatus(
            @PathVariable UUID id,
            @RequestParam RepositoryStatus status) {
        log.info("PATCH /api/v1/repositories/{}/status - status: {}", id, status);
        OnboardRepositoryResponse response = onboardingService.updateStatus(id, status);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Delete repository
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRepository(@PathVariable UUID id) {
        log.info("DELETE /api/v1/repositories/{}", id);
        onboardingService.deleteRepository(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Launchpad service is running");
    }
}

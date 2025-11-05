package com.rippler.launchpad.service;

import com.rippler.launchpad.model.dto.OnboardRepositoryRequest;
import com.rippler.launchpad.model.dto.OnboardRepositoryResponse;
import com.rippler.launchpad.model.entity.OnboardedRepository;
import com.rippler.launchpad.model.entity.RepositoryTag;
import com.rippler.launchpad.model.enums.RepositoryStatus;
import com.rippler.launchpad.repository.OnboardedRepositoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing repository onboarding
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OnboardingService {
    
    private final OnboardedRepositoryRepository repositoryRepository;
    
    /**
     * Onboard a new repository
     */
    @Transactional
    public OnboardRepositoryResponse onboardRepository(OnboardRepositoryRequest request) {
        log.info("Onboarding repository: {}/{}", request.getRepositoryOwner(), request.getRepositoryName());
        
        // Check if repository already exists
        if (repositoryRepository.existsByRepositoryOwnerAndRepositoryName(
                request.getRepositoryOwner(), request.getRepositoryName())) {
            throw new IllegalArgumentException(
                "Repository " + request.getRepositoryOwner() + "/" + request.getRepositoryName() + 
                " is already onboarded"
            );
        }
        
        // Create entity
        OnboardedRepository repository = OnboardedRepository.builder()
            .repositoryUrl(request.getRepositoryUrl())
            .repositoryName(request.getRepositoryName())
            .repositoryOwner(request.getRepositoryOwner())
            .defaultBranch(request.getDefaultBranch() != null ? request.getDefaultBranch() : "main")
            .accessToken(request.getAccessToken()) // TODO: Implement encryption before production use
            .webhookSecret(request.getWebhookSecret()) // TODO: Implement encryption before production use
            .enabled(request.getEnabled() != null ? request.getEnabled() : true)
            .notificationEnabled(request.getNotificationEnabled() != null ? request.getNotificationEnabled() : true)
            .analysisDepth(request.getAnalysisDepth())
            .description(request.getDescription())
            .teamId(request.getTeamId())
            .primaryContact(request.getPrimaryContact())
            .status(RepositoryStatus.PENDING)
            .build();
        
        // Add tags
        if (request.getTags() != null) {
            request.getTags().forEach(repository::addTag);
        }
        
        // Save to database
        OnboardedRepository saved = repositoryRepository.save(repository);
        log.info("Repository onboarded successfully with ID: {}", saved.getId());
        
        return mapToResponse(saved);
    }
    
    /**
     * Get repository by ID
     */
    @Transactional(readOnly = true)
    public OnboardRepositoryResponse getRepository(UUID id) {
        OnboardedRepository repository = repositoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + id));
        return mapToResponse(repository);
    }
    
    /**
     * Get repository by owner and name
     */
    @Transactional(readOnly = true)
    public OnboardRepositoryResponse getRepository(String owner, String name) {
        OnboardedRepository repository = repositoryRepository
            .findByRepositoryOwnerAndRepositoryName(owner, name)
            .orElseThrow(() -> new IllegalArgumentException(
                "Repository not found: " + owner + "/" + name));
        return mapToResponse(repository);
    }
    
    /**
     * List all repositories
     * TODO: Implement pagination using Pageable parameters for production use with large datasets
     */
    @Transactional(readOnly = true)
    public List<OnboardRepositoryResponse> listRepositories() {
        return repositoryRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * List repositories by owner
     */
    @Transactional(readOnly = true)
    public List<OnboardRepositoryResponse> listRepositoriesByOwner(String owner) {
        return repositoryRepository.findByRepositoryOwner(owner).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * List repositories by status
     */
    @Transactional(readOnly = true)
    public List<OnboardRepositoryResponse> listRepositoriesByStatus(RepositoryStatus status) {
        return repositoryRepository.findByStatus(status).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Update repository status
     */
    @Transactional
    public OnboardRepositoryResponse updateStatus(UUID id, RepositoryStatus status) {
        log.info("Updating repository {} status to {}", id, status);
        OnboardedRepository repository = repositoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + id));
        
        repository.setStatus(status);
        OnboardedRepository updated = repositoryRepository.save(repository);
        
        return mapToResponse(updated);
    }
    
    /**
     * Delete repository
     */
    @Transactional
    public void deleteRepository(UUID id) {
        log.info("Deleting repository: {}", id);
        if (!repositoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Repository not found: " + id);
        }
        repositoryRepository.deleteById(id);
    }
    
    /**
     * Map entity to response DTO
     */
    private OnboardRepositoryResponse mapToResponse(OnboardedRepository repository) {
        return OnboardRepositoryResponse.builder()
            .id(repository.getId())
            .repositoryUrl(repository.getRepositoryUrl())
            .repositoryName(repository.getRepositoryName())
            .repositoryOwner(repository.getRepositoryOwner())
            .defaultBranch(repository.getDefaultBranch())
            .enabled(repository.getEnabled())
            .notificationEnabled(repository.getNotificationEnabled())
            .analysisDepth(repository.getAnalysisDepth())
            .description(repository.getDescription())
            .tags(repository.getTags().stream()
                .map(RepositoryTag::getTag)
                .collect(Collectors.toList()))
            .teamId(repository.getTeamId())
            .primaryContact(repository.getPrimaryContact())
            .status(repository.getStatus())
            .createdAt(repository.getCreatedAt())
            .updatedAt(repository.getUpdatedAt())
            .lastSyncAt(repository.getLastSyncAt())
            .build();
    }
}

package com.rippler.launchpad.model.dto;

import com.rippler.launchpad.model.enums.AnalysisDepth;
import com.rippler.launchpad.model.enums.RepositoryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO for repository onboarding response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardRepositoryResponse {
    
    private UUID id;
    private String repositoryUrl;
    private String repositoryName;
    private String repositoryOwner;
    private String defaultBranch;
    private Boolean enabled;
    private Boolean notificationEnabled;
    private AnalysisDepth analysisDepth;
    private String description;
    private List<String> tags;
    private String teamId;
    private String primaryContact;
    private RepositoryStatus status;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastSyncAt;
}

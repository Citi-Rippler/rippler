package com.rippler.launchpad.model.dto;

import com.rippler.launchpad.model.enums.AnalysisDepth;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for creating a new repository onboarding request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardRepositoryRequest {
    
    @NotBlank(message = "Repository URL is required")
    @Pattern(
        regexp = "^https://github\\.com/[a-zA-Z0-9-]+/[a-zA-Z0-9._-]+$",
        message = "Invalid GitHub repository URL"
    )
    private String repositoryUrl;
    
    @NotBlank(message = "Repository name is required")
    @Pattern(
        regexp = "^[a-zA-Z0-9._-]+$",
        message = "Repository name can only contain alphanumeric characters, dots, underscores, and hyphens"
    )
    @Size(max = 100, message = "Repository name must not exceed 100 characters")
    private String repositoryName;
    
    @NotBlank(message = "Repository owner is required")
    @Pattern(
        regexp = "^[a-zA-Z0-9-]+$",
        message = "Repository owner can only contain alphanumeric characters and hyphens"
    )
    @Size(max = 39, message = "Repository owner must not exceed 39 characters")
    private String repositoryOwner;
    
    @Builder.Default
    private String defaultBranch = "main";
    
    @NotBlank(message = "Access token is required")
    private String accessToken;
    
    @Size(min = 8, message = "Webhook secret must be at least 8 characters")
    private String webhookSecret;
    
    @Builder.Default
    private Boolean enabled = true;
    
    @Builder.Default
    private Boolean notificationEnabled = true;
    
    @NotNull(message = "Analysis depth is required")
    @Builder.Default
    private AnalysisDepth analysisDepth = AnalysisDepth.MEDIUM;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @Size(max = 10, message = "Maximum 10 tags allowed")
    private List<@NotBlank @Size(max = 50) String> tags;
    
    @Size(max = 100, message = "Team ID must not exceed 100 characters")
    private String teamId;
    
    @Email(message = "Primary contact must be a valid email address")
    private String primaryContact;
}

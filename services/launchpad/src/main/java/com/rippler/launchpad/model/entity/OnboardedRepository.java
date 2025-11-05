package com.rippler.launchpad.model.entity;

import com.rippler.launchpad.model.enums.AnalysisDepth;
import com.rippler.launchpad.model.enums.RepositoryStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entity representing an onboarded repository
 */
@Entity
@Table(
    name = "onboarded_repositories",
    uniqueConstraints = @UniqueConstraint(columnNames = {"repository_owner", "repository_name"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardedRepository {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @NotBlank(message = "Repository URL is required")
    @Pattern(
        regexp = "^https://github\\.com/[a-zA-Z0-9-]+/[a-zA-Z0-9._-]+$",
        message = "Invalid GitHub repository URL"
    )
    @Column(name = "repository_url", nullable = false)
    private String repositoryUrl;
    
    @NotBlank(message = "Repository name is required")
    @Pattern(
        regexp = "^[a-zA-Z0-9._-]+$",
        message = "Repository name can only contain alphanumeric characters, dots, underscores, and hyphens"
    )
    @Size(max = 100, message = "Repository name must not exceed 100 characters")
    @Column(name = "repository_name", nullable = false, length = 100)
    private String repositoryName;
    
    @NotBlank(message = "Repository owner is required")
    @Pattern(
        regexp = "^[a-zA-Z0-9-]+$",
        message = "Repository owner can only contain alphanumeric characters and hyphens"
    )
    @Size(max = 39, message = "Repository owner must not exceed 39 characters")
    @Column(name = "repository_owner", nullable = false, length = 39)
    private String repositoryOwner;
    
    @Column(name = "default_branch", length = 100)
    @Builder.Default
    private String defaultBranch = "main";
    
    @NotBlank(message = "Access token is required")
    @Column(name = "access_token", nullable = false, columnDefinition = "TEXT")
    private String accessToken; // TODO: Implement field-level encryption using JPA AttributeConverter for production use
    
    @Column(name = "webhook_secret", columnDefinition = "TEXT")
    private String webhookSecret; // TODO: Implement field-level encryption using JPA AttributeConverter for production use
    
    @NotNull(message = "Enabled flag is required")
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;
    
    @NotNull(message = "Notification enabled flag is required")
    @Column(name = "notification_enabled", nullable = false)
    @Builder.Default
    private Boolean notificationEnabled = true;
    
    @NotNull(message = "Analysis depth is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_depth", nullable = false, length = 20)
    @Builder.Default
    private AnalysisDepth analysisDepth = AnalysisDepth.MEDIUM;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Size(max = 100, message = "Team ID must not exceed 100 characters")
    @Column(name = "team_id", length = 100)
    private String teamId;
    
    @Email(message = "Primary contact must be a valid email address")
    @Column(name = "primary_contact")
    private String primaryContact;
    
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RepositoryStatus status = RepositoryStatus.PENDING;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    @Column(name = "last_sync_at")
    private Instant lastSyncAt;
    
    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<RepositoryTag> tags = new HashSet<>();
    
    /**
     * Helper method to add a tag
     */
    public void addTag(String tagName) {
        RepositoryTag tag = new RepositoryTag();
        tag.setTag(tagName);
        tag.setRepository(this);
        tags.add(tag);
    }
    
    /**
     * Helper method to remove a tag
     */
    public void removeTag(String tagName) {
        tags.removeIf(tag -> tag.getTag().equals(tagName));
    }
}

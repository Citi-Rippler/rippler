package com.rippler.launchpad.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing a tag associated with a repository
 */
@Entity
@Table(
    name = "repository_tags",
    uniqueConstraints = @UniqueConstraint(columnNames = {"repository_id", "tag"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepositoryTag {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private OnboardedRepository repository;
    
    @NotBlank(message = "Tag is required")
    @Size(max = 50, message = "Tag must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String tag;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}

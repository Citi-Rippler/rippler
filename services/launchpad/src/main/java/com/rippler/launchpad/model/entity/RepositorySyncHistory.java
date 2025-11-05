package com.rippler.launchpad.model.entity;

import com.rippler.launchpad.model.enums.SyncStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing repository synchronization history
 */
@Entity
@Table(name = "repository_sync_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepositorySyncHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    @NotNull(message = "Repository is required")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private OnboardedRepository repository;
    
    @NotNull(message = "Sync start time is required")
    @Column(name = "sync_started_at", nullable = false)
    private Instant syncStartedAt;
    
    @Column(name = "sync_completed_at")
    private Instant syncCompletedAt;
    
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SyncStatus status;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}

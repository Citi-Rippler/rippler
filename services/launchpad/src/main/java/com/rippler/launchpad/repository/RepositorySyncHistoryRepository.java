package com.rippler.launchpad.repository;

import com.rippler.launchpad.model.entity.RepositorySyncHistory;
import com.rippler.launchpad.model.enums.SyncStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for RepositorySyncHistory entity
 */
@Repository
public interface RepositorySyncHistoryRepository extends JpaRepository<RepositorySyncHistory, UUID> {
    
    /**
     * Find all sync history for a repository
     */
    List<RepositorySyncHistory> findByRepositoryIdOrderBySyncStartedAtDesc(UUID repositoryId);
    
    /**
     * Find sync history by status
     */
    List<RepositorySyncHistory> findByStatus(SyncStatus status);
}

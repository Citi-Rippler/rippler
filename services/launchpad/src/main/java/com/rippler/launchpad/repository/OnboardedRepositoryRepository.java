package com.rippler.launchpad.repository;

import com.rippler.launchpad.model.entity.OnboardedRepository;
import com.rippler.launchpad.model.enums.RepositoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for OnboardedRepository entity
 */
@Repository
public interface OnboardedRepositoryRepository extends JpaRepository<OnboardedRepository, UUID> {
    
    /**
     * Find repository by owner and name
     */
    Optional<OnboardedRepository> findByRepositoryOwnerAndRepositoryName(String owner, String name);
    
    /**
     * Find all repositories by owner
     */
    List<OnboardedRepository> findByRepositoryOwner(String owner);
    
    /**
     * Find all repositories by status
     */
    List<OnboardedRepository> findByStatus(RepositoryStatus status);
    
    /**
     * Find all enabled repositories
     */
    List<OnboardedRepository> findByEnabledTrue();
    
    /**
     * Check if repository exists by owner and name
     */
    boolean existsByRepositoryOwnerAndRepositoryName(String owner, String name);
}

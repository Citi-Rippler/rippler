package com.rippler.launchpad.repository;

import com.rippler.launchpad.model.entity.RepositoryTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for RepositoryTag entity
 */
@Repository
public interface RepositoryTagRepository extends JpaRepository<RepositoryTag, UUID> {
    
    /**
     * Find all tags for a repository
     */
    List<RepositoryTag> findByRepositoryId(UUID repositoryId);
    
    /**
     * Find all repositories by tag
     */
    List<RepositoryTag> findByTag(String tag);
}

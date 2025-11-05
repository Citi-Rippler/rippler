package com.rippler.launchpad.model.enums;

/**
 * Status of repository onboarding
 */
public enum RepositoryStatus {
    /**
     * Onboarding is pending or in progress
     */
    PENDING,
    
    /**
     * Repository is successfully onboarded and active
     */
    ACTIVE,
    
    /**
     * Repository monitoring is temporarily disabled
     */
    INACTIVE,
    
    /**
     * Onboarding failed
     */
    FAILED
}

package com.rippler.launchpad.model.enums;

/**
 * Status of repository synchronization
 */
public enum SyncStatus {
    /**
     * Synchronization is in progress
     */
    IN_PROGRESS,
    
    /**
     * Synchronization completed successfully
     */
    SUCCESS,
    
    /**
     * Synchronization failed
     */
    FAILED
}

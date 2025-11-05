package com.rippler.launchpad.model.enums;

/**
 * Depth of impact analysis to perform
 */
public enum AnalysisDepth {
    /**
     * Direct dependencies only
     */
    SHALLOW,
    
    /**
     * Direct and one level of indirect dependencies
     */
    MEDIUM,
    
    /**
     * Full dependency tree analysis
     */
    DEEP
}

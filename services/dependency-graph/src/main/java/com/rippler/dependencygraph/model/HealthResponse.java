package com.rippler.dependencygraph.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Health check response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthResponse {
    
    private String status;
    
    private String service;
    
    private String version;
    
    private LocalDateTime timestamp;
    
    @JsonProperty("redis_connected")
    private boolean redisConnected;
    
    @JsonProperty("graph_loaded")
    private boolean graphLoaded;
    
    @JsonProperty("total_services")
    private int totalServices;
}

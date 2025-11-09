package com.rippler.dependencygraph.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Graph refresh response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshResponse {
    
    private boolean success;
    
    private String message;
    
    @JsonProperty("services_loaded")
    private int servicesLoaded;
    
    private LocalDateTime timestamp;
}

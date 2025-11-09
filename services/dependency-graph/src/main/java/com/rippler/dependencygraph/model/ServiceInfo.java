package com.rippler.dependencygraph.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a service with its dependencies.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceInfo implements Serializable {
    
    @JsonProperty("service_id")
    private String serviceId;
    
    private String name;
    
    private String version;
    
    private String team;
    
    private String repository;
    
    @Builder.Default
    private List<String> dependencies = new ArrayList<>();
    
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
}

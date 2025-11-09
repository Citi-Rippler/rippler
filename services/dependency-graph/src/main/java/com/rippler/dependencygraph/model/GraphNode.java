package com.rippler.dependencygraph.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a node in the dependency graph.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphNode implements Serializable {
    
    @JsonProperty("service_id")
    private String serviceId;
    
    private String name;
    
    @Builder.Default
    private List<String> dependencies = new ArrayList<>();
    
    @Builder.Default
    private List<String> dependents = new ArrayList<>();
}

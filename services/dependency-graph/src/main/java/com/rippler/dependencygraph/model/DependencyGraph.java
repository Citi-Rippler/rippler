package com.rippler.dependencygraph.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the complete dependency graph.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DependencyGraph implements Serializable {
    
    @Builder.Default
    private List<GraphNode> nodes = new ArrayList<>();
    
    @Builder.Default
    private List<GraphEdge> edges = new ArrayList<>();
    
    @JsonProperty("total_services")
    private int totalServices;
    
    @JsonProperty("last_updated")
    private LocalDateTime lastUpdated;
}

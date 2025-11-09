package com.rippler.dependencygraph.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Represents an edge in the dependency graph.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphEdge implements Serializable {
    
    private String source;
    
    private String target;
}

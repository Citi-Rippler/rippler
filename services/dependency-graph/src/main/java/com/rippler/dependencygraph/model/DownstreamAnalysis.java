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
 * Response containing downstream dependency analysis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DownstreamAnalysis implements Serializable {
    
    @JsonProperty("service_id")
    private String serviceId;
    
    @JsonProperty("direct_dependencies")
    @Builder.Default
    private List<String> directDependencies = new ArrayList<>();
    
    @JsonProperty("all_downstream")
    @Builder.Default
    private List<String> allDownstream = new ArrayList<>();
    
    @JsonProperty("max_depth")
    private int maxDepth;
    
    @JsonProperty("total_impacted")
    private int totalImpacted;
    
    @JsonProperty("impact_score")
    private double impactScore;
    
    @JsonProperty("dependency_paths")
    @Builder.Default
    private List<List<String>> dependencyPaths = new ArrayList<>();
    
    @JsonProperty("circular_dependencies")
    @Builder.Default
    private List<List<String>> circularDependencies = new ArrayList<>();
}

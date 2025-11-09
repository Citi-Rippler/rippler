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
 * Graph export format suitable for UI visualization.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphExportFormat implements Serializable {
    
    @Builder.Default
    private List<Map<String, Object>> nodes = new ArrayList<>();
    
    @Builder.Default
    private List<Map<String, Object>> links = new ArrayList<>();
    
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
}

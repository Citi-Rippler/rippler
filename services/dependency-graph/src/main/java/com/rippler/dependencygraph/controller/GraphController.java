package com.rippler.dependencygraph.controller;

import com.rippler.dependencygraph.config.AppConfig;
import com.rippler.dependencygraph.model.*;
import com.rippler.dependencygraph.service.GraphService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * REST API controller for dependency graph operations.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class GraphController {

    private final GraphService graphService;
    private final AppConfig appConfig;
    private final RedisConnectionFactory redisConnectionFactory;

    /**
     * Get the complete dependency graph.
     */
    @GetMapping("/graph")
    public ResponseEntity<DependencyGraph> getGraph() {
        try {
            log.info("Fetching complete dependency graph");
            DependencyGraph graph = graphService.getGraph();
            return ResponseEntity.ok(graph);
        } catch (Exception e) {
            log.error("Error fetching graph", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get downstream dependencies for a specific service.
     */
    @GetMapping("/graph/downstream/{serviceId}")
    public ResponseEntity<DownstreamAnalysis> getDownstreamDependencies(
            @PathVariable String serviceId) {
        try {
            log.info("Fetching downstream dependencies for service: {}", serviceId);
            DownstreamAnalysis analysis = graphService.getDownstreamDependencies(serviceId);
            return ResponseEntity.ok(analysis);
        } catch (IllegalArgumentException e) {
            log.warn("Service not found: {}", serviceId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error fetching downstream dependencies for {}", serviceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Export graph in UI-friendly format.
     */
    @GetMapping("/graph/export")
    public ResponseEntity<GraphExportFormat> exportGraph() {
        try {
            log.info("Exporting graph for UI visualization");
            GraphExportFormat export = graphService.exportForUI();
            return ResponseEntity.ok(export);
        } catch (Exception e) {
            log.error("Error exporting graph", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Refresh the dependency graph.
     */
    @PostMapping("/graph/refresh")
    public ResponseEntity<RefreshResponse> refreshGraph() {
        try {
            log.info("Refreshing dependency graph");
            graphService.buildGraph();
            
            RefreshResponse response = RefreshResponse.builder()
                    .success(true)
                    .message("Graph refreshed successfully")
                    .servicesLoaded(graphService.getTotalServices())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error refreshing graph", e);
            
            RefreshResponse response = RefreshResponse.builder()
                    .success(false)
                    .message("Failed to refresh graph: " + e.getMessage())
                    .servicesLoaded(0)
                    .timestamp(LocalDateTime.now())
                    .build();
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        boolean redisConnected = false;
        try {
            redisConnectionFactory.getConnection().ping();
            redisConnected = true;
        } catch (Exception e) {
            log.warn("Redis connection check failed", e);
        }

        HealthResponse response = HealthResponse.builder()
                .status(redisConnected ? "healthy" : "degraded")
                .service(appConfig.getServiceName())
                .version("1.0.0")
                .timestamp(LocalDateTime.now())
                .redisConnected(redisConnected)
                .graphLoaded(graphService.isGraphLoaded())
                .totalServices(graphService.getTotalServices())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get service info endpoint.
     */
    @GetMapping("/info")
    public ResponseEntity<?> info() {
        return ResponseEntity.ok(new Object() {
            public final String service = appConfig.getServiceName();
            public final String version = "1.0.0";
            public final String description = "Dependency Graph Service for Rippler";
        });
    }
}

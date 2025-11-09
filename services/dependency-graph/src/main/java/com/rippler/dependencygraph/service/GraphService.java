package com.rippler.dependencygraph.service;

import com.rippler.dependencygraph.config.AppConfig;
import com.rippler.dependencygraph.model.*;
import lombok.extern.slf4j.Slf4j;
import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.cycle.CycleDetector;
import org.jgrapht.alg.shortestpath.AllDirectedPaths;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.traverse.DepthFirstIterator;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Core service for building and querying the dependency graph.
 */
@Service
@Slf4j
public class GraphService {

    private static final String GRAPH_CACHE_KEY = "dependency:graph";
    private static final String SERVICES_CACHE_KEY = "dependency:services";

    private final RedisTemplate<String, Object> redisTemplate;
    private final LaunchpadClient launchpadClient;
    private final AppConfig appConfig;

    // In-memory graph
    private Graph<String, DefaultEdge> dependencyGraph;
    private Map<String, ServiceInfo> serviceRegistry;
    private LocalDateTime lastUpdated;

    public GraphService(RedisTemplate<String, Object> redisTemplate,
                       LaunchpadClient launchpadClient,
                       AppConfig appConfig) {
        this.redisTemplate = redisTemplate;
        this.launchpadClient = launchpadClient;
        this.appConfig = appConfig;
        this.dependencyGraph = new DefaultDirectedGraph<>(DefaultEdge.class);
        this.serviceRegistry = new ConcurrentHashMap<>();
    }

    /**
     * Build or rebuild the dependency graph from the service registry.
     */
    public synchronized void buildGraph() {
        log.info("Building dependency graph...");
        
        try {
            // Fetch services from launchpad
            List<ServiceInfo> services = launchpadClient.fetchServices();
            
            if (services == null || services.isEmpty()) {
                log.warn("No services found from launchpad");
                return;
            }

            // Clear existing graph
            dependencyGraph = new DefaultDirectedGraph<>(DefaultEdge.class);
            serviceRegistry.clear();

            // Add all services as vertices
            for (ServiceInfo service : services) {
                serviceRegistry.put(service.getServiceId(), service);
                dependencyGraph.addVertex(service.getServiceId());
            }

            // Add edges for dependencies
            for (ServiceInfo service : services) {
                if (service.getDependencies() != null) {
                    for (String dependency : service.getDependencies()) {
                        if (dependencyGraph.containsVertex(dependency)) {
                            try {
                                dependencyGraph.addEdge(service.getServiceId(), dependency);
                            } catch (IllegalArgumentException e) {
                                log.warn("Could not add edge from {} to {}: {}", 
                                    service.getServiceId(), dependency, e.getMessage());
                            }
                        } else {
                            log.warn("Service {} depends on unknown service {}", 
                                service.getServiceId(), dependency);
                        }
                    }
                }
            }

            lastUpdated = LocalDateTime.now();
            
            // Cache the graph
            cacheGraph();
            
            log.info("Graph built successfully with {} services and {} dependencies",
                dependencyGraph.vertexSet().size(), dependencyGraph.edgeSet().size());
                
        } catch (Exception e) {
            log.error("Error building graph", e);
            throw new RuntimeException("Failed to build dependency graph", e);
        }
    }

    /**
     * Get the complete dependency graph.
     */
    public DependencyGraph getGraph() {
        if (dependencyGraph.vertexSet().isEmpty()) {
            loadGraphFromCache();
            if (dependencyGraph.vertexSet().isEmpty()) {
                buildGraph();
            }
        }

        List<GraphNode> nodes = new ArrayList<>();
        for (String serviceId : dependencyGraph.vertexSet()) {
            ServiceInfo info = serviceRegistry.get(serviceId);
            
            // Get direct dependencies
            List<String> dependencies = dependencyGraph.outgoingEdgesOf(serviceId)
                    .stream()
                    .map(edge -> dependencyGraph.getEdgeTarget(edge))
                    .collect(Collectors.toList());

            // Get dependents (services that depend on this one)
            List<String> dependents = dependencyGraph.incomingEdgesOf(serviceId)
                    .stream()
                    .map(edge -> dependencyGraph.getEdgeSource(edge))
                    .collect(Collectors.toList());

            nodes.add(GraphNode.builder()
                    .serviceId(serviceId)
                    .name(info != null ? info.getName() : serviceId)
                    .dependencies(dependencies)
                    .dependents(dependents)
                    .build());
        }

        List<GraphEdge> edges = dependencyGraph.edgeSet().stream()
                .map(edge -> GraphEdge.builder()
                        .source(dependencyGraph.getEdgeSource(edge))
                        .target(dependencyGraph.getEdgeTarget(edge))
                        .build())
                .collect(Collectors.toList());

        return DependencyGraph.builder()
                .nodes(nodes)
                .edges(edges)
                .totalServices(nodes.size())
                .lastUpdated(lastUpdated)
                .build();
    }

    /**
     * Get all downstream dependencies for a service.
     */
    public DownstreamAnalysis getDownstreamDependencies(String serviceId) {
        if (dependencyGraph.vertexSet().isEmpty()) {
            loadGraphFromCache();
            if (dependencyGraph.vertexSet().isEmpty()) {
                buildGraph();
            }
        }

        if (!dependencyGraph.containsVertex(serviceId)) {
            throw new IllegalArgumentException("Service not found: " + serviceId);
        }

        // Get direct dependencies
        List<String> directDeps = dependencyGraph.outgoingEdgesOf(serviceId)
                .stream()
                .map(edge -> dependencyGraph.getEdgeTarget(edge))
                .collect(Collectors.toList());

        // Get all downstream (transitive) dependencies using DFS
        Set<String> allDownstream = new HashSet<>();
        Map<String, Integer> depthMap = new HashMap<>();
        getAllDownstream(serviceId, allDownstream, depthMap, 0);

        int maxDepth = depthMap.values().stream().max(Integer::compare).orElse(0);

        // Calculate impact score (normalized by total services)
        double impactScore = dependencyGraph.vertexSet().isEmpty() ? 0.0 :
                (double) allDownstream.size() / dependencyGraph.vertexSet().size() * 100.0;

        // Find all paths to downstream services
        List<List<String>> paths = findAllPaths(serviceId, allDownstream);

        // Detect circular dependencies
        List<List<String>> circularDeps = detectCircularDependencies(serviceId);

        return DownstreamAnalysis.builder()
                .serviceId(serviceId)
                .directDependencies(directDeps)
                .allDownstream(new ArrayList<>(allDownstream))
                .maxDepth(maxDepth)
                .totalImpacted(allDownstream.size())
                .impactScore(Math.round(impactScore * 100.0) / 100.0)
                .dependencyPaths(paths)
                .circularDependencies(circularDeps)
                .build();
    }

    /**
     * Export graph in UI-friendly format.
     */
    public GraphExportFormat exportForUI() {
        DependencyGraph graph = getGraph();

        List<Map<String, Object>> nodes = graph.getNodes().stream()
                .map(node -> {
                    Map<String, Object> nodeMap = new HashMap<>();
                    nodeMap.put("id", node.getServiceId());
                    nodeMap.put("label", node.getName());
                    nodeMap.put("dependencies", node.getDependencies().size());
                    nodeMap.put("dependents", node.getDependents().size());
                    
                    ServiceInfo info = serviceRegistry.get(node.getServiceId());
                    if (info != null) {
                        nodeMap.put("team", info.getTeam());
                        nodeMap.put("version", info.getVersion());
                    }
                    
                    return nodeMap;
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> links = graph.getEdges().stream()
                .map(edge -> {
                    Map<String, Object> linkMap = new HashMap<>();
                    linkMap.put("source", edge.getSource());
                    linkMap.put("target", edge.getTarget());
                    return linkMap;
                })
                .collect(Collectors.toList());

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("totalServices", graph.getTotalServices());
        metadata.put("lastUpdated", graph.getLastUpdated());
        metadata.put("totalEdges", graph.getEdges().size());

        return GraphExportFormat.builder()
                .nodes(nodes)
                .links(links)
                .metadata(metadata)
                .build();
    }

    /**
     * Get graph statistics.
     */
    public boolean isGraphLoaded() {
        return !dependencyGraph.vertexSet().isEmpty();
    }

    public int getTotalServices() {
        return dependencyGraph.vertexSet().size();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    // Private helper methods

    private void getAllDownstream(String serviceId, Set<String> visited, 
                                  Map<String, Integer> depthMap, int currentDepth) {
        if (currentDepth > appConfig.getMaxGraphDepth()) {
            return;
        }

        for (DefaultEdge edge : dependencyGraph.outgoingEdgesOf(serviceId)) {
            String target = dependencyGraph.getEdgeTarget(edge);
            
            if (!visited.contains(target)) {
                visited.add(target);
                depthMap.put(target, currentDepth + 1);
                getAllDownstream(target, visited, depthMap, currentDepth + 1);
            }
        }
    }

    private List<List<String>> findAllPaths(String source, Set<String> targets) {
        List<List<String>> allPaths = new ArrayList<>();
        
        if (targets.isEmpty()) {
            return allPaths;
        }

        try {
            AllDirectedPaths<String, DefaultEdge> pathFinder = 
                new AllDirectedPaths<>(dependencyGraph);

            for (String target : targets) {
                List<GraphPath<String, DefaultEdge>> paths = 
                    pathFinder.getAllPaths(source, target, true, appConfig.getMaxGraphDepth());
                
                for (GraphPath<String, DefaultEdge> path : paths) {
                    allPaths.add(path.getVertexList());
                }
            }
        } catch (Exception e) {
            log.warn("Error finding paths: {}", e.getMessage());
        }

        return allPaths;
    }

    private List<List<String>> detectCircularDependencies(String serviceId) {
        if (!appConfig.isEnableCircularDetection()) {
            return new ArrayList<>();
        }

        List<List<String>> cycles = new ArrayList<>();
        
        try {
            CycleDetector<String, DefaultEdge> cycleDetector = 
                new CycleDetector<>(dependencyGraph);
            
            if (cycleDetector.detectCycles()) {
                Set<String> cycleVertices = cycleDetector.findCycles();
                
                if (cycleVertices.contains(serviceId)) {
                    // Find cycles involving this service
                    for (String vertex : cycleVertices) {
                        List<List<String>> paths = findAllPaths(serviceId, Set.of(vertex));
                        List<List<String>> backPaths = findAllPaths(vertex, Set.of(serviceId));
                        
                        if (!paths.isEmpty() && !backPaths.isEmpty()) {
                            List<String> cycle = new ArrayList<>(paths.get(0));
                            cycle.addAll(backPaths.get(0));
                            cycles.add(cycle);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Error detecting circular dependencies: {}", e.getMessage());
        }

        return cycles;
    }

    private void cacheGraph() {
        try {
            DependencyGraph graph = getGraph();
            redisTemplate.opsForValue().set(GRAPH_CACHE_KEY, graph);
            redisTemplate.opsForValue().set(SERVICES_CACHE_KEY, new ArrayList<>(serviceRegistry.values()));
            log.debug("Graph cached successfully");
        } catch (Exception e) {
            log.error("Error caching graph", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadGraphFromCache() {
        try {
            DependencyGraph cached = (DependencyGraph) redisTemplate.opsForValue().get(GRAPH_CACHE_KEY);
            List<ServiceInfo> services = (List<ServiceInfo>) redisTemplate.opsForValue().get(SERVICES_CACHE_KEY);
            
            if (cached != null && services != null) {
                log.info("Loading graph from cache...");
                
                // Rebuild in-memory structures from cached data
                dependencyGraph = new DefaultDirectedGraph<>(DefaultEdge.class);
                serviceRegistry.clear();
                
                for (ServiceInfo service : services) {
                    serviceRegistry.put(service.getServiceId(), service);
                    dependencyGraph.addVertex(service.getServiceId());
                }
                
                for (GraphEdge edge : cached.getEdges()) {
                    if (dependencyGraph.containsVertex(edge.getSource()) && 
                        dependencyGraph.containsVertex(edge.getTarget())) {
                        dependencyGraph.addEdge(edge.getSource(), edge.getTarget());
                    }
                }
                
                lastUpdated = cached.getLastUpdated();
                log.info("Graph loaded from cache with {} services", dependencyGraph.vertexSet().size());
            }
        } catch (Exception e) {
            log.error("Error loading graph from cache", e);
        }
    }
}

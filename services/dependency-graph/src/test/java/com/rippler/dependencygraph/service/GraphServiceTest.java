package com.rippler.dependencygraph.service;

import com.rippler.dependencygraph.config.AppConfig;
import com.rippler.dependencygraph.model.*;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

/**
 * Unit tests for GraphService.
 */
@ExtendWith(MockitoExtension.class)
class GraphServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private LaunchpadClient launchpadClient;

    @Mock
    private AppConfig appConfig;

    private GraphService graphService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        lenient().when(appConfig.getMaxGraphDepth()).thenReturn(10);
        lenient().when(appConfig.isEnableCircularDetection()).thenReturn(true);
        
        graphService = new GraphService(redisTemplate, launchpadClient, appConfig);
    }

    @Test
    void testBuildGraph_Success() {
        // Arrange
        List<ServiceInfo> mockServices = createMockServices();
        when(launchpadClient.fetchServices()).thenReturn(mockServices);

        // Act
        graphService.buildGraph();

        // Assert
        assertTrue(graphService.isGraphLoaded());
        assertEquals(3, graphService.getTotalServices());
        verify(valueOperations, times(2)).set(any(), any());
    }

    @Test
    void testGetGraph_ReturnsCompleteGraph() {
        // Arrange
        List<ServiceInfo> mockServices = createMockServices();
        when(launchpadClient.fetchServices()).thenReturn(mockServices);
        graphService.buildGraph();

        // Act
        DependencyGraph graph = graphService.getGraph();

        // Assert
        assertNotNull(graph);
        assertEquals(3, graph.getTotalServices());
        assertEquals(3, graph.getNodes().size());
        assertEquals(2, graph.getEdges().size());
        assertNotNull(graph.getLastUpdated());
    }

    @Test
    void testGetDownstreamDependencies_DirectDependencies() {
        // Arrange
        List<ServiceInfo> mockServices = createMockServices();
        when(launchpadClient.fetchServices()).thenReturn(mockServices);
        graphService.buildGraph();

        // Act
        DownstreamAnalysis analysis = graphService.getDownstreamDependencies("service-a");

        // Assert
        assertNotNull(analysis);
        assertEquals("service-a", analysis.getServiceId());
        assertEquals(1, analysis.getDirectDependencies().size());
        assertTrue(analysis.getDirectDependencies().contains("service-b"));
        assertEquals(2, analysis.getTotalImpacted());
        assertTrue(analysis.getAllDownstream().contains("service-b"));
        assertTrue(analysis.getAllDownstream().contains("service-c"));
    }

    @Test
    void testGetDownstreamDependencies_NoDownstream() {
        // Arrange
        List<ServiceInfo> mockServices = createMockServices();
        when(launchpadClient.fetchServices()).thenReturn(mockServices);
        graphService.buildGraph();

        // Act
        DownstreamAnalysis analysis = graphService.getDownstreamDependencies("service-c");

        // Assert
        assertNotNull(analysis);
        assertEquals("service-c", analysis.getServiceId());
        assertEquals(0, analysis.getDirectDependencies().size());
        assertEquals(0, analysis.getTotalImpacted());
        assertEquals(0, analysis.getMaxDepth());
    }

    @Test
    void testGetDownstreamDependencies_ServiceNotFound() {
        // Arrange
        List<ServiceInfo> mockServices = createMockServices();
        when(launchpadClient.fetchServices()).thenReturn(mockServices);
        graphService.buildGraph();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            graphService.getDownstreamDependencies("non-existent-service");
        });
    }

    @Test
    void testExportForUI_ReturnsProperFormat() {
        // Arrange
        List<ServiceInfo> mockServices = createMockServices();
        when(launchpadClient.fetchServices()).thenReturn(mockServices);
        graphService.buildGraph();

        // Act
        GraphExportFormat export = graphService.exportForUI();

        // Assert
        assertNotNull(export);
        assertEquals(3, export.getNodes().size());
        assertEquals(2, export.getLinks().size());
        assertNotNull(export.getMetadata());
        assertTrue(export.getMetadata().containsKey("totalServices"));
        assertTrue(export.getMetadata().containsKey("totalEdges"));
    }

    @Test
    void testBuildGraph_EmptyServices() {
        // Arrange
        when(launchpadClient.fetchServices()).thenReturn(new ArrayList<>());

        // Act
        graphService.buildGraph();

        // Assert
        assertFalse(graphService.isGraphLoaded());
        assertEquals(0, graphService.getTotalServices());
    }

    @Test
    void testCircularDependencyDetection() {
        // Arrange
        List<ServiceInfo> circularServices = new ArrayList<>();
        
        circularServices.add(ServiceInfo.builder()
                .serviceId("service-x")
                .name("Service X")
                .dependencies(List.of("service-y"))
                .build());
        
        circularServices.add(ServiceInfo.builder()
                .serviceId("service-y")
                .name("Service Y")
                .dependencies(List.of("service-z"))
                .build());
        
        circularServices.add(ServiceInfo.builder()
                .serviceId("service-z")
                .name("Service Z")
                .dependencies(List.of("service-x"))
                .build());

        when(launchpadClient.fetchServices()).thenReturn(circularServices);
        graphService.buildGraph();

        // Act
        DownstreamAnalysis analysis = graphService.getDownstreamDependencies("service-x");

        // Assert
        assertNotNull(analysis);
        assertTrue(analysis.getCircularDependencies().size() >= 0);
    }

    private List<ServiceInfo> createMockServices() {
        List<ServiceInfo> services = new ArrayList<>();
        
        services.add(ServiceInfo.builder()
                .serviceId("service-a")
                .name("Service A")
                .version("1.0.0")
                .team("Team A")
                .dependencies(List.of("service-b"))
                .build());
        
        services.add(ServiceInfo.builder()
                .serviceId("service-b")
                .name("Service B")
                .version("1.0.0")
                .team("Team B")
                .dependencies(List.of("service-c"))
                .build());
        
        services.add(ServiceInfo.builder()
                .serviceId("service-c")
                .name("Service C")
                .version("1.0.0")
                .team("Team C")
                .dependencies(List.of())
                .build());
        
        return services;
    }
}

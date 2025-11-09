# Dependency Graph Service

A high-performance Java service for building and querying microservice dependency graphs. This service enables automated impact analysis by maintaining an in-memory graph of service dependencies and providing REST APIs for querying downstream impacts.

## Features

- **Real-time Dependency Graph**: Builds and maintains an in-memory directed graph of service dependencies
- **Impact Analysis**: Calculates downstream dependencies, impact scores, and dependency paths
- **Circular Dependency Detection**: Identifies and reports circular dependencies in the service mesh
- **Redis Caching**: Caches graph data for fast access and reduced load on the service registry
- **REST API**: Clean REST endpoints for integration with other Rippler services
- **UI-Friendly Export**: Exports graph data in formats optimized for visualization
- **Performance**: Sub-second query times for 100+ services

## Technology Stack

- **Java 17**: Modern Java for reliability and performance
- **Spring Boot 3.2**: Enterprise-grade framework
- **JGraphT**: Robust graph algorithms library
- **Redis**: High-performance caching
- **Maven**: Dependency management and build tool

## API Endpoints

### Get Complete Graph
```http
GET /api/v1/graph
```
Returns the complete dependency graph with all nodes and edges.

**Response:**
```json
{
  "nodes": [
    {
      "service_id": "api-gateway",
      "name": "API Gateway",
      "dependencies": ["webhook-handler"],
      "dependents": []
    }
  ],
  "edges": [
    {
      "source": "api-gateway",
      "target": "webhook-handler"
    }
  ],
  "total_services": 6,
  "last_updated": "2024-01-15T10:30:00"
}
```

### Get Downstream Dependencies
```http
GET /api/v1/graph/downstream/{service_id}
```
Returns detailed analysis of all downstream dependencies for a service.

**Response:**
```json
{
  "service_id": "api-gateway",
  "direct_dependencies": ["webhook-handler", "impact-analyzer"],
  "all_downstream": ["webhook-handler", "impact-analyzer", "llm-service", "embedding-server"],
  "max_depth": 2,
  "total_impacted": 4,
  "impact_score": 66.67,
  "dependency_paths": [
    ["api-gateway", "webhook-handler"],
    ["api-gateway", "impact-analyzer", "llm-service"]
  ],
  "circular_dependencies": []
}
```

### Export for UI Visualization
```http
GET /api/v1/graph/export
```
Returns graph data in a format optimized for UI visualization tools.

**Response:**
```json
{
  "nodes": [
    {
      "id": "api-gateway",
      "label": "API Gateway",
      "dependencies": 2,
      "dependents": 0,
      "team": "Platform",
      "version": "1.0.0"
    }
  ],
  "links": [
    {
      "source": "api-gateway",
      "target": "webhook-handler"
    }
  ],
  "metadata": {
    "totalServices": 6,
    "totalEdges": 8,
    "lastUpdated": "2024-01-15T10:30:00"
  }
}
```

### Refresh Graph
```http
POST /api/v1/graph/refresh
```
Forces a refresh of the dependency graph from the service registry.

**Response:**
```json
{
  "success": true,
  "message": "Graph refreshed successfully",
  "services_loaded": 6,
  "timestamp": "2024-01-15T10:30:00"
}
```

### Health Check
```http
GET /api/v1/health
```
Returns service health status.

**Response:**
```json
{
  "status": "healthy",
  "service": "dependency-graph-service",
  "version": "1.0.0",
  "timestamp": "2024-01-15T10:30:00",
  "redis_connected": true,
  "graph_loaded": true,
  "total_services": 6
}
```

## Configuration

Configure the service using environment variables or `application.properties`:

```properties
# Server Configuration
server.port=8006

# Redis Configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Launchpad Service Registry
launchpad.url=http://localhost:8007
launchpad.api-key=your-api-key

# Graph Configuration
graph.max-depth=10
graph.enable-circular-detection=true
graph.refresh-interval=300000

# CORS Configuration
cors.allowed-origins=http://localhost:3000,http://localhost:8080
```

## Docker Deployment

### Build Docker Image
```bash
docker build -t rippler/dependency-graph-service:latest .
```

### Run with Docker
```bash
docker run -d \
  -p 8006:8006 \
  -e REDIS_HOST=redis \
  -e LAUNCHPAD_URL=http://launchpad:8007 \
  --name dependency-graph-service \
  rippler/dependency-graph-service:latest
```

### Run with Docker Compose
The service is included in the main Rippler docker-compose.yml configuration.

```bash
docker-compose up dependency-graph
```

## Development

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Redis (for caching)

### Build
```bash
mvn clean install
```

### Run Tests
```bash
mvn test
```

### Run Locally
```bash
mvn spring-boot:run
```

Or with custom configuration:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="\
  --launchpad.url=http://localhost:8007 \
  --spring.data.redis.host=localhost"
```

## Integration with Rippler Ecosystem

### With Launchpad
The service fetches service registry data from the Rippler Launchpad service. Ensure the Launchpad service is running and accessible.

### With rippler-ui
The `/api/v1/graph/export` endpoint provides data in a format optimized for the Rippler UI's dependency graph visualization component.

### With LLM Service
The dependency graph data can be included in PR analysis contexts to help the LLM understand service relationships and downstream impacts.

Example integration:
```java
// Fetch graph for PR analysis
GraphExportFormat graph = webClient.get()
    .uri("http://dependency-graph:8006/api/v1/graph/export")
    .retrieve()
    .bodyToMono(GraphExportFormat.class)
    .block();

// Include in LLM context
String context = String.format(
    "Service dependency graph: %s services, %s dependencies",
    graph.getMetadata().get("totalServices"),
    graph.getMetadata().get("totalEdges")
);
```

## Architecture

### Graph Data Structure
- Uses JGraphT's `DefaultDirectedGraph` for efficient graph operations
- Stores service metadata in a concurrent hash map
- Provides O(1) vertex lookup and O(E) edge traversal

### Caching Strategy
- Graph data cached in Redis with configurable TTL
- Automatic cache invalidation on refresh
- Fallback to in-memory graph if Redis is unavailable

### Circular Dependency Detection
- Uses JGraphT's `CycleDetector` algorithm
- Reports all cycles involving queried service
- Configurable via `graph.enable-circular-detection`

### Performance
- Sub-second response for graphs with 100+ services
- Efficient DFS for downstream traversal
- Path finding with configurable max depth

## Testing

The service includes comprehensive unit tests covering:
- Graph building from service registry
- Downstream dependency calculation
- Circular dependency detection
- Export format generation
- Error handling and edge cases

Run tests with coverage:
```bash
mvn clean test jacoco:report
```

## Monitoring

The service exposes Spring Boot Actuator endpoints for monitoring:
- `/actuator/health` - Health check
- `/actuator/info` - Service information
- `/actuator/metrics` - Performance metrics

## API Documentation

Interactive API documentation is available at:
- Swagger UI: `http://localhost:8006/swagger-ui.html`
- OpenAPI spec: `http://localhost:8006/v3/api-docs`

## Contributing

1. Follow Java code conventions
2. Write tests for new features
3. Update documentation
4. Ensure all tests pass before submitting PR

## License

Part of the Rippler project.

# Dependency Graph Service API Documentation

## Overview
The Dependency Graph Service provides REST APIs for building, querying, and analyzing service dependency graphs within the Rippler ecosystem. It enables impact analysis by identifying downstream dependencies and calculating impact scores.

## Base URL
```
http://localhost:8006/api/v1
```

---

## Endpoints

### 1. Get Complete Dependency Graph

Retrieves the complete service dependency graph with all nodes and edges.

**Endpoint:** `GET /api/v1/graph`

**Response:** `200 OK`
```json
{
  "nodes": [
    {
      "service_id": "api-gateway",
      "name": "API Gateway",
      "dependencies": ["webhook-handler", "impact-analyzer"],
      "dependents": []
    },
    {
      "service_id": "webhook-handler",
      "name": "Webhook Handler",
      "dependencies": ["impact-analyzer", "notification-service"],
      "dependents": ["api-gateway"]
    }
  ],
  "edges": [
    {
      "source": "api-gateway",
      "target": "webhook-handler"
    },
    {
      "source": "webhook-handler",
      "target": "impact-analyzer"
    }
  ],
  "total_services": 6,
  "last_updated": "2024-11-09T10:30:00"
}
```

**Usage Example:**
```bash
curl http://localhost:8006/api/v1/graph
```

---

### 2. Get Downstream Dependencies

Retrieves detailed analysis of all downstream dependencies for a specific service, including impact scores and dependency paths.

**Endpoint:** `GET /api/v1/graph/downstream/{serviceId}`

**Path Parameters:**
- `serviceId` (string, required): The unique identifier of the service

**Response:** `200 OK`
```json
{
  "service_id": "api-gateway",
  "direct_dependencies": ["webhook-handler", "impact-analyzer"],
  "all_downstream": [
    "webhook-handler",
    "impact-analyzer",
    "llm-service",
    "embedding-server",
    "notification-service"
  ],
  "max_depth": 3,
  "total_impacted": 5,
  "impact_score": 83.33,
  "dependency_paths": [
    ["api-gateway", "webhook-handler"],
    ["api-gateway", "webhook-handler", "impact-analyzer"],
    ["api-gateway", "webhook-handler", "impact-analyzer", "llm-service"],
    ["api-gateway", "impact-analyzer"],
    ["api-gateway", "impact-analyzer", "embedding-server"]
  ],
  "circular_dependencies": []
}
```

**Error Responses:**
- `404 NOT FOUND`: Service not found
- `500 INTERNAL SERVER ERROR`: Server error

**Usage Example:**
```bash
curl http://localhost:8006/api/v1/graph/downstream/api-gateway
```

**Field Descriptions:**
- `direct_dependencies`: Immediate dependencies of the service
- `all_downstream`: All transitive dependencies (full dependency tree)
- `max_depth`: Maximum depth of dependency chain
- `total_impacted`: Total number of impacted services
- `impact_score`: Percentage of services impacted (0-100)
- `dependency_paths`: All possible paths from source to downstream services
- `circular_dependencies`: Any circular dependency chains detected

---

### 3. Export Graph for UI Visualization

Exports the dependency graph in a format optimized for UI visualization tools.

**Endpoint:** `GET /api/v1/graph/export`

**Response:** `200 OK`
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
    },
    {
      "id": "webhook-handler",
      "label": "Webhook Handler",
      "dependencies": 2,
      "dependents": 1,
      "team": "Platform",
      "version": "1.0.0"
    }
  ],
  "links": [
    {
      "source": "api-gateway",
      "target": "webhook-handler"
    },
    {
      "source": "webhook-handler",
      "target": "impact-analyzer"
    }
  ],
  "metadata": {
    "totalServices": 6,
    "totalEdges": 8,
    "lastUpdated": "2024-11-09T10:30:00"
  }
}
```

**Usage Example:**
```bash
curl http://localhost:8006/api/v1/graph/export
```

**Integration with UI:**
This format is compatible with D3.js force-directed graphs and other visualization libraries.

```javascript
// Example D3.js integration
d3.json('http://localhost:8006/api/v1/graph/export')
  .then(data => {
    const simulation = d3.forceSimulation(data.nodes)
      .force("link", d3.forceLink(data.links).id(d => d.id))
      .force("charge", d3.forceManyBody())
      .force("center", d3.forceCenter(width / 2, height / 2));
  });
```

---

### 4. Refresh Dependency Graph

Forces a refresh of the dependency graph by fetching the latest service data from the Launchpad service registry.

**Endpoint:** `POST /api/v1/graph/refresh`

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "Graph refreshed successfully",
  "services_loaded": 6,
  "timestamp": "2024-11-09T10:30:00"
}
```

**Error Response:** `500 INTERNAL SERVER ERROR`
```json
{
  "success": false,
  "message": "Failed to refresh graph: Connection refused",
  "services_loaded": 0,
  "timestamp": "2024-11-09T10:30:00"
}
```

**Usage Example:**
```bash
curl -X POST http://localhost:8006/api/v1/graph/refresh
```

**Notes:**
- The graph is automatically refreshed every 5 minutes (configurable)
- Manual refresh should be triggered after service registry updates
- Refresh is synchronous and may take a few seconds for large graphs

---

### 5. Health Check

Returns the health status of the service and its dependencies.

**Endpoint:** `GET /api/v1/health`

**Response:** `200 OK`
```json
{
  "status": "healthy",
  "service": "dependency-graph-service",
  "version": "1.0.0",
  "timestamp": "2024-11-09T10:30:00",
  "redis_connected": true,
  "graph_loaded": true,
  "total_services": 6
}
```

**Status Values:**
- `healthy`: All systems operational
- `degraded`: Some dependencies unavailable but service functional
- `unhealthy`: Critical dependencies unavailable

**Usage Example:**
```bash
curl http://localhost:8006/api/v1/health
```

---

### 6. Service Info

Returns basic information about the service.

**Endpoint:** `GET /api/v1/info`

**Response:** `200 OK`
```json
{
  "service": "dependency-graph-service",
  "version": "1.0.0",
  "description": "Dependency Graph Service for Rippler"
}
```

**Usage Example:**
```bash
curl http://localhost:8006/api/v1/info
```

---

## Integration Examples

### 1. LLM Context Generation

Include dependency graph in PR analysis context:

```python
import requests

# Fetch graph for a specific service
response = requests.get(
    f'http://localhost:8006/api/v1/graph/downstream/{service_id}'
)
analysis = response.json()

# Generate context for LLM
context = f"""
Service: {analysis['service_id']}
Direct Dependencies: {len(analysis['direct_dependencies'])}
Total Impact: {analysis['total_impacted']} services
Impact Score: {analysis['impact_score']}%

This change will affect:
{', '.join(analysis['all_downstream'])}
"""
```

### 2. UI Dashboard Integration

```typescript
// Fetch and display graph
async function loadDependencyGraph() {
  const response = await fetch('http://localhost:8006/api/v1/graph/export');
  const graphData = await response.json();
  
  // Update visualization
  renderGraph(graphData.nodes, graphData.links);
  
  // Display metadata
  displayStats({
    totalServices: graphData.metadata.totalServices,
    totalDependencies: graphData.metadata.totalEdges,
    lastUpdated: graphData.metadata.lastUpdated
  });
}
```

### 3. Impact Analysis in CI/CD

```bash
#!/bin/bash
# Check impact before deployment

SERVICE_ID="my-service"
THRESHOLD=50

ANALYSIS=$(curl -s "http://localhost:8006/api/v1/graph/downstream/$SERVICE_ID")
IMPACT_SCORE=$(echo $ANALYSIS | jq -r '.impact_score')

if (( $(echo "$IMPACT_SCORE > $THRESHOLD" | bc -l) )); then
  echo "High impact deployment detected: $IMPACT_SCORE%"
  echo "Impacted services: $(echo $ANALYSIS | jq -r '.total_impacted')"
  echo "Requiring additional approval..."
  exit 1
fi
```

---

## Error Handling

All endpoints follow standard HTTP status codes:

- `200 OK`: Request successful
- `404 NOT FOUND`: Resource not found
- `500 INTERNAL SERVER ERROR`: Server error

Error responses include a message describing the issue:

```json
{
  "timestamp": "2024-11-09T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Service not found: non-existent-service",
  "path": "/api/v1/graph/downstream/non-existent-service"
}
```

---

## Performance Considerations

- **Graph Building**: O(V + E) where V = services, E = dependencies
- **Downstream Query**: O(V + E) worst case, typically much faster
- **Caching**: All queries use Redis cache with 1-hour TTL
- **Response Time**: Sub-second for graphs with 100+ services

**Optimization Tips:**
1. Use `/graph/export` for UI instead of `/graph` (lighter payload)
2. Cache results on the client side
3. Use WebSocket connections for real-time updates (coming soon)
4. Batch multiple queries if possible

---

## Rate Limiting

Currently no rate limiting is enforced, but recommendations:
- Refresh endpoint: Max 10 requests/minute
- Query endpoints: Max 100 requests/minute

---

## Authentication

Currently, the service does not require authentication for read operations. The `POST /graph/refresh` endpoint may require an API key in production:

```bash
curl -X POST \
  -H "X-API-Key: your-api-key" \
  http://localhost:8006/api/v1/graph/refresh
```

---

## Monitoring Endpoints

Spring Boot Actuator endpoints are available:

- `/actuator/health` - Detailed health information
- `/actuator/metrics` - Service metrics
- `/actuator/info` - Application info

Access via: `http://localhost:8006/actuator/health`

---

## Support

For issues or questions:
- GitHub Issues: [rippler/issues](https://github.com/Citi-Rippler/rippler/issues)
- Documentation: [rippler/docs](https://github.com/Citi-Rippler/rippler/tree/main/docs)

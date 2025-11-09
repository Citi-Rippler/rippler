# Dependency Graph Service - Integration Guide

## Overview
This guide explains how to integrate the Dependency Graph Service with other Rippler services, particularly rippler-launchpad, rippler-ui, and the LLM service for impact analysis.

## Architecture

```
┌─────────────────┐
│  Launchpad      │  (Service Registry)
│  Service        │
└────────┬────────┘
         │ HTTP GET /api/v1/services
         ↓
┌─────────────────┐     ┌─────────────┐
│  Dependency     │────→│   Redis     │  (Cache)
│  Graph Service  │     └─────────────┘
└────────┬────────┘
         │
         ├──→ REST API (Port 8006)
         │
         ├──→ rippler-ui (Visualization)
         │
         └──→ LLM Service (Impact Analysis Context)
```

## Integration with Launchpad (Service Registry)

The Dependency Graph Service fetches service definitions from the Launchpad service.

### Launchpad Expected Response Format

The service expects Launchpad to return an array of service definitions:

```json
[
  {
    "service_id": "api-gateway",
    "name": "API Gateway",
    "version": "1.0.0",
    "team": "Platform",
    "repository": "https://github.com/org/api-gateway",
    "dependencies": ["webhook-handler", "impact-analyzer"],
    "metadata": {
      "language": "Java",
      "owner": "platform-team@example.com"
    }
  }
]
```

### Required Fields
- `service_id` (string): Unique identifier for the service
- `name` (string): Human-readable service name
- `dependencies` (array of strings): List of service IDs this service depends on

### Optional Fields
- `version` (string): Service version
- `team` (string): Owning team
- `repository` (string): Source code repository URL
- `metadata` (object): Additional metadata

### Launchpad Configuration

Set in the Dependency Graph Service:

```properties
launchpad.url=http://localhost:8007
launchpad.api-key=your-api-key
```

Or via environment variables:
```bash
LAUNCHPAD_URL=http://launchpad:8007
LAUNCHPAD_API_KEY=secret-key
```

### Mock Data Fallback

If Launchpad is unavailable, the service uses mock data for development:
- 6 sample services (api-gateway, webhook-handler, impact-analyzer, etc.)
- Sample dependency relationships
- Enables development without full infrastructure

## Integration with rippler-ui

The Dependency Graph Service provides graph data in a format optimized for UI visualization.

### Recommended Flow

1. **Initial Load**: Fetch graph when dashboard loads
```typescript
const response = await fetch('http://localhost:8006/api/v1/graph/export');
const graphData = await response.json();
```

2. **Render Visualization**: Use D3.js, Cytoscape.js, or similar
```typescript
// D3.js example
const simulation = d3.forceSimulation(graphData.nodes)
  .force("link", d3.forceLink(graphData.links).id(d => d.id))
  .force("charge", d3.forceManyBody())
  .force("center", d3.forceCenter(width / 2, height / 2));
```

3. **Interactive Details**: Fetch detailed analysis on node click
```typescript
async function showServiceDetails(serviceId: string) {
  const response = await fetch(
    `http://localhost:8006/api/v1/graph/downstream/${serviceId}`
  );
  const analysis = await response.json();
  
  displayPanel({
    service: serviceId,
    directDeps: analysis.direct_dependencies,
    impactScore: analysis.impact_score,
    totalImpacted: analysis.total_impacted,
    paths: analysis.dependency_paths
  });
}
```

### UI Components Recommendations

#### 1. Graph Visualization Component
```typescript
interface GraphVisualizationProps {
  graphData: GraphExportFormat;
  onNodeClick: (serviceId: string) => void;
  highlightServices?: string[];
}
```

Features:
- Interactive force-directed graph
- Node size based on number of dependencies
- Color coding by team or impact level
- Zoom and pan capabilities

#### 2. Service Detail Panel
```typescript
interface ServiceDetailProps {
  serviceId: string;
  analysis: DownstreamAnalysis;
}
```

Display:
- Service metadata (name, version, team)
- Direct dependencies list
- Total impact statistics
- Impact score visualization
- Dependency path tree

#### 3. Impact Dashboard
```typescript
interface ImpactDashboardProps {
  services: ServiceInfo[];
  selectedService?: string;
}
```

Shows:
- Top 10 most impactful services
- Services with circular dependencies
- Orphaned services (no dependencies or dependents)
- Recent graph changes

### Example: Flutter/Dart Integration

```dart
class DependencyGraphService {
  final String baseUrl;
  
  DependencyGraphService(this.baseUrl);
  
  Future<GraphExportFormat> fetchGraph() async {
    final response = await http.get(
      Uri.parse('$baseUrl/api/v1/graph/export')
    );
    
    if (response.statusCode == 200) {
      return GraphExportFormat.fromJson(
        jsonDecode(response.body)
      );
    }
    throw Exception('Failed to load graph');
  }
  
  Future<DownstreamAnalysis> getDownstream(String serviceId) async {
    final response = await http.get(
      Uri.parse('$baseUrl/api/v1/graph/downstream/$serviceId')
    );
    
    if (response.statusCode == 200) {
      return DownstreamAnalysis.fromJson(
        jsonDecode(response.body)
      );
    }
    throw Exception('Failed to load analysis');
  }
}
```

## Integration with LLM Service for Impact Analysis

The dependency graph provides crucial context for LLM-based PR impact analysis.

### Use Case: PR Impact Analysis

When a PR is created, include dependency graph context:

```python
# Fetch dependency analysis for changed service
service_id = extract_service_from_pr(pr)
analysis = requests.get(
    f'http://dependency-graph:8006/api/v1/graph/downstream/{service_id}'
).json()

# Build context for LLM
context = f"""
Service: {service_id}

Dependency Analysis:
- Direct Dependencies: {len(analysis['direct_dependencies'])}
- Total Downstream Services: {analysis['total_impacted']}
- Impact Score: {analysis['impact_score']}%
- Maximum Dependency Depth: {analysis['max_depth']}

Services That Will Be Affected:
{', '.join(analysis['all_downstream'])}

Critical Paths:
{format_paths(analysis['dependency_paths'][:5])}  # Top 5 paths

Circular Dependencies Detected:
{format_circular(analysis['circular_dependencies'])}
"""

# Send to LLM with PR diff
llm_response = llm_service.analyze(
    pr_diff=pr.diff,
    dependency_context=context,
    service_metadata=get_service_metadata(service_id)
)
```

### LLM Prompt Template

```python
IMPACT_ANALYSIS_PROMPT = """
You are analyzing a pull request for the {service_name} service.

DEPENDENCY CONTEXT:
{dependency_context}

CHANGES IN THIS PR:
{pr_diff}

Please analyze:
1. Which downstream services are most likely to be affected?
2. What are the potential breaking changes?
3. Which integration tests should be run?
4. What are the deployment risks?
5. Who should be notified for review?

Provide a structured analysis with severity levels (LOW/MEDIUM/HIGH/CRITICAL).
"""
```

### Advanced: Risk Scoring

Combine graph metrics with code analysis:

```python
def calculate_risk_score(service_id: str, pr_changes: dict) -> float:
    # Get graph analysis
    analysis = fetch_downstream_analysis(service_id)
    
    # Base risk from impact
    graph_risk = analysis['impact_score'] / 100.0  # 0-1 scale
    
    # Adjust for change type
    change_multiplier = {
        'breaking_api': 2.0,
        'database_schema': 1.8,
        'configuration': 1.5,
        'bug_fix': 0.8,
        'documentation': 0.2
    }
    
    code_risk = change_multiplier.get(pr_changes['type'], 1.0)
    
    # Adjust for circular dependencies
    circular_penalty = 1.5 if analysis['circular_dependencies'] else 1.0
    
    # Calculate final risk
    risk = graph_risk * code_risk * circular_penalty
    
    return min(risk, 1.0)  # Cap at 1.0
```

## Real-time Updates

### WebSocket Support (Future Enhancement)

For real-time graph updates:

```typescript
const ws = new WebSocket('ws://localhost:8006/ws/graph');

ws.onmessage = (event) => {
  const update = JSON.parse(event.data);
  
  switch(update.type) {
    case 'SERVICE_ADDED':
      addNode(update.service);
      break;
    case 'SERVICE_REMOVED':
      removeNode(update.service_id);
      break;
    case 'DEPENDENCY_CHANGED':
      updateEdges(update.changes);
      break;
    case 'GRAPH_REFRESHED':
      reloadGraph();
      break;
  }
};
```

### Polling Strategy (Current)

For now, implement polling with smart refresh:

```typescript
class GraphPoller {
  private lastUpdated: Date | null = null;
  
  async pollForUpdates() {
    const response = await fetch('http://localhost:8006/api/v1/graph');
    const graph = await response.json();
    
    if (!this.lastUpdated || 
        new Date(graph.last_updated) > this.lastUpdated) {
      this.lastUpdated = new Date(graph.last_updated);
      this.onGraphUpdated(graph);
    }
  }
  
  startPolling(intervalMs: number = 30000) {
    setInterval(() => this.pollForUpdates(), intervalMs);
  }
}
```

## Error Handling

### Client-Side Best Practices

```typescript
async function fetchGraphWithRetry(
  maxRetries: number = 3
): Promise<DependencyGraph> {
  for (let i = 0; i < maxRetries; i++) {
    try {
      const response = await fetch(
        'http://localhost:8006/api/v1/graph',
        { timeout: 5000 }
      );
      
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }
      
      return await response.json();
      
    } catch (error) {
      if (i === maxRetries - 1) {
        // Last retry failed
        return this.getFromLocalCache() ?? this.getEmptyGraph();
      }
      
      // Exponential backoff
      await sleep(Math.pow(2, i) * 1000);
    }
  }
}
```

### Graceful Degradation

```typescript
interface GraphState {
  data: DependencyGraph | null;
  loading: boolean;
  error: Error | null;
  cached: boolean;
}

function GraphComponent() {
  const [state, setState] = useState<GraphState>({
    data: null,
    loading: true,
    error: null,
    cached: false
  });
  
  useEffect(() => {
    fetchGraph()
      .then(data => setState({ data, loading: false, error: null, cached: false }))
      .catch(error => {
        const cached = getFromCache();
        setState({
          data: cached,
          loading: false,
          error,
          cached: !!cached
        });
      });
  }, []);
  
  if (state.error && !state.cached) {
    return <ErrorMessage error={state.error} />;
  }
  
  if (state.loading) {
    return <LoadingSpinner />;
  }
  
  return (
    <>
      {state.cached && <CacheWarning />}
      <GraphVisualization data={state.data} />
    </>
  );
}
```

## Performance Optimization

### Caching Strategy

**Client-Side:**
```typescript
const CACHE_KEY = 'rippler:graph:cache';
const CACHE_TTL = 5 * 60 * 1000; // 5 minutes

function cacheGraph(graph: DependencyGraph) {
  localStorage.setItem(CACHE_KEY, JSON.stringify({
    data: graph,
    timestamp: Date.now()
  }));
}

function getCachedGraph(): DependencyGraph | null {
  const cached = localStorage.getItem(CACHE_KEY);
  if (!cached) return null;
  
  const { data, timestamp } = JSON.parse(cached);
  
  if (Date.now() - timestamp > CACHE_TTL) {
    return null; // Expired
  }
  
  return data;
}
```

**Backend:**
- Redis cache with 1-hour TTL
- Automatic refresh every 5 minutes
- Manual refresh on demand via POST /graph/refresh

### Request Batching

For fetching multiple service analyses:

```typescript
async function fetchMultipleAnalyses(
  serviceIds: string[]
): Promise<Map<string, DownstreamAnalysis>> {
  const results = await Promise.all(
    serviceIds.map(id => 
      fetch(`http://localhost:8006/api/v1/graph/downstream/${id}`)
        .then(r => r.json())
    )
  );
  
  return new Map(
    serviceIds.map((id, i) => [id, results[i]])
  );
}
```

## Monitoring & Alerting

### Health Check Integration

```typescript
async function checkServiceHealth(): Promise<HealthStatus> {
  try {
    const response = await fetch(
      'http://localhost:8006/api/v1/health',
      { timeout: 3000 }
    );
    
    const health = await response.json();
    
    return {
      available: true,
      status: health.status,
      details: {
        redisConnected: health.redis_connected,
        graphLoaded: health.graph_loaded,
        totalServices: health.total_services
      }
    };
  } catch (error) {
    return {
      available: false,
      status: 'unhealthy',
      error: error.message
    };
  }
}
```

### Metrics to Monitor

1. **Graph Metrics:**
   - Total services in graph
   - Total dependencies
   - Average dependencies per service
   - Services with circular dependencies
   - Orphaned services

2. **Performance Metrics:**
   - Query response time (p50, p95, p99)
   - Cache hit rate
   - Graph refresh duration
   - Launchpad fetch time

3. **Error Metrics:**
   - Failed graph builds
   - Launchpad connection errors
   - Redis connection errors
   - Invalid service data

## Security Considerations

### API Authentication (Production)

Add API key validation:

```java
@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        
        String apiKey = request.getHeader("X-API-Key");
        
        if (!isValidApiKey(apiKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        filterChain.doFilter(request, response);
    }
}
```

### CORS Configuration

Update for production domains:

```properties
cors.allowed-origins=https://rippler.example.com,https://ui.rippler.example.com
```

## Troubleshooting

### Common Issues

**Issue: Graph is empty**
- Check Launchpad service is running
- Verify LAUNCHPAD_URL is correct
- Check logs for connection errors
- Try manual refresh: `POST /api/v1/graph/refresh`

**Issue: Slow query performance**
- Check Redis connection
- Verify cache is being used
- Check graph size (> 1000 services may need optimization)
- Consider increasing Redis memory

**Issue: Circular dependencies detected**
- Review service definitions in Launchpad
- Check for bidirectional dependencies
- Use `/graph/downstream/{id}` to see circular paths
- Update service architecture to break cycles

## Summary

The Dependency Graph Service is designed to integrate seamlessly with:
- **Launchpad**: For service registry data
- **rippler-ui**: For visualization and dashboards
- **LLM Service**: For intelligent PR impact analysis

Key integration points:
1. REST API for all operations
2. Standardized JSON formats
3. Redis caching for performance
4. Health checks for monitoring
5. Comprehensive error handling

For questions or issues, refer to the API documentation or create an issue in the repository.

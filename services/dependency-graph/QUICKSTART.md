# Quick Start Guide - Dependency Graph Service

## Prerequisites
- Java 17+
- Maven 3.6+
- Docker & Docker Compose (for Redis)
- Redis running on port 6379

## Option 1: Run with Docker Compose (Recommended)

From the main Rippler directory:

```bash
# Start only Redis and Dependency Graph service
docker-compose up redis dependency-graph

# Or start all services
docker-compose up
```

The service will be available at: `http://localhost:8006`

## Option 2: Run Locally (Development)

### 1. Start Redis
```bash
docker run -d -p 6379:6379 redis:7-alpine
```

### 2. Build and Run the Service
```bash
cd services/dependency-graph

# Build
mvn clean package -DskipTests

# Run
java -jar target/dependency-graph-service-1.0.0.jar

# Or use Maven
mvn spring-boot:run
```

### 3. Verify It's Running
```bash
curl http://localhost:8006/api/v1/health
```

Expected response:
```json
{
  "status": "healthy",
  "service": "dependency-graph-service",
  "version": "1.0.0",
  "redis_connected": true,
  "graph_loaded": true,
  "total_services": 6
}
```

## Quick Test

### 1. Get the Complete Graph
```bash
curl http://localhost:8006/api/v1/graph | jq
```

### 2. Get Downstream Dependencies
```bash
curl http://localhost:8006/api/v1/graph/downstream/api-gateway | jq
```

### 3. Export for UI
```bash
curl http://localhost:8006/api/v1/graph/export | jq
```

### 4. Refresh Graph
```bash
curl -X POST http://localhost:8006/api/v1/graph/refresh | jq
```

## Development Workflow

### Running Tests
```bash
mvn test
```

### Building Docker Image
```bash
docker build -t rippler/dependency-graph:latest .
```

### Hot Reload Development
```bash
# Maven with auto-reload
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
```

### Debug Mode
```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 \
  -jar target/dependency-graph-service-1.0.0.jar
```

Then connect your IDE debugger to port 5005.

## Configuration

### Environment Variables
```bash
export REDIS_HOST=localhost
export REDIS_PORT=6379
export LAUNCHPAD_URL=http://localhost:8007
export LAUNCHPAD_API_KEY=your-key
```

### application.properties
Located at `src/main/resources/application.properties`

Key settings:
```properties
server.port=8006
spring.data.redis.host=localhost
launchpad.url=http://localhost:8007
graph.max-depth=10
```

## Troubleshooting

### Service Won't Start
1. Check Java version: `java -version` (needs 17+)
2. Check port 8006 is free: `lsof -i :8006`
3. Check Redis is running: `redis-cli ping`

### Graph is Empty
1. Check Launchpad is running (or use mock data)
2. Manual refresh: `curl -X POST http://localhost:8006/api/v1/graph/refresh`
3. Check logs for errors

### Redis Connection Failed
1. Start Redis: `docker run -d -p 6379:6379 redis:7-alpine`
2. Check Redis connection: `redis-cli ping`
3. Verify REDIS_HOST and REDIS_PORT

## Next Steps

1. Read the [API Documentation](API.md)
2. Check [Integration Guide](INTEGRATION.md) for UI and LLM integration
3. Review [Architecture Documentation](README.md)
4. Explore the test suite in `src/test/java`

## Common Use Cases

### Use Case 1: Find Impact of Changing a Service
```bash
SERVICE_ID="api-gateway"
curl http://localhost:8006/api/v1/graph/downstream/$SERVICE_ID \
  | jq '{impact_score, total_impacted, all_downstream}'
```

### Use Case 2: Get Graph for Visualization
```bash
curl http://localhost:8006/api/v1/graph/export > graph.json
# Open graph.json in your UI application
```

### Use Case 3: Monitor Graph Changes
```bash
# Get initial state
curl http://localhost:8006/api/v1/graph | jq '.last_updated' > last_update.txt

# Later, check for updates
LAST=$(cat last_update.txt)
CURRENT=$(curl -s http://localhost:8006/api/v1/graph | jq -r '.last_updated')

if [ "$LAST" != "$CURRENT" ]; then
  echo "Graph has been updated!"
  # Refresh your UI
fi
```

## Performance Tips

1. **Cache Results**: Graph data is cached in Redis for 1 hour
2. **Use Export Endpoint**: `/graph/export` returns smaller payloads than `/graph`
3. **Batch Queries**: Query multiple services in parallel if needed
4. **Monitor Health**: Regular health checks ensure service reliability

## Support

- **Issues**: [GitHub Issues](https://github.com/Citi-Rippler/rippler/issues)
- **Documentation**: See README.md, API.md, and INTEGRATION.md
- **Team**: Contact the Platform team

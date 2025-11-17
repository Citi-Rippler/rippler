---
sidebar_position: 10
---

# Services

Rippler is built as a microservice architecture, with each service handling a specific responsibility in the impact analysis pipeline. This section provides detailed documentation for each service.

## Service Architecture

The Rippler system consists of the following services:

### Core Services

- **[API Gateway](./api-gateway.md)** - Unified API routing and service discovery with Eureka
- **[Webhook Handler](./launchpad.md)** - Processes GitHub webhooks and triggers analysis
- **[Impact Analyzer](./launchpad.md)** - Orchestrates the impact analysis workflow
- **[LLM Service](./llm-service.md)** - AI-powered code change analysis and report generation
- **[Dependency Graph Engine](./dependency-graph.md)** - Builds and queries service dependency graphs
- **[Notification Service](./launchpad.md)** - Handles email and GitHub notifications

### Authentication & Authorization

- **[Auth Service](./auth-service.md)** - Role-Based Access Control (RBAC) and permission management
- **[Audit Service](./audit-service.md)** - Centralized audit logging for authentication and authorization events

### UI Services

- **[Rippler UI](./rippler-ui.md)** - Flutter-based web and desktop interface

## Service Communication

```mermaid
graph LR
    GH[GitHub] --> WH[Webhook Handler]
    WH --> IA[Impact Analyzer]
    IA --> DG[Dependency Graph]
    IA --> LLM[LLM Service]
    IA --> NS[Notification Service]
    UI[Rippler UI] --> AG[API Gateway]
    AG --> IA
    AG --> DG
```

## Common Patterns

All services follow these common patterns:

### Health Checks
Each service exposes a health endpoint:
```
GET /health or /actuator/health
```

### API Versioning
All REST APIs use versioning:
```
/api/v1/...
```

### Service Discovery
Services register with Eureka for dynamic discovery:
- Service ID
- Host and port
- Health check URL
- Metadata

### Configuration
Services use environment variables for configuration:
- `SERVICE_NAME` - Service identifier
- `PORT` - Service port
- `EUREKA_URL` - Service registry URL
- Service-specific configuration

## Development

### Running Individual Services

Each service can be run independently for development:

```bash
# Using Docker Compose
make dev-api-gateway
make dev-analyzer
make dev-graph

# Or run specific service
docker-compose up <service-name>
```

### Local Development

For local development without Docker:

1. Navigate to the service directory
2. Install dependencies
3. Configure environment variables
4. Run the service

See individual service documentation for specific instructions.

## Service Ports

Default ports for local development:

| Service | Port | URL |
|---------|------|-----|
| API Gateway | 18000 | http://localhost:18000 |
| Embedding Server | 18001 | http://localhost:18001 |
| LLM Service | 18002 | http://localhost:18002 |
| Impact Analyzer | 18003 | http://localhost:18003 |
| Notification Service | 18004 | http://localhost:18004 |
| Webhook Handler | 18005 | http://localhost:18005 |
| Dependency Graph | 18006 | http://localhost:18006 |
| Launchpad | 18007 | http://localhost:18007 |
| Auth Service | 18008 | http://localhost:18008 |
| Documentation | 18009 | http://localhost:18009 |
| Audit Service | 18011 | http://localhost:18011 |
| Keycloak | 8080 | http://localhost:8080 |

## Next Steps

- Explore individual service documentation in this section
- Learn about [service-to-service communication](./api-gateway.md#routing)
- Understand the [dependency graph](./dependency-graph.md)
- See [API examples](./api-gateway.md#api-reference)

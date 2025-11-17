# Rippler Architecture - Visual Preview (Mermaid)

This file provides a quick text-based preview of the system architecture using Mermaid.
For the full interactive diagram, open `system-overview.drawio` in draw.io.

## System Architecture Diagram

```mermaid
graph TB
    subgraph External["🌐 External Layer"]
        Client["Client/Browser<br/>(Rippler UI)"]
        GitHub["GitHub<br/>Webhooks"]
    end

    subgraph Gateway["🚪 API Gateway Layer"]
        APIGateway["API Gateway<br/>:18005<br/>(Routing, Auth)"]
    end

    subgraph Discovery["🔍 Service Discovery"]
        Eureka["Eureka Server<br/>:18761<br/>(Service Registry)"]
    end

    subgraph Auth["🔐 Authentication"]
        Keycloak["Keycloak SSO<br/>:18004<br/>(Identity Provider)"]
    end

    subgraph Services["⚙️ Core Microservices"]
        AuthSvc["Auth Service<br/>:18001<br/>(RBAC)"]
        AuditSvc["Audit Service<br/>:18003<br/>(Logging)"]
        Launchpad["Launchpad<br/>:18007<br/>(Core Logic)"]
        DepGraph["Dependency Graph<br/>:18006<br/>(Graph Engine)"]
        LLM["LLM Service<br/>(AI Analysis)"]
        UI["Rippler UI<br/>:18000<br/>(Next.js)"]
        Docs["Documentation<br/>:18009<br/>(Docusaurus)"]
        PgAdmin["PgAdmin<br/>:18010<br/>(DB Admin)"]
    end

    subgraph Data["💾 Data & Cache Layer"]
        Postgres[("PostgreSQL<br/>:5432<br/>(Database)")]
        Redis[("Redis<br/>:6379<br/>(Cache)")]
    end

    %% External to Gateway
    Client -->|HTTP/WS Requests| APIGateway
    GitHub -->|Webhook Events| APIGateway

    %% Gateway to Infrastructure
    APIGateway -.->|Service Discovery| Eureka
    APIGateway -->|JWT Validation| Keycloak

    %% Gateway to Services
    APIGateway -->|Route| AuthSvc
    APIGateway -->|Route| AuditSvc
    APIGateway -->|Route| Launchpad
    APIGateway -->|Route| DepGraph

    %% Service Registration
    AuthSvc -.->|Register| Eureka
    AuditSvc -.->|Register| Eureka
    Launchpad -.->|Register| Eureka
    DepGraph -.->|Register| Eureka

    %% Service to Service
    Launchpad -->|Call| DepGraph
    Launchpad -->|Call| LLM
    Launchpad -->|Check Permissions| AuthSvc
    DepGraph -.->|Callback| Launchpad

    %% Services to Audit
    AuthSvc -->|Log Activity| AuditSvc
    Launchpad -->|Log Activity| AuditSvc

    %% UI to Gateway
    UI -->|API Calls| APIGateway

    %% Services to Database
    AuthSvc -->|Read/Write| Postgres
    AuditSvc -->|Read/Write| Postgres
    Launchpad -->|Read/Write| Postgres
    DepGraph -->|Read/Write| Postgres

    %% Services to Cache
    APIGateway -->|Sessions| Redis
    AuthSvc -->|Cache| Redis
    LLM -->|Cache| Redis

    %% Admin Tools
    PgAdmin -.->|Admin| Postgres

    classDef external fill:#d5e8d4,stroke:#82b366
    classDef gateway fill:#1ba1e2,stroke:#006EAF,color:#fff
    classDef discovery fill:#f0a30a,stroke:#BD7000
    classDef auth fill:#fa6800,stroke:#C73500
    classDef service fill:#0050ef,stroke:#001DBC,color:#fff
    classDef data fill:#e51400,stroke:#B20000,color:#fff
    classDef cache fill:#d80073,stroke:#A50040,color:#fff

    class Client,GitHub external
    class APIGateway gateway
    class Eureka discovery
    class Keycloak auth
    class AuthSvc,AuditSvc,Launchpad,DepGraph,LLM,UI service
    class Postgres data
    class Redis cache
```

## Data Flow Sequences

### 1. Client Request Flow
```mermaid
sequenceDiagram
    participant C as Client
    participant AG as API Gateway
    participant K as Keycloak
    participant E as Eureka
    participant S as Service
    participant DB as PostgreSQL

    C->>AG: HTTP Request + JWT
    AG->>K: Validate JWT
    K-->>AG: JWT Valid + Claims
    AG->>E: Discover Service
    E-->>AG: Service Location
    AG->>S: Forward Request + User Headers
    S->>DB: Query/Update Data
    DB-->>S: Data Response
    S-->>AG: Service Response
    AG-->>C: HTTP Response
```

### 2. GitHub Webhook Flow
```mermaid
sequenceDiagram
    participant GH as GitHub
    participant AG as API Gateway
    participant LP as Launchpad
    participant DG as Dep Graph
    participant LLM as LLM Service
    participant AU as Audit Service
    participant DB as PostgreSQL

    GH->>AG: Webhook (PR Event)
    AG->>LP: Route to Launchpad
    LP->>AU: Log Webhook Receipt
    LP->>DG: Get Affected Services
    DG-->>LP: Dependency List
    LP->>LLM: Analyze Code Changes
    LLM-->>LP: Impact Analysis
    LP->>DB: Store Analysis Results
    LP->>AU: Log Analysis Complete
    LP->>GH: Post PR Comment
```

### 3. Service Discovery Flow
```mermaid
sequenceDiagram
    participant S as Service
    participant E as Eureka
    participant AG as API Gateway

    Note over S,E: Service Startup
    S->>E: Register Service
    E-->>S: Registration Confirmed
    
    loop Every 30s
        S->>E: Send Heartbeat
        E-->>S: ACK
    end

    Note over AG,E: Client Request
    AG->>E: Lookup Service
    E-->>AG: Service Instances
    AG->>S: Load Balanced Request
```

## Component Interaction Matrix

| Component | Postgres | Redis | Eureka | Keycloak | Other Services |
|-----------|----------|-------|--------|----------|----------------|
| API Gateway | ❌ | ✅ Sessions | ✅ Discovery | ✅ Auth | ✅ Routes all |
| Auth Service | ✅ RBAC Data | ✅ Cache | ✅ Register | ❌ | ➡️ Audit |
| Audit Service | ✅ Logs | ❌ | ✅ Register | ❌ | ⬅️ All services |
| Launchpad | ✅ Repos | ❌ | ✅ Register | ❌ | ➡️ Dep Graph, LLM, Auth |
| Dep Graph | ✅ Graph Data | ❌ | ✅ Register | ❌ | ↔️ Launchpad |
| LLM Service | ❌ | ✅ Cache | ❌ | ❌ | ⬅️ Launchpad |
| Rippler UI | ❌ | ❌ | ❌ | ❌ | ➡️ API Gateway |

Legend:
- ✅ Direct integration
- ❌ No integration
- ➡️ Outbound calls
- ⬅️ Inbound calls
- ↔️ Bidirectional

## Port Reference

| Service | External Port | Internal Port | Protocol |
|---------|--------------|---------------|----------|
| API Gateway | 18005 | 8080 | HTTP/WS |
| Auth Service | 18001 | 8008 | HTTP |
| Audit Service | 18003 | 8011 | HTTP |
| Launchpad | 18007 | 8007 | HTTP |
| Dep Graph Engine | 18006 | 8006 | HTTP |
| Rippler UI | 18000 | 18000 | HTTP |
| Documentation | 18009 | 18009 | HTTP |
| PgAdmin | 18010 | 80 | HTTP |
| Keycloak | 18004 | 8080 | HTTP |
| Eureka | 18761 | 8761 | HTTP |
| PostgreSQL | 5432 | 5432 | TCP |
| Redis | 6379 | 6379 | TCP |
| LLM Service | (host network) | - | HTTP |

## Technology Summary

```mermaid
mindmap
  root((Rippler))
    Frontend
      Next.js
      React
      WebSocket
    Backend
      Spring Boot
      FastAPI
      Java 17
      Python 3.11
    Infrastructure
      Docker
      Docker Compose
      Nginx
    Data
      PostgreSQL
      Redis
      Flyway
    Security
      Keycloak
      JWT
      RBAC
    AI/ML
      OpenAI
      Anthropic
      Ollama
    Discovery
      Eureka
      Spring Cloud
```

## Quick Start Architecture Validation

To verify the architecture is working correctly:

```bash
# 1. Check all services are running
docker-compose ps

# 2. Verify Eureka registration
curl http://localhost:18761/eureka/apps

# 3. Check API Gateway health
curl http://localhost:18005/actuator/health

# 4. Test service discovery through gateway
curl http://localhost:18005/api/v1/repositories

# 5. Verify database connectivity
docker-compose exec postgres psql -U rippler -c "SELECT version();"

# 6. Check Redis cache
docker-compose exec redis redis-cli PING
```

## Architecture Decisions Records

### ADR-001: Microservices Architecture
**Status**: Accepted
**Decision**: Use microservices architecture with service discovery
**Rationale**: Allows independent scaling, deployment, and development of services

### ADR-002: API Gateway Pattern
**Status**: Accepted
**Decision**: Single API Gateway as entry point for all client requests
**Rationale**: Centralized auth, routing, and cross-cutting concerns

### ADR-003: Service Discovery with Eureka
**Status**: Accepted
**Decision**: Netflix Eureka for service registry
**Rationale**: Mature, battle-tested, integrates well with Spring ecosystem

### ADR-004: JWT-based Authentication
**Status**: Accepted
**Decision**: Keycloak for SSO with JWT tokens
**Rationale**: Industry standard, supports RBAC, easy integration

### ADR-005: PostgreSQL for Primary Storage
**Status**: Accepted
**Decision**: PostgreSQL as primary database for all services
**Rationale**: ACID compliance, JSON support, robust ecosystem

---

**Note**: This Mermaid preview is a simplified representation. For the complete, detailed architecture diagram with all connections and styling, open `system-overview.drawio` in [diagrams.net](https://app.diagrams.net/).

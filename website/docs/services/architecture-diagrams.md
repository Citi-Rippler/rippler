---
sidebar_position: 1
---

# Service Architecture Diagrams

This page provides access to detailed architecture diagrams for each Rippler microservice. These diagrams complement the [system overview architecture](../architecture.md) by showing the internal structure of individual services.

## Why Service Architecture Diagrams?

Service architecture diagrams help you:

- **Understand Internal Structure** - See how each service is organized internally
- **Identify Integration Points** - Understand how services communicate with databases, caches, and other services
- **Plan Changes** - Use diagrams as a reference when modifying service architecture
- **Onboard Developers** - Help new team members understand service internals quickly
- **Document Decisions** - Keep architecture decisions visible and accessible

## How to View Diagrams

All diagrams are created using [diagrams.net](https://app.diagrams.net/) (formerly draw.io) and stored as `.drawio` files in the repository. You have several options for viewing them:

### Option 1: Online Viewer (Easiest)
1. Visit [diagrams.net](https://app.diagrams.net/)
2. Click **"Open Existing Diagram"**
3. Navigate to the diagram file in your local repository at `/docs/architecture/services/`
4. View and interact with the diagram

### Option 2: VS Code Extension (For Developers)
1. Install the [Draw.io Integration extension](https://marketplace.visualstudio.com/items?itemName=hediet.vscode-drawio) in VS Code
2. Open any `.drawio` file from the repository
3. The diagram opens directly in VS Code with full editing capabilities

### Option 3: Desktop Application
1. Download [diagrams.net Desktop](https://github.com/jgraph/drawio-desktop/releases)
2. Install the application for your operating system
3. Open `.drawio` files directly from your file manager

## Available Service Diagrams

### Core Services

#### 🌐 API Gateway
**File:** `/docs/architecture/services/api-gateway.drawio`

Shows the API Gateway and Eureka service discovery architecture, including:
- Request routing through Spring Cloud Gateway
- Service registration and discovery with Eureka
- Load balancing mechanisms
- Health monitoring and actuator endpoints
- Integration with downstream microservices

[View Documentation](./api-gateway.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/api-gateway.drawio)

---

#### 🔐 Auth Service
**File:** `/docs/architecture/services/auth-service.drawio`

Illustrates the Role-Based Access Control (RBAC) architecture, including:
- REST API endpoints for role and permission management
- Permission checking with pattern matching
- Redis caching layer (10-minute TTL)
- PostgreSQL database schema
- Keycloak JWT validation integration
- Flyway database migrations

[View Documentation](./auth-service.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/auth-service.drawio)

---

#### 📋 Audit Service
**File:** `/docs/architecture/services/audit-service.drawio`

Details the centralized audit logging architecture, including:
- Event collection from multiple microservices
- Event processor with validation and enrichment
- Immutable log writer (append-only)
- Query engine with pagination and filters
- PostgreSQL storage with indexed queries
- Retention policy management

[View Documentation](./audit-service.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/audit-service.drawio)

---

#### 🕸️ Dependency Graph Engine
**File:** `/docs/architecture/services/dependency-graph.drawio`

Depicts the dependency graph and impact analysis engine, including:
- REST API endpoints for graph queries
- Graph builder using JGraphT
- Impact analyzer with DFS and path finding
- Circular dependency detector
- Cache manager with Redis
- Service registry synchronization
- Export formatter for UI visualization

[View Documentation](./dependency-graph.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/dependency-graph.drawio)

---

#### 🚀 Launchpad
**File:** `/docs/architecture/services/launchpad.drawio`

Shows the webhook handling and orchestration architecture, including:
- GitHub webhook endpoint and validation
- Repository search and onboarding
- PR analysis orchestrator
- GitHub API client
- Notification service for PR comments
- PostgreSQL database with Flyway migrations
- Integration with Dependency Graph and LLM Service

[View Documentation](./launchpad.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/launchpad.drawio)

---

#### 🤖 LLM Service
**File:** `/docs/architecture/services/llm-service.drawio`

Illustrates the multi-provider LLM integration architecture, including:
- FastAPI endpoint for analysis requests
- Request validator with Pydantic models
- Prompt builder with template engine
- LLM provider router (OpenAI, Anthropic, Ollama)
- Automatic fallback management
- Cache manager for result caching
- Rate limiter with token tracking
- Response parser and metrics collection

[View Documentation](./llm-service.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/llm-service.drawio)

---

#### 💻 Rippler UI
**File:** `/docs/architecture/services/rippler-ui.drawio`

Details the frontend architecture, including:
- Next.js pages and routing
- React component hierarchy
- API client services
- State management (Context/Redux)
- WebSocket client for real-time updates
- Integration with API Gateway
- Keycloak SSO authentication

[View Documentation](./rippler-ui.md) | [Open Diagram in diagrams.net](https://app.diagrams.net/?open=https://raw.githubusercontent.com/hanisntsolo/rippler/main/docs/architecture/services/rippler-ui.drawio)

---

## Diagram Conventions

All service architecture diagrams follow consistent conventions:

### Color Coding
- **Blue (#dae8fc)** - External clients, databases, primary components
- **Yellow (#fff2cc)** - Service boundary containers
- **Green (#d5e8d4)** - Core business logic components
- **Orange (#ffe6cc)** - Caching, middleware, processing layers
- **Purple (#e1d5e7)** - Supporting services, internal components
- **Red (#f8cecc)** - Security, authentication, critical paths
- **Gray (#f5f5f5)** - Grouping containers and borders

### Diagram Structure
Each diagram includes:
1. **Client/User Layer** - External actors and entry points
2. **API Layer** - REST endpoints and interfaces
3. **Core Components** - Business logic and processing
4. **Data Layer** - Databases, caches, storage
5. **External Integrations** - Third-party services and inter-service communication

### Arrows and Flow
- **Solid Arrows** - Primary data flow and requests
- **Dashed Arrows** - Optional flows or configuration
- **Bi-directional Arrows** - Two-way communication
- **Labeled Arrows** - Include operation or protocol descriptions

## Updating Diagrams

When modifying service architecture:

1. **Open the diagram** using one of the viewing methods above
2. **Make changes** to reflect the updated architecture
3. **Save** the `.drawio` file (keeping the same format)
4. **Update documentation** in the corresponding service page
5. **Commit changes** with a descriptive message

For detailed instructions, see the [Architecture Services README](../../../docs/architecture/services/README.md).

## Exporting Diagrams

To export diagrams to other formats:

### For Documentation (HTML)
1. Open diagram in diagrams.net
2. File → Export as → HTML
3. Enable: Links, Zoom, Layers, Lightbox
4. Save to `/website/static/architecture/services/`

### For Presentations (PNG)
1. Open diagram in diagrams.net
2. File → Export as → PNG
3. Set resolution: 2x or 3x
4. Enable transparent background

### For Print (PDF)
1. Open diagram in diagrams.net
2. File → Export as → PDF
3. Adjust page settings as needed

## Related Documentation

- [System Overview Architecture](../architecture.md) - High-level system architecture
- [Getting Started](../getting-started.md) - Setup and installation guide
- [Services Overview](./index.md) - Introduction to all services
- [Contribution Guide](../contribution-guide.md) - Contributing to the project

## Questions?

If you have questions about service architecture or need help with diagrams:

1. Check the [diagrams.net documentation](https://www.diagrams.net/doc/)
2. Review the [Architecture Services README](../../../docs/architecture/services/README.md)
3. Open an issue with the `documentation` label
4. Contact the architecture team

---

**Diagram Source:** `/docs/architecture/services/`  
**Format:** diagrams.net (draw.io) XML  
**Maintained By:** Rippler Architecture Team

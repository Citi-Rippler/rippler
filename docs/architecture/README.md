# Rippler System Architecture

This directory contains the comprehensive architecture diagram for the Rippler impact analysis platform.

## 📊 Architecture Diagram

### Main Diagram File
- **File**: `system-overview.drawio`
- **Tool**: [draw.io (diagrams.net)](https://www.diagrams.net/)
- **Format**: Editable XML-based diagram

### How to View/Edit

1. **Online (Recommended)**
   - Go to [diagrams.net](https://app.diagrams.net/)
   - Click "Open Existing Diagram"
   - Select `system-overview.drawio` from this directory

2. **Desktop Application**
   - Download draw.io desktop from [GitHub](https://github.com/jgraph/drawio-desktop/releases)
   - Open `system-overview.drawio`

3. **VS Code Extension**
   - Install the "Draw.io Integration" extension
   - Open `system-overview.drawio` directly in VS Code

### Exporting the Diagram

To export as PNG or SVG:
1. Open the diagram in draw.io
2. Go to **File → Export as → PNG/SVG**
3. Choose resolution and options
4. Save to this directory

## 🏗️ System Components

### External Layer
- **Client/Browser**: Rippler UI (Next.js web application)
- **GitHub Webhooks**: External webhook events from GitHub

### API Gateway Layer
- **API Gateway** (Port 18005): Main entry point, handles routing and authentication

### Service Discovery
- **Eureka Discovery Server** (Port 18761): Service registry and discovery

### Authentication & Authorization
- **Keycloak SSO** (Port 18004): Identity provider and Single Sign-On

### Core Microservices
1. **Auth Service** (Port 18001)
   - Permissions management
   - Role-Based Access Control (RBAC)
   - User role and group management

2. **Audit Service** (Port 18003)
   - Centralized activity logging
   - Authentication/authorization audit trails
   - System event tracking

3. **Launchpad** (Port 18007)
   - Core business logic
   - Repository management
   - GitHub webhook processing
   - PR analysis orchestration

4. **Dependency Graph Engine** (Port 18006)
   - Service dependency mapping
   - Graph analysis and querying
   - Impact propagation analysis

5. **LLM Service** (Network host mode)
   - AI-powered code analysis
   - Impact prediction using LLMs
   - Code review insights
   - Supports OpenAI, Anthropic, and local Ollama models

6. **Rippler UI** (Port 18000)
   - Next.js web application
   - Real-time WebSocket updates
   - User interface for impact analysis

7. **Documentation** (Port 18009)
   - Docusaurus-based documentation website
   - API references and guides

8. **PgAdmin** (Port 18010)
   - PostgreSQL database administration
   - Development and debugging tool

### Data & Cache Layer
- **PostgreSQL** (Port 5432): Primary relational database
- **Redis** (Port 6379): Caching and session management

## 🔄 Data Flow

### Request Flow
1. **Client Request**: User interacts with Rippler UI
2. **API Gateway**: Routes request to appropriate service via Eureka discovery
3. **Authentication**: JWT validation through Keycloak
4. **Service Processing**: Core service handles business logic
5. **Data Access**: Service reads/writes to PostgreSQL or Redis
6. **Response**: Results returned through gateway to client

### Webhook Flow
1. **GitHub Event**: Pull request event triggers webhook
2. **API Gateway**: Receives and validates webhook signature
3. **Launchpad**: Processes webhook and extracts PR information
4. **Analysis Chain**:
   - Calls Dependency Graph Engine to identify affected services
   - Calls LLM Service for AI-powered impact analysis
   - Logs activity through Audit Service
5. **Notification**: Results posted back to GitHub PR

### Service-to-Service Communication
- Services discover each other via **Eureka**
- Communication uses internal Docker network
- Service names resolved dynamically (e.g., `http://launchpad:8007`)
- Load balancing handled by Eureka client

## 🎨 Diagram Legend

### Arrow Types

| Arrow Style | Meaning | Description |
|------------|---------|-------------|
| **Solid Black (Thick)** | Request Flow | Synchronous HTTP/WebSocket requests |
| **Dashed Gray** | Discovery/Info | Service discovery and metadata queries |
| **Solid Blue** | Data Access | Database/cache read/write operations |
| **Solid Orange** | Auth Flow | Authentication and authorization checks |

### Color Coding

| Color | Layer/Component Type |
|-------|---------------------|
| **Green** | External clients |
| **Blue** | API Gateway |
| **Yellow/Orange** | Service discovery and authentication |
| **Various (Services)** | Core microservices (each with unique color) |
| **Red/Pink** | Data and cache layer |
| **Gray** | Supporting tools (PgAdmin, Documentation) |

## 📐 Architecture Principles

### 1. Microservices Architecture
- Each service has a single responsibility
- Services are independently deployable
- Loose coupling via API contracts

### 2. Service Discovery
- Dynamic service registration with Eureka
- No hardcoded service URLs
- Automatic health checking and failover

### 3. API Gateway Pattern
- Single entry point for clients
- Centralized authentication and routing
- JWT claims injection for downstream services

### 4. Security-First Design
- SSO via Keycloak
- JWT-based authentication
- RBAC with fine-grained permissions
- Comprehensive audit logging

### 5. Observability
- Health check endpoints on all services
- Centralized audit logs
- Service registry provides visibility

## 🚀 Technology Stack by Layer

### Frontend
- **Framework**: Next.js (React)
- **Deployment**: Containerized with Nginx

### Backend Services
- **Java Services**: Spring Boot 3.2, Java 17
  - API Gateway, Auth Service, Audit Service, Launchpad, Dependency Graph Engine
- **Python Services**: FastAPI, Python 3.11
  - LLM Service

### Infrastructure
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Authentication**: Keycloak 23.0
- **Database**: PostgreSQL 15
- **Cache**: Redis 7
- **Containerization**: Docker & Docker Compose

### AI/ML
- **LLM Providers**: OpenAI, Anthropic, Local Ollama
- **Models**: GPT-4, Claude, CodeLlama

## 📝 Related Documentation

- [Main README](../../README.md)
- [Getting Started](../getting-started.md)
- [API Gateway Implementation](../../API_GATEWAY_IMPLEMENTATION_GUIDE.md)
- [Docker Setup](../DOCKER_SETUP.md)
- [SSO & RBAC Setup](../SSO_RBAC_SETUP.md)
- [Service Documentation](../../website/docs/services/)

## 🔄 Keeping the Diagram Updated

When making architectural changes:

1. **Update the diagram**: Edit `system-overview.drawio` to reflect new components or data flows
2. **Update this README**: Document new services, ports, or interactions
3. **Export new images**: Generate updated PNG/SVG exports
4. **Update related docs**: Keep service documentation in sync

## 🤝 Contributing

When proposing architectural changes:

1. Open an issue describing the change and rationale
2. Create a branch with the updated diagram
3. Include before/after comparisons in PR description
4. Update this README with the changes
5. Request review from architecture team

## 📧 Questions?

For questions about the architecture:
- Open a discussion in the repository
- Tag the architecture team in issues
- Consult the detailed service documentation

---

**Last Updated**: November 2025
**Diagram Version**: 1.0
**Maintainers**: Rippler Engineering Team

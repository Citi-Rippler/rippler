# Rippler Launchpad Service

Repository onboarding service for the Rippler impact analysis system.

## Overview

The Launchpad service handles the onboarding of new repositories into the Rippler ecosystem. It manages repository metadata, access tokens, and configuration settings required for impact analysis.

## Features

- **Repository Onboarding**: Register new repositories for monitoring
- **Metadata Management**: Store and manage repository configuration
- **Validation**: Comprehensive validation of repository data
- **REST API**: Full CRUD operations for repository management
- **Database Persistence**: PostgreSQL backend with Flyway migrations
- **Data Security**: Encrypted storage for sensitive data (tokens, secrets)

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway** (Database migrations)
- **Lombok** (Reduce boilerplate)
- **Maven** (Build tool)

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 13+
- Docker (optional, for containerized deployment)

## Quick Start

### Local Development

1. **Start PostgreSQL**:
```bash
docker run -d \
  --name launchpad-postgres \
  -e POSTGRES_DB=rippler_launchpad \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15
```

2. **Build the application**:
```bash
mvn clean install
```

3. **Run the application**:
```bash
mvn spring-boot:run
```

Or with custom configuration:
```bash
DB_HOST=localhost DB_PORT=5432 DB_NAME=rippler_launchpad \
DB_USERNAME=postgres DB_PASSWORD=postgres SERVER_PORT=8080 \
mvn spring-boot:run
```

## API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Endpoints

#### Onboard a Repository
```http
POST /api/v1/repositories
Content-Type: application/json

{
  "repositoryUrl": "https://github.com/Citi-Rippler/rippler",
  "repositoryName": "rippler",
  "repositoryOwner": "Citi-Rippler",
  "defaultBranch": "main",
  "accessToken": "ghp_xxxxxxxxxxxxxxxxxxxx",
  "webhookSecret": "my-secret-key",
  "enabled": true,
  "notificationEnabled": true,
  "analysisDepth": "MEDIUM",
  "description": "Main monorepo for microservices",
  "tags": ["microservice", "backend"],
  "teamId": "team-platform",
  "primaryContact": "platform@example.com"
}
```

#### Get Repository by ID
```http
GET /api/v1/repositories/{id}
```

#### Get Repository by Owner and Name
```http
GET /api/v1/repositories/owner/{owner}/name/{name}
```

#### List Repositories
```http
GET /api/v1/repositories
GET /api/v1/repositories?owner=Citi-Rippler
GET /api/v1/repositories?status=ACTIVE
```

#### Update Repository Status
```http
PATCH /api/v1/repositories/{id}/status?status=ACTIVE
```

#### Delete Repository
```http
DELETE /api/v1/repositories/{id}
```

#### Health Check
```http
GET /api/v1/repositories/health
```

## Database Schema

See [schema.sql](schema.sql) for the complete database schema.

### Tables
- **onboarded_repositories**: Main repository metadata
- **repository_tags**: Tags for categorization
- **repository_sync_history**: Sync operation audit trail

## Metadata Documentation

See [METADATA.md](METADATA.md) for complete documentation of:
- Required metadata fields
- Validation rules
- Business rules
- Security requirements

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | localhost |
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_NAME` | Database name | rippler_launchpad |
| `DB_USERNAME` | Database username | postgres |
| `DB_PASSWORD` | Database password | postgres |
| `SERVER_PORT` | Application port | 8080 |

### Application Properties

Configuration is managed in `src/main/resources/application.yml`.

## Development

### Project Structure
```
src/
├── main/
│   ├── java/com/rippler/launchpad/
│   │   ├── controller/        # REST controllers
│   │   ├── service/           # Business logic
│   │   ├── repository/        # Data access
│   │   ├── model/
│   │   │   ├── entity/        # JPA entities
│   │   │   ├── dto/           # Request/response DTOs
│   │   │   └── enums/         # Enumerations
│   │   ├── exception/         # Exception handlers
│   │   └── LaunchpadApplication.java
│   └── resources/
│       ├── application.yml
│       └── db/migration/      # Flyway migrations
└── test/
    └── java/com/rippler/launchpad/
```

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package -DskipTests
```

The JAR file will be created in `target/launchpad-1.0.0.jar`.

## Docker

### Build Image
```bash
docker build -t rippler-launchpad:latest .
```

### Run Container
```bash
docker run -d \
  -p 8080:8080 \
  -e DB_HOST=postgres \
  -e DB_PORT=5432 \
  -e DB_NAME=rippler_launchpad \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=postgres \
  rippler-launchpad:latest
```

## Validation Rules

The service enforces comprehensive validation:

### Repository URL
- Must be a valid GitHub URL
- Format: `https://github.com/{owner}/{repo}`

### Repository Name
- Alphanumeric, dots, underscores, hyphens only
- Max length: 100 characters

### Repository Owner
- Alphanumeric and hyphens only
- Max length: 39 characters

### Access Token
- Required for repository access
- Stored encrypted

### Analysis Depth
- Values: `SHALLOW`, `MEDIUM`, `DEEP`
- Default: `MEDIUM`

### Tags
- Max 10 tags per repository
- Max 50 characters per tag

See [METADATA.md](METADATA.md) for complete validation rules.

## Security

- Access tokens are encrypted at rest (TODO: implement encryption layer)
- Webhook secrets are encrypted at rest (TODO: implement encryption layer)
- Sensitive fields are not logged
- Database constraints enforce data integrity
- Input validation at API and database layers

## Roadmap

- [ ] Implement token encryption/decryption
- [ ] Add GitHub API validation for access tokens
- [ ] Implement webhook configuration
- [ ] Add repository synchronization logic
- [ ] Implement audit logging
- [ ] Add metrics and monitoring
- [ ] Create integration tests
- [ ] Add API rate limiting
- [ ] Implement bulk onboarding

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement your changes with tests
4. Submit a pull request

## License

Copyright © 2024 Rippler Team

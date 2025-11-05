# Repository Onboarding Metadata

## Overview
This document defines all required metadata fields for onboarding a repository to the Rippler impact analysis system.

## Required Metadata Fields

### Repository Information
- **repositoryUrl** (String, required)
  - Full URL of the GitHub repository
  - Format: `https://github.com/{owner}/{repo}`
  - Validation: Must be a valid GitHub URL
  - Example: `https://github.com/Citi-Rippler/rippler`

- **repositoryName** (String, required)
  - Name of the repository
  - Validation: Must match the pattern `[a-zA-Z0-9._-]+`
  - Max length: 100 characters
  - Example: `rippler`

- **repositoryOwner** (String, required)
  - Owner/organization of the repository
  - Validation: Must match the pattern `[a-zA-Z0-9-]+`
  - Max length: 39 characters (GitHub's max username length)
  - Example: `Citi-Rippler`

- **defaultBranch** (String, optional)
  - Default branch to monitor
  - Default value: `main`
  - Validation: Valid git branch name
  - Example: `main`, `master`, `develop`

### Access Configuration
- **accessToken** (String, required)
  - GitHub access token for repository access
  - Validation: Must be a valid GitHub token format
  - Security: Stored encrypted in database
  - Example: `ghp_xxxxxxxxxxxxxxxxxxxx`

- **webhookSecret** (String, optional)
  - Secret for validating GitHub webhook payloads
  - Validation: Min length 8 characters
  - Security: Stored encrypted in database
  - Auto-generated if not provided

### Monitoring Configuration
- **enabled** (Boolean, required)
  - Whether monitoring is active for this repository
  - Default value: `true`
  - Example: `true` or `false`

- **notificationEnabled** (Boolean, required)
  - Whether to send notifications for this repository
  - Default value: `true`
  - Example: `true` or `false`

- **analysisDepth** (Enum, required)
  - Depth of impact analysis
  - Values: `SHALLOW`, `MEDIUM`, `DEEP`
  - Default value: `MEDIUM`
  - Description:
    - SHALLOW: Direct dependencies only
    - MEDIUM: Direct and one level indirect dependencies
    - DEEP: Full dependency tree analysis

### Metadata
- **description** (String, optional)
  - Human-readable description of the repository
  - Max length: 500 characters
  - Example: `Main monorepo for microservices impact analysis`

- **tags** (List<String>, optional)
  - Tags for categorizing repositories
  - Max items: 10
  - Max length per tag: 50 characters
  - Example: `["microservice", "backend", "critical"]`

- **teamId** (String, optional)
  - ID of the owning team
  - Reference to team management system
  - Example: `team-platform-engineering`

- **primaryContact** (String, optional)
  - Email of primary contact
  - Validation: Valid email format
  - Example: `platform-team@example.com`

### System Fields (Auto-managed)
- **id** (UUID, auto-generated)
  - Unique identifier for the onboarded repository
  - Example: `550e8400-e29b-41d4-a716-446655440000`

- **status** (Enum, auto-managed)
  - Current onboarding status
  - Values: `PENDING`, `ACTIVE`, `INACTIVE`, `FAILED`
  - Default value: `PENDING`

- **createdAt** (Timestamp, auto-generated)
  - When the repository was onboarded
  - Format: ISO 8601 timestamp
  - Example: `2024-01-15T10:30:00Z`

- **updatedAt** (Timestamp, auto-updated)
  - Last modification timestamp
  - Format: ISO 8601 timestamp
  - Example: `2024-01-15T10:30:00Z`

- **lastSyncAt** (Timestamp, nullable)
  - Last successful synchronization with GitHub
  - Format: ISO 8601 timestamp
  - Example: `2024-01-15T10:30:00Z`

## Validation Rules

### General Rules
1. All required fields must be present and non-null
2. String fields must not be empty or contain only whitespace
3. URLs must be valid and accessible
4. Email addresses must be in valid format
5. Enums must match defined values exactly

### Business Rules
1. A repository (owner/name combination) can only be onboarded once
2. Access tokens must have required GitHub permissions:
   - `repo` (Full control of private repositories)
   - `read:org` (Read organization data)
   - `admin:repo_hook` (Manage repository webhooks)
3. Repository URL must be accessible with provided access token
4. Tags must be unique within a repository
5. Default branch must exist in the repository

### Security Rules
1. Access tokens must be encrypted at rest
2. Webhook secrets must be encrypted at rest
3. Tokens must be validated before storage
4. Sensitive fields must not appear in logs
5. Access tokens must be rotatable without data loss

## API Example

### Create Repository Onboarding Request
```json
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
  "description": "Main monorepo for microservices impact analysis",
  "tags": ["microservice", "backend", "critical"],
  "teamId": "team-platform-engineering",
  "primaryContact": "platform-team@example.com"
}
```

### Response
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "repositoryUrl": "https://github.com/Citi-Rippler/rippler",
  "repositoryName": "rippler",
  "repositoryOwner": "Citi-Rippler",
  "defaultBranch": "main",
  "enabled": true,
  "notificationEnabled": true,
  "analysisDepth": "MEDIUM",
  "description": "Main monorepo for microservices impact analysis",
  "tags": ["microservice", "backend", "critical"],
  "teamId": "team-platform-engineering",
  "primaryContact": "platform-team@example.com",
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z",
  "lastSyncAt": null
}
```

## Database Schema
See `schema.sql` for the complete database schema definition.

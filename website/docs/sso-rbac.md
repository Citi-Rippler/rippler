---
sidebar_position: 8
---

# SSO + RBAC Setup

This guide explains how to set up and use the Single Sign-On (SSO) and Role-Based Access Control (RBAC) system in Rippler.

## Overview

Rippler uses **Keycloak** as the Identity Provider (IdP) for SSO, combined with a custom **Auth Service** for fine-grained RBAC and an **Audit Service** for comprehensive logging of all authentication and authorization events.

## Architecture

```mermaid
graph TD
    A[User/Browser] -->|1. Login| B[Keycloak]
    B -->|2. JWT Token| A
    A -->|3. API Request + JWT| C[API Gateway]
    C -->|4. Validate JWT| B
    C -->|5. Extract Claims| C
    C -->|6. Forward + Headers| D[Services]
    D -->|7. Check Permission| E[Auth Service]
    E -->|8. Query Roles| F[(PostgreSQL)]
    D -->|9. Log Event| G[Audit Service]
```

## Components

### 1. Keycloak (Port 8080)
- Industry-standard Identity Provider
- Issues JWT tokens
- Manages users, groups, and roles
- OIDC/OAuth2 endpoints

### 2. Auth Service (Port 18008)
- Role-Based Access Control (RBAC)
- Permission management
- Resource-scoped permissions
- Redis caching for performance

### 3. Audit Service (Port 18011)
- Centralized audit logging
- Immutable event logs
- Query capabilities for compliance
- Indexed for performance

### 4. SSO Adapter (Shared Library)
- JWT validation in all services
- Claims extraction
- Spring Security integration

## Quick Start

### Step 1: Start Services

```bash
docker-compose up -d keycloak auth-service audit-service
```

### Step 2: Configure Keycloak

1. Access Keycloak admin console: http://localhost:8080
2. Login with `admin/admin`
3. Create realm: `rippler`
4. Create clients:
   - **rippler-ui** (public, for web UI)
   - **rippler-api** (confidential, for backend)
5. Create test user
6. Configure token mappers

For detailed Keycloak setup, see the [complete setup guide](../SSO_RBAC_SETUP.md).

### Step 3: Assign Roles

```bash
# Get available roles
curl http://localhost:18008/api/v1/roles

# Assign role to user
curl -X POST http://localhost:18008/api/v1/bindings \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|alice",
    "roleId": 2,
    "grantedBy": "admin"
  }'
```

### Step 4: Test Authentication

```bash
# Get JWT token
export TOKEN=$(curl -X POST http://localhost:8080/realms/rippler/protocol/openid-connect/token \
  -d "grant_type=password" \
  -d "client_id=rippler-ui" \
  -d "username=alice" \
  -d "password=password" \
  -d "scope=openid" | jq -r '.access_token')

# Use token to access protected endpoint
curl http://localhost:18007/api/v1/repositories \
  -H "Authorization: Bearer $TOKEN"
```

## Default Roles

The Auth Service creates these roles automatically:

| Role | Description | Permissions |
|------|-------------|-------------|
| **reader** | Read-only access | impact:read, metadata:read, graph:read |
| **contributor** | Read + contribute | All reader permissions + impact:run, llm:use |
| **maintainer** | Maintain services | All contributor permissions + impact:simulate, metadata:modify, graph:modify |
| **admin** | Full access | All permissions |

## Permission Model

### Service-Specific Permissions

- **Impact Analyzer:** `impact:read`, `impact:run`, `impact:simulate`
- **Notifications:** `notifications:send`
- **Metadata:** `metadata:read`, `metadata:modify`
- **LLM:** `llm:use`
- **Dependency Graph:** `graph:read`, `graph:modify`

### Resource Scoping

Permissions can be scoped to specific resources:

- **Global:** `null` or omitted - Access to all resources
- **Service-Specific:** `service:impact-analyzer` - Access to specific service
- **Wildcard:** `service:*` - Access to all services

## Integrating Services

### Add SSO Adapter Dependency

```xml
<dependency>
    <groupId>com.rippler</groupId>
    <artifactId>sso-adapter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Configure Application

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://keycloak:8080/realms/rippler
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://keycloak:8080/realms/rippler/protocol/openid-connect/certs
```

### Enable JWT Validation

```java
@SpringBootApplication
@Import(SsoSecurityConfig.class)
public class YourServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourServiceApplication.class, args);
    }
}
```

### Access JWT Claims

```java
@GetMapping("/api/protected")
public ResponseEntity<?> endpoint(@AuthenticationPrincipal Jwt jwt) {
    String userId = JwtUtil.getSubject(jwt);
    String username = JwtUtil.getUsername(jwt);
    
    if (JwtUtil.hasPermission(jwt, "impact:run")) {
        // User has permission
    }
    
    return ResponseEntity.ok("Hello " + username);
}
```

## Checking Permissions

### Direct Check via Auth Service

```java
@Autowired
private RestTemplate restTemplate;

public boolean hasPermission(String userId, String permission) {
    PermissionCheckRequest request = PermissionCheckRequest.builder()
        .principalSubject(userId)
        .permissionName(permission)
        .build();
    
    PermissionCheckResponse response = restTemplate.postForObject(
        "http://auth-service:8008/api/v1/check",
        request,
        PermissionCheckResponse.class
    );
    
    return response != null && response.isGranted();
}
```

## Audit Logging

### Log Authentication Events

```java
@Autowired
private RestTemplate restTemplate;

public void logLoginSuccess(String userId, String ipAddress) {
    AuditLog log = AuditLog.builder()
        .principalSubject(userId)
        .result("SUCCESS")
        .ipAddress(ipAddress)
        .details("User logged in successfully")
        .build();
    
    restTemplate.postForObject(
        "http://audit-service:8011/api/v1/audit/login",
        log,
        AuditLog.class
    );
}
```

### Query Audit Logs

```bash
# Get user activity
curl "http://localhost:18011/api/v1/audit/principal/user|alice"

# Get failed login attempts
curl "http://localhost:18011/api/v1/audit/eventType/LOGIN" \
  | jq '.content[] | select(.result == "FAILURE")'
```

## JWT Token Structure

Tokens issued by Keycloak contain:

```json
{
  "sub": "user|12345",
  "preferred_username": "alice",
  "email": "alice@company.com",
  "roles": ["reader", "admin"],
  "groups": ["team-data-engineering"],
  "scp": ["impact:read", "impact:run"],
  "exp": 1234567890,
  "iss": "http://keycloak:8080/realms/rippler"
}
```

## Security Best Practices

### Production Deployment

✅ **Required:**
- Enable HTTPS everywhere
- Change default Keycloak credentials
- Use secret management (Vault, AWS Secrets Manager)
- Implement rate limiting
- Enable MFA for admin accounts
- Configure proper CORS policies
- Add security headers

### Token Management

- Keep access tokens short-lived (5-15 minutes)
- Use refresh tokens for longer sessions
- Rotate Keycloak signing keys regularly
- Validate tokens on every request

### Audit & Monitoring

- Review audit logs regularly
- Set up alerts for failed auth attempts
- Monitor for unusual access patterns
- Implement log retention policies

## Troubleshooting

### JWT Validation Fails

1. Check Keycloak is running: `docker-compose ps keycloak`
2. Verify JWKS URL: `curl http://localhost:8080/realms/rippler/protocol/openid-connect/certs`
3. Check token expiration: Decode JWT at https://jwt.io
4. Ensure issuer matches configuration

### Permission Denied

1. Check user has role: `curl http://localhost:18008/api/v1/bindings?user=user|alice`
2. Verify role has permission: `curl http://localhost:18008/api/v1/roles`
3. Check resource pattern matching
4. Review audit logs: `curl http://localhost:18011/api/v1/audit/principal/user|alice`

### Database Issues

1. Check PostgreSQL: `docker-compose ps postgres`
2. Verify databases exist:
   ```bash
   docker-compose exec postgres psql -U rippler -l
   ```
3. Check connection strings in environment variables

## API Reference

### Auth Service APIs

- `POST /api/v1/roles` - Create role
- `GET /api/v1/roles` - List roles
- `POST /api/v1/permissions` - Create permission
- `POST /api/v1/bindings` - Bind role to user
- `POST /api/v1/check` - Check permission

See [Auth Service documentation](./services/auth-service.md) for details.

### Audit Service APIs

- `POST /api/v1/audit/login` - Log login event
- `POST /api/v1/audit/permissionGranted` - Log permission granted
- `POST /api/v1/audit/permissionDenied` - Log permission denied
- `GET /api/v1/audit` - Query audit logs

See [Audit Service documentation](./services/audit-service.md) for details.

## Further Reading

- [Complete SSO + RBAC Setup Guide](../SSO_RBAC_SETUP.md) - Detailed setup instructions
- [Auth Service](./services/auth-service.md) - RBAC service documentation
- [Audit Service](./services/audit-service.md) - Audit logging documentation
- [Quick Start Guide](../QUICKSTART.md) - Developer quick start
- [Security Summary](../SECURITY_SUMMARY.md) - Production security checklist

## Migration Guide

If you're adding SSO to an existing Rippler deployment:

1. **Backup databases** before starting
2. **Deploy new services** (Keycloak, auth-service, audit-service)
3. **Configure Keycloak** realm and clients
4. **Migrate users** from existing auth system
5. **Update services** one at a time with SSO adapter
6. **Test thoroughly** before production rollout
7. **Monitor audit logs** for issues

## Support

For issues or questions:
- Check the [troubleshooting section](#troubleshooting)
- Review service logs: `docker-compose logs [service-name]`
- Consult [Keycloak documentation](https://www.keycloak.org/docs)
- Review audit logs for authentication events

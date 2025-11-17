# Keycloak JWT Integration Guide

This guide explains how user login information from Keycloak is propagated to all connected microservices for access verification.

## Overview

When a user logs in through Keycloak, the authentication information is automatically propagated to all downstream microservices via the API Gateway. This enables:

1. **Authentication**: Verify that the user is logged in
2. **Authorization**: Check if the user has permission to access specific endpoints
3. **Audit Logging**: Track all authentication and authorization events

## Architecture Flow

```
┌─────────────┐
│   Browser   │
│  (Rippler   │
│     UI)     │
└──────┬──────┘
       │ 1. Login & Get JWT Token
       ▼
┌─────────────┐
│  Keycloak   │ Issues JWT with user claims:
│    (IdP)    │ - sub (user ID)
└──────┬──────┘ - preferred_username
       │        - email
       │        - roles
       │        - groups
       ▼
┌─────────────┐
│ API Gateway │ Validates JWT & Injects Headers:
│  Port 8761  │ - x-rippler-user-id
└──────┬──────┘ - x-rippler-username
       │        - x-rippler-email
       │        - x-rippler-roles
       │        - x-rippler-groups
       │
       ├─────────────────┬──────────────────┬──────────────────┐
       ▼                 ▼                  ▼                  ▼
┌─────────────┐   ┌─────────────┐   ┌─────────────┐   ┌─────────────┐
│  Launchpad  │   │   Graph     │   │Auth Service │   │   Audit     │
│ Port 18007  │   │  Engine     │   │ Port 18001  │   │  Service    │
│             │   │ Port 18006  │   │   (RBAC)    │   │ Port 18003  │
└─────────────┘   └─────────────┘   └─────────────┘   └─────────────┘
       │                 │                  ▲                  ▲
       │                 │                  │                  │
       └─────────────────┴──────────────────┴──────────────────┘
         Services call Auth Service to check permissions
         and log events to Audit Service
```

## How It Works

### 1. API Gateway (Entry Point)

The API Gateway performs the following tasks when a request comes in:

1. **Validates JWT Token**: Ensures the token is valid and from Keycloak
2. **Extracts User Claims**: Retrieves user information from the JWT
3. **Injects Headers**: Adds user information as HTTP headers for downstream services
4. **Logs Authentication**: Records the login event to the Audit Service

Key file: `services/api-gateway/src/main/java/com/rippler/gateway/filter/JwtClaimsFilter.java`

### 2. Downstream Services (Launchpad, Dependency Graph Engine)

Each microservice has been configured with:

#### a. Header Authentication Filter
Extracts user information from the headers injected by the API Gateway:

```java
@Component
public class HeaderAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, ...) {
        String userId = request.getHeader("x-rippler-user-id");
        String username = request.getHeader("x-rippler-username");
        // ... store in request attributes
    }
}
```

#### b. Auth Service Client
Communicates with the Auth Service to verify permissions:

```java
@Component
public class AuthServiceClient {
    public boolean checkPermission(String userId, String permissionName) {
        // Calls auth-service API to check if user has permission
    }
}
```

#### c. Audit Service Client
Logs authorization events to the Audit Service:

```java
@Component
public class AuditServiceClient {
    public void logPermissionGranted(String userId, String permissionName, ...) {
        // Logs to audit-service
    }
    
    public void logPermissionDenied(String userId, String permissionName, ...) {
        // Logs to audit-service
    }
}
```

#### d. Permission Check Aspect
Automatically checks permissions for annotated methods:

```java
@Aspect
@Component
public class PermissionCheckAspect {
    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, 
                                  RequirePermission requirePermission) {
        // 1. Extract user ID from request
        // 2. Check permission with auth-service
        // 3. Log to audit-service
        // 4. Allow or deny access
    }
}
```

## Usage Example

### Protecting an Endpoint with Permissions

To require a specific permission for an endpoint, use the `@RequirePermission` annotation:

```java
@RestController
@RequestMapping("/api/repositories")
public class RepositoryController {

    @GetMapping
    @RequirePermission("repositories:read")
    public ResponseEntity<List<Repository>> getAllRepositories() {
        // Only users with "repositories:read" permission can access this
        return ResponseEntity.ok(repositories);
    }

    @PostMapping
    @RequirePermission("repositories:create")
    public ResponseEntity<Repository> createRepository(@RequestBody Repository repo) {
        // Only users with "repositories:create" permission can access this
        return ResponseEntity.ok(createdRepo);
    }

    @DeleteMapping("/{id}")
    @RequirePermission("repositories:delete")
    public ResponseEntity<Void> deleteRepository(@PathVariable Long id) {
        // Only users with "repositories:delete" permission can access this
        return ResponseEntity.noContent().build();
    }
}
```

### Accessing User Information in Controllers

User information is available in request attributes:

```java
@GetMapping("/me")
public ResponseEntity<UserInfo> getCurrentUser(HttpServletRequest request) {
    String userId = (String) request.getAttribute("userId");
    String username = (String) request.getAttribute("username");
    String email = (String) request.getAttribute("email");
    String roles = (String) request.getAttribute("roles");
    String groups = (String) request.getAttribute("groups");
    
    return ResponseEntity.ok(new UserInfo(userId, username, email, roles, groups));
}
```

## Available Permissions

Default permissions are defined in the Auth Service:

### Launchpad Service
- `repositories:read` - View repositories
- `repositories:create` - Create repositories
- `repositories:modify` - Modify repositories
- `repositories:delete` - Delete repositories
- `impact:read` - View impact analysis
- `impact:run` - Run impact analysis
- `metadata:read` - View metadata
- `metadata:modify` - Modify metadata

### Dependency Graph Engine
- `graph:read` - View dependency graphs
- `graph:modify` - Modify dependency graphs

### General
- `notifications:send` - Send notifications
- `llm:use` - Use LLM services

## Default Roles

The Auth Service provides default roles:

1. **reader** - Read-only access (`repositories:read`, `graph:read`, `metadata:read`, `impact:read`)
2. **contributor** - Read + contribute (`reader` permissions + `repositories:create`, `impact:run`)
3. **maintainer** - Maintain services (`contributor` permissions + `repositories:modify`, `graph:modify`, `metadata:modify`)
4. **admin** - Full access (all permissions including `repositories:delete`, `notifications:send`)

## Configuration

### Service Configuration

Each microservice needs these configuration properties:

**Launchpad Service** (`application.yml`):
```yaml
auth:
  service:
    url: ${AUTH_SERVICE_URL:http://auth-service:8008}

audit:
  service:
    url: ${AUDIT_SERVICE_URL:http://audit-service:8011}
```

**Dependency Graph Engine** (`application.properties`):
```properties
auth.service.url=${AUTH_SERVICE_URL:http://auth-service:8008}
audit.service.url=${AUDIT_SERVICE_URL:http://audit-service:8011}
```

### Required Dependencies

Services need these dependencies in `pom.xml`:

```xml
<!-- SSO Adapter for JWT validation -->
<dependency>
    <groupId>com.rippler</groupId>
    <artifactId>sso-adapter</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- AspectJ for permission checking -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

## Testing

### 1. Get a JWT Token

Login through Keycloak UI or use the token endpoint:

```bash
curl -X POST "http://localhost:8080/realms/rippler/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=rippler-ui" \
  -d "username=alice" \
  -d "password=password" \
  -d "grant_type=password"
```

### 2. Call an Endpoint with JWT

```bash
export TOKEN="your-jwt-token-here"

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8761/launchpad/api/repositories
```

### 3. Verify Audit Logs

Check the audit logs to see authentication and authorization events:

```bash
curl http://localhost:18003/api/v1/audit
```

### 4. Check User Permissions

Verify what permissions a user has:

```bash
curl -X POST http://localhost:18001/api/v1/check \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|alice",
    "permissionName": "repositories:read"
  }'
```

## Troubleshooting

### Permission Denied (403)

If you get a 403 error:

1. Check that the user has the required role assigned in the Auth Service
2. Verify the permission name matches what's defined in the Auth Service
3. Check audit logs to see which permission check failed

```bash
# List user's role bindings
curl "http://localhost:18001/api/v1/bindings?user=user|alice"
```

### Unauthorized (401)

If you get a 401 error:

1. Verify the JWT token is valid and not expired
2. Check that the Authorization header is present and properly formatted
3. Ensure Keycloak is running and accessible

### Missing User Information

If user information is not available in the service:

1. Verify the API Gateway is injecting headers (check logs)
2. Ensure HeaderAuthenticationFilter is registered in SecurityConfig
3. Check that the request is going through the API Gateway

## Security Best Practices

1. **Always use HTTPS** in production
2. **Set short token expiration times** (5-15 minutes for access tokens)
3. **Use refresh tokens** for long-lived sessions
4. **Regularly review audit logs** for suspicious activity
5. **Follow principle of least privilege** - give users only the permissions they need
6. **Rotate signing keys** periodically in Keycloak
7. **Monitor failed authentication attempts**

## Adding New Microservices

To add JWT integration to a new microservice:

1. Add dependencies (sso-adapter, spring-security, spring-aop)
2. Copy the following from Launchpad:
   - `client/AuthServiceClient.java`
   - `client/AuditServiceClient.java`
   - `filter/HeaderAuthenticationFilter.java`
   - `annotation/RequirePermission.java`
   - `aspect/PermissionCheckAspect.java`
   - `config/SecurityConfig.java`
3. Update package names to match your service
4. Add auth and audit service URLs to configuration
5. Annotate protected endpoints with `@RequirePermission`

## Related Documentation

- [SSO + RBAC Setup Guide](../SSO_RBAC_SETUP.md)
- [Auth Service README](../services/auth-service/README.md)
- [Audit Service README](../services/audit-service/README.md)
- [SSO Adapter README](../shared/sso-adapter/README.md)

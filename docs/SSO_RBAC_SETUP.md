# Rippler SSO + RBAC Setup Guide

This guide explains how to set up and use the Single Sign-On (SSO) and Role-Based Access Control (RBAC) system in Rippler.

## Architecture Overview

```
┌─────────────┐
│   Browser   │
│  (Rippler   │
│     UI)     │
└──────┬──────┘
       │ 1. Login redirect
       ▼
┌─────────────┐
│  Keycloak   │ ◄── 2. Authenticate
│    (IdP)    │ ──► 3. JWT Token
└──────┬──────┘
       │ 4. API calls with JWT
       ▼
┌─────────────┐
│ API Gateway │ ◄── 5. Validate JWT
│             │ ──► 6. Inject headers
└──────┬──────┘
       │ 7. Forward with claims
       ▼
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Service   │     │Auth Service │     │   Audit     │
│ (Launchpad, │ ◄──►│   (RBAC)    │     │  Service    │
│  Graph, etc)│     └─────────────┘     └─────────────┘
└─────────────┘            │                    │
                           │ Check permissions  │ Log events
                           └────────────────────┘
```

## Components

### 1. Keycloak (Identity Provider)
- Handles user authentication
- Issues JWT tokens
- Manages users, groups, and roles
- Provides OIDC/OAuth2 endpoints
- Web UI: http://localhost:8080

### 2. Auth Service (RBAC)
- Manages roles and permissions
- Stores role-to-principal bindings
- Validates permission requests
- Supports resource-scoped permissions
- API: http://localhost:18008

### 3. Audit Service
- Logs all authentication events
- Logs permission checks (granted/denied)
- Queryable audit trail
- API: http://localhost:18011

### 4. SSO Adapter (Shared Library)
- JWT validation in all services
- Claims extraction
- Spring Security integration
- Maven artifact: `com.rippler:sso-adapter:1.0.0`

## Initial Setup

### Step 1: Start Services

```bash
# Start all services including Keycloak
docker-compose up -d

# Check services are running
docker-compose ps
```

### Step 2: Configure Keycloak

1. Access Keycloak admin console: http://localhost:8080
2. Login with credentials:
   - Username: `admin`
   - Password: `admin`

3. Create Realm:
   - Click "Create Realm"
   - Name: `rippler`
   - Click "Create"

4. Create Client for Rippler UI:
   - Go to Clients → Create Client
   - Client ID: `rippler-ui`
   - Client Protocol: `openid-connect`
   - Root URL: `http://localhost:18000`
   - Valid Redirect URIs: `http://localhost:18000/*`
   - Web Origins: `http://localhost:18000`
   - Access Type: `public` (for SPA)
   - Enable: Standard Flow, Direct Access Grants

5. Create Client for Backend Services:
   - Go to Clients → Create Client
   - Client ID: `rippler-api`
   - Client Protocol: `openid-connect`
   - Access Type: `confidential`
   - Service Accounts Enabled: `On`
   - Save and copy the Client Secret

6. Create Users:
   - Go to Users → Add User
   - Username: `alice`
   - Email: `alice@rippler.dev`
   - Email Verified: `On`
   - Click "Create"
   - Go to "Credentials" tab
   - Set password: `password` (disable temporary)

7. Create Groups (optional):
   - Go to Groups → New
   - Name: `team-data-engineering`
   - Add users to groups

8. Configure Token Mappers:
   - Go to Client Scopes → `rippler-ui` → Mappers
   - Add mapper for roles:
     - Name: `roles`
     - Mapper Type: `User Realm Role`
     - Token Claim Name: `roles`
   - Add mapper for groups:
     - Name: `groups`
     - Mapper Type: `Group Membership`
     - Token Claim Name: `groups`

### Step 3: Configure Environment Variables

Update `.env` file or docker-compose.yml:

```env
# Keycloak
KEYCLOAK_ADMIN=admin
KEYCLOAK_ADMIN_PASSWORD=admin

# Auth Service
KEYCLOAK_ISSUER_URI=http://keycloak:8080/realms/rippler
KEYCLOAK_JWK_SET_URI=http://keycloak:8080/realms/rippler/protocol/openid-connect/certs

# Backend Client Credentials (for service-to-service calls)
KEYCLOAK_CLIENT_ID=rippler-api
KEYCLOAK_CLIENT_SECRET=<your-client-secret>
```

### Step 4: Initialize RBAC Roles

The auth-service automatically creates default roles:
- `reader` - Read-only access
- `contributor` - Read + contribute
- `maintainer` - Maintain services
- `admin` - Full access

To assign a role to a user:

```bash
# Get the role ID
curl http://localhost:18008/api/v1/roles

# Bind role to user
curl -X POST http://localhost:18008/api/v1/bindings \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|<keycloak-user-id>",
    "roleId": 1,
    "resourcePattern": null,
    "grantedBy": "admin"
  }'
```

## Using SSO in Rippler UI

### Login Flow

1. User clicks "Login" in Rippler UI
2. UI redirects to Keycloak: 
   ```
   http://keycloak:8080/realms/rippler/protocol/openid-connect/auth
   ?client_id=rippler-ui
   &redirect_uri=http://localhost:18000/callback
   &response_type=code
   &scope=openid profile email
   ```
3. User enters credentials in Keycloak
4. Keycloak redirects back with authorization code
5. UI exchanges code for JWT tokens
6. UI stores access token and refresh token
7. UI includes access token in all API calls:
   ```
   Authorization: Bearer <access-token>
   ```

### Token Refresh

When access token expires (default: 5 minutes):

```javascript
const response = await fetch('http://keycloak:8080/realms/rippler/protocol/openid-connect/token', {
  method: 'POST',
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  body: new URLSearchParams({
    grant_type: 'refresh_token',
    client_id: 'rippler-ui',
    refresh_token: refreshToken
  })
});

const { access_token, refresh_token } = await response.json();
// Update stored tokens
```

## Integrating Services with SSO

### Add SSO Adapter Dependency

In your service's `pom.xml`:

```xml
<dependency>
    <groupId>com.rippler</groupId>
    <artifactId>sso-adapter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Configure Application

In `application.properties`:

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://keycloak:8080/realms/rippler
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://keycloak:8080/realms/rippler/protocol/openid-connect/certs
```

### Import Security Config

```java
@SpringBootApplication
@Import(SsoSecurityConfig.class)
public class YourServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourServiceApplication.class, args);
    }
}
```

### Use JWT in Controllers

```java
@RestController
@RequestMapping("/api/v1")
public class YourController {
    
    @GetMapping("/protected")
    public ResponseEntity<String> protectedEndpoint(@AuthenticationPrincipal Jwt jwt) {
        String userId = JwtUtil.getSubject(jwt);
        String username = JwtUtil.getUsername(jwt);
        
        // Check permissions via Auth Service
        // ... implementation
        
        return ResponseEntity.ok("Hello " + username);
    }
}
```

## Permission Checking

### Option 1: Direct Check in Service

```java
@Autowired
private RestTemplate restTemplate;

public boolean hasPermission(String userId, String permission, String resource) {
    String authServiceUrl = "http://auth-service:8008/api/v1/check";
    
    PermissionCheckRequest request = PermissionCheckRequest.builder()
        .principalSubject(userId)
        .permissionName(permission)
        .resourcePattern(resource)
        .build();
    
    PermissionCheckResponse response = restTemplate.postForObject(
        authServiceUrl, request, PermissionCheckResponse.class);
    
    return response != null && response.isGranted();
}
```

### Option 2: Use Method Security

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    // ... configuration
}

@Service
public class YourService {
    
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'impact:run')")
    public void runImpactAnalysis() {
        // ... implementation
    }
}
```

## Audit Logging

### Log Permission Checks

```java
@Autowired
private RestTemplate restTemplate;

public void logPermissionDenied(String userId, String resource, String action) {
    String auditServiceUrl = "http://audit-service:8009/api/v1/audit/permissionDenied";
    
    AuditLog log = AuditLog.builder()
        .principalSubject(userId)
        .resource(resource)
        .action(action)
        .details("Permission denied: user does not have required permission")
        .build();
    
    restTemplate.postForObject(auditServiceUrl, log, AuditLog.class);
}
```

## Testing

### Get Access Token for Testing

```bash
# Get token using password grant (for testing only)
curl -X POST http://localhost:8080/realms/rippler/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=rippler-ui" \
  -d "username=alice" \
  -d "password=password" \
  -d "scope=openid profile email"

# Extract access_token from response
```

### Test Protected Endpoint

```bash
export ACCESS_TOKEN="<your-access-token>"

curl http://localhost:18007/api/v1/repositories \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

### Inspect JWT Token

Visit https://jwt.io and paste your token to see the decoded claims.

## Troubleshooting

### Token Validation Fails

1. Check Keycloak is running: `docker-compose ps keycloak`
2. Verify JWKS URL is accessible: `curl http://localhost:8080/realms/rippler/protocol/openid-connect/certs`
3. Check service logs for JWT validation errors
4. Ensure clock sync between services (JWT exp/iat validation)

### Permission Denied

1. Check user has role assigned in Auth Service
2. Verify role has required permissions
3. Check audit logs: `curl http://localhost:18011/api/v1/audit/principal/<user-id>`
4. Verify resource pattern matching

### Keycloak Not Starting

1. Check PostgreSQL is healthy: `docker-compose logs postgres`
2. Verify database `rippler_keycloak` exists
3. Check Keycloak logs: `docker-compose logs keycloak`

## Security Best Practices

1. **Token Lifetime**: Keep access tokens short-lived (5-15 minutes)
2. **Refresh Tokens**: Use refresh tokens for longer sessions
3. **HTTPS**: Always use HTTPS in production
4. **Secret Management**: Use secret management tools (e.g., HashiCorp Vault)
5. **Key Rotation**: Rotate Keycloak signing keys regularly
6. **Audit Logs**: Review audit logs regularly for suspicious activity
7. **Least Privilege**: Assign minimum required permissions
8. **MFA**: Enable multi-factor authentication in Keycloak

## Production Deployment

1. Use external PostgreSQL (RDS, Cloud SQL, etc.)
2. Use external Redis for caching
3. Configure Keycloak with proper hostname
4. Enable HTTPS everywhere
5. Use proper secret management
6. Set up Keycloak high availability
7. Monitor audit logs
8. Implement rate limiting
9. Set up alerting for failed auth attempts
10. Regular security audits

## References

- Keycloak Documentation: https://www.keycloak.org/documentation
- OAuth2/OIDC Spec: https://openid.net/specs/openid-connect-core-1_0.html
- Spring Security OAuth2: https://spring.io/projects/spring-security-oauth
- JWT Spec: https://tools.ietf.org/html/rfc7519

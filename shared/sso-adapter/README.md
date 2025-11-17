# Rippler SSO Adapter

The SSO Adapter is a shared library that provides JWT validation, token introspection, and authentication utilities for all Rippler services.

## Features

- JWT token validation using Keycloak JWKS
- Automatic token refresh and key rotation support
- Claims extraction and header injection
- Security filter configuration
- Utility methods for common JWT operations
- Spring Security integration

## Components

### SsoSecurityConfig

Spring Security configuration that sets up:
- JWT decoder with JWKS endpoint
- JWT authentication filter
- Stateless session management
- Public endpoints (health checks, actuator)

### JwtAuthenticationFilter

Servlet filter that:
- Validates JWT tokens from Authorization header
- Extracts claims (user ID, username, email, roles, groups)
- Injects claims as request attributes
- Sets up Spring Security context
- Returns 401 for invalid/expired tokens

### JwtUtil

Utility class for JWT operations:
- `extractClaim(jwt, claimName)` - Extract string claim
- `extractListClaim(jwt, claimName)` - Extract list claim as CSV
- `extractListClaimAsList(jwt, claimName)` - Extract list claim as List
- `hasRole(jwt, role)` - Check if JWT has specific role
- `hasPermission(jwt, permission)` - Check if JWT has specific permission
- `getSubject(jwt)` - Get user ID
- `getUsername(jwt)` - Get username
- `getEmail(jwt)` - Get email

## Integration

### Add Dependency

Add to your service's `pom.xml`:

```xml
<dependency>
    <groupId>com.rippler</groupId>
    <artifactId>sso-adapter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Configure Application Properties

Add to `application.properties`:

```properties
# Keycloak Configuration
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://keycloak:8080/realms/rippler
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://keycloak:8080/realms/rippler/protocol/openid-connect/certs
```

### Import Security Configuration

In your main application class or configuration:

```java
@SpringBootApplication
@Import(SsoSecurityConfig.class)
public class YourServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourServiceApplication.class, args);
    }
}
```

### Access JWT Claims in Controllers

```java
@RestController
public class YourController {
    
    @GetMapping("/api/protected")
    public ResponseEntity<String> protectedEndpoint(
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = JwtUtil.getSubject(jwt);
        String username = JwtUtil.getUsername(jwt);
        String email = JwtUtil.getEmail(jwt);
        
        if (JwtUtil.hasRole(jwt, "admin")) {
            // Admin-specific logic
        }
        
        if (JwtUtil.hasPermission(jwt, "impact:run")) {
            // Permission-specific logic
        }
        
        return ResponseEntity.ok("Hello " + username);
    }
}
```

### Access Claims from Request Attributes

When calling downstream services, claims are available as request attributes:

```java
String userId = (String) request.getAttribute("x-rippler-user-id");
String username = (String) request.getAttribute("x-rippler-username");
String email = (String) request.getAttribute("x-rippler-email");
String roles = (String) request.getAttribute("x-rippler-roles");
String groups = (String) request.getAttribute("x-rippler-groups");
```

## JWT Token Structure

Expected JWT claims from Keycloak:

```json
{
  "sub": "user|12345",
  "preferred_username": "alice",
  "email": "alice@company.com",
  "roles": ["reader", "admin", "impact-service-owner"],
  "groups": ["team-data-engineering"],
  "scp": ["impact:read", "impact:run"],
  "exp": 1234567890,
  "iss": "http://keycloak:8080/realms/rippler"
}
```

## Building

```bash
mvn clean install
```

This will install the library to your local Maven repository, making it available for other services.

## Testing

The adapter includes test dependencies for Spring Security Test. Write tests using:

```java
@SpringBootTest
@AutoConfigureMockMvc
class YourControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    @WithMockUser(username = "alice", roles = {"ADMIN"})
    void testProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/api/protected"))
               .andExpect(status().isOk());
    }
}
```

## Public Endpoints

The following endpoints are automatically excluded from JWT validation:
- `/actuator/**`
- `/health`
- `/api/v1/health`

To add more public endpoints, override the `shouldNotFilter` method in `JwtAuthenticationFilter`.

## Error Handling

The filter returns HTTP 401 (Unauthorized) with message "Invalid or expired token" when:
- JWT is malformed
- JWT signature is invalid
- JWT is expired
- JWT issuer doesn't match configured issuer
- JWKS endpoint is unreachable

## Security Considerations

- Tokens are validated on every request
- JWKS keys are cached by Spring Security
- Key rotation is handled automatically
- Stateless sessions prevent session fixation
- All requests except health checks require valid JWT
- Token expiration is enforced
- Signature verification prevents token tampering

# SSO + RBAC Integration Testing Guide

This guide provides comprehensive instructions for testing the SSO and RBAC implementation in Rippler.

## Prerequisites

- Docker and Docker Compose
- curl or Postman
- jq (optional, for JSON processing)

## Test Environment Setup

### 1. Start All Services

```bash
docker-compose up -d keycloak postgres redis auth-service audit-service api-gateway launchpad dependency-graph-engine
```

### 2. Verify Services are Running

```bash
docker-compose ps

# Check health endpoints
curl http://localhost:8080/health  # Keycloak
curl http://localhost:8761/health  # API Gateway
curl http://localhost:18008/actuator/health  # Auth Service
curl http://localhost:18011/actuator/health  # Audit Service
curl http://localhost:18007/actuator/health  # Launchpad
curl http://localhost:8006/health  # Dependency Graph Engine
```

## Keycloak Setup

### 1. Access Keycloak Admin Console

```
URL: http://localhost:8080
Username: admin
Password: admin
```

### 2. Create Realm

1. Click "Create Realm" dropdown
2. Name: `rippler`
3. Click "Create"

### 3. Create Client for UI

1. Go to **Clients** → **Create Client**
2. Client ID: `rippler-ui`
3. Client Protocol: `openid-connect`
4. Click "Next"
5. Client authentication: `Off` (public client)
6. Authorization: `Off`
7. Authentication flow: Check `Standard flow` and `Direct access grants`
8. Click "Next"
9. Root URL: `http://localhost:18000`
10. Valid redirect URIs: `http://localhost:18000/*`
11. Web origins: `http://localhost:18000`
12. Click "Save"

### 4. Configure Token Mappers

#### Add Roles Mapper

1. Go to **Clients** → **rippler-ui** → **Client scopes** → **rippler-ui-dedicated**
2. Click "Add mapper" → "By configuration" → "User Realm Role"
3. Name: `roles`
4. Token Claim Name: `roles`
5. Claim JSON Type: `String`
6. Add to userinfo: `On`
7. Click "Save"

#### Add Groups Mapper

1. Click "Add mapper" → "By configuration" → "Group Membership"
2. Name: `groups`
3. Token Claim Name: `groups`
4. Full group path: `Off`
5. Click "Save"

### 5. Create Test User

1. Go to **Users** → **Create new user**
2. Username: `testuser`
3. Email: `testuser@rippler.dev`
4. Email verified: `On`
5. Click "Create"
6. Go to **Credentials** tab
7. Click "Set password"
8. Password: `password`
9. Temporary: `Off`
10. Click "Save"

## Integration Tests

### Test 1: Get JWT Token (Direct Grant)

**Purpose:** Obtain an access token for testing

```bash
export TOKEN=$(curl -X POST http://localhost:8080/realms/rippler/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=rippler-ui" \
  -d "username=testuser" \
  -d "******" \
  -d "scope=openid profile email" | jq -r '.access_token')

echo "Access Token: $TOKEN"
```

**Expected Result:** Token successfully obtained

### Test 2: Inspect JWT Token

```bash
echo $TOKEN | cut -d'.' -f2 | base64 -d 2>/dev/null | jq
```

**Expected Claims:**
- `sub`: User ID
- `preferred_username`: "testuser"
- `email`: "testuser@rippler.dev"
- `roles`: Array of roles
- `groups`: Array of groups
- `exp`: Expiration timestamp
- `iss`: "http://localhost:8080/realms/rippler"

### Test 3: Access Protected Endpoint WITHOUT Token

**Purpose:** Verify authentication is required

```bash
curl -v http://localhost:8761/launchpad/api/v1/repositories
```

**Expected Result:** `401 Unauthorized`

### Test 4: Access Protected Endpoint WITH Token

**Purpose:** Verify JWT authentication works

```bash
curl -v http://localhost:8761/launchpad/api/v1/repositories \
  -H "Authorization: ******"
```

**Expected Result:** `200 OK` with repository list

### Test 5: Verify Claims Injection

**Purpose:** Confirm API Gateway injects user claims as headers

Create a test endpoint in launchpad that echoes headers:

```bash
curl http://localhost:8761/launchpad/actuator/health \
  -H "Authorization: ******" -v 2>&1 | grep "x-rippler"
```

**Expected Headers:**
- `x-rippler-user-id`: User ID from token
- `x-rippler-username`: "testuser"
- `x-rippler-email`: "testuser@rippler.dev"
- `x-rippler-roles`: Comma-separated roles
- `x-rippler-groups`: Comma-separated groups

### Test 6: Assign Role to User

**Purpose:** Test RBAC role assignment

```bash
# Get available roles
curl http://localhost:18008/api/v1/roles | jq

# Assign contributor role (ID: 2) to user
curl -X POST http://localhost:18008/api/v1/bindings \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "roleId": 2,
    "grantedBy": "admin"
  }' | jq
```

**Expected Result:** Role binding created successfully

### Test 7: Check Permission

**Purpose:** Verify permission checking works

```bash
curl -X POST http://localhost:18008/api/v1/check \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "permissionName": "impact:read"
  }' | jq
```

**Expected Result:**
```json
{
  "granted": true,
  "reason": "Permission granted through role: contributor",
  "matchedRole": "contributor"
}
```

### Test 8: Check Denied Permission

**Purpose:** Verify permission denial works

```bash
curl -X POST http://localhost:18008/api/v1/check \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "permissionName": "metadata:modify"
  }' | jq
```

**Expected Result (if user only has reader role):**
```json
{
  "granted": false,
  "reason": "No matching permission found"
}
```

### Test 9: Audit Log Creation

**Purpose:** Verify audit logging works

```bash
# Log a login event
curl -X POST http://localhost:18011/api/v1/audit/login \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "result": "SUCCESS",
    "ipAddress": "127.0.0.1",
    "userAgent": "curl/7.68.0",
    "details": "Integration test login"
  }' | jq

# Query audit logs
curl "http://localhost:18011/api/v1/audit?page=0&size=10" | jq
```

**Expected Result:** Audit log created and retrievable

### Test 10: Query User Audit History

**Purpose:** Retrieve all audit events for a user

```bash
curl "http://localhost:18011/api/v1/audit/principal/user|testuser" | jq
```

**Expected Result:** List of audit events for the user

### Test 11: Test Token Expiration

**Purpose:** Verify expired tokens are rejected

```bash
# Wait for token to expire (default: 5-15 minutes)
# Or use an artificially expired token

curl http://localhost:8761/launchpad/api/v1/repositories \
  -H "Authorization: ******"
```

**Expected Result:** `401 Unauthorized` with "Invalid or expired token"

### Test 12: Test Refresh Token

**Purpose:** Verify token refresh works

```bash
# Get token with refresh token
RESPONSE=$(curl -X POST http://localhost:8080/realms/rippler/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=rippler-ui" \
  -d "username=testuser" \
  -d "******" \
  -d "scope=openid profile email offline_access")

ACCESS_TOKEN=$(echo $RESPONSE | jq -r '.access_token')
REFRESH_TOKEN=$(echo $RESPONSE | jq -r '.refresh_token')

# Wait a bit, then refresh
sleep 10

NEW_TOKEN=$(curl -X POST http://localhost:8080/realms/rippler/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=refresh_token" \
  -d "client_id=rippler-ui" \
  -d "refresh_token=$REFRESH_TOKEN" | jq -r '.access_token')

echo "New Access Token: $NEW_TOKEN"
```

**Expected Result:** New access token obtained successfully

### Test 13: End-to-End Flow

**Purpose:** Test complete authentication and authorization flow

```bash
#!/bin/bash

echo "=== Rippler SSO + RBAC Integration Test ==="

# 1. Get token
echo "1. Obtaining access token..."
TOKEN=$(curl -s -X POST http://localhost:8080/realms/rippler/protocol/openid-connect/token \
  -d "grant_type=password" \
  -d "client_id=rippler-ui" \
  -d "username=testuser" \
  -d "******" | jq -r '.access_token')

if [ -z "$TOKEN" ] || [ "$TOKEN" = "null" ]; then
    echo "❌ Failed to obtain token"
    exit 1
fi
echo "✅ Token obtained"

# 2. Access protected resource via API Gateway
echo "2. Accessing protected resource..."
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" \
  http://localhost:8761/launchpad/api/v1/repositories \
  -H "Authorization: ******")

if [ "$RESPONSE" = "200" ]; then
    echo "✅ Successfully accessed protected resource"
else
    echo "❌ Failed to access protected resource (HTTP $RESPONSE)"
    exit 1
fi

# 3. Assign role
echo "3. Assigning role to user..."
BINDING=$(curl -s -X POST http://localhost:18008/api/v1/bindings \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "roleId": 2,
    "grantedBy": "admin"
  }')

if echo "$BINDING" | jq -e '.id' > /dev/null; then
    echo "✅ Role assigned successfully"
else
    echo "⚠️  Role may already be assigned"
fi

# 4. Check permission
echo "4. Checking permission..."
PERMISSION=$(curl -s -X POST http://localhost:18008/api/v1/check \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "permissionName": "impact:read"
  }')

GRANTED=$(echo "$PERMISSION" | jq -r '.granted')
if [ "$GRANTED" = "true" ]; then
    echo "✅ Permission check passed"
else
    echo "❌ Permission check failed"
    exit 1
fi

# 5. Log audit event
echo "5. Creating audit log..."
AUDIT=$(curl -s -X POST http://localhost:18011/api/v1/audit/login \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "result": "SUCCESS",
    "ipAddress": "127.0.0.1",
    "details": "Integration test"
  }')

if echo "$AUDIT" | jq -e '.id' > /dev/null; then
    echo "✅ Audit log created"
else
    echo "❌ Failed to create audit log"
    exit 1
fi

echo ""
echo "=== All Tests Passed ✅ ==="
```

**Expected Result:** All tests pass

## Performance Tests

### Test Token Validation Performance

```bash
# Warm up
for i in {1..10}; do
  curl -s http://localhost:8761/launchpad/actuator/health \
    -H "Authorization: ******" > /dev/null
done

# Measure
time for i in {1..100}; do
  curl -s http://localhost:8761/launchpad/actuator/health \
    -H "Authorization: ******" > /dev/null
done
```

**Expected Result:** < 50ms average response time

### Test Permission Check Caching

```bash
# First call (cache miss)
time curl -s -X POST http://localhost:18008/api/v1/check \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "permissionName": "impact:read"
  }' > /dev/null

# Second call (cache hit)
time curl -s -X POST http://localhost:18008/api/v1/check \
  -H "Content-Type: application/json" \
  -d '{
    "principalSubject": "user|testuser",
    "permissionName": "impact:read"
  }' > /dev/null
```

**Expected Result:** Second call significantly faster (< 10ms)

## Troubleshooting

### Issue: "401 Unauthorized" even with valid token

**Solution:**
1. Check Keycloak is running: `docker-compose ps keycloak`
2. Verify JWKS URL: `curl http://localhost:8080/realms/rippler/protocol/openid-connect/certs`
3. Check token hasn't expired: Decode token and check `exp` claim
4. Verify issuer matches: Token `iss` should match config

### Issue: Headers not injected by API Gateway

**Solution:**
1. Check API Gateway logs: `docker-compose logs api-gateway`
2. Verify JwtClaimsFilter is registered
3. Ensure token has required claims

### Issue: Permission always denied

**Solution:**
1. Verify role is assigned: `curl http://localhost:18008/api/v1/bindings?user=user|testuser`
2. Check role has permission: `curl http://localhost:18008/api/v1/roles`
3. Review audit logs: `curl http://localhost:18011/api/v1/audit/eventType/PERMISSION_DENIED`

## Clean Up

```bash
# Stop all services
docker-compose down

# Remove volumes (WARNING: deletes all data)
docker-compose down -v

# Restart fresh
docker-compose up -d
```

## Next Steps

1. Implement UI login flow with OIDC
2. Add method-level security annotations
3. Implement service-to-service authentication
4. Add MFA support in Keycloak
5. Set up monitoring and alerting

## References

- [SSO + RBAC Setup Guide](/docs/SSO_RBAC_SETUP.md)
- [Quick Start Guide](/QUICKSTART.md)
- [Security Summary](/SECURITY_SUMMARY.md)
- [Keycloak Documentation](https://www.keycloak.org/docs)

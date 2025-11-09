#!/bin/bash
# Test script for Dependency Graph Service API
# Usage: ./test-api.sh [base_url]
# Default base_url: http://localhost:8006

BASE_URL=${1:-http://localhost:8006}
API_BASE="$BASE_URL/api/v1"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Dependency Graph Service API Tests${NC}"
echo -e "${BLUE}Base URL: $BASE_URL${NC}"
echo -e "${BLUE}========================================${NC}\n"

# Function to test an endpoint
test_endpoint() {
    local name=$1
    local method=$2
    local endpoint=$3
    local expected_status=${4:-200}
    
    echo -e "${BLUE}Testing: $name${NC}"
    echo -e "  Endpoint: $method $endpoint"
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" "$endpoint")
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$endpoint")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" -eq "$expected_status" ]; then
        echo -e "  ${GREEN}✓ Status: $http_code (Expected: $expected_status)${NC}"
        echo -e "  Response preview: $(echo "$body" | jq -c '.' 2>/dev/null | head -c 100)..."
    else
        echo -e "  ${RED}✗ Status: $http_code (Expected: $expected_status)${NC}"
        echo -e "  Response: $body"
    fi
    echo ""
}

# Test 1: Health Check
test_endpoint "Health Check" "GET" "$API_BASE/health" 200

# Test 2: Service Info
test_endpoint "Service Info" "GET" "$API_BASE/info" 200

# Test 3: Get Complete Graph
test_endpoint "Get Complete Graph" "GET" "$API_BASE/graph" 200

# Test 4: Get Downstream Dependencies (valid service)
test_endpoint "Get Downstream (api-gateway)" "GET" "$API_BASE/graph/downstream/api-gateway" 200

# Test 5: Get Downstream Dependencies (another service)
test_endpoint "Get Downstream (webhook-handler)" "GET" "$API_BASE/graph/downstream/webhook-handler" 200

# Test 6: Get Downstream Dependencies (leaf node)
test_endpoint "Get Downstream (embedding-server)" "GET" "$API_BASE/graph/downstream/embedding-server" 200

# Test 7: Get Downstream Dependencies (invalid service)
test_endpoint "Get Downstream (non-existent)" "GET" "$API_BASE/graph/downstream/non-existent-service" 404

# Test 8: Export Graph for UI
test_endpoint "Export Graph for UI" "GET" "$API_BASE/graph/export" 200

# Test 9: Refresh Graph
test_endpoint "Refresh Graph" "POST" "$API_BASE/graph/refresh" 200

# Wait for refresh to complete
sleep 2

# Test 10: Get Graph After Refresh
test_endpoint "Get Graph After Refresh" "GET" "$API_BASE/graph" 200

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Detailed Analysis Examples${NC}"
echo -e "${BLUE}========================================${NC}\n"

# Example 1: Show impact scores
echo -e "${BLUE}Example 1: Impact Scores for All Services${NC}"
curl -s "$API_BASE/graph" | jq -r '.nodes[] | "\(.service_id): \(.dependencies | length) dependencies, \(.dependents | length) dependents"'
echo ""

# Example 2: Show highest impact services
echo -e "${BLUE}Example 2: Services with Highest Impact${NC}"
for service in api-gateway webhook-handler impact-analyzer; do
    impact=$(curl -s "$API_BASE/graph/downstream/$service" | jq -r '.impact_score')
    total=$(curl -s "$API_BASE/graph/downstream/$service" | jq -r '.total_impacted')
    echo "  $service: Impact Score = $impact%, Affects $total services"
done
echo ""

# Example 3: Show circular dependencies
echo -e "${BLUE}Example 3: Checking for Circular Dependencies${NC}"
for service in api-gateway webhook-handler impact-analyzer; do
    circular=$(curl -s "$API_BASE/graph/downstream/$service" | jq -r '.circular_dependencies | length')
    if [ "$circular" -gt 0 ]; then
        echo -e "  ${RED}✗ $service has $circular circular dependencies${NC}"
    else
        echo -e "  ${GREEN}✓ $service has no circular dependencies${NC}"
    fi
done
echo ""

# Example 4: Show dependency paths
echo -e "${BLUE}Example 4: Dependency Paths from api-gateway${NC}"
curl -s "$API_BASE/graph/downstream/api-gateway" | jq -r '.dependency_paths[] | join(" -> ")'
echo ""

# Example 5: Graph statistics
echo -e "${BLUE}Example 5: Graph Statistics${NC}"
graph_data=$(curl -s "$API_BASE/graph")
total_services=$(echo "$graph_data" | jq '.total_services')
total_edges=$(echo "$graph_data" | jq '.edges | length')
last_updated=$(echo "$graph_data" | jq -r '.last_updated')
echo "  Total Services: $total_services"
echo "  Total Dependencies: $total_edges"
echo "  Last Updated: $last_updated"
echo ""

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}All tests completed!${NC}"
echo -e "${GREEN}========================================${NC}"

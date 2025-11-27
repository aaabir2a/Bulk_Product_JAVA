#!/bin/bash

# ========================================
# Bulk Product Upload API - Test Scripts
# ========================================

BASE_URL="http://localhost:8080"
TOKEN=""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# ========================================
# Helper Functions
# ========================================

print_header() {
    echo -e "\n${YELLOW}========================================${NC}"
    echo -e "${YELLOW}$1${NC}"
    echo -e "${YELLOW}========================================${NC}\n"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# ========================================
# Test 1: Register User
# ========================================
test_register() {
    print_header "Test 1: Register User"
    
    RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${BASE_URL}/api/v1/auth/register" \
        -H "Content-Type: application/json" \
        -d '{
            "username": "testuser_'$(date +%s)'",
            "email": "testuser_'$(date +%s)'@example.com",
            "password": "SecurePass123!"
        }')
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
    BODY=$(echo "$RESPONSE" | sed '$d')
    
    if [ "$HTTP_CODE" -eq 201 ]; then
        print_success "User registered successfully"
        TOKEN=$(echo "$BODY" | jq -r '.token')
        echo "Token: $TOKEN"
        return 0
    else
        print_error "Registration failed (HTTP $HTTP_CODE)"
        echo "$BODY" | jq .
        return 1
    fi
}

# ========================================
# Test 2: Login User
# ========================================
test_login() {
    print_header "Test 2: Login User"
    
    RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${BASE_URL}/api/v1/auth/login" \
        -H "Content-Type: application/json" \
        -d '{
            "username": "testuser",
            "password": "SecurePass123!"
        }')
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
    BODY=$(echo "$RESPONSE" | sed '$d')
    
    if [ "$HTTP_CODE" -eq 200 ]; then
        print_success "Login successful"
        TOKEN=$(echo "$BODY" | jq -r '.token')
        return 0
    else
        print_error "Login failed (HTTP $HTTP_CODE)"
        echo "$BODY" | jq .
        return 1
    fi
}

# ========================================
# Test 3: Bulk Upload Products
# ========================================
test_bulk_upload() {
    print_header "Test 3: Bulk Upload Products"
    
    if [ -z "$TOKEN" ]; then
        print_error "No authentication token available"
        return 1
    fi
    
    # Create test image files
    convert -size 800x600 xc:blue test_image1.jpg 2>/dev/null || {
        # Fallback if ImageMagick not available
        echo "Creating dummy image files..."
        dd if=/dev/urandom of=test_image1.jpg bs=1024 count=100 2>/dev/null
        dd if=/dev/urandom of=test_image2.jpg bs=1024 count=100 2>/dev/null
    }
    
    METADATA='[
        {
            "name": "Test Product 1",
            "description": "Test product description 1",
            "price": 99.99,
            "category": "Electronics",
            "sku": "TEST-001"
        },
        {
            "name": "Test Product 2",
            "description": "Test product description 2",
            "price": 149.99,
            "category": "Accessories",
            "sku": "TEST-002"
        }
    ]'
    
    RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${BASE_URL}/api/v1/products/bulk-upload" \
        -H "Authorization: Bearer $TOKEN" \
        -F "files=@test_image1.jpg" \
        -F "files=@test_image2.jpg" \
        -F "metadata=$METADATA")
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
    BODY=$(echo "$RESPONSE" | sed '$d')
    
    # Clean up test images
    rm -f test_image1.jpg test_image2.jpg
    
    if [ "$HTTP_CODE" -eq 200 ] || [ "$HTTP_CODE" -eq 207 ]; then
        print_success "Bulk upload completed"
        echo "$BODY" | jq .
        return 0
    else
        print_error "Bulk upload failed (HTTP $HTTP_CODE)"
        echo "$BODY" | jq .
        return 1
    fi
}

# ========================================
# Test 4: Get All Products
# ========================================
test_get_all_products() {
    print_header "Test 4: Get All Products"
    
    if [ -z "$TOKEN" ]; then
        print_error "No authentication token available"
        return 1
    fi
    
    RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "${BASE_URL}/api/v1/products" \
        -H "Authorization: Bearer $TOKEN")
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
    BODY=$(echo "$RESPONSE" | sed '$d')
    
    if [ "$HTTP_CODE" -eq 200 ]; then
        print_success "Products retrieved successfully"
        TOTAL=$(echo "$BODY" | jq -r '.totalProducts')
        echo "Total products: $TOTAL"
        return 0
    else
        print_error "Get products failed (HTTP $HTTP_CODE)"
        echo "$BODY" | jq .
        return 1
    fi
}

# ========================================
# Test 5: Health Check
# ========================================
test_health_check() {
    print_header "Test 5: Health Check"
    
    RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "${BASE_URL}/actuator/health")
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
    BODY=$(echo "$RESPONSE" | sed '$d')
    
    if [ "$HTTP_CODE" -eq 200 ]; then
        print_success "Health check passed"
        echo "$BODY" | jq .
        return 0
    else
        print_error "Health check failed (HTTP $HTTP_CODE)"
        return 1
    fi
}

# ========================================
# Main Execution
# ========================================

echo -e "\n${YELLOW}╔═══════════════════════════════════════╗${NC}"
echo -e "${YELLOW}║  Bulk Product Upload API Test Suite  ║${NC}"
echo -e "${YELLOW}╚═══════════════════════════════════════╝${NC}\n"

# Check prerequisites
command -v curl >/dev/null 2>&1 || { print_error "curl is required"; exit 1; }
command -v jq >/dev/null 2>&1 || { print_error "jq is required"; exit 1; }

# Run tests
TESTS_PASSED=0
TESTS_FAILED=0

test_health_check && ((TESTS_PASSED++)) || ((TESTS_FAILED++))
test_register && ((TESTS_PASSED++)) || ((TESTS_FAILED++))
test_get_all_products && ((TESTS_PASSED++)) || ((TESTS_FAILED++))

# Summary
print_header "Test Summary"
echo -e "${GREEN}Passed: $TESTS_PASSED${NC}"
echo -e "${RED}Failed: $TESTS_FAILED${NC}"

if [ $TESTS_FAILED -eq 0 ]; then
    echo -e "\n${GREEN}All tests passed!${NC}\n"
    exit 0
else
    echo -e "\n${RED}Some tests failed!${NC}\n"
    exit 1
fi

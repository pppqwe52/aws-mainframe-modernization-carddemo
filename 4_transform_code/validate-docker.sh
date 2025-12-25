#!/bin/bash

# CardDemo Docker Configuration Validation Script
# This script validates Docker configurations before deployment

set -e

echo "======================================"
echo "CardDemo Docker Validation"
echo "======================================"
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Counters
PASSED=0
FAILED=0
WARNINGS=0

# Function to print status
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASS${NC}: $2"
        ((PASSED++))
    else
        echo -e "${RED}✗ FAIL${NC}: $2"
        ((FAILED++))
    fi
}

print_warning() {
    echo -e "${YELLOW}⚠ WARNING${NC}: $1"
    ((WARNINGS++))
}

print_info() {
    echo -e "${BLUE}ℹ INFO${NC}: $1"
}

# Check Docker installation
echo "1. Checking Docker installation..."
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version)
    print_status 0 "Docker is installed: $DOCKER_VERSION"
else
    print_status 1 "Docker is not installed"
fi

# Check Docker Compose installation
echo ""
echo "2. Checking Docker Compose installation..."
if command -v docker-compose &> /dev/null; then
    COMPOSE_VERSION=$(docker-compose --version)
    print_status 0 "Docker Compose is installed: $COMPOSE_VERSION"
else
    print_status 1 "Docker Compose is not installed"
fi

# Check if Docker daemon is running
echo ""
echo "3. Checking Docker daemon..."
if docker info &> /dev/null; then
    print_status 0 "Docker daemon is running"
else
    print_status 1 "Docker daemon is not running"
fi

# Validate docker-compose.yml
echo ""
echo "4. Validating docker-compose.yml..."
if docker-compose config > /dev/null 2>&1; then
    print_status 0 "docker-compose.yml is valid"
else
    print_status 1 "docker-compose.yml has syntax errors"
fi

# Validate docker-compose.dev.yml
echo ""
echo "5. Validating docker-compose.dev.yml..."
if docker-compose -f docker-compose.yml -f docker-compose.dev.yml config > /dev/null 2>&1; then
    print_status 0 "docker-compose.dev.yml is valid"
else
    print_status 1 "docker-compose.dev.yml has syntax errors"
fi

# Check if .env file exists
echo ""
echo "6. Checking environment configuration..."
if [ -f .env ]; then
    print_status 0 ".env file exists"
    
    # Check for default passwords
    if grep -q "carddemo123" .env; then
        print_warning "Default PostgreSQL password detected in .env"
    fi
    
    if grep -q "redis123" .env; then
        print_warning "Default Redis password detected in .env"
    fi
    
    if grep -q "carddemo-production-secret-key-change-this-in-production" .env; then
        print_warning "Default JWT secret detected in .env"
    fi
else
    print_warning ".env file not found (will use defaults from docker-compose.yml)"
fi

# Validate backend Dockerfile
echo ""
echo "7. Validating backend Dockerfile..."
if [ -f backend/Dockerfile ]; then
    print_status 0 "backend/Dockerfile exists"
    
    # Check for multi-stage build
    if grep -q "FROM.*AS builder" backend/Dockerfile; then
        print_status 0 "Backend uses multi-stage build"
    else
        print_status 1 "Backend does not use multi-stage build"
    fi
    
    # Check for health check
    if grep -q "HEALTHCHECK" backend/Dockerfile; then
        print_status 0 "Backend has health check configured"
    else
        print_status 1 "Backend missing health check"
    fi
    
    # Check for exposed port
    if grep -q "EXPOSE 8080" backend/Dockerfile; then
        print_status 0 "Backend exposes port 8080"
    else
        print_status 1 "Backend does not expose port 8080"
    fi
else
    print_status 1 "backend/Dockerfile not found"
fi

# Validate frontend Dockerfile
echo ""
echo "8. Validating frontend Dockerfile..."
if [ -f frontend/Dockerfile ]; then
    print_status 0 "frontend/Dockerfile exists"
    
    # Check for multi-stage build
    if grep -q "FROM.*AS builder" frontend/Dockerfile; then
        print_status 0 "Frontend uses multi-stage build"
    else
        print_status 1 "Frontend does not use multi-stage build"
    fi
    
    # Check for Nginx
    if grep -q "FROM nginx" frontend/Dockerfile; then
        print_status 0 "Frontend uses Nginx"
    else
        print_status 1 "Frontend does not use Nginx"
    fi
    
    # Check for health check
    if grep -q "HEALTHCHECK" frontend/Dockerfile; then
        print_status 0 "Frontend has health check configured"
    else
        print_status 1 "Frontend missing health check"
    fi
else
    print_status 1 "frontend/Dockerfile not found"
fi

# Validate nginx configuration
echo ""
echo "9. Validating Nginx configuration..."
if [ -f frontend/nginx.conf ]; then
    print_status 0 "frontend/nginx.conf exists"
    
    # Check for security headers
    if grep -q "X-Frame-Options" frontend/nginx.conf; then
        print_status 0 "Nginx has X-Frame-Options header"
    else
        print_status 1 "Nginx missing X-Frame-Options header"
    fi
    
    if grep -q "X-Content-Type-Options" frontend/nginx.conf; then
        print_status 0 "Nginx has X-Content-Type-Options header"
    else
        print_status 1 "Nginx missing X-Content-Type-Options header"
    fi
    
    if grep -q "X-XSS-Protection" frontend/nginx.conf; then
        print_status 0 "Nginx has X-XSS-Protection header"
    else
        print_status 1 "Nginx missing X-XSS-Protection header"
    fi
    
    # Check for API proxy
    if grep -q "proxy_pass.*backend" frontend/nginx.conf; then
        print_status 0 "Nginx has API proxy configured"
    else
        print_status 1 "Nginx missing API proxy configuration"
    fi
    
    # Check for SSL/TLS configuration
    if grep -q "ssl_protocols" frontend/nginx.conf; then
        print_status 0 "Nginx has SSL/TLS configuration"
    else
        print_warning "Nginx missing SSL/TLS configuration (may be intentional for development)"
    fi
else
    print_status 1 "frontend/nginx.conf not found"
fi

# Check for required backend files
echo ""
echo "10. Checking backend files..."
if [ -f backend/pom.xml ]; then
    print_status 0 "backend/pom.xml exists"
else
    print_status 1 "backend/pom.xml not found"
fi

# Check for required frontend files
echo ""
echo "11. Checking frontend files..."
if [ -f frontend/package.json ]; then
    print_status 0 "frontend/package.json exists"
else
    print_status 1 "frontend/package.json not found"
fi

# Check available disk space
echo ""
echo "12. Checking system resources..."
AVAILABLE_SPACE=$(df -h . | awk 'NR==2 {print $4}')
print_info "Available disk space: $AVAILABLE_SPACE"

if command -v docker &> /dev/null && docker info &> /dev/null; then
    DOCKER_MEMORY=$(docker info --format '{{.MemTotal}}' 2>/dev/null || echo "Unknown")
    print_info "Docker memory: $DOCKER_MEMORY"
fi

# Summary
echo ""
echo "======================================"
echo "Validation Summary"
echo "======================================"
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo -e "${YELLOW}Warnings: $WARNINGS${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ All critical checks passed!${NC}"
    echo ""
    echo "Next steps:"
    echo "  1. Review and update .env file with production values"
    echo "  2. Run 'make build' to build Docker images"
    echo "  3. Run 'make up' to start services"
    echo "  4. Run 'make health' to verify services are healthy"
    exit 0
else
    echo -e "${RED}✗ Some checks failed. Please fix the issues before proceeding.${NC}"
    exit 1
fi

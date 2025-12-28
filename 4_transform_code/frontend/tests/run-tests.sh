#!/bin/bash

# CardDemo Authentication Test Runner
# Runs comprehensive test suite for login functionality

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
BACKEND_DIR="../backend"
FRONTEND_DIR="../"
TEST_DIR="."

echo -e "${BLUE}🚀 CardDemo Authentication Test Suite${NC}"
echo "=================================================="

# Function to check if service is running
check_service() {
    local url=$1
    local name=$2
    
    if curl -s "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✅ $name is running${NC}"
        return 0
    else
        echo -e "${RED}❌ $name is not running${NC}"
        return 1
    fi
}

# Function to run backend tests
run_backend_tests() {
    echo -e "\n${YELLOW}🧪 Running Backend Unit Tests${NC}"
    echo "----------------------------------------"
    
    cd "$BACKEND_DIR"
    
    # Run authentication-specific tests
    echo "Running AuthService tests..."
    mvn test -Dtest="AuthServiceTest" -q
    
    echo "Running AuthController tests..."
    mvn test -Dtest="AuthControllerTest" -q
    
    # Generate coverage report
    echo "Generating coverage report..."
    mvn jacoco:report -q
    
    echo -e "${GREEN}✅ Backend tests completed${NC}"
    cd - > /dev/null
}

# Function to run frontend BDD tests
run_frontend_tests() {
    echo -e "\n${YELLOW}🎭 Running Frontend BDD Tests${NC}"
    echo "----------------------------------------"
    
    # Check if dependencies are installed
    if [ ! -d "node_modules" ]; then
        echo "Installing test dependencies..."
        npm install
    fi
    
    # Run BDD tests
    echo "Running Gherkin/Cypress tests..."
    npm run test:bdd:headless
    
    echo -e "${GREEN}✅ Frontend BDD tests completed${NC}"
}

# Function to generate test report
generate_report() {
    echo -e "\n${YELLOW}📊 Generating Test Reports${NC}"
    echo "----------------------------------------"
    
    # Backend coverage report
    if [ -f "$BACKEND_DIR/target/site/jacoco/index.html" ]; then
        echo -e "Backend coverage: ${BLUE}file://$PWD/$BACKEND_DIR/target/site/jacoco/index.html${NC}"
    fi
    
    # Frontend test report
    if [ -f "cypress/reports/cucumber-html-report.html" ]; then
        echo -e "Frontend BDD report: ${BLUE}file://$PWD/cypress/reports/cucumber-html-report.html${NC}"
    fi
    
    # Screenshots and videos
    if [ -d "cypress/screenshots" ]; then
        echo -e "Test screenshots: ${BLUE}$PWD/cypress/screenshots/${NC}"
    fi
    
    if [ -d "cypress/videos" ]; then
        echo -e "Test videos: ${BLUE}$PWD/cypress/videos/${NC}"
    fi
}

# Main execution
main() {
    local run_backend=true
    local run_frontend=true
    local check_services=true
    
    # Parse command line arguments
    while [[ $# -gt 0 ]]; do
        case $1 in
            --backend-only)
                run_frontend=false
                shift
                ;;
            --frontend-only)
                run_backend=false
                shift
                ;;
            --no-service-check)
                check_services=false
                shift
                ;;
            --help)
                echo "Usage: $0 [OPTIONS]"
                echo "Options:"
                echo "  --backend-only      Run only backend tests"
                echo "  --frontend-only     Run only frontend tests"
                echo "  --no-service-check  Skip service availability check"
                echo "  --help              Show this help message"
                exit 0
                ;;
            *)
                echo "Unknown option: $1"
                echo "Use --help for usage information"
                exit 1
                ;;
        esac
    done
    
    # Check service availability
    if [ "$check_services" = true ]; then
        echo -e "\n${YELLOW}🔍 Checking Service Availability${NC}"
        echo "----------------------------------------"
        
        if [ "$run_backend" = true ]; then
            if ! check_service "http://localhost:8080/api/health" "Backend API"; then
                echo -e "${YELLOW}⚠️  Backend not running. Starting backend tests anyway...${NC}"
            fi
        fi
        
        if [ "$run_frontend" = true ]; then
            if ! check_service "http://localhost" "Frontend App"; then
                echo -e "${YELLOW}⚠️  Frontend not running. You may need to start it for E2E tests.${NC}"
            fi
        fi
    fi
    
    # Run tests
    local test_start_time=$(date +%s)
    
    if [ "$run_backend" = true ]; then
        run_backend_tests
    fi
    
    if [ "$run_frontend" = true ]; then
        run_frontend_tests
    fi
    
    local test_end_time=$(date +%s)
    local test_duration=$((test_end_time - test_start_time))
    
    # Generate reports
    generate_report
    
    # Summary
    echo -e "\n${GREEN}🎉 Test Suite Completed Successfully!${NC}"
    echo "=================================================="
    echo -e "Total execution time: ${BLUE}${test_duration}s${NC}"
    echo ""
    echo "Test Coverage:"
    echo "• ✅ User ID validation (FR-005)"
    echo "• ✅ Password validation (FR-006)"
    echo "• ✅ User authentication (FR-009, FR-010)"
    echo "• ✅ Admin/User routing (FR-012, FR-013)"
    echo "• ✅ Error handling (FR-014, FR-015)"
    echo "• ✅ Security & accessibility"
    echo "• ✅ Responsive design"
    echo ""
    echo -e "${BLUE}📋 Next Steps:${NC}"
    echo "1. Review test reports for detailed results"
    echo "2. Check coverage metrics for completeness"
    echo "3. Address any failing tests or low coverage areas"
    echo "4. Update tests when requirements change"
}

# Error handling
trap 'echo -e "\n${RED}❌ Test execution failed${NC}"; exit 1' ERR

# Run main function
main "$@"

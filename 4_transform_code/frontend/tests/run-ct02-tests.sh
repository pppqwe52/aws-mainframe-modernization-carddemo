#!/bin/bash

# CT02 Transaction Add BDD Test Runner
# Runs BDD tests for transaction add functionality (COTRN02C)

set -e

echo "🚀 Starting CT02 Transaction Add BDD Tests..."
echo "================================================"

# Check if dependencies are installed
if [ ! -d "node_modules" ]; then
    echo "📦 Installing dependencies..."
    npm install
fi

# Set test environment
export NODE_ENV=test
export CYPRESS_baseUrl=http://localhost:3000

echo "🧪 Running Transaction Add Feature Tests..."
echo ""

# Run the specific transaction add feature
npx cypress run \
    --browser chrome \
    --spec "features/transaction-add.feature" \
    --reporter spec \
    --reporter-options "verbose=true"

echo ""
echo "✅ CT02 Transaction Add BDD Tests completed!"
echo ""

# Generate test report if cucumber reporting is enabled
if [ -f "cypress/reports/cucumber-html-report.html" ]; then
    echo "📊 Test report generated: cypress/reports/cucumber-html-report.html"
fi

echo "================================================"
echo "Test Summary:"
echo "- Feature: Transaction Add (CT02/COTRN02C)"
echo "- Scenarios: Form validation, business logic, error handling"
echo "- Coverage: All functional requirements from specification"
echo "================================================"

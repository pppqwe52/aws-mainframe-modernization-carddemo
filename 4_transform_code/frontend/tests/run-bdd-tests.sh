#!/bin/bash

# CardDemo Frontend BDD Test Runner
# 執行 Cypress BDD 測試的腳本

set -e

echo "🚀 Starting CardDemo Frontend BDD Tests..."

# 檢查是否有 Node.js 和 npm
if ! command -v node &> /dev/null; then
    echo "❌ Node.js is not installed. Please install Node.js first."
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo "❌ npm is not installed. Please install npm first."
    exit 1
fi

# 檢查前端應用是否在運行
echo "🔍 Checking if frontend application is running..."
if ! curl -s http://localhost > /dev/null; then
    echo "❌ Frontend application is not running on http://localhost"
    echo "Please start the frontend application first:"
    echo "  docker-compose up frontend"
    exit 1
fi

echo "✅ Frontend application is running"

# 安裝依賴（如果需要）
if [ ! -d "node_modules" ]; then
    echo "📦 Installing dependencies..."
    npm install
fi

# 設置測試環境變數
export CYPRESS_baseUrl="http://localhost"
export CYPRESS_enableA11yTesting=false

# 清理舊的測試報告
echo "🧹 Cleaning up old test reports..."
rm -rf cypress/reports/*
rm -rf cypress/screenshots/*
rm -rf cypress/videos/*

# 執行測試
echo "🧪 Running BDD tests..."

# 檢查是否有 --headed 參數
if [[ "$*" == *"--headed"* ]]; then
    echo "Running tests in headed mode..."
    npx cypress run --browser chrome --headed --spec "features/**/*.feature"
elif [[ "$*" == *"--open"* ]]; then
    echo "Opening Cypress Test Runner..."
    npx cypress open --browser chrome
else
    echo "Running tests in headless mode..."
    npx cypress run --browser chrome --headless --spec "features/**/*.feature"
fi

# 檢查測試結果
if [ $? -eq 0 ]; then
    echo "✅ All tests passed!"
    
    # 顯示報告位置
    if [ -f "cypress/reports/cucumber-html-report.html" ]; then
        echo "📊 Test report generated: cypress/reports/cucumber-html-report.html"
        echo "   Open this file in your browser to view detailed results"
    fi
    
    echo ""
    echo "🎉 BDD Test Execution Complete!"
    echo ""
    echo "Test Summary:"
    echo "- Feature files: features/*.feature"
    echo "- Step definitions: step_definitions/*.ts"
    echo "- Reports: cypress/reports/"
    echo "- Screenshots: cypress/screenshots/ (if any failures)"
    echo "- Videos: cypress/videos/ (if enabled)"
    
else
    echo "❌ Some tests failed!"
    echo ""
    echo "Check the following for debugging:"
    echo "- Screenshots: cypress/screenshots/"
    echo "- Videos: cypress/videos/"
    echo "- Console output above"
    echo ""
    echo "Common issues:"
    echo "1. Frontend app not running on http://localhost:3000"
    echo "2. Backend API not responding correctly"
    echo "3. Test data setup issues"
    echo "4. Element selectors changed in frontend"
    
    exit 1
fi

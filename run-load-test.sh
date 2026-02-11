#!/bin/bash

# CardDemo Load Testing Script
echo "🚀 Starting CardDemo Load Test..."

# 檢查 JMeter 是否安裝
if ! command -v jmeter &> /dev/null; then
    echo "❌ JMeter not found. Please install JMeter first."
    echo "   brew install jmeter (macOS)"
    echo "   Or download from: https://jmeter.apache.org/download_jmeter.cgi"
    exit 1
fi

# 設定變數
TEST_PLAN="load-test.jmx"
RESULTS_DIR="load-test-results"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
RESULTS_FILE="${RESULTS_DIR}/results_${TIMESTAMP}.jtl"
REPORT_DIR="${RESULTS_DIR}/html_report_${TIMESTAMP}"

# 創建結果目錄
mkdir -p "$RESULTS_DIR"

echo "📊 Test Configuration:"
echo "   - Test Plan: $TEST_PLAN"
echo "   - Results File: $RESULTS_FILE"
echo "   - HTML Report: $REPORT_DIR"
echo "   - Target: carddemo-alb-118739577.us-east-1.elb.amazonaws.com"
echo ""

# 執行壓測
echo "🔥 Running load test..."
jmeter -n -t "$TEST_PLAN" -l "$RESULTS_FILE" -e -o "$REPORT_DIR"

# 檢查執行結果
if [ $? -eq 0 ]; then
    echo "✅ Load test completed successfully!"
    echo ""
    echo "📈 Results:"
    echo "   - Raw results: $RESULTS_FILE"
    echo "   - HTML report: $REPORT_DIR/index.html"
    echo ""
    echo "🌐 Open HTML report:"
    echo "   open $REPORT_DIR/index.html"
else
    echo "❌ Load test failed!"
    exit 1
fi

# 顯示基本統計
echo ""
echo "📊 Quick Stats:"
if [ -f "$RESULTS_FILE" ]; then
    total_requests=$(wc -l < "$RESULTS_FILE")
    echo "   - Total Requests: $((total_requests - 1))"  # 減去標題行
    
    # 計算成功率
    success_count=$(awk -F',' 'NR>1 && $8=="true" {count++} END {print count+0}' "$RESULTS_FILE")
    if [ "$success_count" -gt 0 ]; then
        success_rate=$(echo "scale=2; $success_count * 100 / ($total_requests - 1)" | bc)
        echo "   - Success Rate: ${success_rate}%"
    fi
fi

echo ""
echo "🔍 Monitor your application:"
echo "   - CloudWatch Metrics: https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#metricsV2:graph=~();query=AWS%2FECS"
echo "   - ECS Service: https://console.aws.amazon.com/ecs/home?region=us-east-1#/clusters/carddemo-cluster/services"
echo ""
echo "✨ Load test completed!"

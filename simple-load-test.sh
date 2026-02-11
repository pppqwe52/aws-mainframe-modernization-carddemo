#!/bin/bash

echo "🚀 Starting Simple Load Test..."

ALB_URL="carddemo-frontend-alb-1774786821.us-east-1.elb.amazonaws.com"
CONCURRENT_USERS=10
REQUESTS_PER_USER=20
TOTAL_REQUESTS=$((CONCURRENT_USERS * REQUESTS_PER_USER))

echo "📊 Test Configuration:"
echo "   - Target: $ALB_URL"
echo "   - Concurrent Users: $CONCURRENT_USERS"
echo "   - Requests per User: $REQUESTS_PER_USER"
echo "   - Total Requests: $TOTAL_REQUESTS"
echo ""

# 創建結果目錄
mkdir -p load-test-results
RESULTS_FILE="load-test-results/simple_load_test_$(date +%Y%m%d_%H%M%S).log"

echo "🔥 Running load test..."

# 健康檢查測試
echo "Testing Health Check endpoint..."
for i in $(seq 1 $CONCURRENT_USERS); do
  {
    for j in $(seq 1 $REQUESTS_PER_USER); do
      start_time=$(date +%s%3N)
      response=$(curl -s -w "%{http_code},%{time_total}" -o /dev/null "http://$ALB_URL/api/actuator/health")
      end_time=$(date +%s%3N)
      echo "$(date '+%Y-%m-%d %H:%M:%S'),health_check,user_$i,request_$j,$response,$((end_time - start_time))" >> "$RESULTS_FILE"
    done
  } &
done

# 等待所有後台進程完成
wait

echo "✅ Health check test completed!"

# 登入 API 測試
echo "Testing Login API endpoint..."
for i in $(seq 1 $CONCURRENT_USERS); do
  {
    for j in $(seq 1 $REQUESTS_PER_USER); do
      start_time=$(date +%s%3N)
      response=$(curl -s -w "%{http_code},%{time_total}" -o /dev/null \
        -X POST "http://$ALB_URL/api/v1/auth/signin" \
        -H "Content-Type: application/json" \
        -d '{"userId":"USER0001","password":"PASSWORD"}')
      end_time=$(date +%s%3N)
      echo "$(date '+%Y-%m-%d %H:%M:%S'),login_api,user_$i,request_$j,$response,$((end_time - start_time))" >> "$RESULTS_FILE"
    done
  } &
done

# 等待所有後台進程完成
wait

echo "✅ Login API test completed!"

# 分析結果
echo ""
echo "📊 Test Results:"
echo "   - Results file: $RESULTS_FILE"

if [ -f "$RESULTS_FILE" ]; then
    total_requests=$(wc -l < "$RESULTS_FILE")
    success_count=$(grep -c ",200," "$RESULTS_FILE")
    error_count=$(grep -v ",200," "$RESULTS_FILE" | wc -l)
    
    echo "   - Total Requests: $total_requests"
    echo "   - Successful (200): $success_count"
    echo "   - Errors: $error_count"
    
    if [ "$total_requests" -gt 0 ]; then
        success_rate=$(echo "scale=2; $success_count * 100 / $total_requests" | bc 2>/dev/null || echo "N/A")
        echo "   - Success Rate: ${success_rate}%"
    fi
    
    # 顯示響應時間統計
    echo ""
    echo "📈 Response Time Analysis:"
    awk -F',' '{print $6}' "$RESULTS_FILE" | sort -n | awk '
    {
        times[NR] = $1
        sum += $1
    }
    END {
        if (NR > 0) {
            printf "   - Average: %.3f seconds\n", sum/NR
            printf "   - Min: %.3f seconds\n", times[1]
            printf "   - Max: %.3f seconds\n", times[NR]
            if (NR % 2 == 1) {
                printf "   - Median: %.3f seconds\n", times[(NR+1)/2]
            } else {
                printf "   - Median: %.3f seconds\n", (times[NR/2] + times[NR/2+1])/2
            }
        }
    }'
fi

echo ""
echo "✨ Load test completed!"

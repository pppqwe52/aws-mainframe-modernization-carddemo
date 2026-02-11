#!/bin/bash

echo "🚀 High Load Test to Trigger Auto Scaling..."

ALB_URL="carddemo-frontend-alb-1774786821.us-east-1.elb.amazonaws.com"
CONCURRENT_USERS=50
REQUESTS_PER_USER=100
DURATION=300  # 5 minutes

echo "📊 High Load Configuration:"
echo "   - Target: $ALB_URL"
echo "   - Concurrent Users: $CONCURRENT_USERS"
echo "   - Requests per User: $REQUESTS_PER_USER"
echo "   - Duration: ${DURATION}s (5 minutes)"
echo "   - Expected Total: $((CONCURRENT_USERS * REQUESTS_PER_USER)) requests"
echo ""

# 創建結果目錄
mkdir -p load-test-results
RESULTS_FILE="load-test-results/high_load_test_$(date +%Y%m%d_%H%M%S).log"

echo "🔥 Starting high load test to trigger Auto Scaling..."
echo "💡 Monitor ECS services: aws ecs describe-services --cluster carddemo-cluster --services carddemo-backend-service --region us-east-1"
echo ""

start_time=$(date +%s)

# 高負載測試 - 混合 API 調用
for i in $(seq 1 $CONCURRENT_USERS); do
  {
    user_start=$(date +%s)
    while [ $(($(date +%s) - user_start)) -lt $DURATION ]; do
      # 健康檢查
      curl -s -w "$(date '+%Y-%m-%d %H:%M:%S'),health,user_$i,%{http_code},%{time_total}\n" -o /dev/null \
        "http://$ALB_URL/api/actuator/health" >> "$RESULTS_FILE" 2>/dev/null
      
      # 登入 API (更消耗 CPU)
      curl -s -w "$(date '+%Y-%m-%d %H:%M:%S'),login,user_$i,%{http_code},%{time_total}\n" -o /dev/null \
        -X POST "http://$ALB_URL/api/v1/auth/signin" \
        -H "Content-Type: application/json" \
        -d '{"userId":"USER0001","password":"PASSWORD"}' >> "$RESULTS_FILE" 2>/dev/null
      
      # 短暫延遲避免過度負載
      sleep 0.1
    done
    echo "User $i completed"
  } &
done

echo "⏳ Running for $DURATION seconds..."
echo "📈 Check Auto Scaling status:"
echo "   aws application-autoscaling describe-scaling-activities --service-namespace ecs --region us-east-1"

# 等待所有後台進程完成
wait

end_time=$(date +%s)
duration=$((end_time - start_time))

echo ""
echo "✅ High load test completed!"
echo "   - Duration: ${duration}s"
echo "   - Results: $RESULTS_FILE"

# 分析結果
if [ -f "$RESULTS_FILE" ]; then
    total_requests=$(wc -l < "$RESULTS_FILE")
    success_count=$(grep -c ",200," "$RESULTS_FILE")
    
    echo "   - Total Requests: $total_requests"
    echo "   - Successful: $success_count"
    echo "   - Success Rate: $(echo "scale=2; $success_count * 100 / $total_requests" | bc)%"
fi

echo ""
echo "🔍 Check if Auto Scaling was triggered:"
echo "   aws ecs describe-services --cluster carddemo-cluster --services carddemo-backend-service --region us-east-1 --query 'services[0].{Desired:desiredCount,Running:runningCount}'"
echo ""
echo "📊 View CloudWatch metrics:"
echo "   https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#metricsV2:graph=~();query=AWS%2FECS"

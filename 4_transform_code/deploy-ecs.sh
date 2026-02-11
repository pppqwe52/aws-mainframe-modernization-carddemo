#!/bin/bash

# CardDemo ECS 部署腳本
set -e

# 設定變數
ENVIRONMENT_NAME="carddemo"
REGION="us-east-1"
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

# ECR 映像 URI (使用 amd64 平台)
BACKEND_IMAGE_URI="${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/carddemo-backend:amd64"
FRONTEND_IMAGE_URI="${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/carddemo-frontend:amd64"

# 生成隨機密碼和 JWT Secret
JWT_SECRET=$(openssl rand -base64 32)
DB_PASSWORD="CardDemo2024!"

echo "🚀 開始部署 CardDemo ECS 服務..."
echo "📍 Region: ${REGION}"
echo "🏗️  Backend Image: ${BACKEND_IMAGE_URI}"
echo "🎨 Frontend Image: ${FRONTEND_IMAGE_URI}"

# 部署 ECS CloudFormation 堆疊
aws cloudformation deploy \
  --template-file aws/cloudformation-ecs.yml \
  --stack-name ${ENVIRONMENT_NAME}-ecs \
  --parameter-overrides \
    EnvironmentName=${ENVIRONMENT_NAME} \
    BackendImageUri=${BACKEND_IMAGE_URI} \
    FrontendImageUri=${FRONTEND_IMAGE_URI} \
    JWTSecret=${JWT_SECRET} \
    DatabasePassword=${DB_PASSWORD} \
  --capabilities CAPABILITY_IAM \
  --region ${REGION}

if [ $? -eq 0 ]; then
    echo "✅ ECS 堆疊部署成功！"
    
    # 取得 ALB DNS 名稱
    ALB_DNS=$(aws cloudformation describe-stacks \
      --stack-name ${ENVIRONMENT_NAME}-ecs \
      --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerDNS`].OutputValue' \
      --output text \
      --region ${REGION})
    
    echo ""
    echo "🌐 應用程式 URL:"
    echo "   前端: http://${ALB_DNS}"
    echo "   後端 API: http://${ALB_DNS}/api"
    echo "   健康檢查: http://${ALB_DNS}/api/actuator/health"
    echo ""
    echo "⏳ 服務啟動中，請等待 2-3 分鐘後訪問..."
else
    echo "❌ ECS 堆疊部署失敗！"
    exit 1
fi

#!/bin/bash

# 測試部署腳本 - 使用 AMD64 映像檔
set -e

echo "=== 部署 CardDemo 應用程式 (AMD64 映像檔) ==="

# 設定變數
ACCOUNT_ID=670326883776
REGION=us-east-1
BACKEND_IMAGE_URI=${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/carddemo-backend:6
FRONTEND_IMAGE_URI=${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/carddemo-frontend:6

echo "後端映像檔: $BACKEND_IMAGE_URI"
echo "前端映像檔: $FRONTEND_IMAGE_URI"

# 確認映像檔存在
echo "=== 確認映像檔存在 ==="
aws ecr describe-images --repository-name carddemo-backend --image-ids imageTag=6 --region $REGION
aws ecr describe-images --repository-name carddemo-frontend --image-ids imageTag=6 --region $REGION

# 部署 CloudFormation 堆疊
echo "=== 部署 ECS 堆疊 ==="
aws cloudformation deploy \
  --template-file aws/cloudformation-ecs.yml \
  --stack-name carddemo-ecs \
  --region $REGION \
  --capabilities CAPABILITY_IAM \
  --parameter-overrides \
    BackendImageUri=$BACKEND_IMAGE_URI \
    FrontendImageUri=$FRONTEND_IMAGE_URI \
    JWTSecret=your-super-secret-jwt-key-here-change-in-production \
    DatabasePassword=CardDemo123!

echo "=== 部署完成 ==="

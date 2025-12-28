#!/bin/bash

# CardDemo AWS 完整部署腳本
# 此腳本會建立 ECR repositories、建置並推送 Docker images，然後部署所有 CloudFormation stacks

set -e

# 顏色設定
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 設定變數
ENVIRONMENT_NAME="${ENVIRONMENT_NAME:-carddemo}"
AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                                                            ║${NC}"
echo -e "${BLUE}║          CardDemo AWS 完整部署腳本                         ║${NC}"
echo -e "${BLUE}║                                                            ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

echo -e "${GREEN}環境資訊：${NC}"
echo "  AWS 帳號：$AWS_ACCOUNT_ID"
echo "  區域：$AWS_REGION"
echo "  環境名稱：$ENVIRONMENT_NAME"
echo ""

# 步驟 1: 建立 ECR repositories
echo -e "${YELLOW}步驟 1: 建立 ECR repositories...${NC}"

# 建立 backend ECR repository
echo "建立 backend ECR repository..."
aws ecr create-repository \
    --repository-name ${ENVIRONMENT_NAME}-backend \
    --region $AWS_REGION \
    --image-scanning-configuration scanOnPush=true \
    --encryption-configuration encryptionType=AES256 \
    2>/dev/null || echo "Backend repository 已存在"

# 建立 frontend ECR repository
echo "建立 frontend ECR repository..."
aws ecr create-repository \
    --repository-name ${ENVIRONMENT_NAME}-frontend \
    --region $AWS_REGION \
    --image-scanning-configuration scanOnPush=true \
    --encryption-configuration encryptionType=AES256 \
    2>/dev/null || echo "Frontend repository 已存在"

# 步驟 2: 登入 ECR
echo -e "${YELLOW}步驟 2: 登入 ECR...${NC}"
aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com

# 步驟 3: 建置並推送 Backend Docker image
echo -e "${YELLOW}步驟 3: 建置並推送 Backend Docker image...${NC}"
BACKEND_IMAGE_URI="$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest"

cd backend
echo "建置 backend image..."
docker build -t ${ENVIRONMENT_NAME}-backend:latest .
docker tag ${ENVIRONMENT_NAME}-backend:latest $BACKEND_IMAGE_URI

echo "推送 backend image 到 ECR..."
docker push $BACKEND_IMAGE_URI
cd ..

# 步驟 4: 建置並推送 Frontend Docker image
echo -e "${YELLOW}步驟 4: 建置並推送 Frontend Docker image...${NC}"
FRONTEND_IMAGE_URI="$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest"

cd frontend
echo "建置 frontend image..."
docker build -t ${ENVIRONMENT_NAME}-frontend:latest .
docker tag ${ENVIRONMENT_NAME}-frontend:latest $FRONTEND_IMAGE_URI

echo "推送 frontend image 到 ECR..."
docker push $FRONTEND_IMAGE_URI
cd ..

# 步驟 5: 收集部署參數
echo -e "${YELLOW}步驟 5: 收集部署參數...${NC}"

# 輸入資料庫密碼
while true; do
    read -sp "請輸入 RDS 資料庫密碼（至少 8 字元）: " DB_PASSWORD
    echo ""
    if [ ${#DB_PASSWORD} -lt 8 ]; then
        echo -e "${RED}❌ 密碼長度不足，請輸入至少 8 個字元${NC}"
    else
        read -sp "請再次確認密碼: " DB_PASSWORD_CONFIRM
        echo ""
        if [ "$DB_PASSWORD" == "$DB_PASSWORD_CONFIRM" ]; then
            echo -e "${GREEN}✅ 資料庫密碼已設定${NC}"
            break
        else
            echo -e "${RED}❌ 兩次輸入的密碼不一致，請重新輸入${NC}"
        fi
    fi
done

# 輸入 JWT 密鑰
while true; do
    read -sp "請輸入 JWT 密鑰（建議 32 字元以上）: " JWT_SECRET
    echo ""
    if [ -z "$JWT_SECRET" ]; then
        echo -e "${RED}❌ JWT 密鑰不能為空${NC}"
    else
        echo -e "${GREEN}✅ JWT 密鑰已設定（長度：${#JWT_SECRET} 字元）${NC}"
        break
    fi
done

# 輸入 Email
while true; do
    read -p "請輸入告警通知 Email: " ALARM_EMAIL
    if [[ "$ALARM_EMAIL" =~ ^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$ ]]; then
        echo -e "${GREEN}✅ Email 已設定：$ALARM_EMAIL${NC}"
        break
    else
        echo -e "${RED}❌ Email 格式不正確，請重新輸入${NC}"
    fi
done

# 步驟 6: 部署 CloudFormation stacks
echo -e "${YELLOW}步驟 6: 部署 CloudFormation stacks...${NC}"

cd aws

# 部署基礎設施 stack
echo "部署基礎設施 stack..."
aws cloudformation deploy \
    --template-file cloudformation-infrastructure.yml \
    --stack-name ${ENVIRONMENT_NAME}-infrastructure \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT_NAME \
        DatabasePassword=$DB_PASSWORD \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION

echo -e "${GREEN}✅ 基礎設施 stack 部署完成${NC}"

# 部署 ECS stack
echo "部署 ECS stack..."
aws cloudformation deploy \
    --template-file cloudformation-ecs.yml \
    --stack-name ${ENVIRONMENT_NAME}-ecs \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT_NAME \
        BackendImageUri=$BACKEND_IMAGE_URI \
        FrontendImageUri=$FRONTEND_IMAGE_URI \
        JWTSecret=$JWT_SECRET \
        DatabasePassword=$DB_PASSWORD \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION

echo -e "${GREEN}✅ ECS stack 部署完成${NC}"

# 部署監控 stack
echo "部署監控 stack..."
aws cloudformation deploy \
    --template-file cloudformation-monitoring.yml \
    --stack-name ${ENVIRONMENT_NAME}-monitoring \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT_NAME \
        AlarmEmail=$ALARM_EMAIL \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION

echo -e "${GREEN}✅ 監控 stack 部署完成${NC}"

cd ..

# 步驟 7: 取得部署結果
echo -e "${YELLOW}步驟 7: 取得部署結果...${NC}"

# 取得 ALB DNS 名稱
ALB_DNS=$(aws cloudformation describe-stacks \
    --stack-name ${ENVIRONMENT_NAME}-ecs \
    --region $AWS_REGION \
    --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerDNS`].OutputValue' \
    --output text)

# 取得 RDS 端點
RDS_ENDPOINT=$(aws cloudformation describe-stacks \
    --stack-name ${ENVIRONMENT_NAME}-infrastructure \
    --region $AWS_REGION \
    --query 'Stacks[0].Outputs[?OutputKey==`DatabaseEndpoint`].OutputValue' \
    --output text)

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                                                            ║${NC}"
echo -e "${GREEN}║          🎉 部署完成！                                     ║${NC}"
echo -e "${GREEN}║                                                            ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${BLUE}部署資訊：${NC}"
echo "  🌐 應用程式網址：http://$ALB_DNS"
echo "  🗄️  資料庫端點：$RDS_ENDPOINT"
echo "  📊 CloudWatch：https://$AWS_REGION.console.aws.amazon.com/cloudwatch/"
echo "  🐳 ECS 服務：https://$AWS_REGION.console.aws.amazon.com/ecs/"
echo ""
echo -e "${YELLOW}注意事項：${NC}"
echo "  • 應用程式可能需要 5-10 分鐘才能完全啟動"
echo "  • 請檢查 ECS 服務狀態確保所有任務都在運行"
echo "  • 監控告警已設定到：$ALARM_EMAIL"
echo ""
echo -e "${BLUE}清理資源：${NC}"
echo "  如需刪除所有資源，請執行：./aws/cleanup-all-stacks.sh"
echo ""

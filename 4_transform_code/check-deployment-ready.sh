#!/bin/bash

# CardDemo 部署前檢查腳本

set -e

# 顏色設定
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                                                            ║${NC}"
echo -e "${BLUE}║          CardDemo 部署前檢查                               ║${NC}"
echo -e "${BLUE}║                                                            ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# 檢查 AWS CLI
echo -e "${YELLOW}檢查 AWS CLI...${NC}"
if command -v aws &> /dev/null; then
    AWS_VERSION=$(aws --version 2>&1 | cut -d/ -f2 | cut -d' ' -f1)
    echo -e "${GREEN}✅ AWS CLI 已安裝 (版本: $AWS_VERSION)${NC}"
    
    # 檢查 AWS 認證
    if aws sts get-caller-identity &> /dev/null; then
        AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
        AWS_USER=$(aws sts get-caller-identity --query Arn --output text | cut -d'/' -f2)
        echo -e "${GREEN}✅ AWS 認證已設定${NC}"
        echo "   帳號: $AWS_ACCOUNT_ID"
        echo "   使用者: $AWS_USER"
    else
        echo -e "${RED}❌ AWS 認證未設定，請執行 'aws configure'${NC}"
        exit 1
    fi
else
    echo -e "${RED}❌ AWS CLI 未安裝${NC}"
    exit 1
fi

echo ""

# 檢查 Docker
echo -e "${YELLOW}檢查 Docker...${NC}"
if command -v docker &> /dev/null; then
    if docker info &> /dev/null; then
        DOCKER_VERSION=$(docker --version | cut -d' ' -f3 | cut -d',' -f1)
        echo -e "${GREEN}✅ Docker 已安裝並運行 (版本: $DOCKER_VERSION)${NC}"
    else
        echo -e "${RED}❌ Docker 未運行，請啟動 Docker${NC}"
        exit 1
    fi
else
    echo -e "${RED}❌ Docker 未安裝${NC}"
    exit 1
fi

echo ""

# 檢查專案檔案
echo -e "${YELLOW}檢查專案檔案...${NC}"

# 檢查 Dockerfile
if [ -f "backend/Dockerfile" ]; then
    echo -e "${GREEN}✅ Backend Dockerfile 存在${NC}"
else
    echo -e "${RED}❌ Backend Dockerfile 不存在${NC}"
    exit 1
fi

if [ -f "frontend/Dockerfile" ]; then
    echo -e "${GREEN}✅ Frontend Dockerfile 存在${NC}"
else
    echo -e "${RED}❌ Frontend Dockerfile 不存在${NC}"
    exit 1
fi

# 檢查 CloudFormation 模板
if [ -f "aws/cloudformation-infrastructure.yml" ]; then
    echo -e "${GREEN}✅ 基礎設施 CloudFormation 模板存在${NC}"
else
    echo -e "${RED}❌ 基礎設施 CloudFormation 模板不存在${NC}"
    exit 1
fi

if [ -f "aws/cloudformation-ecs.yml" ]; then
    echo -e "${GREEN}✅ ECS CloudFormation 模板存在${NC}"
else
    echo -e "${RED}❌ ECS CloudFormation 模板不存在${NC}"
    exit 1
fi

if [ -f "aws/cloudformation-monitoring.yml" ]; then
    echo -e "${GREEN}✅ 監控 CloudFormation 模板存在${NC}"
else
    echo -e "${RED}❌ 監控 CloudFormation 模板不存在${NC}"
    exit 1
fi

echo ""

# 檢查 AWS 權限
echo -e "${YELLOW}檢查 AWS 權限...${NC}"

# 檢查 ECR 權限
if aws ecr describe-repositories --region us-east-1 &> /dev/null; then
    echo -e "${GREEN}✅ ECR 權限正常${NC}"
else
    echo -e "${RED}❌ ECR 權限不足${NC}"
    exit 1
fi

# 檢查 CloudFormation 權限
if aws cloudformation list-stacks --region us-east-1 &> /dev/null; then
    echo -e "${GREEN}✅ CloudFormation 權限正常${NC}"
else
    echo -e "${RED}❌ CloudFormation 權限不足${NC}"
    exit 1
fi

# 檢查 ECS 權限
if aws ecs list-clusters --region us-east-1 &> /dev/null; then
    echo -e "${GREEN}✅ ECS 權限正常${NC}"
else
    echo -e "${RED}❌ ECS 權限不足${NC}"
    exit 1
fi

echo ""

# 檢查磁碟空間
echo -e "${YELLOW}檢查磁碟空間...${NC}"
AVAILABLE_SPACE=$(df -h . | awk 'NR==2 {print $4}' | sed 's/G//')
if [ "${AVAILABLE_SPACE%.*}" -gt 5 ]; then
    echo -e "${GREEN}✅ 磁碟空間充足 (可用: ${AVAILABLE_SPACE}G)${NC}"
else
    echo -e "${YELLOW}⚠️  磁碟空間可能不足 (可用: ${AVAILABLE_SPACE}G)，建議至少 5GB${NC}"
fi

echo ""

# 檢查網路連線
echo -e "${YELLOW}檢查網路連線...${NC}"
if curl -s --max-time 5 https://aws.amazon.com > /dev/null; then
    echo -e "${GREEN}✅ 網路連線正常${NC}"
else
    echo -e "${RED}❌ 無法連接到 AWS，請檢查網路連線${NC}"
    exit 1
fi

echo ""

# 顯示預估成本
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}📊 預估成本 (us-east-1 區域)${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo ""
echo "  ECS Fargate (2 服務):     ~$50-70/月"
echo "  RDS PostgreSQL (Multi-AZ): ~$80-100/月"
echo "  ElastiCache Redis:         ~$20-30/月"
echo "  Application Load Balancer: ~$20/月"
echo "  其他服務 (CloudWatch等):   ~$10-20/月"
echo ""
echo -e "${YELLOW}  總計: 約 $180-240/月${NC}"
echo ""

echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                                                            ║${NC}"
echo -e "${GREEN}║          ✅ 所有檢查通過！可以開始部署                     ║${NC}"
echo -e "${GREEN}║                                                            ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${BLUE}下一步：${NC}"
echo "  執行部署腳本: ./deploy-to-aws.sh"
echo "  或查看詳細指南: cat AWS_部署指南.md"
echo ""

# CardDemo AWS 部署指南

## 概述

此專案將 CardDemo 應用程式部署到 AWS，使用以下架構：

- **前端**: ECS Fargate (Vue 3 + Nginx)
- **後端**: ECS Fargate (Spring Boot)
- **資料庫**: RDS PostgreSQL (Multi-AZ)
- **負載均衡**: Application Load Balancer
- **監控**: CloudWatch + SNS 告警

## 快速部署

### 前置需求

1. **AWS CLI** 已安裝並設定
   ```bash
   aws configure
   ```

2. **Docker** 已安裝並運行
   ```bash
   docker --version
   ```

3. **足夠的 AWS 權限**（建議使用 AdministratorAccess）

### 一鍵部署

```bash
# 執行完整部署腳本
./deploy-to-aws.sh
```

此腳本會自動：
1. 建立 ECR repositories
2. 建置並推送 Docker images
3. 部署所有 CloudFormation stacks
4. 設定監控和告警

### 部署過程

部署過程中會要求輸入：

1. **RDS 資料庫密碼**（至少 8 字元）
2. **JWT 密鑰**（建議 32 字元以上）
3. **告警通知 Email**

預估部署時間：**30-40 分鐘**

## 手動部署步驟

如果需要分步驟部署，可以按照以下順序：

### 1. 建立 ECR Repositories

```bash
# 設定環境變數
export AWS_REGION=us-east-1
export ENVIRONMENT_NAME=carddemo
export AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

# 建立 repositories
aws ecr create-repository --repository-name ${ENVIRONMENT_NAME}-backend --region $AWS_REGION
aws ecr create-repository --repository-name ${ENVIRONMENT_NAME}-frontend --region $AWS_REGION
```

### 2. 建置並推送 Docker Images

```bash
# 登入 ECR
aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com

# 建置 Backend
cd backend
docker build -t ${ENVIRONMENT_NAME}-backend:latest .
docker tag ${ENVIRONMENT_NAME}-backend:latest $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest
docker push $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest

# 建置 Frontend
cd ../frontend
docker build -t ${ENVIRONMENT_NAME}-frontend:latest .
docker tag ${ENVIRONMENT_NAME}-frontend:latest $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest
docker push $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest

cd ..
```

### 3. 部署 CloudFormation Stacks

```bash
cd aws

# 1. 部署基礎設施
aws cloudformation deploy \
    --template-file cloudformation-infrastructure.yml \
    --stack-name ${ENVIRONMENT_NAME}-infrastructure \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT_NAME \
        DatabasePassword=YOUR_DB_PASSWORD \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION

# 2. 部署 ECS 服務
aws cloudformation deploy \
    --template-file cloudformation-ecs.yml \
    --stack-name ${ENVIRONMENT_NAME}-ecs \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT_NAME \
        BackendImageUri=$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest \
        FrontendImageUri=$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest \
        JWTSecret=YOUR_JWT_SECRET \
        DatabasePassword=YOUR_DB_PASSWORD \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION

# 3. 部署監控
aws cloudformation deploy \
    --template-file cloudformation-monitoring.yml \
    --stack-name ${ENVIRONMENT_NAME}-monitoring \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT_NAME \
        AlarmEmail=your-email@example.com \
    --capabilities CAPABILITY_IAM \
    --region $AWS_REGION
```

## 部署後驗證

### 1. 檢查服務狀態

```bash
# 檢查 ECS 服務
aws ecs describe-services \
    --cluster ${ENVIRONMENT_NAME}-cluster \
    --services ${ENVIRONMENT_NAME}-backend ${ENVIRONMENT_NAME}-frontend \
    --region $AWS_REGION

# 檢查 RDS 狀態
aws rds describe-db-instances \
    --db-instance-identifier ${ENVIRONMENT_NAME}-database \
    --region $AWS_REGION
```

### 2. 取得應用程式網址

```bash
# 取得 Load Balancer DNS
aws cloudformation describe-stacks \
    --stack-name ${ENVIRONMENT_NAME}-ecs \
    --region $AWS_REGION \
    --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerDNS`].OutputValue' \
    --output text
```

### 3. 測試應用程式

訪問 Load Balancer DNS 網址，應該能看到 CardDemo 應用程式首頁。

## 成本估算

預估月費用（us-east-1 區域）：

- **ECS Fargate**: ~$50-70/月
- **RDS PostgreSQL (Multi-AZ)**: ~$80-100/月
- **Application Load Balancer**: ~$20/月
- **其他服務**: ~$10-20/月

**總計**: 約 $180-240/月

## 監控和告警

部署完成後會自動設定以下監控：

- ECS 服務健康狀態
- RDS 連線和效能
- ALB 回應時間和錯誤率
- CloudWatch 日誌收集

告警會發送到指定的 Email 地址。

## 清理資源

如需刪除所有資源：

```bash
./aws/cleanup-all-stacks.sh
```

或手動刪除：

```bash
# 刪除 stacks（按相反順序）
aws cloudformation delete-stack --stack-name ${ENVIRONMENT_NAME}-monitoring --region $AWS_REGION
aws cloudformation delete-stack --stack-name ${ENVIRONMENT_NAME}-ecs --region $AWS_REGION
aws cloudformation delete-stack --stack-name ${ENVIRONMENT_NAME}-infrastructure --region $AWS_REGION

# 刪除 ECR repositories
aws ecr delete-repository --repository-name ${ENVIRONMENT_NAME}-backend --force --region $AWS_REGION
aws ecr delete-repository --repository-name ${ENVIRONMENT_NAME}-frontend --force --region $AWS_REGION
```

## 故障排除

### 常見問題

1. **Docker build 失敗**
   - 確保 Docker 正在運行
   - 檢查 Dockerfile 語法
   - 確保有足夠的磁碟空間

2. **ECR push 失敗**
   - 確保已正確登入 ECR
   - 檢查 AWS 權限
   - 確保 repository 已建立

3. **CloudFormation 部署失敗**
   - 檢查 CloudFormation 事件日誌
   - 確保參數正確
   - 檢查 AWS 服務限制

4. **應用程式無法訪問**
   - 檢查 ECS 任務狀態
   - 檢查安全群組設定
   - 檢查 Load Balancer 健康檢查

### 日誌查看

```bash
# ECS 任務日誌
aws logs describe-log-groups --log-group-name-prefix /ecs/${ENVIRONMENT_NAME}

# 查看特定日誌
aws logs tail /ecs/${ENVIRONMENT_NAME}-backend --follow
aws logs tail /ecs/${ENVIRONMENT_NAME}-frontend --follow
```

## 支援

如有問題，請檢查：

1. AWS CloudFormation 控制台的事件日誌
2. ECS 控制台的服務和任務狀態
3. CloudWatch 日誌
4. 本專案的 GitHub Issues

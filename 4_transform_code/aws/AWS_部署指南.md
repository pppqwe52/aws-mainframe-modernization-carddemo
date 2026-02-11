# CardDemo AWS 部署指南（繁體中文）

## 📋 目錄
1. [部署前準備](#部署前準備)
2. [需要的資源和費用](#需要的資源和費用)
3. [部署步驟](#部署步驟)
4. [驗證部署](#驗證部署)
5. [常見問題](#常見問題)

## 🎯 部署前準備

### 1. 需要的工具

請確保您的電腦已安裝以下工具：

```bash
# 檢查 AWS CLI
aws --version
# 需要: AWS CLI 2.x 或更新版本

# 檢查 Docker
docker --version
# 需要: Docker 20.x 或更新版本

# 檢查 jq (JSON 處理工具)
jq --version
```

如果沒有安裝，請參考以下安裝指令：

**macOS:**
```bash
# 安裝 AWS CLI
brew install awscli

# 安裝 Docker Desktop
brew install --cask docker

# 安裝 jq
brew install jq
```

### 2. AWS 帳號設定

您需要：
- ✅ AWS 帳號（如果沒有，請到 https://aws.amazon.com 註冊）
- ✅ IAM 使用者或角色，具有以下權限：
  - CloudFormation (完整存取)
  - ECS, ECR (完整存取)
  - RDS, ElastiCache (完整存取)
  - VPC, EC2 (完整存取)
  - IAM (角色建立權限)
  - CloudWatch (完整存取)
  - SNS (完整存取)

### 3. 設定 AWS CLI

```bash
aws configure
```


系統會詢問：
```
AWS Access Key ID [None]: 輸入您的 Access Key
AWS Secret Access Key [None]: 輸入您的 Secret Key
Default region name [None]: us-east-1
Default output format [None]: json
```

驗證設定：
```bash
aws sts get-caller-identity
```

應該會看到您的帳號資訊。

## 💰 需要的資源和費用

### AWS 資源清單

部署後會建立以下資源：

| 資源類型 | 數量 | 用途 | 預估月費 (USD) |
|---------|------|------|---------------|
| **VPC** | 1 | 虛擬私有網路 | 免費 |
| **子網路** | 6 | 公有/私有/資料庫子網路 | 免費 |
| **NAT Gateway** | 2 | 私有子網路連外 | $35 |
| **Application Load Balancer** | 1 | 負載平衡器 | $20 |
| **RDS PostgreSQL (Multi-AZ)** | 1 | 資料庫 (db.t3.micro) | $30 |
| **ElastiCache Redis** | 2 節點 | 快取 (cache.t3.micro) | $25 |
| **ECS Fargate 任務** | 2-10 | 容器運行 | $60 |
| **ECR 儲存庫** | 2 | Docker 映像檔 | $1 |
| **CloudWatch** | - | 日誌和監控 | $10 |
| **資料傳輸** | - | 網路流量 | 變動 |
| **總計** | | | **約 $180-200/月** |

### 開發環境節省成本

如果只是測試或開發，可以：
- 使用單一 AZ 的 RDS（不使用 Multi-AZ）
- 減少 ECS 任務數量到 1
- 使用更小的實例類型
- **預估費用可降至 $50-80/月**

## 🚀 部署步驟

### 方法一：自動化部署（推薦）

這是最簡單的方式，一個指令完成所有部署：

```bash
# 1. 進入 AWS 目錄
cd 4_transform_code/aws

# 2. 執行自動部署腳本
./deploy-all-stacks.sh
```

腳本會詢問您：
1. **資料庫密碼**：請輸入強密碼（至少 8 個字元）
2. **JWT 密鑰**：請輸入隨機字串（建議 32 字元以上）
3. **告警 Email**：輸入您的 Email，用於接收系統告警

部署過程約需 **30-40 分鐘**。

### 方法二：手動部署（進階）

如果您想要更多控制，可以手動執行每個步驟：

#### 步驟 1: 建立 ECR 儲存庫

```bash
# 建立後端映像檔儲存庫
aws ecr create-repository \
  --repository-name carddemo-backend \
  --region us-east-1

# 建立前端映像檔儲存庫
aws ecr create-repository \
  --repository-name carddemo-frontend \
  --region us-east-1
```

#### 步驟 2: 建置並推送 Docker 映像檔

```bash
# 取得您的 AWS 帳號 ID
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

# 登入 ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin \
  ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com

# 建置並推送後端映像檔
cd ../backend
docker build -t carddemo-backend:latest .
docker tag carddemo-backend:latest \
  ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest

# 建置並推送前端映像檔
cd ../frontend
docker build -t carddemo-frontend:latest .
docker tag carddemo-frontend:latest \
  ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest

cd ../aws
```

#### 步驟 3: 部署基礎設施堆疊

```bash
aws cloudformation deploy \
  --template-file cloudformation-infrastructure.yml \
  --stack-name carddemo-infrastructure \
  --parameter-overrides \
    EnvironmentName=carddemo \
    DatabasePassword=您的資料庫密碼 \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

等待約 15-20 分鐘，直到堆疊建立完成。

#### 步驟 4: 部署 ECS 堆疊

```bash
aws cloudformation deploy \
  --template-file cloudformation-ecs.yml \
  --stack-name carddemo-ecs \
  --parameter-overrides \
    EnvironmentName=carddemo \
    BackendImageUri=${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest \
    FrontendImageUri=${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest \
    JWTSecret=您的JWT密鑰 \
    DatabasePassword=您的資料庫密碼 \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

等待約 10-15 分鐘。

#### 步驟 5: 部署自動擴展堆疊

```bash
aws cloudformation deploy \
  --template-file cloudformation-autoscaling.yml \
  --stack-name carddemo-autoscaling \
  --parameter-overrides \
    EnvironmentName=carddemo \
  --region us-east-1
```

#### 步驟 6: 部署監控堆疊

```bash
aws cloudformation deploy \
  --template-file cloudformation-monitoring.yml \
  --stack-name carddemo-monitoring \
  --parameter-overrides \
    EnvironmentName=carddemo \
    AlarmEmail=您的Email \
  --region us-east-1
```

## ✅ 驗證部署

### 1. 檢查堆疊狀態

```bash
# 查看所有堆疊
aws cloudformation list-stacks \
  --stack-status-filter CREATE_COMPLETE UPDATE_COMPLETE \
  --region us-east-1 | grep carddemo
```

應該看到 4 個堆疊都是 `CREATE_COMPLETE` 狀態。

### 2. 取得應用程式網址

```bash
aws cloudformation describe-stacks \
  --stack-name carddemo-ecs \
  --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerURL`].OutputValue' \
  --output text \
  --region us-east-1
```

會顯示類似：`http://carddemo-alb-xxxxxxxxx.us-east-1.elb.amazonaws.com`

### 3. 測試應用程式

在瀏覽器開啟上面的網址，您應該會看到 CardDemo 登入頁面。

測試登入：
```bash
# 使用 curl 測試後端 API
ALB_URL=$(aws cloudformation describe-stacks \
  --stack-name carddemo-ecs \
  --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerURL`].OutputValue' \
  --output text \
  --region us-east-1)

curl -X POST ${ALB_URL}/api/v1/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"userId":"USER0001","password":"PASSWORD"}'
```

### 4. 檢查服務狀態

```bash
# 檢查 ECS 服務
aws ecs describe-services \
  --cluster carddemo-cluster \
  --services carddemo-backend-service carddemo-frontend-service \
  --region us-east-1 \
  --query 'services[*].[serviceName,status,runningCount,desiredCount]' \
  --output table
```

### 5. 查看日誌

```bash
# 查看後端日誌
aws logs tail /ecs/carddemo-backend --follow --region us-east-1

# 查看前端日誌
aws logs tail /ecs/carddemo-frontend --follow --region us-east-1
```

### 6. 確認 Email 訂閱

檢查您的 Email，應該會收到 SNS 訂閱確認信，請點擊確認連結。

## 📊 監控和管理

### CloudWatch 儀表板

訪問 CloudWatch 儀表板：
```
https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#dashboards:name=carddemo-dashboard
```

可以看到：
- ECS 服務的 CPU 和記憶體使用率
- ALB 的請求數和回應時間
- RDS 的連線數和 CPU 使用率
- Redis 的快取命中率

### 手動擴展服務

```bash
# 擴展後端服務到 4 個任務
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --desired-count 4 \
  --region us-east-1
```

### 資料庫備份

```bash
# 建立手動快照
aws rds create-db-snapshot \
  --db-instance-identifier carddemo-postgres \
  --db-snapshot-identifier carddemo-manual-$(date +%Y%m%d-%H%M%S) \
  --region us-east-1
```

## ❓ 常見問題

### Q1: 部署失敗怎麼辦？

**A:** 檢查 CloudFormation 事件：
```bash
aws cloudformation describe-stack-events \
  --stack-name carddemo-infrastructure \
  --max-items 20 \
  --region us-east-1
```

常見原因：
- 權限不足：確認 IAM 權限
- 資源限制：檢查 AWS 帳號的服務配額
- 參數錯誤：確認密碼格式正確

### Q2: ECS 任務無法啟動？

**A:** 檢查任務日誌：
```bash
aws logs tail /ecs/carddemo-backend --region us-east-1
```

常見原因：
- 資料庫連線失敗：檢查安全群組規則
- 環境變數錯誤：檢查任務定義
- 映像檔拉取失敗：確認 ECR 權限

### Q3: 如何更新應用程式？

**A:** 重新建置並推送映像檔，然後強制部署：
```bash
# 建置新映像檔
cd ../backend
docker build -t carddemo-backend:latest .
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest

# 強制新部署
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --force-new-deployment \
  --region us-east-1
```

### Q4: 如何刪除所有資源？

**A:** 執行清理腳本：
```bash
cd 4_transform_code/aws
./cleanup-all-stacks.sh
```

⚠️ **警告**：這會刪除所有資料，無法復原！

### Q5: 費用太高怎麼辦？

**A:** 節省成本的方法：
1. 使用單一 AZ 的 RDS（不使用 Multi-AZ）
2. 減少 ECS 任務數量
3. 使用更小的實例類型
4. 在不使用時停止服務

## 📞 需要協助？

如果遇到問題：
1. 查看 CloudWatch 日誌
2. 檢查 CloudFormation 事件
3. 參考 `DEPLOYMENT_GUIDE.md` 的疑難排解章節
4. 查看 AWS Service Health Dashboard

## 🎉 部署完成！

恭喜！您的 CardDemo 應用程式已成功部署到 AWS。

**下一步：**
- 設定自訂網域名稱（使用 Route53）
- 設定 SSL/TLS 憑證（使用 ACM）
- 設定 CI/CD 自動部署（使用 GitHub Actions）
- 設定備份策略
- 進行負載測試

---

**版本**: 1.0.0  
**更新日期**: 2025-12-26  
**語言**: 繁體中文

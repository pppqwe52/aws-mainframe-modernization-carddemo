#!/bin/bash

# CardDemo AWS 部署助手（繁體中文）

set -e

# 顏色設定
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

clear

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                                                            ║${NC}"
echo -e "${BLUE}║          CardDemo AWS 部署助手                             ║${NC}"
echo -e "${BLUE}║                                                            ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# 檢查 AWS 帳號
echo -e "${YELLOW}正在檢查 AWS 設定...${NC}"
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text 2>/dev/null)
AWS_USER=$(aws sts get-caller-identity --query Arn --output text 2>/dev/null | cut -d'/' -f2)

if [ -z "$AWS_ACCOUNT_ID" ]; then
    echo -e "${RED}❌ 無法連接到 AWS。請先執行 'aws configure'${NC}"
    exit 1
fi

echo -e "${GREEN}✅ AWS 帳號：$AWS_ACCOUNT_ID${NC}"
echo -e "${GREEN}✅ 使用者：$AWS_USER${NC}"
echo ""

# 顯示部署資訊
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}📋 部署資訊${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo ""
echo "  🌍 部署區域：us-east-1"
echo "  ⏱️  預估時間：30-40 分鐘"
echo "  💰 預估月費：約 $180-200 USD"
echo ""
echo -e "${YELLOW}將會建立以下資源：${NC}"
echo "  • VPC 和網路設定"
echo "  • RDS PostgreSQL (Multi-AZ)"
echo "  • ElastiCache Redis"
echo "  • ECS Fargate 叢集"
echo "  • Application Load Balancer"
echo "  • CloudWatch 監控和告警"
echo ""

# 確認繼續
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
read -p "$(echo -e ${YELLOW}是否要繼續部署？ [y/N]: ${NC})" -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo -e "${RED}部署已取消${NC}"
    exit 1
fi

echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}🔐 請提供以下資訊${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo ""

# 輸入資料庫密碼
while true; do
    read -sp "$(echo -e ${YELLOW}1. RDS 資料庫密碼（至少 8 字元）: ${NC})" DB_PASSWORD
    echo ""
    if [ ${#DB_PASSWORD} -lt 8 ]; then
        echo -e "${RED}❌ 密碼長度不足，請輸入至少 8 個字元${NC}"
    else
        read -sp "$(echo -e ${YELLOW}   請再次確認密碼: ${NC})" DB_PASSWORD_CONFIRM
        echo ""
        if [ "$DB_PASSWORD" == "$DB_PASSWORD_CONFIRM" ]; then
            echo -e "${GREEN}✅ 資料庫密碼已設定${NC}"
            break
        else
            echo -e "${RED}❌ 兩次輸入的密碼不一致，請重新輸入${NC}"
        fi
    fi
done

echo ""

# 輸入 JWT 密鑰
while true; do
    read -sp "$(echo -e ${YELLOW}2. JWT 密鑰（建議 32 字元以上）: ${NC})" JWT_SECRET
    echo ""
    if [ -z "$JWT_SECRET" ]; then
        echo -e "${RED}❌ JWT 密鑰不能為空${NC}"
    else
        echo -e "${GREEN}✅ JWT 密鑰已設定（長度：${#JWT_SECRET} 字元）${NC}"
        break
    fi
done

echo ""

# 輸入 Email
while true; do
    read -p "$(echo -e ${YELLOW}3. 告警通知 Email: ${NC})" ALARM_EMAIL
    if [[ "$ALARM_EMAIL" =~ ^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$ ]]; then
        echo -e "${GREEN}✅ Email 已設定：$ALARM_EMAIL${NC}"
        break
    else
        echo -e "${RED}❌ Email 格式不正確，請重新輸入${NC}"
    fi
done

echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}📝 部署設定確認${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
echo ""
echo "  AWS 帳號：$AWS_ACCOUNT_ID"
echo "  使用者：$AWS_USER"
echo "  區域：us-east-1"
echo "  資料庫密碼：********（已設定）"
echo "  JWT 密鑰：********（已設定，${#JWT_SECRET} 字元）"
echo "  告警 Email：$ALARM_EMAIL"
echo ""

read -p "$(echo -e ${YELLOW}確認以上資訊無誤？ [y/N]: ${NC})" -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo -e "${RED}部署已取消${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}🚀 開始部署...${NC}"
echo ""

# 匯出環境變數
export ENVIRONMENT_NAME="carddemo"
export AWS_REGION="us-east-1"

# 執行部署腳本（使用 expect 或直接傳遞參數）
echo "$DB_PASSWORD" > /tmp/db_password.txt
echo "$JWT_SECRET" > /tmp/jwt_secret.txt
echo "$ALARM_EMAIL" > /tmp/alarm_email.txt

# 執行實際的部署腳本
./deploy-all-stacks.sh < <(echo "$DB_PASSWORD"; echo "$JWT_SECRET"; echo "$ALARM_EMAIL")

# 清理臨時檔案
rm -f /tmp/db_password.txt /tmp/jwt_secret.txt /tmp/alarm_email.txt

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                                                            ║${NC}"
echo -e "${GREEN}║          🎉 部署完成！                                     ║${NC}"
echo -e "${GREEN}║                                                            ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

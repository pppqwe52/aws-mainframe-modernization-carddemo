# AWS Console 清理失敗堆疊指南

## 🎯 目標
清理失敗的 `carddemo-infrastructure` 堆疊，特別是卡住的 Redis 資源。

---

## 📋 步驟 1：檢查 Redis 狀態

### 1.1 開啟 ElastiCache Console
```
https://console.aws.amazon.com/elasticache/home?region=us-east-1#redis
```

### 1.2 找到 Redis 複製群組
- 在左側選單點擊 **"Redis clusters"** 或 **"Redis OSS caches"**
- 找到名稱為 `carddemo-redis` 的複製群組
- 查看狀態欄位

**可能的狀態：**
- ✅ `available` - 可以刪除
- ⏳ `creating` - 需要等待完成（約 5-10 分鐘）
- ❌ `deleting` - 正在刪除中

---

## 📋 步驟 2：刪除 Redis（如果狀態是 available）

### 2.1 選擇 Redis 複製群組
- 勾選 `carddemo-redis` 旁邊的核取方塊

### 2.2 刪除複製群組
1. 點擊右上角的 **"Actions"** 按鈕
2. 選擇 **"Delete"**
3. 在確認對話框中：
   - ❌ **取消勾選** "Create final backup snapshot"（不需要備份）
   - ✅ 輸入 `delete` 確認
4. 點擊 **"Delete"** 按鈕

### 2.3 等待刪除完成
- 刪除需要約 5-10 分鐘
- 頁面會自動重新整理
- 當 `carddemo-redis` 從列表中消失，表示刪除完成

---

## 📋 步驟 3：清理 CloudFormation 堆疊

### 3.1 開啟 CloudFormation Console
```
https://console.aws.amazon.com/cloudformation/home?region=us-east-1
```

### 3.2 找到失敗的堆疊
- 在堆疊列表中找到 `carddemo-infrastructure`
- 狀態應該顯示 `ROLLBACK_FAILED`（紅色）

### 3.3 刪除堆疊

**選項 A：標準刪除（如果 Redis 已刪除）**
1. 選擇 `carddemo-infrastructure` 堆疊
2. 點擊右上角的 **"Delete"** 按鈕
3. 在確認對話框中點擊 **"Delete"**
4. 等待刪除完成（約 2-3 分鐘）

**選項 B：保留資源刪除（如果 Redis 還在）**
1. 選擇 `carddemo-infrastructure` 堆疊
2. 點擊右上角的 **"Delete"** 按鈕
3. 在確認對話框中：
   - 勾選 **"Retain resources"**
   - 在資源列表中選擇 `RedisReplicationGroup`
4. 點擊 **"Delete stack"**

---

## 📋 步驟 4：驗證清理完成

### 4.1 確認 CloudFormation 堆疊已刪除
- 在 CloudFormation Console 中
- `carddemo-infrastructure` 應該從列表中消失
- 或狀態變為 `DELETE_COMPLETE`

### 4.2 確認 Redis 已刪除
- 在 ElastiCache Console 中
- `carddemo-redis` 應該從列表中消失

---

## 🚀 步驟 5：重新部署

清理完成後，回到終端機執行：

```bash
cd 4_transform_code/aws

# 重新部署基礎設施堆疊
aws cloudformation deploy \
  --template-file cloudformation-infrastructure.yml \
  --stack-name carddemo-infrastructure \
  --parameter-overrides \
    EnvironmentName=carddemo \
    DatabasePassword=password \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

---

## ⚠️ 常見問題

### Q1: Redis 一直卡在 "creating" 狀態怎麼辦？
**A:** 等待 10-15 分鐘。如果還是卡住，可以：
1. 嘗試重新整理頁面
2. 聯絡 AWS Support
3. 或使用 AWS CLI 強制刪除

### Q2: CloudFormation 刪除失敗怎麼辦？
**A:** 使用 "Retain resources" 選項，保留無法刪除的資源，然後手動清理。

### Q3: 刪除後還看到資源怎麼辦？
**A:** 
1. 重新整理頁面
2. 檢查是否在正確的區域（us-east-1）
3. 等待幾分鐘讓 AWS 更新狀態

---

## 📞 需要協助？

如果遇到問題，請告訴我：
1. 目前在哪個步驟
2. 看到什麼錯誤訊息
3. 資源的當前狀態

我會協助您解決！

---

**完成清理後，請告訴我，我會繼續協助您重新部署。**

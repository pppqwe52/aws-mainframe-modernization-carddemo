---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：初始建立
- 修正類型：功能規格書建立
- 驗證報告：/3_verify_sa_sd/01-CAUP-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-CAUP
#### 功能名稱: 帳戶更新
#### 對應程式: COACTUPC
#### 交易代碼: CAUP

---

##### 1. 背景與目的

**功能存在原因**：
- 提供帳戶資訊維護功能，支援信用額度和帳戶狀態的更新作業

**要解決的問題**：
- 更新帳戶的信用額度設定
- 修改帳戶狀態（啟用/停用/凍結等）
- 維護帳戶基本資訊的正確性

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-CAUP-001 | 接受帳戶號碼輸入進行查詢 | RECEIVE MAP [待確認] |
| FR-CAUP-002 | 顯示現有帳戶資訊供編輯 | READ FILE ACCTDAT |
| FR-CAUP-003 | 更新信用額度資訊 | REWRITE FILE ACCTDAT |
| FR-CAUP-004 | 更新帳戶狀態 | REWRITE FILE ACCTDAT |
| FR-CAUP-005 | 驗證輸入資料格式與範圍 | 程式邏輯驗證 |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 處理使用者按鍵（ENTER/PF3/其他）
3. 帳戶查詢與資料載入
4. 資料驗證與更新處理
5. 更新結果回應

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CAUP as COACTUPC
    participant ACCT as ACCTDAT檔案
    participant Screen as 畫面

    User->>CAUP: 輸入帳戶號碼
    CAUP->>ACCT: READ 帳戶資料
    alt 帳戶存在
        ACCT-->>CAUP: 回傳帳戶資訊
        CAUP->>Screen: 顯示帳戶資料供編輯
        User->>CAUP: 修改並確認更新
        CAUP->>CAUP: 驗證輸入資料
        alt 資料有效
            CAUP->>ACCT: REWRITE 更新帳戶
            ACCT-->>CAUP: 更新成功
            CAUP->>Screen: 顯示成功訊息
        else 資料無效
            CAUP->>Screen: 顯示錯誤訊息
        end
    else 帳戶不存在
        ACCT-->>CAUP: NOTFND
        CAUP->>Screen: 顯示帳戶不存在訊息
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCOUNT-ID | PIC X(11) | BMS Map | [待確認] | Y | 帳戶號碼 |
| CREDIT-LIMIT | PIC 9(9)V99 | BMS Map | [待確認] | N | 信用額度 |
| ACCOUNT-STATUS | PIC X(1) | BMS Map | [待確認] | N | 帳戶狀態 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ACCOUNT-INFO | [待確認] | BMS Map | [待確認] | 帳戶完整資訊 |
| ERROR-MESSAGE | PIC X(78) | BMS Map | [待確認] | 錯誤訊息顯示 |
| SUCCESS-MESSAGE | PIC X(78) | BMS Map | [待確認] | 成功訊息顯示 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| ACCTDAT | [待確認] | RANDOM READ/REWRITE | 帳戶主檔維護 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-CAUP-001 | 信用額度不可為負數 | [待確認] |
| BC-CAUP-002 | 帳戶狀態必須為有效值 | [待確認] |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 帳戶不存在 | 帳戶號碼不存在 | 停留畫面重新輸入 | [待確認] |
| 檔案鎖定 | 檔案使用中，請稍後再試 | 停留畫面 | [待確認] |
| 資料格式錯誤 | 輸入資料格式不正確 | 停留畫面修正 | [待確認] |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COACTUP | 主要處理程式 |
| Copybook | CVACT01Y | [待確認] |
| Copybook | CSDAT01Y | 日期時間處理 |
| 檔案 | ACCTDAT | 帳戶主檔 (READ/REWRITE) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

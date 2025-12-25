---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：初始建立
- 修正類型：功能規格書建立
- 驗證報告：/3_verify_sa_sd/03-CCDL-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-CCDL
#### 功能名稱: 信用卡查詢
#### 對應程式: COCRDSLC
#### 交易代碼: CCDL

---

##### 1. 背景與目的

**功能存在原因**：
- 提供信用卡詳細資訊查詢功能，支援多種查詢條件

**要解決的問題**：
- 依信用卡號查詢特定信用卡資訊
- 依帳戶號碼查詢關聯的信用卡資訊
- 顯示信用卡完整的詳細資料

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-CCDL-001 | 接受信用卡號或帳戶號碼輸入 | RECEIVE MAP [待確認] |
| FR-CCDL-002 | 依卡號查詢信用卡資訊 | READ FILE CARDDAT |
| FR-CCDL-003 | 依帳號查詢關聯信用卡 | READ FILE CCXREF |
| FR-CCDL-004 | 顯示信用卡詳細資訊 | READ FILE ACCTDAT |
| FR-CCDL-005 | 驗證查詢條件格式 | 程式邏輯驗證 |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 處理使用者按鍵（ENTER/PF3/其他）
3. 驗證查詢條件輸入
4. 執行信用卡資料查詢
5. 關聯帳戶資訊查詢
6. 格式化顯示查詢結果

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CCDL as COCRDSLC
    participant CARD as CARDDAT檔案
    participant XREF as CCXREF檔案
    participant ACCT as ACCTDAT檔案
    participant Screen as 畫面

    User->>CCDL: 輸入卡號或帳號
    CCDL->>CCDL: 驗證輸入格式
    
    alt 輸入為信用卡號
        CCDL->>CARD: READ BY 信用卡號
        alt 信用卡存在
            CARD-->>CCDL: 回傳信用卡資料
            CCDL->>XREF: READ 關聯帳戶
            XREF-->>CCDL: 回傳帳戶關聯
            CCDL->>ACCT: READ 帳戶詳細資料
            ACCT-->>CCDL: 回傳帳戶資訊
            CCDL->>Screen: 顯示完整信用卡資訊
        else 信用卡不存在
            CARD-->>CCDL: NOTFND
            CCDL->>Screen: 顯示查無資料訊息
        end
    else 輸入為帳戶號碼
        CCDL->>XREF: READ BY 帳戶號碼
        alt 關聯存在
            XREF-->>CCDL: 回傳信用卡關聯
            CCDL->>CARD: READ 信用卡資料
            CARD-->>CCDL: 回傳信用卡資料
            CCDL->>ACCT: READ 帳戶資料
            ACCT-->>CCDL: 回傳帳戶資訊
            CCDL->>Screen: 顯示完整信用卡資訊
        else 關聯不存在
            XREF-->>CCDL: NOTFND
            CCDL->>Screen: 顯示查無資料訊息
        end
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| SEARCH-KEY | PIC X(16) | BMS Map | [待確認] | Y | 信用卡號或帳戶號碼 |
| SEARCH-TYPE | PIC X(1) | BMS Map | [待確認] | N | 查詢類型識別 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CARD-DETAIL | [待確認] | BMS Map | [待確認] | 信用卡詳細資訊 |
| ACCOUNT-INFO | [待確認] | BMS Map | [待確認] | 關聯帳戶資訊 |
| ERROR-MESSAGE | PIC X(78) | BMS Map | [待確認] | 錯誤訊息顯示 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | [待確認] | RANDOM READ | 信用卡主檔查詢 |
| CCXREF | [待確認] | RANDOM READ | 信用卡帳戶關聯檔查詢 |
| ACCTDAT | [待確認] | RANDOM READ | 帳戶主檔查詢 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-CCDL-001 | 查詢條件不可為空白 | [待確認] |
| BC-CCDL-002 | 信用卡號長度格式驗證 | [待確認] |
| BC-CCDL-003 | 帳戶號碼長度格式驗證 | [待確認] |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 查詢條件空白 | 請輸入信用卡號或帳戶號碼 | 停留畫面重新輸入 | [待確認] |
| 信用卡不存在 | 查無此信用卡資料 | 停留畫面重新查詢 | [待確認] |
| 帳戶無關聯卡片 | 此帳戶無關聯信用卡 | 停留畫面重新查詢 | [待確認] |
| 檔案讀取錯誤 | 檔案存取發生錯誤 | 顯示錯誤訊息 | [待確認] |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COCRDSL | 主要處理程式 |
| Copybook | CVACT02Y | [待確認] |
| Copybook | CVACT03Y | [待確認] |
| Copybook | CSDAT01Y | 日期時間處理 |
| 檔案 | CARDDAT | 信用卡主檔 (READ) |
| 檔案 | CCXREF | 信用卡帳戶關聯檔 (READ) |
| 檔案 | ACCTDAT | 帳戶主檔 (READ) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

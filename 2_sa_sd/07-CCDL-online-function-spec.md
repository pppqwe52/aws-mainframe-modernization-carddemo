---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：12項
  - 遺漏補充：6項
  - 幻覺刪除：2項
  - 不一致更新：4項
- 驗證報告：/3_verify_sa_sd/07-CCDL-verification-report.md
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
- 顯示信用卡基本資料(不含完整帳戶資訊)

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-CCDL-001 | 接受信用卡號或帳戶號碼輸入 | RECEIVE MAP CCRDSLA |
| FR-CCDL-002 | 依卡號查詢信用卡資訊 | READ FILE CARDDAT |
| FR-CCDL-003 | 依帳號查詢關聯信用卡 | READ FILE CARDAIX |
| FR-CCDL-004 | 顯示信用卡基本資訊 | 程式邏輯處理 |
| FR-CCDL-005 | 驗證查詢條件格式 | 程式邏輯驗證 |
| FR-CCDL-006 | 程式進入點判斷 | CDEMO-FROM-PROGRAM判斷 |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷程式進入點來源(CDEMO-FROM-PROGRAM)
2. 判斷是否首次進入（EIBCALEN = 0）
3. 處理使用者按鍵（ENTER/PF3/其他）
4. 驗證查詢條件輸入
5. 執行雙重查詢邏輯(直接查詢或索引查詢)
6. 格式化顯示查詢結果

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CCDL as COCRDSLC
    participant CARD as CARDDAT檔案
    participant CARDAIX as CARDAIX檔案
    participant Screen as 畫面

    User->>CCDL: 輸入卡號或帳號
    CCDL->>CCDL: 判斷程式進入點來源
    CCDL->>CCDL: 驗證輸入格式
    CCDL->>CCDL: 交叉驗證帳號和卡號
    
    alt 輸入為信用卡號
        CCDL->>CARD: READ BY 信用卡號
        alt 信用卡存在
            CARD-->>CCDL: 回傳信用卡資料
            CCDL->>Screen: 顯示信用卡基本資訊
        else 信用卡不存在
            CARD-->>CCDL: NOTFND
            CCDL->>Screen: 顯示查無資料訊息
        end
    else 輸入為帳戶號碼
        CCDL->>CARDAIX: READ BY 帳戶號碼索引
        alt 索引存在
            CARDAIX-->>CCDL: 回傳信用卡關聯
            CCDL->>CARD: READ 信用卡資料
            CARD-->>CCDL: 回傳信用卡資料
            CCDL->>Screen: 顯示信用卡基本資訊
        else 索引不存在
            CARDAIX-->>CCDL: NOTFND
            CCDL->>Screen: 顯示查無資料訊息
        end
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| SEARCH-CARDNUM | PIC X(16) | BMS Map CCRDSLA | COCRDSL | N | 信用卡號 |
| SEARCH-ACCTID | PIC X(11) | BMS Map CCRDSLA | COCRDSL | N | 帳戶號碼 |
| FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y | N | 呼叫來源程式 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CARD-BASIC-INFO | 卡片基本資料 | BMS Map CCRDSLA | COCRDSL | 信用卡基本資訊 |
| ERROR-MESSAGE | PIC X(78) | BMS Map CCRDSLA | COCRDSL | 錯誤訊息顯示 |
| FIELD-ATTRIBUTES | 畫面屬性控制 | BMS Map CCRDSLA | COCRDSL | 欄位保護和顏色控制 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | [待確認] | RANDOM READ | 信用卡主檔查詢 |
| CARDAIX | [待確認] | RANDOM READ | 信用卡帳戶索引檔查詢 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-CCDL-001 | 查詢條件不可為空白 | Line 2200+ |
| BC-CCDL-002 | 信用卡號長度格式驗證 | Line 2220+ |
| BC-CCDL-003 | 帳戶號碼長度格式驗證 | Line 2210+ |
| BC-CCDL-004 | 帳號和卡號交叉驗證 | Line 2200+ |
| BC-CCDL-005 | 數值格式驗證 | Line 2210+, 2220+ |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 查詢條件空白 | 請輸入信用卡號或帳戶號碼 | 停留畫面重新輸入 | Line 2200+ |
| 信用卡不存在 | 查無此信用卡資料 | 停留畫面重新查詢 | Line 9100+ |
| 帳戶無關聯卡片 | 此帳戶無關聯信用卡 | 停留畫面重新查詢 | Line 9150+ |
| 檔案讀取錯誤 | 檔案存取發生錯誤(DFHRESP) | 顯示錯誤訊息 | Line 9100+ |
| 輸入格式錯誤 | 輸入格式不正確 | 停留畫面修正 | Line 2210+, 2220+ |
| 交叉驗證失敗 | 帳號和卡號不符 | 停留畫面重新輸入 | Line 2200+ |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COCRDSLC | 主要處理程式 |
| BMS Map | CCRDSLA | 信用卡查詢畫面 |
| Copybook | CVCRD01Y | 共用資料結構 |
| Copybook | COCRDSL | 信用卡查詢畫面結構 |
| Copybook | CVACT02Y | 帳戶資料結構 |
| Copybook | CVCUS01Y | 客戶資料結構 |
| Copybook | COCOM01Y | 程式間通訊區 |
| 檔案 | CARDDAT | 信用卡主檔 (READ) |
| 檔案 | CARDAIX | 信用卡帳戶索引檔 (READ) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

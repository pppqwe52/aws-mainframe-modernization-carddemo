---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：10項
  - 遺漏補充：7項
  - 幻覺刪除：1項
  - 不一致更新：2項
- 驗證報告：/3_verify_sa_sd/06-CCLI-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-CCLI
#### 功能名稱: 信用卡清單
#### 對應程式: COCRDLIC
#### 交易代碼: CCLI

---

##### 1. 背景與目的

**功能存在原因**：
- 提供信用卡資料瀏覽功能，支援分頁顯示大量信用卡記錄

**要解決的問題**：
- 顯示系統中所有信用卡的清單資訊
- 支援分頁瀏覽功能以處理大量資料
- 提供信用卡基本資訊的快速檢視
- 支援記錄選擇和操作功能

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-CCLI-001 | 顯示信用卡清單資料 | STARTBR/READNEXT CARDDAT |
| FR-CCLI-002 | 支援分頁瀏覽功能 | 程式邏輯處理 |
| FR-CCLI-003 | 處理上一頁/下一頁操作 | PF7/PF8 按鍵處理 |
| FR-CCLI-004 | 顯示清單總筆數資訊 | 程式計數邏輯 |
| FR-CCLI-005 | 記錄選擇功能(S/U選擇) | S/U選擇邏輯處理 |
| FR-CCLI-006 | 過濾條件功能 | 帳戶和卡號過濾邏輯 |
| FR-CCLI-007 | 程式間轉移功能 | XCTL到詳細/更新程式 |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 處理使用者按鍵（PF7/PF8/PF3/ENTER/其他）
3. 處理記錄選擇操作(S/U)
4. 讀取信用卡資料並分頁處理
5. 應用過濾條件
6. 格式化顯示清單資料
7. 執行程式轉移(如有選擇)

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CCLI as COCRDLIC
    participant CARD as CARDDAT檔案
    participant Screen as 畫面
    participant Target as 目標程式

    User->>CCLI: 進入信用卡清單
    CCLI->>CARD: STARTBR 信用卡資料
    CARD-->>CCLI: 開始瀏覽
    CCLI->>CARD: READNEXT 信用卡記錄
    CARD-->>CCLI: 回傳信用卡記錄
    CCLI->>CCLI: 應用過濾條件
    CCLI->>Screen: 顯示第一頁清單
    
    alt 使用者按PF8(下一頁)
        User->>CCLI: PF8 下一頁
        CCLI->>CARD: READNEXT 下一批資料
        CARD-->>CCLI: 回傳下一頁記錄
        CCLI->>Screen: 顯示下一頁清單
    else 使用者按PF7(上一頁)
        User->>CCLI: PF7 上一頁
        CCLI->>CARD: READPREV 上一批資料
        CARD-->>CCLI: 回傳上一頁記錄
        CCLI->>Screen: 顯示上一頁清單
    else 使用者選擇記錄(S/U)
        User->>CCLI: 輸入S或U選擇記錄
        CCLI->>CCLI: 驗證選擇操作
        alt 選擇有效
            CCLI->>Target: XCTL到詳細或更新程式
        else 選擇無效
            CCLI->>Screen: 顯示錯誤訊息
        end
    end
    
    CCLI->>CARD: ENDBR 結束瀏覽
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| PAGE-REQUEST | PIC X(1) | 按鍵操作 | COCRDLI | N | 分頁請求(PF7/PF8) |
| SELECTION-ACTION | PIC X(1) | BMS Map | COCRDLI | N | 記錄選擇(S/U) |
| FILTER-ACCOUNT | PIC X(11) | BMS Map | COCRDLI | N | 帳戶過濾條件 |
| FILTER-CARDNUM | PIC X(16) | BMS Map | COCRDLI | N | 卡號過濾條件 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CARD-LIST | 陣列結構 | BMS Map CCRDLIA | COCRDLI | 信用卡清單資料 |
| PAGE-INFO | PIC X(20) | BMS Map CCRDLIA | COCRDLI | 分頁資訊顯示 |
| TOTAL-COUNT | PIC 9(5) | BMS Map CCRDLIA | COCRDLI | 總筆數顯示 |
| SCREEN-NUM | WS-CA-SCREEN-NUM | BMS Map CCRDLIA | COCRDLI | 目前頁數 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | [待確認] | BROWSE (STARTBR/READNEXT/READPREV/ENDBR) | 信用卡主檔瀏覽 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-CCLI-001 | 每頁最多顯示7筆記錄 | Line 150 WS-MAX-SCREEN-LINES |
| BC-CCLI-002 | 第一頁時PF7無效 | Line 200+ |
| BC-CCLI-003 | 最後一頁時PF8無效 | Line 200+ |
| BC-CCLI-004 | 帳號格式驗證 | Line 2210+ |
| BC-CCLI-005 | 卡號格式驗證 | Line 2220+ |
| BC-CCLI-006 | 只能選擇一筆記錄進行操作 | Line 2250+ |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 檔案讀取錯誤 | 檔案存取發生錯誤 | 顯示錯誤訊息 | Line 9000+ |
| 無資料可顯示 | 查無信用卡資料 | 顯示空白清單 | Line 9000+ |
| 檔案結束 | 已到達最後一頁 | 停用PF8功能 | Line 9000+ |
| 多重選擇錯誤 | 請只選擇一筆記錄進行檢視或更新 | 停留畫面重新選擇 | Line 2250+ |
| 無效操作碼 | 無效的操作代碼 | 停留畫面重新輸入 | Line 2250+ |
| 輸入格式錯誤 | 帳號或卡號格式不正確 | 停留畫面修正 | Line 2210+, 2220+ |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COCRDLIC | 主要處理程式 |
| BMS Map | CCRDLIA | 信用卡清單畫面 |
| Copybook | CVCRD01Y | 共用資料結構 |
| Copybook | COCRDLI | 信用卡清單畫面結構 |
| Copybook | CVACT02Y | 帳戶資料結構 |
| 檔案 | CARDDAT | 信用卡主檔 (BROWSE) |
| 轉移程式 | COCRDSLC | 信用卡詳細程式 (XCTL) |
| 轉移程式 | COCRDUPC | 信用卡更新程式 (XCTL) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

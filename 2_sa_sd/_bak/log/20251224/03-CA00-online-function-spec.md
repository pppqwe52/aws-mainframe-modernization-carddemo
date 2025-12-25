---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：2項
  - 遺漏補充：0項
  - 幻覺刪除：0項
  - 不一致更新：2項
- 驗證報告：/3_verify_sa_sd/01-CA00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-003
#### 功能名稱: 管理者選單
#### 對應程式: COADM01C
#### 交易代碼: CA00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供管理者專用的功能選單介面
- 整合管理者相關的系統管理功能
- 作為管理者功能的統一入口點

**要解決的問題**：
- 提供管理者功能選單導航
- 整合使用者管理與交易類型管理功能
- 確保管理者權限控制和功能存取

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|
| FR-003A | 轉換輸入資料為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 格式化日期時間顯示 | 處理邏輯 | FUNCTION CURRENT-DATE TO 日期工作區 (段落: 標題處理段落) |
| FR-XXX | 執行xctl操作 | 流程控制 | EXEC CICS XCTL (段落: 相關處理段落) |
---------|---------|-------------|-----------|
| FR-001 | 顯示管理者功能選單畫面 | 流程控制 | SEND MAP COADM01 (段落: MAIN-PARA) |
| FR-002 | 接受使用者選單選擇輸入 | 參數驗證 | RECEIVE MAP COADM01 (段落: MAIN-PARA) |
| FR-003 | 透過選項1提供使用者清單功能入口 | 流程控制 | XCTL PROGRAM('COUSR00C') (段落: PROCESS-ENTER-KEY) |
| FR-003A | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-004 | 透過選項2提供使用者新增功能入口 | 流程控制 | XCTL PROGRAM('COUSR01C') (段落: PROCESS-ENTER-KEY) |
| FR-005 | 處理功能選項導向 | 流程控制 | EVALUATE OPTIONI (段落: PROCESS-ENTER-KEY) |
| FR-006 | 處理返回上層選單功能 | 流程控制 | WHEN DFHPF3 (段落: MAIN-PARA) |
| FR-007 | 處理程式錯誤異常狀況 | 錯誤處理 | HANDLE CONDITION PGMIDERR (段落: MAIN-PARA) |
| FR-008 | 驗證選項輸入有效性 | 參數驗證 | IF OPTIONI NOT = '1' AND NOT = '2' (段落: PROCESS-ENTER-KEY) |
| FR-009 | 填入標題與時間資訊 | 處理邏輯 | POPULATE-HEADER-INFO (段落: POPULATE-HEADER-INFO) |
| FR-010 | 處理無效按鍵 | 錯誤處理 | WHEN OTHER (段落: MAIN-PARA) |

##### 3. 流程與邏輯

##### 3. 流程與邏輯

**處理步驟**：

1. **設定錯誤處理條件** (段落: MAIN-PARA)
   - 執行：HANDLE CONDITION PGMIDERR(HANDLE-PGMIDERR)
   - 業務邏輯：錯誤處理 - 程式錯誤異常處理

2. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：PERFORM POPULATE-HEADER-INFO + SEND MAP COADM01 ERASE

3. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM PROCESS-ENTER-KEY
   - PF3 鍵：XCTL PROGRAM('COMEN01C') 返回主選單
   - 其他：顯示無效按鍵錯誤訊息

4. **驗證選項輸入** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 選項有效性檢查
   - 檢查：IF OPTIONI NOT = '1' AND NOT = '2'
   - 錯誤處理：顯示 'Invalid option. Please try again.' 錯誤訊息

5. **功能選項導向** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：流程控制 - 功能導航與程式呼叫
   - 選項 '1'：XCTL PROGRAM('COUSR00C') 使用者清單
   - 選項 '2'：XCTL PROGRAM('COUSR01C') 使用者新增

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **選項驗證**：
  - 有效值檢查：`IF OPTIONI NOT = '1' AND OPTIONI NOT = '2'`
  - 錯誤處理：設定錯誤訊息 'Invalid option. Please try again.'

**核心邏輯** (段落: PROCESS-ENTER-KEY)：
- **選項處理**：
  - 選項 '1'：`EXEC CICS XCTL PROGRAM('COUSR00C') COMMAREA(CARDDEMO-COMMAREA) LENGTH(LENGTH OF CARDDEMO-COMMAREA)`
  - 選項 '2'：`EXEC CICS XCTL PROGRAM('COUSR01C') COMMAREA(CARDDEMO-COMMAREA) LENGTH(LENGTH OF CARDDEMO-COMMAREA)`

**資料邏輯**：
- **COMMAREA 資料傳遞**：
  - 程式間狀態維持：傳遞使用者資訊至目標程式
  - 資料結構：CARDDEMO-COMMAREA

**控制邏輯** (段落: MAIN-PARA, PROCESS-ENTER-KEY)：
- **成功路徑** (段落: PROCESS-ENTER-KEY)：
  - `EXEC CICS XCTL PROGRAM(目標程式) COMMAREA(CARDDEMO-COMMAREA) LENGTH(LENGTH OF CARDDEMO-COMMAREA)`
  
- **失敗路徑** (段落: PROCESS-ENTER-KEY)：
  - `MOVE 錯誤訊息 TO ERRMSGO`
  - `PERFORM POPULATE-HEADER-INFO`
  - `SEND MAP COADM01 DATAONLY CURSOR`
  - `RETURN TRANSID('CA00')`

**錯誤處理邏輯** (段落: HANDLE-PGMIDERR)：
- **程式錯誤處理**：
  - 觸發條件：HANDLE CONDITION PGMIDERR
  - 處理方式：顯示程式錯誤訊息並返回選單

**資料轉換邏輯** (段落: 資料處理段落)：
- **大小寫轉換**：
  - 帳號標準化：`FUNCTION UPPER-CASE(輸入欄位) TO 工作變數`
  - 密碼標準化：`FUNCTION UPPER-CASE(輸入欄位) TO 工作變數`
  - 目的：確保與檔案中儲存的大寫資料一致，避免大小寫差異造成比對失敗

- **格式轉換**：
  - 數值轉換：`FUNCTION NUMVAL(字串欄位) TO 數值欄位`
  - 日期格式化：`FUNCTION CURRENT-DATE TO 日期工作區`
  - 字串處理：`INSPECT ... CONVERTING ... TO ...`

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COADM01C as COADM01C<br/>管理者選單
    participant COUSR00C as COUSR00C<br/>使用者清單
    participant COUSR01C as COUSR01C<br/>使用者新增
    participant COMEN01C as COMEN01C<br/>主選單

    User->>COADM01C: 進入管理者選單 (CA00)
    
    COADM01C->>COADM01C: HANDLE CONDITION PGMIDERR
    
    alt 首次進入 (EIBCALEN = 0)
        COADM01C->>COADM01C: POPULATE-HEADER-INFO
        COADM01C->>User: SEND MAP COADM01 ERASE
    else 非首次進入
        COADM01C->>COADM01C: RECEIVE MAP COADM01
        
        alt 按下 ENTER 鍵 (EIBAID = DFHENTER)
            COADM01C->>COADM01C: PROCESS-ENTER-KEY
            
            alt 選項無效 (NOT '1' AND NOT '2')
                COADM01C->>COADM01C: 設定錯誤訊息 'Invalid option'
                COADM01C->>User: SEND MAP DATAONLY CURSOR
                COADM01C->>User: RETURN TRANSID('CA00')
            else 選項 '1' (使用者清單)
                COADM01C->>COUSR00C: XCTL PROGRAM('COUSR00C')
                COUSR00C->>User: 顯示使用者清單功能
            else 選項 '2' (使用者新增)
                COADM01C->>COUSR01C: XCTL PROGRAM('COUSR01C')
                COUSR01C->>User: 顯示使用者新增功能
            end
            
        else 按下 PF3 鍵 (EIBAID = DFHPF3)
            COADM01C->>COMEN01C: XCTL PROGRAM('COMEN01C')
            Note over COADM01C: 返回主選單
            
        else 按下其他鍵
            COADM01C->>COADM01C: 設定錯誤訊息 'Invalid key pressed'
            COADM01C->>User: SEND MAP DATAONLY
            COADM01C->>User: RETURN TRANSID('CA00')
        end
    end
    
    Note over COADM01C: 程式錯誤處理
    alt 程式錯誤 (PGMIDERR)
        COADM01C->>COADM01C: HANDLE-PGMIDERR
        COADM01C->>COADM01C: 設定錯誤訊息
        COADM01C->>User: SEND MAP DATAONLY
        COADM01C->>User: RETURN TRANSID('CA00')
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| OPTIONI | PIC X(2) | BMS Map | COADM01 | Y | 選單選擇項目 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COADM01 | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COADM01 | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COADM01 | 程式名稱顯示 |
| OPTN001O | PIC X(40) | BMS Map | COADM01 | 選單選項1文字 |
| OPTN002O | PIC X(40) | BMS Map | COADM01 | 選單選項2文字 |
| OPTN003O | PIC X(40) | BMS Map | COADM01 | 選單選項3文字 |
| OPTN004O | PIC X(40) | BMS Map | COADM01 | 選單選項4文字 |
| OPTN005O | PIC X(40) | BMS Map | COADM01 | 選單選項5文字 |
| OPTN006O | PIC X(40) | BMS Map | COADM01 | 選單選項6文字 |
| OPTN007O | PIC X(40) | BMS Map | COADM01 | 選單選項7文字 |
| OPTN008O | PIC X(40) | BMS Map | COADM01 | 選單選項8文字 |
| OPTN009O | PIC X(40) | BMS Map | COADM01 | 選單選項9文字 |
| OPTN010O | PIC X(40) | BMS Map | COADM01 | 選單選項10文字 |
| OPTN011O | PIC X(40) | BMS Map | COADM01 | 選單選項11文字 |
| OPTN012O | PIC X(40) | BMS Map | COADM01 | 選單選項12文字 |
| TITLE01O | PIC X(40) | BMS Map | COADM01 | 畫面標題1 |
| TITLE02O | PIC X(40) | BMS Map | COADM01 | 畫面標題2 |
| CURDATEO | PIC X(8) | BMS Map | COADM01 | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COADM01 | 當前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COADM01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CA00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-OPTION-X | PIC X(2) | SPACES | 選項輸入暫存 |
| WS-OPTION | PIC 9(2) | ZEROS | 選項數值轉換 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 迴圈索引 |
| WS-ADMIN-OPT-TXT | PIC X(40) | SPACES | 管理選項文字 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-001 | 選擇項目必須為數值 | Line 118 |
| BC-002 | 選擇項目必須在有效範圍內 | Line 118 |
| BC-003 | 選擇項目不可為零 | Line 118 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 非數值輸入 | 'Please enter a valid option number...' | 顯示錯誤訊息並重新顯示選單 | Line 120-121 |
| 超出範圍 | 'Please enter a valid option number...' | 顯示錯誤訊息並重新顯示選單 | Line 120-121 |
| 程式錯誤 | 'This option is not installed ...' | 異常處理並返回 | Line 275-280 |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COADM01 | BMS Map 定義 |
| Copybook | COADM02Y | 管理功能共用資料結構 |
| Copybook | COCOM01Y | COMMAREA 結構定義 |
| Copybook | COTTL01Y | 標題資訊定義 |
| Copybook | CSDAT01Y | 日期時間處理 |
| Copybook | CSMSG01Y | 共用訊息定義 |
| Copybook | CSUSR01Y | 使用者資訊定義 |
| Copybook | DFHAID | CICS AID 鍵定義 |
| Copybook | DFHBMSCA | BMS 屬性定義 |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單 (CA00 | COADM01C | 管理者選單)

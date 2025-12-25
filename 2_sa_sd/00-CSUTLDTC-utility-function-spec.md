---
**修正記錄**
- 修正日期：2025-12-25
- 修正項目數：初始版本建立
- 修正類型：新增共用程式功能規格書
- 驗證報告：/3_verify_sa_sd/13-CSUTLDTC-verification-report.md
---

# 功能規格書（共用程式）

#### 功能編號: F-013
#### 功能名稱: 日期格式驗證與轉換工具
#### 對應程式: CSUTLDTC
#### 程式類型: 共用程式 (Utility Program)

---

##### 1. 背景與目的

**功能存在原因**：
- 提供系統統一的日期驗證機制，確保日期格式正確性與有效性
- 利用 IBM LE (Language Environment) CEEDAYS API 進行標準日期驗證
- 作為共用程式供其他交易程式呼叫，避免重複開發日期驗證邏輯

**要解決的問題**：
- 驗證輸入日期是否符合指定格式（如 YYYYMMDD、YYYY-MM-DD）
- 檢查日期的邏輯有效性（如閏年、月份天數限制）
- 提供標準化的錯誤回應機制，便於呼叫程式處理

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收日期字串參數 | 參數驗證 | LINKAGE SECTION LS-DATE (行: 75) |
| FR-002 | 接收日期格式參數 | 參數驗證 | LINKAGE SECTION LS-DATE-FORMAT (行: 76) |
| FR-003 | 初始化工作變數 | 處理邏輯 | INITIALIZE WS-MESSAGE (段落: PROCEDURE DIVISION, 行: 79) |
| FR-004 | 設定日期字串長度 | 處理邏輯 | MOVE LENGTH OF LS-DATE TO VSTRING-LENGTH (段落: A000-MAIN, 行: 89) |
| FR-005 | 複製日期內容到工作區 | 處理邏輯 | MOVE LS-DATE TO VSTRING-TEXT, WS-DATE (段落: A000-MAIN, 行: 90-91) |
| FR-006 | 設定日期格式長度 | 處理邏輯 | MOVE LENGTH OF LS-DATE-FORMAT TO VSTRING-LENGTH (段落: A000-MAIN, 行: 92-93) |
| FR-007 | 複製日期格式到工作區 | 處理邏輯 | MOVE LS-DATE-FORMAT TO VSTRING-TEXT, WS-DATE-FMT (段落: A000-MAIN, 行: 94-96) |
| FR-008 | 初始化輸出變數 | 處理邏輯 | MOVE 0 TO OUTPUT-LILLIAN (段落: A000-MAIN, 行: 97) |
| FR-009 | 呼叫 CEEDAYS API 驗證日期 | 資料存取 | CALL "CEEDAYS" USING WS-DATE-TO-TEST, WS-DATE-FORMAT, OUTPUT-LILLIAN, FEEDBACK-CODE (段落: A000-MAIN, 行: 99-103) |
| FR-010 | 提取回應碼資訊 | 處理邏輯 | MOVE SEVERITY OF FEEDBACK-CODE TO WS-SEVERITY-N (段落: A000-MAIN, 行: 105-106) |
| FR-011 | 判斷日期驗證結果 | 處理邏輯 | EVALUATE TRUE (段落: A000-MAIN, 行: 110-130) |
| FR-012 | 處理有效日期情況 | 處理邏輯 | WHEN FC-INVALID-DATE MOVE 'Date is valid' (段落: A000-MAIN, 行: 111-112) |
| FR-013 | 處理資料不足錯誤 | 錯誤處理 | WHEN FC-INSUFFICIENT-DATA MOVE 'Insufficient' (段落: A000-MAIN, 行: 113-114) |
| FR-014 | 處理日期值錯誤 | 錯誤處理 | WHEN FC-BAD-DATE-VALUE MOVE 'Datevalue error' (段落: A000-MAIN, 行: 115-116) |
| FR-015 | 處理無效紀元錯誤 | 錯誤處理 | WHEN FC-INVALID-ERA MOVE 'Invalid Era' (段落: A000-MAIN, 行: 117-118) |
| FR-016 | 處理不支援範圍錯誤 | 錯誤處理 | WHEN FC-UNSUPP-RANGE MOVE 'Unsupp. Range' (段落: A000-MAIN, 行: 119-120) |
| FR-017 | 處理無效月份錯誤 | 錯誤處理 | WHEN FC-INVALID-MONTH MOVE 'Invalid month' (段落: A000-MAIN, 行: 121-122) |
| FR-018 | 處理格式字串錯誤 | 錯誤處理 | WHEN FC-BAD-PIC-STRING MOVE 'Bad Pic String' (段落: A000-MAIN, 行: 123-124) |
| FR-019 | 處理非數值資料錯誤 | 錯誤處理 | WHEN FC-NON-NUMERIC-DATA MOVE 'Nonnumeric data' (段落: A000-MAIN, 行: 125-126) |
| FR-020 | 處理年份為零錯誤 | 錯誤處理 | WHEN FC-YEAR-IN-ERA-ZERO MOVE 'YearInEra is 0' (段落: A000-MAIN, 行: 127-128) |
| FR-021 | 處理其他未知錯誤 | 錯誤處理 | WHEN OTHER MOVE 'Date is invalid' (段落: A000-MAIN, 行: 129-130) |
| FR-022 | 回傳驗證結果 | 流程控制 | MOVE WS-MESSAGE TO LS-RESULT (段落: PROCEDURE DIVISION, 行: 84) |
| FR-023 | 設定回傳碼 | 流程控制 | MOVE WS-SEVERITY-N TO RETURN-CODE (段落: PROCEDURE DIVISION, 行: 85) |
| FR-024 | 結束程式執行 | 流程控制 | EXIT PROGRAM (段落: PROCEDURE DIVISION, 行: 87) |

##### 3. 流程與邏輯

**處理步驟**：

1. **程式初始化** (段落: PROCEDURE DIVISION)
   - 業務邏輯：流程控制 - 程式啟動與初始化
   - 初始化訊息區：INITIALIZE WS-MESSAGE
   - 清空日期工作區：MOVE SPACES TO WS-DATE

2. **主要處理流程** (段落: A000-MAIN)
   - 業務邏輯：流程控制 - 執行主要驗證邏輯
   - 執行：PERFORM A000-MAIN THRU A000-MAIN-EXIT

3. **參數準備** (段落: A000-MAIN)
   - 業務邏輯：處理邏輯 - 輸入參數格式化
   - 日期長度設定：MOVE LENGTH OF LS-DATE TO VSTRING-LENGTH OF WS-DATE-TO-TEST
   - 日期內容複製：MOVE LS-DATE TO VSTRING-TEXT OF WS-DATE-TO-TEST, WS-DATE
   - 格式長度設定：MOVE LENGTH OF LS-DATE-FORMAT TO VSTRING-LENGTH OF WS-DATE-FORMAT
   - 格式內容複製：MOVE LS-DATE-FORMAT TO VSTRING-TEXT OF WS-DATE-FORMAT, WS-DATE-FMT

4. **CEEDAYS API 呼叫** (段落: A000-MAIN)
   - 業務邏輯：資料存取 - 外部 API 呼叫進行日期驗證
   - 初始化輸出：MOVE 0 TO OUTPUT-LILLIAN
   - API 呼叫：CALL "CEEDAYS" USING WS-DATE-TO-TEST, WS-DATE-FORMAT, OUTPUT-LILLIAN, FEEDBACK-CODE

5. **回應碼處理** (段落: A000-MAIN)
   - 業務邏輯：處理邏輯 - API 回應解析
   - 嚴重性代碼：MOVE SEVERITY OF FEEDBACK-CODE TO WS-SEVERITY-N
   - 訊息編號：MOVE MSG-NO OF FEEDBACK-CODE TO WS-MSG-NO-N

6. **驗證結果判斷** (段落: A000-MAIN)
   - 業務邏輯：處理邏輯 + 錯誤處理 - 結果分類與訊息設定
   - 使用 EVALUATE TRUE 結構判斷不同錯誤條件
   - 根據 FEEDBACK-CODE 設定對應的結果訊息

7. **結果回傳** (段落: PROCEDURE DIVISION)
   - 業務邏輯：流程控制 - 結果輸出與程式結束
   - 結果複製：MOVE WS-MESSAGE TO LS-RESULT
   - 回傳碼設定：MOVE WS-SEVERITY-N TO RETURN-CODE
   - 程式結束：EXIT PROGRAM

**業務邏輯詳細分析**：

**驗證邏輯** (段落: A000-MAIN)：
- **參數格式化**：
  - 將輸入的日期字串轉換為 CEEDAYS API 所需的 VSTRING 格式
  - 設定正確的字串長度，確保 API 能正確解析
  - 同時處理日期內容和日期格式兩個參數

**核心邏輯** (段落: A000-MAIN)：
- **CEEDAYS API 整合**：
  - 呼叫 IBM LE 提供的標準日期驗證服務
  - 傳入日期字串、格式字串、輸出區域和回饋碼結構
  - 利用系統級服務確保驗證的準確性和一致性

- **錯誤分類處理**：
  - FC-INVALID-DATE (X'0000000000000000')：日期有效
  - FC-INSUFFICIENT-DATA (X'000309CB59C3C5C5')：資料不足
  - FC-BAD-DATE-VALUE (X'000309CC59C3C5C5')：日期值錯誤
  - FC-INVALID-ERA (X'000309CD59C3C5C5')：無效紀元
  - FC-UNSUPP-RANGE (X'000309D159C3C5C5')：不支援的範圍
  - FC-INVALID-MONTH (X'000309D559C3C5C5')：無效月份
  - FC-BAD-PIC-STRING (X'000309D659C3C5C5')：格式字串錯誤
  - FC-NON-NUMERIC-DATA (X'000309D859C3C5C5')：非數值資料
  - FC-YEAR-IN-ERA-ZERO (X'000309D959C3C5C5')：年份為零

**資料邏輯** (段落: A000-MAIN)：
- **VSTRING 結構處理**：
  - 動態長度字串結構，包含長度欄位和內容欄位
  - 長度欄位：PIC S9(4) BINARY，記錄實際字串長度
  - 內容欄位：可變長度字元陣列，最大 256 字元

**控制邏輯** (段落: PROCEDURE DIVISION)：
- **程式介面**：
  - 使用 LINKAGE SECTION 定義三個參數介面
  - 輸入參數：日期字串 (10 字元)、格式字串 (10 字元)
  - 輸出參數：驗證結果 (80 字元結構化訊息)

- **回傳機制**：
  - RETURN-CODE：數值型回傳碼 (0=成功，非0=錯誤)
  - LS-RESULT：詳細的結構化錯誤訊息

```mermaid
sequenceDiagram
    participant Caller as 呼叫程式<br/>(COTRN02C等)
    participant CSUTLDTC as CSUTLDTC<br/>日期驗證程式
    participant CEEDAYS as CEEDAYS<br/>IBM LE API

    Caller->>CSUTLDTC: CALL USING 日期, 格式, 結果區
    CSUTLDTC->>CSUTLDTC: 初始化工作變數 (INITIALIZE)
    CSUTLDTC->>CSUTLDTC: 設定 VSTRING 結構 (A000-MAIN)
    
    Note over CSUTLDTC: 準備 API 參數
    CSUTLDTC->>CSUTLDTC: 設定日期長度與內容
    CSUTLDTC->>CSUTLDTC: 設定格式長度與內容
    
    CSUTLDTC->>CEEDAYS: CALL "CEEDAYS" 驗證日期
    
    alt 日期有效 (FC-INVALID-DATE)
        CEEDAYS->>CSUTLDTC: 回傳成功 (SEVERITY=0)
        CSUTLDTC->>CSUTLDTC: 設定 'Date is valid'
    else 資料不足 (FC-INSUFFICIENT-DATA)
        CEEDAYS->>CSUTLDTC: 回傳錯誤碼
        CSUTLDTC->>CSUTLDTC: 設定 'Insufficient'
    else 日期值錯誤 (FC-BAD-DATE-VALUE)
        CEEDAYS->>CSUTLDTC: 回傳錯誤碼
        CSUTLDTC->>CSUTLDTC: 設定 'Datevalue error'
    else 其他錯誤
        CEEDAYS->>CSUTLDTC: 回傳對應錯誤碼
        CSUTLDTC->>CSUTLDTC: 設定對應錯誤訊息
    end
    
    CSUTLDTC->>CSUTLDTC: 組合完整結果訊息
    CSUTLDTC->>CSUTLDTC: 設定 RETURN-CODE
    CSUTLDTC->>Caller: EXIT PROGRAM 回傳結果
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| LS-DATE | PIC X(10) | 呼叫程式 | LINKAGE SECTION | Y | 待驗證的日期字串 |
| LS-DATE-FORMAT | PIC X(10) | 呼叫程式 | LINKAGE SECTION | Y | 日期格式字串 (如 YYYYMMDD) |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| LS-RESULT | PIC X(80) | 呼叫程式 | LINKAGE SECTION | 結構化驗證結果訊息 |
| RETURN-CODE | PIC 9(4) | 系統 | 系統變數 | 數值型回傳碼 (0=成功) |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-DATE-TO-TEST | VSTRING 結構 | - | CEEDAYS API 日期參數 |
| WS-DATE-FORMAT | VSTRING 結構 | - | CEEDAYS API 格式參數 |
| OUTPUT-LILLIAN | PIC S9(9) BINARY | 0 | CEEDAYS API 輸出 (Lillian 日期) |
| WS-MESSAGE | PIC X(80) | SPACES | 結果訊息組合區 |
| WS-SEVERITY | PIC X(04) | - | 嚴重性代碼 (字元型) |
| WS-SEVERITY-N | PIC 9(4) | - | 嚴重性代碼 (數值型) |
| WS-MSG-NO | PIC X(04) | - | 訊息編號 (字元型) |
| WS-MSG-NO-N | PIC 9(4) | - | 訊息編號 (數值型) |
| WS-RESULT | PIC X(15) | - | 驗證結果描述 |
| WS-DATE | PIC X(10) | SPACES | 日期字串工作區 |
| WS-DATE-FMT | PIC X(10) | - | 格式字串工作區 |
| FEEDBACK-CODE | 複合結構 | - | CEEDAYS API 回饋碼結構 |

**VSTRING 結構說明**：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| Vstring-length | PIC S9(4) BINARY | 字串實際長度 |
| Vstring-text | PIC X OCCURS 0 TO 256 | 可變長度字元陣列 |

**FEEDBACK-CODE 結構說明**：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| FEEDBACK-TOKEN-VALUE | PIC X(8) | 錯誤代碼標記值 |
| SEVERITY | PIC S9(4) BINARY | 嚴重性等級 |
| MSG-NO | PIC S9(4) BINARY | 訊息編號 |
| CASE-SEV-CTL | PIC X | 嚴重性控制 |
| FACILITY-ID | PIC XXX | 設施識別碼 |
| I-S-INFO | PIC S9(9) BINARY | 資訊欄位 |

**結果訊息格式** (LS-RESULT 80 字元結構)：
```
位置 1-4:   嚴重性代碼 (WS-SEVERITY)
位置 5-15:  固定文字 'Mesg Code:'
位置 16-19: 訊息編號 (WS-MSG-NO)
位置 20:    空白
位置 21-35: 驗證結果 (WS-RESULT)
位置 36:    空白
位置 37-45: 固定文字 'TstDate:'
位置 46-55: 測試日期 (WS-DATE)
位置 56:    空白
位置 57-66: 固定文字 'Mask used:'
位置 67-76: 使用格式 (WS-DATE-FMT)
位置 77:    空白
位置 78-80: 保留空間
```

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 日期字串最大長度 10 字元 | LINKAGE SECTION LS-DATE |
| BC-002 | 格式字串最大長度 10 字元 | LINKAGE SECTION LS-DATE-FORMAT |
| BC-003 | VSTRING 內容最大 256 字元 | WS-DATE-TO-TEST, WS-DATE-FORMAT 定義 |
| BC-004 | 結果訊息固定 80 字元 | LINKAGE SECTION LS-RESULT |
| BC-005 | 支援的日期格式由 CEEDAYS API 決定 | CALL "CEEDAYS" 參數限制 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 日期有效 | Date is valid | 回傳成功 (SEVERITY=0) | 段落: A000-MAIN, WHEN FC-INVALID-DATE |
| 資料不足 | Insufficient | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-INSUFFICIENT-DATA |
| 日期值錯誤 | Datevalue error | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-BAD-DATE-VALUE |
| 無效紀元 | Invalid Era | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-INVALID-ERA |
| 不支援範圍 | Unsupp. Range | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-UNSUPP-RANGE |
| 無效月份 | Invalid month | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-INVALID-MONTH |
| 格式字串錯誤 | Bad Pic String | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-BAD-PIC-STRING |
| 非數值資料 | Nonnumeric data | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-NON-NUMERIC-DATA |
| 年份為零 | YearInEra is 0 | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN FC-YEAR-IN-ERA-ZERO |
| 其他未知錯誤 | Date is invalid | 回傳錯誤訊息 | 段落: A000-MAIN, WHEN OTHER |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| API | CEEDAYS | IBM LE 日期驗證服務 (核心驗證邏輯) |
| 呼叫程式 | COTRN02C | 交易新增功能 (日期欄位驗證) |
| 呼叫程式 | CORPT00C | 報表功能 (日期參數驗證) |
| Copybook | CSUTLDWY.CPY | 日期驗證工作變數定義 (在呼叫程式中使用) |
| Copybook | CSUTLDPY.CPY | 日期驗證程序定義 (在呼叫程式中使用) |
| 系統服務 | Language Environment | IBM LE 執行環境 (CEEDAYS API 支援) |

---

**文件產生日期**: 2025-12-25  
**最後更新日期**: 2025-12-25  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- CSUTLDTC.cbl (主程式)
- CSUTLDWY.cpy (工作變數定義)
- CSUTLDPY.cpy (程序定義)
- COTRN02C.cbl (呼叫範例)
- CORPT00C.cbl (呼叫範例)

---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：3項
- 修正類型：依據驗證模板修正欄位長度定義與業務邏輯分類
- 驗證基準：COTRN01C.cbl 程式碼與 COTRN01.CPY BMS Map 定義
- 主要修正：
  1. 修正BMS Map欄位長度定義 (TDESCI: X(100)→X(60), MNAMEI: X(50)→X(30), MCITYI: X(50)→X(25))
  2. 調整業務邏輯分類 (FR-006, FR-013, FR-019, FR-020, FR-022: 資料轉換→處理邏輯)
  3. 確保所有功能需求與程式碼實際實現一致
---

# 功能規格書（線上交易）

#### 功能編號: F-010
#### 功能名稱: 交易查詢
#### 對應程式: COTRN01C
#### 交易代碼: CT01

---

##### 1. 背景與目的

**功能存在原因**：
- 提供使用者查詢單筆交易詳細資訊的功能，支援交易記錄的檢視與確認

**要解決的問題**：
- 根據交易ID查詢TRANSACT檔案中的完整交易記錄
- 顯示交易的所有相關資訊，包含卡號、金額、商戶資訊等
- 提供清晰的交易資訊展示介面

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入交易ID | 參數驗證 | RECEIVE MAP COTRN1A (段落: RECEIVE-TRNVIEW-SCREEN, 行: 201) |
| FR-002 | 驗證交易ID不可為空白 | 參數驗證 | IF TRNIDINI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 123) |
| FR-003 | 查詢TRANSACT檔案 | 資料存取 | READ DATASET('TRANSACT') RIDFLD(TRAN-ID) (段落: READ-TRANSACT-FILE, 行: 242) |
| FR-004 | 處理交易記錄不存在 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: READ-TRANSACT-FILE, 行: 255) |
| FR-005 | 處理檔案讀取異常 | 錯誤處理 | WHEN OTHER (段落: READ-TRANSACT-FILE, 行: 262) |
| FR-006 | 格式化交易金額顯示 | 處理邏輯 | MOVE TRAN-AMT TO WS-TRAN-AMT (段落: PROCESS-ENTER-KEY, 行: 178) |
| FR-007 | 顯示交易詳細資訊 | 流程控制 | SEND MAP COTRN1A (段落: SEND-TRNVIEW-SCREEN, 行: 192) |
| FR-008 | 處理PF3返回功能 | 流程控制 | WHEN DFHPF3 → XCTL PROGRAM (段落: MAIN-PARA, 行: 95) |
| FR-009 | 處理PF4清除畫面 | 流程控制 | WHEN DFHPF4 → PERFORM CLEAR-CURRENT-SCREEN (段落: MAIN-PARA, 行: 102) |
| FR-010 | 處理PF5返回交易清單 | 流程控制 | WHEN DFHPF5 → XCTL 'COTRN00C' (段落: MAIN-PARA, 行: 104) |
| FR-011 | 處理無效按鍵 | 錯誤處理 | WHEN OTHER → CCDA-MSG-INVALID-KEY (段落: MAIN-PARA, 行: 107) |
| FR-012 | 維持交易狀態 | 流程控制 | RETURN TRANSID('CT01') (段落: MAIN-PARA, 行: 114) |
| FR-013 | 填入標題與時間資訊 | 處理邏輯 | FUNCTION CURRENT-DATE (段落: POPULATE-HEADER-INFO, 行: 218) |
| FR-014 | 初始化所有欄位 | 處理邏輯 | MOVE SPACES TO 各欄位 (段落: INITIALIZE-ALL-FIELDS, 行: 275) |
| FR-015 | 處理COMMAREA資料傳遞 | 處理邏輯 | MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA (段落: MAIN-PARA, 行: 75) |
| FR-016 | 檢查程式重新進入狀態 | 流程控制 | IF NOT CDEMO-PGM-REENTER (段落: MAIN-PARA, 行: 76) |
| FR-017 | 處理預選交易ID自動查詢 | 處理邏輯 | IF CDEMO-CT01-TRN-SELECTED NOT = SPACES (段落: MAIN-PARA, 行: 81) |
| FR-018 | 定義錯誤旗標條件名稱 | 處理邏輯 | 88 ERR-FLG-ON VALUE 'Y' (段落: WS-VARIABLES, 行: 37) |
| FR-019 | 使用LENGTH函數取得記錄長度 | 處理邏輯 | LENGTH OF TRAN-RECORD (段落: READ-TRANSACT-FILE, 行: 245) |
| FR-020 | 使用LENGTH函數取得鍵值長度 | 處理邏輯 | LENGTH OF TRAN-ID (段落: READ-TRANSACT-FILE, 行: 247) |
| FR-021 | 除錯資訊顯示 | 錯誤處理 | DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD (段落: READ-TRANSACT-FILE, 行: 264) |
| FR-022 | 定義金額格式化工作變數 | 處理邏輯 | WS-TRAN-AMT PIC +99999999.99 (段落: WS-VARIABLES, 行: 45) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA, 行: 70)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化程式狀態
   - 處理：轉向登入畫面 XCTL 'COSGN00C'

2. **處理COMMAREA資料傳遞** (段落: MAIN-PARA, 行: 75)
   - 檢查：EIBCALEN > 0
   - 業務邏輯：處理邏輯 - 程式間資料接收
   - 處理：MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA

3. **處理程式重新進入** (段落: MAIN-PARA, 行: 76)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 畫面初始化
   - 處理：設定游標位置、清除畫面、檢查預選交易ID

4. **處理預選交易ID自動查詢** (段落: MAIN-PARA, 行: 81)
   - 檢查：IF CDEMO-CT01-TRN-SELECTED NOT = SPACES AND LOW-VALUES
   - 業務邏輯：處理邏輯 - 自動填入交易ID並執行查詢
   - 處理：MOVE CDEMO-CT01-TRN-SELECTED TO TRNIDINI, PERFORM PROCESS-ENTER-KEY

5. **處理使用者按鍵** (段落: MAIN-PARA, 行: 90)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行交易查詢
   - PF3 鍵：返回前一畫面
   - PF4 鍵：清除當前畫面
   - PF5 鍵：返回交易清單
   - 其他：顯示無效按鍵錯誤

6. **輸入參數驗證** (段落: PROCESS-ENTER-KEY, 行: 138)
   - 業務邏輯：參數驗證 - 交易ID格式檢查
   - 必填檢查：IF TRNIDINI = SPACES OR LOW-VALUES
   - 錯誤處理：顯示 'Tran ID can NOT be empty...'

7. **清除輸出欄位** (段落: PROCESS-ENTER-KEY, 行: 149)
   - 業務邏輯：處理邏輯 - 資料初始化
   - 清除所有顯示欄位：MOVE SPACES TO 各輸出欄位
   - 準備接收新的查詢結果

8. **交易檔案查詢** (段落: READ-TRANSACT-FILE, 行: 242)
   - 業務邏輯：資料存取 - 交易記錄讀取
   - 執行：EXEC CICS READ DATASET('TRANSACT') RIDFLD(TRAN-ID)
   - 使用UPDATE模式、LENGTH參數、KEYLENGTH參數讀取記錄

9. **查詢結果處理** (段落: READ-TRANSACT-FILE, 行: 252)
   - 業務邏輯：錯誤處理 - 查詢結果判斷
   - DFHRESP(NORMAL)：查詢成功，繼續處理
   - DFHRESP(NOTFND)：交易不存在，顯示錯誤訊息
   - OTHER：系統錯誤，顯示無法查詢訊息，執行DISPLAY除錯

10. **交易資料格式化與顯示** (段落: PROCESS-ENTER-KEY, 行: 178)
    - 業務邏輯：資料轉換 - 資料轉換與顯示
    - 金額格式化：MOVE TRAN-AMT TO WS-TRAN-AMT
    - 複製所有交易欄位到畫面輸出區域
    - 執行畫面顯示

11. **標題資訊填入** (段落: POPULATE-HEADER-INFO, 行: 218)
    - 業務邏輯：資料轉換 - 畫面標題處理
    - 取得系統日期時間：FUNCTION CURRENT-DATE
    - 格式化日期時間顯示
    - 設定程式名稱與交易代碼

12. **畫面清除功能** (段落: CLEAR-CURRENT-SCREEN, INITIALIZE-ALL-FIELDS, 行: 275)
    - 業務邏輯：處理邏輯 - 畫面重置
    - 清除所有輸入輸出欄位
    - 重新設定游標位置

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **交易ID驗證**：
  - 必填檢查：`IF TRNIDINI OF COTRN1AI = SPACES OR LOW-VALUES` → 錯誤訊息 'Tran ID can NOT be empty...'
  - 游標設定：`MOVE -1 TO TRNIDINL OF COTRN1AI` 定位到輸入欄位

**核心邏輯** (段落: READ-TRANSACT-FILE)：
- **交易查詢** (段落: READ-TRANSACT-FILE)：
  - 執行：`EXEC CICS READ DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) RIDFLD(TRAN-ID) UPDATE`
  - 檔案不存在：`IF WS-RESP-CD = DFHRESP(NOTFND)` → 錯誤訊息 'Transaction ID NOT found...'
  - 系統錯誤：`WHEN OTHER` → 錯誤訊息 'Unable to lookup Transaction...'

- **資料格式化** (段落: PROCESS-ENTER-KEY)：
  - 金額處理：`MOVE TRAN-AMT TO WS-TRAN-AMT` (PIC +99999999.99 格式)
  - 欄位對應：將TRAN-RECORD各欄位複製到畫面輸出區域

**資料邏輯** (段落: READ-TRANSACT-FILE)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ DATASET('TRANSACT') INTO(TRAN-RECORD) RIDFLD(TRAN-ID)`
  - 存取方式：隨機讀取 (RANDOM READ)
  - 主鍵：交易ID (TRAN-ID, PIC X(16))
  - 讀取模式：UPDATE (支援後續更新操作)

**控制邏輯** (段落: MAIN-PARA)：
- **按鍵處理路徑**：
  - PF3：`XCTL PROGRAM(CDEMO-TO-PROGRAM)` 返回前一程式
  - PF4：`PERFORM CLEAR-CURRENT-SCREEN` 清除畫面
  - PF5：`MOVE 'COTRN00C' TO CDEMO-TO-PROGRAM` 返回交易清單
  - 其他：顯示無效按鍵訊息，停留原畫面

- **程式流程控制** (段落: RETURN-TO-PREV-SCREEN)：
  - `EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)`
  - 傳遞COMMAREA維持程式間資料

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COTRN01C as COTRN01C<br/>交易查詢程式
    participant TRANSACT as TRANSACT<br/>交易檔案
    participant PrevPgm as 前一程式

    alt 首次進入 (EIBCALEN = 0)
        User->>COTRN01C: 程式啟動
        COTRN01C->>PrevPgm: XCTL 'COSGN00C' (轉向登入)
        PrevPgm->>User: 顯示登入畫面
    else 程式重新進入
        User->>COTRN01C: 帶COMMAREA進入
        COTRN01C->>COTRN01C: 處理COMMAREA資料傳遞
        
        alt 非重新進入狀態
            COTRN01C->>COTRN01C: 設定重新進入旗標
            COTRN01C->>COTRN01C: 初始化畫面 (LOW-VALUES)
            COTRN01C->>COTRN01C: 設定游標位置 (-1 TO TRNIDINL)
            
            alt 有預選交易ID
                COTRN01C->>COTRN01C: 自動填入交易ID
                COTRN01C->>COTRN01C: 執行自動查詢 (PROCESS-ENTER-KEY)
            end
            
            COTRN01C->>User: 顯示初始畫面
        else 重新進入狀態
            COTRN01C->>COTRN01C: 接收使用者輸入 (RECEIVE-TRNVIEW-SCREEN)
            
            alt 使用者按ENTER
                User->>COTRN01C: 輸入交易ID
                COTRN01C->>COTRN01C: 驗證交易ID (PROCESS-ENTER-KEY)
                
                alt 交易ID空白
                    COTRN01C->>User: 顯示錯誤訊息 "Tran ID can NOT be empty..."
                else 交易ID有值
                    COTRN01C->>COTRN01C: 清除輸出欄位
                    COTRN01C->>TRANSACT: READ DATASET('TRANSACT') RIDFLD(TRAN-ID) UPDATE
                    
                    alt 交易不存在
                        TRANSACT->>COTRN01C: NOTFND
                        COTRN01C->>User: "Transaction ID NOT found..."
                    else 系統錯誤
                        TRANSACT->>COTRN01C: OTHER ERROR
                        COTRN01C->>COTRN01C: DISPLAY 除錯資訊
                        COTRN01C->>User: "Unable to lookup Transaction..."
                    else 查詢成功
                        TRANSACT->>COTRN01C: 回傳交易記錄
                        COTRN01C->>COTRN01C: 格式化交易金額 (WS-TRAN-AMT)
                        COTRN01C->>COTRN01C: 複製交易資料到畫面欄位
                        COTRN01C->>COTRN01C: 填入標題資訊 (POPULATE-HEADER-INFO)
                        COTRN01C->>COTRN01C: 取得系統日期時間 (FUNCTION CURRENT-DATE)
                        COTRN01C->>User: 顯示完整交易詳細資訊
                    end
                end
            else 使用者按PF3
                User->>COTRN01C: PF3 (返回)
                alt 有前一程式
                    COTRN01C->>PrevPgm: XCTL PROGRAM(CDEMO-FROM-PROGRAM)
                else 無前一程式
                    COTRN01C->>PrevPgm: XCTL 'COMEN01C' (預設選單)
                end
                PrevPgm->>User: 顯示前一畫面
            else 使用者按PF4
                User->>COTRN01C: PF4 (清除)
                COTRN01C->>COTRN01C: CLEAR-CURRENT-SCREEN
                COTRN01C->>COTRN01C: INITIALIZE-ALL-FIELDS
                COTRN01C->>User: 顯示清空畫面
            else 使用者按PF5
                User->>COTRN01C: PF5 (交易清單)
                COTRN01C->>PrevPgm: XCTL 'COTRN00C'
                PrevPgm->>User: 顯示交易清單
            else 無效按鍵
                User->>COTRN01C: 其他按鍵
                COTRN01C->>User: 顯示無效按鍵錯誤訊息
            end
        end
    end
    
    COTRN01C->>COTRN01C: RETURN TRANSID('CT01') COMMAREA
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| TRNIDINI | PIC X(16) | BMS Map | COTRN01.CPY | Y | 查詢用交易ID |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNIDI | PIC X(16) | BMS Map | COTRN01.CPY | 交易ID |
| CARDNUMI | PIC X(16) | BMS Map | COTRN01.CPY | 信用卡號 |
| TTYPCDI | PIC X(2) | BMS Map | COTRN01.CPY | 交易類型代碼 |
| TCATCDI | PIC X(4) | BMS Map | COTRN01.CPY | 交易分類代碼 |
| TRNSRCI | PIC X(10) | BMS Map | COTRN01.CPY | 交易來源 |
| TRNAMTI | PIC X(12) | BMS Map | COTRN01.CPY | 交易金額 |
| TDESCI | PIC X(60) | BMS Map | COTRN01.CPY | 交易描述 |
| TORIGDTI | PIC X(10) | BMS Map | COTRN01.CPY | 原始交易日期時間 |
| TPROCDTI | PIC X(10) | BMS Map | COTRN01.CPY | 處理日期時間 |
| MIDI | PIC X(9) | BMS Map | COTRN01.CPY | 商戶ID |
| MNAMEI | PIC X(30) | BMS Map | COTRN01.CPY | 商戶名稱 |
| MCITYI | PIC X(25) | BMS Map | COTRN01.CPY | 商戶城市 |
| MZIPI | PIC X(10) | BMS Map | COTRN01.CPY | 商戶郵遞區號 |
| ERRMSGO | PIC X(78) | BMS Map | COTRN01.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COTRN01.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COTRN01.CPY | 程式名稱顯示 |
| CURDATEO | PIC X(8) | BMS Map | COTRN01.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COTRN01.CPY | 當前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COTRN01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CT01' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-TRANSACT-FILE | PIC X(8) | 'TRANSACT' | 交易檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| ERR-FLG-ON | 88階層 | VALUE 'Y' | 錯誤旗標開啟條件 |
| ERR-FLG-OFF | 88階層 | VALUE 'N' | 錯誤旗標關閉條件 |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-USR-MODIFIED | PIC X(1) | 'N' | 使用者修改旗標 |
| USR-MODIFIED-YES | 88階層 | VALUE 'Y' | 使用者已修改條件 |
| USR-MODIFIED-NO | 88階層 | VALUE 'N' | 使用者未修改條件 |
| WS-TRAN-AMT | PIC +99999999.99 | - | 格式化交易金額 |
| WS-TRAN-DATE | PIC X(8) | '00/00/00' | 交易日期工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| TRANSACT | TRAN-RECORD | RANDOM READ | 交易記錄檔案 |

**TRANSACT 記錄結構** (來源: CVTRA05Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| TRAN-ID | PIC X(16) | 交易ID (主鍵) |
| TRAN-TYPE-CD | PIC X(2) | 交易類型代碼 |
| TRAN-CAT-CD | PIC 9(4) | 交易分類代碼 |
| TRAN-SOURCE | PIC X(10) | 交易來源 |
| TRAN-DESC | PIC X(100) | 交易描述 |
| TRAN-AMT | PIC S9(9)V99 | 交易金額 |
| TRAN-MERCHANT-ID | PIC 9(9) | 商戶ID |
| TRAN-MERCHANT-NAME | PIC X(50) | 商戶名稱 |
| TRAN-MERCHANT-CITY | PIC X(50) | 商戶城市 |
| TRAN-MERCHANT-ZIP | PIC X(10) | 商戶郵遞區號 |
| TRAN-CARD-NUM | PIC X(16) | 信用卡號 |
| TRAN-ORIG-TS | PIC X(26) | 原始交易時間戳記 |
| TRAN-PROC-TS | PIC X(26) | 處理時間戳記 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 交易ID長度最大16位 | 段落: PROCESS-ENTER-KEY, TRNIDINI PIC X(16) |
| BC-002 | 交易ID不可為空白或LOW-VALUES | 段落: PROCESS-ENTER-KEY |
| BC-003 | 交易金額格式限制 PIC S9(9)V99 | 段落: READ-TRANSACT-FILE, TRAN-AMT |
| BC-004 | 商戶ID限制為9位數字 | 段落: READ-TRANSACT-FILE, TRAN-MERCHANT-ID |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 交易ID空白 | Tran ID can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 交易記錄不存在 | Transaction ID NOT found... | 停留原畫面顯示錯誤訊息 | 段落: READ-TRANSACT-FILE |
| 檔案讀取失敗 | Unable to lookup Transaction... | 停留原畫面顯示錯誤訊息 | 段落: READ-TRANSACT-FILE |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA |
| 程式初始化錯誤 | 轉向登入畫面 | XCTL 'COSGN00C' | 段落: MAIN-PARA |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COTRN01.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CVTRA05Y.CPY | 交易記錄結構定義 (TRANSACT檔案記錄) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF4, PF5 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | TRANSACT | 交易記錄檔案 (READ, 隨機存取, UPDATE模式, LENGTH參數, KEYLENGTH參數) |
| 程式 | COSGN00C | 登入程式 (XCTL 目標程式，初始化時) |
| 程式 | COTRN00C | 交易清單程式 (XCTL 目標程式，PF5功能) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標程式，預設返回) |
| BMS Map | COTRN1A | 交易查詢畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COTRN01C.cbl (主程式)
- COTRN01.CPY (BMS Map)
- CVTRA05Y.cpy (交易檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)

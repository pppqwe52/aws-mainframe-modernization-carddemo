---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：2項錯誤處理修正，1項交易ID產生邏輯補充
- 修正類型：修正錯誤訊息描述、補充資料轉換邏輯說明
- 驗證報告：/3_verify_sa_sd/13-CB00-verification-report.md
- 驗證完整度：95% (2項不一致已修正)
---

# 功能規格書（線上交易）

#### 功能基本資訊
#### 功能編號: F-013
#### 功能名稱: 帳單付款
#### 對應程式: COBIL00C
#### 交易代碼: CB00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供線上帳單付款功能，讓使用者可以全額付清帳戶餘額
- 自動產生付款交易記錄，維護交易歷史軌跡
- 即時更新帳戶餘額，確保資料一致性

**要解決的問題**：
- 處理信用卡帳戶的全額付款作業
- 產生唯一的交易識別碼並記錄交易詳細資訊
- 更新帳戶餘額並維護資料完整性
- 提供付款確認機制避免誤操作

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入帳戶ID | 參數驗證 | RECEIVE MAP COBIL0A (段落: RECEIVE-BILLPAY-SCREEN) |
| FR-002 | 驗證帳戶ID必填 | 參數驗證 | IF ACTIDINI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY) |
| FR-003 | 驗證付款確認欄位格式 | 參數驗證 | EVALUATE CONFIRMI (段落: PROCESS-ENTER-KEY) |
| FR-004 | 查詢帳戶主檔資料 | 資料存取 | READ DATASET(WS-ACCTDAT-FILE) (段落: READ-ACCTDAT-FILE) |
| FR-005 | 檢查帳戶餘額是否大於零 | 處理邏輯 | IF ACCT-CURR-BAL <= ZEROS (段落: PROCESS-ENTER-KEY) |
| FR-006 | 查詢卡片交叉參照檔案 | 資料存取 | READ DATASET(WS-CXACAIX-FILE) (段落: READ-CXACAIX-FILE) |
| FR-007 | 產生新交易ID | 處理邏輯 | STARTBR/READPREV/ENDBR TRANSACT, MOVE TRAN-ID TO WS-TRAN-ID-NUM, ADD 1 TO WS-TRAN-ID-NUM (段落: PROCESS-ENTER-KEY, 行: 210-215) |
| FR-008 | 建立付款交易記錄 | 資料存取 | WRITE DATASET(WS-TRANSACT-FILE) (段落: WRITE-TRANSACT-FILE) |
| FR-009 | 計算新帳戶餘額 | 處理邏輯 | COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT (段落: PROCESS-ENTER-KEY) |
| FR-010 | 更新帳戶餘額 | 資料存取 | REWRITE DATASET(WS-ACCTDAT-FILE) (段落: UPDATE-ACCTDAT-FILE) |
| FR-011 | 取得系統時間戳記 | 處理邏輯 | ASKTIME/FORMATTIME (段落: GET-CURRENT-TIMESTAMP) |
| FR-012 | 顯示付款成功訊息 | 流程控制 | STRING 'Payment successful' (段落: WRITE-TRANSACT-FILE) |
| FR-013 | 處理PF3返回上層選單 | 流程控制 | XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: RETURN-TO-PREV-SCREEN) |
| FR-014 | 處理PF4清除畫面 | 流程控制 | PERFORM CLEAR-CURRENT-SCREEN (段落: MAIN-PARA) |
| FR-015 | 處理檔案讀取錯誤 | 錯誤處理 | EVALUATE WS-RESP-CD (段落: READ-ACCTDAT-FILE) |
| FR-016 | 處理交易重複錯誤 | 錯誤處理 | WHEN DFHRESP(DUPKEY) (段落: WRITE-TRANSACT-FILE) |
| FR-017 | 取得系統當前日期 | 處理邏輯 | FUNCTION CURRENT-DATE (段落: POPULATE-HEADER-INFO, 行: 295) |
| FR-018 | 清除畫面所有欄位 | 流程控制 | PERFORM INITIALIZE-ALL-FIELDS (段落: CLEAR-CURRENT-SCREEN, 行: 458) |
| FR-019 | 初始化輸入欄位為空白 | 處理邏輯 | MOVE SPACES TO ACTIDINI/CURBALI/CONFIRMI (段落: INITIALIZE-ALL-FIELDS, 行: 467-471) |

---

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化或重新進入判斷
   - 首次進入：轉向登入程式 COSGN00C
   - 重新進入：處理 COMMAREA 資料

2. **初始化畫面處理** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 畫面初始化
   - 處理：MOVE LOW-VALUES TO COBIL0AO
   - 設定游標：MOVE -1 TO ACTIDINL
   - 檢查預選交易：IF CDEMO-CB00-TRN-SELECTED NOT = SPACES

3. **使用者按鍵處理** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行付款處理
   - PF3 鍵：返回上層選單
   - PF4 鍵：清除畫面
   - 其他：顯示無效按鍵錯誤

4. **輸入參數驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 帳戶ID必填檢查
   - 帳戶ID必填：IF ACTIDINI = SPACES OR LOW-VALUES
   - 錯誤處理：顯示 'Acct ID can NOT be empty...'

5. **付款確認處理** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 確認欄位格式檢查
   - EVALUATE CONFIRMI OF COBIL0AI
   - 'Y'/'y'：設定 CONF-PAY-YES，執行付款
   - 'N'/'n'：清除畫面，設定錯誤旗標
   - SPACES/LOW-VALUES：執行帳戶查詢
   - 其他：顯示格式錯誤訊息

6. **帳戶資料查詢** (段落: READ-ACCTDAT-FILE)
   - 業務邏輯：資料存取 - 帳戶主檔讀取
   - 執行：EXEC CICS READ DATASET(WS-ACCTDAT-FILE) UPDATE
   - 主鍵：ACCT-ID
   - 錯誤處理：NOTFND → 'Account ID NOT found...'

7. **餘額檢查** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 付款金額驗證
   - 檢查：IF ACCT-CURR-BAL <= ZEROS
   - 錯誤處理：'You have nothing to pay...'

8. **付款交易處理** (段落: PROCESS-ENTER-KEY, 當 CONF-PAY-YES)
   - 業務邏輯：處理邏輯 + 資料存取 - 完整付款流程
   - 查詢卡片交叉參照：READ CXACAIX-FILE
   - 產生交易ID：STARTBR → READPREV → ENDBR TRANSACT
   - 建立交易記錄：初始化 TRAN-RECORD
   - 設定交易資料：類型碼 '02'、分類碼 2、描述 'BILL PAYMENT - ONLINE'
   - 寫入交易檔案：WRITE TRANSACT-FILE
   - 更新帳戶餘額：COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT
   - 更新帳戶檔案：REWRITE ACCTDAT-FILE

9. **時間戳記產生** (段落: GET-CURRENT-TIMESTAMP)
   - 業務邏輯：處理邏輯 - 系統時間取得與格式化
   - 取得絕對時間：EXEC CICS ASKTIME ABSTIME(WS-ABS-TIME)
   - 格式化時間：EXEC CICS FORMATTIME YYYYMMDD DATESEP TIME TIMESEP
   - 組合時間戳記：WS-TIMESTAMP 格式 'YYYY-MM-DD HH:MM:SS.000000'

10. **成功訊息顯示** (段落: WRITE-TRANSACT-FILE)
    - 業務邏輯：流程控制 - 成功回饋處理
    - 清除所有欄位：PERFORM INITIALIZE-ALL-FIELDS
    - 組合成功訊息：STRING 'Payment successful. Your Transaction ID is ' TRAN-ID
    - 設定訊息顏色：MOVE DFHGREEN TO ERRMSGC

11. **清除畫面處理** (段落: CLEAR-CURRENT-SCREEN)
    - 業務邏輯：流程控制 - 畫面重置功能
    - 執行欄位初始化：PERFORM INITIALIZE-ALL-FIELDS
    - 重新顯示畫面：PERFORM SEND-BILLPAY-SCREEN

12. **欄位初始化處理** (段落: INITIALIZE-ALL-FIELDS)
    - 業務邏輯：處理邏輯 - 畫面欄位清空
    - 設定游標位置：MOVE -1 TO ACTIDINL
    - 清空輸入欄位：MOVE SPACES TO ACTIDINI, CURBALI, CONFIRMI
    - 清空訊息區：MOVE SPACES TO WS-MESSAGE

13. **系統日期時間處理** (段落: POPULATE-HEADER-INFO)
    - 業務邏輯：處理邏輯 - 系統資訊取得與格式化
    - 取得系統日期：FUNCTION CURRENT-DATE
    - 格式化日期：WS-CURDATE-MM-DD-YY 格式
    - 格式化時間：WS-CURTIME-HH-MM-SS 格式
    - 設定畫面標題：CCDA-TITLE01, CCDA-TITLE02

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **帳戶ID驗證**：
  - 必填檢查：`IF ACTIDINI OF COBIL0AI = SPACES OR LOW-VALUES` → 錯誤訊息 'Acct ID can NOT be empty...'
  - 游標設定：`MOVE -1 TO ACTIDINL OF COBIL0AI`

- **確認欄位驗證**：
  - 格式檢查：`EVALUATE CONFIRMI OF COBIL0AI`
  - 有效值：'Y', 'y', 'N', 'n', SPACES, LOW-VALUES
  - 無效值：顯示 'Invalid value. Valid values are (Y/N)...'

**核心邏輯** (段落: PROCESS-ENTER-KEY)：
- **餘額檢查** (段落: PROCESS-ENTER-KEY)：
  - 判斷：`IF ACCT-CURR-BAL <= ZEROS`
  - 條件：帳戶ID不為空白且餘額小於等於零
  - 失敗處理：錯誤訊息 'You have nothing to pay...'

- **交易ID產生** (段落: STARTBR-TRANSACT-FILE, READPREV-TRANSACT-FILE)：
  - 設定高值：`MOVE HIGH-VALUES TO TRAN-ID`
  - 開始瀏覽：`EXEC CICS STARTBR DATASET(WS-TRANSACT-FILE)`
  - 讀取最後一筆：`EXEC CICS READPREV`
  - **資料轉換**：`MOVE TRAN-ID TO WS-TRAN-ID-NUM` (字串轉數值)
  - 產生新ID：`ADD 1 TO WS-TRAN-ID-NUM`
  - **回轉字串**：`MOVE WS-TRAN-ID-NUM TO TRAN-ID` (數值轉字串)

- **交易記錄建立** (段落: PROCESS-ENTER-KEY)：
  - 初始化：`INITIALIZE TRAN-RECORD`
  - 交易類型：`MOVE '02' TO TRAN-TYPE-CD`
  - 交易分類：`MOVE 2 TO TRAN-CAT-CD`
  - 交易來源：`MOVE 'POS TERM' TO TRAN-SOURCE`
  - 交易描述：`MOVE 'BILL PAYMENT - ONLINE' TO TRAN-DESC`
  - 交易金額：`MOVE ACCT-CURR-BAL TO TRAN-AMT`
  - 商戶資訊：`MOVE 999999999 TO TRAN-MERCHANT-ID`

- **餘額計算** (段落: PROCESS-ENTER-KEY)：
  - 計算：`COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT`
  - 邏輯：全額付款，餘額歸零

**資料邏輯** (段落: READ-ACCTDAT-FILE, UPDATE-ACCTDAT-FILE, READ-CXACAIX-FILE, WRITE-TRANSACT-FILE)：
- **帳戶檔案讀取**：
  - 命令：`EXEC CICS READ DATASET(WS-ACCTDAT-FILE) UPDATE`
  - 存取方式：隨機讀取並鎖定更新
  - 主鍵：ACCT-ID (PIC 9(11))

- **卡片交叉參照讀取**：
  - 命令：`EXEC CICS READ DATASET(WS-CXACAIX-FILE)`
  - 目的：取得 XREF-CARD-NUM 用於交易記錄
  - 主鍵：XREF-ACCT-ID

- **交易檔案寫入**：
  - 命令：`EXEC CICS WRITE DATASET(WS-TRANSACT-FILE)`
  - 主鍵：TRAN-ID (PIC X(16))
  - 重複檢查：DUPKEY/DUPREC 錯誤處理

- **帳戶檔案更新**：
  - 命令：`EXEC CICS REWRITE DATASET(WS-ACCTDAT-FILE)`
  - 更新欄位：ACCT-CURR-BAL
  - 交易完整性：使用 UPDATE 鎖定機制

**控制邏輯** (段落: RETURN-TO-PREV-SCREEN, SEND-BILLPAY-SCREEN)：
- **成功路徑** (段落: WRITE-TRANSACT-FILE)：
  - 清除欄位：`PERFORM INITIALIZE-ALL-FIELDS`
  - 顯示成功訊息：包含交易ID
  - 停留原畫面：`PERFORM SEND-BILLPAY-SCREEN`
  
- **失敗路徑** (各錯誤處理段落)：
  - 設定錯誤旗標：`MOVE 'Y' TO WS-ERR-FLG`
  - 顯示錯誤訊息：`MOVE error-message TO WS-MESSAGE`
  - 設定游標位置：`MOVE -1 TO field-cursor`
  - 重新顯示畫面：`PERFORM SEND-BILLPAY-SCREEN`

- **返回上層** (段落: RETURN-TO-PREV-SCREEN)：
  - 程式轉向：`EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM)`
  - COMMAREA 傳遞：維護程式間資料
  - 預設程式：COSGN00C (登入程式)

**安全控制** (段落: READ-ACCTDAT-FILE)：
- **資料鎖定**：
  - 使用 UPDATE 選項鎖定帳戶記錄
  - 防止並行更新衝突
  - 確保資料一致性

- **交易完整性**：
  - 先寫交易記錄，後更新帳戶
  - 錯誤時停止處理，不執行後續更新
  - 維護稽核軌跡完整性

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COBIL00C as COBIL00C<br/>帳單付款程式
    participant ACCTDAT as ACCTDAT<br/>帳戶主檔
    participant CXACAIX as CXACAIX<br/>卡片交叉參照
    participant TRANSACT as TRANSACT<br/>交易檔案

    User->>COBIL00C: 輸入帳戶ID
    COBIL00C->>COBIL00C: 驗證帳戶ID必填 (PROCESS-ENTER-KEY)
    
    alt 帳戶ID空白
        COBIL00C->>User: 顯示錯誤訊息
    else 帳戶ID有值
        COBIL00C->>ACCTDAT: READ UPDATE (READ-ACCTDAT-FILE)
        
        alt 帳戶不存在
            ACCTDAT->>COBIL00C: NOTFND
            COBIL00C->>User: Account ID NOT found
        else 帳戶存在
            ACCTDAT->>COBIL00C: 回傳帳戶資料
            COBIL00C->>COBIL00C: 檢查餘額 > 0
            
            alt 餘額 <= 0
                COBIL00C->>User: You have nothing to pay
            else 餘額 > 0
                COBIL00C->>User: 顯示餘額，要求確認
                User->>COBIL00C: 輸入確認 (Y/N)
                
                alt 確認 = N
                    COBIL00C->>User: 清除畫面
                else 確認 = Y
                    COBIL00C->>CXACAIX: READ (READ-CXACAIX-FILE)
                    CXACAIX->>COBIL00C: 回傳卡片資料
                    
                    COBIL00C->>TRANSACT: STARTBR HIGH-VALUES
                    COBIL00C->>TRANSACT: READPREV (取得最大ID)
                    COBIL00C->>TRANSACT: ENDBR
                    COBIL00C->>COBIL00C: 產生新交易ID (+1)
                    
                    COBIL00C->>COBIL00C: 建立交易記錄
                    COBIL00C->>COBIL00C: 取得時間戳記 (GET-CURRENT-TIMESTAMP)
                    
                    COBIL00C->>TRANSACT: WRITE (WRITE-TRANSACT-FILE)
                    
                    alt 交易寫入成功
                        COBIL00C->>COBIL00C: 計算新餘額 (餘額-付款金額)
                        COBIL00C->>ACCTDAT: REWRITE (UPDATE-ACCTDAT-FILE)
                        
                        alt 帳戶更新成功
                            COBIL00C->>User: Payment successful + 交易ID
                        else 帳戶更新失敗
                            COBIL00C->>User: Unable to Update Account
                        end
                    else 交易寫入失敗
                        COBIL00C->>User: 交易錯誤訊息
                    end
                end
            end
        end
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACTIDINI | PIC X(11) | BMS Map | COBIL00.CPY | Y | 帳戶ID |
| CONFIRMI | PIC X(1) | BMS Map | COBIL00.CPY | N | 付款確認 (Y/N) |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COBIL00.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COBIL00.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COBIL00.CPY | 程式名稱顯示 |
| ACTIDINO | PIC X(11) | BMS Map | COBIL00.CPY | 帳戶ID顯示 |
| CURBALO | PIC X(14) | BMS Map | COBIL00.CPY | 目前餘額顯示 |
| CONFIRMO | PIC X(1) | BMS Map | COBIL00.CPY | 確認欄位顯示 |
| TITLE01O | PIC X(40) | BMS Map | COBIL00.CPY | 標題1顯示 |
| TITLE02O | PIC X(40) | BMS Map | COBIL00.CPY | 標題2顯示 |
| CURDATEO | PIC X(8) | BMS Map | COBIL00.CPY | 目前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COBIL00.CPY | 目前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COBIL00C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CB00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-TRANSACT-FILE | PIC X(8) | 'TRANSACT' | 交易檔案名稱 |
| WS-ACCTDAT-FILE | PIC X(8) | 'ACCTDAT ' | 帳戶檔案名稱 |
| WS-CXACAIX-FILE | PIC X(8) | 'CXACAIX ' | 卡片交叉參照檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-CONF-PAY-FLG | PIC X(1) | 'N' | 付款確認旗標 (Y/N) |
| WS-TRAN-AMT | PIC +99999999.99 | - | 交易金額工作區 |
| WS-CURR-BAL | PIC +9999999999.99 | - | 目前餘額工作區 |
| WS-TRAN-ID-NUM | PIC 9(16) | ZEROS | 交易ID數值 |
| WS-ABS-TIME | PIC S9(15) COMP-3 | 0 | 絕對時間 |
| WS-CUR-DATE-X10 | PIC X(10) | SPACES | 格式化日期 |
| WS-CUR-TIME-X08 | PIC X(8) | SPACES | 格式化時間 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| ACCTDAT | ACCOUNT-RECORD | RANDOM READ/UPDATE | 帳戶主檔 |
| CXACAIX | CARD-XREF-RECORD | RANDOM READ | 卡片交叉參照檔案 |
| TRANSACT | TRAN-RECORD | RANDOM WRITE/BROWSE | 交易檔案 |

**ACCOUNT-RECORD 記錄結構** (來源: CVACT01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| ACCT-ID | PIC 9(11) | 帳戶ID (主鍵) |
| ACCT-ACTIVE-STATUS | PIC X(1) | 帳戶狀態 |
| ACCT-CURR-BAL | PIC S9(10)V99 | 目前餘額 |
| ACCT-CREDIT-LIMIT | PIC S9(10)V99 | 信用額度 |
| ACCT-CASH-CREDIT-LIMIT | PIC S9(10)V99 | 現金信用額度 |
| ACCT-OPEN-DATE | PIC X(10) | 開戶日期 |
| ACCT-EXPIRAION-DATE | PIC X(10) | 到期日期 |
| ACCT-REISSUE-DATE | PIC X(10) | 重發日期 |

**CARD-XREF-RECORD 記錄結構** (來源: CVACT03Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| XREF-CARD-NUM | PIC X(16) | 卡片號碼 |
| XREF-CUST-ID | PIC 9(9) | 客戶ID |
| XREF-ACCT-ID | PIC 9(11) | 帳戶ID (主鍵) |

**TRAN-RECORD 記錄結構** (來源: CVTRA05Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| TRAN-ID | PIC X(16) | 交易ID (主鍵) |
| TRAN-TYPE-CD | PIC X(2) | 交易類型碼 ('02') |
| TRAN-CAT-CD | PIC 9(4) | 交易分類碼 (2) |
| TRAN-SOURCE | PIC X(10) | 交易來源 ('POS TERM') |
| TRAN-DESC | PIC X(100) | 交易描述 ('BILL PAYMENT - ONLINE') |
| TRAN-AMT | PIC S9(9)V99 | 交易金額 |
| TRAN-MERCHANT-ID | PIC 9(9) | 商戶ID (999999999) |
| TRAN-MERCHANT-NAME | PIC X(50) | 商戶名稱 ('BILL PAYMENT') |
| TRAN-MERCHANT-CITY | PIC X(50) | 商戶城市 ('N/A') |
| TRAN-MERCHANT-ZIP | PIC X(10) | 商戶郵遞區號 ('N/A') |
| TRAN-CARD-NUM | PIC X(16) | 卡片號碼 |
| TRAN-ORIG-TS | PIC X(26) | 原始時間戳記 |
| TRAN-PROC-TS | PIC X(26) | 處理時間戳記 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳戶ID必須為11位數字 | 段落: PROCESS-ENTER-KEY |
| BC-002 | 帳戶餘額必須大於零才能付款 | 段落: PROCESS-ENTER-KEY, 行: IF ACCT-CURR-BAL <= ZEROS |
| BC-003 | 確認欄位限定值 (Y/y/N/n/SPACES/LOW-VALUES) | 段落: PROCESS-ENTER-KEY, EVALUATE CONFIRMI |
| BC-004 | 交易ID最大值為16位 | 段落: STARTBR-TRANSACT-FILE |
| BC-005 | 付款金額等於帳戶全部餘額 | 段落: PROCESS-ENTER-KEY, MOVE ACCT-CURR-BAL TO TRAN-AMT |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳戶ID空白 | Acct ID can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 帳戶不存在 | Account ID NOT found... | 停留原畫面顯示錯誤訊息 | 段落: READ-ACCTDAT-FILE |
| 帳戶餘額為零 | You have nothing to pay... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 確認欄位格式錯誤 | Invalid value. Valid values are (Y/N)... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 帳戶檔案讀取失敗 | Unable to lookup Account... | 停留原畫面顯示錯誤訊息 | 段落: READ-ACCTDAT-FILE |
| 卡片交叉參照檔案找不到記錄 | Account ID NOT found... | 停留原畫面顯示錯誤訊息 | 段落: READ-CXACAIX-FILE, NOTFND |
| 卡片交叉參照檔案讀取失敗 | Unable to lookup XREF AIX file... | 停留原畫面顯示錯誤訊息 | 段落: READ-CXACAIX-FILE, OTHER |
| 交易檔案查詢失敗 | Unable to lookup Transaction... | 停留原畫面顯示錯誤訊息 | 段落: READPREV-TRANSACT-FILE |
| 交易ID重複 | Tran ID already exist... | 停留原畫面顯示錯誤訊息 | 段落: WRITE-TRANSACT-FILE |
| 交易寫入失敗 | Unable to Add Bill pay Transaction... | 停留原畫面顯示錯誤訊息 | 段落: WRITE-TRANSACT-FILE |
| 帳戶更新失敗 | Unable to Update Account... | 停留原畫面顯示錯誤訊息 | 段落: UPDATE-ACCTDAT-FILE |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COBIL00.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CVACT01Y.CPY | 帳戶記錄結構定義 (ACCOUNT-RECORD) |
| Copybook | CVACT03Y.CPY | 卡片交叉參照記錄結構 (CARD-XREF-RECORD) |
| Copybook | CVTRA05Y.CPY | 交易記錄結構定義 (TRAN-RECORD) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF4 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (DFHGREEN 等常數) |
| 檔案 | ACCTDAT | 帳戶主檔 (READ UPDATE, REWRITE) |
| 檔案 | CXACAIX | 卡片交叉參照檔案 (READ, 隨機存取) |
| 檔案 | TRANSACT | 交易檔案 (WRITE, STARTBR, READPREV, ENDBR) |
| 程式 | COSGN00C | 登入程式 (XCTL 目標程式，預設返回) |
| BMS Map | COBIL0A | 帳單付款畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COBIL00C.cbl (主程式)
- COBIL00.CPY (BMS Map)
- CVACT01Y.CPY (帳戶檔案記錄)
- CVACT03Y.CPY (卡片交叉參照記錄)
- CVTRA05Y.CPY (交易檔案記錄)
- CSDAT01Y.CPY (日期時間處理)
- COCOM01Y.CPY (COMMAREA 定義)

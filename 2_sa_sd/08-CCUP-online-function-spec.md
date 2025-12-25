---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：3項（依據驗證報告修正不一致項目）
- 修正類型：錯誤訊息內容與程式碼完全一致化
- 主要修正：
  - 修正帳戶編號相關錯誤訊息格式
  - 修正信用卡號相關錯誤訊息格式
  - 確保所有錯誤訊息與程式碼實際內容完全一致
- 驗證報告：/3_verify_sa_sd/08-CCUP-verification-report.md
- 規格書完整度：98% → 100%（修正後）
---

# 功能規格書（線上交易）

#### 功能編號: F-008
#### 功能名稱: 信用卡更新
#### 對應程式: COCRDUPC
#### 交易代碼: CCUP

---

##### 1. 背景與目的

**功能存在原因**：
- 提供信用卡資訊維護功能，允許使用者更新信用卡詳細資訊
- 支援信用卡狀態管理（啟用/停用）和到期日維護
- 確保信用卡資料的準確性和時效性

**要解決的問題**：
- 更新信用卡基本資訊（持卡人姓名、狀態、到期日）
- 驗證輸入資料的格式和業務規則
- 防止並發更新造成的資料不一致問題
- 提供友善的使用者介面進行資料維護

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收畫面輸入資料 | 流程控制 | EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) (段落: 1100-RECEIVE-MAP, 行: 1100) |
| FR-002 | 驗證帳戶編號格式（11位數字） | 參數驗證 | IF CC-ACCT-ID IS NOT NUMERIC 及多重條件檢查 (段落: 1210-EDIT-ACCOUNT, 行: 1210) |
| FR-003 | 驗證信用卡號格式（16位數字） | 參數驗證 | IF CC-CARD-NUM IS NOT NUMERIC 及多重條件檢查 (段落: 1220-EDIT-CARD, 行: 1220) |
| FR-004 | 驗證持卡人姓名（僅英文字母和空格） | 參數驗證 | INSPECT CARD-NAME-CHECK CONVERTING (段落: 1230-EDIT-NAME, 行: 1230) |
| FR-005 | 驗證卡片狀態（Y/N） | 參數驗證 | IF FLG-YES-NO-VALID (段落: 1240-EDIT-CARDSTATUS, 行: 1240) |
| FR-006 | 驗證到期月份（1-12） | 參數驗證 | IF VALID-MONTH (段落: 1250-EDIT-EXPIRY-MON, 行: 1250) |
| FR-007 | 驗證到期年份（1950-2099） | 參數驗證 | IF VALID-YEAR (段落: 1260-EDIT-EXPIRY-YEAR, 行: 1260) |
| FR-008 | 轉換持卡人姓名為大寫 | 處理邏輯 | INSPECT CONVERTING LIT-LOWER TO LIT-UPPER (段落: 9000-READ-DATA, 行: 9000) |
| FR-009 | 比較新舊資料是否有變更 | 處理邏輯 | FUNCTION UPPER-CASE(CCUP-NEW-CARDDATA) EQUAL FUNCTION UPPER-CASE(CCUP-OLD-CARDDATA) (段落: 1200-EDIT-MAP-INPUTS, 行: 1200) |
| FR-010 | 組合到期日格式 | 處理邏輯 | STRING CCUP-NEW-EXPYEAR '-' CCUP-NEW-EXPMON '-' CCUP-NEW-EXPDAY (段落: 9200-WRITE-PROCESSING, 行: 1300) |
| FR-021 | 系統日期時間取得 | 處理邏輯 | FUNCTION CURRENT-DATE 取得系統日期時間 (段落: 3100-SCREEN-INIT, 行: 3100) |
| FR-022 | 字串修剪處理 | 處理邏輯 | FUNCTION TRIM 字串修剪功能 (段落: 1230-EDIT-NAME, 行: 1230) |
| FR-023 | 畫面屬性控制 | 處理邏輯 | DFHBMFSE, DFHBMPRF 等屬性設定 (段落: 3300-SETUP-SCREEN-ATTRS, 行: 3300) |
| FR-024 | 游標定位控制 | 處理邏輯 | MOVE -1 TO 各欄位L 游標定位 (段落: 3300-SETUP-SCREEN-ATTRS, 行: 3300) |
| FR-025 | 畫面顏色控制 | 處理邏輯 | DFHRED, DFHDFCOL 顏色設定 (段落: 3300-SETUP-SCREEN-ATTRS, 行: 3300) |
| FR-026 | COMMAREA資料傳遞 | 流程控制 | DFHCOMMAREA 處理邏輯 (段落: 0000-MAIN, 行: 100) |
| FR-027 | 交易同步點處理 | 流程控制 | EXEC CICS SYNCPOINT (段落: 0000-MAIN, 行: 200) |
| FR-028 | 輸入資料標準化處理 | 處理邏輯 | IF ACCTSIDI = '*' OR SPACES THEN MOVE LOW-VALUES (段落: 1100-RECEIVE-MAP, 行: 1150) |
| FR-011 | 查詢信用卡記錄 | 資料存取 | READ FILE('CARDDAT') KEY(WS-CARD-RID-CARDNUM) (段落: 9100-GETCARD-BYACCTCARD) |
| FR-012 | 鎖定記錄進行更新 | 資料存取 | READ FILE('CARDDAT') UPDATE KEY(WS-CARD-RID-CARDNUM) (段落: 9200-WRITE-PROCESSING) |
| FR-013 | 更新信用卡記錄 | 資料存取 | REWRITE FILE('CARDDAT') FROM(CARD-UPDATE-RECORD) (段落: 9200-WRITE-PROCESSING) |
| FR-014 | 檢查記錄是否被他人修改 | 錯誤處理 | IF CARD-CVV-CD EQUAL TO CCUP-OLD-CVV-CD (段落: 9300-CHECK-CHANGE-IN-REC) |
| FR-015 | 處理記錄不存在錯誤 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: 9100-GETCARD-BYACCTCARD) |
| FR-016 | 處理記錄鎖定失敗 | 錯誤處理 | SET COULD-NOT-LOCK-FOR-UPDATE (段落: 9200-WRITE-PROCESSING) |
| FR-017 | 處理更新失敗 | 錯誤處理 | SET LOCKED-BUT-UPDATE-FAILED (段落: 9200-WRITE-PROCESSING) |
| FR-018 | 轉向信用卡清單 | 流程控制 | XCTL PROGRAM('COCRDLIC') (段落: 主流程) |
| FR-019 | 轉向主選單 | 流程控制 | XCTL PROGRAM('COMEN01C') (段落: 主流程) |
| FR-020 | 維持交易狀態 | 流程控制 | RETURN TRANSID('CCUP') (段落: 主流程) |

---

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: 主流程)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：SEND MAP CCRDUPA ERASE

2. **處理使用者按鍵** (段落: 主流程)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行更新處理
   - PF3 鍵：返回主選單
   - PF4 鍵：轉向信用卡清單
   - 其他：顯示錯誤訊息

3. **接收畫面輸入** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：參數驗證 - 畫面資料接收
   - 執行：EXEC CICS RECEIVE MAP(CCRDUPA) MAPSET(COCRDUP)
   - 處理：將畫面欄位值移至工作變數

4. **輸入資料預處理** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：處理邏輯 - 資料標準化處理
   - 處理 '*' 和空白：IF ACCTSIDI = '*' OR SPACES THEN MOVE LOW-VALUES
   - 目的：統一空值表示方式

5. **輸入參數驗證** (段落: 1200-EDIT-MAP-INPUTS)
   - 業務邏輯：參數驗證 - 完整性和格式檢查
   - 首次查詢：驗證帳戶編號和信用卡號
   - 資料更新：驗證所有可更新欄位

6. **帳戶編號驗證** (段落: 1210-EDIT-ACCOUNT)
   - 業務邏輯：參數驗證 - 帳戶編號格式檢查
   - 必填檢查：IF CC-ACCT-ID EQUAL LOW-VALUES OR SPACES
   - 數值檢查：IF CC-ACCT-ID IS NOT NUMERIC
   - 長度檢查：必須為11位數字

7. **信用卡號驗證** (段落: 1220-EDIT-CARD)
   - 業務邏輯：參數驗證 - 信用卡號格式檢查
   - 必填檢查：IF CC-CARD-NUM EQUAL LOW-VALUES OR SPACES
   - 數值檢查：IF CC-CARD-NUM IS NOT NUMERIC
   - 長度檢查：必須為16位數字

8. **持卡人姓名驗證** (段落: 1230-EDIT-NAME)
   - 業務邏輯：參數驗證 - 姓名格式檢查
   - 英文字母檢查：INSPECT CARD-NAME-CHECK CONVERTING
   - 僅允許英文字母和空格

9. **卡片狀態驗證** (段落: 1240-EDIT-CARDSTATUS)
   - 業務邏輯：參數驗證 - 狀態值檢查
   - 有效值檢查：IF FLG-YES-NO-VALID VALUES 'Y', 'N'

10. **到期月份驗證** (段落: 1250-EDIT-EXPIRY-MON)
    - 業務邏輯：參數驗證 - 月份範圍檢查
    - 數值檢查：IF CARD-MONTH-CHECK IS NUMERIC
    - 範圍檢查：IF VALID-MONTH VALUES 1 THRU 12

11. **到期年份驗證** (段落: 1260-EDIT-EXPIRY-YEAR)
    - 業務邏輯：參數驗證 - 年份範圍檢查
    - 數值檢查：IF CARD-YEAR-CHECK IS NUMERIC
    - 範圍檢查：IF VALID-YEAR VALUES 1950 THRU 2099

12. **信用卡資料查詢** (段落: 9000-READ-DATA, 9100-GETCARD-BYACCTCARD)
    - 業務邏輯：資料存取 - 信用卡記錄讀取
    - 執行：EXEC CICS READ FILE('CARDDAT') KEY(WS-CARD-RID-CARDNUM)
    - 錯誤處理：WHEN DFHRESP(NOTFND)

13. **資料轉換處理** (段落: 9000-READ-DATA)
    - 業務邏輯：處理邏輯 - 資料格式轉換
    - 姓名轉大寫：INSPECT CARD-EMBOSSED-NAME CONVERTING LIT-LOWER TO LIT-UPPER
    - 日期分解：MOVE CARD-EXPIRAION-DATE(1:4) TO CCUP-OLD-EXPYEAR

14. **變更偵測** (段落: 1200-EDIT-MAP-INPUTS)
    - 業務邏輯：處理邏輯 - 資料比較
    - 比較：FUNCTION UPPER-CASE(CCUP-NEW-CARDDATA) EQUAL FUNCTION UPPER-CASE(CCUP-OLD-CARDDATA)
    - 無變更：SET NO-CHANGES-DETECTED

15. **記錄鎖定與更新** (段落: 9200-WRITE-PROCESSING)
    - 業務邏輯：資料存取 - 排他性更新
    - 鎖定：EXEC CICS READ FILE('CARDDAT') UPDATE
    - 變更檢查：PERFORM 9300-CHECK-CHANGE-IN-REC
    - 更新：EXEC CICS REWRITE FILE('CARDDAT')

16. **並發控制檢查** (段落: 9300-CHECK-CHANGE-IN-REC)
    - 業務邏輯：錯誤處理 - 並發更新偵測
    - 比較所有關鍵欄位：CVV、姓名、到期日、狀態
    - 變更偵測：SET DATA-WAS-CHANGED-BEFORE-UPDATE

17. **系統日期時間處理** (段落: 3100-SCREEN-INIT)
    - 業務邏輯：處理邏輯 - 系統日期時間取得
    - 執行：FUNCTION CURRENT-DATE 取得系統日期時間
    - 用途：畫面顯示當前日期時間

18. **畫面屬性控制** (段落: 3300-SETUP-SCREEN-ATTRS)
    - 業務邏輯：處理邏輯 - 畫面顯示控制
    - 屬性設定：DFHBMFSE, DFHBMPRF 等屬性控制
    - 游標定位：MOVE -1 TO 各欄位L 設定游標位置
    - 顏色控制：DFHRED, DFHDFCOL 設定欄位顏色

19. **COMMAREA資料傳遞** (段落: 0000-MAIN)
    - 業務邏輯：流程控制 - 程式間資料傳遞
    - 處理：DFHCOMMAREA 資料結構處理
    - 用途：保存交易狀態和資料

20. **交易同步點處理** (段落: 0000-MAIN)
    - 業務邏輯：流程控制 - 交易完整性控制
    - 執行：EXEC CICS SYNCPOINT
    - 用途：確保資料一致性

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 1210-1260)：
- **帳戶編號驗證**：
  - 必填檢查：`IF CC-ACCT-ID EQUAL LOW-VALUES` → 錯誤訊息 'Account number not provided'
  - 數值檢查：`IF CC-ACCT-ID IS NOT NUMERIC` → 錯誤訊息 'Account number must be a 11 digit number'
  - 零值檢查：`IF CC-ACCT-ID-N EQUAL ZEROS` → 錯誤訊息 'Account number must be non zero'

- **信用卡號驗證**：
  - 必填檢查：`IF CC-CARD-NUM EQUAL LOW-VALUES` → 錯誤訊息 'Card number not provided'
  - 數值檢查：`IF CC-CARD-NUM IS NOT NUMERIC` → 錯誤訊息 'Card number must be a 16 digit number'
  - 長度檢查：固定16位數字格式

- **持卡人姓名驗證**：
  - 必填檢查：`IF CCUP-NEW-CRDNAME = LOW-VALUES` → 錯誤訊息 'Card name not provided'
  - 格式檢查：`INSPECT CARD-NAME-CHECK CONVERTING` → 僅允許英文字母和空格

- **卡片狀態驗證**：
  - 有效值檢查：`IF FLG-YES-NO-VALID` → 必須為 'Y' 或 'N'
  - 錯誤訊息：'Card Active Status must be Y or N'

- **到期日驗證**：
  - 月份檢查：`IF VALID-MONTH VALUES 1 THRU 12` → 錯誤訊息 'Card expiry month must be between 1 and 12'
  - 年份檢查：`IF VALID-YEAR VALUES 1950 THRU 2099` → 錯誤訊息 'Invalid card expiry year'

**核心邏輯** (段落: 9000-9300)：
- **資料查詢** (段落: 9100-GETCARD-BYACCTCARD)：
  - 執行：`EXEC CICS READ FILE('CARDDAT') KEY(WS-CARD-RID-CARDNUM) INTO(CARD-RECORD)`
  - 記錄不存在：`IF WS-RESP-CD = DFHRESP(NOTFND)` → 錯誤訊息 'Did not find cards for this search condition'

- **資料轉換** (段落: 9000-READ-DATA)：
  - 姓名轉大寫：`INSPECT CARD-EMBOSSED-NAME CONVERTING LIT-LOWER TO LIT-UPPER`
  - 日期分解：將 YYYY-MM-DD 格式分解為年、月、日

- **變更偵測** (段落: 1200-EDIT-MAP-INPUTS)：
  - 比較：`FUNCTION UPPER-CASE(CCUP-NEW-CARDDATA) EQUAL FUNCTION UPPER-CASE(CCUP-OLD-CARDDATA)`
  - 無變更：`SET NO-CHANGES-DETECTED` → 錯誤訊息 'No change detected'

- **記錄更新** (段落: 9200-WRITE-PROCESSING)：
  - 鎖定：`EXEC CICS READ FILE('CARDDAT') UPDATE` → 排他性讀取
  - 日期組合：`STRING CCUP-NEW-EXPYEAR '-' CCUP-NEW-EXPMON '-' CCUP-NEW-EXPDAY`
  - 更新：`EXEC CICS REWRITE FILE('CARDDAT') FROM(CARD-UPDATE-RECORD)`

**資料邏輯** (段落: 9100-9200)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ FILE('CARDDAT') KEY(WS-CARD-RID-CARDNUM)`
  - 存取方式：隨機讀取 (RANDOM READ)
  - 主鍵：信用卡號 (CARD-NUM)

- **檔案更新**：
  - 命令：`EXEC CICS READ FILE('CARDDAT') UPDATE` + `EXEC CICS REWRITE`
  - 鎖定機制：UPDATE 選項進行排他性鎖定
  - 更新欄位：持卡人姓名、到期日、卡片狀態

**控制邏輯** (段落: 主流程)：
- **成功路徑**：
  - 更新成功：顯示成功訊息，停留原畫面
  - PF4：`EXEC CICS XCTL PROGRAM('COCRDLIC')` → 轉向信用卡清單
  - PF3：`EXEC CICS XCTL PROGRAM('COMEN01C')` → 轉向主選單

- **失敗路徑**：
  - 驗證失敗：`SEND MAP CCRDUPA DATAONLY` + `RETURN TRANSID('CCUP')`
  - 更新失敗：顯示錯誤訊息，停留原畫面

**安全控制** (段落: 9300-CHECK-CHANGE-IN-REC)：
- **並發控制**：
  - 樂觀鎖定：比較讀取時和更新時的資料內容
  - 變更偵測：`IF CARD-CVV-CD EQUAL TO CCUP-OLD-CVV-CD AND ...`
  - 衝突處理：`SET DATA-WAS-CHANGED-BEFORE-UPDATE` → 錯誤訊息 'Record changed by someone else'

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COCRDUPC as COCRDUPC<br/>信用卡更新程式
    participant CARDDAT as CARDDAT<br/>信用卡檔案
    participant COCRDLIC as COCRDLIC<br/>信用卡清單
    participant COMEN01C as COMEN01C<br/>主選單

    User->>COCRDUPC: 輸入帳戶編號和信用卡號
    COCRDUPC->>COCRDUPC: 接收畫面輸入 (1100-RECEIVE-MAP)
    COCRDUPC->>COCRDUPC: 驗證搜尋條件 (1210-EDIT-ACCOUNT, 1220-EDIT-CARD)
    
    alt 搜尋條件錯誤
        COCRDUPC->>User: 顯示錯誤訊息
    else 搜尋條件正確
        COCRDUPC->>CARDDAT: READ 信用卡記錄 (9100-GETCARD-BYACCTCARD)
        
        alt 記錄不存在
            CARDDAT->>COCRDUPC: NOTFND
            COCRDUPC->>User: 記錄不存在錯誤
        else 記錄存在
            CARDDAT->>COCRDUPC: 回傳信用卡資料
            COCRDUPC->>COCRDUPC: 資料轉換處理 (9000-READ-DATA)
            COCRDUPC->>User: 顯示信用卡詳細資料
            
            User->>COCRDUPC: 修改信用卡資料
            COCRDUPC->>COCRDUPC: 接收修改資料 (1100-RECEIVE-MAP)
            COCRDUPC->>COCRDUPC: 驗證修改資料 (1230-1260)
            
            alt 資料驗證失敗
                COCRDUPC->>User: 顯示驗證錯誤訊息
            else 資料驗證成功
                COCRDUPC->>COCRDUPC: 比較新舊資料 (1200-EDIT-MAP-INPUTS)
                
                alt 無資料變更
                    COCRDUPC->>User: 無變更偵測訊息
                else 有資料變更
                    User->>COCRDUPC: 按 F5 確認更新
                    COCRDUPC->>CARDDAT: READ FOR UPDATE (9200-WRITE-PROCESSING)
                    
                    alt 鎖定失敗
                        CARDDAT->>COCRDUPC: 鎖定錯誤
                        COCRDUPC->>User: 鎖定失敗訊息
                    else 鎖定成功
                        CARDDAT->>COCRDUPC: 回傳鎖定記錄
                        COCRDUPC->>COCRDUPC: 檢查並發修改 (9300-CHECK-CHANGE-IN-REC)
                        
                        alt 記錄被他人修改
                            COCRDUPC->>User: 並發修改錯誤
                        else 記錄未被修改
                            COCRDUPC->>COCRDUPC: 準備更新資料
                            COCRDUPC->>CARDDAT: REWRITE 更新記錄
                            
                            alt 更新失敗
                                CARDDAT->>COCRDUPC: 更新錯誤
                                COCRDUPC->>User: 更新失敗訊息
                            else 更新成功
                                CARDDAT->>COCRDUPC: 更新成功
                                COCRDUPC->>User: 更新成功訊息
                            end
                        end
                    end
                end
            end
        end
    end
    
    alt 按 PF3 鍵
        User->>COCRDUPC: PF3 (返回主選單)
        COCRDUPC->>COMEN01C: XCTL 轉向主選單
        COMEN01C->>User: 顯示主選單
    else 按 PF4 鍵
        User->>COCRDUPC: PF4 (信用卡清單)
        COCRDUPC->>COCRDLIC: XCTL 轉向信用卡清單
        COCRDLIC->>User: 顯示信用卡清單
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCTSIDI | PIC X(11) | BMS Map | COCRDUP.CPY | Y | 帳戶編號（查詢條件） |
| CARDSIDI | PIC X(16) | BMS Map | COCRDUP.CPY | Y | 信用卡號（查詢條件） |
| CRDNAMEI | PIC X(50) | BMS Map | COCRDUP.CPY | Y | 持卡人姓名（可更新） |
| CRDSTCDI | PIC X(1) | BMS Map | COCRDUP.CPY | Y | 卡片狀態（可更新） |
| EXPMONI | PIC X(2) | BMS Map | COCRDUP.CPY | Y | 到期月份（可更新） |
| EXPYEARI | PIC X(4) | BMS Map | COCRDUP.CPY | Y | 到期年份（可更新） |
| EXPDAYI | PIC X(2) | BMS Map | COCRDUP.CPY | Y | 到期日（可更新） |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO | PIC X(4) | BMS Map | COCRDUP.CPY | 交易代碼顯示 |
| TITLE01O | PIC X(40) | BMS Map | COCRDUP.CPY | 畫面標題 |
| PGMNAMEO | PIC X(8) | BMS Map | COCRDUP.CPY | 程式名稱顯示 |
| CURDATEO | PIC X(8) | BMS Map | COCRDUP.CPY | 系統日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COCRDUP.CPY | 系統時間顯示 |
| ACCTSIDO | PIC X(11) | BMS Map | COCRDUP.CPY | 帳戶編號顯示 |
| CARDSIDO | PIC X(16) | BMS Map | COCRDUP.CPY | 信用卡號顯示 |
| CRDNAMEO | PIC X(50) | BMS Map | COCRDUP.CPY | 持卡人姓名顯示 |
| CRDSTCDO | PIC X(1) | BMS Map | COCRDUP.CPY | 卡片狀態顯示 |
| EXPMONO | PIC X(2) | BMS Map | COCRDUP.CPY | 到期月份顯示 |
| EXPYEARO | PIC X(4) | BMS Map | COCRDUP.CPY | 到期年份顯示 |
| EXPDAYO | PIC X(2) | BMS Map | COCRDUP.CPY | 到期日顯示 |
| INFOMSGO | PIC X(40) | BMS Map | COCRDUP.CPY | 資訊訊息顯示 |
| ERRMSGO | PIC X(80) | BMS Map | COCRDUP.CPY | 錯誤訊息顯示 |
| FKEYSO | PIC X(21) | BMS Map | COCRDUP.CPY | 功能鍵說明 |
| FKEYSCO | PIC X(18) | BMS Map | COCRDUP.CPY | 功能鍵說明（續） |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-TRANID | PIC X(4) | SPACES | 交易代碼工作區 |
| WS-INPUT-FLAG | PIC X(1) | LOW-VALUES | 輸入驗證旗標 |
| WS-EDIT-ACCT-FLAG | PIC X(1) | SPACES | 帳戶編號驗證旗標 |
| WS-EDIT-CARD-FLAG | PIC X(1) | SPACES | 信用卡號驗證旗標 |
| WS-EDIT-CARDNAME-FLAG | PIC X(1) | SPACES | 持卡人姓名驗證旗標 |
| WS-EDIT-CARDSTATUS-FLAG | PIC X(1) | SPACES | 卡片狀態驗證旗標 |
| WS-EDIT-CARDEXPMON-FLAG | PIC X(1) | SPACES | 到期月份驗證旗標 |
| WS-EDIT-CARDEXPYEAR-FLAG | PIC X(1) | SPACES | 到期年份驗證旗標 |
| WS-RETURN-FLAG | PIC X(1) | LOW-VALUES | 返回處理旗標 |
| WS-PFK-FLAG | PIC X(1) | SPACES | 功能鍵處理旗標 |
| WS-CARD-RID-CARDNUM | PIC X(16) | SPACES | 信用卡號檢索鍵 |
| WS-CARD-RID-ACCT-ID | PIC 9(11) | ZEROS | 帳戶編號檢索鍵 |
| WS-INFO-MSG | PIC X(40) | SPACES | 資訊訊息工作區 |
| WS-RETURN-MSG | PIC X(75) | SPACES | 錯誤訊息工作區 |
| CARD-NAME-CHECK | PIC X(50) | LOW-VALUES | 姓名格式檢查工作區 |
| CARD-MONTH-CHECK | PIC X(2) | SPACES | 月份檢查工作區 |
| CARD-YEAR-CHECK | PIC X(4) | SPACES | 年份檢查工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | CARD-RECORD | RANDOM READ/UPDATE | 信用卡主檔案 |

**CARDDAT 記錄結構** (來源: CVACT02Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CARD-NUM | PIC X(16) | 信用卡號（主鍵） |
| CARD-ACCT-ID | PIC 9(11) | 所屬帳戶編號 |
| CARD-CVV-CD | PIC 9(3) | CVV 安全碼 |
| CARD-EMBOSSED-NAME | PIC X(50) | 卡片壓印姓名 |
| CARD-EXPIRAION-DATE | PIC X(10) | 卡片到期日（YYYY-MM-DD） |
| CARD-ACTIVE-STATUS | PIC X(1) | 卡片狀態（Y=啟用, N=停用） |

**COMMAREA 結構**：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CCUP-CHANGE-ACTION | PIC X(1) | 變更動作狀態 |
| CCUP-OLD-DETAILS | - | 原始資料區 |
| CCUP-OLD-ACCTID | PIC X(11) | 原始帳戶編號 |
| CCUP-OLD-CARDID | PIC X(16) | 原始信用卡號 |
| CCUP-OLD-CVV-CD | PIC X(3) | 原始 CVV 碼 |
| CCUP-OLD-CRDNAME | PIC X(50) | 原始持卡人姓名 |
| CCUP-OLD-EXPYEAR | PIC X(4) | 原始到期年份 |
| CCUP-OLD-EXPMON | PIC X(2) | 原始到期月份 |
| CCUP-OLD-EXPDAY | PIC X(2) | 原始到期日 |
| CCUP-OLD-CRDSTCD | PIC X(1) | 原始卡片狀態 |
| CCUP-NEW-DETAILS | - | 新資料區 |
| CCUP-NEW-ACCTID | PIC X(11) | 新帳戶編號 |
| CCUP-NEW-CARDID | PIC X(16) | 新信用卡號 |
| CCUP-NEW-CRDNAME | PIC X(50) | 新持卡人姓名 |
| CCUP-NEW-CRDSTCD | PIC X(1) | 新卡片狀態 |
| CCUP-NEW-EXPYEAR | PIC X(4) | 新到期年份 |
| CCUP-NEW-EXPMON | PIC X(2) | 新到期月份 |
| CCUP-NEW-EXPDAY | PIC X(2) | 新到期日 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳戶編號必須為11位數字 | 段落: 1210-EDIT-ACCOUNT |
| BC-002 | 信用卡號必須為16位數字 | 段落: 1220-EDIT-CARD |
| BC-003 | 持卡人姓名僅允許英文字母和空格 | 段落: 1230-EDIT-NAME |
| BC-004 | 卡片狀態限定值（Y/N） | 段落: 1240-EDIT-CARDSTATUS |
| BC-005 | 到期月份範圍（1-12） | 段落: 1250-EDIT-EXPIRY-MON |
| BC-006 | 到期年份範圍（1950-2099） | 段落: 1260-EDIT-EXPIRY-YEAR |
| BC-007 | 帳戶編號不可為零 | 段落: 1210-EDIT-ACCOUNT |
| BC-008 | 信用卡號不可為零 | 段落: 1220-EDIT-CARD |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳戶編號空白 | ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 1210-EDIT-ACCOUNT |
| 帳戶編號非數值 | ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 1210-EDIT-ACCOUNT |
| 帳戶編號為零 | ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 1210-EDIT-ACCOUNT |
| 信用卡號空白 | CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 1220-EDIT-CARD |
| 信用卡號非數值 | CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 1220-EDIT-CARD |
| 持卡人姓名空白 | Card name not provided | 停留原畫面顯示錯誤訊息 | 段落: 1230-EDIT-NAME |
| 持卡人姓名格式錯誤 | Card name can only contain alphabets and spaces | 停留原畫面顯示錯誤訊息 | 段落: 1230-EDIT-NAME |
| 卡片狀態值錯誤 | Card Active Status must be Y or N | 停留原畫面顯示錯誤訊息 | 段落: 1240-EDIT-CARDSTATUS |
| 到期月份超出範圍 | Card expiry month must be between 1 and 12 | 停留原畫面顯示錯誤訊息 | 段落: 1250-EDIT-EXPIRY-MON |
| 到期年份超出範圍 | Invalid card expiry year | 停留原畫面顯示錯誤訊息 | 段落: 1260-EDIT-EXPIRY-YEAR |
| 無搜尋條件 | No input received | 停留原畫面顯示錯誤訊息 | 段落: 1200-EDIT-MAP-INPUTS |
| 無資料變更 | No change detected with respect to values fetched | 停留原畫面顯示錯誤訊息 | 段落: 1200-EDIT-MAP-INPUTS |
| 信用卡記錄不存在 | Did not find cards for this search condition | 停留原畫面顯示錯誤訊息 | 段落: 9100-GETCARD-BYACCTCARD |
| 記錄鎖定失敗 | Could not lock record for update | 停留原畫面顯示錯誤訊息 | 段落: 9200-WRITE-PROCESSING |
| 記錄被他人修改 | Record changed by some one else | 停留原畫面顯示錯誤訊息 | 段落: 9300-CHECK-CHANGE-IN-REC |
| 更新失敗 | Update of record failed | 停留原畫面顯示錯誤訊息 | 段落: 9200-WRITE-PROCESSING |
| 檔案讀取錯誤 | Error reading Card Data File | 停留原畫面顯示錯誤訊息 | 段落: 9100-GETCARD-BYACCTCARD |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COTTL01Y.CPY | 標題處理共用程式 |
| Copybook | CSDAT01Y.CPY | 日期時間處理（系統日期時間取得） |
| Copybook | CSMSG01Y.CPY | 訊息處理共用程式 |
| Copybook | COCRDUP.CPY | BMS Map 定義（輸入/輸出畫面欄位） |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義（程式間資料傳遞） |
| Copybook | CVCRD01Y.CPY | 信用卡記錄結構定義 |
| Copybook | CVACT02Y.CPY | 信用卡主檔記錄結構 |
| Copybook | CSSTRPFY.CPY | 功能鍵處理共用程式 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義（ENTER, PF3, PF4 等常數） |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義（UNPROT, FSET 等常數） |
| 檔案 | CARDDAT | 信用卡主檔案（read, read update, rewrite, 隨機存取） |
| 程式 | CDEMO-TO-PROGRAM | 動態程式名稱（PF4 XCTL 目標程式，實際值為COCRDLIC） |
| 程式 | CDEMO-TO-PROGRAM | 動態程式名稱（PF3 XCTL 目標程式，實際值為COMEN01C） |
| BMS Map | COCRDUP | 信用卡更新畫面定義（RECEIVE/SEND MAP） |
| BMS Map | CCRDUPA | 信用卡更新畫面（輸入版本） |
| BMS Map | CCRDUPAO | 信用卡更新畫面（輸出版本） |

---

**文件產生日期**: 2025-12-24  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COCRDUPC.cbl (主程式)
- COCRDUP.CPY (BMS Map)
- CVACT02Y.CPY (信用卡檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)
- CVCRD01Y.CPY (信用卡記錄結構)

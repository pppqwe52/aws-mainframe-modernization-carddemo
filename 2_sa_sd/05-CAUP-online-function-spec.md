---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：8項
  - 遺漏補充：8項
  - 幻覺刪除：0項
  - 不一致更新：0項
- 驗證報告：/3_verify_sa_sd/05-CAUP-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-005
#### 功能名稱: 帳戶更新
#### 對應程式: COACTUPC
#### 交易代碼: CAUP

---

##### 1. 背景與目的

**功能存在原因**：
- 提供帳戶資訊維護功能，允許授權使用者更新帳戶和客戶相關資料
- 支援帳戶狀態、信用額度、餘額等關鍵帳戶資訊的即時更新
- 整合帳戶主檔和客戶主檔的資料維護作業

**要解決的問題**：
- 統一管理帳戶基本資料和客戶個人資料的更新作業
- 確保資料更新的完整性和一致性
- 提供友善的使用者介面進行複雜的資料維護作業
- 支援多欄位同時更新並進行完整的資料驗證

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接受帳戶編號輸入進行查詢 | 參數驗證 | RECEIVE MAP COACTUP (段落: 1100-RECEIVE-MAP) |
| FR-002 | 驗證帳戶編號格式（11位數字） | 參數驗證 | IF CC-ACCT-ID IS NOT NUMERIC (段落: 1210-EDIT-ACCOUNT) |
| FR-003 | 查詢帳戶交叉參照檔案 | 資料存取 | READ DATASET(CXACAIX) (段落: 9200-GETCARDXREF-BYACCT) |
| FR-004 | 讀取帳戶主檔資料 | 資料存取 | READ DATASET(ACCTDAT) (段落: 9300-GETACCTDATA-BYACCT) |
| FR-005 | 讀取客戶主檔資料 | 資料存取 | READ DATASET(CUSTDAT) (段落: 9400-GETCUSTDATA-BYCUST) |
| FR-006 | 顯示帳戶和客戶資料供編輯 | 流程控制 | SEND MAP COACTUP (段落: 3400-SEND-SCREEN) |
| FR-007 | 驗證帳戶狀態（Y/N） | 參數驗證 | IF FLG-ACCT-STATUS-ISVALID (段落: 1220-EDIT-YESNO) |
| FR-008 | 驗證信用額度格式 | 參數驗證 | FUNCTION TEST-NUMVAL-C (段落: 1250-EDIT-SIGNED-9V2) |
| FR-008A | 轉換信用額度數值 | 處理邏輯 | FUNCTION NUMVAL-C(ACRDLIMI) TO ACUP-NEW-CREDIT-LIMIT-N (段落: 1100-RECEIVE-MAP) |
| FR-009 | 驗證現金信用額度格式 | 參數驗證 | FUNCTION TEST-NUMVAL-C (段落: 1250-EDIT-SIGNED-9V2) |
| FR-009A | 轉換現金信用額度數值 | 處理邏輯 | FUNCTION NUMVAL-C(ACSHLIMI) TO ACUP-NEW-CASH-CREDIT-LIMIT-N (段落: 1100-RECEIVE-MAP) |
| FR-010 | 驗證當前餘額格式 | 參數驗證 | FUNCTION TEST-NUMVAL-C (段落: 1250-EDIT-SIGNED-9V2) |
| FR-010A | 轉換當前餘額數值 | 處理邏輯 | FUNCTION NUMVAL-C(ACURBALI) TO ACUP-NEW-CURR-BAL-N (段落: 1100-RECEIVE-MAP) |
| FR-011 | 驗證當期信用金額格式 | 參數驗證 | FUNCTION TEST-NUMVAL-C (段落: 1250-EDIT-SIGNED-9V2) |
| FR-011A | 轉換當期信用金額數值 | 處理邏輯 | FUNCTION NUMVAL-C(ACRCYCRI) TO ACUP-NEW-CURR-CYC-CREDIT-N (段落: 1100-RECEIVE-MAP) |
| FR-012 | 驗證當期借記金額格式 | 參數驗證 | FUNCTION TEST-NUMVAL-C (段落: 1250-EDIT-SIGNED-9V2) |
| FR-012A | 轉換當期借記金額數值 | 處理邏輯 | FUNCTION NUMVAL-C(ACRCYDBI) TO ACUP-NEW-CURR-CYC-DEBIT-N (段落: 1100-RECEIVE-MAP) |
| FR-013 | 驗證開戶日期格式 | 參數驗證 | PERFORM EDIT-DATE-CCYYMMDD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-014 | 驗證到期日期格式 | 參數驗證 | PERFORM EDIT-DATE-CCYYMMDD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-015 | 驗證重發日期格式 | 參數驗證 | PERFORM EDIT-DATE-CCYYMMDD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-016 | 驗證社會安全號碼格式 | 參數驗證 | PERFORM 1265-EDIT-US-SSN (段落: 1200-EDIT-MAP-INPUTS) |
| FR-017 | 驗證出生日期格式和合理性 | 參數驗證 | PERFORM EDIT-DATE-OF-BIRTH (段落: 1200-EDIT-MAP-INPUTS) |
| FR-018 | 驗證FICO信用評分範圍（300-850） | 參數驗證 | IF FICO-RANGE-IS-VALID (段落: 1275-EDIT-FICO-SCORE) |
| FR-019 | 驗證姓名欄位（僅英文字母） | 參數驗證 | PERFORM 1225-EDIT-ALPHA-REQD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-019A | 轉換姓名為大寫比較 | 處理邏輯 | FUNCTION UPPER-CASE(CUST-FIRST-NAME) (段落: 1205-COMPARE-OLD-NEW) |
| FR-020 | 驗證地址欄位必填 | 參數驗證 | PERFORM 1215-EDIT-MANDATORY (段落: 1200-EDIT-MAP-INPUTS) |
| FR-021 | 驗證州別代碼 | 參數驗證 | PERFORM 1270-EDIT-US-STATE-CD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-022 | 驗證郵遞區號格式 | 參數驗證 | PERFORM 1245-EDIT-NUM-REQD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-023 | 驗證州別與郵遞區號組合 | 參數驗證 | PERFORM 1280-EDIT-US-STATE-ZIP-CD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-024 | 驗證美國電話號碼格式 | 參數驗證 | PERFORM 1260-EDIT-US-PHONE-NUM (段落: 1200-EDIT-MAP-INPUTS) |
| FR-025 | 驗證EFT帳戶編號格式 | 參數驗證 | PERFORM 1245-EDIT-NUM-REQD (段落: 1200-EDIT-MAP-INPUTS) |
| FR-026 | 驗證主要持卡人標示（Y/N） | 參數驗證 | PERFORM 1220-EDIT-YESNO (段落: 1200-EDIT-MAP-INPUTS) |
| FR-027 | 比較新舊資料偵測變更 | 處理邏輯 | PERFORM 1205-COMPARE-OLD-NEW (段落: 1200-EDIT-MAP-INPUTS) |
| FR-027A | 轉換資料為大寫進行比較 | 處理邏輯 | FUNCTION UPPER-CASE(FUNCTION TRIM()) (段落: 1205-COMPARE-OLD-NEW) |
| FR-028 | 鎖定帳戶記錄進行更新 | 資料存取 | READ FILE(ACCTDAT) UPDATE (段落: 9600-WRITE-PROCESSING) |
| FR-029 | 鎖定客戶記錄進行更新 | 資料存取 | READ FILE(CUSTDAT) UPDATE (段落: 9600-WRITE-PROCESSING) |
| FR-030 | 檢查記錄是否被他人異動 | 處理邏輯 | PERFORM 9700-CHECK-CHANGE-IN-REC (段落: 9600-WRITE-PROCESSING) |
| FR-031 | 更新帳戶主檔記錄 | 資料存取 | REWRITE FILE(ACCTDAT) (段落: 9600-WRITE-PROCESSING) |
| FR-032 | 更新客戶主檔記錄 | 資料存取 | REWRITE FILE(CUSTDAT) (段落: 9600-WRITE-PROCESSING) |
| FR-033 | 處理PF03退出功能 | 流程控制 | WHEN CCARD-AID-PFK03 (段落: 0000-MAIN) |
| FR-034 | 處理PF05確認儲存功能 | 流程控制 | WHEN CCARD-AID-PFK05 (段落: 0000-MAIN) |
| FR-035 | 處理PF12取消變更功能 | 流程控制 | WHEN CCARD-AID-PFK12 (段落: 2000-DECIDE-ACTION) |
| FR-036 | 轉向呼叫程式或主選單 | 流程控制 | EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: 0000-MAIN) |
| FR-037 | 維持交易狀態 | 流程控制 | EXEC CICS RETURN TRANSID(CAUP) (段落: COMMON-RETURN) |
| FR-038 | 處理檔案讀取錯誤 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: 9200-GETCARDXREF-BYACCT) |
| FR-039 | 處理記錄鎖定失敗 | 錯誤處理 | IF WS-RESP-CD NOT = DFHRESP(NORMAL) (段落: 9600-WRITE-PROCESSING) |
| FR-040 | 處理更新失敗回復 | 錯誤處理 | EXEC CICS SYNCPOINT ROLLBACK (段落: 9600-WRITE-PROCESSING) |
| FR-041 | 組合日期字串 | 處理邏輯 | STRING ACUP-NEW-OPEN-YEAR '-' ACUP-NEW-OPEN-MON '-' ACUP-NEW-OPEN-DAY (段落: 9600-WRITE-PROCESSING) |
| FR-042 | 組合電話號碼字串 | 處理邏輯 | STRING '(' ACUP-NEW-CUST-PHONE-NUM-1A ')' ACUP-NEW-CUST-PHONE-NUM-1B '-' ACUP-NEW-CUST-PHONE-NUM-1C (段落: 9600-WRITE-PROCESSING) |
| FR-043 | 設定畫面欄位保護屬性 | 流程控制 | MOVE DFHBMPRF TO xxxA (段落: 3300-SETUP-SCREEN-ATTRS) |
| FR-044 | 設定畫面欄位解除保護屬性 | 流程控制 | MOVE DFHBMUNP TO xxxA (段落: 3300-SETUP-SCREEN-ATTRS) |
| FR-045 | 設定錯誤欄位游標定位 | 流程控制 | MOVE -1 TO xxxL (段落: 3300-SETUP-SCREEN-ATTRS) |
| FR-046 | 設定畫面欄位修改標記 | 流程控制 | MOVE DFHBMFSE TO xxxA (段落: 3300-SETUP-SCREEN-ATTRS) |
| FR-047 | 檢查記錄併發異動 | 處理邏輯 | 比較鎖定時記錄與原始記錄內容 (段落: 9700-CHECK-CHANGE-IN-REC) |
| FR-048 | 處理交易回滾 | 錯誤處理 | EXEC CICS SYNCPOINT ROLLBACK 確保資料一致性 (段落: 9600-WRITE-PROCESSING) |

---

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷程式進入狀態** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN = 0 OR CDEMO-FROM-PROGRAM = LIT-MENUPGM
   - 業務邏輯：流程控制 - 初始化程式狀態
   - 處理：INITIALIZE CARDDEMO-COMMAREA, WS-THIS-PROGCOMMAREA

2. **處理使用者按鍵** (段落: 0000-MAIN)
   - 檢查：EVALUATE TRUE (CCARD-AID-ENTER, CCARD-AID-PFK03, CCARD-AID-PFK05, CCARD-AID-PFK12)
   - 業務邏輯：流程控制 - 使用者操作分派
   - PF03：退出程式轉向呼叫程式
   - ENTER：處理輸入資料
   - PF05：確認儲存變更
   - PF12：取消變更

3. **接收畫面輸入資料** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：參數驗證 - 畫面資料接收
   - 執行：EXEC CICS RECEIVE MAP(CACTUPA) MAPSET(COACTUP)
   - 處理：將畫面輸入欄位對應到工作變數

4. **數值欄位轉換處理** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：處理邏輯 - 資料格式標準化
   - 信用額度轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CREDIT-LIMIT-X) = 0 THEN COMPUTE ACUP-NEW-CREDIT-LIMIT-N = FUNCTION NUMVAL-C(ACRDLIMI)
   - 現金額度轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CASH-CREDIT-LIMIT-X) = 0 THEN COMPUTE ACUP-NEW-CASH-CREDIT-LIMIT-N = FUNCTION NUMVAL-C(ACSHLIMI)
   - 當前餘額轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-BAL-X) = 0 THEN COMPUTE ACUP-NEW-CURR-BAL-N = FUNCTION NUMVAL-C(ACUP-NEW-CURR-BAL-X)
   - 當期信用轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-CYC-CREDIT-X) = 0 THEN COMPUTE ACUP-NEW-CURR-CYC-CREDIT-N = FUNCTION NUMVAL-C(ACRCYCRI)
   - 當期借記轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-CYC-DEBIT-X) = 0 THEN COMPUTE ACUP-NEW-CURR-CYC-DEBIT-N = FUNCTION NUMVAL-C(ACRCYDBI)

4. **數值欄位轉換處理** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：處理邏輯 - 資料格式標準化
   - 信用額度轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CREDIT-LIMIT-X) = 0 THEN COMPUTE ACUP-NEW-CREDIT-LIMIT-N = FUNCTION NUMVAL-C(ACRDLIMI)
   - 現金額度轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CASH-CREDIT-LIMIT-X) = 0 THEN COMPUTE ACUP-NEW-CASH-CREDIT-LIMIT-N = FUNCTION NUMVAL-C(ACSHLIMI)
   - 當前餘額轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-BAL-X) = 0 THEN COMPUTE ACUP-NEW-CURR-BAL-N = FUNCTION NUMVAL-C(ACUP-NEW-CURR-BAL-X)
   - 當期信用轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-CYC-CREDIT-X) = 0 THEN COMPUTE ACUP-NEW-CURR-CYC-CREDIT-N = FUNCTION NUMVAL-C(ACRCYCRI)
   - 當期借記轉換：IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-CYC-DEBIT-X) = 0 THEN COMPUTE ACUP-NEW-CURR-CYC-DEBIT-N = FUNCTION NUMVAL-C(ACRCYDBI)

5. **字串組合處理** (段落: 9600-WRITE-PROCESSING)
   - 業務邏輯：處理邏輯 - 資料格式組合
   - 日期組合：STRING ACUP-NEW-OPEN-YEAR '-' ACUP-NEW-OPEN-MON '-' ACUP-NEW-OPEN-DAY INTO ACCT-UPDATE-OPEN-DATE
   - 電話組合：STRING '(' ACUP-NEW-CUST-PHONE-NUM-1A ')' ACUP-NEW-CUST-PHONE-NUM-1B '-' ACUP-NEW-CUST-PHONE-NUM-1C INTO CUST-UPDATE-PHONE-NUM-1
   - 到期日組合：STRING ACUP-NEW-EXPIRAION-YEAR '-' ACUP-NEW-EXPIRAION-MON '-' ACUP-NEW-EXPIRAION-DAY INTO ACCT-UPDATE-EXPIRAION-DATE
   - 重發日組合：STRING ACUP-NEW-REISSUE-YEAR '-' ACUP-NEW-REISSUE-MON '-' ACUP-NEW-REISSUE-DAY INTO ACCT-UPDATE-REISSUE-DATE

6. **帳戶編號驗證** (段落: 1210-EDIT-ACCOUNT)
   - 業務邏輯：參數驗證 - 帳戶編號格式檢查
   - 必填檢查：IF CC-ACCT-ID EQUAL LOW-VALUES OR CC-ACCT-ID EQUAL SPACES
   - 數值檢查：IF CC-ACCT-ID IS NOT NUMERIC OR CC-ACCT-ID-N EQUAL ZEROS
   - 長度檢查：帳戶編號必須為11位數字

7. **帳戶資料查詢流程** (段落: 9000-READ-ACCT)
   - 業務邏輯：資料存取 - 多檔案關聯查詢
   - 步驟1：查詢卡片交叉參照檔 (段落: 9200-GETCARDXREF-BYACCT)
   - 步驟2：查詢帳戶主檔 (段落: 9300-GETACCTDATA-BYACCT)  
   - 步驟3：查詢客戶主檔 (段落: 9400-GETCUSTDATA-BYCUST)
   - 步驟4：儲存查詢結果 (段落: 9500-STORE-FETCHED-DATA)

8. **輸入資料驗證** (段落: 1200-EDIT-MAP-INPUTS)
   - 業務邏輯：參數驗證 - 全面性資料格式檢查
   - 帳戶狀態驗證：MOVE ACUP-NEW-ACTIVE-STATUS TO WS-EDIT-YES-NO, PERFORM 1220-EDIT-YESNO
   - 日期驗證：MOVE ACUP-NEW-OPEN-DATE TO WS-EDIT-DATE-CCYYMMDD, PERFORM EDIT-DATE-CCYYMMDD
   - 金額驗證：MOVE ACUP-NEW-CREDIT-LIMIT-X TO WS-EDIT-SIGNED-NUMBER-9V2-X, PERFORM 1250-EDIT-SIGNED-9V2
   - 姓名驗證：MOVE ACUP-NEW-CUST-FIRST-NAME TO WS-EDIT-ALPHANUM-ONLY, PERFORM 1225-EDIT-ALPHA-REQD
   - 地址驗證：MOVE ACUP-NEW-CUST-ADDR-LINE-1 TO WS-EDIT-ALPHANUM-ONLY, PERFORM 1215-EDIT-MANDATORY
   - 電話驗證：MOVE ACUP-NEW-CUST-PHONE-NUM-1 TO WS-EDIT-US-PHONE-NUM, PERFORM 1260-EDIT-US-PHONE-NUM
   - SSN驗證：PERFORM 1265-EDIT-US-SSN
   - FICO驗證：PERFORM 1275-EDIT-FICO-SCORE

9. **資料變更偵測** (段落: 1205-COMPARE-OLD-NEW)
   - 業務邏輯：處理邏輯 - 新舊資料比較分析
   - 帳戶資料比較：IF ACUP-NEW-ACCT-ID-X = ACUP-OLD-ACCT-ID-X AND FUNCTION UPPER-CASE(ACUP-NEW-ACTIVE-STATUS) = FUNCTION UPPER-CASE(ACUP-OLD-ACTIVE-STATUS)
   - 客戶資料比較：IF FUNCTION UPPER-CASE(FUNCTION TRIM(ACUP-NEW-CUST-FIRST-NAME)) = FUNCTION UPPER-CASE(FUNCTION TRIM(ACUP-OLD-CUST-FIRST-NAME))
   - 變更標記：SET CHANGE-HAS-OCCURRED TO TRUE 或 SET NO-CHANGES-FOUND TO TRUE

10. **資料更新處理** (段落: 9600-WRITE-PROCESSING)
   - 業務邏輯：資料存取 + 處理邏輯 - 交易式資料更新
   - 帳戶記錄鎖定：EXEC CICS READ FILE(ACCTDAT) UPDATE
   - 客戶記錄鎖定：EXEC CICS READ FILE(CUSTDAT) UPDATE  
   - 併發控制檢查：PERFORM 9700-CHECK-CHANGE-IN-REC
   - 帳戶記錄更新：EXEC CICS REWRITE FILE(ACCTDAT) FROM(ACCT-UPDATE-RECORD)
   - 客戶記錄更新：EXEC CICS REWRITE FILE(CUSTDAT) FROM(CUST-UPDATE-RECORD)

11. **併發更新控制** (段落: 9700-CHECK-CHANGE-IN-REC)
    - 業務邏輯：併發控制 - 資料完整性保護
    - 帳戶記錄檢查：比較鎖定時的記錄內容與原始查詢內容
    - 客戶記錄檢查：比較鎖定時的記錄內容與原始查詢內容
    - 異動偵測：IF 記錄內容不一致 THEN SET DATA-WAS-CHANGED-BEFORE-UPDATE TO TRUE
    - 處理方式：重新查詢並顯示最新資料供使用者重新編輯

12. **錯誤處理與回復** (段落: 9600-WRITE-PROCESSING)
    - 業務邏輯：錯誤處理 - 交易完整性保護
    - 鎖定失敗：SET COULD-NOT-LOCK-ACCT-FOR-UPDATE TO TRUE
    - 更新失敗：SET LOCKED-BUT-UPDATE-FAILED TO TRUE, EXEC CICS SYNCPOINT ROLLBACK
    - 併發衝突：SET DATA-WAS-CHANGED-BEFORE-UPDATE TO TRUE
    - 交易回滾：EXEC CICS SYNCPOINT ROLLBACK 確保資料一致性

13. **畫面顯示控制** (段落: 3000-SEND-MAP)
    - 業務邏輯：流程控制 - 使用者介面管理
    - 畫面初始化：PERFORM 3100-SCREEN-INIT
    - 資料設定：PERFORM 3200-SETUP-SCREEN-VARS
    - 屬性控制：PERFORM 3300-SETUP-SCREEN-ATTRS
    - 畫面傳送：EXEC CICS SEND MAP(CACTUPA) MAPSET(COACTUP)

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 1200-EDIT-MAP-INPUTS)：
- **帳戶編號驗證**：
  - 必填檢查：`IF CC-ACCT-ID EQUAL LOW-VALUES OR CC-ACCT-ID EQUAL SPACES` → 錯誤訊息 'Account number not provided'
  - 數值檢查：`IF CC-ACCT-ID IS NOT NUMERIC OR CC-ACCT-ID-N EQUAL ZEROS` → 錯誤訊息 'Account number must be a non zero 11 digit number'
  - 長度檢查：帳戶編號必須為11位數字

- **金額欄位驗證**：
  - 信用額度：`IF FUNCTION TEST-NUMVAL-C(WS-EDIT-SIGNED-NUMBER-9V2-X) = 0` → 有效數值格式
  - 現金額度：`IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CASH-CREDIT-LIMIT-X) = 0` → 有效數值格式
  - 當前餘額：`IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-BAL-X) = 0` → 有效數值格式
  - 當期信用：`IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-CYC-CREDIT-X) = 0` → 有效數值格式
  - 當期借記：`IF FUNCTION TEST-NUMVAL-C(ACUP-NEW-CURR-CYC-DEBIT-X) = 0` → 有效數值格式

- **日期欄位驗證**：
  - 開戶日期：`MOVE ACUP-NEW-OPEN-DATE TO WS-EDIT-DATE-CCYYMMDD, PERFORM EDIT-DATE-CCYYMMDD`
  - 到期日期：`MOVE ACUP-NEW-EXPIRAION-DATE TO WS-EDIT-DATE-CCYYMMDD, PERFORM EDIT-DATE-CCYYMMDD`
  - 重發日期：`MOVE ACUP-NEW-REISSUE-DATE TO WS-EDIT-DATE-CCYYMMDD, PERFORM EDIT-DATE-CCYYMMDD`
  - 出生日期：`MOVE ACUP-NEW-CUST-DOB-YYYY-MM-DD TO WS-EDIT-DATE-CCYYMMDD, PERFORM EDIT-DATE-OF-BIRTH`

- **個人資料驗證**：
  - 姓名檢查：`PERFORM 1225-EDIT-ALPHA-REQD` → 僅允許英文字母和空格
  - SSN檢查：`PERFORM 1265-EDIT-US-SSN` → 驗證美國社會安全號碼格式
  - FICO評分：`IF FICO-RANGE-IS-VALID` → 評分範圍300-850
  - 電話號碼：`PERFORM 1260-EDIT-US-PHONE-NUM` → 美國電話號碼格式驗證
  - 州別代碼：`PERFORM 1270-EDIT-US-STATE-CD` → 有效美國州別代碼
  - 郵遞區號：`PERFORM 1280-EDIT-US-STATE-ZIP-CD` → 州別與郵遞區號組合驗證

**核心邏輯** (段落: 9000-READ-ACCT, 9600-WRITE-PROCESSING)：
- **多檔案關聯查詢** (段落: 9000-READ-ACCT)：
  - 步驟1：`EXEC CICS READ DATASET(CXACAIX) RIDFLD(WS-CARD-RID-ACCT-ID-X)` → 查詢卡片交叉參照
  - 步驟2：`EXEC CICS READ DATASET(ACCTDAT) RIDFLD(WS-CARD-RID-ACCT-ID-X)` → 查詢帳戶主檔
  - 步驟3：`EXEC CICS READ DATASET(CUSTDAT) RIDFLD(WS-CARD-RID-CUST-ID-X)` → 查詢客戶主檔
  - 關聯邏輯：透過帳戶編號找到客戶編號，再查詢客戶詳細資料

- **資料變更偵測** (段落: 1205-COMPARE-OLD-NEW)：
  - 帳戶資料比較：`IF ACUP-NEW-ACCT-ID-X = ACUP-OLD-ACCT-ID-X AND FUNCTION UPPER-CASE(ACUP-NEW-ACTIVE-STATUS) = FUNCTION UPPER-CASE(ACUP-OLD-ACTIVE-STATUS)`
  - 客戶資料比較：`IF FUNCTION UPPER-CASE(FUNCTION TRIM(ACUP-NEW-CUST-FIRST-NAME)) = FUNCTION UPPER-CASE(FUNCTION TRIM(ACUP-OLD-CUST-FIRST-NAME))`
  - 變更標記：`SET CHANGE-HAS-OCCURRED TO TRUE` 或 `SET NO-CHANGES-FOUND TO TRUE`

- **交易式更新處理** (段落: 9600-WRITE-PROCESSING)：
  - 記錄鎖定：`EXEC CICS READ FILE(ACCTDAT) UPDATE` + `EXEC CICS READ FILE(CUSTDAT) UPDATE`
  - 併發控制：`PERFORM 9700-CHECK-CHANGE-IN-REC` → 檢查記錄是否被他人異動
  - 資料更新：`EXEC CICS REWRITE FILE(ACCTDAT) FROM(ACCT-UPDATE-RECORD)` + `EXEC CICS REWRITE FILE(CUSTDAT) FROM(CUST-UPDATE-RECORD)`
  - 失敗回復：`EXEC CICS SYNCPOINT ROLLBACK` → 更新失敗時回復交易

**資料邏輯** (段落: 9200-9500)：
- **檔案存取模式**：
  - 卡片交叉參照：`READ DATASET(CXACAIX)` → 透過帳戶編號查詢 (替代索引)
  - 帳戶主檔：`READ DATASET(ACCTDAT)` → 透過帳戶編號查詢 (主鍵)
  - 客戶主檔：`READ DATASET(CUSTDAT)` → 透過客戶編號查詢 (主鍵)

- **資料轉換處理**：
  - 數值轉換：`FUNCTION NUMVAL-C()` → 字串轉數值
  - 大小寫轉換：`FUNCTION UPPER-CASE()` → 統一大寫比較
  - 空白處理：`FUNCTION TRIM()` → 去除前後空白
  - 日期組合：`STRING ACUP-NEW-OPEN-YEAR '-' ACUP-NEW-OPEN-MON '-' ACUP-NEW-OPEN-DAY INTO ACCT-UPDATE-OPEN-DATE`
  - 電話組合：`STRING '(' ACUP-NEW-CUST-PHONE-NUM-1A ')' ACUP-NEW-CUST-PHONE-NUM-1B '-' ACUP-NEW-CUST-PHONE-NUM-1C INTO CUST-UPDATE-PHONE-NUM-1`

**控制邏輯** (段落: 0000-MAIN, 2000-DECIDE-ACTION)：
- **狀態機控制**：
  - `ACUP-DETAILS-NOT-FETCHED` → 尚未查詢資料狀態
  - `ACUP-SHOW-DETAILS` → 顯示資料供編輯狀態  
  - `ACUP-CHANGES-OK-NOT-CONFIRMED` → 變更驗證通過待確認狀態
  - `ACUP-CHANGES-OKAYED-AND-DONE` → 變更完成狀態

- **按鍵處理邏輯**：
  - PF03：`EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM)` → 轉向呼叫程式
  - PF05：`PERFORM 9600-WRITE-PROCESSING` → 確認儲存變更
  - PF12：`PERFORM 3202-SHOW-ORIGINAL-VALUES` → 取消變更回復原值
  - ENTER：`PERFORM 1000-PROCESS-INPUTS` → 處理輸入資料

- **畫面流程控制**：
  - 初始進入：顯示空白畫面等待帳戶編號輸入
  - 查詢成功：顯示帳戶和客戶資料供編輯
  - 驗證失敗：顯示錯誤訊息並停留編輯畫面
  - 更新成功：顯示成功訊息並重置為初始狀態

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COACTUPC as COACTUPC<br/>帳戶更新程式
    participant CXACAIX as CXACAIX<br/>卡片交叉參照檔
    participant ACCTDAT as ACCTDAT<br/>帳戶主檔
    participant CUSTDAT as CUSTDAT<br/>客戶主檔
    participant Menu as 呼叫程式<br/>或主選單

    User->>COACTUPC: 輸入帳戶編號
    COACTUPC->>COACTUPC: 驗證帳戶編號格式 (1210-EDIT-ACCOUNT)
    
    alt 格式錯誤
        COACTUPC->>User: 顯示錯誤訊息
    else 格式正確
        COACTUPC->>CXACAIX: READ 卡片交叉參照 (9200-GETCARDXREF-BYACCT)
        
        alt 帳戶不存在
            CXACAIX->>COACTUPC: NOTFND
            COACTUPC->>User: 帳戶不存在於交叉參照檔
        else 帳戶存在
            CXACAIX->>COACTUPC: 回傳客戶編號和卡號
            COACTUPC->>ACCTDAT: READ 帳戶主檔 (9300-GETACCTDATA-BYACCT)
            
            alt 帳戶主檔不存在
                ACCTDAT->>COACTUPC: NOTFND
                COACTUPC->>User: 帳戶不存在於主檔
            else 帳戶主檔存在
                ACCTDAT->>COACTUPC: 回傳帳戶資料
                COACTUPC->>CUSTDAT: READ 客戶主檔 (9400-GETCUSTDATA-BYCUST)
                
                alt 客戶主檔不存在
                    CUSTDAT->>COACTUPC: NOTFND
                    COACTUPC->>User: 客戶不存在於主檔
                else 客戶主檔存在
                    CUSTDAT->>COACTUPC: 回傳客戶資料
                    COACTUPC->>COACTUPC: 儲存原始資料 (9500-STORE-FETCHED-DATA)
                    COACTUPC->>User: 顯示帳戶和客戶資料供編輯
                    
                    User->>COACTUPC: 修改資料並按ENTER
                    COACTUPC->>COACTUPC: 驗證輸入資料 (1200-EDIT-MAP-INPUTS)
                    COACTUPC->>COACTUPC: 比較新舊資料 (1205-COMPARE-OLD-NEW)
                    
                    alt 驗證失敗
                        COACTUPC->>User: 顯示驗證錯誤訊息
                    else 無變更
                        COACTUPC->>User: 顯示無變更訊息
                    else 有變更且驗證通過
                        COACTUPC->>User: 顯示確認訊息，請按PF5儲存
                        
                        User->>COACTUPC: 按PF5確認儲存
                        COACTUPC->>ACCTDAT: READ FOR UPDATE (9600-WRITE-PROCESSING)
                        COACTUPC->>CUSTDAT: READ FOR UPDATE (9600-WRITE-PROCESSING)
                        COACTUPC->>COACTUPC: 檢查併發異動 (9700-CHECK-CHANGE-IN-REC)
                        
                        alt 記錄被他人異動
                            COACTUPC->>User: 顯示併發衝突訊息
                        else 記錄未被異動
                            COACTUPC->>ACCTDAT: REWRITE 帳戶記錄
                            COACTUPC->>CUSTDAT: REWRITE 客戶記錄
                            
                            alt 更新失敗
                                COACTUPC->>COACTUPC: SYNCPOINT ROLLBACK
                                COACTUPC->>User: 顯示更新失敗訊息
                            else 更新成功
                                COACTUPC->>User: 顯示更新成功訊息
                            end
                        end
                    end
                end
            end
        end
    end
    
    User->>COACTUPC: 按PF3退出
    COACTUPC->>Menu: XCTL 轉向呼叫程式
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCTSIDI | PIC X(11) | BMS Map | COACTUP.CPY | Y | 帳戶編號 |
| ACSTTUSI | PIC X(1) | BMS Map | COACTUP.CPY | Y | 帳戶狀態 (Y/N) |
| ACRDLIMI | PIC X(15) | BMS Map | COACTUP.CPY | Y | 信用額度 |
| ACSHLIMI | PIC X(15) | BMS Map | COACTUP.CPY | Y | 現金信用額度 |
| ACURBALI | PIC X(15) | BMS Map | COACTUP.CPY | Y | 當前餘額 |
| ACRCYCRI | PIC X(15) | BMS Map | COACTUP.CPY | Y | 當期信用金額 |
| ACRCYDBI | PIC X(15) | BMS Map | COACTUP.CPY | Y | 當期借記金額 |
| OPNYEARI | PIC X(4) | BMS Map | COACTUP.CPY | Y | 開戶年份 |
| OPNMONI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 開戶月份 |
| OPNDAYI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 開戶日期 |
| EXPYEARI | PIC X(4) | BMS Map | COACTUP.CPY | Y | 到期年份 |
| EXPMONI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 到期月份 |
| EXPDAYI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 到期日期 |
| RISYEARI | PIC X(4) | BMS Map | COACTUP.CPY | Y | 重發年份 |
| RISMONI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 重發月份 |
| RISDAYI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 重發日期 |
| AADDGRPI | PIC X(10) | BMS Map | COACTUP.CPY | N | 帳戶群組編號 |
| ACSTNUMI | PIC X(9) | BMS Map | COACTUP.CPY | N | 客戶編號 (唯讀) |
| ACTSSN1I | PIC X(3) | BMS Map | COACTUP.CPY | Y | 社會安全號碼第1段 |
| ACTSSN2I | PIC X(2) | BMS Map | COACTUP.CPY | Y | 社會安全號碼第2段 |
| ACTSSN3I | PIC X(4) | BMS Map | COACTUP.CPY | Y | 社會安全號碼第3段 |
| DOBYEARI | PIC X(4) | BMS Map | COACTUP.CPY | Y | 出生年份 |
| DOBMONI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 出生月份 |
| DOBDAYI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 出生日期 |
| ACSTFCOI | PIC X(3) | BMS Map | COACTUP.CPY | Y | FICO信用評分 |
| ACSFNAMI | PIC X(25) | BMS Map | COACTUP.CPY | Y | 名字 |
| ACSMNAMI | PIC X(25) | BMS Map | COACTUP.CPY | N | 中間名 |
| ACSLNAMI | PIC X(25) | BMS Map | COACTUP.CPY | Y | 姓氏 |
| ACSADL1I | PIC X(50) | BMS Map | COACTUP.CPY | Y | 地址第1行 |
| ACSADL2I | PIC X(50) | BMS Map | COACTUP.CPY | N | 地址第2行 |
| ACSCITYI | PIC X(50) | BMS Map | COACTUP.CPY | Y | 城市 |
| ACSSTTEI | PIC X(2) | BMS Map | COACTUP.CPY | Y | 州別代碼 |
| ACSZIPCI | PIC X(5) | BMS Map | COACTUP.CPY | Y | 郵遞區號 |
| ACSCTRYI | PIC X(3) | BMS Map | COACTUP.CPY | Y | 國家代碼 |
| ACSPH1AI | PIC X(3) | BMS Map | COACTUP.CPY | Y | 電話1區域碼 |
| ACSPH1BI | PIC X(3) | BMS Map | COACTUP.CPY | Y | 電話1前綴 |
| ACSPH1CI | PIC X(4) | BMS Map | COACTUP.CPY | Y | 電話1號碼 |
| ACSPH2AI | PIC X(3) | BMS Map | COACTUP.CPY | N | 電話2區域碼 |
| ACSPH2BI | PIC X(3) | BMS Map | COACTUP.CPY | N | 電話2前綴 |
| ACSPH2CI | PIC X(4) | BMS Map | COACTUP.CPY | N | 電話2號碼 |
| ACSGOVTI | PIC X(20) | BMS Map | COACTUP.CPY | N | 政府核發證件號碼 |
| ACSEFTCI | PIC X(10) | BMS Map | COACTUP.CPY | Y | EFT帳戶編號 |
| ACSPFLGI | PIC X(1) | BMS Map | COACTUP.CPY | Y | 主要持卡人標示 (Y/N) |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO | PIC X(4) | BMS Map | COACTUP.CPY | 交易代碼顯示 |
| TITLE01O | PIC X(40) | BMS Map | COACTUP.CPY | 畫面標題1 |
| TITLE02O | PIC X(40) | BMS Map | COACTUP.CPY | 畫面標題2 |
| PGMNAMEO | PIC X(8) | BMS Map | COACTUP.CPY | 程式名稱顯示 |
| CURDATEO | PIC X(8) | BMS Map | COACTUP.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COACTUP.CPY | 當前時間顯示 |
| ACCTSIDO | PIC X(11) | BMS Map | COACTUP.CPY | 帳戶編號顯示 |
| ACSTTUSO | PIC X(1) | BMS Map | COACTUP.CPY | 帳戶狀態顯示 |
| ACRDLIMO | PIC X(15) | BMS Map | COACTUP.CPY | 信用額度顯示 |
| ACSHLIMO | PIC X(15) | BMS Map | COACTUP.CPY | 現金信用額度顯示 |
| ACURBALO | PIC X(15) | BMS Map | COACTUP.CPY | 當前餘額顯示 |
| ACRCYCRO | PIC X(15) | BMS Map | COACTUP.CPY | 當期信用金額顯示 |
| ACRCYDBO | PIC X(15) | BMS Map | COACTUP.CPY | 當期借記金額顯示 |
| OPNYEARO | PIC X(4) | BMS Map | COACTUP.CPY | 開戶年份顯示 |
| OPNMONO | PIC X(2) | BMS Map | COACTUP.CPY | 開戶月份顯示 |
| OPNDAYO | PIC X(2) | BMS Map | COACTUP.CPY | 開戶日期顯示 |
| EXPYEARO | PIC X(4) | BMS Map | COACTUP.CPY | 到期年份顯示 |
| EXPMONO | PIC X(2) | BMS Map | COACTUP.CPY | 到期月份顯示 |
| EXPDAYO | PIC X(2) | BMS Map | COACTUP.CPY | 到期日期顯示 |
| RISYEARO | PIC X(4) | BMS Map | COACTUP.CPY | 重發年份顯示 |
| RISMONO | PIC X(2) | BMS Map | COACTUP.CPY | 重發月份顯示 |
| RISDAYO | PIC X(2) | BMS Map | COACTUP.CPY | 重發日期顯示 |
| AADDGRPO | PIC X(10) | BMS Map | COACTUP.CPY | 帳戶群組編號顯示 |
| ACSTNUMO | PIC X(9) | BMS Map | COACTUP.CPY | 客戶編號顯示 |
| ACTSSN1O | PIC X(3) | BMS Map | COACTUP.CPY | 社會安全號碼第1段顯示 |
| ACTSSN2O | PIC X(2) | BMS Map | COACTUP.CPY | 社會安全號碼第2段顯示 |
| ACTSSN3O | PIC X(4) | BMS Map | COACTUP.CPY | 社會安全號碼第3段顯示 |
| DOBYEARO | PIC X(4) | BMS Map | COACTUP.CPY | 出生年份顯示 |
| DOBMONO | PIC X(2) | BMS Map | COACTUP.CPY | 出生月份顯示 |
| DOBDAYO | PIC X(2) | BMS Map | COACTUP.CPY | 出生日期顯示 |
| ACSTFCOO | PIC X(3) | BMS Map | COACTUP.CPY | FICO信用評分顯示 |
| ACSFNAMO | PIC X(25) | BMS Map | COACTUP.CPY | 名字顯示 |
| ACSMNAMO | PIC X(25) | BMS Map | COACTUP.CPY | 中間名顯示 |
| ACSLNAMO | PIC X(25) | BMS Map | COACTUP.CPY | 姓氏顯示 |
| ACSADL1O | PIC X(50) | BMS Map | COACTUP.CPY | 地址第1行顯示 |
| ACSADL2O | PIC X(50) | BMS Map | COACTUP.CPY | 地址第2行顯示 |
| ACSCITYO | PIC X(50) | BMS Map | COACTUP.CPY | 城市顯示 |
| ACSSTTEO | PIC X(2) | BMS Map | COACTUP.CPY | 州別代碼顯示 |
| ACSZIPCO | PIC X(5) | BMS Map | COACTUP.CPY | 郵遞區號顯示 |
| ACSCTRYO | PIC X(3) | BMS Map | COACTUP.CPY | 國家代碼顯示 |
| ACSPH1AO | PIC X(3) | BMS Map | COACTUP.CPY | 電話1區域碼顯示 |
| ACSPH1BO | PIC X(3) | BMS Map | COACTUP.CPY | 電話1前綴顯示 |
| ACSPH1CO | PIC X(4) | BMS Map | COACTUP.CPY | 電話1號碼顯示 |
| ACSPH2AO | PIC X(3) | BMS Map | COACTUP.CPY | 電話2區域碼顯示 |
| ACSPH2BO | PIC X(3) | BMS Map | COACTUP.CPY | 電話2前綴顯示 |
| ACSPH2CO | PIC X(4) | BMS Map | COACTUP.CPY | 電話2號碼顯示 |
| ACSGOVTO | PIC X(20) | BMS Map | COACTUP.CPY | 政府核發證件號碼顯示 |
| ACSEFTCO | PIC X(10) | BMS Map | COACTUP.CPY | EFT帳戶編號顯示 |
| ACSPFLGO | PIC X(1) | BMS Map | COACTUP.CPY | 主要持卡人標示顯示 |
| INFOMSGO | PIC X(45) | BMS Map | COACTUP.CPY | 資訊訊息顯示 |
| ERRMSGO | PIC X(78) | BMS Map | COACTUP.CPY | 錯誤訊息顯示 |
| FKEYSO | PIC X(21) | BMS Map | COACTUP.CPY | 功能鍵說明顯示 |
| FKEY05O | PIC X(7) | BMS Map | COACTUP.CPY | PF05功能說明 |
| FKEY12O | PIC X(10) | BMS Map | COACTUP.CPY | PF12功能說明 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| LIT-THISPGM | PIC X(8) | 'COACTUPC' | 程式名稱識別 |
| LIT-THISTRANID | PIC X(4) | 'CAUP' | 交易代碼識別 |
| LIT-THISMAPSET | PIC X(8) | 'COACTUP ' | BMS Map集合名稱 |
| LIT-THISMAP | PIC X(7) | 'CACTUPA' | BMS Map名稱 |
| LIT-ACCTFILENAME | PIC X(8) | 'ACCTDAT ' | 帳戶主檔名稱 |
| LIT-CUSTFILENAME | PIC X(8) | 'CUSTDAT ' | 客戶主檔名稱 |
| LIT-CARDXREFNAME-ACCT-PATH | PIC X(8) | 'CXACAIX ' | 卡片交叉參照檔替代索引 |
| WS-RESP-CD | PIC S9(09) COMP | ZEROS | CICS回應碼 |
| WS-REAS-CD | PIC S9(09) COMP | ZEROS | CICS原因碼 |
| WS-TRANID | PIC X(4) | SPACES | 交易代碼工作區 |
| WS-DATACHANGED-FLAG | PIC X(1) | '0' | 資料變更旗標 (0/1) |
| WS-INPUT-FLAG | PIC X(1) | LOW-VALUES | 輸入狀態旗標 (0/1) |
| WS-RETURN-FLAG | PIC X(1) | LOW-VALUES | 回傳旗標 (LOW-VALUES/1) |
| WS-PFK-FLAG | PIC X(1) | - | PF鍵有效性旗標 (0/1) |
| WS-EDIT-ACCT-FLAG | PIC X(1) | - | 帳戶過濾旗標 (0/1/' ') |
| WS-EDIT-CUST-FLAG | PIC X(1) | - | 客戶過濾旗標 (0/1/' ') |
| WS-CARD-RID-ACCT-ID | PIC 9(11) | - | 帳戶編號記錄鍵值 |
| WS-CARD-RID-CUST-ID | PIC 9(09) | - | 客戶編號記錄鍵值 |
| WS-ACCOUNT-MASTER-READ-FLAG | PIC X(1) | - | 帳戶主檔讀取旗標 |
| WS-CUST-MASTER-READ-FLAG | PIC X(1) | - | 客戶主檔讀取旗標 |
| WS-INFO-MSG | PIC X(40) | SPACES | 資訊訊息暫存區 |
| WS-RETURN-MSG | PIC X(75) | SPACES | 回傳訊息暫存區 |
| WS-EDIT-VARIABLE-NAME | PIC X(25) | - | 驗證欄位名稱 |
| WS-EDIT-SIGNED-NUMBER-9V2-X | PIC X(15) | - | 帶符號數值編輯區 |
| WS-FLG-SIGNED-NUMBER-EDIT | PIC X(1) | - | 數值編輯旗標 |
| WS-EDIT-ALPHANUM-ONLY | PIC X(256) | - | 英數字編輯區 |
| WS-EDIT-ALPHANUM-LENGTH | PIC S9(4) COMP-3 | - | 英數字長度 |
| WS-EDIT-YES-NO | PIC X(1) | 'N' | Y/N編輯區 |
| WS-EDIT-US-PHONE-NUM | PIC X(15) | - | 美國電話號碼編輯區 |
| WS-EDIT-US-SSN | PIC X(09) | - | 美國社會安全號碼編輯區 |
| ACCT-UPDATE-RECORD | PIC X(300) | - | 帳戶更新記錄結構 |
| CUST-UPDATE-RECORD | PIC X(300) | - | 客戶更新記錄結構 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CXACAIX | CARD-XREF-RECORD | RANDOM READ | 卡片交叉參照檔 (透過帳戶編號查詢) |
| ACCTDAT | ACCOUNT-RECORD | RANDOM READ/UPDATE | 帳戶主檔 (查詢和更新) |
| CUSTDAT | CUSTOMER-RECORD | RANDOM READ/UPDATE | 客戶主檔 (查詢和更新) |

**ACCOUNT-RECORD 記錄結構** (來源: CVACT01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| ACCT-ID | PIC 9(11) | 帳戶編號 (主鍵) |
| ACCT-ACTIVE-STATUS | PIC X(01) | 帳戶狀態 (Y=啟用, N=停用) |
| ACCT-CURR-BAL | PIC S9(10)V99 | 當前餘額 |
| ACCT-CREDIT-LIMIT | PIC S9(10)V99 | 信用額度 |
| ACCT-CASH-CREDIT-LIMIT | PIC S9(10)V99 | 現金信用額度 |
| ACCT-OPEN-DATE | PIC X(10) | 開戶日期 (YYYY-MM-DD) |
| ACCT-EXPIRAION-DATE | PIC X(10) | 到期日期 (YYYY-MM-DD) |
| ACCT-REISSUE-DATE | PIC X(10) | 重發日期 (YYYY-MM-DD) |
| ACCT-CURR-CYC-CREDIT | PIC S9(10)V99 | 當期信用金額 |
| ACCT-CURR-CYC-DEBIT | PIC S9(10)V99 | 當期借記金額 |
| ACCT-ADDR-ZIP | PIC X(10) | 帳戶郵遞區號 |
| ACCT-GROUP-ID | PIC X(10) | 帳戶群組編號 |

**CUSTOMER-RECORD 記錄結構** (來源: CVCUS01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CUST-ID | PIC 9(09) | 客戶編號 (主鍵) |
| CUST-FIRST-NAME | PIC X(25) | 名字 |
| CUST-MIDDLE-NAME | PIC X(25) | 中間名 |
| CUST-LAST-NAME | PIC X(25) | 姓氏 |
| CUST-ADDR-LINE-1 | PIC X(50) | 地址第1行 |
| CUST-ADDR-LINE-2 | PIC X(50) | 地址第2行 |
| CUST-ADDR-LINE-3 | PIC X(50) | 地址第3行 (城市) |
| CUST-ADDR-STATE-CD | PIC X(02) | 州別代碼 |
| CUST-ADDR-COUNTRY-CD | PIC X(03) | 國家代碼 |
| CUST-ADDR-ZIP | PIC X(10) | 郵遞區號 |
| CUST-PHONE-NUM-1 | PIC X(15) | 電話號碼1 |
| CUST-PHONE-NUM-2 | PIC X(15) | 電話號碼2 |
| CUST-SSN | PIC 9(09) | 社會安全號碼 |
| CUST-GOVT-ISSUED-ID | PIC X(20) | 政府核發證件號碼 |
| CUST-DOB-YYYY-MM-DD | PIC X(10) | 出生日期 (YYYY-MM-DD) |
| CUST-EFT-ACCOUNT-ID | PIC X(10) | EFT帳戶編號 |
| CUST-PRI-CARD-HOLDER-IND | PIC X(01) | 主要持卡人標示 (Y/N) |
| CUST-FICO-CREDIT-SCORE | PIC 9(03) | FICO信用評分 |

**CARD-XREF-RECORD 記錄結構** (來源: CVACT03Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| XREF-CARD-NUM | PIC X(16) | 卡號 |
| XREF-CUST-ID | PIC 9(09) | 客戶編號 |
| XREF-ACCT-ID | PIC 9(11) | 帳戶編號 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳戶編號必須為11位非零數字 | 段落: 1210-EDIT-ACCOUNT |
| BC-002 | 帳戶狀態限定值 (Y/N) | 段落: 1220-EDIT-YESNO |
| BC-003 | 信用額度必須為有效數值格式 | 段落: 1250-EDIT-SIGNED-9V2 |
| BC-004 | 現金信用額度必須為有效數值格式 | 段落: 1250-EDIT-SIGNED-9V2 |
| BC-005 | 當前餘額必須為有效數值格式 | 段落: 1250-EDIT-SIGNED-9V2 |
| BC-006 | 當期信用金額必須為有效數值格式 | 段落: 1250-EDIT-SIGNED-9V2 |
| BC-007 | 當期借記金額必須為有效數值格式 | 段落: 1250-EDIT-SIGNED-9V2 |
| BC-008 | 開戶日期必須為有效日期格式 (CCYYMMDD) | 段落: EDIT-DATE-CCYYMMDD |
| BC-009 | 到期日期必須為有效日期格式 (CCYYMMDD) | 段落: EDIT-DATE-CCYYMMDD |
| BC-010 | 重發日期必須為有效日期格式 (CCYYMMDD) | 段落: EDIT-DATE-CCYYMMDD |
| BC-011 | 出生日期必須為有效日期且符合年齡限制 | 段落: EDIT-DATE-OF-BIRTH |
| BC-012 | FICO信用評分範圍限制 (300-850) | 段落: 1275-EDIT-FICO-SCORE |
| BC-013 | 社會安全號碼第1段不可為000、666或900-999 | 段落: 1265-EDIT-US-SSN |
| BC-014 | 社會安全號碼第2段必須為01-99 | 段落: 1265-EDIT-US-SSN |
| BC-015 | 社會安全號碼第3段必須為0001-9999 | 段落: 1265-EDIT-US-SSN |
| BC-016 | 姓名欄位僅允許英文字母和空格 | 段落: 1225-EDIT-ALPHA-REQD |
| BC-017 | 州別代碼必須為有效美國州別 | 段落: 1270-EDIT-US-STATE-CD |
| BC-018 | 郵遞區號必須為5位數字 | 段落: 1245-EDIT-NUM-REQD |
| BC-019 | 州別與郵遞區號組合必須有效 | 段落: 1280-EDIT-US-STATE-ZIP-CD |
| BC-020 | 電話號碼區域碼不可為0 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-021 | 電話號碼前綴不可為0 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-022 | 電話號碼線路號碼不可為0000 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-023 | EFT帳戶編號必須為非零數值 | 段落: 1245-EDIT-NUM-REQD |
| BC-024 | 主要持卡人標示限定值 (Y/N) | 段落: 1220-EDIT-YESNO |
| BC-025 | 電話號碼區域碼必須為3位數字 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-026 | 電話號碼區域碼不可為北美特殊用途代碼 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-027 | 電話號碼前綴必須為3位數字 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-028 | 電話號碼線路號碼必須為4位數字 | 段落: 1260-EDIT-US-PHONE-NUM |
| BC-029 | 社會安全號碼必須為9位數字 | 段落: 1265-EDIT-US-SSN |
| BC-030 | FICO信用評分必須為3位數字 | 段落: 1275-EDIT-FICO-SCORE |
| BC-031 | 併發更新檢查：記錄不可被他人異動 | 段落: 9700-CHECK-CHANGE-IN-REC |
| BC-032 | 交易完整性：更新失敗時必須回滾 | 段落: 9600-WRITE-PROCESSING |
| BC-033 | 畫面欄位保護屬性設定 | 段落: 3300-SETUP-SCREEN-ATTRS |
| BC-034 | 錯誤欄位游標定位設定 | 段落: 3300-SETUP-SCREEN-ATTRS |
| BC-035 | 字串組合長度限制 | 段落: 9600-WRITE-PROCESSING |
| BC-036 | 數值轉換範圍檢查 | 段落: 1100-RECEIVE-MAP |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳戶編號未提供 | Account number not provided | 停留原畫面顯示錯誤訊息 | 段落: 1210-EDIT-ACCOUNT |
| 帳戶編號格式錯誤 | Account Number if supplied must be a 11 digit Non-Zero Number | 停留原畫面顯示錯誤訊息 | 段落: 1210-EDIT-ACCOUNT |
| 帳戶不存在於交叉參照檔 | Account: [帳戶編號] not found in Cross ref file | 停留原畫面顯示錯誤訊息 | 段落: 9200-GETCARDXREF-BYACCT |
| 帳戶不存在於主檔 | Account: [帳戶編號] not found in Acct Master file | 停留原畫面顯示錯誤訊息 | 段落: 9300-GETACCTDATA-BYACCT |
| 客戶不存在於主檔 | CustId: [客戶編號] not found in customer master | 停留原畫面顯示錯誤訊息 | 段落: 9400-GETCUSTDATA-BYCUST |
| 必填欄位空白 | [欄位名稱] must be supplied | 停留原畫面顯示錯誤訊息 | 段落: 1215-EDIT-MANDATORY |
| Y/N欄位格式錯誤 | [欄位名稱] must be Y or N | 停留原畫面顯示錯誤訊息 | 段落: 1220-EDIT-YESNO |
| 姓名欄位格式錯誤 | [欄位名稱] can have alphabets only | 停留原畫面顯示錯誤訊息 | 段落: 1225-EDIT-ALPHA-REQD |
| 數值欄位格式錯誤 | [欄位名稱] must be all numeric | 停留原畫面顯示錯誤訊息 | 段落: 1245-EDIT-NUM-REQD |
| 數值欄位為零 | [欄位名稱] must not be zero | 停留原畫面顯示錯誤訊息 | 段落: 1245-EDIT-NUM-REQD |
| 帶符號數值格式錯誤 | [欄位名稱] is not valid | 停留原畫面顯示錯誤訊息 | 段落: 1250-EDIT-SIGNED-9V2 |
| 電話區域碼錯誤 | [欄位名稱]: Area code must be A 3 digit number | 停留原畫面顯示錯誤訊息 | 段落: 1260-EDIT-US-PHONE-NUM |
| 電話區域碼為零 | [欄位名稱]: Area code cannot be zero | 停留原畫面顯示錯誤訊息 | 段落: 1260-EDIT-US-PHONE-NUM |
| 電話區域碼無效 | [欄位名稱]: Not valid North America general purpose area code | 停留原畫面顯示錯誤訊息 | 段落: 1260-EDIT-US-PHONE-NUM |
| 電話前綴為零 | [欄位名稱]: Phone prefix cannot be zero | 停留原畫面顯示錯誤訊息 | 段落: 1260-EDIT-US-PHONE-NUM |
| 電話線路號碼為零 | [欄位名稱]: Phone line number cannot be 0000 | 停留原畫面顯示錯誤訊息 | 段落: 1260-EDIT-US-PHONE-NUM |
| SSN第1段無效 | SSN: First 3 chars: should not be 000, 666, or between 900 and 999 | 停留原畫面顯示錯誤訊息 | 段落: 1265-EDIT-US-SSN |
| SSN第2段無效 | SSN: Second 2 chars: should be between 01 and 99 | 停留原畫面顯示錯誤訊息 | 段落: 1265-EDIT-US-SSN |
| SSN第3段無效 | SSN: Last 4 chars: should be between 0001 and 9999 | 停留原畫面顯示錯誤訊息 | 段落: 1265-EDIT-US-SSN |
| 州別代碼無效 | [欄位名稱]: is not a valid state code | 停留原畫面顯示錯誤訊息 | 段落: 1270-EDIT-US-STATE-CD |
| FICO評分超出範圍 | [欄位名稱]: should be between 300 and 850 | 停留原畫面顯示錯誤訊息 | 段落: 1275-EDIT-FICO-SCORE |
| 州別郵遞區號組合無效 | Invalid zip code for state | 停留原畫面顯示錯誤訊息 | 段落: 1280-EDIT-US-STATE-ZIP-CD |
| 無變更偵測 | No change detected with respect to values fetched | 停留原畫面顯示訊息 | 段落: 1205-COMPARE-OLD-NEW |
| 無法鎖定帳戶記錄 | Could not lock account record for update | 停留原畫面顯示錯誤訊息 | 段落: 9600-WRITE-PROCESSING |
| 無法鎖定客戶記錄 | Could not lock customer record for update | 停留原畫面顯示錯誤訊息 | 段落: 9600-WRITE-PROCESSING |
| 記錄被他人異動 | Record changed by some one else. Please review | 重新顯示最新資料 | 段落: 9700-CHECK-CHANGE-IN-REC |
| 更新失敗 | Update of record failed | 停留原畫面顯示錯誤訊息，執行ROLLBACK | 段落: 9600-WRITE-PROCESSING |
| 檔案讀取錯誤 | File Error: [操作] on [檔案] returned RESP [回應碼] | 停留原畫面顯示錯誤訊息 | 段落: 9200-9400 |
| 併發更新衝突 | Data was changed before update | 重新查詢並顯示最新資料 | 段落: 9700-CHECK-CHANGE-IN-REC |
| 交易回滾執行 | Transaction rolled back due to update failure | 停留原畫面，所有變更已取消 | 段落: 9600-WRITE-PROCESSING |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COACTUP.CPY | BMS Map 定義 (帳戶更新畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CVACT01Y.CPY | 帳戶主檔記錄結構 |
| Copybook | CVACT03Y.CPY | 卡片交叉參照檔記錄結構 |
| Copybook | CVCUS01Y.CPY | 客戶主檔記錄結構 |
| Copybook | CVCRD01Y.CPY | 卡片相關資料結構 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CSMSG02Y.CPY | 異常處理變數定義 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSUSR01Y.CPY | 登入使用者資料結構 |
| Copybook | CSUTLDWY.CPY | 日期編輯工具程式 |
| Copybook | CSLKPCDY.CPY | 北美電話區域碼查詢表 |
| Copybook | CSSTRPFY.CPY | PF鍵處理共用程式 |
| Copybook | CSUTLDPY.CPY | 日期處理共用程式 |
| Copybook | CSSETATY.CPY | 畫面屬性設定共用程式 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF5, PF12 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET, DFHBMFSE 等常數) |
| 檔案 | ACCTDAT | 帳戶主檔 (READ, rewrite, 隨機存取) |
| 檔案 | CUSTDAT | 客戶主檔 (READ, rewrite, 隨機存取) |
| 檔案 | CXACAIX | 卡片交叉參照檔替代索引 (read, 透過帳戶編號查詢) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標程式) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式) |
| 程式 | COCRDUPC | 卡片更新程式 (相關功能程式) |
| 程式 | COCRDLIC | 卡片清單程式 (相關功能程式) |
| 程式 | COCRDSLC | 卡片詳細資料程式 (相關功能程式) |
| BMS Map | COACTUP | 帳戶更新畫面定義 (RECEIVE/SEND MAP) |
| BMS Map | CACTUPA | 帳戶更新畫面輸入區域 (實際Map名稱) |
| BMS Map | CACTUPAO | 帳戶更新畫面輸出區域 |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COACTUPC.cbl (主程式)
- COACTUP.CPY (BMS Map)
- CVACT01Y.cpy (帳戶檔案記錄)
- CVACT03Y.cpy (卡片交叉參照記錄)
- CVCUS01Y.cpy (客戶檔案記錄)
- CSDAT01Y.cpy (日期時間處理)

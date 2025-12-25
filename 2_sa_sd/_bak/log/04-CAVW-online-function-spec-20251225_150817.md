---
**修正記錄**
- 修正日期：2025-12-25
- 修正項目數：26項
  - 遺漏補充：8項
  - 幻覺刪除：3項
  - 不一致更新：15項
- 驗證報告：/3_verify_sa_sd/04-CAVW-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-004
#### 功能名稱: 帳戶查詢
#### 對應程式: COACTVWC
#### 交易代碼: CAVW

---

##### 1. 背景與目的

**功能存在原因**：
- 提供使用者查詢帳戶詳細資訊的功能，包含帳戶基本資料、餘額資訊、信用額度等
- 整合帳戶主檔、客戶主檔、卡片交叉參照檔的資料，提供完整的帳戶視圖

**要解決的問題**：
- 根據帳戶號碼查詢並顯示帳戶的完整資訊
- 驗證帳戶號碼的有效性和存在性
- 提供友善的使用者介面進行帳戶資訊瀏覽

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收使用者輸入的帳戶號碼 | 參數驗證 | RECEIVE MAP(LIT-THISMAP) (段落: 2100-RECEIVE-MAP) |
| FR-002 | 驗證帳戶號碼格式（數字）和非零值 | 參數驗證 | IF CC-ACCT-ID IS NOT NUMERIC OR CC-ACCT-ID EQUAL ZEROES (段落: 2210-EDIT-ACCOUNT, 行: 665-677) |
| FR-003 | 驗證帳戶號碼必填 | 參數驗證 | IF CC-ACCT-ID EQUAL LOW-VALUES (段落: 2210-EDIT-ACCOUNT, 行: 652-664) |
| FR-004 | 查詢卡片交叉參照檔案 | 資料存取 | READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) KEY(WS-CARD-RID-ACCT-ID-X) (段落: 9200-GETCARDXREF-BYACCT) |
| FR-005 | 查詢帳戶主檔案 | 資料存取 | READ DATASET(LIT-ACCTFILENAME) KEY(WS-CARD-RID-ACCT-ID-X) (段落: 9300-GETACCTDATA-BYACCT) |
| FR-006 | 查詢客戶主檔案 | 資料存取 | READ DATASET(LIT-CUSTFILENAME) KEY(WS-CARD-RID-CUST-ID-X) (段落: 9400-GETCUSTDATA-BYCUST) |
| FR-007 | 格式化 SSN 顯示 | 處理邏輯 | STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4) (段落: 1200-SETUP-SCREEN-VARS, 行: 497-505) |
| FR-008 | 處理 PF3 鍵退出功能 | 流程控制 | WHEN CCARD-AID-PFK03 XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: 0000-MAIN) |
| FR-009 | 處理檔案讀取錯誤 | 錯誤處理 | WHEN DFHRESP(NOTFND) SET INPUT-ERROR TO TRUE (段落: 9200/9300/9400) |
| FR-010 | 顯示帳戶詳細資訊 | 流程控制 | SEND MAP(CCARD-NEXT-MAP) FROM(CACTVWAO) (段落: 1400-SEND-SCREEN) |
| FR-011 | 維持交易狀態 | 流程控制 | RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) (段落: COMMON-RETURN) |
| FR-012 | 取得系統日期時間 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: 1100-SCREEN-INIT, 行: 434, 441) |
| FR-013 | 畫面初始化 | 流程控制 | MOVE LOW-VALUES TO CACTVWAO (段落: 1100-SCREEN-INIT, 行: 432) |
| FR-014 | 設定游標位置 | 流程控制 | MOVE -1 TO ACCTSIDL OF CACTVWAI (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-015 | 設定欄位屬性 | 流程控制 | MOVE DFHBMFSE TO ACCTSIDA OF CACTVWAI (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-016 | 設定欄位顏色 | 流程控制 | MOVE DFHDFCOL TO ACCTSIDC OF CACTVWAO (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-017 | 處理輸入符號替換 | 處理邏輯 | IF ACCTSIDI OF CACTVWAI = '*' OR ACCTSIDI OF CACTVWAI = SPACES (段落: 2200-EDIT-MAP-INPUTS) |
| FR-018 | 交叉欄位驗證 | 流程控制 | IF FLG-ACCTFILTER-BLANK SET NO-SEARCH-CRITERIA-RECEIVED TO TRUE (段落: 2200-EDIT-MAP-INPUTS, 行: 641) |
| FR-019 | 異常處理設定 | 錯誤處理 | EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) (段落: 0000-MAIN, 行: 274-276) |
| FR-020 | 日期時間格式化 | 處理邏輯 | WS-CURDATE-MM-DD-YY, WS-CURTIME-HH-MM-SS 格式化 (段落: 1100-SCREEN-INIT, 行: 443-453) |
| FR-021 | 畫面標題設定 | 流程控制 | MOVE CCDA-TITLE01/TITLE02 TO TITLE01O/TITLE02O (段落: 1100-SCREEN-INIT, 行: 436-437) |
| FR-022 | 程式名稱顯示 | 流程控制 | MOVE LIT-THISTRANID TO TRNNAMEO, MOVE LIT-THISPGM TO PGMNAMEO (段落: 1100-SCREEN-INIT, 行: 438-439) |
| FR-023 | COMMAREA 處理 | 流程控制 | COMMAREA 初始化和資料傳遞處理 (段落: 0000-MAIN, 行: 285-295) |
| FR-024 | 異常中斷處理 | 錯誤處理 | ABEND-ROUTINE 段落處理程式異常中斷 (段落: ABEND-ROUTINE, 行: 915-940) |
| FR-025 | 變數初始化 | 流程控制 | INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA (段落: 0000-MAIN, 行: 278-280) |
| FR-026 | COMMAREA長度檢查 | 參數驗證 | IF EIBCALEN IS EQUAL TO 0 (段落: 0000-MAIN, 行: 287-289) |
| FR-027 | 程式進入模式判斷 | 流程控制 | EVALUATE TRUE WHEN CDEMO-PGM-ENTER (段落: 0000-MAIN, 行: 325-327) |
| FR-028 | 畫面屬性設定 | 流程控制 | MOVE DFHBMFSE TO ACCTSIDA (段落: 1300-SETUP-SCREEN-ATTRS, 行: 570-580) |
| FR-029 | 錯誤訊息清除 | 流程控制 | SET WS-RETURN-MSG-OFF TO TRUE (段落: 0000-MAIN, 行: 284) |
---
##### 3. 流程與邏輯

**處理步驟**：

1. **判斷程式進入模式** (段落: 0000-MAIN)
   - 檢查：EVALUATE TRUE 判斷 CDEMO-PGM-ENTER 或 CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 決定是初次進入或重新進入
   - 初次進入：顯示空白畫面等待輸入
   - 重新進入：處理使用者輸入並查詢資料

2. **處理 PF3 退出鍵** (段落: 0000-MAIN)
   - 檢查：WHEN CCARD-AID-PFK03
   - 業務邏輯：流程控制 - 程式退出處理
   - 設定回傳程式：CDEMO-FROM-PROGRAM 或預設 COMEN01C
   - 執行：EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM)

3. **接收畫面輸入** (段落: 2100-RECEIVE-MAP)
   - 業務邏輯：參數驗證 - 接收使用者輸入
   - 執行：EXEC CICS RECEIVE MAP(CACTVWA) INTO(CACTVWAI)
   - 取得帳戶號碼輸入欄位

4. **輸入參數驗證** (段落: 2210-EDIT-ACCOUNT)
   - 業務邏輯：參數驗證 - 帳戶號碼格式檢查
   - 必填檢查：IF CC-ACCT-ID EQUAL LOW-VALUES OR SPACES
   - 數值檢查：IF CC-ACCT-ID IS NOT NUMERIC
   - 非零檢查：IF CC-ACCT-ID EQUAL ZEROES
   - 錯誤處理：SET INPUT-ERROR TO TRUE

5. **查詢卡片交叉參照檔** (段落: 9200-GETCARDXREF-BYACCT)
   - 業務邏輯：資料存取 - 透過帳戶號碼查詢關聯資訊
   - 執行：EXEC CICS READ DATASET('CXACAIX ') RIDFLD(WS-CARD-RID-ACCT-ID-X)
   - 成功：取得 XREF-CUST-ID 和 XREF-CARD-NUM
   - 失敗：設定錯誤訊息 'Account:[帳號] not found in Cross ref file.  Resp:[回應碼] Reas:[原因碼]'

6. **查詢帳戶主檔** (段落: 9300-GETACCTDATA-BYACCT)
   - 業務邏輯：資料存取 - 讀取帳戶詳細資訊
   - 執行：EXEC CICS READ DATASET('ACCTDAT ') RIDFLD(WS-CARD-RID-ACCT-ID-X)
   - 成功：SET FOUND-ACCT-IN-MASTER TO TRUE
   - 失敗：設定錯誤訊息 'Account:[帳號] not found in Acct Master file.Resp:[回應碼] Reas:[原因碼]'

7. **查詢客戶主檔** (段落: 9400-GETCUSTDATA-BYCUST)
   - 業務邏輯：資料存取 - 讀取客戶詳細資訊
   - 執行：EXEC CICS READ DATASET('CUSTDAT ') RIDFLD(WS-CARD-RID-CUST-ID-X)
   - 成功：SET FOUND-CUST-IN-MASTER TO TRUE
   - 失敗：設定錯誤訊息 'CustId:[客戶ID] not found in customer master.Resp: [回應碼] REAS:[原因碼]'

8. **資料格式化處理** (段落: 1200-SETUP-SCREEN-VARS)
   - 業務邏輯：資料轉換 - 資料轉換與格式化
   - SSN 格式化：STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4)
   - 帳戶資料對應：MOVE ACCT-* TO 畫面輸出欄位
   - 客戶資料對應：MOVE CUST-* TO 畫面輸出欄位

9. **畫面顯示** (段落: 1400-SEND-SCREEN)
   - 業務邏輯：流程控制 - 畫面輸出處理
   - 執行：EXEC CICS SEND MAP(CACTVWA) FROM(CACTVWAO)
   - 設定游標位置和欄位屬性
   - 顯示查詢結果或錯誤訊息

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 2210-EDIT-ACCOUNT)：
- **帳戶號碼驗證**：
  - 必填檢查：`IF CC-ACCT-ID EQUAL LOW-VALUES OR SPACES` → 錯誤訊息 'Account number not provided'
  - 數值檢查：`IF CC-ACCT-ID IS NOT NUMERIC` → 錯誤訊息 'Account Filter must  be a non-zero 11 digit number'
  - 非零檢查：`IF CC-ACCT-ID EQUAL ZEROES` → 錯誤訊息 'Account Filter must  be a non-zero 11 digit number'

**核心邏輯** (段落: 9000-READ-ACCT)：
- **資料查詢順序**：
  1. 卡片交叉參照檔查詢 → 取得客戶ID和卡號
  2. 帳戶主檔查詢 → 取得帳戶詳細資訊
  3. 客戶主檔查詢 → 取得客戶詳細資訊

**資料邏輯** (段落: 9200-9400)：
- **檔案讀取**：
  - 交叉參照檔：`EXEC CICS READ DATASET('CXACAIX ') KEY(帳戶號碼)`
  - 帳戶主檔：`EXEC CICS READ DATASET('ACCTDAT ') KEY(帳戶號碼)`
  - 客戶主檔：`EXEC CICS READ DATASET('CUSTDAT ') KEY(客戶ID)`

**控制邏輯** (段落: 0000-MAIN)：
- **成功路徑**：顯示完整帳戶資訊，RETURN TRANSID('CAVW')
- **失敗路徑**：顯示錯誤訊息，停留原畫面
- **退出路徑**：XCTL 回到呼叫程式或主選單

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COACTVWC as COACTVWC<br/>帳戶查詢程式
    participant CXACAIX as CXACAIX<br/>卡片交叉參照檔
    participant ACCTDAT as ACCTDAT<br/>帳戶主檔
    participant CUSTDAT as CUSTDAT<br/>客戶主檔

    User->>COACTVWC: 輸入帳戶號碼
    COACTVWC->>COACTVWC: 驗證格式 (2210-EDIT-ACCOUNT)
    
    alt 格式錯誤
        COACTVWC->>User: 顯示錯誤訊息
    else 格式正確
        COACTVWC->>CXACAIX: READ 卡片交叉參照 (9200-GETCARDXREF-BYACCT)
        
        alt 帳戶不存在於交叉參照檔
            CXACAIX->>COACTVWC: NOTFND
            COACTVWC->>User: 帳戶不存在於交叉參照檔
        else 帳戶存在
            CXACAIX->>COACTVWC: 回傳客戶ID和卡號
            COACTVWC->>ACCTDAT: READ 帳戶主檔 (9300-GETACCTDATA-BYACCT)
            
            alt 帳戶不存在於主檔
                ACCTDAT->>COACTVWC: NOTFND
                COACTVWC->>User: 帳戶不存在於主檔
            else 帳戶存在
                ACCTDAT->>COACTVWC: 回傳帳戶資料
                COACTVWC->>CUSTDAT: READ 客戶主檔 (9400-GETCUSTDATA-BYCUST)
                
                alt 客戶不存在
                    CUSTDAT->>COACTVWC: NOTFND
                    COACTVWC->>User: 客戶不存在於主檔
                else 客戶存在
                    CUSTDAT->>COACTVWC: 回傳客戶資料
                    COACTVWC->>COACTVWC: 格式化資料 (1200-SETUP-SCREEN-VARS)
                    COACTVWC->>User: 顯示完整帳戶資訊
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
| ACCTSIDI | PIC X(11) | BMS Map | COACTVW | Y | 帳戶號碼輸入欄位 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ACCTSIDO | PIC X(11) | BMS Map | COACTVW | 帳戶號碼顯示 |
| ACSTTUSO | PIC X(1) | BMS Map | COACTVW | 帳戶狀態 |
| ACURBALO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 目前餘額 |
| ACRDLIMO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 信用額度 |
| ACSHLIMO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 現金信用額度 |
| ACRCYCRO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 本期信用金額 |
| ACRCYDBO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 本期借記金額 |
| ADTOPENO | PIC X(10) | BMS Map | COACTVW | 開戶日期 |
| AEXPDTO | PIC X(10) | BMS Map | COACTVW | 到期日期 |
| AREISDTO | PIC X(10) | BMS Map | COACTVW | 重發日期 |
| AADDGRPO | PIC X(10) | BMS Map | COACTVW | 群組ID |
| ACSTNUMO | PIC X(9) | BMS Map | COACTVW | 客戶號碼 |
| ACSTSSNO | PIC X(12) | BMS Map | COACTVW | 社會安全號碼（格式化） |
| ACSTFCOO | PIC X(3) | BMS Map | COACTVW | FICO 信用評分 |
| ACSTDOBO | PIC X(10) | BMS Map | COACTVW | 出生日期 |
| ACSFNAMO | PIC X(25) | BMS Map | COACTVW | 客戶名字 |
| ACSMNAMO | PIC X(25) | BMS Map | COACTVW | 客戶中間名 |
| ACSLNAMO | PIC X(25) | BMS Map | COACTVW | 客戶姓氏 |
| ACSADL1O | PIC X(50) | BMS Map | COACTVW | 地址第一行 |
| ACSADL2O | PIC X(50) | BMS Map | COACTVW | 地址第二行 |
| ACSCITYO | PIC X(50) | BMS Map | COACTVW | 城市 |
| ACSSTTEO | PIC X(2) | BMS Map | COACTVW | 州別代碼 |
| ACSZIPCO | PIC X(5) | BMS Map | COACTVW | 郵遞區號 |
| ACSCTRYO | PIC X(3) | BMS Map | COACTVW | 國家代碼 |
| ACSPHN1O | PIC X(13) | BMS Map | COACTVW | 電話號碼1 |
| ACSPHN2O | PIC X(13) | BMS Map | COACTVW | 電話號碼2 |
| ACSGOVTO | PIC X(20) | BMS Map | COACTVW | 政府核發證件 |
| ACSEFTCO | PIC X(10) | BMS Map | COACTVW | EFT 帳戶ID |
| ACSPFLGO | PIC X(1) | BMS Map | COACTVW | 主要持卡人標示 |
| ERRMSGO | PIC X(78) | BMS Map | COACTVW | 錯誤訊息顯示 |
| INFOMSGO | PIC X(45) | BMS Map | COACTVW | 資訊訊息顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-TRANID | PIC X(4) | SPACES | 交易代碼識別 |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-INPUT-FLAG | PIC X(1) | LOW-VALUES | 輸入驗證旗標 |
| WS-PFK-FLAG | PIC X(1) | LOW-VALUES | PF鍵驗證旗標 |
| WS-EDIT-ACCT-FLAG | PIC X(1) | SPACES | 帳戶驗證旗標 |
| WS-EDIT-CUST-FLAG | PIC X(1) | SPACES | 客戶篩選旗標 |
| WS-CARD-RID-ACCT-ID | PIC 9(11) | - | 帳戶ID工作區 |
| WS-CARD-RID-CUST-ID | PIC 9(9) | - | 客戶ID工作區 |
| WS-ACCOUNT-MASTER-READ-FLAG | PIC X(1) | - | 帳戶主檔讀取旗標 |
| WS-CUST-MASTER-READ-FLAG | PIC X(1) | - | 客戶主檔讀取旗標 |
| WS-RETURN-MSG | PIC X(75) | SPACES | 回傳訊息 |
| WS-INFO-MSG | PIC X(40) | SPACES | 資訊訊息 |
| WS-LONG-MSG | PIC X(500) | SPACES | 長訊息（除錯用） |
| CC-ACCT-ID | PIC 9(11) | - | 帳戶號碼暫存 |
| WS-CURDATE-DATA | PIC X(21) | - | 系統日期時間資料 |
| WS-CURDATE-MM-DD-YY | PIC X(8) | - | 格式化日期 MM/DD/YY |
| WS-CURTIME-HH-MM-SS | PIC X(8) | - | 格式化時間 HH:MM:SS |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CXACAIX | CARD-XREF-RECORD | RANDOM READ | 卡片交叉參照檔（透過帳戶號碼索引） |
| ACCTDAT | ACCOUNT-RECORD | RANDOM READ | 帳戶主檔 |
| CUSTDAT | CUSTOMER-RECORD | RANDOM READ | 客戶主檔 |

**CARD-XREF-RECORD 記錄結構** (來源: CVACT03Y)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| XREF-CARD-NUM | PIC X(16) | 卡號 |
| XREF-CUST-ID | PIC 9(9) | 客戶ID |
| XREF-ACCT-ID | PIC 9(11) | 帳戶ID |

**ACCOUNT-RECORD 記錄結構** (來源: CVACT01Y)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| ACCT-ID | PIC 9(11) | 帳戶ID（主鍵） |
| ACCT-ACTIVE-STATUS | PIC X(1) | 帳戶狀態 |
| ACCT-CURR-BAL | PIC S9(10)V99 | 目前餘額 |
| ACCT-CREDIT-LIMIT | PIC S9(10)V99 | 信用額度 |
| ACCT-CASH-CREDIT-LIMIT | PIC S9(10)V99 | 現金信用額度 |
| ACCT-OPEN-DATE | PIC X(10) | 開戶日期 |
| ACCT-EXPIRAION-DATE | PIC X(10) | 到期日期 |
| ACCT-REISSUE-DATE | PIC X(10) | 重發日期 |
| ACCT-CURR-CYC-CREDIT | PIC S9(10)V99 | 本期信用金額 |
| ACCT-CURR-CYC-DEBIT | PIC S9(10)V99 | 本期借記金額 |
| ACCT-GROUP-ID | PIC X(10) | 群組ID |

**CUSTOMER-RECORD 記錄結構** (來源: CVCUS01Y)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CUST-ID | PIC 9(9) | 客戶ID（主鍵） |
| CUST-FIRST-NAME | PIC X(25) | 名字 |
| CUST-MIDDLE-NAME | PIC X(25) | 中間名 |
| CUST-LAST-NAME | PIC X(25) | 姓氏 |
| CUST-ADDR-LINE-1 | PIC X(50) | 地址第一行 |
| CUST-ADDR-LINE-2 | PIC X(50) | 地址第二行 |
| CUST-ADDR-LINE-3 | PIC X(50) | 地址第三行 |
| CUST-ADDR-STATE-CD | PIC X(2) | 州別代碼 |
| CUST-ADDR-COUNTRY-CD | PIC X(3) | 國家代碼 |
| CUST-ADDR-ZIP | PIC X(10) | 郵遞區號 |
| CUST-PHONE-NUM-1 | PIC X(15) | 電話號碼1 |
| CUST-PHONE-NUM-2 | PIC X(15) | 電話號碼2 |
| CUST-SSN | PIC 9(9) | 社會安全號碼 |
| CUST-GOVT-ISSUED-ID | PIC X(20) | 政府核發證件 |
| CUST-DOB-YYYY-MM-DD | PIC X(10) | 出生日期 |
| CUST-EFT-ACCOUNT-ID | PIC X(10) | EFT 帳戶ID |
| CUST-PRI-CARD-HOLDER-IND | PIC X(1) | 主要持卡人標示 |
| CUST-FICO-CREDIT-SCORE | PIC 9(3) | FICO 信用評分 |
---
##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳戶號碼必須為數字且非零值 | 段落: 2210-EDIT-ACCOUNT, 行: 665-677 |
| BC-002 | 帳戶號碼為必填欄位 | 段落: 2210-EDIT-ACCOUNT, 行: 652-664 |
| BC-003 | SSN 格式化為 XXX-XX-XXXX | 段落: 1200-SETUP-SCREEN-VARS, 行: 497-505 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳戶號碼空白 | Account number not provided | 停留原畫面顯示錯誤訊息 | 段落: 2210-EDIT-ACCOUNT |
| 帳戶號碼非數值 | Account Filter must  be a non-zero 11 digit number | 停留原畫面顯示錯誤訊息 | 段落: 2210-EDIT-ACCOUNT |
| 帳戶號碼為零 | Account Filter must  be a non-zero 11 digit number | 停留原畫面顯示錯誤訊息 | 段落: 2210-EDIT-ACCOUNT |
| 交叉參照檔找不到帳戶 | Account:[帳號] not found in Cross ref file.  Resp:[回應碼] Reas:[原因碼] | 停留原畫面顯示錯誤訊息 | 段落: 9200-GETCARDXREF-BYACCT |
| 帳戶主檔找不到帳戶 | Account:[帳號] not found in Acct Master file.Resp:[回應碼] Reas:[原因碼] | 停留原畫面顯示錯誤訊息 | 段落: 9300-GETACCTDATA-BYACCT |
| 客戶主檔找不到客戶 | CustId:[客戶ID] not found in customer master.Resp: [回應碼] REAS:[原因碼] | 停留原畫面顯示錯誤訊息 | 段落: 9400-GETCUSTDATA-BYCUST |
| 檔案讀取系統錯誤 | File Error: read on [檔案名稱] returned RESP [回應碼] | 停留原畫面顯示錯誤訊息 | 段落: 9200/9300/9400 |
| 無輸入資料 | No input received | 停留原畫面顯示錯誤訊息 | 段落: 2200-EDIT-MAP-INPUTS |
| 程式異常中斷 | UNEXPECTED ABEND OCCURRED. | 顯示異常訊息並中斷程式 | 段落: ABEND-ROUTINE |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COACTVW | BMS Map 定義（帳戶查詢畫面欄位） |
| Copybook | COCOM01Y | COMMAREA 結構定義（程式間資料傳遞） |
| Copybook | CVACT01Y | 帳戶主檔記錄結構 |
| Copybook | CVACT02Y | 帳戶相關資料結構 |
| Copybook | CVACT03Y | 卡片交叉參照檔記錄結構 |
| Copybook | CVCUS01Y | 客戶主檔記錄結構 |
| Copybook | CVCRD01Y | 卡片相關資料結構 |
| Copybook | CSDAT01Y | 日期時間處理（系統日期時間取得） |
| Copybook | CSMSG01Y | 共用訊息定義（錯誤訊息常數） |
| Copybook | CSMSG02Y | 異常處理變數定義 |
| Copybook | CSUSR01Y | 登入使用者資料結構 |
| Copybook | COTTL01Y | 標題資訊定義（畫面標題格式） |
| Copybook | DFHAID | CICS AID 鍵定義（ENTER, PF3 等常數） |
| Copybook | DFHBMSCA | BMS 屬性定義（UNPROT, FSET 等常數） |
| Copybook | CSSTRPFY | PF鍵處理共用程式（行: 913） |
| 檔案 | CXACAIX  | 卡片交叉參照檔索引（RANDOM READ, 透過帳戶號碼存取） |
| 檔案 | ACCTDAT  | 帳戶主檔（RANDOM READ, 隨機存取） |
| 檔案 | CUSTDAT  | 客戶主檔（RANDOM READ, 隨機存取） |
| 程式 | COMEN01C | 主選單程式（XCTL 目標程式） |
| BMS Map | CACTVWA | 帳戶查詢畫面定義（RECEIVE/SEND MAP） |

---

**文件產生日期**: 2025-12-25  
**最後更新日期**: 2025-12-25  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COACTVWC.cbl (主程式)
- COACTVW (BMS Map)
- CVACT01Y (帳戶檔案記錄)
- CVACT03Y (卡片交叉參照檔記錄)
- CVCUS01Y (客戶檔案記錄)
- COCOM01Y (COMMAREA 定義)
- CSSTRPFY (PF鍵處理共用程式)

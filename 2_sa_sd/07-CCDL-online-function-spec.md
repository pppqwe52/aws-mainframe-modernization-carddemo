---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：13項
  - 遺漏補充：8項
  - 幻覺刪除：3項
  - 不一致更新：2項
- 驗證報告：/3_verify_sa_sd/07-CCDL-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-007
#### 功能名稱: 信用卡查詢
#### 對應程式: COCRDSLC
#### 交易代碼: CCDL

---

##### 1. 背景與目的

**功能存在原因**：
- 提供依卡號或帳號查詢信用卡詳細資訊的功能
- 支援從信用卡清單畫面轉入的查詢需求
- 提供信用卡基本資料的查詢與顯示

**要解決的問題**：
- 依信用卡號直接查詢信用卡資訊
- 依帳號查詢關聯的信用卡資訊
- 顯示信用卡的完整詳細資料（卡號、持卡人姓名、到期日、狀態等）

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收畫面輸入的帳號與卡號 | 參數驗證 | Line 760, RECEIVE MAP(LIT-THISMAP) (段落: 2100-RECEIVE-MAP) |
| FR-002 | 驗證帳號格式（11位數字） | 參數驗證 | Line 790, IF CC-ACCT-ID IS NOT NUMERIC (段落: 2210-EDIT-ACCOUNT) |
| FR-003 | 驗證卡號格式（16位數字） | 參數驗證 | Line 840, IF CC-CARD-NUM IS NOT NUMERIC (段落: 2220-EDIT-CARD) |
| FR-004 | 檢查必填欄位 | 參數驗證 | Line 790, IF CC-ACCT-ID EQUAL LOW-VALUES (段落: 2210-EDIT-ACCOUNT) |
| FR-005 | 處理空白或星號輸入 | 參數驗證 | Line 620, IF ACCTSIDI = '*' OR SPACES (段落: 2200-EDIT-MAP-INPUTS) |
| FR-006 | 依卡號查詢信用卡檔案 | 資料存取 | Line 890, READ FILE(LIT-CARDFILENAME) KEY(WS-CARD-RID-CARDNUM) (段落: 9100-GETCARD-BYACCTCARD) |
| FR-007 | 顯示信用卡詳細資訊 | 資料轉換 | Line 600, MOVE CARD-EMBOSSED-NAME TO CRDNAMEO (段落: 1200-SETUP-SCREEN-VARS) |
| FR-008 | 處理查詢失敗情況 | 錯誤處理 | Line 920, WHEN DFHRESP(NOTFND) (段落: 9100-GETCARD-BYACCTCARD) |
| FR-009 | 設定畫面屬性與游標位置 | 流程控制 | Line 680, MOVE -1 TO ACCTSIDL (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-010 | 處理PF3退出功能 | 流程控制 | Line 290, WHEN CCARD-AID-PFK03 (段落: 0000-MAIN) |
| FR-011 | 轉向呼叫程式或主選單 | 流程控制 | Line 320, XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: 0000-MAIN) |
| FR-012 | 維持交易狀態 | 流程控制 | Line 400, RETURN TRANSID(LIT-THISTRANID) (段落: COMMON-RETURN) |
| FR-013 | 初始化畫面標題與日期時間 | 資料轉換 | Line 520, MOVE FUNCTION CURRENT-DATE (段落: 1100-SCREEN-INIT) |
| FR-014 | 跨欄位驗證 | 參數驗證 | Line 650, IF FLG-ACCTFILTER-BLANK AND FLG-CARDFILTER-BLANK (段落: 2200-EDIT-MAP-INPUTS) |
| FR-015 | 異常處理設定 | 錯誤處理 | Line 245, EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) (段落: 0000-MAIN) |
| FR-016 | 畫面初始化 | 流程控制 | Line 430, MOVE LOW-VALUES TO CCRDSLAO (段落: 1100-SCREEN-INIT) |
| FR-017 | 程式名稱設定 | 資料轉換 | Line 440, MOVE LIT-THISPGM TO PGMNAMEO (段落: 1100-SCREEN-INIT) |
| FR-018 | 交易代碼設定 | 資料轉換 | Line 439, MOVE LIT-THISTRANID TO TRNNAMEO (段落: 1100-SCREEN-INIT) |
| FR-019 | 時間格式化 | 資料轉換 | Line 540-550, 時間格式化邏輯 (段落: 1100-SCREEN-INIT) |
| FR-020 | 標題設定 | 資料轉換 | Line 435-436, MOVE CCDA-TITLE01/TITLE02 TO 畫面 (段落: 1100-SCREEN-INIT) |
| FR-021 | PF鍵處理 | 流程控制 | Line 1075, COPY 'CSSTRPFY' (段落: YYYY-STORE-PFKEY) |
| FR-022 | 異常處理段落 | 錯誤處理 | Line 1050-1070, ABEND-ROUTINE處理邏輯 (段落: ABEND-ROUTINE) |
| FR-023 | 純文字顯示功能 | 流程控制 | Line 1000-1020, EXEC CICS SEND TEXT (段落: SEND-PLAIN-TEXT) |
| FR-024 | 長文字顯示功能 | 流程控制 | Line 980-1000, EXEC CICS SEND TEXT (段落: SEND-LONG-TEXT) |
| FR-025 | 帳號索引查詢功能 | 資料存取 | Line 950-980, READ FILE(LIT-CARDFILENAME-ACCT-PATH) (段落: 9150-GETCARD-BYACCT) |
| FR-026 | COMMAREA處理邏輯 | 流程控制 | Line 240-260, MOVE DFHCOMMAREA處理 (段落: 0000-MAIN) |
| FR-027 | 程式重入判斷 | 流程控制 | Line 245-250, CDEMO-PGM-REENTER判斷 (段落: 0000-MAIN) |
| FR-028 | 畫面屬性控制 | 流程控制 | Line 650-700, DFHBMPRF/DFHBMFSE設定 (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-029 | 顏色控制邏輯 | 流程控制 | Line 680-720, DFHRED/DFHDFCOL設定 (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-030 | 星號處理邏輯 | 流程控制 | Line 710-720, 星號顯示邏輯 (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-031 | 系統日期時間取得 | 資料轉換 | Line 520, MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: 1100-SCREEN-INIT) |
| FR-032 | 帳號索引檔案查詢 | 資料存取 | Line 950-980, READ FILE(LIT-CARDFILENAME-ACCT-PATH) (段落: 9150-GETCARD-BYACCT) |
| FR-033 | 異常中斷處理 | 錯誤處理 | Line 1050-1070, EXEC CICS SEND/ABEND處理 (段落: ABEND-ROUTINE) |
| FR-034 | 畫面保護屬性控制 | 流程控制 | Line 650-700, DFHBMPRF/DFHBMFSE設定 (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-035 | 段落執行邏輯 | 流程控制 | Line 340-350, PERFORM 9000-READ-DATA THRU 9000-READ-DATA-EXIT (段落: 0000-MAIN) |
| FR-036 | 工作變數初始化 | 流程控制 | Line 248-250, INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE (段落: 0000-MAIN) |
| FR-037 | 錯誤訊息構造 | 錯誤處理 | Line 930-940, WS-FILE-ERROR-MESSAGE構造邏輯 (段落: 9100-GETCARD-BYACCTCARD) |
| FR-038 | 畫面MAP設定 | 流程控制 | Line 760-770, CCARD-NEXT-MAPSET/MAP設定 (段落: 2100-RECEIVE-MAP) |
| FR-039 | 資料型態轉換 | 資料轉換 | Line 850-860, CC-CARD-NUM-N TO CDEMO-CARD-NUM (段落: 2220-EDIT-CARD) |

##### 3. 流程與邏輯

**處理步驟**：

1. **程式初始化** (段落: 0000-MAIN)
   - 檢查：EXEC CICS HANDLE ABEND
   - 業務邏輯：流程控制 - 設定異常處理
   - 初始化：INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE

2. **判斷進入模式** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN IS EQUAL TO 0
   - 業務邏輯：流程控制 - 區分首次進入或重新進入
   - 首次進入：初始化 COMMAREA
   - 重新進入：保留傳入的 COMMAREA 資料

3. **按鍵處理** (段落: 0000-MAIN)
   - 檢查：EVALUATE TRUE WHEN CCARD-AID-PFK03
   - 業務邏輯：流程控制 - 使用者操作分派
   - PF3：轉向呼叫程式或主選單
   - ENTER：執行查詢處理

4. **來源程式判斷** (段落: 0000-MAIN)
   - 檢查：WHEN CDEMO-FROM-PROGRAM EQUAL LIT-CCLISTPGM
   - 業務邏輯：流程控制 - 區分來源程式
   - 來自信用卡清單：直接使用已驗證的查詢條件
   - 來自其他程式：需要收集查詢條件

5. **輸入資料接收** (段落: 2100-RECEIVE-MAP)
   - 執行：EXEC CICS RECEIVE MAP(LIT-THISMAP) INTO(CCRDSLAI)
   - 業務邏輯：參數驗證 - 接收使用者輸入

6. **輸入資料驗證** (段落: 2200-EDIT-MAP-INPUTS)
   - 業務邏輯：參數驗證 - 格式與必填檢查
   - 處理星號與空白：IF ACCTSIDI = '*' OR SPACES
   - 設定驗證旗標：SET FLG-ACCTFILTER-ISVALID

7. **帳號欄位驗證** (段落: 2210-EDIT-ACCOUNT)
   - 業務邏輯：參數驗證 - 帳號格式檢查
   - 必填檢查：IF CC-ACCT-ID EQUAL LOW-VALUES
   - 數值檢查：IF CC-ACCT-ID IS NOT NUMERIC
   - 長度檢查：11位數字驗證

8. **卡號欄位驗證** (段落: 2220-EDIT-CARD)
   - 業務邏輯：參數驗證 - 卡號格式檢查
   - 必填檢查：IF CC-CARD-NUM EQUAL LOW-VALUES
   - 數值檢查：IF CC-CARD-NUM IS NOT NUMERIC
   - 長度檢查：16位數字驗證

9. **信用卡資料查詢** (段落: 9100-GETCARD-BYACCTCARD)
   - 業務邏輯：資料存取 - 依卡號查詢
   - 執行：EXEC CICS READ FILE('CARDDAT') KEY(WS-CARD-RID-CARDNUM)
   - 回應處理：EVALUATE WS-RESP-CD

10. **畫面資料設定** (段落: 1200-SETUP-SCREEN-VARS)
    - 業務邏輯：處理邏輯 - 畫面資料準備
    - 顯示查詢條件：MOVE CC-ACCT-ID TO ACCTSIDO
    - 顯示查詢結果：MOVE CARD-EMBOSSED-NAME TO CRDNAMEO

11. **畫面屬性設定** (段落: 1300-SETUP-SCREEN-ATTRS)
    - 業務邏輯：流程控制 - 畫面控制
    - 欄位保護：MOVE DFHBMPRF TO ACCTSIDA
    - 游標位置：MOVE -1 TO ACCTSIDL
    - 顏色設定：MOVE DFHRED TO ACCTSIDC

12. **畫面傳送** (段落: 1400-SEND-SCREEN)
    - 執行：EXEC CICS SEND MAP(CCARD-NEXT-MAP) FROM(CCRDSLAO)
    - 業務邏輯：流程控制 - 畫面顯示

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 2210-EDIT-ACCOUNT, 2220-EDIT-CARD)：
- **帳號驗證**：
  - 必填檢查：`IF CC-ACCT-ID EQUAL LOW-VALUES` → 設定 FLG-ACCTFILTER-BLANK
  - 數值檢查：`IF CC-ACCT-ID IS NOT NUMERIC` → 錯誤訊息 'ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER'
  - 長度檢查：11位數字格式驗證

- **卡號驗證**：
  - 必填檢查：`IF CC-CARD-NUM EQUAL LOW-VALUES` → 設定 FLG-CARDFILTER-BLANK
  - 數值檢查：`IF CC-CARD-NUM IS NOT NUMERIC` → 錯誤訊息 'CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER'
  - 長度檢查：16位數字格式驗證

**核心邏輯** (段落: 9100-GETCARD-BYACCTCARD)：
- **信用卡查詢** (段落: 9100-GETCARD-BYACCTCARD)：
  - 執行：`EXEC CICS READ FILE(LIT-CARDFILENAME) RIDFLD(WS-CARD-RID-CARDNUM) INTO(CARD-RECORD)`
  - 成功：`WHEN DFHRESP(NORMAL)` → SET FOUND-CARDS-FOR-ACCOUNT
  - 失敗：`WHEN DFHRESP(NOTFND)` → SET DID-NOT-FIND-ACCTCARD-COMBO

**資料邏輯** (段落: 9100-GETCARD-BYACCTCARD)：
- **主檔查詢**：
  - 檔案：LIT-CARDFILENAME (信用卡主檔)
  - 主鍵：CARD-NUM (16位信用卡號)
  - 存取方式：隨機讀取 (RANDOM READ)

**控制邏輯** (段落: 0000-MAIN)：
- **成功路徑**：
  - 查詢成功：顯示信用卡詳細資訊
  - `RETURN TRANSID('CCDL')` 維持交易狀態

- **失敗路徑**：
  - PF3 退出：`XCTL PROGRAM(CDEMO-TO-PROGRAM)`
  - 查詢失敗：顯示錯誤訊息，停留原畫面

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COCRDSLC as COCRDSLC<br/>信用卡查詢
    participant CARDDAT as CARDDAT<br/>信用卡檔案
    participant CCRDSLAO as CCRDSLAO<br/>查詢畫面

    User->>COCRDSLC: 輸入帳號/卡號 (ENTER)
    COCRDSLC->>COCRDSLC: 接收輸入 (2100-RECEIVE-MAP)
    COCRDSLC->>COCRDSLC: 驗證格式 (2200-EDIT-MAP-INPUTS)
    
    alt 格式錯誤
        COCRDSLC->>CCRDSLAO: 顯示錯誤訊息
        CCRDSLAO->>User: 錯誤畫面
    else 格式正確
        COCRDSLC->>CARDDAT: READ BY CARD-NUM (9100-GETCARD-BYACCTCARD)
        
        alt 卡片存在
            CARDDAT->>COCRDSLC: 回傳信用卡資料
            COCRDSLC->>COCRDSLC: 設定畫面資料 (1200-SETUP-SCREEN-VARS)
            COCRDSLC->>CCRDSLAO: 顯示信用卡詳細資訊
            CCRDSLAO->>User: 查詢結果畫面
        else 卡片不存在
            CARDDAT->>COCRDSLC: NOTFND
            COCRDSLC->>CCRDSLAO: 顯示「未找到卡片」訊息
            CCRDSLAO->>User: 錯誤畫面
        end
    end
    
    User->>COCRDSLC: PF3 退出
    COCRDSLC->>COCRDSLC: 判斷來源程式 (0000-MAIN)
    
    alt 來自信用卡清單
        COCRDSLC->>COCRDLIC: XCTL 回信用卡清單
    else 來自主選單
        COCRDSLC->>COMEN01C: XCTL 回主選單
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCTSIDI | PIC X(11) | BMS Map | COCRDSL.CPY | N | 帳戶編號查詢條件 |
| CARDSIDI | PIC X(16) | BMS Map | COCRDSL.CPY | N | 信用卡號查詢條件 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ACCTSIDO | PIC X(11) | BMS Map | COCRDSL.CPY | 顯示查詢的帳戶編號 |
| CARDSIDO | PIC X(16) | BMS Map | COCRDSL.CPY | 顯示查詢的信用卡號 |
| CRDNAMEO | PIC X(50) | BMS Map | COCRDSL.CPY | 信用卡持卡人姓名 |
| EXPMONO | PIC X(2) | BMS Map | COCRDSL.CPY | 信用卡到期月份 |
| EXPYEARO | PIC X(4) | BMS Map | COCRDSL.CPY | 信用卡到期年份 |
| CRDSTCDO | PIC X(1) | BMS Map | COCRDSL.CPY | 信用卡狀態代碼 |
| ERRMSGO | PIC X(75) | BMS Map | COCRDSL.CPY | 錯誤訊息顯示 |
| INFOMSGO | PIC X(40) | BMS Map | COCRDSL.CPY | 資訊訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COCRDSL.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COCRDSL.CPY | 程式名稱顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-RESP-CD | PIC S9(09) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(09) COMP | ZEROS | CICS 原因碼 |
| WS-TRANID | PIC X(4) | SPACES | 交易代碼識別 |
| WS-INPUT-FLAG | PIC X(1) | LOW-VALUES | 輸入驗證旗標 |
| WS-EDIT-ACCT-FLAG | PIC X(1) | SPACES | 帳號驗證旗標 |
| WS-EDIT-CARD-FLAG | PIC X(1) | SPACES | 卡號驗證旗標 |
| WS-RETURN-FLAG | PIC X(1) | LOW-VALUES | 回傳控制旗標 |
| WS-PFK-FLAG | PIC X(1) | SPACES | 功能鍵驗證旗標 |
| WS-CARD-RID-CARDNUM | PIC X(16) | SPACES | 卡號查詢鍵值 |
| WS-CARD-RID-ACCT-ID | PIC 9(11) | ZEROS | 帳號查詢鍵值 |
| WS-RETURN-MSG | PIC X(75) | SPACES | 回傳訊息暫存區 |
| WS-INFO-MSG | PIC X(40) | SPACES | 資訊訊息暫存區 |
| CC-ACCT-ID | PIC X(11) | SPACES | 帳號工作區 |
| CC-CARD-NUM | PIC X(16) | SPACES | 卡號工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | CARD-RECORD | RANDOM READ | 信用卡主檔，依卡號查詢 |
| CARDAIX | CARD-RECORD | RANDOM READ | 信用卡帳號索引，依帳號查詢 |

**CARDDAT 記錄結構** (來源: CVACT02Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CARD-NUM | PIC X(16) | 信用卡號 (主鍵) |
| CARD-ACCT-ID | PIC 9(11) | 所屬帳戶編號 |
| CARD-CVV-CD | PIC 9(03) | CVV 安全碼 |
| CARD-EMBOSSED-NAME | PIC X(50) | 持卡人姓名 |
| CARD-EXPIRAION-DATE | PIC X(10) | 到期日 (YYYY/MM/DD) |
| CARD-ACTIVE-STATUS | PIC X(01) | 卡片狀態 (Y=啟用, N=停用) |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳號與卡號至少需提供一個 | 段落: 2200-EDIT-MAP-INPUTS |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳號與卡號皆空白 | No input received | 停留原畫面顯示錯誤訊息 | 段落: 2200-EDIT-MAP-INPUTS |
| 帳號格式錯誤 | ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 2210-EDIT-ACCOUNT |
| 卡號格式錯誤 | CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 2220-EDIT-CARD |
| 帳號未提供 | WS-PROMPT-FOR-ACCT | 停留原畫面顯示錯誤訊息 | 段落: 2210-EDIT-ACCOUNT |
| 卡號未提供 | WS-PROMPT-FOR-CARD | 停留原畫面顯示錯誤訊息 | 段落: 2220-EDIT-CARD |
| 查詢條件無結果 | Did not find cards for this search condition | 停留原畫面顯示錯誤訊息 | 段落: 9100-GETCARD-BYACCTCARD |
| 檔案讀取錯誤 | WS-FILE-ERROR-MESSAGE構造 | 停留原畫面顯示錯誤訊息 | 段落: 9100-GETCARD-BYACCTCARD |
| 系統異常 | UNEXPECTED DATA SCENARIO | 顯示純文字訊息並結束 | 段落: 0000-MAIN |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COCRDSL.CPY | BMS Map 定義 (信用卡查詢畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CVACT02Y.CPY | 信用卡檔案記錄結構 |
| Copybook | CVCRD01Y.CPY | 信用卡工作區定義 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CSMSG02Y.CPY | 異常處理變數定義 |
| Copybook | CSUSR01Y.CPY | 登入使用者資料定義 |
| Copybook | CVCUS01Y.CPY | 客戶資料結構定義 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| Copybook | CSSTRPFY.CPY | PF 鍵處理共用程式 |
| 檔案 | CARDDAT | 信用卡主檔 (read, 隨機存取) |
| 程式 | COCRDLIC | 信用卡清單程式 (XCTL 來源程式) |
| 程式 | COMEN01C | 主選單程式 (XCTL 目標程式) |
| BMS Map | CCRDSLA | 信用卡查詢畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COCRDSLC.cbl (主程式)
- COCRDSL.CPY (BMS Map)
- CVACT02Y.cpy (信用卡檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)

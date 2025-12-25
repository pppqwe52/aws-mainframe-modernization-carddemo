---
**修正記錄**
- 修正日期：2025-12-25
- 修正項目數：20項
  - 遺漏補充：8項
  - 幻覺刪除：0項
  - 不一致更新：12項
- 驗證報告：/3_verify_sa_sd/06-CCLI-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-006
#### 功能名稱: 信用卡清單瀏覽
#### 對應程式: COCRDLIC
#### 交易代碼: CCLI

---

##### 1. 背景與目的

**功能存在原因**：
- 提供信用卡資料的清單瀏覽功能，支援分頁顯示
- 根據使用者權限控制顯示範圍（管理員可查看所有卡片，一般使用者僅能查看關聯帳戶的卡片）
- 提供篩選條件以縮小查詢範圍

**要解決的問題**：
- 大量信用卡資料的分頁瀏覽
- 支援帳戶編號和卡號的篩選查詢
- 提供選擇功能以進入詳細查詢或更新作業

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 程式初始化處理 | 流程控制 | Line 300, INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE, WS-COMMAREA (段落: 0000-MAIN) |
| FR-002 | COMMAREA長度檢查 | 參數驗證 | Line 315, IF EIBCALEN = 0 (段落: 0000-MAIN) |
| FR-003 | 程式來源檢查 | 參數驗證 | IF (CDEMO-PGM-ENTER AND CDEMO-FROM-PROGRAM NOT EQUAL LIT-THISPGM) (段落: 0000-MAIN) |
| FR-004 | PF鍵有效性檢查 | 參數驗證 | SET PFK-INVALID TO TRUE, IF CCARD-AID-ENTER OR CCARD-AID-PFK03... (段落: 0000-MAIN) |
| FR-005 | 畫面屬性設定 | 處理邏輯 | MOVE DFHBMPRF TO CRDSEL1A, MOVE DFHRED TO CRDSEL1C (段落: 1250-SETUP-ARRAY-ATTRIBS) |
| FR-006 | 游標位置控制 | 處理邏輯 | MOVE -1 TO ACCTSIDL, MOVE -1 TO CARDSIDL (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-007 | 接收畫面輸入（篩選條件和選擇動作） | 參數驗證 | Line 2100, EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CCRDLIAI) (段落: 2100-RECEIVE-SCREEN) |
| FR-008 | 驗證帳戶編號篩選條件格式 | 參數驗證 | IF CC-ACCT-ID IS NOT NUMERIC (段落: 2210-EDIT-ACCOUNT) |
| FR-009 | 驗證卡號篩選條件格式 | 參數驗證 | IF CC-CARD-NUM IS NOT NUMERIC (段落: 2220-EDIT-CARD) |
| FR-010 | 驗證選擇動作代碼 | 參數驗證 | EVALUATE SELECT-OK(I) (段落: 2250-EDIT-ARRAY) |
| FR-011 | 檢查單一選擇限制 | 參數驗證 | IF I > +1 (段落: 2250-EDIT-ARRAY) |
| FR-012 | 瀏覽信用卡檔案 | 資料存取 | STARTBR DATASET(LIT-CARD-FILE) (段落: 9000-READ-FORWARD) |
| FR-013 | 順向讀取信用卡記錄 | 資料存取 | READNEXT DATASET(LIT-CARD-FILE) (段落: 9000-READ-FORWARD) |
| FR-014 | 逆向讀取信用卡記錄 | 資料存取 | READPREV DATASET(LIT-CARD-FILE) (段落: 9100-READ-BACKWARDS) |
| FR-015 | 篩選記錄條件判斷 | 處理邏輯 | IF CARD-ACCT-ID = CC-ACCT-ID (段落: 9500-FILTER-RECORDS) |
| FR-016 | 分頁控制邏輯 | 處理邏輯 | IF WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES (段落: 9000-READ-FORWARD) |
| FR-017 | 畫面資料陣列填入 | 處理邏輯 | MOVE CARD-NUM TO WS-ROW-CARD-NUM (段落: 9000-READ-FORWARD) |
| FR-018 | 按鍵功能處理 | 流程控制 | EVALUATE CCARD-AID-ENTER/PFK07/PFK08 (段落: 0000-MAIN) |
| FR-019 | 轉向信用卡詳細查詢 | 流程控制 | XCTL PROGRAM(LIT-CARDDTLPGM) (段落: 0000-MAIN) |
| FR-020 | 轉向信用卡更新作業 | 流程控制 | XCTL PROGRAM(LIT-CARDUPDPGM) (段落: 0000-MAIN) |
| FR-021 | 返回主選單 | 流程控制 | XCTL PROGRAM(LIT-MENUPGM) (段落: 0000-MAIN) |
| FR-022 | 檔案瀏覽結束處理 | 錯誤處理 | ENDBR FILE(LIT-CARD-FILE) (段落: 9000-READ-FORWARD-EXIT) |
| FR-023 | 檔案操作錯誤處理 | 錯誤處理 | WHEN DFHRESP(ENDFILE) (段落: 9000-READ-FORWARD) |
| FR-024 | 輸入驗證錯誤處理 | 錯誤處理 | SET INPUT-ERROR TO TRUE (段落: 2210-EDIT-ACCOUNT) |
| FR-025 | 系統日期時間取得 | 處理邏輯 | Line 1100, FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: 1100-SCREEN-INIT) |
| FR-026 | 選擇動作計數處理 | 處理邏輯 | Line 2250, INSPECT WS-EDIT-SELECT-FLAGS TALLYING I (段落: 2250-EDIT-ARRAY) |
| FR-027 | 錯誤旗標設定處理 | 處理邏輯 | Line 2250, INSPECT WS-EDIT-SELECT-ERROR-FLAGS REPLACING (段落: 2250-EDIT-ARRAY) |
| FR-028 | 逆向瀏覽計數器計算 | 處理邏輯 | Line 9100, COMPUTE WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES + 1 (段落: 9100-READ-BACKWARDS) |
| FR-029 | 程式返回處理 | 流程控制 | EXEC CICS RETURN TRANSID(LIT-THISTRANID) (段落: COMMON-RETURN) |
| FR-030 | 檔案操作錯誤處理 | 錯誤處理 | WHEN DFHRESP(ENDFILE), WHEN OTHER (段落: 9000-READ-FORWARD) |
| FR-031 | 檔案瀏覽錯誤處理 | 錯誤處理 | MOVE WS-FILE-ERROR-MESSAGE TO WS-ERROR-MSG (段落: 9000-READ-FORWARD) |
| FR-032 | 逆向讀取錯誤處理 | 錯誤處理 | WHEN OTHER in READPREV (段落: 9100-READ-BACKWARDS) |
| FR-033 | 檔案瀏覽結束處理 | 錯誤處理 | EXEC CICS ENDBR FILE(LIT-CARD-FILE) (段落: 9100-READ-BACKWARDS) |
| FR-034 | PF鍵處理共用程式 | 流程控制 | COPY 'CSSTRPFY' (段落: YYYY-STORE-PFKEY) |
| FR-035 | 畫面屬性設定邏輯 | 處理邏輯 | MOVE DFHBMPRF TO CRDSEL1A, MOVE DFHRED TO CRDSEL1C (段落: 1250-SETUP-ARRAY-ATTRIBS) |
| FR-036 | 檔案瀏覽開始處理 | 資料存取 | Line 9000, EXEC CICS STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM) GTEQ (段落: 9000-READ-FORWARD) |
| FR-037 | 檔案瀏覽結束處理 | 資料存取 | Line 9000, EXEC CICS ENDBR FILE(LIT-CARD-FILE) (段落: 9000-READ-FORWARD-EXIT) |
| FR-038 | 逆向檔案瀏覽處理 | 資料存取 | Line 9100, EXEC CICS READPREV DATASET(LIT-CARD-FILE) INTO(CARD-RECORD) (段落: 9100-READ-BACKWARDS) |
| FR-039 | 數值轉換邏輯 | 處理邏輯 | Line 2220, MOVE CC-CARD-NUM-N TO CDEMO-CARD-NUM (段落: 2220-EDIT-CARD) |
| FR-040 | 日期時間格式轉換 | 處理邏輯 | Line 1100, MOVE WS-CURDATE-MONTH TO WS-CURDATE-MM (段落: 1100-SCREEN-INIT) |
| FR-041 | 選擇動作字串計數 | 處理邏輯 | Line 2250, INSPECT WS-EDIT-SELECT-FLAGS TALLYING I FOR ALL 'S' ALL 'U' (段落: 2250-EDIT-ARRAY) |
| FR-042 | 錯誤旗標字串替換 | 處理邏輯 | Line 2250, INSPECT WS-EDIT-SELECT-ERROR-FLAGS REPLACING ALL 'S' BY '1' ALL 'U' BY '1' (段落: 2250-EDIT-ARRAY) |
| FR-043 | 逆向瀏覽計數器初始化 | 處理邏輯 | Line 9100, COMPUTE WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES + 1 END-COMPUTE (段落: 9100-READ-BACKWARDS) |
| FR-044 | 系統日期時間取得 | 處理邏輯 | Line 1100, EXEC CICS ASKTIME ABSTIME(WS-ABS-TIME) (段落: 1100-SCREEN-INIT) |
| FR-045 | 檔案瀏覽開始處理 | 資料存取 | Line 9000, EXEC CICS STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM) GTEQ (段落: 9000-READ-FORWARD) |
| FR-046 | 檔案瀏覽結束處理 | 資料存取 | Line 9000, EXEC CICS ENDBR FILE(LIT-CARD-FILE) (段落: 9000-READ-FORWARD-EXIT) |
| FR-047 | 逆向檔案瀏覽開始 | 資料存取 | Line 9100, EXEC CICS STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM) GTEQ (段落: 9100-READ-BACKWARDS) |
| FR-048 | 逆向檔案瀏覽結束 | 資料存取 | Line 9100, EXEC CICS ENDBR FILE(LIT-CARD-FILE) (段落: 9100-READ-BACKWARDS-EXIT) |
| FR-049 | 日期格式轉換處理 | 處理邏輯 | Line 1100, MOVE WS-CURDATE-MONTH TO WS-CURDATE-MM, MOVE WS-CURDATE-DAY TO WS-CURDATE-DD (段落: 1100-SCREEN-INIT) |
| FR-050 | 時間格式轉換處理 | 處理邏輯 | Line 1100, MOVE WS-CURTIME-HOURS TO WS-CURTIME-HH, MOVE WS-CURTIME-MINUTE TO WS-CURTIME-MM (段落: 1100-SCREEN-INIT) |

---
##### 3. 流程與邏輯

**處理步驟**：

1. **程式初始化** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化程式狀態
   - 處理：INITIALIZE CARDDEMO-COMMAREA, WS-THIS-PROGCOMMAREA

2. **COMMAREA 處理** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN > 0
   - 業務邏輯：流程控制 - 程式間資料傳遞
   - 處理：MOVE DFHCOMMAREA TO CARDDEMO-COMMAREA

3. **按鍵對應處理** (段落: YYYY-STORE-PFKEY)
   - 業務邏輯：流程控制 - 使用者操作識別
   - 處理：PERFORM YYYY-STORE-PFKEY

4. **畫面輸入接收** (段落: 2000-RECEIVE-MAP)
   - 條件：IF EIBCALEN > 0 AND CDEMO-FROM-PROGRAM EQUAL LIT-THISPGM
   - 業務邏輯：參數驗證 - 畫面資料接收
   - 處理：RECEIVE MAP(LIT-THISMAP) INTO(CCRDLIAI)

5. **輸入資料驗證** (段落: 2200-EDIT-INPUTS)
   - 業務邏輯：參數驗證 - 篩選條件格式檢查
   - 帳戶編號驗證：IF CC-ACCT-ID IS NOT NUMERIC
   - 卡號驗證：IF CC-CARD-NUM IS NOT NUMERIC
   - 選擇動作驗證：EVALUATE SELECT-OK(I)

6. **按鍵功能判斷** (段落: 0000-MAIN)
   - 業務邏輯：流程控制 - 功能分派
   - PF3：返回主選單
   - ENTER：執行查詢或轉向功能
   - PF7：上一頁
   - PF8：下一頁

7. **信用卡檔案瀏覽** (段落: 9000-READ-FORWARD)
   - 業務邏輯：資料存取 - 檔案順向瀏覽
   - 開始瀏覽：STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM)
   - 讀取記錄：READNEXT DATASET(LIT-CARD-FILE) INTO(CARD-RECORD)

8. **記錄篩選處理** (段落: 9500-FILTER-RECORDS)
   - 業務邏輯：處理邏輯 - 條件篩選
   - 帳戶篩選：IF CARD-ACCT-ID = CC-ACCT-ID
   - 卡號篩選：IF CARD-NUM = CC-CARD-NUM-N

9. **分頁控制** (段落: 9000-READ-FORWARD)
   - 業務邏輯：處理邏輯 - 畫面容量控制
   - 檢查：IF WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES (7筆)
   - 設定下頁指標：SET CA-NEXT-PAGE-EXISTS TO TRUE

10. **畫面資料準備** (段落: 1200-SCREEN-ARRAY-INIT)
    - 業務邏輯：處理邏輯 - 顯示資料組織
    - 填入資料：MOVE WS-ROW-ACCTNO(I) TO ACCTNO1O OF CCRDLIAO

11. **畫面輸出** (段落: 1500-SEND-SCREEN)
    - 業務邏輯：流程控制 - 畫面顯示
    - 處理：SEND MAP(LIT-THISMAP) FROM(CCRDLIAO) CURSOR ERASE

12. **程式轉向處理** (段落: 0000-MAIN)
    - 業務邏輯：流程控制 - 功能轉向
    - 詳細查詢：XCTL PROGRAM(LIT-CARDDTLPGM)
    - 更新作業：XCTL PROGRAM(LIT-CARDUPDPGM)
    - 主選單：XCTL PROGRAM(LIT-MENUPGM)

13. **程式返回處理** (段落: COMMON-RETURN)
    - 業務邏輯：流程控制 - 程式結束處理
    - 處理：EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA)

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 2200-EDIT-INPUTS)：
- **帳戶編號驗證**：
  - 空白檢查：IF CC-ACCT-ID EQUAL LOW-VALUES OR SPACES
  - 數值檢查：IF CC-ACCT-ID IS NOT NUMERIC → 錯誤訊息 'ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER'
  - 長度限制：必須為11位數字

- **卡號驗證**：
  - 空白檢查：IF CC-CARD-NUM EQUAL LOW-VALUES OR SPACES
  - 數值檢查：IF CC-CARD-NUM IS NOT NUMERIC → 錯誤訊息 'CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER'
  - 長度限制：必須為16位數字

- **選擇動作驗證**：
  - 有效值檢查：VALUES 'S', 'U' (S=查詢, U=更新)
  - 單一選擇限制：IF I > +1 → 錯誤訊息 'PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE'
  - 無效代碼：其他值 → 錯誤訊息 'INVALID ACTION CODE'

**核心邏輯** (段落: 9000-READ-FORWARD, 9500-FILTER-RECORDS)：
- **檔案瀏覽邏輯**：
  - 開始瀏覽：`STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM) GTEQ`
  - 順向讀取：`READNEXT DATASET(LIT-CARD-FILE) INTO(CARD-RECORD)`
  - 結束瀏覽：`ENDBR FILE(LIT-CARD-FILE)`

- **篩選邏輯**：
  - 帳戶篩選：`IF FLG-ACCTFILTER-ISVALID AND CARD-ACCT-ID = CC-ACCT-ID`
  - 卡號篩選：`IF FLG-CARDFILTER-ISVALID AND CARD-NUM = CC-CARD-NUM-N`
  - 排除邏輯：`SET WS-EXCLUDE-THIS-RECORD TO TRUE`

- **分頁邏輯**：
  - 畫面容量：`WS-MAX-SCREEN-LINES = 7`
  - 計數控制：`ADD 1 TO WS-SCRN-COUNTER`
  - 下頁檢查：檢查是否還有更多記錄

**資料邏輯** (段落: 9000-READ-FORWARD)：
- **檔案存取**：
  - 主檔案：CARDDAT (信用卡主檔)
  - 存取方式：KSDS 順序瀏覽
  - 主鍵：CARD-NUM (16位卡號)

- **資料轉換**：
  - 畫面陣列填入：`MOVE CARD-NUM TO WS-ROW-CARD-NUM(WS-SCRN-COUNTER)`
  - 帳戶編號：`MOVE CARD-ACCT-ID TO WS-ROW-ACCTNO(WS-SCRN-COUNTER)`
  - 卡片狀態：`MOVE CARD-ACTIVE-STATUS TO WS-ROW-CARD-STATUS(WS-SCRN-COUNTER)`

**控制邏輯** (段落: 0000-MAIN)：
- **按鍵處理**：
  - PF3：`XCTL PROGRAM(LIT-MENUPGM)` 返回主選單
  - ENTER + S：`XCTL PROGRAM(LIT-CARDDTLPGM)` 轉向詳細查詢
  - ENTER + U：`XCTL PROGRAM(LIT-CARDUPDPGM)` 轉向更新作業
  - PF7：上一頁瀏覽
  - PF8：下一頁瀏覽

- **分頁控制**：
  - 首頁判斷：`CA-FIRST-PAGE`
  - 末頁判斷：`CA-LAST-PAGE-SHOWN`
  - 下頁存在：`CA-NEXT-PAGE-EXISTS`

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COCRDLIC as COCRDLIC<br/>信用卡清單
    participant CARDDAT as CARDDAT<br/>信用卡檔案
    participant COCRDSLC as COCRDSLC<br/>信用卡查詢
    participant COCRDUPC as COCRDUPC<br/>信用卡更新

    User->>COCRDLIC: 輸入篩選條件
    COCRDLIC->>COCRDLIC: 驗證輸入格式 (2200-EDIT-INPUTS)
    
    alt 格式錯誤
        COCRDLIC->>User: 顯示錯誤訊息
    else 格式正確
        COCRDLIC->>CARDDAT: STARTBR (9000-READ-FORWARD)
        
        loop 讀取記錄直到畫面滿或檔案結束
            CARDDAT->>COCRDLIC: READNEXT 信用卡記錄
            COCRDLIC->>COCRDLIC: 篩選記錄 (9500-FILTER-RECORDS)
            
            alt 符合篩選條件
                COCRDLIC->>COCRDLIC: 加入畫面陣列
                COCRDLIC->>COCRDLIC: 檢查畫面容量 (7筆)
            else 不符合條件
                COCRDLIC->>COCRDLIC: 跳過此記錄
            end
        end
        
        COCRDLIC->>CARDDAT: ENDBR 結束瀏覽
        COCRDLIC->>User: 顯示信用卡清單
        
        User->>COCRDLIC: 選擇動作 (S/U) + ENTER
        
        alt 選擇查詢 (S)
            COCRDLIC->>COCRDSLC: XCTL 轉向查詢程式
            COCRDSLC->>User: 顯示信用卡詳細資料
        else 選擇更新 (U)
            COCRDLIC->>COCRDUPC: XCTL 轉向更新程式
            COCRDUPC->>User: 顯示信用卡更新畫面
        else PF7 上一頁
            COCRDLIC->>COCRDLIC: 執行逆向瀏覽 (9100-READ-BACKWARDS)
            COCRDLIC->>User: 顯示上一頁資料
        else PF8 下一頁
            COCRDLIC->>COCRDLIC: 繼續順向瀏覽
            COCRDLIC->>User: 顯示下一頁資料
        end
    end
```

---
##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCTSIDI | PIC X(11) | BMS Map | COCRDLI.CPY | N | 帳戶編號篩選條件 |
| CARDSIDI | PIC X(16) | BMS Map | COCRDLI.CPY | N | 卡號篩選條件 |
| CRDSEL1I-CRDSEL7I | PIC X(1) | BMS Map | COCRDLI.CPY | N | 選擇動作代碼 (S=查詢, U=更新) |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO | PIC X(4) | BMS Map | COCRDLI.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COCRDLI.CPY | 程式名稱顯示 |
| CURDATEO | PIC X(8) | BMS Map | COCRDLI.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COCRDLI.CPY | 當前時間顯示 |
| PAGENOO | PIC X(3) | BMS Map | COCRDLI.CPY | 頁碼顯示 |
| ACCTSIDO | PIC X(11) | BMS Map | COCRDLI.CPY | 帳戶編號篩選條件回顯 |
| CARDSIDO | PIC X(16) | BMS Map | COCRDLI.CPY | 卡號篩選條件回顯 |
| ACCTNO1O-ACCTNO7O | PIC X(11) | BMS Map | COCRDLI.CPY | 帳戶編號清單 |
| CRDNUM1O-CRDNUM7O | PIC X(16) | BMS Map | COCRDLI.CPY | 信用卡號清單 |
| CRDSTS1O-CRDSTS7O | PIC X(1) | BMS Map | COCRDLI.CPY | 信用卡狀態清單 |
| INFOMSGO | PIC X(45) | BMS Map | COCRDLI.CPY | 資訊訊息顯示 |
| ERRMSGO | PIC X(78) | BMS Map | COCRDLI.CPY | 錯誤訊息顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| LIT-THISPGM | PIC X(8) | 'COCRDLIC' | 程式名稱識別 |
| LIT-THISTRANID | PIC X(4) | 'CCLI' | 交易代碼識別 |
| LIT-THISMAPSET | PIC X(7) | 'COCRDLI' | 畫面集合名稱 |
| LIT-THISMAP | PIC X(7) | 'CCRDLIA' | 畫面名稱 |
| LIT-CARD-FILE | PIC X(8) | 'CARDDAT' | 信用卡檔案名稱 |
| WS-MAX-SCREEN-LINES | PIC S9(4) COMP | 7 | 畫面最大顯示筆數 |
| WS-SCRN-COUNTER | PIC S9(4) COMP | 0 | 畫面記錄計數器 |
| WS-CARD-RID-CARDNUM | PIC X(16) | - | 檔案瀏覽起始鍵值 |
| WS-CA-SCREEN-NUM | PIC 9(1) | - | 目前頁碼 |
| WS-CA-FIRST-CARD-NUM | PIC X(16) | - | 首筆記錄卡號 |
| WS-CA-LAST-CARD-NUM | PIC X(16) | - | 末筆記錄卡號 |
| I-SELECTED | PIC S9(4) COMP | 0 | 選中的記錄索引 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | CARD-RECORD | KSDS 瀏覽 | 信用卡主檔案瀏覽 |

**CARDDAT 記錄結構** (來源: CVACT02Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CARD-NUM | PIC X(16) | 信用卡號 (主鍵) |
| CARD-ACCT-ID | PIC 9(11) | 所屬帳戶編號 |
| CARD-CVV-CD | PIC 9(03) | CVV 安全碼 |
| CARD-EMBOSSED-NAME | PIC X(50) | 卡片壓印姓名 |
| CARD-EXPIRAION-DATE | PIC X(10) | 卡片到期日 |
| CARD-ACTIVE-STATUS | PIC X(01) | 卡片狀態 (Y=啟用, N=停用) |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳戶編號篩選條件必須為11位數字 | 段落: 2210-EDIT-ACCOUNT |
| BC-002 | 卡號篩選條件必須為16位數字 | 段落: 2220-EDIT-CARD |
| BC-003 | 選擇動作代碼限定值 (S/U) | 段落: 2250-EDIT-ARRAY |
| BC-004 | 每頁最多顯示7筆記錄 | 段落: 9000-READ-FORWARD |
| BC-005 | 同時只能選擇一筆記錄進行操作 | 段落: 2250-EDIT-ARRAY |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳戶編號格式錯誤 | ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 2210-EDIT-ACCOUNT |
| 卡號格式錯誤 | CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER | 停留原畫面顯示錯誤訊息 | 段落: 2220-EDIT-CARD |
| 選擇多筆記錄 | PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE | 停留原畫面顯示錯誤訊息 | 段落: 2250-EDIT-ARRAY |
| 無效動作代碼 | INVALID ACTION CODE | 停留原畫面顯示錯誤訊息 | 段落: 2250-EDIT-ARRAY |
| 已在首頁按PF7 | NO PREVIOUS PAGES TO DISPLAY | 停留原畫面顯示錯誤訊息 | 段落: 1400-SETUP-MESSAGE |
| 已在末頁按PF8 | NO MORE PAGES TO DISPLAY | 停留原畫面顯示錯誤訊息 | 段落: 1400-SETUP-MESSAGE |
| 查詢無記錄 | NO RECORDS TO SHOW | 停留原畫面顯示錯誤訊息 | 段落: 9000-READ-FORWARD |
| 檔案讀取錯誤 | File Error:read on CARDDAT returned RESP xxx,RESP2 yyy | 停留原畫面顯示錯誤訊息 | 段落: 9000-READ-FORWARD |
| 無更多記錄 | NO MORE RECORDS TO SHOW | 停留原畫面顯示錯誤訊息 | 段落: 9000-READ-FORWARD |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | CSSTRPFY.CPY | PF鍵處理共用程式 (按鍵功能對應處理) |
| Copybook | COCRDLI.CPY | BMS Map 定義 (信用卡清單畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CVACT02Y.CPY | 信用卡檔案記錄結構 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSUSR01Y.CPY | 使用者資料結構 (權限控制) |
| Copybook | CVCRD01Y.CPY | 信用卡相關工作變數定義 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF7, PF8 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | CARDDAT | 信用卡主檔案 (STARTBR, READNEXT, READPREV, ENDBR) |
| 檔案 | CARDAIX  | 信用卡替代索引檔案 (備用檔案路徑定義) |
| 程式 | COMEN01C | 主選單程式 (XCTL 目標程式) |
| 程式 | COCRDSLC | 信用卡詳細查詢程式 (XCTL 目標程式) |
| 程式 | COCRDUPC | 信用卡更新程式 (XCTL 目標程式) |
| BMS Map | CCRDLIA | 信用卡清單畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2025-12-25  
**最後更新日期**: 2025-12-25  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COCRDLIC.cbl (主程式)
- COCRDLI.CPY (BMS Map)
- CVACT02Y.CPY (信用卡檔案記錄)
- CVACT03Y.CPY (卡片交叉參照檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)

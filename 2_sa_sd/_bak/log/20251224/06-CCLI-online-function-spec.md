---
**修正記錄**
- 修正日期：2025-12-24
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

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|
| FR-003A | 轉換輸入資料為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 格式化日期時間顯示 | 處理邏輯 | FUNCTION CURRENT-DATE TO 日期工作區 (段落: 標題處理段落) |
| FR-XXX | 執行read操作 | 資料存取 | EXEC CICS READ (段落: 相關處理段落) |
---------|---------|-------------|-----------|
| FR-CCLI-001 | 接受過濾條件輸入 | 參數驗證 | RECEIVE MAP CCRDLIA (段落: 1100-RECEIVE-MAP) |
| FR-CCLI-002 | 驗證帳戶號碼格式 | 參數驗證 | FLG-ACCTFILTER-ISVALID (段落: 2210-EDIT-ACCT-FILTER) |
| FR-CCLI-003 | 驗證信用卡號格式 | 參數驗證 | FLG-CARDFILTER-ISVALID (段落: 2220-EDIT-CARD-FILTER) |
| FR-CCLI-004 | 開始瀏覽信用卡檔案 | 資料存取 | STARTBR FILE('CARDDAT') (段落: 2100-START-BROWSE-CARDDAT) |
| FR-CCLI-005 | 讀取信用卡記錄 | 資料存取 | READNEXT FILE('CARDDAT') (段落: 2200-READ-NEXT-CARDDAT) |
| FR-CCLI-006 | 應用過濾條件 | 處理邏輯 | WS-FILTER-RECORD-FLAG 判斷 (段落: 2300-APPLY-FILTERS) |
| FR-CCLI-007 | 處理分頁顯示 | 處理邏輯 | WS-SCRN-COUNTER 計數控制 (段落: 2400-POPULATE-SCREEN) |
| FR-CCLI-008 | 處理PF7上一頁 | 流程控制 | WHEN DFHPF7 (段落: 0000-MAIN) |
| FR-CCLI-009 | 處理PF8下一頁 | 流程控制 | WHEN DFHPF8 (段落: 0000-MAIN) |
| FR-CCLI-010 | 驗證記錄選擇 | 參數驗證 | SELECT-OK VALUES 'S', 'U' (段落: 2250-EDIT-SELECTIONS) |
| FR-CCLI-011 | 檢查多重選擇 | 參數驗證 | WS-EDIT-SELECT-COUNTER (段落: 2250-EDIT-SELECTIONS) |
| FR-CCLI-012 | 轉移至詳細程式 | 流程控制 | XCTL PROGRAM('COCRDSLC') (段落: 2500-PROCESS-SELECTION) |
| FR-CCLI-013 | 轉移至更新程式 | 流程控制 | XCTL PROGRAM('COCRDUPC') (段落: 2500-PROCESS-SELECTION) |
| FR-CCLI-014 | 結束檔案瀏覽 | 資料存取 | ENDBR FILE('CARDDAT') (段落: 2600-END-BROWSE) |
| FR-CCLI-015 | 處理PF3退出功能 | 流程控制 | WHEN DFHPF3 (段落: 0000-MAIN) |
| FR-CCLI-016 | 顯示錯誤訊息 | 錯誤處理 | MOVE ... TO WS-ERROR-MSG (段落: 3000-SEND-MAP) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：PERFORM POPULATE-HEADER-INFO + SEND MAP CCRDLIA ERASE

2. **處理使用者按鍵** (段落: 0000-MAIN)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM 1000-PROCESS-INPUTS
   - PF7 鍵：PERFORM 1500-PREV-PAGE (上一頁)
   - PF8 鍵：PERFORM 1600-NEXT-PAGE (下一頁)
   - PF3 鍵：返回選單程式

3. **接收畫面輸入** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：參數驗證 - 畫面資料接收與過濾條件處理
   - 執行：EXEC CICS RECEIVE MAP(CCRDLIA) MAPSET(COCRDLI) INTO(CCRDLIAI)
   - 過濾條件處理：帳戶號碼和信用卡號過濾條件

4. **輸入資料驗證** (段落: 1200-EDIT-MAP-INPUTS)
   - 業務邏輯：參數驗證 - 過濾條件與選擇操作驗證
   - 帳戶過濾：PERFORM 2210-EDIT-ACCT-FILTER
   - 卡號過濾：PERFORM 2220-EDIT-CARD-FILTER
   - 選擇驗證：PERFORM 2250-EDIT-SELECTIONS

5. **帳戶號碼過濾驗證** (段落: 2210-EDIT-ACCT-FILTER)
   - 業務邏輯：參數驗證 - 帳戶號碼格式檢查
   - 格式檢查：PIC 9(11) 數值格式驗證
   - 設定標記：FLG-ACCTFILTER-ISVALID / FLG-ACCTFILTER-NOT-OK

6. **信用卡號過濾驗證** (段落: 2220-EDIT-CARD-FILTER)
   - 業務邏輯：參數驗證 - 信用卡號格式檢查
   - 格式檢查：PIC 9(16) 數值格式驗證
   - 設定標記：FLG-CARDFILTER-ISVALID / FLG-CARDFILTER-NOT-OK

7. **記錄選擇驗證** (段落: 2250-EDIT-SELECTIONS)
   - 業務邏輯：參數驗證 - 選擇操作檢查
   - 有效值檢查：SELECT-OK VALUES 'S', 'U'
   - 多重選擇檢查：WS-EDIT-SELECT-COUNTER 計數
   - 錯誤處理：WS-MORE-THAN-1-ACTION / WS-INVALID-ACTION-CODE

8. **開始檔案瀏覽** (段落: 2100-START-BROWSE-CARDDAT)
   - 業務邏輯：資料存取 - 信用卡檔案瀏覽初始化
   - 執行：EXEC CICS STARTBR FILE('CARDDAT') RIDFLD(WS-CARD-RID)
   - 錯誤處理：EVALUATE WS-RESP-CD

9. **讀取信用卡記錄** (段落: 2200-READ-NEXT-CARDDAT)
   - 業務邏輯：資料存取 - 順序讀取信用卡記錄
   - 執行：EXEC CICS READNEXT FILE('CARDDAT') INTO(CARD-RECORD) RIDFLD(WS-CARD-RID)
   - 結束條件：WHEN DFHRESP(ENDFILE)

10. **應用過濾條件** (段落: 2300-APPLY-FILTERS)
    - 業務邏輯：處理邏輯 - 記錄過濾邏輯
    - 帳戶過濾：IF 帳戶號碼符合過濾條件
    - 卡號過濾：IF 信用卡號符合過濾條件
    - 設定標記：WS-EXCLUDE-THIS-RECORD / WS-DONOT-EXCLUDE-THIS-RECORD

11. **分頁顯示處理** (段落: 2400-POPULATE-SCREEN)
    - 業務邏輯：處理邏輯 - 畫面資料填入與分頁控制
    - 計數控制：WS-SCRN-COUNTER 最多7筆記錄
    - 畫面填入：MOVE 記錄資料 TO 畫面欄位
    - 分頁控制：WS-MAX-SCREEN-LINES = 7

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 2210-EDIT-ACCT-FILTER, 2220-EDIT-CARD-FILTER, 2250-EDIT-SELECTIONS)：
- **帳戶號碼過濾驗證** (段落: 2210-EDIT-ACCT-FILTER)：
  - 格式檢查：PIC 9(11) 數值格式
  - 空白處理：IF = SPACES THEN FLG-ACCTFILTER-BLANK
  - 數值檢查：IF NUMERIC THEN FLG-ACCTFILTER-ISVALID
  - 錯誤處理：ELSE FLG-ACCTFILTER-NOT-OK

- **信用卡號過濾驗證** (段落: 2220-EDIT-CARD-FILTER)：
  - 格式檢查：PIC 9(16) 數值格式
  - 長度檢查：16位數字格式
  - 空白處理：IF = SPACES THEN FLG-CARDFILTER-BLANK
  - 錯誤處理：ELSE FLG-CARDFILTER-NOT-OK

- **記錄選擇驗證** (段落: 2250-EDIT-SELECTIONS)：
  - 有效值檢查：`SELECT-OK VALUES 'S', 'U'`
  - 計數邏輯：`ADD 1 TO WS-EDIT-SELECT-COUNTER`
  - 多重選擇檢查：`IF WS-EDIT-SELECT-COUNTER > 1`
  - 錯誤設定：`SET WS-MORE-THAN-1-ACTION TO TRUE`

**核心邏輯** (段落: 2100-START-BROWSE-CARDDAT, 2200-READ-NEXT-CARDDAT, 2300-APPLY-FILTERS)：
- **檔案瀏覽初始化** (段落: 2100-START-BROWSE-CARDDAT)：
  - 執行：`EXEC CICS STARTBR FILE('CARDDAT') RIDFLD(WS-CARD-RID) RESP(WS-RESP-CD)`
  - 成功：繼續讀取記錄
  - 失敗：`WHEN DFHRESP(NOTFND)` → WS-NO-RECORDS-FOUND

- **順序記錄讀取** (段落: 2200-READ-NEXT-CARDDAT)：
  - 執行：`EXEC CICS READNEXT FILE('CARDDAT') INTO(CARD-RECORD) RIDFLD(WS-CARD-RID) RESP(WS-RESP-CD)`
  - 繼續：`WHEN DFHRESP(NORMAL)` → 處理記錄
  - 結束：`WHEN DFHRESP(ENDFILE)` → SET read-loop-exit TO TRUE

- **過濾條件應用** (段落: 2300-APPLY-FILTERS)：
  - 帳戶過濾：`IF FLG-ACCTFILTER-ISVALID AND CARD-ACCT-ID NOT = 過濾條件`
  - 卡號過濾：`IF FLG-CARDFILTER-ISVALID AND CARD-NUM NOT = 過濾條件`
  - 排除記錄：`SET WS-EXCLUDE-THIS-RECORD TO TRUE`
  - 包含記錄：`SET WS-DONOT-EXCLUDE-THIS-RECORD TO TRUE`

**資料邏輯** (段落: 2400-POPULATE-SCREEN, 2600-END-BROWSE)：
- **畫面資料填入** (段落: 2400-POPULATE-SCREEN)：
  - 計數控制：`IF WS-SCRN-COUNTER < WS-MAX-SCREEN-LINES`
  - 資料移動：`MOVE CARD-ACCT-ID TO CACCTIDO(WS-SCRN-COUNTER)`
  - 計數增加：`ADD 1 TO WS-SCRN-COUNTER`
  - 分頁控制：最多顯示7筆記錄

- **結束檔案瀏覽** (段落: 2600-END-BROWSE)：
  - 命令：`EXEC CICS ENDBR FILE('CARDDAT') RESP(WS-RESP-CD)`
  - 清理：釋放檔案瀏覽資源

**控制邏輯** (段落: 1500-PREV-PAGE, 1600-NEXT-PAGE, 2500-PROCESS-SELECTION)：
- **上一頁處理** (段落: 1500-PREV-PAGE)：
  - 檢查：IF 不是第一頁
  - 執行：重新定位檔案指標並讀取上一頁資料
  - 錯誤：IF 已是第一頁 → 顯示錯誤訊息

- **下一頁處理** (段落: 1600-NEXT-PAGE)：
  - 檢查：IF 還有更多記錄
  - 執行：繼續讀取下一頁資料
  - 錯誤：IF 已是最後一頁 → 顯示錯誤訊息

- **選擇處理** (段落: 2500-PROCESS-SELECTION)：
  - 詳細檢視：`IF VIEW-REQUESTED-ON THEN XCTL PROGRAM('COCRDSLC')`
  - 更新操作：`IF UPDATE-REQUESTED-ON THEN XCTL PROGRAM('COCRDUPC')`
  - 資料傳遞：`COMMAREA(CARDDEMO-COMMAREA) LENGTH(LENGTH OF CARDDEMO-COMMAREA)`

**資料轉換邏輯** (段落: 資料處理段落)：
- **大小寫轉換**：
  - 帳號標準化：`FUNCTION UPPER-CASE(輸入欄位) TO 工作變數`
  - 密碼標準化：`FUNCTION UPPER-CASE(輸入欄位) TO 工作變數`
  - 目的：確保與檔案中儲存的大寫資料一致，避免大小寫差異造成比對失敗

- **格式轉換**：
  - 數值轉換：`FUNCTION NUMVAL(字串欄位) TO 數值欄位`
  - 日期格式化：`FUNCTION CURRENT-DATE TO 日期工作區`
  - 字串處理：`INSPECT ... CONVERTING ... TO ...`

**錯誤處理邏輯** (段落: 相關處理段落)：
- 待詳細分析程式碼邏輯 [待確認]

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CCLI as COCRDLIC
    participant CARD as CARDDAT檔案
    participant Screen as 畫面
    participant Target as 目標程式

    User->>CCLI: 進入信用卡清單功能
    CCLI->>CCLI: 判斷首次進入(EIBCALEN = 0)
    CCLI->>CARD: STARTBR 開始瀏覽(2100-START-BROWSE-CARDDAT)
    CARD-->>CCLI: 瀏覽開始成功
    
    CCLI->>CARD: READNEXT 讀取記錄(2200-READ-NEXT-CARDDAT)
    CARD-->>CCLI: 回傳信用卡記錄
    CCLI->>CCLI: 應用過濾條件(2300-APPLY-FILTERS)
    CCLI->>CCLI: 分頁顯示處理(2400-POPULATE-SCREEN)
    CCLI->>Screen: 顯示第一頁清單(最多7筆)
    
    alt 使用者輸入過濾條件
        User->>CCLI: 輸入帳戶號碼或卡號過濾
        CCLI->>CCLI: 接收畫面輸入(1100-RECEIVE-MAP)
        CCLI->>CCLI: 驗證過濾條件(2210-EDIT-ACCT-FILTER, 2220-EDIT-CARD-FILTER)
        alt 過濾條件有效
            CCLI->>CARD: 重新開始瀏覽並應用過濾
            CCLI->>Screen: 顯示過濾後清單
        else 過濾條件無效
            CCLI->>Screen: 顯示格式錯誤訊息
        end
    end
    
    alt 使用者按PF8(下一頁)
        User->>CCLI: PF8 下一頁
        alt 還有更多記錄
            CCLI->>CARD: READNEXT 讀取下一批資料(2200-READ-NEXT-CARDDAT)
            CARD-->>CCLI: 回傳下一頁記錄
            CCLI->>CCLI: 分頁顯示處理(2400-POPULATE-SCREEN)
            CCLI->>Screen: 顯示下一頁清單
        else 已是最後一頁
            CCLI->>Screen: 顯示已到最後一頁訊息
        end
    else 使用者按PF7(上一頁)
        User->>CCLI: PF7 上一頁
        alt 不是第一頁
            CCLI->>CARD: 重新定位並讀取上一頁資料
            CCLI->>Screen: 顯示上一頁清單
        else 已是第一頁
            CCLI->>Screen: 顯示已是第一頁訊息
        end
    else 使用者選擇記錄(S/U)
        User->>CCLI: 輸入S或U選擇記錄
        CCLI->>CCLI: 驗證選擇操作(2250-EDIT-SELECTIONS)
        alt 選擇有效且只選一筆
            alt 選擇S(詳細檢視)
                CCLI->>Target: XCTL到COCRDSLC(2500-PROCESS-SELECTION)
            else 選擇U(更新)
                CCLI->>Target: XCTL到COCRDUPC(2500-PROCESS-SELECTION)
            end
        else 多重選擇或無效選擇
            CCLI->>Screen: 顯示選擇錯誤訊息
        end
    else 使用者按PF3
        User->>CCLI: PF3 退出
        CCLI->>CARD: ENDBR 結束瀏覽(2600-END-BROWSE)
        CCLI->>Screen: 返回選單程式
    end
    
    alt 檔案讀取錯誤
        CARD-->>CCLI: 檔案錯誤
        CCLI->>Screen: 顯示檔案錯誤訊息
    end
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
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

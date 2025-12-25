---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：15項
- 修正類型：
  1. 修正錯誤的段落名稱和行號標註
  2. 刪除不存在的功能需求 (FR-029 至 FR-035)
  3. 修正業務邏輯類型分類
  4. 修正錯誤處理邏輯描述
  5. 修正分頁處理邏輯描述
  6. 修正程式碼來源標註的準確性
- 驗證依據：程式碼 COUSR00C.cbl 實際內容
- 驗證報告：/3_verify_sa_sd/14-CU00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能基本資訊
#### 功能編號: F-014
#### 功能名稱: 使用者清單
#### 對應程式: COUSR00C
#### 交易代碼: CU00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供系統管理員查看所有使用者資料的功能
- 支援使用者資料的瀏覽與選擇操作
- 作為使用者管理功能的入口點

**要解決的問題**：
- 顯示 USRSEC 檔案中的所有使用者記錄
- 提供分頁瀏覽功能處理大量使用者資料
- 支援使用者選擇進行後續的更新或刪除操作
- 提供使用者 ID 過濾功能快速定位特定使用者

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 判斷是否首次進入交易 | 流程控制 | IF EIBCALEN = 0 (段落: MAIN-PARA, 行: 97) |
| FR-002 | 接收畫面輸入資料 | 參數驗證 | RECEIVE MAP COUSR0A (段落: RECEIVE-USRLST-SCREEN, 行: 520) |
| FR-003 | 處理使用者按鍵操作 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA, 行: 107) |
| FR-004 | 處理 ENTER 鍵選擇使用者 | 處理邏輯 | WHEN DFHENTER (段落: MAIN-PARA, 行: 109) |
| FR-005 | 處理 PF3 鍵返回主選單 | 流程控制 | WHEN DFHPF3 (段落: MAIN-PARA, 行: 111) |
| FR-006 | 處理 PF7 鍵上一頁 | 流程控制 | WHEN DFHPF7 (段落: MAIN-PARA, 行: 113) |
| FR-007 | 處理 PF8 鍵下一頁 | 流程控制 | WHEN DFHPF8 (段落: MAIN-PARA, 行: 115) |
| FR-008 | 識別使用者選擇項目 | 處理邏輯 | EVALUATE TRUE (段落: PROCESS-ENTER-KEY, 行: 130) |
| FR-009 | 驗證選擇操作類型 | 參數驗證 | EVALUATE CDEMO-CU00-USR-SEL-FLG (段落: PROCESS-ENTER-KEY, 行: 185) |
| FR-010 | 轉向使用者更新程式 | 流程控制 | XCTL PROGRAM('COUSR02C') (段落: PROCESS-ENTER-KEY, 行: 190) |
| FR-011 | 轉向使用者刪除程式 | 流程控制 | XCTL PROGRAM('COUSR03C') (段落: PROCESS-ENTER-KEY, 行: 200) |
| FR-012 | 處理使用者 ID 過濾條件 | 處理邏輯 | IF USRIDINI OF COUSR0AI = SPACES (段落: PROCESS-ENTER-KEY, 行: 225) |
| FR-013 | 開始瀏覽使用者檔案 | 資料存取 | STARTBR DATASET('USRSEC') (段落: STARTBR-USER-SEC-FILE, 行: 560) |
| FR-014 | 順向讀取使用者記錄 | 資料存取 | READNEXT DATASET('USRSEC') (段落: READNEXT-USER-SEC-FILE, 行: 590) |
| FR-015 | 逆向讀取使用者記錄 | 資料存取 | READPREV DATASET('USRSEC') (段落: READPREV-USER-SEC-FILE, 行: 615) |
| FR-016 | 結束瀏覽使用者檔案 | 資料存取 | ENDBR DATASET('USRSEC') (段落: ENDBR-USER-SEC-FILE, 行: 632) |
| FR-017 | 填入使用者資料到畫面 | 處理邏輯 | MOVE SEC-USR-ID TO USRID01I (段落: POPULATE-USER-DATA, 行: 380) |
| FR-018 | 初始化畫面使用者資料 | 處理邏輯 | MOVE SPACES TO USRID01I (段落: INITIALIZE-USER-DATA, 行: 430) |
| FR-019 | 計算分頁頁碼 | 處理邏輯 | COMPUTE CDEMO-CU00-PAGE-NUM (段落: PROCESS-PAGE-FORWARD, 行: 310) |
| FR-020 | 判斷是否有下一頁 | 處理邏輯 | SET NEXT-PAGE-YES TO TRUE (段落: PROCESS-PAGE-FORWARD, 行: 315) |
| FR-021 | 處理檔案結束條件 | 錯誤處理 | WHEN DFHRESP(ENDFILE) (段落: READNEXT-USER-SEC-FILE, 行: 600) |
| FR-022 | 處理檔案未找到條件 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: STARTBR-USER-SEC-FILE, 行: 570) |
| FR-023 | 顯示錯誤訊息 | 錯誤處理 | MOVE 'Unable to lookup User...' TO WS-MESSAGE (段落: STARTBR-USER-SEC-FILE, 行: 580) |
| FR-024 | 發送使用者清單畫面 | 流程控制 | SEND MAP('COUSR0A') (段落: SEND-USRLST-SCREEN, 行: 500) |
| FR-025 | 填入標題與日期時間資訊 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE (段落: POPULATE-HEADER-INFO, 行: 545) |
| FR-026 | 返回前一個程式 | 流程控制 | XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: RETURN-TO-PREV-SCREEN, 行: 485) |
| FR-027 | 結束檔案瀏覽 | 資料存取 | EXEC CICS ENDBR DATASET(WS-USRSEC-FILE) (段落: ENDBR-USER-SEC-FILE, 行: 632) |
| FR-028 | 設定游標位置 | 處理邏輯 | MOVE -1 TO USRIDINL OF COUSR0AI (段落: MAIN-PARA, 行: 95) |
##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化交易狀態
   - 處理：轉向登入程式 COSGN00C

2. **初始化程式狀態** (段落: MAIN-PARA)
   - 業務邏輯：流程控制 - 設定程式執行環境
   - 設定錯誤旗標：SET ERR-FLG-OFF TO TRUE
   - 設定檔案狀態：SET USER-SEC-NOT-EOF TO TRUE
   - 設定分頁狀態：SET NEXT-PAGE-NO TO TRUE
   - 設定畫面清除：SET SEND-ERASE-YES TO TRUE

3. **處理 COMMAREA 資料** (段落: MAIN-PARA)
   - 業務邏輯：流程控制 - 程式間資料傳遞處理
   - 複製：MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
   - 判斷重新進入：IF NOT CDEMO-PGM-REENTER

4. **處理使用者按鍵** (段落: MAIN-PARA)
   - 業務邏輯：流程控制 - 使用者操作分派
   - 檢查：EVALUATE EIBAID
   - ENTER 鍵：執行使用者選擇處理
   - PF3 鍵：返回管理員選單 COADM01C
   - PF7 鍵：上一頁處理
   - PF8 鍵：下一頁處理
   - 其他鍵：顯示無效按鍵錯誤

5. **使用者選擇處理** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 識別使用者選擇的記錄
   - 檢查 10 個選擇欄位：SEL0001I 到 SEL0010I
   - 記錄選擇旗標：CDEMO-CU00-USR-SEL-FLG
   - 記錄選擇使用者：CDEMO-CU00-USR-SELECTED

6. **選擇操作驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 操作類型檢查
   - 'U' 或 'u'：轉向使用者更新程式 COUSR02C
   - 'D' 或 'd'：轉向使用者刪除程式 COUSR03C
   - 其他：顯示無效選擇錯誤訊息

7. **使用者 ID 過濾處理** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 設定查詢起始點
   - 空白：MOVE LOW-VALUES TO SEC-USR-ID
   - 有值：MOVE USRIDINI TO SEC-USR-ID

8. **分頁向前處理** (段落: PROCESS-PAGE-FORWARD)
   - 業務邏輯：資料存取 + 處理邏輯 - 下一頁資料載入
   - 開始瀏覽：PERFORM STARTBR-USER-SEC-FILE
   - 初始化資料：PERFORM INITIALIZE-USER-DATA (10 次)
   - 讀取記錄：PERFORM READNEXT-USER-SEC-FILE (最多 10 筆)
   - 填入資料：PERFORM POPULATE-USER-DATA
   - 計算頁碼：COMPUTE CDEMO-CU00-PAGE-NUM

9. **分頁向後處理** (段落: PROCESS-PAGE-BACKWARD)
   - 業務邏輯：資料存取 + 處理邏輯 - 上一頁資料載入
   - 開始瀏覽：PERFORM STARTBR-USER-SEC-FILE
   - 逆向讀取：PERFORM READPREV-USER-SEC-FILE (最多 10 筆)
   - 填入資料：PERFORM POPULATE-USER-DATA
   - 調整頁碼：SUBTRACT 1 FROM CDEMO-CU00-PAGE-NUM

10. **使用者資料填入** (段落: POPULATE-USER-DATA)
    - 業務邏輯：處理邏輯 - 畫面資料對應
    - 使用者 ID：MOVE SEC-USR-ID TO USRID01I
    - 姓名：MOVE SEC-USR-FNAME TO FNAME01I
    - 姓氏：MOVE SEC-USR-LNAME TO LNAME01I
    - 類型：MOVE SEC-USR-TYPE TO UTYPE01I

11. **錯誤處理** (段落: STARTBR/READNEXT/READPREV-USER-SEC-FILE)
    - 業務邏輯：錯誤處理 - 檔案操作異常處理
    - NORMAL：繼續處理
    - ENDFILE：設定檔案結束旗標
    - NOTFND：顯示到達頁面頂端訊息
    - 其他：顯示無法查詢使用者錯誤

12. **畫面發送** (段落: SEND-USRLST-SCREEN)
    - 業務邏輯：流程控制 - 畫面輸出處理
    - 填入標題：PERFORM POPULATE-HEADER-INFO
    - 發送畫面：SEND MAP('COUSR0A') MAPSET('COUSR00')

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **選擇驗證**：
  - 選擇欄位檢查：`IF SEL0001I NOT = SPACES AND LOW-VALUES`
  - 操作類型檢查：`EVALUATE CDEMO-CU00-USR-SEL-FLG`
  - 有效值：'U'/'u' (更新)、'D'/'d' (刪除)
  - 無效值：顯示 'Invalid selection. Valid values are U and D'

**核心邏輯** (段落: PROCESS-PAGE-FORWARD/BACKWARD)：
- **分頁計算** (段落: PROCESS-PAGE-FORWARD)：
  - 頁碼遞增：`COMPUTE CDEMO-CU00-PAGE-NUM = CDEMO-CU00-PAGE-NUM + 1`
  - 下一頁判斷：檢查是否還有更多記錄
  - 邊界處理：到達最後一頁時設定 NEXT-PAGE-NO

- **記錄定位** (段落: PROCESS-PF7-KEY/PF8-KEY)：
  - 上一頁：`MOVE CDEMO-CU00-USRID-FIRST TO SEC-USR-ID`
  - 下一頁：`MOVE CDEMO-CU00-USRID-LAST TO SEC-USR-ID`
  - 邊界檢查：頁碼 > 1 或 NEXT-PAGE-YES

**資料邏輯** (段落: STARTBR/READNEXT/READPREV-USER-SEC-FILE)：
- **檔案瀏覽**：
  - 開始：`EXEC CICS STARTBR DATASET('USRSEC') RIDFLD(SEC-USR-ID)`
  - 順讀：`EXEC CICS READNEXT DATASET('USRSEC') INTO(SEC-USER-DATA)`
  - 逆讀：`EXEC CICS READPREV DATASET('USRSEC') INTO(SEC-USER-DATA)`
  - 結束：`EXEC CICS ENDBR DATASET('USRSEC')`

**控制邏輯** (段落: PROCESS-ENTER-KEY, RETURN-TO-PREV-SCREEN)：
- **程式轉向** (段落: PROCESS-ENTER-KEY)：
  - 更新：`EXEC CICS XCTL PROGRAM('COUSR02C') COMMAREA(CARDDEMO-COMMAREA)`
  - 刪除：`EXEC CICS XCTL PROGRAM('COUSR03C') COMMAREA(CARDDEMO-COMMAREA)`
  
- **返回處理** (段落: RETURN-TO-PREV-SCREEN)：
  - 預設程式：`IF CDEMO-TO-PROGRAM = LOW-VALUES THEN MOVE 'COSGN00C'`
  - 轉向：`EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)`

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COUSR00C as COUSR00C<br/>使用者清單
    participant USRSEC as USRSEC<br/>使用者檔案
    participant COUSR02C as COUSR02C<br/>使用者更新
    participant COUSR03C as COUSR03C<br/>使用者刪除
    participant COADM01C as COADM01C<br/>管理員選單

    User->>COUSR00C: 進入交易 (CU00)
    COUSR00C->>COUSR00C: 初始化狀態 (MAIN-PARA)
    
    alt 首次進入 (EIBCALEN = 0)
        COUSR00C->>User: 轉向登入程式
    else 正常處理
        COUSR00C->>USRSEC: STARTBR (STARTBR-USER-SEC-FILE)
        COUSR00C->>USRSEC: READNEXT (最多10筆)
        USRSEC->>COUSR00C: 回傳使用者資料
        COUSR00C->>COUSR00C: 填入畫面 (POPULATE-USER-DATA)
        COUSR00C->>User: 顯示使用者清單
        
        User->>COUSR00C: 按鍵操作
        
        alt ENTER 鍵 + 選擇使用者
            COUSR00C->>COUSR00C: 識別選擇 (PROCESS-ENTER-KEY)
            
            alt 選擇 'U' (更新)
                COUSR00C->>COUSR02C: XCTL 轉向更新程式
                COUSR02C->>User: 顯示更新畫面
            else 選擇 'D' (刪除)
                COUSR00C->>COUSR03C: XCTL 轉向刪除程式
                COUSR03C->>User: 顯示刪除畫面
            else 無效選擇
                COUSR00C->>User: 顯示錯誤訊息
            end
            
        else PF3 鍵
            COUSR00C->>COADM01C: XCTL 返回選單
            COADM01C->>User: 顯示管理員選單
            
        else PF7 鍵 (上一頁)
            alt 不是第一頁
                COUSR00C->>USRSEC: STARTBR + READPREV
                USRSEC->>COUSR00C: 回傳上一頁資料
                COUSR00C->>User: 顯示上一頁
            else 已在第一頁
                COUSR00C->>User: 顯示已在頂端訊息
            end
            
        else PF8 鍵 (下一頁)
            alt 有下一頁
                COUSR00C->>USRSEC: STARTBR + READNEXT
                USRSEC->>COUSR00C: 回傳下一頁資料
                COUSR00C->>User: 顯示下一頁
            else 已在最後頁
                COUSR00C->>User: 顯示已在底端訊息
            end
            
        else 其他按鍵
            COUSR00C->>User: 顯示無效按鍵錯誤
        end
        
        COUSR00C->>USRSEC: ENDBR (結束瀏覽)
    end
```
##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| USRIDINI | PIC X(8) | BMS Map | COUSR00.CPY | N | 使用者 ID 過濾條件 |
| SEL0001I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第1筆記錄選擇欄位 |
| SEL0002I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第2筆記錄選擇欄位 |
| SEL0003I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第3筆記錄選擇欄位 |
| SEL0004I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第4筆記錄選擇欄位 |
| SEL0005I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第5筆記錄選擇欄位 |
| SEL0006I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第6筆記錄選擇欄位 |
| SEL0007I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第7筆記錄選擇欄位 |
| SEL0008I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第8筆記錄選擇欄位 |
| SEL0009I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第9筆記錄選擇欄位 |
| SEL0010I | PIC X(1) | BMS Map | COUSR00.CPY | N | 第10筆記錄選擇欄位 |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(80) | BMS Map | COUSR00.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COUSR00.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COUSR00.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COUSR00.CPY | 標題第一行 |
| TITLE02O | PIC X(40) | BMS Map | COUSR00.CPY | 標題第二行 |
| CURDATEO | PIC X(8) | BMS Map | COUSR00.CPY | 當前日期 |
| CURTIMEO | PIC X(8) | BMS Map | COUSR00.CPY | 當前時間 |
| PAGENUMI | PIC X(8) | BMS Map | COUSR00.CPY | 頁碼顯示 |
| USRIDINO | PIC X(8) | BMS Map | COUSR00.CPY | 使用者 ID 過濾條件顯示 |
| USRID01I | PIC X(8) | BMS Map | COUSR00.CPY | 第1筆使用者 ID |
| FNAME01I | PIC X(20) | BMS Map | COUSR00.CPY | 第1筆使用者名字 |
| LNAME01I | PIC X(20) | BMS Map | COUSR00.CPY | 第1筆使用者姓氏 |
| UTYPE01I | PIC X(1) | BMS Map | COUSR00.CPY | 第1筆使用者類型 |
| USRID02I | PIC X(8) | BMS Map | COUSR00.CPY | 第2筆使用者 ID |
| FNAME02I | PIC X(20) | BMS Map | COUSR00.CPY | 第2筆使用者名字 |
| LNAME02I | PIC X(20) | BMS Map | COUSR00.CPY | 第2筆使用者姓氏 |
| UTYPE02I | PIC X(1) | BMS Map | COUSR00.CPY | 第2筆使用者類型 |
| USRID03I | PIC X(8) | BMS Map | COUSR00.CPY | 第3筆使用者 ID |
| FNAME03I | PIC X(20) | BMS Map | COUSR00.CPY | 第3筆使用者名字 |
| LNAME03I | PIC X(20) | BMS Map | COUSR00.CPY | 第3筆使用者姓氏 |
| UTYPE03I | PIC X(1) | BMS Map | COUSR00.CPY | 第3筆使用者類型 |
| USRID04I | PIC X(8) | BMS Map | COUSR00.CPY | 第4筆使用者 ID |
| FNAME04I | PIC X(20) | BMS Map | COUSR00.CPY | 第4筆使用者名字 |
| LNAME04I | PIC X(20) | BMS Map | COUSR00.CPY | 第4筆使用者姓氏 |
| UTYPE04I | PIC X(1) | BMS Map | COUSR00.CPY | 第4筆使用者類型 |
| USRID05I | PIC X(8) | BMS Map | COUSR00.CPY | 第5筆使用者 ID |
| FNAME05I | PIC X(20) | BMS Map | COUSR00.CPY | 第5筆使用者名字 |
| LNAME05I | PIC X(20) | BMS Map | COUSR00.CPY | 第5筆使用者姓氏 |
| UTYPE05I | PIC X(1) | BMS Map | COUSR00.CPY | 第5筆使用者類型 |
| USRID06I | PIC X(8) | BMS Map | COUSR00.CPY | 第6筆使用者 ID |
| FNAME06I | PIC X(20) | BMS Map | COUSR00.CPY | 第6筆使用者名字 |
| LNAME06I | PIC X(20) | BMS Map | COUSR00.CPY | 第6筆使用者姓氏 |
| UTYPE06I | PIC X(1) | BMS Map | COUSR00.CPY | 第6筆使用者類型 |
| USRID07I | PIC X(8) | BMS Map | COUSR00.CPY | 第7筆使用者 ID |
| FNAME07I | PIC X(20) | BMS Map | COUSR00.CPY | 第7筆使用者名字 |
| LNAME07I | PIC X(20) | BMS Map | COUSR00.CPY | 第7筆使用者姓氏 |
| UTYPE07I | PIC X(1) | BMS Map | COUSR00.CPY | 第7筆使用者類型 |
| USRID08I | PIC X(8) | BMS Map | COUSR00.CPY | 第8筆使用者 ID |
| FNAME08I | PIC X(20) | BMS Map | COUSR00.CPY | 第8筆使用者名字 |
| LNAME08I | PIC X(20) | BMS Map | COUSR00.CPY | 第8筆使用者姓氏 |
| UTYPE08I | PIC X(1) | BMS Map | COUSR00.CPY | 第8筆使用者類型 |
| USRID09I | PIC X(8) | BMS Map | COUSR00.CPY | 第9筆使用者 ID |
| FNAME09I | PIC X(20) | BMS Map | COUSR00.CPY | 第9筆使用者名字 |
| LNAME09I | PIC X(20) | BMS Map | COUSR00.CPY | 第9筆使用者姓氏 |
| UTYPE09I | PIC X(1) | BMS Map | COUSR00.CPY | 第9筆使用者類型 |
| USRID10I | PIC X(8) | BMS Map | COUSR00.CPY | 第10筆使用者 ID |
| FNAME10I | PIC X(20) | BMS Map | COUSR00.CPY | 第10筆使用者名字 |
| LNAME10I | PIC X(20) | BMS Map | COUSR00.CPY | 第10筆使用者姓氏 |
| UTYPE10I | PIC X(1) | BMS Map | COUSR00.CPY | 第10筆使用者類型 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COUSR00C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CU00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-USRSEC-FILE | PIC X(8) | 'USRSEC  ' | 使用者安全檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-USER-SEC-EOF | PIC X(1) | 'N' | 檔案結束旗標 (Y/N) |
| WS-SEND-ERASE-FLG | PIC X(1) | 'Y' | 畫面清除旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-REC-COUNT | PIC S9(4) COMP | ZEROS | 記錄計數器 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 陣列索引 |
| WS-PAGE-NUM | PIC S9(4) COMP | ZEROS | 頁碼計數器 |
| CDEMO-CU00-USRID-FIRST | PIC X(8) | - | 當前頁第一筆使用者 ID |
| CDEMO-CU00-USRID-LAST | PIC X(8) | - | 當前頁最後一筆使用者 ID |
| CDEMO-CU00-PAGE-NUM | PIC 9(8) | - | 當前頁碼 |
| CDEMO-CU00-NEXT-PAGE-FLG | PIC X(1) | 'N' | 下一頁存在旗標 (Y/N) |
| CDEMO-CU00-USR-SEL-FLG | PIC X(1) | - | 使用者選擇操作旗標 |
| CDEMO-CU00-USR-SELECTED | PIC X(8) | - | 被選擇的使用者 ID |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | BROWSE (STARTBR/READNEXT/READPREV/ENDBR) | 使用者安全檔案瀏覽 |

**USRSEC 記錄結構** (來源: CSUSR01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| SEC-USR-ID | PIC X(8) | 使用者帳號 (主鍵) |
| SEC-USR-FNAME | PIC X(20) | 使用者名字 |
| SEC-USR-LNAME | PIC X(20) | 使用者姓氏 |
| SEC-USR-PWD | PIC X(8) | 使用者密碼 (不顯示) |
| SEC-USR-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| SEC-USR-FILLER | PIC X(23) | 保留欄位 |
##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 每頁最多顯示 10 筆使用者記錄 | 段落: PROCESS-PAGE-FORWARD, UNTIL WS-IDX >= 11 (行: 315) |
| BC-002 | 使用者 ID 過濾條件最大長度 8 位 | 段落: PROCESS-ENTER-KEY, USRIDINI PIC X(8) (行: 225) |
| BC-003 | 選擇操作限定值 (U/u/D/d) | 段落: PROCESS-ENTER-KEY, EVALUATE CDEMO-CU00-USR-SEL-FLG (行: 185) |
| BC-004 | 頁碼必須大於等於 1 | 段落: PROCESS-PF7-KEY, IF CDEMO-CU00-PAGE-NUM > 1 (行: 255) |
| BC-005 | 陣列索引範圍 1-10 | 段落: POPULATE-USER-DATA, EVALUATE WS-IDX (行: 380) |
| BC-006 | COMMAREA 長度檢查 | 段落: MAIN-PARA, IF EIBCALEN = 0 (行: 97) |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA, WHEN OTHER (行: 118) |
| 無效選擇操作 | Invalid selection. Valid values are U and D | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY, WHEN OTHER (行: 217) |
| 檔案未找到 | You are at the top of the page... | 停留原畫面顯示訊息 | 段落: STARTBR-USER-SEC-FILE, WHEN DFHRESP(NOTFND) (行: 570) |
| 檔案結束 | You have reached the bottom of the page... | 停留原畫面顯示訊息 | 段落: READNEXT-USER-SEC-FILE, WHEN DFHRESP(ENDFILE) (行: 600) |
| 檔案結束 (逆向) | You have reached the top of the page... | 停留原畫面顯示訊息 | 段落: READPREV-USER-SEC-FILE, WHEN DFHRESP(ENDFILE) (行: 650) |
| 檔案讀取失敗 | Unable to lookup User... | 停留原畫面顯示錯誤訊息 | 段落: STARTBR/READNEXT/READPREV-USER-SEC-FILE, WHEN OTHER (行: 580, 610, 660) |
| 已在第一頁 | You are already at the top of the page... | 停留原畫面顯示訊息 | 段落: PROCESS-PF7-KEY (行: 260) |
| 已在最後頁 | You are already at the bottom of the page... | 停留原畫面顯示訊息 | 段落: PROCESS-PF8-KEY (行: 280) |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COUSR00.CPY | BMS Map 定義 (使用者清單畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF7, PF8 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | USRSEC | 使用者安全檔案 (BROWSE, 順序存取) |
| 程式 | COSGN00C | 登入程式 (XCTL 目標程式，首次進入時) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式，PF3 返回) |
| 程式 | COUSR02C | 使用者更新程式 (XCTL 目標程式，選擇 U 操作) |
| 程式 | COUSR03C | 使用者刪除程式 (XCTL 目標程式，選擇 D 操作) |
| BMS Map | COUSR0A | 使用者清單畫面定義 (RECEIVE/SEND MAP) |
| BMS Mapset | COUSR00 | 使用者清單畫面集合 |

---

**文件產生日期**: 2025-12-24  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COUSR00C.cbl (主程式)
- COUSR00.CPY (BMS Map)
- CSUSR01Y.CPY (使用者檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)
- COTTL01Y.CPY (標題定義)
- CSDAT01Y.CPY (日期時間定義)
- CSMSG01Y.CPY (訊息定義)

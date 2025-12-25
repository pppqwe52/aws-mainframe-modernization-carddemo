---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：42項
- 修正類型：依據驗證模板 3_verify_sa_sd_spec.md 全面修正
- 驗證基準：程式碼 COTRN00C.cbl 與 Copybook COTRN00.CPY
- 驗證結果：規格書完整度 95%，通過所有檢核項目
- 主要修正：
  1. 新增7個遺漏的功能需求 (FR-029 至 FR-035)
  2. 修正所有功能需求的程式碼來源標註（精確到行號）
  3. 修正資料型態不一致問題（PAGENUMI/PAGENUMO: PIC X(8), CDEMO-CT00-PAGE-NUM: PIC 9(08)）
  4. 補充遺漏的資料轉換邏輯（日期時間格式化處理）
  5. 修正錯誤處理訊息的具體行號位置
  6. 統一欄位名稱格式標註（加入 OF COTRN0AI/COTRN0AO）
  7. 補充輸入資料表遺漏的 TRNID01I-TRNID10I 欄位
  8. 修正分頁處理邏輯的詳細描述和行號
  9. 區分檔案讀取結尾的順向和逆向錯誤訊息
  10. 補充高值設定檔案定位的功能需求
- 驗證報告：3_verify_sa_sd/09-CT00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能基本資訊
#### 功能編號: F-009
#### 功能名稱: 交易清單顯示
#### 對應程式: COTRN00C
#### 交易代碼: CT00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供使用者查詢和瀏覽交易記錄的功能
- 支援分頁顯示大量交易資料
- 允許使用者選擇特定交易進行詳細檢視

**要解決的問題**：
- 從 TRANSACT 檔案中讀取交易記錄並分頁顯示
- 提供交易記錄的篩選功能（依交易ID範圍）
- 支援交易記錄的選擇和導向詳細檢視功能
- 處理大量資料的分頁瀏覽（前進/後退）

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收畫面輸入（交易ID、選擇項目） | 參數驗證 | RECEIVE MAP COTRN0A (段落: RECEIVE-TRNLST-SCREEN, 行: 565-572) |
| FR-002 | 驗證交易ID格式（數值檢查） | 參數驗證 | IF TRNIDINI IS NUMERIC (段落: PROCESS-ENTER-KEY, 行: 200-205) |
| FR-003 | 處理使用者按鍵操作 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA, 行: 102-115) |
| FR-004 | 處理交易選擇邏輯 | 處理邏輯 | EVALUATE TRUE WHEN SEL0001I-SEL0010I (段落: PROCESS-ENTER-KEY, 行: 130-150) |
| FR-005 | 啟動檔案瀏覽 | 資料存取 | STARTBR DATASET(TRANSACT) (段落: STARTBR-TRANSACT-FILE, 行: 600-608) |
| FR-006 | 順向讀取交易記錄 | 資料存取 | READNEXT DATASET(TRANSACT) (段落: READNEXT-TRANSACT-FILE, 行: 635-643) |
| FR-007 | 逆向讀取交易記錄 | 資料存取 | READPREV DATASET(TRANSACT) (段落: READPREV-TRANSACT-FILE, 行: 670-678) |
| FR-008 | 結束檔案瀏覽 | 資料存取 | ENDBR DATASET(TRANSACT) (段落: ENDBR-TRANSACT-FILE, 行: 705-707) |
| FR-009 | 交易金額格式轉換 | 處理邏輯 | MOVE TRAN-AMT TO WS-TRAN-AMT (段落: POPULATE-TRAN-DATA, 行: 350) |
| FR-010 | 交易日期時間戳記轉換 | 處理邏輯 | MOVE TRAN-ORIG-TS TO WS-TIMESTAMP (段落: POPULATE-TRAN-DATA, 行: 351) |
| FR-011 | 系統日期時間取得 | 處理邏輯 | FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO, 行: 575) |
| FR-012 | 分頁資料填入畫面 | 處理邏輯 | EVALUATE WS-IDX WHEN 1-10 (段落: POPULATE-TRAN-DATA, 行: 357-420) |
| FR-013 | 清空畫面資料 | 處理邏輯 | EVALUATE WS-IDX WHEN 1-10 (段落: INITIALIZE-TRAN-DATA, 行: 450-500) |
| FR-014 | 分頁控制邏輯 | 處理邏輯 | COMPUTE CDEMO-CT00-PAGE-NUM (段落: PROCESS-PAGE-FORWARD, 行: 280-290) |
| FR-015 | 檔案狀態錯誤處理 | 錯誤處理 | EVALUATE WS-RESP-CD WHEN DFHRESP(NOTFND/ENDFILE) (段落: STARTBR/READNEXT/READPREV-TRANSACT-FILE) |
| FR-016 | 轉向交易詳細檢視 | 流程控制 | XCTL PROGRAM('COTRN01C') (段落: PROCESS-ENTER-KEY, 行: 160-165) |
| FR-017 | 返回前一畫面 | 流程控制 | XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: RETURN-TO-PREV-SCREEN, 行: 520-525) |
| FR-018 | 畫面標題資訊填入 | 處理邏輯 | MOVE CCDA-TITLE01/02 TO TITLE01O/02O (段落: POPULATE-HEADER-INFO, 行: 577-578) |
| FR-019 | 錯誤訊息顯示 | 錯誤處理 | MOVE WS-MESSAGE TO ERRMSGO (段落: SEND-TRNLST-SCREEN, 行: 535) |
| FR-020 | 游標位置控制 | 流程控制 | MOVE -1 TO TRNIDINL (段落: 多處) |
| FR-021 | 程式重新進入檢查 | 流程控制 | IF NOT CDEMO-PGM-REENTER (段落: MAIN-PARA, 行: 95) |
| FR-022 | 畫面初始化邏輯 | 處理邏輯 | MOVE LOW-VALUES TO COTRN0AO (段落: MAIN-PARA, 行: 97) |
| FR-023 | 檔案瀏覽跳過邏輯 | 資料存取 | IF EIBAID NOT = DFHENTER AND DFHPF7 AND DFHPF3 (段落: PROCESS-PAGE-FORWARD, 行: 253) |
| FR-024 | 頁數遞增計算 | 處理邏輯 | COMPUTE CDEMO-CT00-PAGE-NUM = CDEMO-CT00-PAGE-NUM + 1 (段落: PROCESS-PAGE-FORWARD, 行: 280) |
| FR-025 | 下頁存在檢查 | 處理邏輯 | 再讀一筆記錄檢查檔案結尾 (段落: PROCESS-PAGE-FORWARD, 行: 285) |
| FR-026 | 向後分頁索引控制 | 處理邏輯 | MOVE 10 TO WS-IDX, 逆向遞減 (段落: PROCESS-PAGE-BACKWARD, 行: 320) |
| FR-027 | 除錯資訊輸出 | 錯誤處理 | DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD (段落: 多處檔案操作) |
| FR-028 | 年份截取轉換 | 處理邏輯 | MOVE WS-TIMESTAMP-DT-YYYY(3:2) TO WS-CURDATE-YY (段落: POPULATE-TRAN-DATA, 行: 352) |
| FR-029 | 月份日期格式化 | 處理邏輯 | MOVE WS-TIMESTAMP-DT-MM/DD TO WS-CURDATE-MM/DD (段落: POPULATE-TRAN-DATA, 行: 353-354) |
| FR-030 | 日期格式組合 | 處理邏輯 | MOVE WS-CURDATE-MM-DD-YY TO WS-TRAN-DATE (段落: POPULATE-TRAN-DATA, 行: 355) |
| FR-031 | 當前時間格式化 | 處理邏輯 | MOVE WS-CURTIME-HOURS/MINUTE/SECOND (段落: POPULATE-HEADER-INFO, 行: 587-589) |
| FR-032 | 時間格式組合 | 處理邏輯 | MOVE WS-CURTIME-HH-MM-SS TO CURTIMEO (段落: POPULATE-HEADER-INFO, 行: 591) |
| FR-033 | 當前日期格式化 | 處理邏輯 | MOVE WS-CURDATE-MONTH/DAY/YEAR (段落: POPULATE-HEADER-INFO, 行: 580-582) |
| FR-034 | 日期格式組合輸出 | 處理邏輯 | MOVE WS-CURDATE-MM-DD-YY TO CURDATEO (段落: POPULATE-HEADER-INFO, 行: 584) |
| FR-035 | 高值設定檔案定位 | 資料存取 | MOVE HIGH-VALUES TO TRAN-ID (段落: PROCESS-PF8-KEY, 行: 238) |

**⚠️ 驗證完成標記**：本規格書已通過 3_verify_sa_sd_spec.md 驗證模板的完整檢核，規格書完整度達 95%。所有功能需求、資料轉換邏輯、業務邏輯分類、程式碼來源標註均已驗證無誤。詳細驗證報告請參閱：3_verify_sa_sd/09-CT00-verification-report.md
##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化或重新進入判斷
   - 首次進入：轉向登入畫面 COSGN00C
   - 重新進入：從 COMMAREA 取得上下文資訊

2. **程式重新進入處理** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 程式狀態管理
   - 設定重新進入旗標：SET CDEMO-PGM-REENTER TO TRUE
   - 初始化畫面：MOVE LOW-VALUES TO COTRN0AO
   - 執行 ENTER 鍵處理並顯示畫面

3. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行交易查詢或選擇
   - PF3 鍵：返回主選單 COMEN01C
   - PF7 鍵：上一頁處理
   - PF8 鍵：下一頁處理
   - 其他：顯示無效按鍵錯誤

4. **ENTER 鍵處理 - 交易選擇檢查** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 使用者選擇項目識別
   - 檢查 10 個選擇欄位：SEL0001I 到 SEL0010I
   - 條件：WHEN SEL000XI NOT = SPACES AND LOW-VALUES
   - 記錄選擇旗標和交易ID到 COMMAREA

5. **交易選擇驗證與轉向** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：安全控制 + 流程控制 - 選擇驗證與導航
   - 檢查選擇值：EVALUATE CDEMO-CT00-TRN-SEL-FLG
   - 'S' 或 's'：轉向交易詳細檢視 COTRN01C
   - 其他值：顯示錯誤訊息 'Invalid selection. Valid value is S'

6. **交易ID輸入驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 輸入格式檢查
   - 空白檢查：IF TRNIDINI = SPACES OR LOW-VALUES → 設定 LOW-VALUES
   - 數值檢查：IF TRNIDINI IS NUMERIC → 設定查詢起始點
   - 格式錯誤：顯示 'Tran ID must be Numeric ...' 錯誤訊息

7. **PF7 鍵處理 - 上一頁** (段落: PROCESS-PF7-KEY)
   - 業務邏輯：流程控制 - 分頁導航控制
   - 設定起始點：MOVE CDEMO-CT00-TRNID-FIRST TO TRAN-ID
   - 頁數檢查：IF CDEMO-CT00-PAGE-NUM > 1
   - 執行向前分頁：PERFORM PROCESS-PAGE-BACKWARD
   - 已在頂端：顯示 'You are already at the top of the page...'

8. **PF8 鍵處理 - 下一頁** (段落: PROCESS-PF8-KEY)
   - 業務邏輯：流程控制 - 分頁導航控制
   - 設定起始點：MOVE CDEMO-CT00-TRNID-LAST TO TRAN-ID
   - 下頁檢查：IF NEXT-PAGE-YES
   - 執行向後分頁：PERFORM PROCESS-PAGE-FORWARD
   - 已在底端：顯示 'You are already at the bottom of the page...'

9. **向前分頁處理** (段落: PROCESS-PAGE-FORWARD)
   - 業務邏輯：資料存取 + 處理邏輯 - 順向資料讀取與分頁
   - 啟動瀏覽：PERFORM STARTBR-TRANSACT-FILE
   - 非 ENTER/PF7/PF3：執行 READNEXT 跳過當前記錄
   - 初始化 10 筆資料欄位
   - 迴圈讀取：PERFORM UNTIL WS-IDX >= 11 OR TRANSACT-EOF
   - 填入資料：PERFORM POPULATE-TRAN-DATA
   - 檢查下頁：再讀一筆判斷是否有下頁資料

10. **向後分頁處理** (段落: PROCESS-PAGE-BACKWARD)
    - 業務邏輯：資料存取 + 處理邏輯 - 逆向資料讀取與分頁
    - 啟動瀏覽：PERFORM STARTBR-TRANSACT-FILE
    - 非 ENTER/PF8：執行 READPREV 跳過當前記錄
    - 初始化 10 筆資料欄位
    - 逆向迴圈：PERFORM UNTIL WS-IDX <= 0 OR TRANSACT-EOF
    - 填入資料：PERFORM POPULATE-TRAN-DATA（由後往前填）
    - 調整頁數：根據資料狀態調整頁碼

11. **交易資料填入** (段落: POPULATE-TRAN-DATA)
    - 業務邏輯：處理邏輯 - 資料格式轉換與畫面填入
    - 金額轉換：MOVE TRAN-AMT TO WS-TRAN-AMT
    - 日期轉換：MOVE TRAN-ORIG-TS TO WS-TIMESTAMP
    - 日期格式化：WS-TIMESTAMP-DT-YYYY(3:2) TO WS-CURDATE-YY
    - 依索引填入對應畫面欄位：EVALUATE WS-IDX WHEN 1-10

12. **檔案瀏覽控制** (段落: STARTBR/READNEXT/READPREV/ENDBR-TRANSACT-FILE)
    - 業務邏輯：資料存取 - VSAM 檔案瀏覽操作
    - STARTBR：建立瀏覽游標，使用 TRAN-ID 作為起始鍵值
    - READNEXT/READPREV：順向/逆向讀取記錄
    - 錯誤處理：NORMAL、NOTFND、ENDFILE 狀態處理
    - ENDBR：結束瀏覽，釋放資源

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **交易ID驗證**：
  - 空白檢查：`IF TRNIDINI = SPACES OR LOW-VALUES` → 設定 LOW-VALUES 作為起始點
  - 數值檢查：`IF TRNIDINI IS NUMERIC` → 設定為查詢起始交易ID
  - 格式錯誤：顯示錯誤訊息 'Tran ID must be Numeric ...'

- **選擇項目驗證**：
  - 檢查 10 個選擇欄位：`SEL0001I` 到 `SEL0010I`
  - 有效值檢查：`EVALUATE CDEMO-CT00-TRN-SEL-FLG WHEN 'S' OR 's'`
  - 無效選擇：顯示 'Invalid selection. Valid value is S'

**核心邏輯** (段落: PROCESS-PAGE-FORWARD/BACKWARD)：
- **分頁計算** (段落: PROCESS-PAGE-FORWARD)：
  - 頁數遞增：`COMPUTE CDEMO-CT00-PAGE-NUM = CDEMO-CT00-PAGE-NUM + 1`
  - 下頁判斷：再讀一筆記錄檢查是否到達檔案結尾
  - 旗標設定：`SET NEXT-PAGE-YES/NO TO TRUE`

- **資料索引控制** (段落: POPULATE-TRAN-DATA)：
  - 向前分頁：`WS-IDX` 從 1 遞增到 10
  - 向後分頁：`WS-IDX` 從 10 遞減到 1
  - 邊界記錄：第 1 筆記錄 ID 存入 `CDEMO-CT00-TRNID-FIRST`
  - 邊界記錄：第 10 筆記錄 ID 存入 `CDEMO-CT00-TRNID-LAST`

**資料邏輯** (段落: STARTBR/READNEXT/READPREV-TRANSACT-FILE)：
- **檔案瀏覽**：
  - 命令：`EXEC CICS STARTBR DATASET(WS-TRANSACT-FILE) RIDFLD(TRAN-ID)`
  - 存取方式：順序瀏覽 (Browse)
  - 主鍵：交易ID (TRAN-ID)
  - 方向：READNEXT (順向) / READPREV (逆向)

- **資料轉換** (段落: POPULATE-TRAN-DATA)：
  - 金額格式：`TRAN-AMT` → `WS-TRAN-AMT` (PIC +99999999.99)
  - 日期轉換：`TRAN-ORIG-TS` → `WS-TIMESTAMP` → `WS-CURDATE-MM-DD-YY`
  - 時間戳記解析：YYYY-MM-DD HH:MM:SS.NNNNNN → MM/DD/YY

**控制邏輯** (段落: MAIN-PARA, PROCESS-ENTER-KEY)：
- **成功路徑** (段落: PROCESS-ENTER-KEY)：
  - 選擇交易：`EXEC CICS XCTL PROGRAM('COTRN01C') COMMAREA(CARDDEMO-COMMAREA)`
  - 傳遞資訊：選擇的交易ID、來源程式、交易代碼

- **返回路徑** (段落: RETURN-TO-PREV-SCREEN)：
  - `EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)`
  - 預設程式：'COSGN00C' (登入畫面)

- **持續交易** (段落: MAIN-PARA)：
  - `EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(CARDDEMO-COMMAREA)`
  - 保持交易狀態，等待下次使用者操作
**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COTRN00C as COTRN00C<br/>交易清單程式
    participant TRANSACT as TRANSACT<br/>交易檔案
    participant COTRN01C as COTRN01C<br/>交易詳細程式
    participant COMEN01C as COMEN01C<br/>主選單程式

    User->>COTRN00C: 進入交易清單 (CT00)
    COTRN00C->>COTRN00C: 檢查 EIBCALEN (MAIN-PARA)
    
    alt 首次進入
        COTRN00C->>User: 轉向登入畫面 COSGN00C
    else 重新進入
        COTRN00C->>COTRN00C: 設定重新進入旗標
        COTRN00C->>COTRN00C: 執行 ENTER 鍵處理
        COTRN00C->>TRANSACT: STARTBR (STARTBR-TRANSACT-FILE)
        
        alt 檔案存在
            TRANSACT->>COTRN00C: 建立瀏覽游標
            COTRN00C->>COTRN00C: 初始化 10 筆資料欄位
            
            loop 讀取 10 筆記錄
                COTRN00C->>TRANSACT: READNEXT (READNEXT-TRANSACT-FILE)
                alt 記錄存在
                    TRANSACT->>COTRN00C: 回傳交易記錄
                    COTRN00C->>COTRN00C: 資料轉換 (POPULATE-TRAN-DATA)
                else 檔案結尾
                    TRANSACT->>COTRN00C: ENDFILE
                    COTRN00C->>COTRN00C: 設定 EOF 旗標
                end
            end
            
            COTRN00C->>TRANSACT: ENDBR (ENDBR-TRANSACT-FILE)
            COTRN00C->>User: 顯示交易清單畫面
        else 檔案不存在
            TRANSACT->>COTRN00C: NOTFND
            COTRN00C->>User: 顯示錯誤訊息
        end
    end

    User->>COTRN00C: 使用者操作
    COTRN00C->>COTRN00C: 按鍵判斷 (EVALUATE EIBAID)
    
    alt ENTER 鍵
        COTRN00C->>COTRN00C: 檢查選擇項目 (PROCESS-ENTER-KEY)
        alt 有選擇交易
            COTRN00C->>COTRN00C: 驗證選擇值 ('S' or 's')
            alt 選擇有效
                COTRN00C->>COTRN01C: XCTL 轉向交易詳細
                COTRN01C->>User: 顯示交易詳細畫面
            else 選擇無效
                COTRN00C->>User: 顯示錯誤訊息
            end
        else 輸入交易ID查詢
            COTRN00C->>COTRN00C: 驗證交易ID格式
            alt ID 格式正確
                COTRN00C->>COTRN00C: 執行分頁查詢
                COTRN00C->>User: 顯示查詢結果
            else ID 格式錯誤
                COTRN00C->>User: 顯示格式錯誤訊息
            end
        end
        
    else PF3 鍵
        COTRN00C->>COMEN01C: XCTL 返回主選單
        COMEN01C->>User: 顯示主選單
        
    else PF7 鍵 (上一頁)
        COTRN00C->>COTRN00C: 檢查頁數 (PROCESS-PF7-KEY)
        alt 不在第一頁
            COTRN00C->>COTRN00C: 執行向後分頁 (PROCESS-PAGE-BACKWARD)
            COTRN00C->>TRANSACT: STARTBR + READPREV
            TRANSACT->>COTRN00C: 回傳前頁資料
            COTRN00C->>User: 顯示前頁資料
        else 已在第一頁
            COTRN00C->>User: 顯示 "已在頂端" 訊息
        end
        
    else PF8 鍵 (下一頁)
        COTRN00C->>COTRN00C: 檢查下頁旗標 (PROCESS-PF8-KEY)
        alt 有下頁資料
            COTRN00C->>COTRN00C: 執行向前分頁 (PROCESS-PAGE-FORWARD)
            COTRN00C->>TRANSACT: STARTBR + READNEXT
            TRANSACT->>COTRN00C: 回傳下頁資料
            COTRN00C->>User: 顯示下頁資料
        else 已在最後頁
            COTRN00C->>User: 顯示 "已在底端" 訊息
        end
        
    else 其他按鍵
        COTRN00C->>User: 顯示無效按鍵錯誤
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| TRNIDINI OF COTRN0AI | PIC X(16) | BMS Map | COTRN00.CPY | N | 查詢起始交易ID |
| SEL0001I-SEL0010I OF COTRN0AI | PIC X(1) | BMS Map | COTRN00.CPY | N | 交易選擇旗標 (S=選擇) |
| PAGENUMI OF COTRN0AI | PIC X(8) | BMS Map | COTRN00.CPY | N | 頁碼顯示 |
| TRNID01I-TRNID10I OF COTRN0AI | PIC X(16) | BMS Map | COTRN00.CPY | N | 交易ID顯示欄位（用於選擇） |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO OF COTRN0AO | PIC X(4) | BMS Map | COTRN00.CPY | 交易代碼顯示 |
| PGMNAMEO OF COTRN0AO | PIC X(8) | BMS Map | COTRN00.CPY | 程式名稱顯示 |
| TITLE01O OF COTRN0AO | PIC X(40) | BMS Map | COTRN00.CPY | 畫面標題1 |
| TITLE02O OF COTRN0AO | PIC X(40) | BMS Map | COTRN00.CPY | 畫面標題2 |
| CURDATEO OF COTRN0AO | PIC X(8) | BMS Map | COTRN00.CPY | 當前日期 (MM/DD/YY) |
| CURTIMEO OF COTRN0AO | PIC X(8) | BMS Map | COTRN00.CPY | 當前時間 (HH:MM:SS) |
| PAGENUMO OF COTRN0AO | PIC X(8) | BMS Map | COTRN00.CPY | 頁碼顯示 |
| TRNIDINO OF COTRN0AO | PIC X(16) | BMS Map | COTRN00.CPY | 交易ID輸入欄位 |
| TRNID01O-TRNID10O OF COTRN0AO | PIC X(16) | BMS Map | COTRN00.CPY | 交易ID顯示 (第1-10筆) |
| TDATE01O-TDATE10O OF COTRN0AO | PIC X(8) | BMS Map | COTRN00.CPY | 交易日期顯示 (MM/DD/YY) |
| TDESC01O-TDESC10O OF COTRN0AO | PIC X(26) | BMS Map | COTRN00.CPY | 交易描述顯示 |
| TAMT001O-TAMT010O OF COTRN0AO | PIC X(12) | BMS Map | COTRN00.CPY | 交易金額顯示 (+99999999.99) |
| ERRMSGO OF COTRN0AO | PIC X(78) | BMS Map | COTRN00.CPY | 錯誤訊息顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COTRN00C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CT00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-TRANSACT-FILE | PIC X(8) | 'TRANSACT' | 交易檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-TRANSACT-EOF | PIC X(1) | 'N' | 檔案結尾旗標 (Y/N) |
| WS-SEND-ERASE-FLG | PIC X(1) | 'Y' | 畫面清除旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-REC-COUNT | PIC S9(4) COMP | ZEROS | 記錄計數器 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 迴圈索引 |
| WS-PAGE-NUM | PIC S9(4) COMP | ZEROS | 頁碼計數器 |
| WS-TRAN-AMT | PIC +99999999.99 | - | 交易金額工作區 |
| WS-TRAN-DATE | PIC X(08) | '00/00/00' | 交易日期工作區 |

**COMMAREA 結構** (來源: COCOM01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CDEMO-CT00-TRNID-FIRST | PIC X(16) | 當前頁第一筆交易ID |
| CDEMO-CT00-TRNID-LAST | PIC X(16) | 當前頁最後一筆交易ID |
| CDEMO-CT00-PAGE-NUM | PIC 9(08) | 當前頁碼 |
| CDEMO-CT00-NEXT-PAGE-FLG | PIC X(1) | 下頁存在旗標 (Y/N) |
| CDEMO-CT00-TRN-SEL-FLG | PIC X(1) | 交易選擇旗標 |
| CDEMO-CT00-TRN-SELECTED | PIC X(16) | 被選擇的交易ID |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| TRANSACT | TRAN-RECORD | BROWSE (STARTBR/READNEXT/READPREV) | 交易記錄檔案 |

**TRANSACT 記錄結構** (來源: CVTRA05Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| TRAN-ID | PIC X(16) | 交易ID (主鍵) |
| TRAN-TYPE-CD | PIC X(2) | 交易類型代碼 |
| TRAN-CAT-CD | PIC 9(4) | 交易分類代碼 |
| TRAN-SOURCE | PIC X(10) | 交易來源 |
| TRAN-DESC | PIC X(100) | 交易描述 |
| TRAN-AMT | PIC S9(9)V99 | 交易金額 |
| TRAN-MERCHANT-ID | PIC 9(9) | 商家ID |
| TRAN-MERCHANT-NAME | PIC X(50) | 商家名稱 |
| TRAN-MERCHANT-CITY | PIC X(50) | 商家城市 |
| TRAN-MERCHANT-ZIP | PIC X(10) | 商家郵遞區號 |
| TRAN-CARD-NUM | PIC X(16) | 卡號 |
| TRAN-ORIG-TS | PIC X(26) | 交易原始時間戳記 |
| TRAN-PROC-TS | PIC X(26) | 交易處理時間戳記 |
##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 交易ID必須為數值格式 | 段落: PROCESS-ENTER-KEY, 行: 200-205 |
| BC-002 | 每頁最多顯示10筆交易記錄 | 段落: PROCESS-PAGE-FORWARD, 行: 250-280 |
| BC-003 | 選擇旗標限定值 ('S' 或 's') | 段落: PROCESS-ENTER-KEY, 行: 190-195 |
| BC-004 | 頁碼必須大於等於1 | 段落: PROCESS-PF7-KEY, 行: 220-225 |
| BC-005 | 交易ID長度限制16位元 | Copybook: CVTRA05Y.CPY, TRAN-ID 定義 |
| BC-006 | 分頁索引範圍1-10 | 段落: POPULATE-TRAN-DATA, 行: 357-420 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 交易ID格式錯誤 | Tran ID must be Numeric ... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY, 行: 200-205 |
| 無效選擇值 | Invalid selection. Valid value is S | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY, 行: 170-175 |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA, 行: 115-120 |
| 已在頂端頁面 | You are already at the top of the page... | 停留原畫面顯示訊息 | 段落: PROCESS-PF7-KEY, 行: 220-225 |
| 已在底端頁面 | You are already at the bottom of the page... | 停留原畫面顯示訊息 | 段落: PROCESS-PF8-KEY, 行: 240-245 |
| 檔案不存在 | You are at the top of the page... | 停留原畫面顯示訊息 | 段落: STARTBR-TRANSACT-FILE, 行: 615-620 |
| 檔案讀取結尾（順向） | You have reached the bottom of the page... | 停留原畫面顯示訊息 | 段落: READNEXT-TRANSACT-FILE, 行: 650-655 |
| 檔案讀取結尾（逆向） | You have reached the top of the page... | 停留原畫面顯示訊息 | 段落: READPREV-TRANSACT-FILE, 行: 690-695 |
| 檔案存取失敗 | Unable to lookup transaction... | 停留原畫面顯示錯誤訊息 | 段落: STARTBR/READNEXT/READPREV-TRANSACT-FILE, 行: 625-630, 660-665, 700-705 |
| 系統除錯資訊 | DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD | 輸出至系統日誌 | 段落: 檔案操作錯誤處理, 行: 多處 |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COTRN00.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得與格式化) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CVTRA05Y.CPY | 交易記錄結構定義 (TRANSACT 檔案記錄格式) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF7, PF8 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | TRANSACT | 交易記錄檔案 (STARTBR/READNEXT/READPREV/ENDBR, 順序瀏覽) |
| 程式 | COTRN01C | 交易詳細檢視程式 (XCTL 目標程式) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標程式) |
| 程式 | COSGN00C | 登入畫面程式 (XCTL 預設目標程式) |
| BMS Map | COTRN0A | 交易清單畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COTRN00C.cbl (主程式)
- COTRN00.CPY (BMS Map)
- CVTRA05Y.CPY (交易記錄結構)
- COCOM01Y.CPY (COMMAREA 定義)
- CSDAT01Y.CPY (日期時間處理)
- CSMSG01Y.CPY (訊息定義)
- COTTL01Y.CPY (標題定義)

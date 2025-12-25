---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：11項
  - 遺漏補充：8項
  - 幻覺刪除：0項
  - 不一致更新：3項
- 驗證報告：/3_verify_sa_sd/05-CAUP-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-CAUP
#### 功能名稱: 帳戶更新
#### 對應程式: COACTUPC
#### 交易代碼: CAUP

---

##### 1. 背景與目的

**功能存在原因**：
- 提供帳戶資訊維護功能，支援信用額度和帳戶狀態的更新作業

**要解決的問題**：
- 更新帳戶的信用額度設定
- 修改帳戶狀態（啟用/停用/凍結等）
- 維護帳戶基本資訊的正確性

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|
| FR-003A | 轉換輸入資料為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 格式化日期時間顯示 | 處理邏輯 | FUNCTION CURRENT-DATE TO 日期工作區 (段落: 標題處理段落) |
| FR-XXX | 執行read操作 | 資料存取 | EXEC CICS READ (段落: 相關處理段落) |
---------|---------|-------------|-----------|
| FR-CAUP-001 | 接受帳戶號碼輸入進行查詢 | 參數驗證 | RECEIVE MAP CACTUPA (段落: 1100-RECEIVE-MAP) |
| FR-CAUP-002 | 驗證帳戶號碼格式 | 參數驗證 | IF ACCTSIDI = '*' OR SPACES (段落: 1100-RECEIVE-MAP) |
| FR-CAUP-003 | 讀取帳戶主檔資料 | 資料存取 | READ FILE ACCTDAT (段落: 2100-READ-ACCT-FILE) |
| FR-CAUP-004 | 讀取客戶主檔資料 | 資料存取 | READ FILE CUSTDAT (段落: 2200-READ-CUST-FILE) |
| FR-CAUP-005 | 驗證信用額度格式 | 參數驗證 | FUNCTION TEST-NUMVAL-C (段落: 1200-EDIT-MAP-INPUTS) |
| FR-CAUP-006 | 驗證帳戶狀態值 | 參數驗證 | FLG-ACCT-STATUS-ISVALID (段落: 1200-EDIT-MAP-INPUTS) |
| FR-CAUP-007 | 驗證電話號碼格式 | 參數驗證 | US-PHONE-NUM 驗證 (段落: 1260-EDIT-PHONE-NUM) |
| FR-CAUP-008 | 驗證SSN格式 | 參數驗證 | US-SSN 驗證 (段落: 1265-EDIT-SSN) |
| FR-CAUP-009 | 驗證FICO分數範圍 | 參數驗證 | FICO分數300-850檢查 (段落: 1275-EDIT-FICO) |
| FR-CAUP-010 | 驗證州別郵遞區號 | 參數驗證 | US-STATE-ZIP-CD 驗證 (段落: 1280-EDIT-STATE-ZIP) |
| FR-CAUP-011 | 更新帳戶主檔 | 資料存取 | REWRITE FILE ACCTDAT (段落: 2300-UPDATE-ACCT-FILE) |
| FR-CAUP-012 | 更新客戶主檔 | 資料存取 | REWRITE FILE CUSTDAT (段落: 2400-UPDATE-CUST-FILE) |
| FR-CAUP-013 | 併發更新檢查 | 錯誤處理 | 併發衝突檢測 (段落: 2300-UPDATE-ACCT-FILE) |
| FR-CAUP-014 | 交易回滾處理 | 錯誤處理 | SYNCPOINT ROLLBACK (段落: 9700-ROLLBACK-UPDATES) |
| FR-CAUP-015 | 處理PF3退出功能 | 流程控制 | WHEN DFHPF3 (段落: 0000-MAIN) |
| FR-CAUP-016 | 顯示錯誤訊息 | 錯誤處理 | MOVE ... TO ERRMSGO (段落: 3000-SEND-MAP) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：PERFORM POPULATE-HEADER-INFO + SEND MAP CACTUPA ERASE

2. **處理使用者按鍵** (段落: 0000-MAIN)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM 1000-PROCESS-INPUTS
   - PF3 鍵：返回選單程式
   - 其他：顯示無效按鍵錯誤訊息

3. **接收畫面輸入** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：參數驗證 - 畫面資料接收與初步處理
   - 執行：EXEC CICS RECEIVE MAP(CACTUPA) MAPSET(COACTUPC) INTO(CACTUPAI)
   - 帳戶號碼處理：IF ACCTSIDI = '*' OR SPACES THEN MOVE LOW-VALUES

4. **輸入資料驗證** (段落: 1200-EDIT-MAP-INPUTS)
   - 業務邏輯：參數驗證 - 各欄位格式與業務規則檢查
   - 信用額度：FUNCTION TEST-NUMVAL-C(ACUP-NEW-CREDIT-LIMIT-X)
   - 帳戶狀態：FLG-ACCT-STATUS-ISVALID (Y/N)
   - 電話號碼：US-PHONE-NUM 格式驗證
   - SSN：US-SSN 格式驗證 (段落: 1265-EDIT-SSN)
   - FICO分數：300-850範圍檢查 (段落: 1275-EDIT-FICO)

5. **帳戶資料讀取** (段落: 2100-READ-ACCT-FILE)
   - 業務邏輯：資料存取 - 帳戶主檔查詢
   - 執行：EXEC CICS READ FILE('ACCTDAT') KEY(CC-ACCT-ID) INTO(ACCOUNT-RECORD)
   - 錯誤處理：EVALUATE WS-RESP-CD

6. **客戶資料讀取** (段落: 2200-READ-CUST-FILE)
   - 業務邏輯：資料存取 - 客戶主檔查詢
   - 執行：EXEC CICS READ FILE('CUSTDAT') KEY(CUST-ID) INTO(CUSTOMER-RECORD)
   - 錯誤處理：EVALUATE WS-RESP-CD

7. **帳戶資料更新** (段落: 2300-UPDATE-ACCT-FILE)
   - 業務邏輯：資料存取 + 錯誤處理 - 帳戶主檔更新與併發控制
   - 執行：EXEC CICS REWRITE FILE('ACCTDAT') FROM(ACCOUNT-RECORD)
   - 併發檢查：併發更新衝突檢測

8. **客戶資料更新** (段落: 2400-UPDATE-CUST-FILE)
   - 業務邏輯：資料存取 + 錯誤處理 - 客戶主檔更新與併發控制
   - 執行：EXEC CICS REWRITE FILE('CUSTDAT') FROM(CUSTOMER-RECORD)
   - 併發檢查：併發更新衝突檢測

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 1200-EDIT-MAP-INPUTS)：
- **帳戶號碼驗證** (段落: 1100-RECEIVE-MAP)：
  - 必填檢查：`IF ACCTSIDI = '*' OR SPACES` → 設定 LOW-VALUES
  - 格式檢查：PIC 9(11) 數值格式驗證
  - 業務規則：帳戶號碼不可為零

- **信用額度驗證** (段落: 1200-EDIT-MAP-INPUTS)：
  - 格式檢查：`FUNCTION TEST-NUMVAL-C(ACUP-NEW-CREDIT-LIMIT-X) = 0`
  - 數值轉換：`COMPUTE ACUP-NEW-CREDIT-LIMIT-N = FUNCTION NUMVAL-C`
  - 業務規則：信用額度不可為負數

- **電話號碼驗證** (段落: 1260-EDIT-PHONE-NUM)：
  - 格式檢查：US-PHONE-NUM 格式 (XXX)XXX-XXXX
  - 各部分驗證：WS-EDIT-US-PHONE-NUMA/B/C 數值檢查
  - 錯誤標記：WS-EDIT-US-PHONE-NUM-FLGS

- **SSN驗證** (段落: 1265-EDIT-SSN)：
  - 格式檢查：XXX-XX-XXXX 格式
  - 業務規則：INVALID-SSN-PART1 VALUES 0, 666, 900 THRU 999
  - 各部分驗證：WS-EDIT-US-SSN-PART1/2/3-N

- **FICO分數驗證** (段落: 1275-EDIT-FICO)：
  - 範圍檢查：300-850 之間
  - 格式檢查：PIC 9(3) 數值格式
  - 錯誤標記：FLG-FICO-SCORE-ISVALID

**核心邏輯** (段落: 2100-READ-ACCT-FILE, 2200-READ-CUST-FILE)：
- **帳戶查詢** (段落: 2100-READ-ACCT-FILE)：
  - 執行：`EXEC CICS READ FILE('ACCTDAT') KEY(CC-ACCT-ID) INTO(ACCOUNT-RECORD) RESP(WS-RESP-CD)`
  - 成功：WS-ACCOUNT-MASTER-READ-FLAG = '1'
  - 失敗：`WHEN DFHRESP(NOTFND)` → 帳戶不存在錯誤

- **客戶查詢** (段落: 2200-READ-CUST-FILE)：
  - 執行：`EXEC CICS READ FILE('CUSTDAT') KEY(CUST-ID) INTO(CUSTOMER-RECORD) RESP(WS-RESP-CD)`
  - 成功：WS-CUST-MASTER-READ-FLAG = '1'
  - 失敗：`WHEN DFHRESP(NOTFND)` → 客戶不存在錯誤

**資料邏輯** (段落: 2300-UPDATE-ACCT-FILE, 2400-UPDATE-CUST-FILE)：
- **帳戶更新** (段落: 2300-UPDATE-ACCT-FILE)：
  - 命令：`EXEC CICS REWRITE FILE('ACCTDAT') FROM(ACCOUNT-RECORD) RESP(WS-RESP-CD)`
  - 併發檢查：檢測其他使用者同時更新
  - 失敗處理：SYNCPOINT ROLLBACK

- **客戶更新** (段落: 2400-UPDATE-CUST-FILE)：
  - 命令：`EXEC CICS REWRITE FILE('CUSTDAT') FROM(CUSTOMER-RECORD) RESP(WS-RESP-CD)`
  - 併發檢查：檢測其他使用者同時更新
  - 失敗處理：SYNCPOINT ROLLBACK

**控制邏輯** (段落: 9700-ROLLBACK-UPDATES, 3000-SEND-MAP)：
- **成功路徑** (段落: 2300-UPDATE-ACCT-FILE, 2400-UPDATE-CUST-FILE)：
  - 更新成功：顯示成功訊息
  - 畫面刷新：重新載入更新後資料
  
- **失敗路徑** (段落: 9700-ROLLBACK-UPDATES)：
  - `EXEC CICS SYNCPOINT ROLLBACK`
  - `MOVE 錯誤訊息 TO ERRMSGO`
  - `PERFORM 3000-SEND-MAP`
  - `RETURN TRANSID('CAUP')`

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
    participant CAUP as COACTUPC
    participant ACCT as ACCTDAT檔案
    participant CUST as CUSTDAT檔案
    participant Screen as 畫面

    User->>CAUP: 進入帳戶更新功能
    CAUP->>CAUP: 判斷首次進入(EIBCALEN = 0)
    CAUP->>Screen: 顯示空白更新畫面
    
    User->>CAUP: 輸入帳戶號碼
    CAUP->>CAUP: 接收畫面輸入(1100-RECEIVE-MAP)
    CAUP->>CAUP: 驗證帳戶號碼格式(1200-EDIT-MAP-INPUTS)
    
    alt 帳戶號碼有效
        CAUP->>ACCT: READ 帳戶資料(2100-READ-ACCT-FILE)
        alt 帳戶存在
            ACCT-->>CAUP: 回傳帳戶資訊
            CAUP->>CUST: READ 客戶資料(2200-READ-CUST-FILE)
            alt 客戶存在
                CUST-->>CAUP: 回傳客戶資訊
                CAUP->>Screen: 顯示帳戶資料供編輯
                
                User->>CAUP: 修改資料並確認更新
                CAUP->>CAUP: 驗證輸入資料(1200-EDIT-MAP-INPUTS)
                CAUP->>CAUP: 電話號碼驗證(1260-EDIT-PHONE-NUM)
                CAUP->>CAUP: SSN驗證(1265-EDIT-SSN)
                CAUP->>CAUP: FICO分數驗證(1275-EDIT-FICO)
                CAUP->>CAUP: 州別郵遞區號驗證(1280-EDIT-STATE-ZIP)
                
                alt 資料驗證通過
                    CAUP->>CAUP: 併發更新檢查(2300-UPDATE-ACCT-FILE)
                    alt 無併發衝突
                        CAUP->>ACCT: REWRITE 更新帳戶(2300-UPDATE-ACCT-FILE)
                        CAUP->>CUST: REWRITE 更新客戶(2400-UPDATE-CUST-FILE)
                        ACCT-->>CAUP: 更新成功
                        CUST-->>CAUP: 更新成功
                        CAUP->>Screen: 顯示更新成功訊息
                    else 併發衝突
                        CAUP->>CAUP: SYNCPOINT ROLLBACK(9700-ROLLBACK-UPDATES)
                        CAUP->>Screen: 顯示併發錯誤訊息
                    end
                else 資料驗證失敗
                    CAUP->>Screen: 顯示驗證錯誤訊息
                end
            else 客戶不存在
                CUST-->>CAUP: NOTFND
                CAUP->>Screen: 顯示客戶不存在訊息
            end
        else 帳戶不存在
            ACCT-->>CAUP: NOTFND
            CAUP->>Screen: 顯示帳戶不存在訊息
        end
    else 帳戶號碼無效
        CAUP->>Screen: 顯示格式錯誤訊息
    end
    
    alt 使用者按PF3
        User->>CAUP: PF3 退出
        CAUP->>Screen: 返回選單程式
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCOUNT-ID | PIC 9(11) | BMS Map CACTUPA | COACTUP | Y | 帳戶號碼 |
| CREDIT-LIMIT | PIC S9(10)V99 | BMS Map CACTUPA | COACTUP | N | 信用額度 |
| CASH-CREDIT-LIMIT | PIC S9(10)V99 | BMS Map CACTUPA | COACTUP | N | 現金信用額度 |
| ACCOUNT-STATUS | PIC X(1) | BMS Map CACTUPA | COACTUP | N | 帳戶狀態 |
| CUSTOMER-PHONE | PIC X(15) | BMS Map CACTUPA | COACTUP | N | 客戶電話 |
| CUSTOMER-SSN | PIC 9(9) | BMS Map CACTUPA | COACTUP | N | 客戶SSN |
| FICO-SCORE | PIC 9(3) | BMS Map CACTUPA | COACTUP | N | FICO信用分數 |
| STATE-ZIP | PIC X(12) | BMS Map CACTUPA | COACTUP | N | 州別郵遞區號 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ACCOUNT-INFO | ACCT-UPDATE-RECORD | BMS Map CACTUPA | COACTUP | 帳戶完整資訊 |
| CUSTOMER-INFO | CUST-UPDATE-RECORD | BMS Map CACTUPA | COACTUP | 客戶完整資訊 |
| ERROR-MESSAGE | PIC X(78) | BMS Map CACTUPA | COACTUP | 錯誤訊息顯示 |
| SUCCESS-MESSAGE | PIC X(78) | BMS Map CACTUPA | COACTUP | 成功訊息顯示 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| ACCTDAT | ACCT-UPDATE-RECORD (300 bytes) | RANDOM READ/REWRITE | 帳戶主檔維護 |
| CUSTDAT | CUST-UPDATE-RECORD (300 bytes) | RANDOM READ/REWRITE | 客戶主檔維護 |
| CXACAIX | [待確認] | RANDOM READ | 卡片帳戶關聯檔查詢 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-CAUP-001 | 信用額度不可為負數 | Line 1200+ |
| BC-CAUP-002 | 帳戶狀態必須為有效值(Y/N) | Line 1200+ |
| BC-CAUP-003 | 電話號碼格式驗證(US-PHONE-NUM) | Line 1260+ |
| BC-CAUP-004 | SSN格式驗證(US-SSN) | Line 1265+ |
| BC-CAUP-005 | FICO分數範圍驗證(300-850) | Line 1275+ |
| BC-CAUP-006 | 州別郵遞區號交叉驗證(US-STATE-ZIP-CD) | Line 1280+ |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 帳戶不存在 | 帳戶號碼不存在 | 停留畫面重新輸入 | Line 9300+ |
| 檔案鎖定 | 檔案使用中，請稍後再試 | 停留畫面 | Line 9600+ |
| 資料格式錯誤 | 輸入資料格式不正確 | 停留畫面修正 | Line 1200+ |
| 併發更新衝突 | 資料已被他人異動，請重新檢視 | SYNCPOINT ROLLBACK | Line 9700+ |
| 電話號碼格式錯誤 | 電話號碼格式不正確 | 停留畫面修正 | Line 1260+ |
| SSN格式錯誤 | SSN格式不正確 | 停留畫面修正 | Line 1265+ |
| FICO分數超出範圍 | FICO分數必須在300-850之間 | 停留畫面修正 | Line 1275+ |
| 州別郵遞區號不符 | 州別與郵遞區號不符 | 停留畫面修正 | Line 1280+ |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COACTUPC | 主要處理程式 |
| BMS Map | CACTUPA | 帳戶更新畫面 |
| Copybook | CVCRD01Y | 共用資料結構 |
| Copybook | COACTUP | 帳戶更新畫面結構 |
| Copybook | CVACT01Y | 帳戶資料結構 |
| Copybook | CVACT03Y | 帳戶擴充資料結構 |
| Copybook | CVCUS01Y | 客戶資料結構 |
| 檔案 | ACCTDAT | 帳戶主檔 (READ/REWRITE) |
| 檔案 | CUSTDAT | 客戶主檔 (READ/REWRITE) |
| 檔案 | CXACAIX | 卡片帳戶關聯檔 (READ) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

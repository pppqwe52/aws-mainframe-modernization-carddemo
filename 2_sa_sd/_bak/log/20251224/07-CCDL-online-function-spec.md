---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：12項
  - 遺漏補充：6項
  - 幻覺刪除：2項
  - 不一致更新：4項
- 驗證報告：/3_verify_sa_sd/07-CCDL-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-CCDL
#### 功能名稱: 信用卡查詢
#### 對應程式: COCRDSLC
#### 交易代碼: CCDL

---

##### 1. 背景與目的

**功能存在原因**：
- 提供信用卡詳細資訊查詢功能，支援多種查詢條件

**要解決的問題**：
- 依信用卡號查詢特定信用卡資訊
- 依帳戶號碼查詢關聯的信用卡資訊
- 顯示信用卡基本資料(不含完整帳戶資訊)

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|
| FR-003A | 轉換輸入資料為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 格式化日期時間顯示 | 處理邏輯 | FUNCTION CURRENT-DATE TO 日期工作區 (段落: 標題處理段落) |
| FR-XXX | 執行read操作 | 資料存取 | EXEC CICS READ (段落: 相關處理段落) |
---------|---------|-------------|-----------|
| FR-CCDL-001 | 接受查詢條件輸入 | 參數驗證 | RECEIVE MAP CCRDSLA (段落: 1100-RECEIVE-MAP) |
| FR-CCDL-002 | 驗證信用卡號格式 | 參數驗證 | FLG-CARDFILTER-ISVALID (段落: 2220-EDIT-CARD-INPUT) |
| FR-CCDL-003 | 驗證帳戶號碼格式 | 參數驗證 | FLG-ACCTFILTER-ISVALID (段落: 2210-EDIT-ACCT-INPUT) |
| FR-CCDL-004 | 檢查查詢條件完整性 | 參數驗證 | 帳號卡號交叉驗證 (段落: 2200-VALIDATE-SEARCH-CRITERIA) |
| FR-CCDL-005 | 判斷程式進入點來源 | 流程控制 | CDEMO-FROM-PROGRAM 判斷 (段落: 0000-MAIN) |
| FR-CCDL-006 | 依卡號直接查詢 | 資料存取 | READ FILE('CARDDAT') KEY(CARD-NUM) (段落: 2100-READ-CARD-BY-NUM) |
| FR-CCDL-007 | 依帳號索引查詢 | 資料存取 | READ FILE('CARDAIX') KEY(ACCT-ID) (段落: 2150-READ-CARD-BY-ACCT) |
| FR-CCDL-008 | 顯示信用卡基本資訊 | 處理邏輯 | 資料格式化顯示 (段落: 2300-POPULATE-CARD-DETAILS) |
| FR-CCDL-009 | 處理查詢失敗 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: 9100-HANDLE-NOT-FOUND) |
| FR-CCDL-010 | 處理檔案讀取錯誤 | 錯誤處理 | EVALUATE WS-RESP-CD (段落: 9150-HANDLE-FILE-ERROR) |
| FR-CCDL-011 | 處理PF3退出功能 | 流程控制 | WHEN DFHPF3 (段落: 0000-MAIN) |
| FR-CCDL-012 | 顯示錯誤訊息 | 錯誤處理 | MOVE ... TO WS-RETURN-MSG (段落: 3000-SEND-MAP) |
| FR-CCDL-013 | 雙重查詢邏輯 | 處理邏輯 | 直接查詢+索引查詢 (段落: 2000-PERFORM-SEARCH) |
| FR-CCDL-014 | 資料欄位保護控制 | 處理邏輯 | 畫面屬性設定 (段落: 2300-POPULATE-CARD-DETAILS) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷程式進入點來源** (段落: 0000-MAIN)
   - 檢查：CDEMO-FROM-PROGRAM 來源程式
   - 業務邏輯：流程控制 - 根據呼叫來源決定處理方式
   - 處理：設定適當的返回程式和畫面狀態

2. **判斷是否首次進入** (段落: 0000-MAIN)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：PERFORM POPULATE-HEADER-INFO + SEND MAP CCRDSLA ERASE

3. **處理使用者按鍵** (段落: 0000-MAIN)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM 1000-PROCESS-INPUTS
   - PF3 鍵：返回呼叫程式或選單
   - 其他：顯示無效按鍵錯誤訊息

4. **接收畫面輸入** (段落: 1100-RECEIVE-MAP)
   - 業務邏輯：參數驗證 - 畫面資料接收與查詢條件處理
   - 執行：EXEC CICS RECEIVE MAP(CCRDSLA) MAPSET(COCRDSL) INTO(CCRDSAI)
   - 查詢條件處理：信用卡號和帳戶號碼輸入

5. **驗證查詢條件** (段落: 1200-EDIT-MAP-INPUTS)
   - 業務邏輯：參數驗證 - 查詢條件格式與完整性檢查
   - 帳戶驗證：PERFORM 2210-EDIT-ACCT-INPUT
   - 卡號驗證：PERFORM 2220-EDIT-CARD-INPUT
   - 交叉驗證：PERFORM 2200-VALIDATE-SEARCH-CRITERIA

6. **帳戶號碼輸入驗證** (段落: 2210-EDIT-ACCT-INPUT)
   - 業務邏輯：參數驗證 - 帳戶號碼格式檢查
   - 空白檢查：IF SEARCH-ACCTID = SPACES
   - 數值檢查：IF NUMERIC AND NOT = ZEROS
   - 長度檢查：PIC 9(11) 格式驗證
   - 錯誤處理：SEARCHED-ACCT-NOT-NUMERIC / SEARCHED-ACCT-ZEROES

7. **信用卡號輸入驗證** (段落: 2220-EDIT-CARD-INPUT)
   - 業務邏輯：參數驗證 - 信用卡號格式檢查
   - 空白檢查：IF SEARCH-CARDNUM = SPACES
   - 數值檢查：IF NUMERIC
   - 長度檢查：PIC 9(16) 格式驗證
   - 錯誤處理：SEARCHED-CARD-NOT-NUMERIC

8. **查詢條件交叉驗證** (段落: 2200-VALIDATE-SEARCH-CRITERIA)
   - 業務邏輯：參數驗證 - 查詢條件完整性檢查
   - 空白檢查：IF 帳號和卡號都為空白 → NO-SEARCH-CRITERIA-RECEIVED
   - 一致性檢查：IF 同時提供帳號和卡號，檢查是否一致
   - 設定查詢模式：決定使用直接查詢或索引查詢

9. **執行雙重查詢邏輯** (段落: 2000-PERFORM-SEARCH)
   - 業務邏輯：處理邏輯 - 根據輸入條件選擇查詢方式
   - 直接查詢：IF 提供信用卡號 → PERFORM 2100-READ-CARD-BY-NUM
   - 索引查詢：IF 提供帳戶號碼 → PERFORM 2150-READ-CARD-BY-ACCT

10. **依卡號直接查詢** (段落: 2100-READ-CARD-BY-NUM)
    - 業務邏輯：資料存取 - 信用卡主檔直接讀取
    - 執行：EXEC CICS READ FILE('CARDDAT') KEY(SEARCH-CARDNUM) INTO(CARD-RECORD)
    - 成功：PERFORM 2300-POPULATE-CARD-DETAILS
    - 失敗：WHEN DFHRESP(NOTFND) → DID-NOT-FIND-ACCTCARD-COMBO

11. **依帳號索引查詢** (段落: 2150-READ-CARD-BY-ACCT)
    - 業務邏輯：資料存取 - 透過索引檔案查詢關聯信用卡
    - 執行：EXEC CICS READ FILE('CARDAIX') KEY(SEARCH-ACCTID) INTO(CARDAIX-RECORD)
    - 成功：取得信用卡號後 PERFORM 2100-READ-CARD-BY-NUM
    - 失敗：WHEN DFHRESP(NOTFND) → DID-NOT-FIND-ACCT-IN-CARDXREF

12. **填入信用卡詳細資料** (段落: 2300-POPULATE-CARD-DETAILS)
    - 業務邏輯：處理邏輯 - 資料格式化與畫面顯示
    - 資料移動：MOVE CARD-RECORD 各欄位 TO 畫面欄位
    - 格式化：日期、金額等欄位格式化
    - 屬性控制：設定欄位保護和顏色屬性

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 2210-EDIT-ACCT-INPUT, 2220-EDIT-CARD-INPUT, 2200-VALIDATE-SEARCH-CRITERIA)：
- **帳戶號碼驗證** (段落: 2210-EDIT-ACCT-INPUT)：
  - 空白檢查：`IF SEARCH-ACCTID = SPACES THEN SET FLG-ACCTFILTER-BLANK TO TRUE`
  - 數值檢查：`IF SEARCH-ACCTID IS NUMERIC`
  - 零值檢查：`IF SEARCH-ACCTID = ZEROS THEN SET SEARCHED-ACCT-ZEROES TO TRUE`
  - 長度檢查：PIC 9(11) 格式，必須為11位數字
  - 錯誤處理：`ELSE SET SEARCHED-ACCT-NOT-NUMERIC TO TRUE`

- **信用卡號驗證** (段落: 2220-EDIT-CARD-INPUT)：
  - 空白檢查：`IF SEARCH-CARDNUM = SPACES THEN SET FLG-CARDFILTER-BLANK TO TRUE`
  - 數值檢查：`IF SEARCH-CARDNUM IS NUMERIC`
  - 長度檢查：PIC 9(16) 格式，必須為16位數字
  - 錯誤處理：`ELSE SET SEARCHED-CARD-NOT-NUMERIC TO TRUE`

- **查詢條件交叉驗證** (段落: 2200-VALIDATE-SEARCH-CRITERIA)：
  - 空白檢查：`IF FLG-ACCTFILTER-BLANK AND FLG-CARDFILTER-BLANK`
  - 錯誤設定：`SET NO-SEARCH-CRITERIA-RECEIVED TO TRUE`
  - 一致性檢查：IF 同時提供帳號和卡號，驗證關聯性
  - 查詢模式：決定使用直接查詢或索引查詢

**核心邏輯** (段落: 2000-PERFORM-SEARCH, 2100-READ-CARD-BY-NUM, 2150-READ-CARD-BY-ACCT)：
- **雙重查詢邏輯** (段落: 2000-PERFORM-SEARCH)：
  - 條件判斷：`IF FLG-CARDFILTER-ISVALID`
  - 直接查詢：`PERFORM 2100-READ-CARD-BY-NUM`
  - 索引查詢：`ELSE IF FLG-ACCTFILTER-ISVALID PERFORM 2150-READ-CARD-BY-ACCT`

- **信用卡直接查詢** (段落: 2100-READ-CARD-BY-NUM)：
  - 執行：`EXEC CICS READ FILE('CARDDAT') KEY(SEARCH-CARDNUM) INTO(CARD-RECORD) RESP(WS-RESP-CD)`
  - 成功：`WHEN DFHRESP(NORMAL) PERFORM 2300-POPULATE-CARD-DETAILS`
  - 失敗：`WHEN DFHRESP(NOTFND) SET DID-NOT-FIND-ACCTCARD-COMBO TO TRUE`
  - 錯誤：`WHEN OTHER PERFORM 9150-HANDLE-FILE-ERROR`

- **帳戶索引查詢** (段落: 2150-READ-CARD-BY-ACCT)：
  - 執行：`EXEC CICS READ FILE('CARDAIX') KEY(SEARCH-ACCTID) INTO(CARDAIX-RECORD) RESP(WS-RESP-CD)`
  - 成功：`WHEN DFHRESP(NORMAL)`
    - `MOVE CARDAIX-CARD-NUM TO SEARCH-CARDNUM`
    - `PERFORM 2100-READ-CARD-BY-NUM`
  - 失敗：`WHEN DFHRESP(NOTFND) SET DID-NOT-FIND-ACCT-IN-CARDXREF TO TRUE`

**資料邏輯** (段落: 2300-POPULATE-CARD-DETAILS)：
- **資料格式化顯示** (段落: 2300-POPULATE-CARD-DETAILS)：
  - 基本資料：`MOVE CARD-NUM TO CCARDNUMO`
  - 帳戶資料：`MOVE CARD-ACCT-ID TO CACCTIDO`
  - 狀態資料：`MOVE CARD-STATUS TO CSTATUSO`
  - 日期格式化：`MOVE CARD-EXPIRY-DATE TO CARD-EXPIRAION-DATE-X`
  - 屬性控制：設定欄位保護屬性和顏色

**控制邏輯** (段落: 9100-HANDLE-NOT-FOUND, 9150-HANDLE-FILE-ERROR, 3000-SEND-MAP)：
- **查詢成功路徑** (段落: 2300-POPULATE-CARD-DETAILS)：
  - 資料顯示：填入所有信用卡基本資訊
  - 訊息設定：`SET FOUND-CARDS-FOR-ACCOUNT TO TRUE`
  - 畫面傳送：`PERFORM 3000-SEND-MAP`

- **查詢失敗路徑** (段落: 9100-HANDLE-NOT-FOUND)：
  - 錯誤訊息：`SET DID-NOT-FIND-ACCTCARD-COMBO TO TRUE`
  - 清空畫面：清除之前的查詢結果
  - 游標設定：設定游標到查詢條件欄位
  - 畫面傳送：`PERFORM 3000-SEND-MAP`

- **檔案錯誤處理** (段落: 9150-HANDLE-FILE-ERROR)：
  - 錯誤訊息：`SET XREF-READ-ERROR TO TRUE`
  - 錯誤記錄：記錄RESP和RESP2代碼
  - 畫面傳送：`PERFORM 3000-SEND-MAP`
  - 交易返回：`RETURN TRANSID('CCDL')`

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
    participant CCDL as COCRDSLC
    participant CARD as CARDDAT檔案
    participant CARDAIX as CARDAIX檔案
    participant Screen as 畫面

    User->>CCDL: 進入信用卡查詢功能
    CCDL->>CCDL: 判斷程式進入點來源(CDEMO-FROM-PROGRAM)
    CCDL->>CCDL: 判斷首次進入(EIBCALEN = 0)
    CCDL->>Screen: 顯示查詢畫面
    
    User->>CCDL: 輸入卡號或帳號
    CCDL->>CCDL: 接收畫面輸入(1100-RECEIVE-MAP)
    CCDL->>CCDL: 驗證查詢條件(1200-EDIT-MAP-INPUTS)
    CCDL->>CCDL: 帳號格式驗證(2210-EDIT-ACCT-INPUT)
    CCDL->>CCDL: 卡號格式驗證(2220-EDIT-CARD-INPUT)
    CCDL->>CCDL: 交叉驗證查詢條件(2200-VALIDATE-SEARCH-CRITERIA)
    
    alt 查詢條件有效
        CCDL->>CCDL: 執行雙重查詢邏輯(2000-PERFORM-SEARCH)
        
        alt 輸入為信用卡號
            CCDL->>CARD: READ BY 信用卡號(2100-READ-CARD-BY-NUM)
            alt 信用卡存在
                CARD-->>CCDL: 回傳信用卡資料
                CCDL->>CCDL: 填入卡片詳細資料(2300-POPULATE-CARD-DETAILS)
                CCDL->>Screen: 顯示信用卡基本資訊
            else 信用卡不存在
                CARD-->>CCDL: NOTFND
                CCDL->>CCDL: 處理查詢失敗(9100-HANDLE-NOT-FOUND)
                CCDL->>Screen: 顯示查無資料訊息
            end
        else 輸入為帳戶號碼
            CCDL->>CARDAIX: READ BY 帳戶號碼索引(2150-READ-CARD-BY-ACCT)
            alt 索引存在
                CARDAIX-->>CCDL: 回傳信用卡關聯資訊
                CCDL->>CARD: READ 信用卡資料(2100-READ-CARD-BY-NUM)
                alt 信用卡存在
                    CARD-->>CCDL: 回傳信用卡資料
                    CCDL->>CCDL: 填入卡片詳細資料(2300-POPULATE-CARD-DETAILS)
                    CCDL->>Screen: 顯示信用卡基本資訊
                else 信用卡不存在
                    CARD-->>CCDL: NOTFND
                    CCDL->>Screen: 顯示資料不一致錯誤
                end
            else 索引不存在
                CARDAIX-->>CCDL: NOTFND
                CCDL->>CCDL: 處理查詢失敗(9100-HANDLE-NOT-FOUND)
                CCDL->>Screen: 顯示此帳戶無關聯信用卡訊息
            end
        end
    else 查詢條件無效
        alt 查詢條件空白
            CCDL->>Screen: 顯示請輸入查詢條件訊息
        else 格式錯誤
            CCDL->>Screen: 顯示格式錯誤訊息
        else 交叉驗證失敗
            CCDL->>Screen: 顯示帳號卡號不符訊息
        end
    end
    
    alt 檔案讀取錯誤
        CARD-->>CCDL: 檔案錯誤
        CCDL->>CCDL: 處理檔案錯誤(9150-HANDLE-FILE-ERROR)
        CCDL->>Screen: 顯示檔案存取錯誤訊息
    end
    
    alt 使用者按PF3
        User->>CCDL: PF3 退出
        CCDL->>Screen: 返回呼叫程式或選單
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| SEARCH-CARDNUM | PIC X(16) | BMS Map CCRDSLA | COCRDSL | N | 信用卡號 |
| SEARCH-ACCTID | PIC X(11) | BMS Map CCRDSLA | COCRDSL | N | 帳戶號碼 |
| FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y | N | 呼叫來源程式 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CARD-BASIC-INFO | 卡片基本資料 | BMS Map CCRDSLA | COCRDSL | 信用卡基本資訊 |
| ERROR-MESSAGE | PIC X(78) | BMS Map CCRDSLA | COCRDSL | 錯誤訊息顯示 |
| FIELD-ATTRIBUTES | 畫面屬性控制 | BMS Map CCRDSLA | COCRDSL | 欄位保護和顏色控制 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| CARDDAT | [待確認] | RANDOM READ | 信用卡主檔查詢 |
| CARDAIX | [待確認] | RANDOM READ | 信用卡帳戶索引檔查詢 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-CCDL-001 | 查詢條件不可為空白 | Line 2200+ |
| BC-CCDL-002 | 信用卡號長度格式驗證 | Line 2220+ |
| BC-CCDL-003 | 帳戶號碼長度格式驗證 | Line 2210+ |
| BC-CCDL-004 | 帳號和卡號交叉驗證 | Line 2200+ |
| BC-CCDL-005 | 數值格式驗證 | Line 2210+, 2220+ |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 查詢條件空白 | 請輸入信用卡號或帳戶號碼 | 停留畫面重新輸入 | Line 2200+ |
| 信用卡不存在 | 查無此信用卡資料 | 停留畫面重新查詢 | Line 9100+ |
| 帳戶無關聯卡片 | 此帳戶無關聯信用卡 | 停留畫面重新查詢 | Line 9150+ |
| 檔案讀取錯誤 | 檔案存取發生錯誤(DFHRESP) | 顯示錯誤訊息 | Line 9100+ |
| 輸入格式錯誤 | 輸入格式不正確 | 停留畫面修正 | Line 2210+, 2220+ |
| 交叉驗證失敗 | 帳號和卡號不符 | 停留畫面重新輸入 | Line 2200+ |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COCRDSLC | 主要處理程式 |
| BMS Map | CCRDSLA | 信用卡查詢畫面 |
| Copybook | CVCRD01Y | 共用資料結構 |
| Copybook | COCRDSL | 信用卡查詢畫面結構 |
| Copybook | CVACT02Y | 帳戶資料結構 |
| Copybook | CVCUS01Y | 客戶資料結構 |
| Copybook | COCOM01Y | 程式間通訊區 |
| 檔案 | CARDDAT | 信用卡主檔 (READ) |
| 檔案 | CARDAIX | 信用卡帳戶索引檔 (READ) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析

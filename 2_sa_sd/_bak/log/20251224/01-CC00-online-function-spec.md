---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：格式統一化
- 修正類型：標題層級、章節結構統一
- 驗證報告：/3_verify_sa_sd/01-CC00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證  
#### 對應程式: COSGN00C
#### 交易代碼: CC00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供 CardDemo 應用系統的使用者身分驗證機制，確保系統安全性
- 作為系統的入口點，控制使用者存取權限

**要解決的問題**：
- 驗證使用者帳號與密碼的正確性
- 區分一般使用者與管理員權限
- 根據使用者類型導向不同的功能選單
- 提供友善的登入介面與錯誤訊息

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|

---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入帳號與密碼 | 參數驗證 | RECEIVE MAP COSGN0A (段落: PROCESS-ENTER-KEY) |
| FR-002 | 驗證帳號格式（不可為空白或LOW-VALUES） | 參數驗證 | IF USERIDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY) |
| FR-003 | 驗證密碼格式（不可為空白或LOW-VALUES） | 參數驗證 | IF PASSWDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY) |
| FR-003A | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID (段落: PROCESS-ENTER-KEY) |
| FR-003B | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD (段落: PROCESS-ENTER-KEY) |
| FR-003C | 複製使用者ID到COMMAREA | 處理邏輯 | MOVE FUNCTION UPPER-CASE(USERIDI) TO CDEMO-USER-ID (段落: PROCESS-ENTER-KEY) |
| FR-004 | 查詢使用者安全檔案 | 資料存取 | READ FILE('USRSEC') KEY(WS-USER-ID) (段落: READ-USER-SEC-FILE) |
| FR-005 | 比對使用者密碼 | 處理邏輯 | IF SEC-USR-PWD NOT = WS-USER-PWD (段落: READ-USER-SEC-FILE) |
| FR-006 | 檢查使用者類型 | 處理邏輯 | SEC-USR-TYPE 欄位判斷 (段落: READ-USER-SEC-FILE) |
| FR-007 | 判斷使用者類型權限 | 安全控制 | IF SEC-USR-TYPE = 'A' (段落: READ-USER-SEC-FILE) |
| FR-008 | 處理檔案讀取失敗 | 錯誤處理 | EVALUATE WS-RESP-CD WHEN DFHRESP(NOTFND) (段落: READ-USER-SEC-FILE) |
| FR-009 | 轉向管理員選單 | 流程控制 | XCTL PROGRAM('COADM01C') COMMAREA(CARDDEMO-COMMAREA) (段落: READ-USER-SEC-FILE) |
| FR-010 | 轉向一般使用者選單 | 流程控制 | XCTL PROGRAM('COMEN01C') COMMAREA(CARDDEMO-COMMAREA) (段落: READ-USER-SEC-FILE) |
| FR-011 | 維持交易狀態 | 流程控制 | RETURN TRANSID('CC00') (段落: MAIN-PARA) |
| FR-012 | 顯示錯誤訊息 | 錯誤處理 | MOVE ... TO ERRMSGO (段落: PROCESS-ENTER-KEY) |
| FR-013 | 處理 PF3 鍵退出功能 | 流程控制 | WHEN DFHPF3 (段落: MAIN-PARA) |
| FR-014 | 顯示系統資訊（日期、時間、系統ID） | 處理邏輯 | POPULATE-HEADER-INFO (段落: POPULATE-HEADER-INFO) |
| FR-015 | 取得應用系統ID | 處理邏輯 | EXEC CICS ASSIGN APPLID(WS-APPLID) (段落: POPULATE-HEADER-INFO) |
| FR-016 | 取得系統ID | 處理邏輯 | EXEC CICS ASSIGN SYSID(WS-SYSID) (段落: POPULATE-HEADER-INFO) |
| FR-017 | 顯示純文字訊息 | 流程控制 | EXEC CICS SEND TEXT FROM(CCDA-MSG-THANK-YOU) (段落: MAIN-PARA) |
| FR-018 | 格式化日期時間顯示 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO) |
| FR-019 | 設定COMMAREA使用者資訊 | 處理邏輯 | MOVE SEC-USR-ID TO CDEMO-USER-ID (段落: READ-USER-SEC-FILE) |
| FR-020 | 設定COMMAREA使用者類型 | 處理邏輯 | MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE (段落: READ-USER-SEC-FILE) |
| FR-021 | 處理無效按鍵 | 錯誤處理 | WHEN OTHER (段落: MAIN-PARA) |
| FR-022 | 游標位置控制 | 流程控制 | SEND MAP COSGN0A DATAONLY CURSOR (段落: PROCESS-ENTER-KEY) |

---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入帳號與密碼 | 參數驗證 | RECEIVE MAP COSGN0A (段落: PROCESS-ENTER-KEY) |
| FR-002 | 驗證帳號格式（8位英數字） | 參數驗證 | IF USERIDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY) |
| FR-003 | 驗證密碼長度（至少6位） | 參數驗證 | IF PASSWDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY) |
| FR-003A | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID (段落: PROCESS-ENTER-KEY) |
| FR-003B | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD (段落: PROCESS-ENTER-KEY) |
| FR-004 | 查詢使用者安全檔案 | 資料存取 | READ FILE('USRSEC') KEY(WS-USER-ID) (段落: READ-USER-SEC-FILE) |
| FR-005 | 比對使用者密碼 | 處理邏輯 | IF SEC-USR-PWD NOT = WS-USER-PWD (段落: READ-USER-SEC-FILE) |
| FR-006 | 檢查使用者狀態 | 處理邏輯 | SEC-USR-TYPE 欄位判斷 (段落: READ-USER-SEC-FILE) |
| FR-007 | 判斷使用者類型權限 | 安全控制 | IF SEC-USR-TYPE = 'A' (段落: READ-USER-SEC-FILE) |
| FR-008 | 處理登入失敗 | 錯誤處理 | HANDLE CONDITION NOTFND (段落: READ-USER-SEC-FILE) |
| FR-009 | 轉向管理員選單 | 流程控制 | XCTL PROGRAM('COADM01C') (段落: READ-USER-SEC-FILE) |
| FR-010 | 轉向一般使用者選單 | 流程控制 | XCTL PROGRAM('COMEN01C') (段落: READ-USER-SEC-FILE) |
| FR-011 | 維持交易狀態 | 流程控制 | RETURN TRANSID('CC00') (段落: MAIN-PARA) |
| FR-012 | 顯示錯誤訊息 | 錯誤處理 | MOVE ... TO ERRMSGO (段落: PROCESS-ENTER-KEY) |
| FR-013 | 處理 PF3 鍵退出功能 | 流程控制 | WHEN DFHPF3 (段落: MAIN-PARA) |
| FR-014 | 顯示系統資訊（日期、時間、系統ID） | 處理邏輯 | POPULATE-HEADER-INFO (段落: POPULATE-HEADER-INFO) |
| FR-015 | 取得應用系統ID | 處理邏輯 | EXEC CICS ASSIGN APPLID(WS-APPLID) (段落: POPULATE-HEADER-INFO) |
| FR-016 | 取得系統ID | 處理邏輯 | EXEC CICS ASSIGN SYSID(WS-SYSID) (段落: POPULATE-HEADER-INFO) |
| FR-017 | 顯示純文字訊息 | 流程控制 | EXEC CICS SEND TEXT FROM(CCDA-MSG-THANK-YOU) (段落: MAIN-PARA) |
| FR-018 | 格式化日期時間顯示 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO) |

---

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：PERFORM POPULATE-HEADER-INFO + SEND MAP COSGN0A ERASE

2. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM PROCESS-ENTER-KEY
   - PF3 鍵：SEND TEXT FROM(CCDA-MSG-THANK-YOU) + RETURN
   - 其他：顯示無效按鍵錯誤訊息

3. **輸入參數驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 帳號密碼格式檢查
   - 帳號必填：IF USERIDI = SPACES OR LOW-VALUES
   - 密碼必填：IF PASSWDI = SPACES OR LOW-VALUES
   - 錯誤處理：設定錯誤訊息並返回畫面

4. **輸入資料轉換** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 資料標準化處理
   - 帳號轉大寫：FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID, CDEMO-USER-ID
   - 密碼轉大寫：FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD
   - 目的：確保大小寫一致性，避免比對錯誤

5. **使用者安全檔案查詢** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 使用者資料讀取
   - 執行：EXEC CICS READ FILE('USRSEC') KEY(WS-USER-ID) INTO(SEC-USER-DATA) RESP(WS-RESP-CD)
   - 錯誤處理：EVALUATE WS-RESP-CD

6. **密碼比對與狀態檢查** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：處理邏輯 - 身分驗證核心邏輯
   - 密碼比對：IF SEC-USR-PWD NOT = WS-USER-PWD
   - 失敗處理：設定錯誤訊息並返回畫面

7. **權限判斷與選單導向** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：安全控制 + 流程控制 - 授權與導航
   - IF SEC-USR-TYPE = 'A' THEN XCTL PROGRAM('COADM01C')
   - ELSE XCTL PROGRAM('COMEN01C')

8. **錯誤處理與訊息顯示** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：錯誤處理 - 異常情況處理
   - 顯示錯誤訊息於畫面：MOVE ... TO ERRMSGO
   - RETURN TRANSID('CC00') 停留原畫面

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **帳號驗證**：
  - 必填檢查：`IF USERIDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Please enter User ID ...'
  - 長度限制：PIC X(8) 定義，系統自動截斷超長輸入
  - 格式規則：接受所有可列印字元 (程式碼未限制特殊字元)

- **密碼驗證**：
  - 必填檢查：`IF PASSWDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Please enter Password ...'
  - 長度限制：PIC X(8) 定義，系統自動截斷超長輸入

**資料轉換邏輯** (段落: PROCESS-ENTER-KEY)：
- **大小寫轉換**：
  - 帳號標準化：`MOVE FUNCTION UPPER-CASE(USERIDI OF COSGN0AI) TO WS-USER-ID, CDEMO-USER-ID`
  - 密碼標準化：`MOVE FUNCTION UPPER-CASE(PASSWDI OF COSGN0AI) TO WS-USER-PWD`
  - 目的：確保與檔案中儲存的大寫資料一致，避免大小寫差異造成比對失敗

- **日期時間處理** (段落: POPULATE-HEADER-INFO)：
  - 取得系統日期：`MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA`
  - 格式化日期：`MOVE WS-CURDATE-DATA(1:8) TO WS-CURDATE`
  - 格式化時間：`MOVE WS-CURDATE-DATA(9:6) TO WS-CURTIME`
  - 顯示格式：MM/DD/YY 和 HH:MM:SS

**核心邏輯** (段落: READ-USER-SEC-FILE)：
- **使用者查詢** (段落: READ-USER-SEC-FILE)：
  - 執行：`EXEC CICS READ FILE('USRSEC') KEY(WS-USER-ID) INTO(SEC-USER-DATA) RESP(WS-RESP-CD)`
  - 檔案不存在：`WHEN DFHRESP(NOTFND)` → 錯誤訊息 'User not found. Try again ...'
  - 其他錯誤：`WHEN OTHER` → 錯誤訊息 'Unable to verify the User ...'

- **密碼比對** (段落: READ-USER-SEC-FILE)：
  - 判斷：`IF SEC-USR-PWD NOT = WS-USER-PWD`
  - 失敗處理：錯誤訊息 'Wrong Password. Try again ...'

- **權限判斷** (段落: READ-USER-SEC-FILE)：
  - `IF SEC-USR-TYPE = 'A' THEN`
    - `MOVE SEC-USR-ID TO CDEMO-USER-ID`
    - `MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE`
    - `EXEC CICS XCTL PROGRAM('COADM01C') COMMAREA(CARDDEMO-COMMAREA)`
  - `ELSE`
    - `MOVE SEC-USR-ID TO CDEMO-USER-ID`
    - `MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE`
    - `EXEC CICS XCTL PROGRAM('COMEN01C') COMMAREA(CARDDEMO-COMMAREA)`

**資料邏輯** (段落: READ-USER-SEC-FILE)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ FILE('USRSEC') KEY(WS-USER-ID) INTO(SEC-USER-DATA) RESP(WS-RESP-CD)`
  - 存取方式：隨機讀取 (RANDOM READ)
  - 主鍵：使用者帳號 (SEC-USR-ID)
  - 回應碼處理：EVALUATE WS-RESP-CD 檢查各種錯誤情況

**控制邏輯** (段落: READ-USER-SEC-FILE, PROCESS-ENTER-KEY)：
- **成功路徑** (段落: READ-USER-SEC-FILE)：
  - `EXEC CICS XCTL PROGRAM(目標程式) COMMAREA(CARDDEMO-COMMAREA) LENGTH(LENGTH OF CARDDEMO-COMMAREA)`
  - 傳遞使用者資訊至目標程式
  
- **失敗路徑** (段落: PROCESS-ENTER-KEY)：
  - `MOVE 錯誤訊息 TO ERRMSGO`
  - `PERFORM POPULATE-HEADER-INFO`
  - `SEND MAP COSGN0A DATAONLY CURSOR`
  - `RETURN TRANSID('CC00')`
  - 停留原畫面，顯示錯誤訊息並設定游標位置

**系統介面邏輯** (段落: POPULATE-HEADER-INFO)：
- **系統資訊取得**：
  - 應用系統ID：`EXEC CICS ASSIGN APPLID(WS-APPLID) RESP(WS-RESP-CD)`
  - 系統ID：`EXEC CICS ASSIGN SYSID(WS-SYSID) RESP(WS-RESP-CD)`
  - 錯誤處理：IF WS-RESP-CD NOT = DFHRESP(NORMAL) 則使用預設值

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COSGN00C as COSGN00C<br/>登入程式
    participant USRSEC as USRSEC<br/>使用者檔案
    participant COADM01C as COADM01C<br/>管理員選單
    participant COMEN01C as COMEN01C<br/>一般使用者選單

    User->>COSGN00C: 啟動交易 CC00
    
    alt 首次進入 (EIBCALEN = 0)
        COSGN00C->>COSGN00C: POPULATE-HEADER-INFO
        Note over COSGN00C: FUNCTION CURRENT-DATE<br/>ASSIGN APPLID/SYSID
        COSGN00C->>User: SEND MAP COSGN0A ERASE
    else 非首次進入
        COSGN00C->>COSGN00C: RECEIVE MAP COSGN0A
        
        alt 按下 ENTER 鍵
            COSGN00C->>COSGN00C: PROCESS-ENTER-KEY
            
            alt 輸入驗證失敗 (帳號或密碼空白)
                COSGN00C->>COSGN00C: 設定錯誤訊息
                COSGN00C->>User: SEND MAP DATAONLY CURSOR
                COSGN00C->>User: RETURN TRANSID('CC00')
            else 輸入驗證成功
                Note over COSGN00C: FUNCTION UPPER-CASE<br/>資料轉換處理
                COSGN00C->>COSGN00C: READ-USER-SEC-FILE
                COSGN00C->>USRSEC: READ FILE('USRSEC') KEY(WS-USER-ID)
                
                alt 使用者不存在 (RESP=DFHRESP(NOTFND))
                    USRSEC->>COSGN00C: NOTFND
                    COSGN00C->>COSGN00C: 設定錯誤訊息 'User not found'
                    COSGN00C->>User: SEND MAP DATAONLY CURSOR
                    COSGN00C->>User: RETURN TRANSID('CC00')
                else 檔案讀取錯誤 (OTHER)
                    USRSEC->>COSGN00C: 其他錯誤
                    COSGN00C->>COSGN00C: 設定錯誤訊息 'Unable to verify'
                    COSGN00C->>User: SEND MAP DATAONLY CURSOR
                    COSGN00C->>User: RETURN TRANSID('CC00')
                else 使用者存在 (RESP=DFHRESP(NORMAL))
                    USRSEC->>COSGN00C: 回傳使用者資料
                    
                    alt 密碼錯誤 (SEC-USR-PWD ≠ WS-USER-PWD)
                        COSGN00C->>COSGN00C: 設定錯誤訊息 'Wrong Password'
                        COSGN00C->>User: SEND MAP DATAONLY CURSOR
                        COSGN00C->>User: RETURN TRANSID('CC00')
                    else 密碼正確
                        Note over COSGN00C: 設定 COMMAREA<br/>MOVE SEC-USR-ID TO CDEMO-USER-ID<br/>MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE
                        
                        alt 管理員使用者 (SEC-USR-TYPE = 'A')
                            COSGN00C->>COADM01C: XCTL PROGRAM('COADM01C')
                            COADM01C->>User: 顯示管理員選單
                        else 一般使用者 (SEC-USR-TYPE ≠ 'A')
                            COSGN00C->>COMEN01C: XCTL PROGRAM('COMEN01C')
                            COMEN01C->>User: 顯示一般使用者選單
                        end
                    end
                end
            end
        else 按下 PF3 鍵
            COSGN00C->>User: SEND TEXT FROM(CCDA-MSG-THANK-YOU)
            COSGN00C->>User: RETURN (結束程式)
        else 按下其他鍵
            COSGN00C->>COSGN00C: 設定錯誤訊息 CCDA-MSG-INVALID-KEY
            COSGN00C->>User: SEND MAP DATAONLY
            COSGN00C->>User: RETURN TRANSID('CC00')
        end
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| USERIDI | PIC X(8) | BMS Map | COSGN00.CPY | Y | 使用者帳號 |
| PASSWDI | PIC X(8) | BMS Map | COSGN00.CPY | Y | 使用者密碼 |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COSGN00.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COSGN00.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COSGN00.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COSGN00.CPY | 標題一顯示 |
| TITLE02O | PIC X(40) | BMS Map | COSGN00.CPY | 標題二顯示 |
| CURDATEO | PIC X(8) | BMS Map | COSGN00.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(9) | BMS Map | COSGN00.CPY | 當前時間顯示 |
| APPLIDO | PIC X(8) | BMS Map | COSGN00.CPY | 應用系統ID |
| SYSIDO | PIC X(8) | BMS Map | COSGN00.CPY | 系統ID |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COSGN00C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CC00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-USRSEC-FILE | PIC X(8) | 'USRSEC  ' | 使用者安全檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-USER-ID | PIC X(8) | - | 使用者帳號工作區 |
| WS-USER-PWD | PIC X(8) | - | 使用者密碼工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM READ | 使用者安全驗證檔案 |

**COMMAREA 結構**：
| 欄位名稱 | 資料型態 | 用途說明 |
|---------|---------|----------|
| CDEMO-FROM-TRANID | PIC X(4) | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | 來源程式名稱 |
| CDEMO-USER-ID | PIC X(8) | 登入使用者ID |
| CDEMO-USER-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| CDEMO-PGM-CONTEXT | PIC 9(1) | 程式執行環境 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 使用者ID 長度限制 8 字元 | PIC X(8) 定義 |
| BC-002 | 密碼長度限制 8 字元 | PIC X(8) 定義 |
| BC-003 | 使用者ID 不可為空白或 LOW-VALUES | PROCESS-ENTER-KEY 段落 |
| BC-004 | 密碼不可為空白或 LOW-VALUES | PROCESS-ENTER-KEY 段落 |
| BC-005 | 使用者類型限制為 'A' 或 'U' | SEC-USR-TYPE 欄位 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|-----------|
| 使用者ID 空白 | 'Please enter User ID ...' | 停留畫面，游標定位至使用者ID欄位 | PROCESS-ENTER-KEY |
| 密碼空白 | 'Please enter Password ...' | 停留畫面，游標定位至密碼欄位 | PROCESS-ENTER-KEY |
| 使用者不存在 | 'User not found. Try again ...' | 停留畫面，游標定位至使用者ID欄位 | READ-USER-SEC-FILE (RESP=13) |
| 密碼錯誤 | 'Wrong Password. Try again ...' | 停留畫面，游標定位至密碼欄位 | READ-USER-SEC-FILE |
| 檔案讀取錯誤 | 'Unable to verify the User ...' | 停留畫面，游標定位至使用者ID欄位 | READ-USER-SEC-FILE (OTHER) |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留畫面 | MAIN-PARA (WHEN OTHER) |
| PF3 退出 | CCDA-MSG-THANK-YOU | 顯示純文字訊息並結束 | MAIN-PARA (WHEN DFHPF3) |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義 |
| 檔案 | USRSEC | 使用者安全檔案 (READ) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: COSGN00C.cbl, COSGN00.CPY, COCOM01Y.cpy, CSUSR01Y.cpy

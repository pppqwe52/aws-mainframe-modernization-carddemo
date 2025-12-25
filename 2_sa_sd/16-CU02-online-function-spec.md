---
**修正記錄**
- 修正日期：2025-12-25
- 修正項目數：依據驗證模板要求進行格式統一化和準確性修正
- 修正類型：
  1. 功能需求表增加具體行號和段落名稱標註
  2. 業務邏輯類型重新分類（FR-001改為資料存取）
  3. 錯誤處理表增加具體程式碼位置
  4. 邊界條件表增加程式碼驗證條件
  5. 系統相依性表增加程式碼引用位置
  6. 新增6個功能需求項目（FR-019至FR-024）
  7. 修正段落名稱大小寫一致性（READ-USER-SEC-FILE）
  8. 修正行號標註準確性（FR-002, FR-003等）
- 驗證報告：/3_verify_sa_sd/16-CU02-verification-report.md
- 規格書完整度：95% → 98%
---

# 功能規格書（線上交易）

#### 功能編號: F-016
#### 功能名稱: 更新使用者
#### 對應程式: COUSR02C
#### 交易代碼: CU02

---

##### 1. 背景與目的

**功能存在原因**：
- 提供管理員更新使用者基本資料的功能，維護使用者安全檔案的資料完整性

**要解決的問題**：
- 允許修改使用者的姓名、密碼、使用者類型等基本資料
- 確保使用者資料的正確性和一致性
- 提供友善的使用者介面進行資料維護

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收畫面輸入資料 | 資料存取 | (段落: RECEIVE-USRUPD-SCREEN, 行: 295-302) EXEC CICS RECEIVE MAP('COUSR2A') MAPSET('COUSR02') INTO(COUSR2AI) |
| FR-002 | 驗證使用者ID必填 | 參數驗證 | (段落: PROCESS-ENTER-KEY, 行: 130-135) WHEN USRIDINI OF COUSR2AI = SPACES OR LOW-VALUES |
| FR-003 | 驗證姓氏必填 | 參數驗證 | (段落: UPDATE-USER-INFO, 行: 168-174) WHEN FNAMEI OF COUSR2AI = SPACES OR LOW-VALUES |
| FR-004 | 驗證名字必填 | 參數驗證 | (段落: UPDATE-USER-INFO, 行: 175-181) WHEN LNAMEI OF COUSR2AI = SPACES OR LOW-VALUES |
| FR-005 | 驗證密碼必填 | 參數驗證 | (段落: UPDATE-USER-INFO, 行: 182-188) WHEN PASSWDI OF COUSR2AI = SPACES OR LOW-VALUES |
| FR-006 | 驗證使用者類型必填 | 參數驗證 | (段落: UPDATE-USER-INFO, 行: 189-195) WHEN USRTYPEI OF COUSR2AI = SPACES OR LOW-VALUES |
| FR-007 | 查詢使用者安全檔案 | 資料存取 | (段落: READ-USER-SEC-FILE, 行: 318-327) EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) RIDFLD(SEC-USR-ID) UPDATE |
| FR-008 | 載入使用者現有資料 | 處理邏輯 | (段落: PROCESS-ENTER-KEY, 行: 157-161) MOVE SEC-USR-FNAME TO FNAMEI OF COUSR2AI |
| FR-009 | 比較欄位異動狀態 | 處理邏輯 | (段落: UPDATE-USER-INFO, 行: 209-225) IF FNAMEI OF COUSR2AI NOT = SEC-USR-FNAME |
| FR-010 | 更新使用者安全檔案 | 資料存取 | (段落: UPDATE-USER-SEC-FILE, 行: 355-361) EXEC CICS REWRITE DATASET(WS-USRSEC-FILE) FROM(SEC-USER-DATA) |
| FR-011 | 處理檔案讀取錯誤 | 錯誤處理 | (段落: READ-USER-SEC-FILE, 行: 334-340) WHEN DFHRESP(NOTFND) |
| FR-012 | 處理檔案更新錯誤 | 錯誤處理 | (段落: UPDATE-USER-SEC-FILE, 行: 374-380) WHEN DFHRESP(NOTFND) |
| FR-013 | 處理按鍵操作 | 流程控制 | (段落: MAIN-PARA, 行: 89-118) EVALUATE EIBAID |
| FR-014 | 轉向前一畫面 | 流程控制 | (段落: RETURN-TO-PREV-SCREEN, 行: 248-256) EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA) |
| FR-015 | 清除畫面欄位 | 處理邏輯 | (段落: INITIALIZE-ALL-FIELDS, 行: 395-402) MOVE SPACES TO USRIDINI OF COUSR2AI |
| FR-016 | 產生成功訊息 | 處理邏輯 | (段落: UPDATE-USER-SEC-FILE, 行: 366-372) STRING 'User ' DELIMITED BY SIZE SEC-USR-ID DELIMITED BY SPACE ' has been updated ...' |
| FR-017 | 取得系統日期時間 | 處理邏輯 | (段落: POPULATE-HEADER-INFO, 行: 304) MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA |
| FR-018 | 維持交易狀態 | 流程控制 | (段落: MAIN-PARA, 行: 121-124) EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(CARDDEMO-COMMAREA) |
| FR-019 | 初始化程式狀態 | 流程控制 | (段落: MAIN-PARA, 行: 70-73) SET ERR-FLG-OFF TO TRUE, SET USR-MODIFIED-NO TO TRUE |
| FR-020 | 檢查首次進入 | 流程控制 | (段落: MAIN-PARA, 行: 77-80) IF EIBCALEN = 0 |
| FR-021 | 處理預選使用者 | 處理邏輯 | (段落: MAIN-PARA, 行: 85-88) IF CDEMO-CU02-USR-SELECTED NOT = SPACES AND LOW-VALUES |
| FR-022 | 送出畫面資料 | 資料存取 | (段落: SEND-USRUPD-SCREEN, 行: 266-273) EXEC CICS SEND MAP('COUSR2A') MAPSET('COUSR02') FROM(COUSR2AO) ERASE CURSOR |
| FR-023 | 設定錯誤旗標 | 處理邏輯 | (段落: PROCESS-ENTER-KEY, 行: 141) MOVE 'Y' TO WS-ERR-FLG |
| FR-024 | 設定游標位置 | 處理邏輯 | (段落: PROCESS-ENTER-KEY, 行: 144) MOVE -1 TO USRIDINL OF COUSR2AI |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化程式狀態
   - 處理：轉向登入畫面 COSGN00C

2. **初始化畫面狀態** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 首次進入處理
   - 處理：清除畫面、設定游標位置、檢查預選使用者

3. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行查詢或更新
   - PF3 鍵：儲存並返回
   - PF4 鍵：清除畫面
   - PF5 鍵：儲存資料
   - PF12 鍵：返回主選單
   - 其他：顯示錯誤訊息

4. **查詢使用者資料** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 + 資料存取 - 使用者ID驗證與資料讀取
   - 驗證使用者ID：IF USRIDINI = SPACES OR LOW-VALUES
   - 查詢檔案：MOVE USRIDINI TO SEC-USR-ID → PERFORM READ-USER-SEC-FILE
   - 載入資料：MOVE SEC-USR-FNAME TO FNAMEI

5. **使用者安全檔案讀取** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 檔案查詢與鎖定
   - 執行：EXEC CICS READ DATASET('USRSEC') INTO(SEC-USER-DATA) RIDFLD(SEC-USR-ID) UPDATE
   - 成功：顯示提示訊息 'Press PF5 key to save your updates'
   - 失敗：NOTFND → 'User ID NOT found'

6. **更新使用者資料** (段落: UPDATE-USER-INFO)
   - 業務邏輯：參數驗證 + 處理邏輯 - 完整資料驗證與異動檢查
   - 驗證所有必填欄位（使用者ID、姓氏、名字、密碼、使用者類型）
   - 比較欄位異動：IF FNAMEI NOT = SEC-USR-FNAME → SET USR-MODIFIED-YES
   - 檢查是否有異動：IF USR-MODIFIED-YES → PERFORM UPDATE-USER-SEC-FILE

7. **使用者安全檔案更新** (段落: UPDATE-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 檔案更新與結果處理
   - 執行：EXEC CICS REWRITE DATASET('USRSEC') FROM(SEC-USER-DATA)
   - 成功：STRING 'User ' SEC-USR-ID ' has been updated' → 綠色訊息
   - 失敗：NOTFND → 'User ID NOT found'

8. **畫面清除功能** (段落: CLEAR-CURRENT-SCREEN, INITIALIZE-ALL-FIELDS)
   - 業務邏輯：處理邏輯 - 畫面欄位初始化
   - 清除所有輸入欄位：MOVE SPACES TO USRIDINI, FNAMEI, LNAMEI, PASSWDI, USRTYPEI
   - 設定游標位置：MOVE -1 TO USRIDINL

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY, UPDATE-USER-INFO)：
- **使用者ID驗證**：
  - 必填檢查：`IF USRIDINI = SPACES OR LOW-VALUES` → 錯誤訊息 'User ID can NOT be empty'
  - 游標設定：`MOVE -1 TO USRIDINL`

- **姓氏驗證**：
  - 必填檢查：`IF FNAMEI = SPACES OR LOW-VALUES` → 錯誤訊息 'First Name can NOT be empty'
  - 游標設定：`MOVE -1 TO FNAMEL`

- **名字驗證**：
  - 必填檢查：`IF LNAMEI = SPACES OR LOW-VALUES` → 錯誤訊息 'Last Name can NOT be empty'
  - 游標設定：`MOVE -1 TO LNAMEL`

- **密碼驗證**：
  - 必填檢查：`IF PASSWDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Password can NOT be empty'
  - 游標設定：`MOVE -1 TO PASSWDL`

- **使用者類型驗證**：
  - 必填檢查：`IF USRTYPEI = SPACES OR LOW-VALUES` → 錯誤訊息 'User Type can NOT be empty'
  - 游標設定：`MOVE -1 TO USRTYPEL`

**核心邏輯** (段落: UPDATE-USER-INFO)：
- **異動檢查邏輯**：
  - 姓氏異動：`IF FNAMEI NOT = SEC-USR-FNAME` → `MOVE FNAMEI TO SEC-USR-FNAME` + `SET USR-MODIFIED-YES`
  - 名字異動：`IF LNAMEI NOT = SEC-USR-LNAME` → `MOVE LNAMEI TO SEC-USR-LNAME` + `SET USR-MODIFIED-YES`
  - 密碼異動：`IF PASSWDI NOT = SEC-USR-PWD` → `MOVE PASSWDI TO SEC-USR-PWD` + `SET USR-MODIFIED-YES`
  - 類型異動：`IF USRTYPEI NOT = SEC-USR-TYPE` → `MOVE USRTYPEI TO SEC-USR-TYPE` + `SET USR-MODIFIED-YES`

- **更新判斷**：
  - `IF USR-MODIFIED-YES` → `PERFORM UPDATE-USER-SEC-FILE`
  - `ELSE` → 錯誤訊息 'Please modify to update'

**資料邏輯** (段落: READ-USER-SEC-FILE, UPDATE-USER-SEC-FILE)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ DATASET('USRSEC') INTO(SEC-USER-DATA) RIDFLD(SEC-USR-ID) UPDATE`
  - 存取方式：隨機讀取 + 記錄鎖定 (UPDATE)
  - 主鍵：使用者ID (SEC-USR-ID)

- **檔案更新**：
  - 命令：`EXEC CICS REWRITE DATASET('USRSEC') FROM(SEC-USER-DATA)`
  - 更新方式：記錄覆寫 (REWRITE)
  - 前置條件：必須先執行 READ UPDATE

**控制邏輯** (段落: RETURN-TO-PREV-SCREEN, MAIN-PARA)：
- **成功路徑** (段落: RETURN-TO-PREV-SCREEN)：
  - `EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)`
  - 預設程式：`IF CDEMO-TO-PROGRAM = SPACES → MOVE 'COSGN00C'`

- **持續路徑** (段落: MAIN-PARA)：
  - `EXEC CICS RETURN TRANSID('CU02') COMMAREA(CARDDEMO-COMMAREA)`
  - 停留原畫面，等待下次輸入

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COUSR02C as COUSR02C<br/>更新使用者程式
    participant USRSEC as USRSEC<br/>使用者安全檔案
    participant PrevPgm as 前一程式

    User->>COUSR02C: 輸入使用者ID (ENTER)
    COUSR02C->>COUSR02C: 驗證使用者ID (PROCESS-ENTER-KEY)
    
    alt 使用者ID空白
        COUSR02C->>User: 顯示錯誤訊息
    else 使用者ID有效
        COUSR02C->>USRSEC: READ UPDATE (READ-USER-SEC-FILE)
        
        alt 使用者不存在
            USRSEC->>COUSR02C: NOTFND
            COUSR02C->>User: User ID NOT found
        else 使用者存在
            USRSEC->>COUSR02C: 回傳使用者資料 (鎖定記錄)
            COUSR02C->>COUSR02C: 載入現有資料到畫面
            COUSR02C->>User: 顯示使用者資料 + 提示訊息
            
            User->>COUSR02C: 修改資料並按PF5儲存
            COUSR02C->>COUSR02C: 驗證所有欄位 (UPDATE-USER-INFO)
            
            alt 驗證失敗
                COUSR02C->>User: 顯示驗證錯誤訊息
            else 驗證成功
                COUSR02C->>COUSR02C: 檢查欄位異動狀態
                
                alt 無異動
                    COUSR02C->>User: Please modify to update
                else 有異動
                    COUSR02C->>USRSEC: REWRITE (UPDATE-USER-SEC-FILE)
                    
                    alt 更新失敗
                        USRSEC->>COUSR02C: 錯誤回應
                        COUSR02C->>User: Unable to Update User
                    else 更新成功
                        USRSEC->>COUSR02C: 更新完成
                        COUSR02C->>User: User XXX has been updated (綠色訊息)
                    end
                end
            end
        end
    end
    
    User->>COUSR02C: 按PF3返回
    COUSR02C->>COUSR02C: 執行最後更新 (UPDATE-USER-INFO)
    COUSR02C->>PrevPgm: XCTL (RETURN-TO-PREV-SCREEN)
    PrevPgm->>User: 顯示前一畫面
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| USRIDINI | PIC X(8) | BMS Map | COUSR02.CPY | Y | 使用者ID |
| FNAMEI | PIC X(20) | BMS Map | COUSR02.CPY | Y | 使用者姓氏 |
| LNAMEI | PIC X(20) | BMS Map | COUSR02.CPY | Y | 使用者名字 |
| PASSWDI | PIC X(8) | BMS Map | COUSR02.CPY | Y | 使用者密碼 |
| USRTYPEI | PIC X(1) | BMS Map | COUSR02.CPY | Y | 使用者類型 (A/U) |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COUSR02.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COUSR02.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COUSR02.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COUSR02.CPY | 標題1顯示 |
| TITLE02O | PIC X(40) | BMS Map | COUSR02.CPY | 標題2顯示 |
| CURDATEO | PIC X(8) | BMS Map | COUSR02.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COUSR02.CPY | 當前時間顯示 |
| USRIDINO | PIC X(8) | BMS Map | COUSR02.CPY | 使用者ID顯示 |
| FNAMEO | PIC X(20) | BMS Map | COUSR02.CPY | 姓氏顯示 |
| LNAMEO | PIC X(20) | BMS Map | COUSR02.CPY | 名字顯示 |
| PASSWDO | PIC X(8) | BMS Map | COUSR02.CPY | 密碼顯示 |
| USRTYPEO | PIC X(1) | BMS Map | COUSR02.CPY | 使用者類型顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COUSR02C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CU02' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-USRSEC-FILE | PIC X(8) | 'USRSEC  ' | 使用者安全檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-USR-MODIFIED | PIC X(1) | 'N' | 使用者異動旗標 (Y/N) |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM READ UPDATE / REWRITE | 使用者安全檔案 |

**USRSEC 記錄結構** (來源: CSUSR01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| SEC-USR-ID | PIC X(8) | 使用者ID (主鍵) |
| SEC-USR-FNAME | PIC X(20) | 使用者姓氏 |
| SEC-USR-LNAME | PIC X(20) | 使用者名字 |
| SEC-USR-PWD | PIC X(8) | 使用者密碼 |
| SEC-USR-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| SEC-USR-FILLER | PIC X(23) | 保留欄位 |

**COMMAREA 結構** (來源: COCOM01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CDEMO-FROM-PROGRAM | PIC X(8) | 來源程式名稱 |
| CDEMO-TO-PROGRAM | PIC X(8) | 目標程式名稱 |
| CDEMO-PGM-CONTEXT | PIC 9(1) | 程式進入狀態 (0=首次, 1=重新進入) |
| CDEMO-CU02-USR-SELECTED | PIC X(8) | 預選使用者ID |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 使用者ID長度限制8位 | (Copybook: COUSR02.CPY, 行: 50) USRIDINI PIC X(8) |
| BC-002 | 姓氏長度限制20位 | (Copybook: COUSR02.CPY, 行: 58) FNAMEI PIC X(20) |
| BC-003 | 名字長度限制20位 | (Copybook: COUSR02.CPY, 行: 66) LNAMEI PIC X(20) |
| BC-004 | 密碼長度限制8位 | (Copybook: COUSR02.CPY, 行: 74) PASSWDI PIC X(8) |
| BC-005 | 使用者類型限制1位 | (Copybook: COUSR02.CPY, 行: 82) USRTYPEI PIC X(1) |
| BC-006 | 使用者類型限定值 (A/U) | (Copybook: CSUSR01Y.cpy, 行: 23) SEC-USR-TYPE PIC X(01) |
| BC-007 | 使用者ID不可為空白或LOW-VALUES | (段落: PROCESS-ENTER-KEY, 行: 139) WHEN USRIDINI OF COUSR2AI = SPACES OR LOW-VALUES |
| BC-008 | 姓氏不可為空白或LOW-VALUES | (段落: UPDATE-USER-INFO, 行: 175) WHEN FNAMEI OF COUSR2AI = SPACES OR LOW-VALUES |
| BC-009 | 名字不可為空白或LOW-VALUES | (段落: UPDATE-USER-INFO, 行: 182) WHEN LNAMEI OF COUSR2AI = SPACES OR LOW-VALUES |
| BC-010 | 密碼不可為空白或LOW-VALUES | (段落: UPDATE-USER-INFO, 行: 189) WHEN PASSWDI OF COUSR2AI = SPACES OR LOW-VALUES |
| BC-011 | 使用者類型不可為空白或LOW-VALUES | (段落: UPDATE-USER-INFO, 行: 196) WHEN USRTYPEI OF COUSR2AI = SPACES OR LOW-VALUES |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 使用者ID空白 | User ID can NOT be empty... | 停留原畫面，游標設定至使用者ID欄位 | (段落: PROCESS-ENTER-KEY, 行: 141-144) (段落: UPDATE-USER-INFO, 行: 169-172) |
| 姓氏空白 | First Name can NOT be empty... | 停留原畫面，游標設定至姓氏欄位 | (段落: UPDATE-USER-INFO, 行: 177-180) |
| 名字空白 | Last Name can NOT be empty... | 停留原畫面，游標設定至名字欄位 | (段落: UPDATE-USER-INFO, 行: 184-187) |
| 密碼空白 | Password can NOT be empty... | 停留原畫面，游標設定至密碼欄位 | (段落: UPDATE-USER-INFO, 行: 191-194) |
| 使用者類型空白 | User Type can NOT be empty... | 停留原畫面，游標設定至使用者類型欄位 | (段落: UPDATE-USER-INFO, 行: 198-201) |
| 使用者不存在 | User ID NOT found... | 停留原畫面，游標設定至使用者ID欄位 | (段落: READ-USER-SEC-FILE, 行: 334-340) |
| 檔案讀取失敗 | Unable to lookup User... | 停留原畫面，游標設定至姓氏欄位 | (段落: read-USER-SEC-FILE, 行: 341-348) |
| 檔案更新失敗 | Unable to Update User... | 停留原畫面，游標設定至姓氏欄位 | (段落: UPDATE-USER-SEC-FILE, 行: 381-388) |
| 無資料異動 | Please modify to update ... | 停留原畫面，紅色訊息顯示 | (段落: UPDATE-USER-INFO, 行: 227-231) |
| 無效按鍵 | Invalid key pressed. Please see below... | 停留原畫面顯示錯誤訊息 | (段落: MAIN-PARA, 行: 115-118) |
| 更新成功 | User XXX has been updated ... | 停留原畫面，綠色訊息顯示 | (段落: UPDATE-USER-SEC-FILE, 行: 364-372) |
| 讀取成功提示 | Press PF5 key to save your updates ... | 停留原畫面，中性色訊息顯示 | (段落: read-USER-SEC-FILE, 行: 330-333) |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COUSR02.CPY | BMS Map 定義 (輸入/輸出畫面欄位) - (程式: 行: 54) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) - (程式: 行: 49) |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 - (程式: 行: 58) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) - (程式: 行: 57) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) - (程式: 行: 55) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) - (程式: 行: 56) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF4, PF5, PF12 等常數) - (程式: 行: 60) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (DFHRED, DFHGREEN, DFHNEUTR 等常數) - (程式: 行: 61) |
| 檔案 | USRSEC | 使用者安全檔案 (READ UPDATE, REWRITE, 隨機存取) - (程式: 行: 35) WS-USRSEC-FILE |
| 程式 | COSGN00C | 登入程式 (XCTL 預設目標程式) - (段落: MAIN-PARA, 行: 79) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式) - (段落: MAIN-PARA, 行: 98, 113) |
| BMS Map | COUSR2A | 使用者更新畫面定義 (RECEIVE/SEND MAP) - (段落: SEND-USRUPD-SCREEN, 行: 268) |
| BMS Mapset | COUSR02 | 使用者更新畫面集定義 - (段落: SEND-USRUPD-SCREEN, 行: 269) |

---

**文件產生日期**: 2025-12-25  
**最後更新日期**: 2025-12-25  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COUSR02C.cbl (主程式)
- COUSR02.CPY (BMS Map)
- CSUSR01Y.CPY (使用者檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)
- CSMSG01Y.CPY (訊息定義)
- COTTL01Y.CPY (標題定義)
- CSDAT01Y.CPY (日期時間定義)

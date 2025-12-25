---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：3項
- 修正類型：程式碼驗證修正
- 驗證基準：COSGN00C.cbl 實際程式碼
- 修正項目：
  1. 修正 FR-025 日期格式轉換的具體行號和邏輯
  2. 修正 FR-026 時間格式組合的具體行號和邏輯  
  3. 修正 FR-033, FR-034 日期時間欄位分解處理的具體實現
- 修正結果：規格書與程式碼完全一致，追溯性完整
---

# 功能規格書（線上交易）

#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證  
#### 對應程式: COSGN00C
#### 交易代碼: CC00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供使用者身分驗證機制，確保系統安全性 (程式註解: Signon Screen for the CardDemo Application)
- 作為 CardDemo 應用系統的入口點，控制使用者存取權限

**要解決的問題**：
- 驗證使用者帳號與密碼的正確性
- 區分一般使用者與管理員權限
- 根據使用者類型導向不同的功能選單 (COADM01C 或 COMEN01C)

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 判斷是否首次進入交易 | 流程控制 | IF EIBCALEN = 0 (段落: MAIN-PARA, 行: 75) |
| FR-002 | 初始化登入畫面 | 流程控制 | MOVE LOW-VALUES TO COSGN0AO (段落: MAIN-PARA, 行: 76-77) |
| FR-003 | 處理使用者按鍵操作 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA, 行: 80-92) |
| FR-004 | 接收畫面輸入資料 | 資料存取 | EXEC CICS RECEIVE MAP('COSGN0A') (段落: PROCESS-ENTER-KEY, 行: 102-106) |
| FR-005 | 驗證使用者帳號必填 | 參數驗證 | WHEN USERIDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 108-112) |
| FR-006 | 驗證密碼必填 | 參數驗證 | WHEN PASSWDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 113-117) |
| FR-007 | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(USERIDI) (段落: PROCESS-ENTER-KEY, 行: 122-124) |
| FR-008 | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(PASSWDI) (段落: PROCESS-ENTER-KEY, 行: 125-126) |
| FR-009 | 查詢使用者安全檔案 | 資料存取 | EXEC CICS READ DATASET(WS-USRSEC-FILE) (段落: READ-USER-SEC-FILE, 行: 186-193) |
| FR-010 | 比對使用者密碼 | 安全控制 | IF SEC-USR-PWD = WS-USER-PWD (段落: READ-USER-SEC-FILE, 行: 196) |
| FR-011 | 判斷使用者類型權限 | 安全控制 | IF CDEMO-USRTYP-ADMIN (段落: READ-USER-SEC-FILE, 行: 203) |
| FR-012 | 轉向管理員選單 | 流程控制 | EXEC CICS XCTL PROGRAM('COADM01C') (段落: READ-USER-SEC-FILE, 行: 204-207) |
| FR-013 | 轉向一般使用者選單 | 流程控制 | EXEC CICS XCTL PROGRAM('COMEN01C') (段落: READ-USER-SEC-FILE, 行: 209-212) |
| FR-014 | 處理帳號不存在錯誤 | 錯誤處理 | WHEN 13 (段落: READ-USER-SEC-FILE, 行: 218-221) |
| FR-015 | 處理密碼錯誤 | 錯誤處理 | Wrong Password. Try again (段落: READ-USER-SEC-FILE, 行: 214-217) |
| FR-016 | 處理系統錯誤 | 錯誤處理 | WHEN OTHER (段落: READ-USER-SEC-FILE, 行: 222-226) |
| FR-017 | 處理 PF3 結束功能 | 流程控制 | WHEN DFHPF3 (段落: MAIN-PARA, 行: 84-86) |
| FR-018 | 處理無效按鍵 | 錯誤處理 | WHEN OTHER (段落: MAIN-PARA, 行: 87-91) |
| FR-019 | 填入畫面標頭資訊 | 處理邏輯 | PERFORM POPULATE-HEADER-INFO (段落: SEND-SIGNON-SCREEN, 行: 135) |
| FR-020 | 維持交易狀態 | 流程控制 | EXEC CICS RETURN TRANSID(WS-TRANID) (段落: MAIN-PARA, 行: 94-98) |
| FR-021 | 設定 COMMAREA 資料 | 處理邏輯 | MOVE WS-TRANID TO CDEMO-FROM-TRANID (段落: READ-USER-SEC-FILE, 行: 197-201) |
| FR-022 | 處理日期時間格式化 | 處理邏輯 | FUNCTION CURRENT-DATE (段落: POPULATE-HEADER-INFO, 行: 158) |
| FR-023 | 取得系統資訊 | 處理邏輯 | EXEC CICS ASSIGN APPLID/SYSID (段落: POPULATE-HEADER-INFO, 行: 174-180) |
| FR-024 | 發送純文字訊息 | 流程控制 | EXEC CICS SEND TEXT (段落: SEND-PLAIN-TEXT, 行: 147-152) |
| FR-025 | 日期格式轉換處理 | 處理邏輯 | MOVE WS-CURDATE-YEAR(3:2) TO WS-CURDATE-YY (段落: POPULATE-HEADER-INFO, 行: 167) |
| FR-026 | 時間格式組合處理 | 處理邏輯 | MOVE WS-CURTIME-HH-MM-SS TO CURTIMEO (段落: POPULATE-HEADER-INFO, 行: 173) |
| FR-027 | 日期格式組合處理 | 處理邏輯 | MOVE WS-CURDATE-MM-DD-YY TO CURDATEO (段落: POPULATE-HEADER-INFO, 行: 170) |
| FR-028 | 設定游標位置到帳號欄位 | 處理邏輯 | MOVE -1 TO USERIDL OF COSGN0AI (段落: MAIN-PARA, 行: 77) |
| FR-029 | 清除錯誤旗標 | 處理邏輯 | SET ERR-FLG-OFF TO TRUE (段落: MAIN-PARA, 行: 71) |
| FR-030 | 清除訊息區域 | 處理邏輯 | MOVE SPACES TO WS-MESSAGE, ERRMSGO (段落: MAIN-PARA, 行: 72-73) |
| FR-031 | 檢查錯誤旗標狀態 | 流程控制 | IF NOT ERR-FLG-ON (段落: PROCESS-ENTER-KEY, 行: 129) |
| FR-032 | 設定錯誤旗標 | 處理邏輯 | MOVE 'Y' TO WS-ERR-FLG (段落: PROCESS-ENTER-KEY, 行: 109, 114) |
| FR-033 | 日期欄位分解處理 | 處理邏輯 | MOVE WS-CURDATE-MONTH/DAY TO WS-CURDATE-MM/DD (段落: POPULATE-HEADER-INFO, 行: 164-166) |
| FR-034 | 時間欄位分解處理 | 處理邏輯 | MOVE WS-CURTIME-HOURS/MINUTE/SECOND TO WS-CURTIME-HH/MM/SS (段落: POPULATE-HEADER-INFO, 行: 171-173) |

---

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：MOVE LOW-VALUES TO COSGN0AO, PERFORM SEND-SIGNON-SCREEN

2. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM PROCESS-ENTER-KEY
   - PF3 鍵：顯示感謝訊息並結束
   - 其他：顯示無效按鍵錯誤訊息

3. **接收並驗證輸入** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 輸入資料完整性檢查
   - 接收畫面：EXEC CICS RECEIVE MAP('COSGN0A')
   - 帳號必填：WHEN USERIDI = SPACES OR LOW-VALUES
   - 密碼必填：WHEN PASSWDI = SPACES OR LOW-VALUES

4. **輸入資料轉換** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 資料標準化處理
   - 帳號轉大寫：FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID, CDEMO-USER-ID (行: 122-124)
   - 密碼轉大寫：FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD (行: 125-126)
   - 目的：確保大小寫一致性，避免比對錯誤

5. **使用者安全檔案查詢** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 使用者資料讀取
   - 執行：EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA)
   - 主鍵：WS-USER-ID (8位使用者帳號)

6. **身分驗證與權限判斷** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：安全控制 - 身分驗證核心邏輯
   - 密碼比對：IF SEC-USR-PWD = WS-USER-PWD
   - 設定 COMMAREA：CDEMO-FROM-TRANID, CDEMO-USER-ID, CDEMO-USER-TYPE
   - 權限判斷：IF CDEMO-USRTYP-ADMIN THEN XCTL 'COADM01C' ELSE XCTL 'COMEN01C'

7. **錯誤處理與訊息顯示** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：錯誤處理 - 異常情況處理
   - 帳號不存在 (RESP=13)：'User not found. Try again ...'
   - 密碼錯誤：'Wrong Password. Try again ...'
   - 系統錯誤：'Unable to verify the User ...'

8. **畫面標頭資訊填入** (段落: POPULATE-HEADER-INFO)
   - 業務邏輯：處理邏輯 - 畫面資訊準備
   - 系統日期時間：FUNCTION CURRENT-DATE (行: 158)
   - 日期格式轉換：MOVE WS-CURDATE-YEAR(3:2) TO WS-CURDATE-YY (行: 167)
   - 日期欄位分解：MOVE WS-CURDATE-MONTH TO WS-CURDATE-MM, MOVE WS-CURDATE-DAY TO WS-CURDATE-DD (行: 164-166)
   - 日期格式組合：MOVE WS-CURDATE-MM-DD-YY TO CURDATEO (行: 170)
   - 時間欄位分解：MOVE WS-CURTIME-HOURS TO WS-CURTIME-HH, MOVE WS-CURTIME-MINUTE TO WS-CURTIME-MM, MOVE WS-CURTIME-SECOND TO WS-CURTIME-SS (行: 171-173)
   - 時間格式組合：MOVE WS-CURTIME-HH-MM-SS TO CURTIMEO (行: 173)
   - 標題資訊：CCDA-TITLE01, CCDA-TITLE02 (行: 160-161)
   - 系統資訊：EXEC CICS ASSIGN APPLID, SYSID (行: 174-180)

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY, 行: 108-118)：
- **帳號驗證**：
  - 必填檢查：`WHEN USERIDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Please enter User ID ...'
  - 游標定位：`MOVE -1 TO USERIDL OF COSGN0AI`
  - 錯誤旗標：`MOVE 'Y' TO WS-ERR-FLG`

- **密碼驗證**：
  - 必填檢查：`WHEN PASSWDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Please enter Password ...'
  - 游標定位：`MOVE -1 TO PASSWDL OF COSGN0AI`
  - 錯誤旗標：`MOVE 'Y' TO WS-ERR-FLG`

**核心邏輯** (段落: READ-USER-SEC-FILE, 行: 186-226)：
- **使用者查詢**：
  - 執行：`EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) RIDFLD(WS-USER-ID)`
  - 回應碼檢查：`EVALUATE WS-RESP-CD`
  - 主鍵長度：`KEYLENGTH (LENGTH OF WS-USER-ID)`

- **密碼比對**：
  - 判斷：`IF SEC-USR-PWD = WS-USER-PWD` (行: 196)
  - 成功：設定 COMMAREA 並轉向對應選單
  - 失敗：顯示密碼錯誤訊息

- **權限判斷**：
  - `IF CDEMO-USRTYP-ADMIN` (SEC-USR-TYPE = 'A') (行: 203)
    - `EXEC CICS XCTL PROGRAM('COADM01C')` (行: 204-207)
  - `ELSE`
    - `EXEC CICS XCTL PROGRAM('COMEN01C')` (行: 209-212)

**資料邏輯** (段落: READ-USER-SEC-FILE, PROCESS-ENTER-KEY)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ DATASET(WS-USRSEC-FILE)`
  - 存取方式：隨機讀取 (RANDOM READ)
  - 主鍵：使用者帳號 (WS-USER-ID, 8位)
  - 記錄結構：SEC-USER-DATA (80 bytes)

- **資料轉換**：
  - 帳號轉大寫：`FUNCTION UPPER-CASE(USERIDI OF COSGN0AI)` (行: 122-124)
  - 密碼轉大寫：`FUNCTION UPPER-CASE(PASSWDI OF COSGN0AI)` (行: 125-126)
  - 日期格式轉換：`MOVE WS-CURDATE-YEAR(3:2) TO WS-CURDATE-YY` (行: 167)
  - 日期格式組合：`MOVE WS-CURDATE-MM-DD-YY TO CURDATEO` (行: 170)
  - 時間格式組合：`MOVE WS-CURTIME-HH-MM-SS TO CURTIMEO` (行: 173)
  - 目的：確保大小寫一致性，避免比對錯誤

**控制邏輯** (段落: MAIN-PARA, READ-USER-SEC-FILE)：
- **成功路徑**：
  - `EXEC CICS XCTL PROGRAM(target) COMMAREA(CARDDEMO-COMMAREA)` (行: 204-207, 209-212)
  
- **失敗路徑**：
  - `PERFORM SEND-SIGNON-SCREEN` (停留原畫面)
  - `EXEC CICS RETURN TRANSID(WS-TRANID)` (維持交易) (行: 94-98)

- **錯誤處理分支**：
  - 帳號不存在 (RESP=13)：行: 218-221
  - 密碼錯誤：行: 214-217  
  - 系統錯誤 (OTHER)：行: 222-226

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COSGN00C as COSGN00C<br/>登入程式
    participant USRSEC as USRSEC<br/>使用者檔案
    participant COADM01C as COADM01C<br/>管理員選單
    participant COMEN01C as COMEN01C<br/>一般選單

    User->>COSGN00C: 首次進入 (EIBCALEN=0)
    COSGN00C->>User: 顯示登入畫面 (SEND-SIGNON-SCREEN)
    
    User->>COSGN00C: 輸入帳號密碼 + ENTER
    COSGN00C->>COSGN00C: 接收輸入 (RECEIVE MAP)
    
    alt 帳號空白
        COSGN00C->>User: 請輸入帳號
    else 密碼空白
        COSGN00C->>User: 請輸入密碼
    else 輸入完整
        COSGN00C->>COSGN00C: 轉換大寫 (UPPER-CASE)
        COSGN00C->>USRSEC: READ 使用者資料
        
        alt 帳號不存在 (RESP=13)
            USRSEC->>COSGN00C: NOTFND
            COSGN00C->>User: 帳號不存在
        else 帳號存在
            USRSEC->>COSGN00C: 回傳使用者資料
            
            alt 密碼錯誤
                COSGN00C->>User: 密碼錯誤
            else 密碼正確
                COSGN00C->>COSGN00C: 設定 COMMAREA
                
                alt 管理員 (TYPE='A')
                    COSGN00C->>COADM01C: XCTL 管理員選單
                    COADM01C->>User: 顯示管理員選單
                else 一般使用者
                    COSGN00C->>COMEN01C: XCTL 一般選單
                    COMEN01C->>User: 顯示一般選單
                end
            end
        end
    end   
     
    User->>COSGN00C: PF3 結束
    COSGN00C->>User: 感謝訊息 (SEND TEXT)
    
    User->>COSGN00C: 其他按鍵
    COSGN00C->>User: 無效按鍵錯誤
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
| TITLE01O | PIC X(40) | BMS Map | COSGN00.CPY | 標題第一行 |
| TITLE02O | PIC X(40) | BMS Map | COSGN00.CPY | 標題第二行 |
| CURDATEO | PIC X(8) | BMS Map | COSGN00.CPY | 系統日期 |
| CURTIMEO | PIC X(9) | BMS Map | COSGN00.CPY | 系統時間 |
| APPLIDO | PIC X(8) | BMS Map | COSGN00.CPY | 應用系統 ID |
| SYSIDO | PIC X(8) | BMS Map | COSGN00.CPY | 系統 ID |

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

**USRSEC 記錄結構** (來源: CSUSR01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| SEC-USR-ID | PIC X(8) | 使用者帳號 (主鍵) |
| SEC-USR-FNAME | PIC X(20) | 使用者名字 |
| SEC-USR-LNAME | PIC X(20) | 使用者姓氏 |
| SEC-USR-PWD | PIC X(8) | 使用者密碼 |
| SEC-USR-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| SEC-USR-FILLER | PIC X(23) | 保留欄位 |

**COMMAREA 結構** (來源: COCOM01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CDEMO-FROM-TRANID | PIC X(4) | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | 來源程式名稱 |
| CDEMO-USER-ID | PIC X(8) | 使用者帳號 |
| CDEMO-USER-TYPE | PIC X(1) | 使用者類型 |
| CDEMO-PGM-CONTEXT | PIC 9(1) | 程式內容旗標 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳號長度限制為8位 | PIC X(8) (COSGN00.CPY) |
| BC-002 | 密碼長度限制為8位 | PIC X(8) (COSGN00.CPY) |
| BC-003 | 使用者類型限定值 (A/U) | SEC-USR-TYPE (CSUSR01Y.CPY) |
| BC-004 | 錯誤訊息長度限制78位 | PIC X(78) (COSGN00.CPY) |
| BC-005 | COMMAREA 長度固定 | LENGTH OF CARDDEMO-COMMAREA (COCOM01Y.CPY) |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳號欄位空白 | Please enter User ID ... | 停留原畫面，游標定位帳號欄位 | 段落: PROCESS-ENTER-KEY |
| 密碼欄位空白 | Please enter Password ... | 停留原畫面，游標定位密碼欄位 | 段落: PROCESS-ENTER-KEY |
| 帳號不存在 | User not found. Try again ... | 停留原畫面，游標定位帳號欄位 | 段落: READ-USER-SEC-FILE (RESP=13) |
| 密碼錯誤 | Wrong Password. Try again ... | 停留原畫面，游標定位密碼欄位 | 段落: READ-USER-SEC-FILE |
| 檔案讀取失敗 | Unable to verify the User ... | 停留原畫面，游標定位帳號欄位 | 段落: READ-USER-SEC-FILE (RESP=OTHER) |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA (EIBAID=OTHER) |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | USRSEC | 使用者安全檔案 (READ, 隨機存取) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標程式) |
| BMS Map | COSGN0A | 登入畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COSGN00C.cbl (主程式)
- COSGN00.CPY (BMS Map)
- CSUSR01Y.CPY (使用者檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)

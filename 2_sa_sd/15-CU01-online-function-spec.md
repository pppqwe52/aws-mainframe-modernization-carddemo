---
**修正記錄**
- 修正日期：2025-12-25
- 修正項目數：5項
- 修正類型：根據驗證報告修正遺漏和不一致項目
- 驗證報告：/3_verify_sa_sd/15-CU01-verification-report.md
- 修正內容：
  1. 新增FR-016：取得系統日期時間功能需求
  2. 新增FR-017：組合成功訊息字串功能需求  
  3. 修正FR-010：業務邏輯類型從流程控制改為處理邏輯
  4. 修正FR-002-006：程式碼來源標註從IF改為WHEN語句
  5. 修正流程描述：驗證邏輯語句類型更正
---

# 功能規格書（線上交易）

#### 功能基本資訊
#### 功能編號: F-015
#### 功能名稱: 新增使用者帳號
#### 對應程式: COUSR01C
#### 交易代碼: CU01

---

##### 1. 背景與目的

**功能存在原因**：
- 提供管理員新增系統使用者帳號的功能，支援一般使用者與管理員帳號的建立
- 確保使用者資料的完整性與唯一性，防止重複帳號的產生

**要解決的問題**：
- 建立新的使用者帳號記錄至 USRSEC 檔案
- 驗證使用者輸入資料的完整性與格式正確性
- 處理帳號重複的錯誤情況
- 提供友善的使用者介面進行帳號資料輸入

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接收使用者輸入的帳號資料 | 參數驗證 | RECEIVE MAP('COUSR1A') (段落: RECEIVE-USRADD-SCREEN) |
| FR-002 | 驗證名字欄位不可空白 | 參數驗證 | WHEN FNAMEI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 108-113) |
| FR-003 | 驗證姓氏欄位不可空白 | 參數驗證 | WHEN LNAMEI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 114-119) |
| FR-004 | 驗證使用者帳號不可空白 | 參數驗證 | WHEN USERIDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 120-125) |
| FR-005 | 驗證密碼欄位不可空白 | 參數驗證 | WHEN PASSWDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 126-131) |
| FR-006 | 驗證使用者類型不可空白 | 參數驗證 | WHEN USRTYPEI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 132-137) |
| FR-007 | 將畫面資料移至檔案記錄結構 | 處理邏輯 | MOVE USERIDI TO SEC-USR-ID (段落: PROCESS-ENTER-KEY, 行: 142-146) |
| FR-008 | 寫入使用者安全檔案 | 資料存取 | WRITE DATASET('USRSEC') FROM(SEC-USER-DATA) (段落: WRITE-USER-SEC-FILE) |
| FR-009 | 處理帳號重複錯誤 | 錯誤處理 | WHEN DFHRESP(DUPKEY) DUPREC (段落: WRITE-USER-SEC-FILE, 行: 244-249) |
| FR-010 | 組合成功新增訊息 | 處理邏輯 | STRING 'User ' SEC-USR-ID ' has been added' (段落: WRITE-USER-SEC-FILE, 行: 235-240) |
| FR-011 | 處理 PF3 鍵返回管理選單 | 流程控制 | MOVE 'COADM01C' TO CDEMO-TO-PROGRAM (段落: MAIN-PARA, 行: 82-83) |
| FR-012 | 處理 PF4 鍵清除畫面 | 流程控制 | PERFORM CLEAR-CURRENT-SCREEN (段落: MAIN-PARA, 行: 84-85) |
| FR-013 | 處理無效按鍵 | 錯誤處理 | MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE (段落: MAIN-PARA, 行: 86-90) |
| FR-014 | 初始化畫面欄位 | 處理邏輯 | MOVE SPACES TO USERIDI FNAMEI LNAMEI (段落: INITIALIZE-ALL-FIELDS) |
| FR-015 | 填入畫面標頭資訊 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO) |
| FR-016 | 取得系統日期時間 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO, 行: 201) |
| FR-017 | 組合成功訊息字串 | 處理邏輯 | STRING 'User ' SEC-USR-ID ' has been added ...' INTO WS-MESSAGE (段落: WRITE-USER-SEC-FILE, 行: 235-240) |

---

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化程式狀態
   - 處理：MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM，返回登入畫面

2. **初始化畫面顯示** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 首次顯示畫面
   - 處理：SET CDEMO-PGM-REENTER TO TRUE，MOVE LOW-VALUES TO COUSR1AO
   - 設定游標：MOVE -1 TO FNAMEL OF COUSR1AI

3. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行 PROCESS-ENTER-KEY
   - PF3 鍵：返回管理選單 (COADM01C)
   - PF4 鍵：清除畫面內容
   - 其他：顯示無效按鍵錯誤訊息

4. **輸入參數驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 必填欄位檢查
   - 名字驗證：WHEN FNAMEI = SPACES OR LOW-VALUES
   - 姓氏驗證：WHEN LNAMEI = SPACES OR LOW-VALUES
   - 帳號驗證：WHEN USERIDI = SPACES OR LOW-VALUES
   - 密碼驗證：WHEN PASSWDI = SPACES OR LOW-VALUES
   - 類型驗證：WHEN USRTYPEI = SPACES OR LOW-VALUES

5. **資料轉換與準備** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 資料結構轉換
   - MOVE USERIDI OF COUSR1AI TO SEC-USR-ID
   - MOVE FNAMEI OF COUSR1AI TO SEC-USR-FNAME
   - MOVE LNAMEI OF COUSR1AI TO SEC-USR-LNAME
   - MOVE PASSWDI OF COUSR1AI TO SEC-USR-PWD
   - MOVE USRTYPEI OF COUSR1AI TO SEC-USR-TYPE

6. **使用者檔案寫入** (段落: WRITE-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 新增使用者記錄
   - 執行：EXEC CICS WRITE DATASET('USRSEC') FROM(SEC-USER-DATA)
   - 主鍵：RIDFLD(SEC-USR-ID)
   - 鍵長：KEYLENGTH(LENGTH OF SEC-USR-ID)

7. **寫入結果處理** (段落: WRITE-USER-SEC-FILE)
   - 業務邏輯：錯誤處理 + 流程控制 - 結果回饋
   - 成功：DFHRESP(NORMAL) → 顯示成功訊息，清除欄位
   - 重複：DFHRESP(DUPKEY/DUPREC) → 顯示帳號已存在錯誤
   - 其他：顯示無法新增使用者錯誤訊息

8. **畫面更新與顯示** (段落: SEND-USRADD-SCREEN)
   - 業務邏輯：流程控制 - 畫面輸出
   - 填入標頭資訊：PERFORM POPULATE-HEADER-INFO
   - 顯示訊息：MOVE WS-MESSAGE TO ERRMSGO
   - 送出畫面：SEND MAP('COUSR1A') ERASE CURSOR

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **必填欄位檢查**：
  - 名字檢查：`WHEN FNAMEI OF COUSR1AI = SPACES OR LOW-VALUES` → 錯誤訊息 'First Name can NOT be empty...'
  - 姓氏檢查：`WHEN LNAMEI OF COUSR1AI = SPACES OR LOW-VALUES` → 錯誤訊息 'Last Name can NOT be empty...'
  - 帳號檢查：`WHEN USERIDI OF COUSR1AI = SPACES OR LOW-VALUES` → 錯誤訊息 'User ID can NOT be empty...'
  - 密碼檢查：`WHEN PASSWDI OF COUSR1AI = SPACES OR LOW-VALUES` → 錯誤訊息 'Password can NOT be empty...'
  - 類型檢查：`WHEN USRTYPEI OF COUSR1AI = SPACES OR LOW-VALUES` → 錯誤訊息 'User Type can NOT be empty...'

**核心邏輯** (段落: PROCESS-ENTER-KEY, WRITE-USER-SEC-FILE)：
- **資料轉換** (段落: PROCESS-ENTER-KEY)：
  - 帳號：`MOVE USERIDI OF COUSR1AI TO SEC-USR-ID`
  - 名字：`MOVE FNAMEI OF COUSR1AI TO SEC-USR-FNAME`
  - 姓氏：`MOVE LNAMEI OF COUSR1AI TO SEC-USR-LNAME`
  - 密碼：`MOVE PASSWDI OF COUSR1AI TO SEC-USR-PWD`
  - 類型：`MOVE USRTYPEI OF COUSR1AI TO SEC-USR-TYPE`

- **檔案寫入** (段落: WRITE-USER-SEC-FILE)：
  - 執行：`EXEC CICS WRITE DATASET(WS-USRSEC-FILE) FROM(SEC-USER-DATA) RIDFLD(SEC-USR-ID)`
  - 回應檢查：`EVALUATE WS-RESP-CD`

**資料邏輯** (段落: WRITE-USER-SEC-FILE)：
- **檔案操作**：
  - 命令：`EXEC CICS WRITE DATASET('USRSEC') FROM(SEC-USER-DATA)`
  - 存取方式：隨機寫入 (RANDOM WRITE)
  - 主鍵：使用者帳號 (SEC-USR-ID)
  - 記錄長度：LENGTH OF SEC-USER-DATA (80 bytes)

**控制邏輯** (段落: MAIN-PARA, WRITE-USER-SEC-FILE)：
- **成功路徑** (段落: WRITE-USER-SEC-FILE)：
  - `WHEN DFHRESP(NORMAL)`
  - `PERFORM INITIALIZE-ALL-FIELDS` - 清除輸入欄位
  - `MOVE DFHGREEN TO ERRMSGC` - 設定成功訊息顏色
  - `STRING 'User ' SEC-USR-ID ' has been added ...' INTO WS-MESSAGE`
  
- **失敗路徑** (段落: WRITE-USER-SEC-FILE)：
  - 重複帳號：`WHEN DFHRESP(DUPKEY) DUPREC` → 'User ID already exist...'
  - 其他錯誤：`WHEN OTHER` → 'Unable to Add User...'
  - 停留原畫面，顯示錯誤訊息

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COUSR01C as COUSR01C<br/>新增使用者程式
    participant USRSEC as USRSEC<br/>使用者檔案
    participant COADM01C as COADM01C<br/>管理選單

    User->>COUSR01C: 輸入使用者資料
    COUSR01C->>COUSR01C: 驗證必填欄位 (PROCESS-ENTER-KEY)
    
    alt 驗證失敗
        COUSR01C->>User: 顯示錯誤訊息
    else 驗證成功
        COUSR01C->>COUSR01C: 轉換資料格式 (PROCESS-ENTER-KEY)
        COUSR01C->>USRSEC: WRITE (WRITE-USER-SEC-FILE)
        
        alt 帳號重複
            USRSEC->>COUSR01C: DUPKEY/DUPREC
            COUSR01C->>User: 帳號已存在錯誤
        else 寫入失敗
            USRSEC->>COUSR01C: OTHER ERROR
            COUSR01C->>User: 無法新增使用者錯誤
        else 寫入成功
            USRSEC->>COUSR01C: NORMAL
            COUSR01C->>COUSR01C: 清除輸入欄位 (INITIALIZE-ALL-FIELDS)
            COUSR01C->>User: 顯示成功訊息
        end
    end
    
    alt PF3 鍵
        User->>COUSR01C: PF3 (返回)
        COUSR01C->>COADM01C: XCTL (RETURN-TO-PREV-SCREEN)
        COADM01C->>User: 顯示管理選單
    else PF4 鍵
        User->>COUSR01C: PF4 (清除)
        COUSR01C->>COUSR01C: 清除畫面 (CLEAR-CURRENT-SCREEN)
        COUSR01C->>User: 顯示空白畫面
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| FNAMEI | PIC X(20) | BMS Map | COUSR01.CPY | Y | 使用者名字 |
| LNAMEI | PIC X(20) | BMS Map | COUSR01.CPY | Y | 使用者姓氏 |
| USERIDI | PIC X(8) | BMS Map | COUSR01.CPY | Y | 使用者帳號 |
| PASSWDI | PIC X(8) | BMS Map | COUSR01.CPY | Y | 使用者密碼 |
| USRTYPEI | PIC X(1) | BMS Map | COUSR01.CPY | Y | 使用者類型 (U/A) |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COUSR01.CPY | 錯誤/成功訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COUSR01.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COUSR01.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COUSR01.CPY | 畫面標題一 |
| TITLE02O | PIC X(40) | BMS Map | COUSR01.CPY | 畫面標題二 |
| CURDATEO | PIC X(8) | BMS Map | COUSR01.CPY | 目前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COUSR01.CPY | 目前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COUSR01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CU01' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-USRSEC-FILE | PIC X(8) | 'USRSEC  ' | 使用者安全檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM WRITE | 使用者安全檔案新增 |

**USRSEC 記錄結構** (來源: CSUSR01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| SEC-USR-ID | PIC X(8) | 使用者帳號 (主鍵) |
| SEC-USR-FNAME | PIC X(20) | 使用者名字 |
| SEC-USR-LNAME | PIC X(20) | 使用者姓氏 |
| SEC-USR-PWD | PIC X(8) | 使用者密碼 |
| SEC-USR-TYPE | PIC X(1) | 使用者類型 (U=一般使用者, A=管理員) |
| SEC-USR-FILLER | PIC X(23) | 保留欄位 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 名字長度最大20位元 | 段落: BMS Map 定義, COUSR01.CPY |
| BC-002 | 姓氏長度最大20位元 | 段落: BMS Map 定義, COUSR01.CPY |
| BC-003 | 使用者帳號長度最大8位元 | 段落: BMS Map 定義, COUSR01.CPY |
| BC-004 | 密碼長度最大8位元 | 段落: BMS Map 定義, COUSR01.CPY |
| BC-005 | 使用者類型限定1位元 | 段落: BMS Map 定義, COUSR01.CPY |
| BC-006 | 使用者類型值域限制 (U/A) | 段落: 業務規則 [待確認] |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 名字欄位空白 | First Name can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 姓氏欄位空白 | Last Name can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 帳號欄位空白 | User ID can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 密碼欄位空白 | Password can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 類型欄位空白 | User Type can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 帳號重複 | User ID already exist... | 停留原畫面顯示錯誤訊息 | 段落: WRITE-USER-SEC-FILE |
| 檔案寫入失敗 | Unable to Add User... | 停留原畫面顯示錯誤訊息 | 段落: WRITE-USER-SEC-FILE |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COUSR01.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF4 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET, DFHGREEN 等常數) |
| 檔案 | USRSEC | 使用者安全檔案 (WRITE, 隨機存取) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式) |
| 程式 | COSGN00C | 登入畫面 (初始進入時的預設返回程式) |
| BMS Map | COUSR1A | 新增使用者畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2025-12-25  
**最後更新日期**: 2025-12-25  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COUSR01C.cbl (主程式)
- COUSR01.CPY (BMS Map)
- CSUSR01Y.CPY (使用者檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)

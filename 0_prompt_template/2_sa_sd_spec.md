# 步驟二、SA/SD 規格書生成

## 任務目標

基於步驟一產出內容，生成結構化分析/設計規格書。

## 輸入資料

- 程式模組清單 (01-program-inventory.md)
- 資料庫 Schema (02-database-schema.md)
- 整合介面清單 (03-integration-interfaces.md)
- 系統指引 (0_system_prompt.md)

## 核心原則

- **直接證據優先**：僅提取輸入資料中的明確資訊
- **追溯性要求**：所有功能需求必須標註程式碼來源
- **不確定標註**：無法從程式碼確認的項目標註 [待確認]
- **禁止推測**：不根據一般業務慣例或經驗推測功能
## 分析方法論

### 資訊提取原則

- **直接證據優先**：優先使用程式碼中的明確邏輯（IF、EXEC CICS、PERFORM）
- **間接證據補充**：使用程式註解、變數命名推斷功能意圖
- **不確定標註**：無法從程式碼確認的項目標註 [待確認]
- **禁止推測**：不根據一般業務慣例或經驗推測功能

### 程式碼位置標註規範

所有功能需求、業務邏輯、錯誤處理都必須標註來源：

- **格式**：`(段落: 段落名稱, 行: 行號)` 或 `(段落: 段落名稱)`
- **範例**：`(段落: 0250-VALIDATE-INPUT, 行: 234-238)`
- **多處來源**：`(段落: 0200-RECEIVE + 0250-VALIDATE)`

### 完整性檢查清單

**⚠️ 重要：必須逐一檢查以下程式碼模式，避免遺漏關鍵邏輯**

#### 1. 資料轉換與處理邏輯
- **MOVE FUNCTION** 語句：
  - `FUNCTION UPPER-CASE` - 大小寫轉換
  - `FUNCTION LOWER-CASE` - 小寫轉換  
  - `FUNCTION REVERSE` - 字串反轉
  - `FUNCTION TRIM` - 去除空白
  - `FUNCTION NUMVAL` - 數值轉換
  - `FUNCTION CURRENT-DATE` - 日期時間取得
- **INSPECT** 語句：
  - `INSPECT ... CONVERTING` - 字元轉換
  - `INSPECT ... REPLACING` - 字串替換
  - `INSPECT ... TALLYING` - 字元計數
- **STRING/UNSTRING** 語句：
  - 字串組合與分解邏輯
  - 分隔符號處理

#### 2. 計算與數值處理
- **COMPUTE** 語句：所有數學運算
- **ADD/SUBTRACT/MULTIPLY/DIVIDE** 語句
- **數值格式轉換**：PIC 9 ↔ PIC X 轉換
- **小數點處理**：ROUNDED 選項

#### 3. 條件判斷與分支邏輯  
- **所有 IF 語句**：包含巢狀條件
- **EVALUATE WHEN** 語句：多重選擇邏輯
- **88 階層條件名稱**：條件值判斷
- **SEARCH/SEARCH ALL** 語句：陣列搜尋

#### 4. 迴圈與重複處理
- **PERFORM VARYING** 語句：計數迴圈
- **PERFORM UNTIL** 語句：條件迴圈  
- **PERFORM TIMES** 語句：固定次數迴圈
- **陣列處理邏輯**：OCCURS 欄位操作

#### 5. 檔案與資料庫操作
- **所有 EXEC CICS** 命令：READ、WRITE、REWRITE、DELETE
- **檔案狀態檢查**：RESP、RESP2 處理
- **HANDLE CONDITION** 語句：異常處理設定
- **SYNCPOINT** 語句：交易控制

#### 6. 畫面與使用者介面
- **SEND MAP/RECEIVE MAP**：畫面輸出入
- **游標控制**：CURSOR 設定
- **屬性控制**：FSET、UNPROT 等
- **按鍵處理**：EIBAID 判斷

#### 7. 程式流程控制
- **PERFORM** 語句：段落呼叫
- **GOBACK/EXIT** 語句：程式結束
- **CALL** 語句：子程式呼叫
- **CANCEL** 語句：程式取消

#### 8. 錯誤處理與驗證
- **所有錯誤訊息設定**：MOVE ... TO MESSAGE
- **驗證失敗處理**：SET ERROR-FLAG
- **回復機制**：ROLLBACK 邏輯
- **LOG 記錄**：稽核軌跡

### 來源依據規範

所有功能需求必須標註明確的程式碼來源，格式如下：

- **CICS 命令**：`命令類型(參數) (段落: 段落名稱/行號)`
  - 範例：`READ FILE('USRSEC') KEY(WS-USER-ID) (段落: 0300-READ-USER)`
- **條件判斷**：`判斷式 (段落: 段落名稱, 行: 行號)`
  - 範例：`IF USERIDI = SPACES (段落: 0250-VALIDATE-INPUT, 行: 234)`
- **檔案操作**：`操作類型 檔案名稱 (段落: 段落名稱)`
  - 範例：`WRITE FILE('TRANLOG') (段落: 0900-WRITE-LOG)`
## 輸出規格

每個程式產出功能規格書，包含：

### 1. 背景與目的

- **功能存在原因**：基於程式註解或上下文分析
- **要解決的問題**：從檔案存取模式和處理邏輯推導

### 2. 功能需求

- **表格格式**：需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源
- **程式碼來源必須具體**：段落名稱、行號、CICS 命令等
- **涵蓋所有主要 CICS 命令和業務邏輯**

**業務邏輯類型包含**：
- **參數驗證**：輸入格式、必填檢查、業務規則驗證
- **處理邏輯**：核心計算、狀態轉換、條件分支、**資料轉換**
- **資料存取**：檔案操作、查詢條件、更新規則
- **錯誤處理**：異常捕獲、錯誤恢復、訊息處理
- **流程控制**：畫面跳轉、程式呼叫、交易控制
- **安全控制**：身分驗證、授權檢查、稽核記錄

**⚠️ 特別注意：處理邏輯必須包含所有資料轉換操作**
- **大小寫轉換**：FUNCTION UPPER-CASE、LOWER-CASE
- **格式轉換**：數值↔字串、日期格式化
- **字串處理**：TRIM、REVERSE、STRING、UNSTRING
- **字元替換**：INSPECT CONVERTING、REPLACING
- **數值計算**：COMPUTE、ADD、SUBTRACT 等

### 3. 流程與邏輯

- **處理步驟**：詳細的程式執行流程（含條件分支）
- **業務邏輯詳細分析**：
  - **驗證邏輯**：參數檢查、格式驗證、業務規則
  - **核心邏輯**：主要處理流程、計算規則、決策邏輯
  - **資料邏輯**：檔案存取、資料轉換、持久化操作
  - **控制邏輯**：流程分支、異常處理、狀態管理
- **循序圖**：完整的 Mermaid sequence diagram，包含所有參與者和互動
  - 必須反映實際程式邏輯，包含錯誤處理路徑

### 4. 輸入/輸出

- **輸入資料**：表格包含欄位名稱、資料型態、來源、Copybook、必填、說明
- **輸出資料**：表格包含欄位名稱、資料型態、目的地、Copybook、說明
- **工作變數**：表格包含變數名稱、資料型態、初始值、用途說明
- **檔案記錄結構**：表格包含檔案名稱、記錄結構、存取方式、用途說明
- **必須對應到實際的 Copybook 定義**

### 5. 限制條件

- **邊界條件**：表格包含條件編號、條件描述、程式碼位置
- **錯誤處理**：表格包含錯誤情況、錯誤訊息、處理方式、程式碼位置
- **基於實際的 IF 判斷式和 HANDLE CONDITION**

### 6. 系統相依性

- **表格格式**：類型 | 名稱 | 用途
- **包含所有 Copybook、檔案、被呼叫程式、BMS Map**
## 範例結構（參考 CC00 登入功能）

### 標題格式

```markdown
#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證  
#### 對應程式: COSGN00C
#### 交易代碼: CC00
```

### 內容結構範例

#### 1. 背景與目的

```markdown
**功能存在原因**：
- 提供使用者身分驗證機制，確保系統安全性

**要解決的問題**：
- 驗證使用者帳號與密碼的正確性
- 區分一般使用者與管理員權限
- 根據使用者類型導向不同的功能選單
```

#### 2. 功能需求（表格格式）

```markdown
| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入帳號與密碼 | 參數驗證 | RECEIVE MAP COSGN00 (段落: 0200-RECEIVE-INPUT) |
| FR-002 | 驗證帳號格式（8位英數字） | 參數驗證 | IF USERIDI = SPACES (段落: 0250-VALIDATE-INPUT, 行: 234) |
| FR-003 | 驗證密碼長度（至少6位） | 參數驗證 | IF LENGTH OF PASSWDI < 6 (段落: 0250-VALIDATE-INPUT, 行: 238) |
| FR-003A | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID (段落: 0250-VALIDATE-INPUT) |
| FR-003B | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD (段落: 0250-VALIDATE-INPUT) |
| FR-004 | 查詢使用者安全檔案 | 資料存取 | READ FILE('USRSEC') KEY(WS-USER-ID) (段落: 0300-READ-USER) |
| FR-005 | 比對使用者密碼 | 處理邏輯 | IF SEC-USER-PWD = WS-INPUT-PWD (段落: 0350-VERIFY-PASSWORD) |
| FR-006 | 檢查使用者狀態 | 處理邏輯 | IF SEC-USER-STATUS = 'A' (段落: 0350-VERIFY-PASSWORD) |
| FR-007 | 判斷使用者類型權限 | 安全控制 | IF SEC-USER-TYPE = 'A' (段落: 0400-CHECK-AUTHORITY) |
| FR-008 | 處理登入失敗 | 錯誤處理 | HANDLE CONDITION NOTFND (段落: 0999-ERROR-HANDLER) |
| FR-009 | 轉向對應選單 | 流程控制 | XCTL PROGRAM('COADM01C') (段落: 0500-TRANSFER-MENU) |
| FR-010 | 維持交易狀態 | 流程控制 | RETURN TRANSID('CC00') (段落: 0600-RETURN-TRANSACTION) |
```
#### 3. 流程與邏輯

```markdown
**處理步驟**：

1. **判斷是否首次進入** (段落: 0100-MAIN-PROCESS)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化畫面狀態
   - 處理：SEND MAP COSGN00 ERASE

2. **處理使用者按鍵** (段落: 0200-RECEIVE-INPUT)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行登入驗證
   - PF3 鍵：結束程式
   - 其他：顯示錯誤訊息

3. **輸入參數驗證** (段落: 0250-VALIDATE-INPUT)
   - 業務邏輯：參數驗證 - 帳號密碼格式檢查
   - 帳號必填：IF USERIDI = SPACES
   - 帳號長度：IF LENGTH OF USERIDI NOT = 8
   - 密碼必填：IF PASSWDI = SPACES
   - 密碼長度：IF LENGTH OF PASSWDI < 6

4. **輸入資料轉換** (段落: 0250-VALIDATE-INPUT)
   - 業務邏輯：處理邏輯 - 資料標準化處理
   - 帳號轉大寫：FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID
   - 密碼轉大寫：FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD
   - 目的：確保大小寫一致性，避免比對錯誤

5. **使用者安全檔案查詢** (段落: 0300-READ-USER)
   - 業務邏輯：資料存取 - 使用者資料讀取
   - 執行：EXEC CICS READ FILE('USRSEC') KEY(WS-USER-ID)
   - 錯誤處理：HANDLE CONDITION NOTFND

6. **密碼比對與狀態檢查** (段落: 0350-VERIFY-PASSWORD)
   - 業務邏輯：處理邏輯 - 身分驗證核心邏輯
   - 密碼比對：IF SEC-USER-PWD NOT = WS-INPUT-PWD
   - 狀態檢查：IF SEC-USER-STATUS NOT = 'A'

7. **權限判斷與選單導向** (段落: 0400-CHECK-AUTHORITY, 0500-TRANSFER-MENU)
   - 業務邏輯：安全控制 + 流程控制 - 授權與導航
   - IF SEC-USER-TYPE = 'A' THEN XCTL 'COADM01C'
   - ELSE XCTL 'COMEN01C'

8. **錯誤處理與訊息顯示** (段落: 0999-ERROR-HANDLER)
   - 業務邏輯：錯誤處理 - 異常情況處理
   - 顯示錯誤訊息於畫面
   - RETURN TRANSID('CC00') 停留原畫面
```

**業務邏輯詳細分析**：

**驗證邏輯** (段落: 0250-VALIDATE-INPUT)：
- **帳號驗證**：
  - 必填檢查：`IF USERIDI = SPACES` → 錯誤訊息 'ERR-001: 請輸入帳號'
  - 長度檢查：`IF LENGTH OF USERIDI NOT = 8` → 錯誤訊息 'ERR-002: 帳號須為8位'
  - 格式規則：檢查是否為英數字 (程式碼行: 234-245)

- **密碼驗證**：
  - 必填檢查：`IF PASSWDI = SPACES` → 錯誤訊息 'ERR-003: 請輸入密碼'
  - 長度檢查：`IF LENGTH OF PASSWDI < 6` → 錯誤訊息 'ERR-004: 密碼至少6位'

**核心邏輯** (段落: 0300-0400)：
- **使用者查詢** (段落: 0300-READ-USER)：
  - 執行：`EXEC CICS READ FILE('USRSEC') KEY(WS-USER-ID) INTO(SEC-USER-DATA) RESP(WS-RESP-CD)`
  - 檔案不存在：`IF WS-RESP-CD = DFHRESP(NOTFND)` → 錯誤訊息 'ERR-005: 帳號不存在'

- **密碼比對** (段落: 0350-VERIFY-PASSWORD)：
  - 判斷：`IF SEC-USER-PWD NOT = WS-INPUT-PWD`
  - 失敗處理：`SET WS-ERR-FLG TO 'Y'` + 錯誤訊息 'ERR-006: 密碼錯誤'

- **狀態檢查** (段落: 0350-VERIFY-PASSWORD)：
  - 判斷：`IF SEC-USER-STATUS NOT = 'A'`
  - 失敗處理：錯誤訊息 'ERR-007: 帳號已停用'

- **權限判斷** (段落: 0400-CHECK-AUTHORITY)：
  - `IF SEC-USER-TYPE = 'A' THEN`
    - `MOVE 'COADM01C' TO WS-NEXT-PROGRAM`
  - `ELSE`
    - `MOVE 'COMEN01C' TO WS-NEXT-PROGRAM`

**資料邏輯** (段落: 0300-READ-USER)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ FILE('USRSEC') KEY(WS-USER-ID) INTO(SEC-USER-DATA)`
  - 存取方式：隨機讀取 (RANDOM READ)
  - 主鍵：使用者帳號 (SEC-USER-ID)

**控制邏輯** (段落: 0500-TRANSFER-MENU, 0600-RETURN-TRANSACTION)：
- **成功路徑** (段落: 0500-TRANSFER-MENU)：
  - `EXEC CICS XCTL PROGRAM(WS-NEXT-PROGRAM) COMMAREA(WS-COMM-AREA) LENGTH(100)`
  
- **失敗路徑** (段落: 0600-RETURN-TRANSACTION)：
  - `SEND MAP COSGN00 DATAONLY`
  - `RETURN TRANSID('CC00')`
  - 停留原畫面，顯示錯誤訊息
#### 4. 輸入/輸出（詳細表格）

```markdown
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
| WS-INPUT-PWD | PIC X(8) | - | 使用者密碼工作區 |
| WS-NEXT-PROGRAM | PIC X(8) | SPACES | 下一個程式名稱 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM READ | 使用者安全驗證檔案 |

**USRSEC 記錄結構** (來源: CSUSR01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| SEC-USER-ID | PIC X(8) | 使用者帳號 (主鍵) |
| SEC-USER-PWD | PIC X(8) | 使用者密碼 |
| SEC-USER-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| SEC-USER-STATUS | PIC X(1) | 使用者狀態 (A=啟用, I=停用) |
| SEC-USER-NAME | PIC X(25) | 使用者姓名 |
| SEC-LAST-SIGNIN-DATE | PIC X(10) | 最後登入日期 |
| SEC-LAST-SIGNIN-TIME | PIC X(8) | 最後登入時間 |
```
#### 5. 限制條件（分為邊界條件和錯誤處理）

```markdown
**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳號長度必須等於8位 | 段落: 0250-VALIDATE-INPUT, 行: 234 |
| BC-002 | 密碼長度最少6位 | 段落: 0250-VALIDATE-INPUT, 行: 238 |
| BC-003 | 使用者類型限定值 (A/U) | 段落: 0400-CHECK-AUTHORITY, 行: 345 |
| BC-004 | 使用者狀態限定值 (A/I) | 段落: 0350-VERIFY-PASSWORD, 行: 289 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳號欄位空白 | ERR-001: 請輸入帳號 | 停留原畫面顯示錯誤訊息 | 段落: 0250-VALIDATE-INPUT |
| 帳號長度不符 | ERR-002: 帳號須為8位 | 停留原畫面顯示錯誤訊息 | 段落: 0250-VALIDATE-INPUT |
| 密碼欄位空白 | ERR-003: 請輸入密碼 | 停留原畫面顯示錯誤訊息 | 段落: 0250-VALIDATE-INPUT |
| 密碼長度不足 | ERR-004: 密碼至少6位 | 停留原畫面顯示錯誤訊息 | 段落: 0250-VALIDATE-INPUT |
| 帳號不存在 | ERR-005: 帳號不存在 | 停留原畫面顯示錯誤訊息 | 段落: 0300-READ-USER |
| 密碼錯誤 | ERR-006: 密碼錯誤 | 停留原畫面顯示錯誤訊息 | 段落: 0350-VERIFY-PASSWORD |
| 帳號已停用 | ERR-007: 帳號已停用 | 停留原畫面顯示錯誤訊息 | 段落: 0350-VERIFY-PASSWORD |
| 檔案讀取失敗 | ERR-999: 系統錯誤，請聯絡管理員 | 停留原畫面顯示錯誤訊息 | 段落: 0999-ERROR-HANDLER |
```

#### 6. 系統相依性（完整清單）

```markdown
| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | USRSEC | 使用者安全檔案 (READ, 隨機存取) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標程式) |
| BMS Map | COSGN00 | 登入畫面定義 (RECEIVE/SEND MAP) |
```
## 業務邏輯提取規範

### 核心業務邏輯組件分類

在功能需求和流程邏輯分析中，必須識別並分類以下業務邏輯類型：

#### 1. 參數驗證 (Parameter Validation)

- 輸入欄位格式驗證（長度、型態、必填檢查）
- 業務規則驗證（帳號格式、密碼複雜度、數值範圍）
- 跨欄位關聯驗證（日期區間、金額一致性）

**識別方法**：
- **關鍵字**：`IF...= SPACES`、`LENGTH OF`、`NUMERIC`、`ALPHABETIC`
- **段落名稱**：`VALIDATE`、`CHECK`、`VERIFY`
- **程式碼模式**：連續的 IF 判斷式檢查輸入欄位

#### 2. 處理邏輯 (Process Logic)

- 核心業務計算（利息計算、餘額更新、手續費計算）
- 狀態轉換邏輯（帳戶狀態、交易狀態變更）
- 條件分支處理（使用者類型判斷、權限控制）

**識別方法**：
- **關鍵字**：`COMPUTE`、`ADD`、`SUBTRACT`、`MULTIPLY`、`DIVIDE`
- **段落名稱**：`PROCESS`、`CALCULATE`、`UPDATE`、`COMPUTE`
- **程式碼模式**：`EVALUATE`、`IF-THEN-ELSE` 決策結構

#### 3. 資料存取 (Data Access)

- 檔案讀取條件（主鍵查詢、範圍查詢）
- 資料更新規則（欄位更新、記錄鎖定）
- 交易完整性控制（COMMIT/ROLLBACK 邏輯）

**識別方法**：
- **關鍵字**：`READ`、`WRITE`、`REWRITE`、`DELETE`、`START`、`READNEXT`
- **CICS 命令**：`EXEC CICS READ FILE`、`EXEC CICS WRITE`
- **程式碼模式**：`FILE STATUS` 檢查、`HANDLE CONDITION`

#### 4. 錯誤處理 (Error Handling)

- 系統錯誤處理（檔案不存在、網路異常）
- 業務錯誤處理（餘額不足、重複交易）
- 錯誤恢復機制（重試邏輯、補償交易）

**識別方法**：
- **關鍵字**：`HANDLE CONDITION`、`RESP`、`FILE STATUS`
- **段落名稱**：`ERROR`、`EXCEPTION`、`ABEND`
- **程式碼模式**：`DFHRESP(NOTFND)`、`IF RESP NOT = DFHRESP(NORMAL)`

#### 5. 流程控制 (Flow Control)

- 畫面流程控制（頁面跳轉、選單導航）
- 程式呼叫順序（LINK/XCTL 決策邏輯）
- 交易持續性控制（RETURN TRANSID 條件）

**識別方法**：
- **關鍵字**：`XCTL`、`LINK`、`RETURN`、`GOBACK`
- **CICS 命令**：`EXEC CICS XCTL`、`EXEC CICS RETURN TRANSID`
- **程式碼模式**：程式名稱指派、COMMAREA 傳遞

#### 6. 安全控制 (Security Control)

- 身分驗證邏輯（密碼比對、帳號狀態檢查）
- 授權控制邏輯（功能權限、資料存取權限）
- 稽核記錄邏輯（操作日誌、異常記錄）

**識別方法**：
- **關鍵字**：`USER-TYPE`、`USER-STATUS`、`AUTHORITY`、`PERMISSION`
- **段落名稱**：`SECURITY`、`AUTH`、`VERIFY`、`CHECK-AUTHORITY`
- **程式碼模式**：使用者類型判斷、權限旗標檢查
### 程式碼分析規則

#### 資訊提取優先順序

1. **程式碼邏輯**：IF、PERFORM、READ、WRITE、EXEC CICS 命令
2. **程式註解**：開頭說明、段落註解、功能描述
3. **Copybook 定義**：欄位結構、資料型態、長度限制
4. **JCL 定義**：檔案配置、執行順序、參數設定

#### 功能需求提取來源對照表

| 程式碼模式 | 功能需求描述 | 業務邏輯類型 | 標註範例 |
|-----------|-------------|-------------|----------|
| `EXEC CICS RECEIVE MAP` | 接收畫面輸入 | 參數驗證 | RECEIVE MAP (段落: 0200-RECEIVE-INPUT) |
| `EXEC CICS READ FILE` | 檔案查詢 | 資料存取 | READ FILE('USRSEC') (段落: 0300-READ-USER) |
| `EXEC CICS WRITE FILE` | 新增記錄 | 資料存取 | WRITE FILE('TRANLOG') (段落: 0400-WRITE-LOG) |
| `EXEC CICS REWRITE` | 更新記錄 | 資料存取 | REWRITE FILE('ACCTMST') (段落: 0500-UPDATE-ACCOUNT) |
| `EXEC CICS DELETE` | 刪除記錄 | 資料存取 | DELETE FILE('TEMP') (段落: 0600-DELETE-TEMP) |
| `EXEC CICS LINK` | 呼叫子程式 | 流程控制 | LINK PROGRAM('SUBPGM') (段落: 0700-CALL-SUB) |
| `EXEC CICS XCTL` | 轉向程式 | 流程控制 | XCTL PROGRAM('NEXTPGM') (段落: 0800-TRANSFER) |
| `EXEC CICS RETURN TRANSID` | 維持交易 | 流程控制 | RETURN TRANSID('CC01') (段落: 0900-RETURN) |
| `IF...= SPACES` | 必填檢查 | 參數驗證 | IF USERIDI = SPACES (段落: 0250-VALIDATE, 行: 123) |
| `IF LENGTH OF...` | 長度驗證 | 參數驗證 | IF LENGTH OF PASSWDI < 6 (段落: 0250-VALIDATE, 行: 125) |
| `IF...NUMERIC` | 數值驗證 | 參數驗證 | IF AMOUNT NOT NUMERIC (段落: 0250-VALIDATE, 行: 130) |
| `COMPUTE` | 業務計算 | 處理邏輯 | COMPUTE INTEREST (段落: 0350-CALC-INTEREST) |
| `EVALUATE WHEN` | 條件分支 | 處理邏輯 | EVALUATE USER-TYPE (段落: 0400-CHECK-TYPE) |
| `HANDLE CONDITION` | 錯誤處理 | 錯誤處理 | HANDLE CONDITION NOTFND (段落: 0999-ERROR) |
| `IF RESP NOT = DFHRESP(NORMAL)` | 回應碼檢查 | 錯誤處理 | IF RESP NOT = DFHRESP(NORMAL) (段落: 0350-CHECK-RESP) |

#### 流程分析重點

- **首次進入判斷**：`IF EIBCALEN = 0` 的處理
- **按鍵處理**：`EVALUATE EIBAID` 的不同值處理（ENTER、PF3、其他）
- **檔案操作流程**：READ → 判斷 → 處理 → 回應
- **錯誤處理路徑**：NOTFND、DUPREC、IOERR 等條件
- **成功路徑**：XCTL 轉向或 RETURN 繼續

#### 循序圖繪製要求

- 包含所有參與者：使用者、程式、檔案、其他程式
- 顯示條件分支：alt/else 結構
- 標註關鍵操作：READ、WRITE、XCTL、RETURN
- 包含錯誤處理路徑
- 使用 mermaid sequenceDiagram 語法

**範例**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COSGN00C as COSGN00C<br/>登入程式
    participant USRSEC as USRSEC<br/>使用者檔案
    participant COADM01C as COADM01C<br/>管理員選單

    User->>COSGN00C: 輸入帳號密碼
    COSGN00C->>COSGN00C: 驗證格式 (0250-VALIDATE)
    
    alt 格式錯誤
        COSGN00C->>User: 顯示錯誤訊息
    else 格式正確
        COSGN00C->>USRSEC: READ (0300-READ-USER)
        
        alt 帳號不存在
            USRSEC->>COSGN00C: NOTFND
            COSGN00C->>User: 帳號不存在
        else 帳號存在
            USRSEC->>COSGN00C: 回傳使用者資料
            COSGN00C->>COSGN00C: 比對密碼 (0350-VERIFY)
            
            alt 密碼錯誤
                COSGN00C->>User: 密碼錯誤
            else 密碼正確
                COSGN00C->>COSGN00C: 檢查權限 (0400-CHECK-AUTH)
                COSGN00C->>COADM01C: XCTL (0500-TRANSFER)
                COADM01C->>User: 顯示管理員選單
            end
        end
    end
```
### 輸入輸出分析

#### 畫面欄位
- 從 BMS Map copybook 提取
- **命名規則**：欄位名稱 + I (輸入) 或 O (輸出)
- **範例**：USERIDI、USERIDO

#### 檔案欄位
- 從檔案 copybook 提取
- **前綴識別**：SEC-、ACCT-、TRAN- 等
- 完整記錄結構定義

#### COMMAREA 結構
- 程式間傳遞的資料
- **識別**：DFHCOMMAREA、WS-COMM-AREA
- 包含欄位清單和用途

#### 工作變數
- WS- 開頭的內部處理變數
- WS-PGMNAME、WS-TRANID 等
- 記錄初始值和用途

#### 系統變數
- EIBCALEN、EIBAID、EIBTRNID 等
- CICS 系統自動提供
- 用於流程控制判斷

### 限制條件識別

- **長度限制**：PIC X(8)、PIC 9(4) 等定義
- **必填檢查**：IF field = SPACES 的判斷
- **格式驗證**：數值、日期格式檢查
- **業務規則**：使用者類型、狀態碼限制
- **檔案狀態**：FILE STATUS 檢查

### 錯誤訊息對應

- 從 WS-MESSAGE 或訊息 copybook 提取
- 對應到具體的錯誤條件
- 包含處理方式（顯示訊息、停留畫面、轉向等）
- 標註程式碼位置（段落名稱或行號）
## 輸出格式要求

### 檔案結構

- **語言**：繁體中文（程式名稱、技術術語保留英文）
- **檔案命名**：`{序號}-{功能代號}-{類型}-function-spec.md`
  - **序號**：依照目前最大序號遞增 (01, 02, 03...)
  - **功能代號**：CC00, CBACT01P 等
  - **類型**：online (線上交易) 或 batch (批次作業)
  - **範例**：`01-CC00-online-function-spec.md`、`02-CBACT01P-batch-function-spec.md`
- **輸出位置**：`/2_sa_sd/`

### 文件標頭

```markdown
---
**修正記錄**
- 修正日期：YYYY-MM-DD
- 修正項目數：格式統一化
- 修正類型：標題層級、章節結構統一
- 驗證報告：/3_verify_sa_sd/{序號}-{功能代號}-verification-report.md
---

# 功能規格書（線上交易/批次作業）
```

### 章節標題層級

```markdown
# 文件標題 (H1)

#### 功能基本資訊 (H4)
#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證
#### 對應程式: COSGN00C
#### 交易代碼: CC00

---

##### 主要章節 (H5)
##### 1. 背景與目的
##### 2. 功能需求
##### 3. 流程與邏輯

**粗體** 子章節標題
**功能存在原因**：
**處理步驟**：
```

### 文件結尾

```markdown
---

**文件產生日期**: YYYY-MM-DD  
**最後更新日期**: YYYY-MM-DD  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COSGN00C.cbl (主程式)
- COSGN00.CPY (BMS Map)
- CSUSR01Y.CPY (使用者檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)
```
## 品質檢查清單

### 追溯性檢查

- ☑ 所有功能需求都標註了具體程式碼位置（段落名稱或行號）
- ☑ 所有業務規則都可追溯至 IF/WHEN 判斷式
- ☑ 所有檔案操作都標註了 CICS 命令位置
- ☑ 所有錯誤處理都對應到 HANDLE CONDITION 或 RESP 檢查
- ☑ 所有資料欄位都對應到具體的 Copybook 定義
- ☑ **所有 FUNCTION 語句都已識別並記錄**（UPPER-CASE、NUMVAL 等）
- ☑ **所有 MOVE、COMPUTE 語句都已檢查**（資料轉換邏輯）
- ☑ **所有 INSPECT、STRING 語句都已分析**（字串處理邏輯）

### 內容完整性檢查

- ☑ 所有資訊可追溯至輸入資料
- ☑ 不確定項目標註 [待確認]
- ☑ 循序圖完整反映程式邏輯流程
- ☑ 輸入/輸出欄位對應到實際 Copybook
- ☑ 錯誤處理涵蓋所有異常情況
- ☑ 系統相依性清單完整無遺漏
- ☑ **資料轉換邏輯完整記錄**（大小寫、格式轉換等）
- ☑ **計算邏輯完整分析**（所有數學運算）
- ☑ **迴圈邏輯完整描述**（PERFORM VARYING 等）

### 格式統一性檢查

- ☑ 表格格式統一，欄位完整
- ☑ 程式碼位置標註具體（段落名稱或關鍵字）
- ☑ 標題層級符合規範 (H1/H4/H5/粗體)

### 邏輯完整性檢查

- ☑ **所有 MOVE FUNCTION 語句已記錄為功能需求**
- ☑ **所有資料轉換邏輯已分類為「處理邏輯」類型**
- ☑ **所有字串處理已包含在業務邏輯分析中**
- ☑ **所有數值計算已記錄具體公式或邏輯**
- ☑ **所有條件分支已完整分析（包含 ELSE 路徑）**
- ☑ **所有迴圈邏輯已說明處理範圍和終止條件**

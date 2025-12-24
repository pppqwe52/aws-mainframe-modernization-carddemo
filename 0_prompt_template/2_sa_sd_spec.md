# 步驟二、SA/SD 規格書生成

## 任務目標
基於步驟一產出內容，生成結構化分析/設計規格書。

## 輸入資料
- 程式模組清單 (`01-program-inventory.md`)
- 資料庫 Schema (`02-database-schema.md`) 
- 整合介面清單 (`03-integration-interfaces.md`)
- 系統指引 (`0_system_prompt.md`)

**核心原則**：
- 僅提取輸入資料中的明確資訊
- 不確定項目標註 `[待確認]`
- 禁止推測或延伸功能

## 輸出規格

### 每個程式產出功能規格書，包含：

#### 1. 背景與目的
- **功能存在原因**：基於程式註解或上下文分析
- **要解決的問題**：從檔案存取模式和處理邏輯推導

#### 2. 功能需求
- 表格格式：需求編號 | 需求描述 | 來源
- 來源必須具體：RECEIVE MAP、READ FILE、程式邏輯比對等
- 涵蓋所有主要 CICS 命令和業務邏輯

#### 3. 流程與邏輯
- **處理步驟**：詳細的程式執行流程（含條件分支）
- **循序圖**：完整的 Mermaid sequence diagram，包含所有參與者和互動
- 必須反映實際程式邏輯，包含錯誤處理路徑

#### 4. 輸入/輸出
- **輸入資料**：表格包含欄位名稱、資料型態、來源、Copybook、必填、說明
- **輸出資料**：表格包含欄位名稱、資料型態、目的地、Copybook、說明
- 必須對應到實際的 Copybook 定義

#### 5. 限制條件
- **邊界條件**：表格包含條件編號、條件描述、程式碼位置
- **錯誤處理**：表格包含錯誤情況、錯誤訊息、處理方式、程式碼位置
- 基於實際的 IF 判斷式和 HANDLE CONDITION

#### 6. 系統相依性
- 表格格式：類型 | 名稱 | 用途
- 包含所有 Copybook、檔案、被呼叫程式、BMS Map

## 範例結構（參考 CC00 登入功能）

### 標題格式
```
#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證  
#### 對應程式: COSGN00C
#### 交易代碼: CC00
```

### 內容結構範例

#### 1. 背景與目的
```
**功能存在原因**：
- 提供使用者身分驗證機制，確保系統安全性

**要解決的問題**：
- 驗證使用者帳號與密碼的正確性
- 區分一般使用者與管理員權限
- 根據使用者類型導向不同的功能選單
```

#### 2. 功能需求（表格格式）
```
| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | RECEIVE MAP COSGN00 |
| FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | READ FILE('USRSEC') |
```

#### 3. 流程與邏輯
```
**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 處理使用者按鍵（ENTER/PF3/其他）
3. 登入驗證流程
4. 驗證結果處理

**循序圖**：
完整的 mermaid sequence diagram，包含所有參與者和條件分支
```

#### 4. 輸入/輸出（詳細表格）
```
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
| WS-USER-PWD | PIC X(8) | - | 使用者密碼工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM READ | 使用者安全驗證檔案 |
```

#### 5. 限制條件（分為邊界條件和錯誤處理）
```
**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
```

#### 6. 系統相依性（完整清單）
```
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
```

## 程式碼分析規則

### 資訊提取優先順序
1. **程式碼邏輯**：IF、PERFORM、READ、WRITE、EXEC CICS 命令
2. **程式註解**：開頭說明、段落註解、功能描述
3. **Copybook 定義**：欄位結構、資料型態、長度限制
4. **JCL 定義**：檔案配置、執行順序、參數設定

### 功能需求提取來源
- `EXEC CICS RECEIVE MAP` → 接收畫面輸入
- `EXEC CICS READ/WRITE FILE` → 檔案操作需求
- `EXEC CICS LINK/XCTL` → 程式呼叫轉向
- `IF/EVALUATE/WHEN` → 條件邏輯處理
- `HANDLE CONDITION/RESP` → 錯誤處理機制
- `RETURN TRANSID` → 交易持續性維持
- `ASSIGN APPLID/SYSID` → 系統資訊取得

### 流程分析重點
- **首次進入判斷**：EIBCALEN = 0 的處理
- **按鍵處理**：EIBAID 的不同值處理（ENTER、PF3、其他）
- **檔案操作流程**：READ → 判斷 → 處理 → 回應
- **錯誤處理路徑**：NOTFND、DUPREC、IOERR 等條件
- **成功路徑**：XCTL 轉向或 RETURN 繼續

### 循序圖繪製要求
- 包含所有參與者：使用者、程式、檔案、其他程式
- 顯示條件分支：alt/else 結構
- 標註關鍵操作：READ、WRITE、XCTL、RETURN
- 包含錯誤處理路徑
- 使用 mermaid sequenceDiagram 語法

### 輸入輸出分析
- **畫面欄位**：從 BMS Map copybook 提取
- **檔案欄位**：從檔案 copybook 提取  
- **COMMAREA 結構**：程式間傳遞的資料
- **工作變數**：WS- 開頭的內部處理變數
- **系統變數**：EIBCALEN、EIBAID、EIBTRNID 等
- **檔案記錄**：檔案存取的完整記錄結構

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
- **檔案命名**：`{序號 依照目前最大序號遞增}-{功能代號}-{類型}-function-spec.md`
  - 線上交易：`01-CC00-online-function-spec.md`、`02-CC00-online-function-spec.md`
  - 批次作業：`03-CBACT01P-batch-function-spec.md`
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
- `#` 文件標題
- `####` 功能基本資訊（功能編號、名稱、程式、交易代碼）
- `---` 分隔線
- `#####` 主要章節（1. 背景與目的、2. 功能需求等）
- `**粗體**` 子章節標題

### 文件結尾
```markdown
---

**文件產生日期**: YYYY-MM-DD  
**最後更新日期**: YYYY-MM-DD  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單（如 COSGN00C.cbl, COSGN00.cpy 等）
```

## 品質檢查清單
- [ ] 所有資訊可追溯至輸入資料
- [ ] 不確定項目標註 `[待確認]`
- [ ] 循序圖完整反映程式邏輯流程
- [ ] 輸入/輸出欄位對應到實際 Copybook
- [ ] 錯誤處理涵蓋所有異常情況
- [ ] 系統相依性清單完整無遺漏
- [ ] 表格格式統一，欄位完整
- [ ] 程式碼位置標註具體（段落名稱或關鍵字）

## 特殊處理指引

### 線上交易程式
- 重點分析 CICS 命令：RECEIVE、SEND、READ、WRITE、XCTL、RETURN
- 畫面流程：首次進入 → 使用者輸入 → 處理 → 回應/轉向
- 按鍵處理：ENTER、PF 鍵、清除鍵等不同處理路徑

### 批次作業程式  
- 重點分析檔案處理：OPEN、READ、WRITE、CLOSE
- 處理流程：初始化 → 主處理迴圈 → 結束處理
- 錯誤處理：檔案狀態、記錄計數、異常終止

### COMMAREA 分析
- 識別程式間傳遞的資料結構
- 分析資料傳遞方向和用途
- 對應到相關的 copybook 定義

### 檔案操作分析
- READ：查詢、驗證、取得資料
- WRITE：新增記錄
- REWRITE：更新記錄  
- DELETE：刪除記錄
- 分析檔案存取模式：隨機、順序、動態

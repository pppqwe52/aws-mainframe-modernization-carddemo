# 步驟二、SA/SD 規格書生成

## 任務目標
根據步驟一產出的程式清單，生成結構化分析/結構化設計 (SA/SD) 規格書。

---

## 輸入資料（必須完全依據以下內容，不得推測或延伸）
- 程式模組清單 (`01-program-inventory.md`)
- 資料庫 Schema (`02-database-schema.md`)
- 整合介面清單 (`03-integration-interfaces.md`)
- 系統指引 (`0_system_prompt.md`)

**重要提醒**：
- 僅從輸入資料中提取資訊
- 若輸入資料中無明確說明，必須標註 `[待確認]`
- 不得根據命名或經驗推測功能
- 不得添加輸入資料中未提及的業務規則

---

## 輸出要求

### 針對每個程式產出功能規格，包含以下項目：

#### 1. 背景與目的
- **這個功能為何存在**：從程式註解或上下文說明
- **要解決什麼問題**：根據程式存取的檔案與處理邏輯推斷

#### 2. 功能需求
- 列出程式應具備的行為（僅基於程式碼可觀察到的事實）
- 格式：`FR-001: [功能描述]`
- 來源：程式邏輯、CICS 命令、檔案操作

#### 3. 流程與邏輯
- **處理流程**：逐步描述程式執行步驟
- **循序圖**：使用 Mermaid sequence diagram 呈現
- 僅描述程式碼中明確存在的邏輯分支

#### 4. 輸入/輸出
- **輸入資料**：來源（畫面/檔案/資料庫）、欄位、格式
- **輸出資料**：目的地（畫面/檔案/資料庫）、欄位、格式
- 必須對應到 Copybook 或資料庫 Schema

#### 5. 限制條件
- **邊界條件**：從程式碼中的 IF 判斷式提取
- **錯誤處理**：從程式碼中的錯誤處理邏輯提取
- **呼叫的 Dependency**：
  - 被呼叫的程式 (CALL/LINK/XCTL)
  - 使用的 Copybook
  - 存取的檔案/資料表
  - 使用的 BMS Map

---

## Few-Shot 範例

### 範例 1: 功能規格書（線上交易）

#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證
#### 對應程式: COSGN00C
#### 交易代碼: CC00

---

##### 1. 背景與目的

**功能存在原因**：
- 根據程式開頭註解：提供使用者身分驗證機制

**要解決的問題**：
- 確保只有合法使用者可以存取系統
- 區分一般使用者與管理員權限

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | RECEIVE MAP COSGN00 |
| FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | READ FILE('USRSEC') |
| FR-003 | 比對密碼是否正確 | IF SEC-USR-PWD = WS-INPUT-PWD |
| FR-004 | 登入成功後轉至主選單 | XCTL PROGRAM('COMEN01C') |
| FR-005 | 登入失敗顯示錯誤訊息 | SEND MAP COSGN00 |

---

##### 3. 流程與邏輯

**處理步驟**：
1. 接收使用者輸入 (RECEIVE MAP)
2. 讀取 USRSEC 檔案，鍵值 = SEC-USR-ID
3. 判斷檔案讀取結果：
   - NOTFND → 顯示「帳號不存在」
   - NORMAL → 繼續步驟 4
4. 比對密碼：
   - 相符 → 儲存使用者資訊至 COMMAREA，XCTL 至 COMEN01C
   - 不符 → 顯示「密碼錯誤」

**循序圖**：
```mermaid
sequenceDiagram
    participant U as 使用者
    participant P as COSGN00C
    participant F as USRSEC檔案
    participant M as COMEN01C

    U->>P: 輸入帳號密碼
    P->>F: READ (SEC-USR-ID)
    alt 帳號存在
        F-->>P: 回傳使用者記錄
        P->>P: 比對密碼
        alt 密碼正確
            P->>M: XCTL (傳遞使用者資訊)
            M-->>U: 顯示主選單
        else 密碼錯誤
            P-->>U: 顯示錯誤訊息
        end
    else 帳號不存在
        F-->>P: NOTFND
        P-->>U: 顯示錯誤訊息
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| SEC-USR-ID | PIC X(8) | 畫面 COSGN00 | COSGN00.CPY | Y | 使用者帳號 |
| SEC-USR-PWD | PIC X(8) | 畫面 COSGN00 | COSGN00.CPY | Y | 使用者密碼 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| SEC-USR-FNAME | PIC X(20) | COMMAREA | COCOM01Y | 使用者姓名 |
| SEC-USR-TYPE | PIC X(1) | COMMAREA | COCOM01Y | 使用者類型 (U/A) |
| WS-MESSAGE | PIC X(50) | 畫面 COSGN00 | COSGN00.CPY | 錯誤訊息 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | SEC-USR-ID 長度必須為 8 | 根據 Copybook CSUSR01Y 定義 |
| BC-002 | SEC-USR-PWD 長度必須為 8 | 根據 Copybook CSUSR01Y 定義 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳號不存在 | Invalid User ID | 顯示訊息，停留登入畫面 | HANDLE CONDITION NOTFND |
| 密碼錯誤 | Invalid Password | 顯示訊息，停留登入畫面 | IF SEC-USR-PWD NOT = WS-INPUT-PWD |
| 檔案讀取錯誤 | System Error | 顯示系統錯誤 | HANDLE CONDITION ERROR |

**呼叫的 Dependency**：
| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義 |
| Copybook | CSUSR01Y.CPY | 使用者記錄結構 |
| Copybook | COCOM01Y.CPY | COMMAREA 結構 |
| 檔案 | USRSEC | 使用者安全檔 (READ) |
| 程式 | COMEN01C | 主選單程式 (XCTL) |
| BMS Map | COSGN00 | 登入畫面 |

---

### 範例 2: 功能規格書（批次處理）

#### 功能編號: F-101
#### 功能名稱: 每日交易過帳處理
#### 對應程式: CBTRN02C
#### Job 名稱: POSTTRAN

---

##### 1. 背景與目的

**功能存在原因**：
- 根據 JCL 註解：處理每日交易檔，更新帳戶餘額

**要解決的問題**：
- 將外部系統傳入的交易明細過帳至帳戶
- 維護交易歷史記錄

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-101 | 讀取每日交易檔 | SELECT DALYTRAN |
| FR-102 | 驗證交易金額與帳戶額度 | IF TRAN-AMT > AVAILABLE-CREDIT |
| FR-103 | 更新帳戶餘額 | REWRITE ACCT-RECORD |
| FR-104 | 新增交易記錄至主檔 | WRITE TRAN-RECORD |
| FR-105 | 產生處理統計報表 | WRITE SYSOUT |

---

##### 3. 流程與邏輯

**處理步驟**：
1. 開啟檔案：DALYTRAN (輸入), ACCTDAT (I-O), TRANSACT (OUTPUT)
2. 讀取 DALYTRAN 記錄
3. 判斷交易類型 (TRAN-TYPE-CD)：
   - '01' (消費) → 增加帳戶餘額
   - '02' (還款) → 減少帳戶餘額
4. 讀取對應帳戶記錄 (ACCTDAT)
5. 驗證信用額度 (若為消費交易)
6. 更新帳戶餘額與本期交易金額
7. 寫回帳戶記錄
8. 新增交易記錄至 TRANSACT
9. 累計處理筆數
10. 重複步驟 2-9 直到檔案結束
11. 輸出處理統計

**循序圖**：
```mermaid
sequenceDiagram
    participant J as Job Scheduler
    participant P as CBTRN02C
    participant D as DALYTRAN
    participant A as ACCTDAT
    participant T as TRANSACT

    J->>P: 啟動批次作業
    P->>P: 開啟檔案
    loop 處理每筆交易
        P->>D: READ 交易記錄
        D-->>P: 交易資料
        P->>A: READ 帳戶記錄
        A-->>P: 帳戶資料
        P->>P: 驗證額度與更新餘額
        P->>A: REWRITE 帳戶記錄
        P->>T: WRITE 交易記錄
    end
    P->>P: 產生統計報表
    P-->>J: Return Code
```

---

##### 4. 輸入/輸出

**輸入檔案**：
| 檔案名稱 | DD Name | 記錄格式 | Copybook | 說明 |
|---------|---------|---------|----------|------|
| DALYTRAN.PS | DALYTRAN | FB, LRECL=350 | CVTRA06Y | 每日交易明細 |
| ACCTDAT | ACCTFILE | KSDS | CVACT01Y | 帳戶主檔 (更新) |

**輸出檔案**：
| 檔案名稱 | DD Name | 記錄格式 | Copybook | 說明 |
|---------|---------|---------|----------|------|
| TRANSACT.VSAM | TRANFILE | KSDS | CVTRA05Y | 交易主檔 (新增) |
| ACCTDAT | ACCTFILE | KSDS | CVACT01Y | 帳戶主檔 (更新) |
| SYSOUT | SYSOUT | FB, LRECL=132 | - | 處理報表 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-101 | TRAN-AMT > 0 | IF TRAN-AMT NOT > 0 |
| BC-102 | 消費不得超過可用額度 | IF TRAN-AMT > (CREDIT-LIMIT - CURR-BAL) |
| BC-103 | 還款不得超過目前餘額 | IF TRAN-AMT > CURR-BAL |

**錯誤處理**：
| 錯誤情況 | 處理方式 | Return Code | 程式碼位置 |
|---------|---------|-------------|-----------|
| 帳戶不存在 | 寫入錯誤檔，繼續處理 | 4 | FILE STATUS = '23' |
| 超過信用額度 | 寫入錯誤檔，繼續處理 | 4 | IF TRAN-AMT > AVAILABLE |
| 檔案 I/O 錯誤 | 中止處理 | 8 | FILE STATUS NOT = '00' |

**呼叫的 Dependency**：
| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | CVTRA06Y.CPY | 交易輸入記錄 |
| Copybook | CVACT01Y.CPY | 帳戶記錄 |
| Copybook | CVTRA05Y.CPY | 交易主檔記錄 |
| 檔案 | DALYTRAN.PS | 每日交易檔 (INPUT) |
| 檔案 | ACCTDAT | 帳戶主檔 (I-O) |
| 檔案 | TRANSACT.VSAM | 交易主檔 (OUTPUT) |

---

## 分析指引

### 資訊提取原則（嚴格遵守）

**優先順序**：
1. 程式碼中的明確邏輯（IF、PERFORM、READ、WRITE 等語句）
2. 程式註解（開頭說明、段落註解）
3. Copybook 定義（欄位結構、資料型態）
4. JCL 定義（檔案配置、執行順序）

**禁止事項**：
- ❌ 不得根據程式名稱推測功能
- ❌ 不得根據欄位名稱推測業務邏輯
- ❌ 不得添加程式碼中不存在的驗證規則
- ❌ 不得假設錯誤處理方式
- ❌ 不得推測外部系統行為

**必須標註 `[待確認]` 的情況**：
- 程式註解不足或缺失
- 無法從程式碼確認的業務規則
- 不明確的錯誤處理邏輯
- 推測性的功能說明

---

### 程式碼掃描規則

#### 1. 功能需求提取
從以下程式碼元素提取：
- `EXEC CICS RECEIVE MAP` → 接收畫面輸入
- `EXEC CICS SEND MAP` → 顯示畫面輸出
- `EXEC CICS READ FILE` → 讀取檔案
- `EXEC CICS WRITE FILE` → 寫入檔案
- `EXEC CICS REWRITE FILE` → 更新檔案
- `EXEC CICS DELETE FILE` → 刪除記錄
- `EXEC CICS LINK/XCTL` → 呼叫其他程式
- `CALL 'program-name'` → 呼叫子程式

#### 2. 處理邏輯提取
從以下程式碼結構提取：
- `IF ... THEN ... ELSE` → 條件分支
- `EVALUATE ... WHEN` → 多重選擇
- `PERFORM ... UNTIL` → 迴圈處理
- `READ ... AT END` → 檔案讀取迴圈

#### 3. 錯誤處理提取
從以下程式碼提取：
- `HANDLE CONDITION` → CICS 錯誤處理
- `FILE STATUS` → 檔案狀態檢查
- `SQLCODE` → DB2 錯誤碼
- `IF ... ERROR` → 錯誤判斷邏輯

#### 4. Dependency 識別
- Copybook: `COPY copybook-name`
- 檔案: `FILE('filename')` 或 `SELECT ... ASSIGN TO`
- 程式: `LINK PROGRAM('name')` 或 `XCTL PROGRAM('name')`
- BMS Map: `MAP('mapname') MAPSET('mapset')`

---

### 循序圖繪製規則

**必須包含的元素**：
- 參與者 (Actor/Program/File)
- 訊息流向 (箭頭)
- 條件分支 (alt/opt)
- 迴圈 (loop)

**範例結構**：
```mermaid
sequenceDiagram
    participant A as 參與者A
    participant B as 參與者B
    
    A->>B: 動作1
    alt 條件成立
        B-->>A: 回應1
    else 條件不成立
        B-->>A: 回應2
    end
```

---

## 輸出格式要求

1. **語言**: 繁體中文 (欄位名稱、程式名稱保留英文)
2. **表格格式**: Markdown 表格
3. **圖表格式**: Mermaid 語法
4. **檔案命名**: 
   - 線上交易功能規格: `01-{功能代號}-online-function-spec.md`
   - 批次處理功能規格: `02-{功能代號}-batch-function-spec.md`
5. 輸出至 /2_sa_sd/
---
## 品質檢查清單

完成規格書後，請確認：
- [ ] 所有資訊可追溯至輸入資料（程式碼/Copybook/JCL）
- [ ] 無推測性描述，不確定項目已標註 `[待確認]`
- [ ] 循序圖正確反映程式邏輯
- [ ] 輸入/輸出對應到具體的 Copybook 欄位
- [ ] 錯誤處理來自程式碼中的明確邏輯
- [ ] Dependency 清單完整（Copybook/檔案/程式/Map）
- [ ] 未添加程式碼中不存在的業務規則

---

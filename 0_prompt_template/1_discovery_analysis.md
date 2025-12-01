# 步驟一、主機程式探索及分析

## 任務目標
從 CardDemo 主機應用程式的原始碼中，產出程式清單。

---
## 第一階段：程式模組清單與相依關係

### 輸出要求
請分析以下內容並產出：

1. **線上交易程式清單**
   - 掃描所有 CICS 程式 (檔名格式: CO*.CBL)
   - 識別交易代碼 (從 CICS 資源定義或程式註解)
   - 列出每個程式的功能說明
   - 追蹤程式間的呼叫關係 (CALL, LINK, XCTL)
   - 識別使用的 BMS Map (SEND MAP, RECEIVE MAP)
   - 識別使用的 Copybook (COPY 語句)
   - 識別存取的檔案 (READ, WRITE, REWRITE, DELETE)

2. **批次程式清單**
   - 掃描所有批次程式 (檔名格式: CB*.CBL)
   - 從 JCL 中識別 Job 名稱與執行順序
   - 列出輸入/輸出檔案 (從 SELECT 語句)
   - 追蹤程式呼叫關係

3. **程式相依關係圖**
   - 以 Mermaid 格式繪製程式呼叫流程
   - 標示資料流向

### Few-Shot 範例

#### 範例 1: 線上交易程式清單

| 交易代碼 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 存取的檔案/資料表 | 備註 |
|---------|---------|---------|-----------|----------------|-----------------|------|
| CC00 | COSGN00C | 使用者登入驗證 | - | COSGN00, CSUSR01Y, CSDAT01Y | USRSEC | 驗證使用者帳號密碼 |
| CM00 | COMEN01C | 主選單畫面 | - | COMEN01, CSDAT01Y | - | 根據使用者權限顯示選單 |

#### 範例 2: 批次程式清單

| Job 名稱 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 輸入檔案 | 輸出檔案 | 執行頻率 |
|---------|---------|---------|-----------|----------------|---------|---------|---------|
| POSTTRAN | CBTRN02C | 每日交易過帳處理 | - | CVTRA05Y, CVTRA06Y, CVACT01Y | DALYTRAN.PS | TRANSACT.VSAM, ACCTDAT | Daily |
| INTCALC | CBACT04C | 利息計算與入帳 | - | CVACT01Y, CVTRA05Y | ACCTDAT, TRANSACT.VSAM | ACCTDAT, TRANSACT.VSAM | Monthly |
| TRANREPT | CBTRN03C | 交易報表產生 | - | CVTRA05Y | TRANSACT.VSAM | TRANREPT.OUT | On-demand |

#### 範例 3: 程式相依關係圖

```mermaid
graph TD
    A[COSGN00C] --> B[COMEN01C]
    B --> C[COACTVWC]
    B --> D[COACTUPC]
    B --> E[COCRDLIC]
    
    C --> F[(ACCTDAT)]
    D --> F
    E --> G[(CARDDAT)]
    E --> H[(CARDXREF)]
    
    A --> I[(USRSEC)]
    
    J[CBTRN02C] --> K[(DALYTRAN.PS)]
    J --> L[(TRANSACT.VSAM)]
    J --> F
```

**程式說明**:
- COSGN00C: 使用者登入
- COMEN01C: 主選單
- COACTVWC: 帳戶查詢
- COACTUPC: 帳戶更新
- COCRDLIC: 信用卡清單
- CBTRN02C: 交易過帳

---

## 第二階段：資料庫 Schema

### 輸出要求
請分析以下內容並產出：

1. **VSAM 檔案結構**
   - 從 JCL 的 IDCAMS 定義中識別檔案類型 (KSDS/ESDS/RRDS)
   - 從 Copybook 中解析主鍵欄位
   - 計算記錄長度
   - 識別 AIX (Alternate Index)

2. **欄位定義**
   - 解析 Copybook 中的資料結構
   - 識別資料型態 (COMP, COMP-3, PIC X, PIC 9)
   - 處理 REDEFINES, OCCURS 等複雜結構
   - 標註欄位說明 (從註解)

3. **DB2 資料表** (如適用)
   - 從 CREATE TABLE DDL 或程式中的 SQL 語句識別
   - 列出主鍵、外鍵、索引

4. **IMS 資料庫** (如適用)
   - 從 DBD/PSB 定義識別 Segment 結構
   - 繪製階層關係

### Few-Shot 範例

#### 範例 1: VSAM 檔案結構

| 檔案名稱 | 類型 | 主鍵 | 記錄長度 | Copybook | AIX | 說明 |
|---------|------|------|---------|----------|-----|------|
| ACCTDAT | KSDS | ACCT-ID (1-11) | 300 | CVACT01Y | - | 帳戶主檔 |
| CARDDAT | KSDS | CARD-NUM (1-16) | 150 | CVACT02Y | - | 信用卡主檔 |
| CUSTDAT | KSDS | CUST-ID (1-9) | 500 | CVCUS01Y | - | 客戶主檔 |
| CARDXREF | KSDS | XREF-CARD-NUM (1-16) | 50 | CVACT03Y | - | 卡片交叉參照檔 |
| TRANSACT | KSDS | TRAN-ID (1-16) | 350 | CVTRA05Y | TRANIX (TRAN-CARD-NUM) | 交易主檔，有 AIX 依卡號查詢 |
| USRSEC | KSDS | SEC-USR-ID (1-8) | 80 | CSUSR01Y | - | 使用者安全檔 |

#### 範例 2: VSAM 檔案欄位定義 (ACCTDAT - 帳戶主檔)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域 |
|---------|---------|------|------|------|------|
| ACCT-ID | PIC 9(11) | 11 | 1-11 | 帳戶編號 (主鍵) | 11位數字 |
| ACCT-ACTIVE-STATUS | PIC X(1) | 1 | 12 | 帳戶狀態 | Y=啟用, N=停用 |
| ACCT-CURR-BAL | PIC S9(10)V99 COMP-3 | 6 | 13-18 | 目前餘額 | 帶正負號金額 |
| ACCT-CREDIT-LIMIT | PIC S9(10)V99 COMP-3 | 6 | 19-24 | 信用額度 | 正數金額 |
| ACCT-CASH-CREDIT-LIMIT | PIC S9(10)V99 COMP-3 | 6 | 25-30 | 預借現金額度 | 正數金額 |
| ACCT-OPEN-DATE | PIC X(10) | 10 | 31-40 | 開戶日期 | YYYY-MM-DD |
| ACCT-EXPIRATION-DATE | PIC X(10) | 10 | 41-50 | 到期日期 | YYYY-MM-DD |
| ACCT-REISSUE-DATE | PIC X(10) | 10 | 51-60 | 換卡日期 | YYYY-MM-DD |
| ACCT-CURR-CYC-CREDIT | PIC S9(10)V99 COMP-3 | 6 | 61-66 | 本期入帳金額 | 帶正負號金額 |
| ACCT-CURR-CYC-DEBIT | PIC S9(10)V99 COMP-3 | 6 | 67-72 | 本期支出金額 | 帶正負號金額 |
| ACCT-GROUP-ID | PIC X(10) | 10 | 73-82 | 帳戶群組代碼 | - |

#### 範例 3: DB2 資料表結構 (選配模組)

| 資料表名稱 | 說明 | 主鍵 | 索引 | 外鍵 |
|-----------|------|------|------|------|
| TRANTYPE | 交易類型主檔 | TRAN-TYPE-CD | - | - |
| CCARD_AUTHPEND_TBL | 待授權交易記錄 | AUTH-ID | IDX_AUTH_CARD (CARD-NUM) | - |

#### 範例 4: DB2 資料表欄位定義 (TRANTYPE - 交易類型主檔)

| 欄位名稱 | 資料型態 | 長度 | NULL | 說明 | 預設值 |
|---------|---------|------|------|------|--------|
| TRAN_TYPE_CD | CHAR(2) | 2 | NOT NULL | 交易類型代碼 (主鍵) | - |
| TRAN_TYPE_DESC | VARCHAR(50) | 50 | NOT NULL | 交易類型說明 | - |
| TRAN_CAT_CD | CHAR(2) | 2 | NOT NULL | 所屬交易分類代碼 | - |

#### 範例 5: IMS 資料庫結構 (選配模組)

| DBD 名稱 | Segment 名稱 | 層級 | 父 Segment | 主鍵 | 說明 |
|---------|-------------|------|-----------|------|------|
| CARDEMO | CUSTOMER | 1 | Root | CUST-ID | 客戶基本資料 |
| CARDEMO | ACCOUNT | 2 | CUSTOMER | ACCT-ID | 客戶帳戶資料 |
| CARDEMO | AUTHREQ | 3 | ACCOUNT | AUTH-ID | 授權請求記錄 |

---

## 第三階段：整合介面清單

### 輸出要求
請分析以下內容並產出：

1. **檔案介面**
   - 從 JCL 識別外部輸入/輸出檔案
   - 從程式註解或檔名推斷來源/目標系統
   - 從 JCL 的 LRECL 識別記錄長度
   - 從程式碼推斷處理頻率

2. **MQ 介面** (如適用)
   - 識別 MQOPEN, MQGET, MQPUT 呼叫
   - 從程式中提取 Queue 名稱
   - 識別訊息格式與 Copybook

3. **資料庫介面**
   - 列出所有 DB2 存取 (EXEC SQL)
   - 列出所有 IMS DL/I 呼叫 (CALL 'CBLTDLI')
   - 分類存取類型 (查詢/新增/修改/刪除)

### Few-Shot 範例

#### 範例 1: 檔案介面

| 介面名稱 | 類型 | 來源系統 | 目標系統 | 檔案格式 | 記錄長度 | Copybook | 頻率 | 說明 |
|---------|------|---------|---------|---------|---------|----------|------|------|
| 每日交易檔 | Input | 交易處理系統 | CardDemo | FB | 350 | CVTRA06Y | Daily | 每日交易明細，需過帳處理 |
| 對帳單報表 | Output | CardDemo | 客戶服務系統 | VB | Variable | - | Monthly | 月結對帳單，供列印寄送 |
| 帳戶主檔備份 | Output | CardDemo | 備份系統 | FB | 300 | CVACT01Y | Daily | 每日帳戶主檔備份 |
| 交易報表 | Output | CardDemo | 管理資訊系統 | FB | 132 | - | On-demand | 依需求產生的交易分析報表 |

#### 範例 2: MQ 介面 (選配模組)

| Queue 名稱 | 方向 | 訊息格式 | Copybook | 說明 | 觸發程式 | 處理模式 |
|-----------|------|---------|----------|------|---------|---------|
| AUTH.REQUEST.Q | Input | Fixed | CPAUREQ | 信用卡授權請求 | COPAUA0C | Triggered |
| AUTH.RESPONSE.Q | Output | Fixed | CPAURSP | 信用卡授權回應 | COPAUA0C | Request-Reply |
| SYSDATE.REQUEST.Q | Input | Fixed | - | 系統日期查詢請求 | CODATE01 | Request-Reply |
| SYSDATE.RESPONSE.Q | Output | Fixed | - | 系統日期查詢回應 | CODATE01 | Request-Reply |
| ACCT.INQUIRY.REQUEST.Q | Input | Fixed | - | 帳戶資訊查詢請求 | COACCT01 | Request-Reply |
| ACCT.INQUIRY.RESPONSE.Q | Output | Fixed | CVACT01Y | 帳戶資訊查詢回應 | COACCT01 | Request-Reply |

#### 範例 3: 資料庫介面

| 介面類型 | 資料庫 | 存取方式 | 使用程式 | 存取物件 | 操作類型 | 說明 |
|---------|-------|---------|---------|---------|---------|------|
| SQL | DB2 | Embedded SQL | COTRTUPC | TRANTYPE | INSERT, UPDATE | 新增/修改交易類型 |
| SQL | DB2 | Embedded SQL | COTRTLIC | TRANTYPE | SELECT, DELETE | 查詢/刪除交易類型，使用 Cursor |
| SQL | DB2 | Embedded SQL | COPAUS1C | CCARD_AUTHPEND_TBL | INSERT | 記錄授權交易 |
| SQL | DB2 | Dynamic SQL | DSNTIAUL | TRANTYPE, TRANCATG | SELECT | 批次擷取交易類型資料 |
| DL/I | IMS DB | Call CBLTDLI | COPAUS0C | CUSTOMER, ACCOUNT | GU, GN | 查詢客戶與帳戶資料 |
| DL/I | IMS DB | Call CBLTDLI | COPAUS1C | AUTHREQ | ISRT | 新增授權請求記錄 |
| DL/I | IMS DB | Call CBLTDLI | COPAUA0C | AUTHREQ | GU, REPL | 查詢與更新授權請求 |

---

## 分析指引

### 程式碼掃描規則
1. **CICS 程式識別**
   - 檔名模式: `CO*.CBL`
   - 交易代碼來源: CICS 資源定義 (CSD) 或程式開頭註解
   - 程式呼叫: `EXEC CICS LINK PROGRAM`, `EXEC CICS XCTL PROGRAM`

2. **批次程式識別**
   - 檔名模式: `CB*.CBL`
   - Job 定義: 從 JCL 的 `//JOBNAME JOB` 識別
   - 程式呼叫: `CALL 'PROGRAM-NAME'`

3. **檔案存取識別**
   - VSAM: `EXEC CICS READ/WRITE/REWRITE/DELETE FILE`
   - 批次檔案: `SELECT ... ASSIGN TO ...`
   - DB2: `EXEC SQL SELECT/INSERT/UPDATE/DELETE`
   - IMS: `CALL 'CBLTDLI' USING ...`

4. **Copybook 識別**
   - 語法: `COPY copybook-name.`
   - 位置: WORKING-STORAGE SECTION 或 LINKAGE SECTION

### 資料型態對照表
| COBOL 型態 | 說明 | 範例 |
|-----------|------|------|
| PIC X(n) | 文字 | PIC X(10) = 10 個字元 |
| PIC 9(n) | 數字 (顯示格式) | PIC 9(5) = 5 位數字 |
| PIC S9(n)V99 COMP-3 | 帶正負號的 Packed Decimal | 金額欄位常用 |
| PIC S9(n) COMP | 帶正負號的 Binary | 計數器常用 |
| PIC 9(n) COMP | 無正負號的 Binary | 索引常用 |

### 不確定項目標註
- 若程式註解不足，功能說明標註 `[推斷]`
- 若無法確認來源/目標系統，標註 `[待確認]`
- 若檔案格式不明確，標註 `[需驗證]`

### 選配模組識別
- DB2: 程式中有 `EXEC SQL` 語句
- IMS: 程式中有 `CALL 'CBLTDLI'` 語句
- MQ: 程式中有 `MQOPEN`, `MQGET`, `MQPUT` 呼叫

---

## 輸出格式要求

1. **語言**: 繁體中文 (欄位名稱、程式名稱保留英文)
2. **表格格式**: Markdown 表格，對齊方式如範例
3. **圖表格式**: 使用 Mermaid 語法
4. **檔案命名**: 
   - 程式模組清單: `01-program-inventory.md`
   - 資料庫 Schema: `02-database-schema.md`
   - 整合介面清單: `03-integration-interfaces.md`

---

## 執行步驟

### Step 1: 程式模組清單分析
```
請掃描 CardDemo 專案中的所有 COBOL 程式，產出：
1. 線上交易程式清單 (CO*.CBL)
2. 批次程式清單 (CB*.CBL)
3. 程式相依關係圖

輸出格式請參考 Few-Shot 範例，並產生至 /1_discovery_analysis
```

### Step 2: 資料庫 Schema 分析
```
請分析 CardDemo 專案中的資料結構，產出：
1. VSAM 檔案結構清單
2. 主要 VSAM 檔案的欄位定義 (至少包含: ACCTDAT, CARDDAT, CUSTDAT, TRANSACT)
3. DB2 資料表結構 (如有)
4. IMS 資料庫結構 (如有)

輸出格式請參考 Few-Shot 範例，並產生至 /1_discovery_analysis
```

### Step 3: 整合介面清單分析
```
請分析 CardDemo 專案中的整合介面，產出：
1. 檔案介面清單 (輸入/輸出檔案)
2. MQ 介面清單 (如有)
3. 資料庫介面清單 (DB2, IMS)

輸出格式請參考 Few-Shot 範例，並產生至 /1_discovery_analysis
```

---

## 品質檢查清單

完成分析後，請確認：
- [ ] 所有程式都已列入清單
- [ ] 程式功能說明清楚明確
- [ ] 程式間的呼叫關係正確
- [ ] 檔案存取關係完整
- [ ] 資料型態正確對照
- [ ] 主鍵欄位正確識別
- [ ] 整合介面方向正確 (Input/Output)
- [ ] 選配模組已標註
- [ ] 不確定項目已標註待確認

---
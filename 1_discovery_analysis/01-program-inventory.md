# 第一階段:程式模組清單與相依關係

## 1. 線上交易程式清單

| 交易代碼 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 存取的檔案/資料表 | 備註 |
|---------|---------|---------|-----------|----------------|-----------------|------|
| CC00 | COSGN00C | 使用者登入驗證 | COMEN01C | COSGN00, CSUSR01Y, CSDAT01Y | USRSEC | 驗證使用者帳號密碼,根據使用者類型轉向主選單或管理選單 |
| CM00 | COMEN01C | 主選單畫面 | - | COMEN01, COMEN02Y, CSDAT01Y | - | 根據使用者權限顯示選單選項 |
| CA00 | COADM01C | 管理者選單 | - | COADM01, COADM02Y, CSDAT01Y | - | 管理者功能選單,包含使用者管理與交易類型管理 |
| CAVW | COACTVWC | 帳戶查詢 | - | COACTVW, CVACT01Y, CSDAT01Y | ACCTDAT | 查詢並顯示帳戶詳細資訊 |
| CAUP | COACTUPC | 帳戶更新 | - | COACTUP, CVACT01Y, CSDAT01Y | ACCTDAT | 更新帳戶資訊(信用額度、狀態等) |
| CCLI | COCRDLIC | 信用卡清單 | - | COCRDLI, CVACT02Y, CVACT03Y, CSDAT01Y | CARDDAT, CCXREF | 顯示信用卡清單,支援分頁瀏覽 |
| CCDL | COCRDSLC | 信用卡查詢 | - | COCRDSL, CVACT02Y, CVACT03Y, CSDAT01Y | CARDDAT, CCXREF, ACCTDAT | 依卡號或帳號查詢信用卡資訊 |
| CCUP | COCRDUPC | 信用卡更新 | - | COCRDUP, CVACT02Y, CSDAT01Y | CARDDAT | 更新信用卡資訊(狀態、到期日等) |
| CT00 | COTRN00C | 交易清單 | - | COTRN00, CVTRA05Y, CSDAT01Y | TRANSACT | 顯示交易記錄清單,支援分頁與篩選 |
| CT01 | COTRN01C | 交易查詢 | - | COTRN01, CVTRA05Y, CSDAT01Y | TRANSACT | 查詢單筆交易詳細資訊 |
| CT02 | COTRN02C | 交易新增 | CSUTLDTC | COTRN02, CVTRA05Y, CVTRA07Y, CSDAT01Y | TRANSACT, CARDDAT, ACCTDAT | 新增交易記錄,呼叫 CSUTLDTC 進行日期轉換 |
| CR00 | CORPT00C | 交易報表 | - | CORPT00, CSDAT01Y | - | 提交批次報表作業(TRANREPT) |
| CB00 | COBIL00C | 帳單付款 | CBACT01C, CBACT02C, CBACT03C | COBIL00, CVACT01Y, CSDAT01Y | ACCTDAT, TRANSACT | 處理帳單付款,呼叫多個批次程式進行計算 |
| CU00 | COUSR00C | 使用者清單 | - | COUSR00, CSUSR01Y, CSDAT01Y | USRSEC | 顯示使用者清單,支援分頁瀏覽 |
| CU01 | COUSR01C | 新增使用者 | - | COUSR01, CSUSR01Y, CSDAT01Y | USRSEC | 新增使用者帳號 |
| CU02 | COUSR02C | 更新使用者 | - | COUSR02, CSUSR01Y, CSDAT01Y | USRSEC | 更新使用者資訊 |
| CU03 | COUSR03C | 刪除使用者 | - | COUSR03, CSUSR01Y, CSDAT01Y | USRSEC | 刪除使用者帳號 |

### 選配模組 - DB2 交易類型管理

| 交易代碼 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 存取的檔案/資料表 | 備註 |
|---------|---------|---------|-----------|----------------|-----------------|------|
| CTTU | COTRTUPC | 交易類型新增/修改 | - | COTRTUP, CSDB2RPY, CSDAT01Y | TRANTYPE (DB2) | 使用 EXEC SQL INSERT/UPDATE 維護交易類型 |
| CTLI | COTRTLIC | 交易類型清單/刪除 | - | COTRTLI, CSDB2RPY, CSDAT01Y | TRANTYPE (DB2) | 使用 CURSOR 查詢,支援 DELETE 操作 |

### 選配模組 - MQ 整合

| 交易代碼 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 存取的檔案/資料表 | 備註 |
|---------|---------|---------|-----------|----------------|-----------------|------|
| CDRD | CODATE01 | 系統日期查詢(MQ) | - | - | - | 透過 MQ 查詢系統日期,展示 Request-Reply 模式 |
| CDRA | COACCT01 | 帳戶查詢(MQ) | - | CVACT01Y | ACCTDAT | 透過 MQ 查詢帳戶資訊,展示 Request-Reply 模式 |

### 選配模組 - IMS-DB2-MQ 授權管理

| 交易代碼 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 存取的檔案/資料表 | 備註 |
|---------|---------|---------|-----------|----------------|-----------------|------|
| CPVS | COPAUS0C | 待授權交易摘要 | - | COPAU00, CIPAUSMY | IMS DB (CUSTOMER, ACCOUNT) | 讀取 IMS 資料庫顯示待授權交易 |
| CPVD | COPAUS1C | 待授權交易明細 | - | COPAU01, CIPAUDTY | IMS DB, AUTHFRDS (DB2) | 更新 IMS 並新增記錄至 DB2 |
| CP00 | COPAUA0C | 授權請求處理 | - | CCPAURQY, CCPAURLY | IMS DB, MQ | MQ 觸發程式,處理授權請求與回應 |

---

## 2. 批次程式清單

| Job 名稱 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 輸入檔案 | 輸出檔案 | 執行頻率 |
|---------|---------|---------|-----------|----------------|---------|---------|---------|
| DUSRSECJ | IEBGENER | 初始載入使用者安全檔 | - | - | USRSEC.PS | USRSEC.VSAM | 初始化 |
| ACCTFILE | IDCAMS | 重建帳戶主檔 | - | CVACT01Y | ACCTDATA.PS | ACCTDATA.VSAM | Daily |
| CARDFILE | IDCAMS | 重建信用卡主檔 | - | CVACT02Y | CARDDATA.PS | CARDDATA.VSAM | Daily |
| CUSTFILE | IDCAMS | 重建客戶主檔 | - | CVCUS01Y | CUSTDATA.PS | CUSTDATA.VSAM | Daily |
| XREFFILE | IDCAMS | 重建卡片交叉參照檔 | - | CVACT03Y | CARDXREF.PS | CARDXREF.VSAM | Daily |
| TRANFILE | IDCAMS | 載入交易主檔 | - | CVTRA05Y | DALYTRAN.PS.INIT | TRANSACT.VSAM | 初始化 |
| DISCGRP | IDCAMS | 載入揭露群組檔 | - | CVTRA02Y | DISCGRP.PS | DISCGRP.VSAM | 初始化 |
| TCATBALF | IDCAMS | 載入交易分類餘額檔 | - | CVTRA01Y | TCATBALF.PS | TCATBALF.VSAM | Daily |
| TRANCATG | IDCAMS | 載入交易分類類型檔 | - | CVTRA04Y | TRANCATG.PS | TRANCATG.VSAM | Daily |
| TRANTYPE | IDCAMS | 載入交易類型檔 | - | CVTRA03Y | TRANTYPE.PS | TRANTYPE.VSAM | Daily |
| POSTTRAN | CBTRN02C | 每日交易過帳處理 | CBTRN01C | CVTRA05Y, CVTRA06Y, CVACT01Y | DALYTRAN.PS | TRANSACT.VSAM, ACCTDAT | Daily |
| INTCALC | CBACT04C | 利息計算與入帳 | - | CVACT01Y, CVTRA05Y | ACCTDAT, TRANSACT.VSAM | ACCTDAT, TRANSACT.VSAM | Monthly |
| TRANBKP | IDCAMS | 備份交易主檔 | - | CVTRA05Y | TRANSACT.VSAM | TRANSACT.BACKUP | Daily |
| COMBTRAN | SORT | 合併交易檔案 | - | - | TRANSACT.VSAM, DALYTRAN.PS | TRANSACT.COMBINED | Daily |
| CREASTMT | CBSTM03A | 產生交易對帳單 | CBSTM03B | CVTRA05Y, CVACT01Y, COSTM01 | TRANSACT.VSAM, ACCTDAT | STATEMENT.OUT | Monthly |
| TRANREPT | CBTRN03C | 交易報表產生 | - | CVTRA05Y | TRANSACT.VSAM | TRANREPT.OUT | On-demand |
| TRANIDX | IDCAMS | 定義交易檔 AIX | - | - | - | TRANSACT.AIX | 初始化 |
| CLOSEFIL | IEFBR14 | 關閉 CICS 檔案 | - | - | - | - | 維護時 |
| OPENFIL | IEFBR14 | 開啟 CICS 檔案 | - | - | - | - | 維護後 |
| DEFGDGB | IDCAMS | 定義 GDG Base | - | - | - | - | 初始化 |
| WAITSTEP | COBSWAIT | 等待指定時間 | MVSWAIT (ASM) | - | - | - | 測試用 |
| CBEXPORT | CBEXPORT | 匯出資料 | - | CVEXPORT | ACCTDAT, CARDDAT, CUSTDAT | EXPORT.DATA.PS | On-demand |
| CBIMPORT | CBIMPORT | 匯入資料 | - | CVEXPORT | EXPORT.DATA.PS | ACCTDAT, CARDDAT, CUSTDAT | On-demand |

### 選配模組 - DB2 交易類型管理

| Job 名稱 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 輸入檔案 | 輸出檔案 | 執行頻率 |
|---------|---------|---------|-----------|----------------|---------|---------|---------|
| CREADB21 | DSNTEP4 | 建立 DB2 資料庫與資料表 | - | - | DDL Scripts | - | 初始化 |
| TRANEXTR | DSNTIAUL | 從 DB2 擷取交易類型資料 | - | - | TRANTYPE (DB2) | TRANTYPE.PS, TRANCATG.PS | Daily |
| MNTTRDB2 | COBTUPDT | 維護交易類型資料表 | - | - | Control File | TRANTYPE (DB2) | On-demand |
| DEFGDGD | IDCAMS | 定義 DB2 相關 GDG Base | - | - | - | - | 初始化 |

### 選配模組 - IMS-DB2-MQ 授權管理

| Job 名稱 | 程式名稱 | 功能說明 | 呼叫的程式 | 使用的 Copybook | 輸入檔案 | 輸出檔案 | 執行頻率 |
|---------|---------|---------|-----------|----------------|---------|---------|---------|
| CBPAUP0J | CBPAUP0C | 清除過期授權記錄 | - | CIPAUDTY | IMS DB (AUTHREQ) | - | Daily |
| LOADPADB | PAUDBLOD | 載入授權資料至 DB2 | - | - | IMS DB | AUTHFRDS (DB2) | 初始化 |
| UNLDPADB | PAUDBUNL | 從 DB2 卸載授權資料 | - | - | AUTHFRDS (DB2) | Flat File | On-demand |
| DBPAUTP0 | - | 定義 IMS 資料庫 | - | - | DBD/PSB | - | 初始化 |

---

## 3. 共用程式模組

| 程式名稱 | 類型 | 功能說明 | 被呼叫的交易/程式 | 使用的 Copybook | 備註 |
|---------|------|---------|------------------|----------------|------|
| CBTRN01C | Batch | 每日交易檔過帳處理 | CBTRN02C (POSTTRAN Job) | CVTRA06Y | 驗證並過帳每日交易至交易主檔,更新帳戶餘額 |
| CBACT01C | Batch | 帳戶餘額計算 | COBIL00C | CVACT01Y | 計算帳戶餘額 |
| CBACT02C | Batch | 帳戶利息計算 | COBIL00C | CVACT01Y | 計算利息金額 |
| CBACT03C | Batch | 帳戶費用計算 | COBIL00C | CVACT01Y | 計算各項費用 |
| CBCUS01C | Batch | 客戶資料處理 | - | CVCUS01Y | 客戶資料驗證與處理 |
| CSUTLDTC | Utility | 日期轉換工具 | CORPT00C, COTRN02C | CSUTLDWY, CSUTLDPY | 日期格式轉換與驗證 |
| CBSTM03B | Batch | 對帳單明細產生 | CBSTM03A | CVTRA05Y, COSTM01 | 產生對帳單明細行 |
| MVSWAIT | ASM | 等待控制 | COBSWAIT | - | Assembler 程式,提供等待功能 |
| COBDATFT | ASM | 日期格式轉換 | 多個程式 | - | Assembler 程式,日期格式轉換 |

---

## 4. 程式相依關係圖

### 4.1 線上交易流程

```mermaid
graph TD
    A["CC00: COSGN00C 登入"] --> B{"使用者類型"}
    B -->|"一般使用者"| C["CM00: COMEN01C 主選單"]
    B -->|"管理者"| D["CA00: COADM01C 管理選單"]
    
    C --> E["CAVW: COACTVWC 帳戶查詢"]
    C --> F["CAUP: COACTUPC 帳戶更新"]
    C --> G["CCLI: COCRDLIC 信用卡清單"]
    C --> H["CT00: COTRN00C 交易清單"]
    C --> I["CR00: CORPT00C 交易報表"]
    C --> J["CB00: COBIL00C 帳單付款"]
    
    G --> K["CCDL: COCRDSLC 信用卡查詢"]
    G --> L["CCUP: COCRDUPC 信用卡更新"]
    
    H --> M["CT01: COTRN01C 交易查詢"]
    H --> N["CT02: COTRN02C 交易新增"]
    
    N --> O["CBTRN01C 交易驗證"]
    
    J --> P["CBACT01C 餘額計算"]
    J --> Q["CBACT02C 利息計算"]
    J --> R["CBACT03C 費用計算"]
    
    D --> S["CU00: COUSR00C 使用者清單"]
    S --> T["CU01: COUSR01C 新增使用者"]
    S --> U["CU02: COUSR02C 更新使用者"]
    S --> V["CU03: COUSR03C 刪除使用者"]
    
    D --> W["CTTU: COTRTUPC 交易類型維護"]
    D --> X["CTLI: COTRTLIC 交易類型清單"]
    
    style A fill:#e1f5ff
    style C fill:#fff4e1
    style D fill:#ffe1e1
    style W fill:#e1ffe1
    style X fill:#e1ffe1
```

### 4.2 資料存取關係

```mermaid
graph LR
    A[COSGN00C] --> B[(USRSEC)]
    
    C[COACTVWC] --> D[(ACCTDAT)]
    E[COACTUPC] --> D
    
    F[COCRDLIC] --> G[(CARDDAT)]
    F --> H[(CCXREF)]
    I[COCRDSLC] --> G
    I --> H
    I --> D
    J[COCRDUPC] --> G
    
    K[COTRN00C] --> L[(TRANSACT)]
    M[COTRN01C] --> L
    N[COTRN02C] --> L
    N --> G
    N --> D
    
    O[COBIL00C] --> D
    O --> L
    
    P[COUSR00C] --> B
    Q[COUSR01C] --> B
    R[COUSR02C] --> B
    S[COUSR03C] --> B
    
    T[COTRTUPC] --> U[DB2: TRANTYPE]
    V[COTRTLIC] --> U
    
    W[COPAUS0C] --> X[IMS: CUSTOMER]
    W --> Y[IMS: ACCOUNT]
    Z[COPAUS1C] --> X
    Z --> Y
    Z --> AA[DB2: AUTHFRDS]
    
    style B fill:#ffd700
    style D fill:#ffd700
    style G fill:#ffd700
    style H fill:#ffd700
    style L fill:#ffd700
    style U fill:#90ee90
    style X fill:#87ceeb
    style Y fill:#87ceeb
    style AA fill:#90ee90
```

### 4.3 批次處理流程

```mermaid
graph TD
    A["CLOSEFIL 關閉檔案"] --> B["ACCTFILE 重建帳戶檔"]
    A --> C["CARDFILE 重建信用卡檔"]
    A --> D["CUSTFILE 重建客戶檔"]
    A --> E["XREFFILE 重建交叉參照檔"]
    
    F["TRANEXTR 擷取 DB2 資料"] --> G["TRANCATG 載入交易分類"]
    F --> H["TRANTYPE 載入交易類型"]
    
    I["TRANBKP 備份交易檔"] --> J["POSTTRAN 交易過帳"]
    
    J --> K["INTCALC 利息計算"]
    K --> L["COMBTRAN 合併交易"]
    L --> M["CREASTMT 產生對帳單"]
    M --> N["TRANIDX 建立索引"]
    
    B --> O["OPENFIL 開啟檔案"]
    C --> O
    D --> O
    E --> O
    G --> O
    H --> O
    N --> O
    
    P["DUSRSECJ 初始化使用者"] --> O
    Q["DISCGRP 載入揭露群組"] --> O
    R["TCATBALF 載入分類餘額"] --> O
    
    style A fill:#ffe1e1
    style O fill:#e1ffe1
    style J fill:#fff4e1
    style M fill:#fff4e1
```

---

## 5. 分析說明

### 5.1 資訊來源
- 交易代碼與程式對應: 從 CSD 檔案 (CARDDEMO.CSD) 的 DEFINE TRANSACTION 定義取得
- 程式功能說明: 從 README.md 的 Application Inventory 章節取得
- 檔案存取關係: 從 README.md 與 CSD 檔案的 FILE 定義推斷
- 批次作業流程: 從 README.md 的 Running Batch Jobs 章節取得

### 5.2 程式命名規則
- **CO***: CICS 線上交易程式
- **CB***: 批次處理程式
- **CS***: 共用工具程式
- **Copybook 命名**:
  - **CV***: VSAM 檔案記錄結構
  - **CS***: 共用資料結構
  - **CO***: BMS Map 結構
  - **CC***: MQ 訊息結構
  - **CI***: IMS 資料結構

### 5.3 已確認項目

#### 5.3.1 程式間呼叫關係
經檢視程式碼後確認以下呼叫關係:

**EXEC CICS XCTL (程式轉移)**
- COSGN00C → COADM01C (管理者登入後轉向)
- COSGN00C → COMEN01C (一般使用者登入後轉向)
- COMEN01C → 依選單選項動態轉向對應程式
- COACTVWC → 依功能鍵轉向其他程式
- COACTUPC → 依功能鍵轉向其他程式
- COCRDLIC → 依功能鍵轉向 COMEN01C 或其他信用卡功能
- COCRDSLC → 依功能鍵轉向其他程式
- COCRDUPC → 依功能鍵轉向其他程式

**CALL 語句 (程式呼叫)**
- 多個程式 → CSUTLDTC (日期轉換工具)
- 多個程式 → COBDATFT (Assembler 日期格式轉換)
- COBSWAIT → MVSWAIT (Assembler 等待控制)
- 多個程式 → CEE3ABD (異常終止處理)
- 多個程式 → CEEDAYS (日期計算)

#### 5.3.2 CBTRN01C 程式功能
**程式名稱**: CBTRN01C.CBL  
**類型**: 批次程式  
**功能**: 每日交易檔過帳處理 (Post the records from daily transaction file)

**處理邏輯**:
1. 讀取每日交易檔 (DALYTRAN-FILE)
2. 驗證交易資料的完整性
3. 依序存取以下檔案進行資料驗證與更新:
   - CUSTOMER-FILE (客戶主檔) - 驗證客戶資料
   - XREF-FILE (交叉參照檔) - 驗證卡號與帳號關聯
   - CARD-FILE (信用卡主檔) - 驗證信用卡資料
   - ACCOUNT-FILE (帳戶主檔) - 更新帳戶餘額
   - TRANSACT-FILE (交易主檔) - 寫入交易記錄

**輸入檔案**: DALYTRAN (每日交易檔)  
**輸出檔案**: TRANFILE (交易主檔 VSAM)  
**更新檔案**: ACCTFILE (帳戶主檔)  
**參照檔案**: CUSTFILE, XREFFILE, CARDFILE

**呼叫方式**: 由批次作業 POSTTRAN 執行，未被其他線上程式直接呼叫

#### 5.3.3 CSUTLDTC 呼叫關係
**程式名稱**: CSUTLDTC  
**類型**: 共用工具程式  
**功能**: 日期轉換與驗證工具

**被呼叫的程式**:
1. CORPT00C (交易報表程式)
2. COTRN02C (交易新增程式)
3. 其他需要日期處理的程式

**呼叫方式**: `CALL 'CSUTLDTC' USING CSUTLDTC-DATE`

#### 5.3.4 MQ Queue 名稱清單

**系統日期查詢 (CODATE01)**
- Input Queue: 由 CICS Trigger 動態取得 (MQTM-QNAME)
- Reply Queue: `CARD.DEMO.REPLY.DATE`
- Error Queue: `CARD.DEMO.ERROR`

**帳戶資訊查詢 (COACCT01)**
- Input Queue: 由 CICS Trigger 動態取得 (MQTM-QNAME)
- Reply Queue: `CARD.DEMO.REPLY.ACCT`
- Error Queue: `CARD.DEMO.ERROR`

**授權請求處理 (COPAUA0C)**
- Request Queue: 由 CICS Trigger 動態取得 (MQTM-QNAME)
- Reply Queue: 從請求訊息的 MQMD-REPLYTOQ 欄位動態取得
- 處理模式: Request-Reply Pattern，支援動態回覆佇列

**說明**: 
- Input/Request Queue 名稱由 MQ Trigger Monitor 在觸發時傳入
- Reply Queue 可以是固定名稱或從請求訊息中取得
- Error Queue 用於錯誤訊息的統一處理

### 5.4 選配模組識別
根據 README.md 說明,以下為選配模組:
1. **DB2 交易類型管理**: COTRTUPC, COTRTLIC, COBTUPDT, TRANEXTR
2. **MQ 整合**: CODATE01, COACCT01
3. **IMS-DB2-MQ 授權管理**: COPAUS0C, COPAUS1C, COPAUA0C, CBPAUP0C

---

## 6. 程式統計

### 6.1 線上交易程式
- 基本功能: 17 個交易
- DB2 選配: 2 個交易
- MQ 選配: 2 個交易
- IMS-DB2-MQ 選配: 3 個交易
- **總計: 24 個線上交易**

### 6.2 批次程式
- 基本功能: 22 個 Job
- DB2 選配: 4 個 Job
- IMS-DB2-MQ 選配: 4 個 Job
- **總計: 30 個批次作業**

### 6.3 共用程式
- 批次共用程式: 7 個
- 工具程式: 2 個
- Assembler 程式: 2 個
- **總計: 11 個共用程式**

---

**文件產生日期**: 2025-12-01  
**最後更新日期**: 2025-12-01  
**分析基準**: CardDemo v1.0.0  
**資料來源**: README.md, CARDDEMO.CSD, 程式原始碼分析

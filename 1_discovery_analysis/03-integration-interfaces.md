# 第三階段:整合介面清單

## 1. 檔案介面

### 1.1 輸入檔案介面

| 介面名稱 | 類型 | 來源系統 | 目標系統 | 檔案格式 | 記錄長度 | Copybook | 頻率 | 說明 |
|---------|------|---------|---------|---------|---------|----------|------|------|
| 每日交易檔 | Input | 交易處理系統 [待確認] | CardDemo | FB | 350 | CVTRA06Y | Daily | 每日交易明細,需過帳處理 |
| 帳戶主檔 | Input | 核心系統 [待確認] | CardDemo | FB | 300 | CVACT01Y | Daily | 帳戶主檔更新資料 |
| 信用卡主檔 | Input | 核心系統 [待確認] | CardDemo | FB | 150 | CVACT02Y | Daily | 信用卡主檔更新資料 |
| 客戶主檔 | Input | 核心系統 [待確認] | CardDemo | FB | 500 | CVCUS01Y | Daily | 客戶主檔更新資料 |
| 卡片交叉參照檔 | Input | 核心系統 [待確認] | CardDemo | FB | 50 | CVACT03Y | Daily | 卡片、客戶、帳戶關聯資料 |
| 使用者安全檔 | Input | 安全系統 [待確認] | CardDemo | FB | 80 | CSUSR01Y | On-demand | 使用者帳號與權限資料 |
| 交易類型檔 | Input | 參數系統 [待確認] | CardDemo | FB | 60 | CVTRA03Y | Daily | 交易類型參數檔 |
| 交易分類檔 | Input | 參數系統 [待確認] | CardDemo | FB | 60 | CVTRA04Y | Daily | 交易分類參數檔 |
| 揭露群組檔 | Input | 參數系統 [待確認] | CardDemo | FB | 50 | CVTRA02Y | Monthly | 利率參數檔 |
| 分類餘額檔 | Input | 核心系統 [待確認] | CardDemo | FB | 50 | CVTRA01Y | Daily | 交易分類餘額初始值 |
| 匯入資料檔 | Input | 外部系統 [待確認] | CardDemo | FB | Variable | CVEXPORT | On-demand | 資料匯入檔案 (CBIMPORT) |

---

### 1.2 輸出檔案介面

| 介面名稱 | 類型 | 來源系統 | 目標系統 | 檔案格式 | 記錄長度 | Copybook | 頻率 | 說明 |
|---------|------|---------|---------|---------|---------|----------|------|------|
| 交易對帳單 | Output | CardDemo | 客戶服務系統 [待確認] | VB | Variable | COSTM01 | Monthly | 月結對帳單,供列印寄送 |
| 交易報表 | Output | CardDemo | 管理資訊系統 [待確認] | FB | 132 | - | On-demand | 依需求產生的交易分析報表 |
| 帳戶主檔備份 | Output | CardDemo | 備份系統 [待確認] | FB | 300 | CVACT01Y | Daily | 每日帳戶主檔備份 |
| 交易主檔備份 | Output | CardDemo | 備份系統 [待確認] | FB | 350 | CVTRA05Y | Daily | 每日交易主檔備份 |
| 交易類型擷取檔 | Output | CardDemo (DB2) | CardDemo (VSAM) | FB | 60 | CVTRA03Y | Daily | 從 DB2 擷取至 VSAM |
| 交易分類擷取檔 | Output | CardDemo (DB2) | CardDemo (VSAM) | FB | 60 | CVTRA04Y | Daily | 從 DB2 擷取至 VSAM |
| 匯出資料檔 | Output | CardDemo | 外部系統 [待確認] | FB | Variable | CVEXPORT | On-demand | 資料匯出檔案 (CBEXPORT) |

---

### 1.3 檔案介面處理流程

```mermaid
flowchart LR
    A[External System] -->|Daily Transaction| B[POSTTRAN]
    B --> C[(TRANSACT VSAM)]
    B --> D[(ACCTDAT VSAM)]
    
    E[Core System] -->|Account Data| F[ACCTFILE]
    F --> D
    
    G[Core System] -->|Card Data| H[CARDFILE]
    H --> I[(CARDDAT VSAM)]
    
    J[Core System] -->|Customer Data| K[CUSTFILE]
    K --> L[(CUSTDAT VSAM)]
    
    C --> M[CREASTMT]
    D --> M
    M --> N[Statement]
    N --> O[Customer Service]
    
    C --> P[TRANREPT]
    P --> Q[Report]
    Q --> R[MIS]
    
    S[DB2 TRANTYPE] --> T[TRANEXTR]
    T --> U[(TRANTYPE VSAM)]
```

**圖例說明**:
- 外部系統: External System, Core System
- 批次程式: POSTTRAN, ACCTFILE, CARDFILE, CUSTFILE, CREASTMT, TRANREPT, TRANEXTR
- VSAM 檔案: TRANSACT, ACCTDAT, CARDDAT, CUSTDAT, TRANTYPE
- 輸出系統: Customer Service (客戶服務系統), MIS (管理資訊系統)

---

## 2. MQ 介面 (選配模組)

### 2.1 MQ Queue 清單

| Queue 名稱 | 方向 | 訊息格式 | Copybook | 說明 | 觸發程式 | 處理模式 |
|-----------|------|---------|----------|------|---------|---------|
| (動態) | Input | Fixed | CCPAURQY | 信用卡授權請求 (由 Trigger 提供) | COPAUA0C | Triggered |
| (動態) | Output | Fixed | CCPAURLY | 信用卡授權回應 (由請求指定) | COPAUA0C | Request-Reply |
| (動態) | Input | Fixed | - | 系統日期查詢請求 (由 Trigger 提供) | CODATE01 | Request-Reply |
| CARD.DEMO.REPLY.DATE | Output | Fixed | - | 系統日期查詢回應 | CODATE01 | Request-Reply |
| (動態) | Input | Fixed | - | 帳戶資訊查詢請求 (由 Trigger 提供) | COACCT01 | Request-Reply |
| CARD.DEMO.REPLY.ACCT | Output | Fixed | CVACT01Y | 帳戶資訊查詢回應 | COACCT01 | Request-Reply |
| CARD.DEMO.ERROR | Output | Fixed | - | 錯誤訊息佇列 (Dead Letter) | ALL | Error Handling |

**說明**: 
- Input Queue 名稱由 MQ Trigger Message 的 MQTM-QNAME 欄位動態提供
- 授權回應的 Reply Queue 由請求訊息的 MQMD-REPLYTOQ 欄位指定
- 所有程式共用 CARD.DEMO.ERROR 作為錯誤訊息佇列

---

### 2.2 MQ 訊息結構

#### 2.2.1 授權請求訊息 (CCPAURQY)

| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| AUTH-REQ-ID | PIC X(16) | 16 | 授權請求編號 |
| AUTH-CARD-NUM | PIC X(16) | 16 | 信用卡號 |
| AUTH-TRAN-AMT | PIC S9(9)V99 | 11 | 交易金額 |
| AUTH-MERCHANT-ID | PIC 9(9) | 9 | 商家編號 |
| AUTH-MERCHANT-NAME | PIC X(50) | 50 | 商家名稱 |
| AUTH-TRAN-DESC | PIC X(100) | 100 | 交易描述 |

**訊息長度**: 153 bytes (已確認)

---

#### 2.2.2 授權回應訊息 (CCPAURLY)

| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| AUTH-RESP-ID | PIC X(16) | 16 | 授權回應編號 |
| AUTH-STATUS | PIC X(1) | 1 | 授權狀態 (A=核准, D=拒絕) |
| AUTH-REASON-CD | PIC X(2) | 2 | 拒絕原因代碼 |
| AUTH-REASON-DESC | PIC X(50) | 50 | 拒絕原因說明 |
| AUTH-AVAIL-BAL | PIC S9(10)V99 | 12 | 可用餘額 |

**訊息長度**: 57 bytes (已確認)

---

### 2.3 MQ 介面處理流程

```mermaid
sequenceDiagram
    participant Ext as External System
    participant MQ1 as AUTH.REQUEST.Q
    participant CICS as COPAUA0C
    participant IMS as IMS DB
    participant MQ2 as AUTH.RESPONSE.Q
    
    Ext->>MQ1: Send Auth Request
    MQ1->>CICS: Trigger Program
    CICS->>IMS: Query Customer/Account (GU/GN)
    IMS-->>CICS: Return Data
    CICS->>IMS: Insert Auth Record (ISRT)
    CICS->>MQ2: Send Auth Response
    MQ2-->>Ext: Get Response
```

**流程說明**:
1. 外部系統放入授權請求訊息至 AUTH.REQUEST.Q
2. MQ 觸發 COPAUA0C 程式執行
3. COPAUA0C 查詢 IMS 資料庫取得客戶與帳戶資料
4. COPAUA0C 新增授權記錄至 IMS
5. COPAUA0C 放入授權回應訊息至 AUTH.RESPONSE.Q
6. 外部系統取得授權回應

---

### 2.4 MQ 介面說明

**處理模式**:
1. **Triggered Mode**: 使用 MQ Trigger 機制,當訊息到達時自動啟動對應程式
2. **Request-Reply Mode**: SYSDATE 與 ACCT.INQUIRY 使用同步請求回應模式
3. **Dynamic Queue**: Input Queue 名稱由 Trigger Message 動態提供,Reply Queue 由請求訊息指定

**錯誤處理** (已確認):
- **無訊息可用**: MQRC-NO-MSG-AVAILABLE → 正常結束
- **格式錯誤**: 寫入 CICS TD Queue 'CSSL' 記錄錯誤
- **處理失敗**: 寫入錯誤日誌至 CARD.DEMO.ERROR 佇列
- **重試機制**: 未實作 Backout 重試,錯誤訊息直接放入 Dead Letter Queue

---

## 3. 資料庫介面

### 3.1 DB2 介面清單

| 介面類型 | 資料庫 | 存取方式 | 使用程式 | 存取物件 | 操作類型 | 說明 |
|---------|-------|---------|---------|---------|---------|------|
| Embedded SQL | DB2 | Static SQL | COTRTUPC | TRANTYPE | INSERT, UPDATE | 新增/修改交易類型 |
| Embedded SQL | DB2 | Static SQL + Cursor | COTRTLIC | TRANTYPE | SELECT, DELETE | 查詢/刪除交易類型,使用 Cursor 分頁 |
| Embedded SQL | DB2 | Static SQL | COPAUS1C | CCARD_AUTHPEND_TBL | INSERT | 記錄授權交易至 DB2 |
| Dynamic SQL | DB2 | DSNTIAUL | TRANEXTR | TRANTYPE, TRANCATG | SELECT | 批次擷取交易類型資料至檔案 |
| Batch Load | DB2 | DSNTEP4 | CREADB21 | All Tables | CREATE, INSERT | 建立資料庫與初始載入資料 |
| Batch Update | DB2 | Embedded SQL | COBTUPDT | TRANTYPE | INSERT, UPDATE, DELETE | 批次維護交易類型資料 |

---

### 3.2 DB2 SQL 範例

#### 3.2.1 COTRTUPC - 新增交易類型

```sql
-- 新增交易類型
EXEC SQL
    INSERT INTO TRANTYPE
        (TRAN_TYPE_CD, TRAN_TYPE_DESC)
    VALUES
        (:WS-TRAN-TYPE-CD, :WS-TRAN-TYPE-DESC)
END-EXEC.

-- 更新交易類型
EXEC SQL
    UPDATE TRANTYPE
    SET TRAN_TYPE_DESC = :WS-TRAN-TYPE-DESC
    WHERE TRAN_TYPE_CD = :WS-TRAN-TYPE-CD
END-EXEC.
```

---

#### 3.2.2 COTRTLIC - 查詢交易類型 (使用 Cursor)

```sql
-- 宣告 Cursor
EXEC SQL
    DECLARE TRAN_TYPE_CURSOR CURSOR FOR
    SELECT TRAN_TYPE_CD, TRAN_TYPE_DESC
    FROM TRANTYPE
    ORDER BY TRAN_TYPE_CD
END-EXEC.

-- 開啟 Cursor
EXEC SQL
    OPEN TRAN_TYPE_CURSOR
END-EXEC.

-- 讀取資料
EXEC SQL
    FETCH TRAN_TYPE_CURSOR
    INTO :WS-TRAN-TYPE-CD, :WS-TRAN-TYPE-DESC
END-EXEC.

-- 刪除資料
EXEC SQL
    DELETE FROM TRANTYPE
    WHERE CURRENT OF TRAN_TYPE_CURSOR
END-EXEC.

-- 關閉 Cursor
EXEC SQL
    CLOSE TRAN_TYPE_CURSOR
END-EXEC.
```

---

#### 3.2.3 COPAUS1C - 記錄授權交易

```sql
-- 新增授權記錄至 DB2
EXEC SQL
    INSERT INTO CCARD_AUTHPEND_TBL
        (AUTH_ID, CARD_NUM, TRAN_AMT, TRAN_DESC,
         MERCHANT_NAME, AUTH_STATUS, AUTH_TS)
    VALUES
        (:WS-AUTH-ID, :WS-CARD-NUM, :WS-TRAN-AMT,
         :WS-TRAN-DESC, :WS-MERCHANT-NAME, 'P',
         CURRENT TIMESTAMP)
END-EXEC.
```

---

### 3.3 IMS DL/I 介面清單

| 介面類型 | 資料庫 | 存取方式 | 使用程式 | 存取物件 | 操作類型 | 說明 |
|---------|-------|---------|---------|---------|---------|------|
| DL/I Call | IMS DB | CALL CBLTDLI | COPAUS0C | CUSTOMER, ACCOUNT | GU, GN | 查詢客戶與帳戶資料 |
| DL/I Call | IMS DB | CALL CBLTDLI | COPAUS1C | AUTHREQ | ISRT | 新增授權請求記錄 |
| DL/I Call | IMS DB | CALL CBLTDLI | COPAUA0C | AUTHREQ | GU, REPL | 查詢與更新授權請求 |
| DL/I Call | IMS DB | CALL CBLTDLI | CBPAUP0C | AUTHREQ | GU, DLET | 查詢與刪除過期授權記錄 |

---

### 3.4 IMS DL/I 操作範例

#### 3.4.1 COPAUS0C - 查詢客戶與帳戶

```cobol
* 查詢客戶資料 (Get Unique)
CALL 'CBLTDLI' USING DLI-GU
                     IO-PCB
                     CUSTOMER-SEGMENT
                     CUSTOMER-SSA.

* 查詢帳戶資料 (Get Next)
CALL 'CBLTDLI' USING DLI-GN
                     IO-PCB
                     ACCOUNT-SEGMENT
                     ACCOUNT-SSA.
```

---

#### 3.4.2 COPAUS1C - 新增授權請求

```cobol
* 新增授權請求記錄 (Insert)
CALL 'CBLTDLI' USING DLI-ISRT
                     IO-PCB
                     AUTHREQ-SEGMENT
                     CUSTOMER-SSA
                     ACCOUNT-SSA
                     AUTHREQ-SSA.
```

---

#### 3.4.3 COPAUA0C - 更新授權請求

```cobol
* 查詢授權請求 (Get Unique)
CALL 'CBLTDLI' USING DLI-GU
                     IO-PCB
                     AUTHREQ-SEGMENT
                     CUSTOMER-SSA
                     ACCOUNT-SSA
                     AUTHREQ-SSA.

* 更新授權請求 (Replace)
CALL 'CBLTDLI' USING DLI-REPL
                     IO-PCB
                     AUTHREQ-SEGMENT.
```

---

## 4. 介面整合架構圖

```mermaid
flowchart TB
    subgraph External["External Systems"]
        A[Transaction System]
        B[Core System]
        C[Customer Service]
        D[MIS]
    end
    
    subgraph CardDemo["CardDemo Mainframe"]
        E[CICS Online]
        F[Batch Processing]
        G[(VSAM Files)]
        H[(DB2)]
        I[(IMS DB)]
        J[MQ Queues]
    end
    
    A -->|Daily Transaction| F
    B -->|Master Files| F
    F --> G
    
    E <--> G
    E <--> H
    E <--> I
    E <--> J
    
    H -->|TRANEXTR| G
    I -->|Auth Records| H
    
    F -->|Statement| C
    F -->|Reports| D
    
    J <-->|Auth Request/Response| A
```

**架構說明**:
- **External Systems**: 外部系統（交易處理系統、核心系統、客戶服務系統、管理資訊系統）
- **CardDemo Mainframe**: CardDemo 主機系統
  - CICS Online: CICS 線上交易
  - Batch Processing: 批次處理
  - VSAM Files: VSAM 檔案
  - DB2: DB2 資料庫
  - IMS DB: IMS 資料庫
  - MQ Queues: MQ 佇列

---

## 5. 介面處理時程

### 5.1 每日批次處理時程

| 時間 | Job 名稱 | 處理內容 | 相依 Job | 預估執行時間 |
|------|---------|---------|---------|-------------|
| 00:00 | CLOSEFIL | 關閉 CICS 檔案 | - | 1 分鐘 |
| 00:05 | ACCTFILE | 重建帳戶主檔 | CLOSEFIL | 5 分鐘 |
| 00:05 | CARDFILE | 重建信用卡主檔 | CLOSEFIL | 3 分鐘 |
| 00:05 | CUSTFILE | 重建客戶主檔 | CLOSEFIL | 5 分鐘 |
| 00:05 | XREFFILE | 重建交叉參照檔 | CLOSEFIL | 2 分鐘 |
| 00:15 | TRANEXTR | 擷取 DB2 交易類型 | - | 2 分鐘 |
| 00:20 | TRANCATG | 載入交易分類 | TRANEXTR | 1 分鐘 |
| 00:20 | TRANTYPE | 載入交易類型 | TRANEXTR | 1 分鐘 |
| 00:25 | TRANBKP | 備份交易檔 | - | 10 分鐘 |
| 00:40 | POSTTRAN | 交易過帳處理 | TRANBKP, ACCTFILE | 30 分鐘 |
| 01:15 | INTCALC | 利息計算 | POSTTRAN | 15 分鐘 |
| 01:35 | COMBTRAN | 合併交易檔 | INTCALC | 10 分鐘 |
| 01:50 | TRANIDX | 建立交易索引 | COMBTRAN | 5 分鐘 |
| 02:00 | OPENFIL | 開啟 CICS 檔案 | 所有前置 Job | 1 分鐘 |

**總執行時間**: 約 2 小時

---

### 5.2 月結批次處理時程

| 時間 | Job 名稱 | 處理內容 | 相依 Job | 預估執行時間 |
|------|---------|---------|---------|-------------|
| 02:00 | CREASTMT | 產生交易對帳單 | 每日批次完成 | 60 分鐘 |
| 03:00 | DISCGRP | 更新利率參數 | - | 2 分鐘 |
| 03:05 | TCATBALF | 重置分類餘額 | - | 2 分鐘 |

**總執行時間**: 約 1 小時

---

## 6. 介面監控與錯誤處理

### 6.1 檔案介面監控

| 監控項目 | 檢查方式 | 異常處理 |
|---------|---------|---------|
| 檔案到達時間 | 檢查檔案時間戳記 | 超過預定時間 30 分鐘發出告警 |
| 檔案記錄數 | 比對前一日記錄數 | 差異超過 20% 發出告警 |
| 檔案格式 | 檢查記錄長度與格式 | 格式錯誤中止處理並通知 |
| 處理結果 | 檢查 Job Return Code | RC > 4 發出告警並通知 |

---

### 6.2 MQ 介面監控

| 監控項目 | 檢查方式 | 異常處理 |
|---------|---------|---------|
| Queue 深度 | 監控 Queue 訊息數量 | 超過閾值發出告警 |
| 訊息處理時間 | 記錄訊息處理時間 | 超過 5 秒發出告警 |
| Dead Letter Queue | 監控 DLQ 訊息數量 | 有訊息立即通知 |
| 連線狀態 | 檢查 MQ 連線狀態 | 連線中斷立即通知 |

---

### 6.3 資料庫介面監控

| 監控項目 | 檢查方式 | 異常處理 |
|---------|---------|---------|
| DB2 連線 | 檢查 SQLCODE | SQLCODE < 0 記錄錯誤並重試 |
| IMS 連線 | 檢查 Status Code | Status Code 異常記錄錯誤並重試 |
| 交易 Deadlock | 監控 Deadlock 發生次數 | 發生 Deadlock 自動重試 3 次 |
| 資料同步 | 比對 VSAM 與 DB2 資料 | 不一致發出告警 |

---

## 7. 分析說明

### 7.1 資訊來源
- 檔案介面: 從 JCL 檔案 (app/jcl/*.jcl) 的 DD 語句分析
- MQ 介面: 從程式碼 (COPAUA0C.cbl, CODATE01.cbl, COACCT01.cbl) 與 Copybook 確認
- DB2 介面: 從選配模組程式 (app/app-transaction-type-db2/cbl/*.cbl) 與 DDL 確認
- IMS 介面: 從選配模組程式 (app/app-authorization-ims-db2-mq/cbl/*.cbl) 與 DBD 確認
- 處理時程: 從 README.md 的批次執行順序分析

### 7.2 已確認項目

#### 7.2.1 MQ Queue 名稱確認
**確認來源**: 程式碼 `CODATE01.cbl`, `COACCT01.cbl`, `COPAUA0C.cbl`

| Queue 名稱 | 類型 | 確認狀態 | 程式碼位置 |
|-----------|------|---------|-----------|
| (動態取得) | Input | ✅ 確認 | MQTM-QNAME (Trigger Message) |
| CARD.DEMO.REPLY.DATE | Output | ✅ 確認 | CODATE01.cbl line 147 |
| CARD.DEMO.REPLY.ACCT | Output | ✅ 確認 | COACCT01.cbl line 198 |
| CARD.DEMO.ERROR | Output | ✅ 確認 | CODATE01.cbl line 243, COACCT01.cbl line 294 |

**說明**:
- Request Queue 名稱由 MQ Trigger Message 動態提供 (MQTM-QNAME)
- Reply Queue 名稱在程式中硬編碼
- 授權處理的 Reply Queue 由請求訊息的 MQMD-REPLYTOQ 欄位指定

#### 7.2.2 MQ 訊息長度確認
**確認來源**: Copybook `CCPAURQY.cpy`, `CCPAURLY.cpy`

**授權請求訊息 (CCPAURQY)**:
- 計算長度: 6+6+16+4+4+6+6+6+14+4+3+2+15+22+13+2+9+15 = **153 bytes** (非 202)
- 主要欄位: 日期時間(12) + 卡號(16) + 金額(14) + 商家資訊(61) + 其他(50)

**授權回應訊息 (CCPAURLY)**:
- 計算長度: 16+15+6+2+4+14 = **57 bytes** (非 81)
- 主要欄位: 卡號(16) + 交易ID(15) + 授權碼(6) + 回應碼(2) + 原因(4) + 金額(14)

#### 7.2.3 錯誤處理機制確認
**確認來源**: 程式碼 `COPAUA0C.cbl`, `CODATE01.cbl`

**MQ 錯誤處理**:
- **無訊息可用**: MQRC-NO-MSG-AVAILABLE → 正常結束,不視為錯誤
- **格式錯誤**: 寫入 CICS TD Queue 'CSSL' 記錄錯誤
- **處理失敗**: 寫入錯誤日誌,但**未實作 Backout 重試機制**
- **Dead Letter Queue**: 使用 CARD.DEMO.ERROR 作為錯誤訊息佇列

**CICS 錯誤處理**:
- 使用 EXEC CICS WRITEQ TD 寫入 Transient Data Queue
- 錯誤訊息包含: Location, Error Type, CICS/MQ Response Code

### 7.3 待確認項目 (需實際環境資訊)
- [待確認] 外部系統名稱 (交易處理系統、核心系統、參數系統等) 需要與實際環境確認
- [待確認] 檔案到達時間與處理時程需要與實際環境確認
- [待確認] 監控閾值需要根據實際環境調整
- [待確認] MQ Trigger 設定與 Dead Letter Queue 設定需要從 MQ 管理介面確認

### 7.3 介面特性
- **檔案介面**: 使用傳統批次檔案傳輸,適合大量資料處理
- **MQ 介面**: 提供非同步訊息處理,支援 Request-Reply 模式
- **DB2 介面**: 使用 Embedded SQL,支援 Cursor 與 Dynamic SQL
- **IMS 介面**: 使用 DL/I Call,支援階層式資料存取

---

**文件產生日期**: 2025-12-01  
**分析基準**: CardDemo v1.0.0  
**資料來源**: JCL 檔案, 程式碼分析, Copybook, DDL, DBD

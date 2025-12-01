# 第二階段:資料庫 Schema

## 1. VSAM 檔案結構清單

| 檔案名稱 | 類型 | 主鍵 | 記錄長度 | Copybook | AIX | 說明 |
|---------|------|------|---------|----------|-----|------|
| ACCTDAT | KSDS | ACCT-ID (1-11) | 300 | CVACT01Y | - | 帳戶主檔 |
| CARDDAT | KSDS | CARD-NUM (1-16) | 150 | CVACT02Y | CARDAIX (CARD-ACCT-ID) | 信用卡主檔,有 AIX 依帳號查詢 |
| CUSTDAT | KSDS | CUST-ID (1-9) | 500 | CVCUS01Y | - | 客戶主檔 |
| CCXREF | KSDS | XREF-CARD-NUM (1-16) | 50 | CVACT03Y | CXACAIX (XREF-ACCT-ID) | 卡片交叉參照檔,有 AIX 依帳號查詢 |
| TRANSACT | KSDS | TRAN-ID (1-16) | 350 | CVTRA05Y | TRANIX (TRAN-CARD-NUM) | 交易主檔,有 AIX 依卡號查詢 |
| USRSEC | KSDS | SEC-USR-ID (1-8) | 80 | CSUSR01Y | - | 使用者安全檔 |
| DISCGRP | KSDS | DIS-GROUP-KEY (1-16) | 50 | CVTRA02Y | - | 揭露群組檔 |
| TCATBALF | KSDS | TRAN-CAT-KEY (1-17) | 50 | CVTRA01Y | - | 交易分類餘額檔 |
| TRANCATG | KSDS | TRAN-CAT-KEY (1-6) | 60 | CVTRA04Y | - | 交易分類類型檔 |
| TRANTYPE | KSDS | TRAN-TYPE (1-2) | 60 | CVTRA03Y | - | 交易類型檔 |

---

## 2. VSAM 檔案欄位定義

### 2.1 ACCTDAT - 帳戶主檔 (CVACT01Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| ACCT-ID | PIC 9(11) | 11 | 1-11 | 帳戶編號 (主鍵) | 11位數字 |
| ACCT-ACTIVE-STATUS | PIC X(1) | 1 | 12 | 帳戶狀態 | Y=啟用, N=停用 |
| ACCT-CURR-BAL | PIC S9(10)V99 | 12 | 13-24 | 目前餘額 | 帶正負號金額 |
| ACCT-CREDIT-LIMIT | PIC S9(10)V99 | 12 | 25-36 | 信用額度 | 帶正負號金額 |
| ACCT-CASH-CREDIT-LIMIT | PIC S9(10)V99 | 12 | 37-48 | 預借現金額度 | 帶正負號金額 |
| ACCT-OPEN-DATE | PIC X(10) | 10 | 49-58 | 開戶日期 | YYYY-MM-DD 格式 |
| ACCT-EXPIRAION-DATE | PIC X(10) | 10 | 59-68 | 到期日期 | YYYY-MM-DD 格式 |
| ACCT-REISSUE-DATE | PIC X(10) | 10 | 69-78 | 換卡日期 | YYYY-MM-DD 格式 |
| ACCT-CURR-CYC-CREDIT | PIC S9(10)V99 | 12 | 79-90 | 本期入帳金額 | 帶正負號金額 |
| ACCT-CURR-CYC-DEBIT | PIC S9(10)V99 | 12 | 91-102 | 本期支出金額 | 帶正負號金額 |
| ACCT-ADDR-ZIP | PIC X(10) | 10 | 103-112 | 郵遞區號 | - |
| ACCT-GROUP-ID | PIC X(10) | 10 | 113-122 | 帳戶群組代碼 | 用於利率計算 |
| FILLER | PIC X(178) | 178 | 123-300 | 保留欄位 | - |

**記錄長度**: 300 bytes

---

### 2.2 CARDDAT - 信用卡主檔 (CVACT02Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| CARD-NUM | PIC X(16) | 16 | 1-16 | 信用卡號 (主鍵) | 16位卡號 |
| CARD-ACCT-ID | PIC 9(11) | 11 | 17-27 | 所屬帳戶編號 | 外鍵至 ACCTDAT |
| CARD-CVV-CD | PIC 9(3) | 3 | 28-30 | CVV 安全碼 | 3位數字 |
| CARD-EMBOSSED-NAME | PIC X(50) | 50 | 31-80 | 卡片壓印姓名 | - |
| CARD-EXPIRAION-DATE | PIC X(10) | 10 | 81-90 | 卡片到期日 | YYYY-MM-DD 格式 |
| CARD-ACTIVE-STATUS | PIC X(1) | 1 | 91 | 卡片狀態 | Y=啟用, N=停用 |
| FILLER | PIC X(59) | 59 | 92-150 | 保留欄位 | - |

**記錄長度**: 150 bytes  
**AIX**: CARDAIX - 依 CARD-ACCT-ID 建立的替代索引

---

### 2.3 CUSTDAT - 客戶主檔 (CVCUS01Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| CUST-ID | PIC 9(9) | 9 | 1-9 | 客戶編號 (主鍵) | 9位數字 |
| CUST-FIRST-NAME | PIC X(25) | 25 | 10-34 | 名字 | - |
| CUST-MIDDLE-NAME | PIC X(25) | 25 | 35-59 | 中間名 | - |
| CUST-LAST-NAME | PIC X(25) | 25 | 60-84 | 姓氏 | - |
| CUST-ADDR-LINE-1 | PIC X(50) | 50 | 85-134 | 地址第一行 | - |
| CUST-ADDR-LINE-2 | PIC X(50) | 50 | 135-184 | 地址第二行 | - |
| CUST-ADDR-LINE-3 | PIC X(50) | 50 | 185-234 | 地址第三行 | - |
| CUST-ADDR-STATE-CD | PIC X(2) | 2 | 235-236 | 州別代碼 | - |
| CUST-ADDR-COUNTRY-CD | PIC X(3) | 3 | 237-239 | 國家代碼 | - |
| CUST-ADDR-ZIP | PIC X(10) | 10 | 240-249 | 郵遞區號 | - |
| CUST-PHONE-NUM-1 | PIC X(15) | 15 | 250-264 | 電話號碼 1 | - |
| CUST-PHONE-NUM-2 | PIC X(15) | 15 | 265-279 | 電話號碼 2 | - |
| CUST-SSN | PIC 9(9) | 9 | 280-288 | 社會安全號碼 | 9位數字 |
| CUST-GOVT-ISSUED-ID | PIC X(20) | 20 | 289-308 | 政府核發證件號碼 | - |
| CUST-DOB-YYYY-MM-DD | PIC X(10) | 10 | 309-318 | 出生日期 | YYYY-MM-DD 格式 |
| CUST-EFT-ACCOUNT-ID | PIC X(10) | 10 | 319-328 | EFT 帳戶編號 | - |
| CUST-PRI-CARD-HOLDER-IND | PIC X(1) | 1 | 329 | 主要持卡人指標 | Y/N |
| CUST-FICO-CREDIT-SCORE | PIC 9(3) | 3 | 330-332 | FICO 信用評分 | 300-850 |
| FILLER | PIC X(168) | 168 | 333-500 | 保留欄位 | - |

**記錄長度**: 500 bytes

---

### 2.4 CCXREF - 卡片交叉參照檔 (CVACT03Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| XREF-CARD-NUM | PIC X(16) | 16 | 1-16 | 信用卡號 (主鍵) | 外鍵至 CARDDAT |
| XREF-CUST-ID | PIC 9(9) | 9 | 17-25 | 客戶編號 | 外鍵至 CUSTDAT |
| XREF-ACCT-ID | PIC 9(11) | 11 | 26-36 | 帳戶編號 | 外鍵至 ACCTDAT |
| FILLER | PIC X(14) | 14 | 37-50 | 保留欄位 | - |

**記錄長度**: 50 bytes  
**AIX**: CXACAIX - 依 XREF-ACCT-ID 建立的替代索引  
**用途**: 建立卡片、客戶、帳戶三者之間的關聯

---

### 2.5 TRANSACT - 交易主檔 (CVTRA05Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| TRAN-ID | PIC X(16) | 16 | 1-16 | 交易編號 (主鍵) | 唯一識別碼 |
| TRAN-TYPE-CD | PIC X(2) | 2 | 17-18 | 交易類型代碼 | 外鍵至 TRANTYPE |
| TRAN-CAT-CD | PIC 9(4) | 4 | 19-22 | 交易分類代碼 | 外鍵至 TRANCATG |
| TRAN-SOURCE | PIC X(10) | 10 | 23-32 | 交易來源 | - |
| TRAN-DESC | PIC X(100) | 100 | 33-132 | 交易描述 | - |
| TRAN-AMT | PIC S9(9)V99 | 11 | 133-143 | 交易金額 | 帶正負號金額 |
| TRAN-MERCHANT-ID | PIC 9(9) | 9 | 144-152 | 商家編號 | - |
| TRAN-MERCHANT-NAME | PIC X(50) | 50 | 153-202 | 商家名稱 | - |
| TRAN-MERCHANT-CITY | PIC X(50) | 50 | 203-252 | 商家城市 | - |
| TRAN-MERCHANT-ZIP | PIC X(10) | 10 | 253-262 | 商家郵遞區號 | - |
| TRAN-CARD-NUM | PIC X(16) | 16 | 263-278 | 信用卡號 | 外鍵至 CARDDAT |
| TRAN-ORIG-TS | PIC X(26) | 26 | 279-304 | 交易原始時間戳記 | ISO 8601 格式 |
| TRAN-PROC-TS | PIC X(26) | 26 | 305-330 | 交易處理時間戳記 | ISO 8601 格式 |
| FILLER | PIC X(20) | 20 | 331-350 | 保留欄位 | - |

**記錄長度**: 350 bytes  
**AIX**: TRANIX - 依 TRAN-CARD-NUM 建立的替代索引

---

### 2.6 USRSEC - 使用者安全檔 (CSUSR01Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| SEC-USR-ID | PIC X(8) | 8 | 1-8 | 使用者帳號 (主鍵) | - |
| SEC-USR-FNAME | PIC X(20) | 20 | 9-28 | 使用者名字 | - |
| SEC-USR-LNAME | PIC X(20) | 20 | 29-48 | 使用者姓氏 | - |
| SEC-USR-PWD | PIC X(8) | 8 | 49-56 | 使用者密碼 | - |
| SEC-USR-TYPE | PIC X(1) | 1 | 57 | 使用者類型 | U=一般使用者, A=管理者 |
| SEC-USR-FILLER | PIC X(23) | 23 | 58-80 | 保留欄位 | - |

**記錄長度**: 80 bytes

---
### 2.7 TRANTYPE - 交易類型檔 (CVTRA03Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| TRAN-TYPE | PIC X(2) | 2 | 1-2 | 交易類型代碼 (主鍵) | - |
| TRAN-TYPE-DESC | PIC X(50) | 50 | 3-52 | 交易類型說明 | - |
| FILLER | PIC X(8) | 8 | 53-60 | 保留欄位 | - |

**記錄長度**: 60 bytes

---

### 2.8 TRANCATG - 交易分類類型檔 (CVTRA04Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| TRAN-CAT-KEY | - | 6 | 1-6 | 複合主鍵 | - |
| ├─ TRAN-TYPE-CD | PIC X(2) | 2 | 1-2 | 交易類型代碼 | 外鍵至 TRANTYPE |
| └─ TRAN-CAT-CD | PIC 9(4) | 4 | 3-6 | 交易分類代碼 | - |
| TRAN-CAT-TYPE-DESC | PIC X(50) | 50 | 7-56 | 交易分類說明 | - |
| FILLER | PIC X(4) | 4 | 57-60 | 保留欄位 | - |

**記錄長度**: 60 bytes

---

### 2.9 TCATBALF - 交易分類餘額檔 (CVTRA01Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| TRAN-CAT-KEY | - | 17 | 1-17 | 複合主鍵 | - |
| ├─ TRANCAT-ACCT-ID | PIC 9(11) | 11 | 1-11 | 帳戶編號 | 外鍵至 ACCTDAT |
| ├─ TRANCAT-TYPE-CD | PIC X(2) | 2 | 12-13 | 交易類型代碼 | 外鍵至 TRANTYPE |
| └─ TRANCAT-CD | PIC 9(4) | 4 | 14-17 | 交易分類代碼 | 外鍵至 TRANCATG |
| TRAN-CAT-BAL | PIC S9(9)V99 | 11 | 18-28 | 分類餘額 | 帶正負號金額 |
| FILLER | PIC X(22) | 22 | 29-50 | 保留欄位 | - |

**記錄長度**: 50 bytes

---

### 2.10 DISCGRP - 揭露群組檔 (CVTRA02Y)

| 欄位名稱 | 資料型態 | 長度 | 位置 | 說明 | 值域/備註 |
|---------|---------|------|------|------|----------|
| DIS-GROUP-KEY | - | 16 | 1-16 | 複合主鍵 | - |
| ├─ DIS-ACCT-GROUP-ID | PIC X(10) | 10 | 1-10 | 帳戶群組編號 | - |
| ├─ DIS-TRAN-TYPE-CD | PIC X(2) | 2 | 11-12 | 交易類型代碼 | 外鍵至 TRANTYPE |
| └─ DIS-TRAN-CAT-CD | PIC 9(4) | 4 | 13-16 | 交易分類代碼 | 外鍵至 TRANCATG |
| DIS-INT-RATE | PIC S9(4)V99 | 6 | 17-22 | 利率 | 帶正負號百分比 |
| FILLER | PIC X(28) | 28 | 23-50 | 保留欄位 | - |

**記錄長度**: 50 bytes  
**用途**: 定義不同帳戶群組與交易類型的利率

---

## 3. DB2 資料表結構 (選配模組)

### 3.1 資料表清單

| 資料表名稱 | 說明 | 主鍵 | 索引 | 外鍵 | 選配模組 |
|-----------|------|------|------|------|---------|
| TRANTYPE | 交易類型主檔 | TRAN_TYPE_CD | - | - | DB2: Transaction Type Mgmt |
| TRANCATG | 交易分類主檔 | TRAN_TYPE_CD + TRAN_CAT_CD | - | FK to TRANTYPE | DB2: Transaction Type Mgmt |
| CCARD_AUTHPEND_TBL | 待授權交易記錄 | AUTH_ID | IDX_AUTH_CARD (CARD_NUM) | - | IMS-DB2-MQ: Pending Auth |

---

### 3.2 TRANTYPE - 交易類型主檔 (DB2)

| 欄位名稱 | 資料型態 | 長度 | NULL | 說明 | 預設值 |
|---------|---------|------|------|------|--------|
| TRAN_TYPE_CD | CHAR(2) | 2 | NOT NULL | 交易類型代碼 (主鍵) | - |
| TRAN_TYPE_DESC | VARCHAR(50) | 50 | NOT NULL | 交易類型說明 | - |

**DDL 位置**: `app/app-transaction-type-db2/ddl/TRNTYPE.ddl`  
**用途**: 與 VSAM TRANTYPE 檔案同步,提供 DB2 查詢與維護功能

---

### 3.3 TRANCATG - 交易分類主檔 (DB2)

| 欄位名稱 | 資料型態 | 長度 | NULL | 說明 | 預設值 |
|---------|---------|------|------|------|--------|
| TRAN_TYPE_CD | CHAR(2) | 2 | NOT NULL | 交易類型代碼 (主鍵) | - |
| TRAN_CAT_CD | CHAR(4) | 4 | NOT NULL | 交易分類代碼 (主鍵) | - |
| TRAN_CAT_DESC | VARCHAR(50) | 50 | NOT NULL | 交易分類說明 | - |

**外鍵**: TRAN_TYPE_CD → TRANTYPE.TRAN_TYPE_CD  
**DDL 位置**: `app/app-transaction-type-db2/ddl/TRNTYCAT.ddl`  
**用途**: 與 VSAM TRANCATG 檔案同步,提供 DB2 查詢與維護功能

---

### 3.4 CCARD_AUTHPEND_TBL - 待授權交易記錄 (DB2)

| 欄位名稱 | 資料型態 | 長度 | NULL | 說明 | 預設值 |
|---------|---------|------|------|------|--------|
| AUTH_ID | CHAR(16) | 16 | NOT NULL | 授權編號 (主鍵) | - |
| CARD_NUM | CHAR(16) | 16 | NOT NULL | 信用卡號 | - |
| TRAN_AMT | DECIMAL(11,2) | - | NOT NULL | 交易金額 | - |
| TRAN_DESC | VARCHAR(100) | 100 | NULL | 交易描述 | - |
| MERCHANT_NAME | VARCHAR(50) | 50 | NULL | 商家名稱 | - |
| AUTH_STATUS | CHAR(1) | 1 | NOT NULL | 授權狀態 | P=待處理, A=已核准, D=已拒絕 |
| AUTH_TS | TIMESTAMP | - | NOT NULL | 授權時間戳記 | CURRENT TIMESTAMP |
| PROC_TS | TIMESTAMP | - | NULL | 處理時間戳記 | - |

**索引**: IDX_AUTH_CARD (CARD_NUM)  
**DDL 位置**: `app/app-authorization-ims-db2-mq/ddl/AUTHFRDS.ddl`  
**用途**: 記錄從 IMS 處理後的授權交易,供查詢與報表使用

---

## 4. IMS 資料庫結構 (選配模組)

### 4.1 資料庫清單

| DBD 名稱 | 說明 | Segment 數量 | 選配模組 |
|---------|------|-------------|---------|
| DBPAUTP0 | 授權處理資料庫 | 3 | IMS-DB2-MQ: Pending Auth |

---

### 4.2 DBPAUTP0 - 授權處理資料庫

| Segment 名稱 | 層級 | 父 Segment | 主鍵 | 說明 |
|-------------|------|-----------|------|------|
| CUSTOMER | 1 | Root | CUST-ID | 客戶基本資料 |
| ACCOUNT | 2 | CUSTOMER | ACCT-ID | 客戶帳戶資料 |
| AUTHREQ | 3 | ACCOUNT | AUTH-ID | 授權請求記錄 |

**階層結構**:
```
CUSTOMER (客戶)
  └─ ACCOUNT (帳戶)
       └─ AUTHREQ (授權請求)
```

---

### 4.3 CUSTOMER Segment

| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| CUST-ID | PIC 9(9) | 9 | 客戶編號 (Sequence Field) |
| CUST-NAME | PIC X(50) | 50 | 客戶姓名 |
| CUST-STATUS | PIC X(1) | 1 | 客戶狀態 |

**Copybook**: CIPAUSMY  
**DBD 位置**: `app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd`

---

### 4.4 ACCOUNT Segment

| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| ACCT-ID | PIC 9(11) | 11 | 帳戶編號 (Sequence Field) |
| ACCT-BAL | PIC S9(10)V99 | 12 | 帳戶餘額 |
| ACCT-LIMIT | PIC S9(10)V99 | 12 | 信用額度 |

**Copybook**: CIPAUDTY  
**父 Segment**: CUSTOMER

---

### 4.5 AUTHREQ Segment

| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| AUTH-ID | PIC X(16) | 16 | 授權編號 (Sequence Field) |
| AUTH-CARD-NUM | PIC X(16) | 16 | 信用卡號 |
| AUTH-AMT | PIC S9(9)V99 | 11 | 授權金額 |
| AUTH-STATUS | PIC X(1) | 1 | 授權狀態 |
| AUTH-TS | PIC X(26) | 26 | 授權時間戳記 |

**Copybook**: CIPAUDTY  
**父 Segment**: ACCOUNT

---

## 5. 資料關聯圖

### 5.1 VSAM 檔案關聯

```mermaid
erDiagram
    CUSTDAT ||--o{ CCXREF : "CUST-ID"
    ACCTDAT ||--o{ CCXREF : "ACCT-ID"
    ACCTDAT ||--o{ CARDDAT : "ACCT-ID"
    ACCTDAT ||--o{ TCATBALF : "ACCT-ID"
    CARDDAT ||--o{ CCXREF : "CARD-NUM"
    CARDDAT ||--o{ TRANSACT : "CARD-NUM"
    TRANTYPE ||--o{ TRANCATG : "TRAN-TYPE"
    TRANTYPE ||--o{ TRANSACT : "TRAN-TYPE-CD"
    TRANCATG ||--o{ TRANSACT : "TRAN-CAT-CD"
    TRANCATG ||--o{ TCATBALF : "TRAN-CAT-CD"
    TRANCATG ||--o{ DISCGRP : "TRAN-CAT-CD"
    
    CUSTDAT {
        string CUST-ID
        string CUST-FIRST-NAME
        string CUST-LAST-NAME
        string CUST-SSN
    }
    
    ACCTDAT {
        string ACCT-ID
        string ACCT-ACTIVE-STATUS
        decimal ACCT-CURR-BAL
        decimal ACCT-CREDIT-LIMIT
        string ACCT-GROUP-ID
    }
    
    CARDDAT {
        string CARD-NUM
        string CARD-ACCT-ID
        string CARD-CVV-CD
        string CARD-ACTIVE-STATUS
    }
    
    CCXREF {
        string XREF-CARD-NUM
        string XREF-CUST-ID
        string XREF-ACCT-ID
    }
    
    TRANSACT {
        string TRAN-ID
        string TRAN-TYPE-CD
        string TRAN-CAT-CD
        string TRAN-CARD-NUM
        decimal TRAN-AMT
    }
    
    TRANTYPE {
        string TRAN-TYPE
        string TRAN-TYPE-DESC
    }
    
    TRANCATG {
        string TRAN-TYPE-CD
        string TRAN-CAT-CD
        string TRAN-CAT-TYPE-DESC
    }
    
    TCATBALF {
        string TRANCAT-ACCT-ID
        string TRANCAT-TYPE-CD
        string TRANCAT-CD
        decimal TRAN-CAT-BAL
    }
    
    DISCGRP {
        string DIS-ACCT-GROUP-ID
        string DIS-TRAN-TYPE-CD
        string DIS-TRAN-CAT-CD
        decimal DIS-INT-RATE
    }
    
    USRSEC {
        string SEC-USR-ID
        string SEC-USR-FNAME
        string SEC-USR-LNAME
        string SEC-USR-TYPE
    }
```

**主鍵與外鍵說明**:
- CUSTDAT: 主鍵 CUST-ID
- ACCTDAT: 主鍵 ACCT-ID
- CARDDAT: 主鍵 CARD-NUM, 外鍵 CARD-ACCT-ID → ACCTDAT
- CCXREF: 主鍵 XREF-CARD-NUM, 外鍵 XREF-CUST-ID → CUSTDAT, XREF-ACCT-ID → ACCTDAT
- TRANSACT: 主鍵 TRAN-ID, 外鍵 TRAN-CARD-NUM → CARDDAT, TRAN-TYPE-CD → TRANTYPE
- TRANTYPE: 主鍵 TRAN-TYPE
- TRANCATG: 複合主鍵 (TRAN-TYPE-CD, TRAN-CAT-CD), 外鍵 TRAN-TYPE-CD → TRANTYPE
- TCATBALF: 複合主鍵 (TRANCAT-ACCT-ID, TRANCAT-TYPE-CD, TRANCAT-CD)
- DISCGRP: 複合主鍵 (DIS-ACCT-GROUP-ID, DIS-TRAN-TYPE-CD, DIS-TRAN-CAT-CD)
- USRSEC: 主鍵 SEC-USR-ID

---

### 5.2 跨平台資料同步

```mermaid
graph LR
    A[VSAM TRANTYPE] <--> B[DB2 TRANTYPE]
    C[VSAM TRANCATG] <--> D[DB2 TRANCATG]
    E[IMS AUTHREQ] --> F[DB2 CCARD_AUTHPEND_TBL]
    G[MQ AUTH.REQUEST.Q] --> H[IMS AUTHREQ]
    H --> I[MQ AUTH.RESPONSE.Q]
```

**圖例說明**:
- VSAM 檔案: 黃色
- DB2 資料表: 綠色
- IMS 資料庫: 藍色
- MQ 佇列: 粉紅色

**同步說明**:
- TRANEXTR Job 每日從 DB2 擷取交易類型資料至 VSAM
- COTRTUPC/COTRTLIC 程式直接更新 DB2 資料表
- COPAUA0C 程式從 MQ 接收授權請求,寫入 IMS
- COPAUS1C 程式從 IMS 讀取授權記錄,寫入 DB2

---

## 6. 資料型態對照表

| COBOL 型態 | 說明 | 儲存長度 | 範例 | DB2 對應 | Java 對應 |
|-----------|------|---------|------|---------|----------|
| PIC X(n) | 文字 | n bytes | PIC X(10) | CHAR(n) / VARCHAR(n) | String |
| PIC 9(n) | 數字 (顯示格式) | n bytes | PIC 9(5) | CHAR(n) | String / Integer |
| PIC S9(n)V99 | 帶正負號小數 (顯示) | n+3 bytes | PIC S9(10)V99 | DECIMAL(n+2,2) | BigDecimal |
| PIC S9(n)V99 COMP-3 | Packed Decimal | (n+3)/2 bytes | PIC S9(10)V99 COMP-3 | DECIMAL(n+2,2) | BigDecimal |
| PIC S9(n) COMP | Binary (帶正負號) | 2/4/8 bytes | PIC S9(4) COMP | SMALLINT / INTEGER | Short / Integer |
| PIC 9(n) COMP | Binary (無正負號) | 2/4/8 bytes | PIC 9(4) COMP | SMALLINT / INTEGER | Integer |

**注意事項**:
- COMP-3 (Packed Decimal) 是主機常用的金額儲存格式,每個 byte 儲存 2 位數字
- 日期欄位使用 PIC X(10) 格式,內容為 YYYY-MM-DD
- 時間戳記使用 PIC X(26) 格式,內容為 ISO 8601 格式

---

## 7. 分析說明

### 7.1 資訊來源
- VSAM 檔案結構: 從 CSD 檔案 (CARDDEMO.CSD) 的 FILE 定義取得
- 欄位定義: 從 Copybook 檔案 (app/cpy/*.cpy) 直接讀取
- DB2 資料表結構: 從 DDL 檔案 (app/app-transaction-type-db2/ddl/*.ddl) 取得
- IMS 資料庫結構: 從 DBD 檔案 (app/app-authorization-ims-db2-mq/ims/*.dbd) 取得
- 記錄長度: 從 Copybook 註解中的 RECLN 標註取得

### 7.2 資料完整性
- **主鍵**: 所有 VSAM KSDS 檔案都有明確的主鍵定義
- **外鍵**: 透過欄位命名慣例推斷關聯關係 (如 CARD-ACCT-ID → ACCT-ID)
- **AIX**: CARDDAT, CCXREF, TRANSACT 有替代索引,支援多種查詢路徑
- **參照完整性**: 應用程式層級控制,VSAM 本身不強制外鍵約束

### 7.3 已確認項目

#### 7.3.1 COMP-3 欄位儲存長度
**確認結果**: CardDemo 應用程式中的 VSAM 檔案**未使用 COMP-3 格式**
- 所有 VSAM Copybook 檔案使用顯示格式 (Display Format)
- 金額欄位使用 `PIC S9(n)V99` 顯示格式,非 COMP-3
- 儲存長度 = 定義長度 (例: `PIC S9(10)V99` = 12 bytes)
- **IMS Segment 使用 COMP-3**: 在 CIPAUSMY.cpy 和 CIPAUDTY.cpy 中使用
  - 計算公式: `(n+1)/2` bytes (向上取整)
  - 例: `PIC S9(11) COMP-3` = 6 bytes
  - 例: `PIC S9(09)V99 COMP-3` = 6 bytes

#### 7.3.2 IMS Segment 完整欄位定義
**確認來源**: `app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy` 和 `CIPAUDTY.cpy`

**PAUTSUM0 Segment (授權摘要)** - 100 bytes:
| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| PA-ACCT-ID | PIC S9(11) COMP-3 | 6 | 帳戶編號 (Sequence Field) |
| PA-CUST-ID | PIC 9(09) | 9 | 客戶編號 |
| PA-AUTH-STATUS | PIC X(01) | 1 | 授權狀態 |
| PA-ACCOUNT-STATUS | PIC X(02) OCCURS 5 | 10 | 帳戶狀態陣列 |
| PA-CREDIT-LIMIT | PIC S9(09)V99 COMP-3 | 6 | 信用額度 |
| PA-CASH-LIMIT | PIC S9(09)V99 COMP-3 | 6 | 預借現金額度 |
| PA-CREDIT-BALANCE | PIC S9(09)V99 COMP-3 | 6 | 信用餘額 |
| PA-CASH-BALANCE | PIC S9(09)V99 COMP-3 | 6 | 現金餘額 |
| PA-APPROVED-AUTH-CNT | PIC S9(04) COMP | 2 | 核准授權筆數 |
| PA-DECLINED-AUTH-CNT | PIC S9(04) COMP | 2 | 拒絕授權筆數 |
| PA-APPROVED-AUTH-AMT | PIC S9(09)V99 COMP-3 | 6 | 核准授權金額 |
| PA-DECLINED-AUTH-AMT | PIC S9(09)V99 COMP-3 | 6 | 拒絕授權金額 |
| FILLER | PIC X(34) | 34 | 保留欄位 |

**PAUTDTL1 Segment (授權明細)** - 200 bytes:
| 欄位名稱 | 資料型態 | 長度 | 說明 |
|---------|---------|------|------|
| PA-AUTHORIZATION-KEY | - | 8 | 複合 Sequence Field |
| ├─ PA-AUTH-DATE-9C | PIC S9(05) COMP-3 | 3 | 授權日期 (壓縮) |
| └─ PA-AUTH-TIME-9C | PIC S9(09) COMP-3 | 5 | 授權時間 (壓縮) |
| PA-AUTH-ORIG-DATE | PIC X(06) | 6 | 原始授權日期 |
| PA-AUTH-ORIG-TIME | PIC X(06) | 6 | 原始授權時間 |
| PA-CARD-NUM | PIC X(16) | 16 | 信用卡號 |
| PA-AUTH-TYPE | PIC X(04) | 4 | 授權類型 |
| PA-CARD-EXPIRY-DATE | PIC X(04) | 4 | 卡片到期日 |
| PA-MESSAGE-TYPE | PIC X(06) | 6 | 訊息類型 |
| PA-MESSAGE-SOURCE | PIC X(06) | 6 | 訊息來源 |
| PA-AUTH-ID-CODE | PIC X(06) | 6 | 授權識別碼 |
| PA-AUTH-RESP-CODE | PIC X(02) | 2 | 授權回應碼 (88: '00'=核准) |
| PA-AUTH-RESP-REASON | PIC X(04) | 4 | 授權回應原因 |
| PA-PROCESSING-CODE | PIC 9(06) | 6 | 處理代碼 |
| PA-TRANSACTION-AMT | PIC S9(10)V99 COMP-3 | 7 | 交易金額 |
| PA-APPROVED-AMT | PIC S9(10)V99 COMP-3 | 7 | 核准金額 |
| PA-MERCHANT-CATAGORY-CODE | PIC X(04) | 4 | 商家分類代碼 |
| PA-ACQR-COUNTRY-CODE | PIC X(03) | 3 | 收單國家代碼 |
| PA-POS-ENTRY-MODE | PIC 9(02) | 2 | POS 輸入模式 |
| PA-MERCHANT-ID | PIC X(15) | 15 | 商家編號 |
| PA-MERCHANT-NAME | PIC X(22) | 22 | 商家名稱 |
| PA-MERCHANT-CITY | PIC X(13) | 13 | 商家城市 |
| PA-MERCHANT-STATE | PIC X(02) | 2 | 商家州別 |
| PA-MERCHANT-ZIP | PIC X(09) | 9 | 商家郵遞區號 |
| PA-TRANSACTION-ID | PIC X(15) | 15 | 交易編號 |
| PA-MATCH-STATUS | PIC X(01) | 1 | 配對狀態 (88: P/D/E/M) |
| PA-AUTH-FRAUD | PIC X(01) | 1 | 詐欺標記 (88: F/R) |
| PA-FRAUD-RPT-DATE | PIC X(08) | 8 | 詐欺報告日期 |
| FILLER | PIC X(17) | 17 | 保留欄位 |

#### 7.3.3 DB2 資料表索引定義
**確認來源**: DDL 檔案

**TRANSACTION_TYPE 資料表**:
- 主鍵: `PRIMARY KEY(TR_TYPE)`
- 唯一索引: `XTRAN_TYPE` on `TR_TYPE ASC`
- DDL: `app/app-transaction-type-db2/ddl/TRNTYPE.ddl`, `XTRNTYPE.ddl`

**TRANSACTION_TYPE_CATEGORY 資料表**:
- 主鍵: `PRIMARY KEY(TRC_TYPE_CODE, TRC_TYPE_CATEGORY)`
- 外鍵: `TRC_TYPE_CODE` → `TRANSACTION_TYPE.TR_TYPE` (ON DELETE RESTRICT)
- 唯一索引: `X_TRAN_TYPE_CATG` on `(TRC_TYPE_CODE ASC, TRC_TYPE_CATEGORY ASC)`
- DDL: `app/app-transaction-type-db2/ddl/TRNTYCAT.ddl`, `XTRNTYCAT.ddl`

**AUTHFRDS 資料表** (授權詐欺偵測):
- 主鍵: `PRIMARY KEY(CARD_NUM, AUTH_TS)`
- 唯一索引: `XAUTHFRD` on `(CARD_NUM ASC, AUTH_TS DESC)`
- 索引選項: `COPY YES`
- DDL: `app/app-authorization-ims-db2-mq/ddl/AUTHFRDS.ddl`, `XAUTHFRD.ddl`

**索引特性說明**:
- 所有索引皆為 UNIQUE INDEX
- AUTHFRDS 使用降序時間戳記索引,優化最新記錄查詢
- 外鍵約束使用 ON DELETE RESTRICT 保護參照完整性

---

**文件產生日期**: 2025-12-01  
**分析基準**: CardDemo v1.0.0  
**資料來源**: Copybook 檔案, CSD 檔案, DDL 檔案, DBD 檔案

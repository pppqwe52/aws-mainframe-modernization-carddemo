### 4.2 流程規格 (Process Specifications)

#### P-Spec 1.1: 檢查通訊區長度
- **輸入**: EIBCALEN (通訊區長度)
- **輸出**: 處理路徑決策
- **處理邏輯**:
  ```
  IF EIBCALEN = 0 THEN
      執行初始化流程
  ELSE
      執行按鍵處理流程
  END-IF
  ```
- **業務規則**: BC-002

#### P-Spec 1.5: 驗證使用者ID欄位
- **輸入**: USERIDI (使用者ID輸入)
- **輸出**: 驗證結果、錯誤訊息
- **處理邏輯**:
  ```
  IF USERIDI = SPACES OR USERIDI = LOW-VALUES THEN
      SET WS-ERR-FLG = 'Y'
      SET WS-MESSAGE = 'Please enter User ID ...'
      SET CURSOR TO USERIDL
      執行發送登入畫面
  END-IF
  ```
- **業務規則**: VR-001

#### P-Spec 1.6: 驗證密碼欄位
- **輸入**: PASSWDI (密碼輸入)
- **輸出**: 驗證結果、錯誤訊息
- **處理邏輯**:
  ```
  IF PASSWDI = SPACES OR PASSWDI = LOW-VALUES THEN
      SET WS-ERR-FLG = 'Y'
      SET WS-MESSAGE = 'Please enter Password ...'
      SET CURSOR TO PASSWDL
      執行發送登入畫面
  END-IF
  ```
- **業務規則**: VR-002

#### P-Spec 1.7: 轉換為大寫
- **輸入**: USERIDI, PASSWDI
- **輸出**: WS-USER-ID, WS-USER-PWD, CDEMO-USER-ID
- **處理邏輯**:
  ```
  WS-USER-ID = FUNCTION UPPER-CASE(USERIDI)
  CDEMO-USER-ID = WS-USER-ID
  WS-USER-PWD = FUNCTION UPPER-CASE(PASSWDI)
  ```
- **業務規則**: VR-005

#### P-Spec 2.1: 執行CICS READ命令
- **輸入**: WS-USER-ID
- **輸出**: SEC-USER-DATA, WS-RESP-CD, WS-REAS-CD
- **處理邏輯**:
  ```
  EXEC CICS READ
       DATASET   (WS-USRSEC-FILE)
       INTO      (SEC-USER-DATA)
       LENGTH    (LENGTH OF SEC-USER-DATA)
       RIDFLD    (WS-USER-ID)
       KEYLENGTH (LENGTH OF WS-USER-ID)
       RESP      (WS-RESP-CD)
       RESP2     (WS-REAS-CD)
  END-EXEC
  ```
- **資料來源**: D1 USRSEC

#### P-Spec 3.1: 比對密碼
- **輸入**: SEC-USR-PWD, WS-USER-PWD
- **輸出**: 比對結果
- **處理邏輯**:
  ```
  IF SEC-USR-PWD = WS-USER-PWD THEN
      密碼正確，繼續處理
  ELSE
      SET WS-MESSAGE = 'Wrong Password. Try again ...'
      SET CURSOR TO PASSWDL
      執行發送登入畫面
  END-IF
  ```
- **業務規則**: VR-004

#### P-Spec 3.2: 設定COMMAREA
- **輸入**: WS-TRANID, WS-PGMNAME, WS-USER-ID, SEC-USR-TYPE
- **輸出**: CARDDEMO-COMMAREA
- **處理邏輯**:
  ```
  MOVE WS-TRANID    TO CDEMO-FROM-TRANID
  MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
  MOVE WS-USER-ID   TO CDEMO-USER-ID
  MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE
  MOVE ZEROS        TO CDEMO-PGM-CONTEXT
  ```

#### P-Spec 3.3: 判斷使用者類型
- **輸入**: CDEMO-USER-TYPE
- **輸出**: XCTL目標程式
- **處理邏輯**:
  ```
  IF CDEMO-USRTYP-ADMIN THEN
      EXEC CICS XCTL
           PROGRAM ('COADM01C')
           COMMAREA(CARDDEMO-COMMAREA)
      END-EXEC
  ELSE
      EXEC CICS XCTL
           PROGRAM ('COMEN01C')
           COMMAREA(CARDDEMO-COMMAREA)
      END-EXEC
  END-IF
  ```
- **業務規則**: AR-001, AR-002

---

## 5. 資料字典 (Data Dictionary)

### 5.1 工作儲存區欄位

| 欄位名稱 | 別名 | 描述 | 資料型態 | 長度 | 格式 | 有效值 | 預設值 | 允許空值 | 來源 | 使用 |
|---------|-----|------|---------|-----|------|-------|-------|---------|-----|------|
| WS-PGMNAME | - | 程式名稱 | PIC X | 8 | 文字 | - | 'COSGN00C' | 否 | 常數 | 所有段落 |
| WS-TRANID | - | 交易代碼 | PIC X | 4 | 文字 | - | 'CC00' | 否 | 常數 | 所有段落 |
| WS-MESSAGE | - | 訊息內容 | PIC X | 80 | 文字 | - | SPACES | 是 | 程式邏輯 | 錯誤處理 |
| WS-USRSEC-FILE | - | 使用者檔案名稱 | PIC X | 8 | 文字 | - | 'USRSEC  ' | 否 | 常數 | 檔案讀取 |
| WS-ERR-FLG | - | 錯誤旗標 | PIC X | 1 | 文字 | Y/N | 'N' | 否 | 程式邏輯 | 錯誤控制 |
| WS-RESP-CD | - | CICS回應碼 | PIC S9(09) COMP | 4 | 二進位 | - | 0 | 否 | CICS | 錯誤檢查 |
| WS-REAS-CD | - | CICS原因碼 | PIC S9(09) COMP | 4 | 二進位 | - | 0 | 否 | CICS | 錯誤檢查 |
| WS-USER-ID | - | 使用者ID | PIC X | 8 | 文字 | - | - | 否 | 畫面輸入 | 檔案鍵值 |
| WS-USER-PWD | - | 使用者密碼 | PIC X | 8 | 文字 | - | - | 否 | 畫面輸入 | 密碼驗證 |

### 5.2 USRSEC檔案結構 (SEC-USER-DATA)

| 欄位名稱 | 描述 | 資料型態 | 長度 | 位置 | 鍵值 | 索引 | 驗證規則 |
|---------|------|---------|-----|------|------|------|---------|
| SEC-USR-ID | 使用者ID | PIC X | 8 | 1-8 | 主鍵 | 是 | 必填、唯一 |
| SEC-USR-FNAME | 使用者名字 | PIC X | 20 | 9-28 | - | 否 | - |
| SEC-USR-LNAME | 使用者姓氏 | PIC X | 20 | 29-48 | - | 否 | - |
| SEC-USR-PWD | 使用者密碼 | PIC X | 8 | 49-56 | - | 否 | 必填 |
| SEC-USR-TYPE | 使用者類型 | PIC X | 1 | 57 | - | 否 | 'A'=管理員, 'U'=一般使用者 |
| SEC-USR-FILLER | 填充欄位 | PIC X | 23 | 58-80 | - | 否 | - |

**記錄長度**: 80 bytes  
**檔案類型**: VSAM KSDS  
**鍵值長度**: 8 bytes  
**鍵值位置**: 1

### 5.3 畫面欄位 (COSGN0AI/COSGN0AO)

| 欄位名稱 | 描述 | 輸入/輸出 | 資料型態 | 長度 | 屬性 | 驗證規則 |
|---------|------|----------|---------|-----|------|---------|
| TRNNAMEI/O | 交易名稱 | 輸出 | PIC X | 4 | 保護 | - |
| TITLE01I/O | 標題1 | 輸出 | PIC X | 40 | 保護 | - |
| CURDATEI/O | 當前日期 | 輸出 | PIC X | 8 | 保護 | MM/DD/YY |
| PGMNAMEI/O | 程式名稱 | 輸出 | PIC X | 8 | 保護 | - |
| TITLE02I/O | 標題2 | 輸出 | PIC X | 40 | 保護 | - |
| CURTIMEI/O | 當前時間 | 輸出 | PIC X | 9 | 保護 | HH:MM:SS |
| APPLIDI/O | 應用程式ID | 輸出 | PIC X | 8 | 保護 | - |
| SYSIDI/O | 系統ID | 輸出 | PIC X | 8 | 保護 | - |
| USERIDI/O | 使用者ID | 輸入/輸出 | PIC X | 8 | 可輸入 | 必填 |
| PASSWDI/O | 密碼 | 輸入/輸出 | PIC X | 8 | 可輸入/隱藏 | 必填 |
| ERRMSGI/O | 錯誤訊息 | 輸出 | PIC X | 78 | 保護 | - |

### 5.4 COMMAREA結構 (CARDDEMO-COMMAREA)

| 欄位名稱 | 描述 | 資料型態 | 長度 | 用途 |
|---------|------|---------|-----|------|
| CDEMO-FROM-TRANID | 來源交易ID | PIC X | 4 | 追蹤來源 |
| CDEMO-FROM-PROGRAM | 來源程式名稱 | PIC X | 8 | 追蹤來源 |
| CDEMO-USER-ID | 使用者ID | PIC X | 8 | 會話管理 |
| CDEMO-USER-TYPE | 使用者類型 | PIC X | 1 | 授權控制 |
| CDEMO-PGM-CONTEXT | 程式環境 | PIC 9 | - | 狀態管理 |

---

## 6. 狀態轉換圖 (State Transition Diagram)

### 6.1 使用者會話狀態

```plantuml
@startuml
[*] --> 未登入

未登入 --> 輸入中 : 顯示登入畫面\n(EIBCALEN=0)

輸入中 --> 驗證中 : 按ENTER鍵\n(輸入ID和密碼)

輸入中 --> 結束 : 按PF3鍵

輸入中 --> 輸入中 : 按其他鍵\n(顯示錯誤訊息)

驗證中 --> 輸入中 : 欄位驗證失敗\n(ID或密碼為空)

驗證中 --> 檔案查詢中 : 欄位驗證成功

檔案查詢中 --> 輸入中 : 使用者不存在\n(RESP=13)

檔案查詢中 --> 輸入中 : 系統錯誤\n(RESP<>0,13)

檔案查詢中 --> 密碼驗證中 : 使用者存在\n(RESP=0)

密碼驗證中 --> 輸入中 : 密碼錯誤

密碼驗證中 --> 已認證 : 密碼正確

已認證 --> 管理員會話 : 使用者類型='A'\n(XCTL COADM01C)

已認證 --> 一般使用者會話 : 使用者類型<>'A'\n(XCTL COMEN01C)

結束 --> [*] : 顯示感謝訊息

@enduml
```

### 6.2 狀態轉換表

| 當前狀態 | 事件 | 條件 | 動作 | 下一狀態 |
|---------|-----|------|------|---------|
| 未登入 | 啟動交易 | EIBCALEN=0 | 初始化畫面、發送登入畫面 | 輸入中 |
| 輸入中 | 按ENTER鍵 | 有輸入資料 | 接收畫面、驗證欄位 | 驗證中 |
| 輸入中 | 按PF3鍵 | - | 顯示感謝訊息 | 結束 |
| 輸入中 | 按其他鍵 | - | 顯示錯誤訊息 | 輸入中 |
| 驗證中 | 欄位檢查 | ID或密碼為空 | 顯示錯誤訊息、設定游標 | 輸入中 |
| 驗證中 | 欄位檢查 | ID和密碼都有值 | 轉換大寫、讀取檔案 | 檔案查詢中 |
| 檔案查詢中 | 檔案讀取 | RESP=0 | 取得使用者資料 | 密碼驗證中 |
| 檔案查詢中 | 檔案讀取 | RESP=13 | 顯示使用者不存在 | 輸入中 |
| 檔案查詢中 | 檔案讀取 | RESP=其他 | 顯示系統錯誤 | 輸入中 |
| 密碼驗證中 | 密碼比對 | 密碼相符 | 設定COMMAREA | 已認證 |
| 密碼驗證中 | 密碼比對 | 密碼不符 | 顯示密碼錯誤 | 輸入中 |
| 已認證 | 類型判斷 | 類型='A' | XCTL至COADM01C | 管理員會話 |
| 已認證 | 類型判斷 | 類型<>'A' | XCTL至COMEN01C | 一般使用者會話 |

---

## 7. 實體關聯圖 (Entity-Relationship Diagram)

### 7.1 邏輯ERD

```plantuml
@startuml
entity "使用者\n(User)" as USER {
  * SEC-USR-ID : CHAR(8) <<PK>>
  --
  SEC-USR-FNAME : CHAR(20)
  SEC-USR-LNAME : CHAR(20)
  SEC-USR-PWD : CHAR(8)
  SEC-USR-TYPE : CHAR(1)
}

entity "會話\n(Session)" as SESSION {
  * SESSION-ID : CHAR(16) <<PK>>
  --
  * USER-ID : CHAR(8) <<FK>>
  FROM-TRANID : CHAR(4)
  FROM-PROGRAM : CHAR(8)
  USER-TYPE : CHAR(1)
  PGM-CONTEXT : NUM
  LOGIN-TIME : TIMESTAMP
}

USER ||--o{ SESSION : "建立"

note right of USER
  使用者類型:
  'A' = 管理員
  'U' = 一般使用者
end note

note right of SESSION
  會話資料儲存在
  COMMAREA中
end note

@enduml
```

### 7.2 實體說明

#### 實體: 使用者 (User)
- **實體名稱**: 使用者
- **主鍵**: SEC-USR-ID
- **屬性**:
  - SEC-USR-ID: 使用者識別碼
  - SEC-USR-FNAME: 使用者名字
  - SEC-USR-LNAME: 使用者姓氏
  - SEC-USR-PWD: 使用者密碼
  - SEC-USR-TYPE: 使用者類型 ('A'=管理員, 'U'=一般使用者)
- **關聯**: 一個使用者可以建立多個會話
- **業務規則**:
  - 使用者ID必須唯一
  - 密碼必須設定
  - 使用者類型決定可存取的功能

#### 實體: 會話 (Session)
- **實體名稱**: 會話
- **主鍵**: SESSION-ID (概念性，實際儲存在COMMAREA)
- **外鍵**: USER-ID (參照使用者)
- **屬性**:
  - USER-ID: 使用者識別碼
  - FROM-TRANID: 來源交易代碼
  - FROM-PROGRAM: 來源程式名稱
  - USER-TYPE: 使用者類型
  - PGM-CONTEXT: 程式環境
- **關聯**: 每個會話屬於一個使用者
- **業務規則**:
  - 會話資料在COMMAREA中傳遞
  - 會話在XCTL時保持
  - 會話在RETURN時結束

---

## 8. 程式結構圖 (Program Structure Chart)

```
                    COSGN00C
                    (主程式)
                        │
        ┌───────────────┼───────────────┐
        │               │               │
   MAIN-PARA    PROCESS-ENTER-KEY  SEND-SIGNON-SCREEN
        │               │               │
        │               │               └─ POPULATE-HEADER-INFO
        │               │
        │               ├─ READ-USER-SEC-FILE
        │               │
        │               └─ SEND-SIGNON-SCREEN
        │                   └─ POPULATE-HEADER-INFO
        │
        └─ SEND-PLAIN-TEXT
```

### 8.1 模組說明

#### 模組: MAIN-PARA
- **功能**: 主控制邏輯
- **呼叫**: PROCESS-ENTER-KEY, SEND-SIGNON-SCREEN, SEND-PLAIN-TEXT
- **資料耦合**: EIBCALEN, EIBAID, WS-MESSAGE
- **控制耦合**: WS-ERR-FLG
- **內聚性**: 循序內聚 (Sequential Cohesion)

#### 模組: PROCESS-ENTER-KEY
- **功能**: 處理ENTER鍵輸入
- **呼叫**: READ-USER-SEC-FILE, SEND-SIGNON-SCREEN
- **資料耦合**: USERIDI, PASSWDI, WS-USER-ID, WS-USER-PWD
- **控制耦合**: WS-ERR-FLG
- **內聚性**: 功能內聚 (Functional Cohesion)

#### 模組: READ-USER-SEC-FILE
- **功能**: 讀取使用者安全檔案並驗證
- **呼叫**: SEND-SIGNON-SCREEN, XCTL (COADM01C/COMEN01C)
- **資料耦合**: WS-USER-ID, WS-USER-PWD, SEC-USER-DATA
- **控制耦合**: WS-RESP-CD
- **內聚性**: 功能內聚 (Functional Cohesion)

#### 模組: SEND-SIGNON-SCREEN
- **功能**: 發送登入畫面
- **呼叫**: POPULATE-HEADER-INFO
- **資料耦合**: COSGN0AO, WS-MESSAGE
- **控制耦合**: 無
- **內聚性**: 功能內聚 (Functional Cohesion)

#### 模組: POPULATE-HEADER-INFO
- **功能**: 填充畫面標題資訊
- **呼叫**: 無
- **資料耦合**: COSGN0AO, WS-CURDATE-DATA
- **控制耦合**: 無
- **內聚性**: 功能內聚 (Functional Cohesion)

#### 模組: SEND-PLAIN-TEXT
- **功能**: 發送純文字訊息
- **呼叫**: 無
- **資料耦合**: WS-MESSAGE
- **控制耦合**: 無
- **內聚性**: 功能內聚 (Functional Cohesion)

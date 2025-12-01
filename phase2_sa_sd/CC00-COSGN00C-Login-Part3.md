## 9. 資料來源分析 (Data Source Analysis)

### 9.1 內部資料來源

#### VSAM檔案: USRSEC (使用者安全檔案)

| 屬性 | 值 |
|-----|---|
| **來源名稱** | USRSEC |
| **來源類型** | VSAM KSDS |
| **資料格式** | 固定長度記錄 (FB) |
| **記錄長度** | 80 bytes |
| **更新頻率** | 按需更新 (使用者管理時) |
| **資料量** | 小型 (< 10,000筆) |
| **保留期限** | 永久 |
| **存取方法** | 隨機讀取 (CICS READ) |
| **安全需求** | 高 (包含密碼資訊) |
| **資料品質規則** | - 使用者ID必須唯一<br>- 密碼必須設定<br>- 使用者類型必須為'A'或'U' |
| **來源系統** | CardDemo應用程式 |

**存取模式**:
- 讀取: COSGN00C (登入驗證)
- 寫入: COUSR01C (新增使用者)
- 更新: COUSR02C (更新使用者)
- 刪除: COUSR03C (刪除使用者)

**鍵值結構**:
- 主鍵: SEC-USR-ID (位置1-8, 長度8)
- 無替代索引

### 9.2 資料血緣 (Data Lineage)

```
┌─────────────────┐
│  使用者輸入      │
│  (終端機)        │
└────────┬────────┘
         │
         │ 使用者ID、密碼
         ↓
┌─────────────────┐
│  COSGN00C       │
│  (登入程式)      │
└────────┬────────┘
         │
         │ 轉換為大寫
         ↓
┌─────────────────┐
│  USRSEC檔案     │
│  (使用者資料)    │
└────────┬────────┘
         │
         │ 使用者資料
         ↓
┌─────────────────┐
│  COMMAREA       │
│  (會話資料)      │
└────────┬────────┘
         │
         │ 傳遞至下一程式
         ↓
┌─────────────────┐
│  COMEN01C /     │
│  COADM01C       │
│  (選單程式)      │
└─────────────────┘
```

### 9.3 來源到目標對應

| 來源欄位 | 來源系統 | 轉換邏輯 | 目標欄位 | 目標系統 |
|---------|---------|---------|---------|---------|
| USERIDI | 畫面輸入 | UPPER-CASE | WS-USER-ID | 工作儲存區 |
| USERIDI | 畫面輸入 | UPPER-CASE | CDEMO-USER-ID | COMMAREA |
| PASSWDI | 畫面輸入 | UPPER-CASE | WS-USER-PWD | 工作儲存區 |
| SEC-USR-ID | USRSEC檔案 | 無 | - | - |
| SEC-USR-PWD | USRSEC檔案 | 無 | - | 密碼比對 |
| SEC-USR-TYPE | USRSEC檔案 | 無 | CDEMO-USER-TYPE | COMMAREA |
| WS-TRANID | 常數 | 無 | CDEMO-FROM-TRANID | COMMAREA |
| WS-PGMNAME | 常數 | 無 | CDEMO-FROM-PROGRAM | COMMAREA |

---

## 10. 介面規格 (Interface Specifications)

### 10.1 使用者介面 - BMS畫面

#### 畫面: COSGN0A (登入畫面)

**畫面配置**:
```
┌────────────────────────────────────────────────────────────────────────────┐
│ CC00                    AWS Mainframe Modernization                        │
│                         Credit Card Demo Application                       │
│ COSGN00C                                                    12/01/25       │
│                                                             14:49:47       │
│                                                                            │
│                                                                            │
│                         Sign On                                            │
│                                                                            │
│                                                                            │
│                    Userid  . . . : ________                                │
│                    Password  . . : ________                                │
│                                                                            │
│                                                                            │
│                                                                            │
│                                                                            │
│ APPLID: CICS001    SYSID: CICS001                                         │
│                                                                            │
│ __________________________________________________________________________ │
│                                                                            │
│ F3=Exit                                                                    │
└────────────────────────────────────────────────────────────────────────────┘
```

**欄位規格**:

| 欄位名稱 | 行 | 列 | 長度 | 類型 | 屬性 | 初始值 | 驗證規則 | 錯誤訊息 |
|---------|---|---|-----|------|------|-------|---------|---------|
| TRNNAMEO | 1 | 2 | 4 | 輸出 | PROT | 'CC00' | - | - |
| TITLE01O | 1 | 25 | 40 | 輸出 | PROT | 標題1 | - | - |
| TITLE02O | 2 | 25 | 40 | 輸出 | PROT | 標題2 | - | - |
| PGMNAMEO | 3 | 2 | 8 | 輸出 | PROT | 'COSGN00C' | - | - |
| CURDATEO | 3 | 61 | 8 | 輸出 | PROT | MM/DD/YY | - | - |
| CURTIMEO | 4 | 61 | 9 | 輸出 | PROT | HH:MM:SS | - | - |
| USERIDI | 10 | 37 | 8 | 輸入 | UNPROT | - | 必填 | "Please enter User ID" |
| PASSWDI | 11 | 37 | 8 | 輸入 | UNPROT,DARK | - | 必填 | "Please enter Password" |
| APPLIDO | 16 | 10 | 8 | 輸出 | PROT | APPLID | - | - |
| SYSIDO | 16 | 27 | 8 | 輸出 | PROT | SYSID | - | - |
| ERRMSGO | 18 | 2 | 78 | 輸出 | PROT,BRT | - | - | - |

**導航流程**:
- 初始游標位置: USERIDI
- Tab順序: USERIDI → PASSWDI
- Enter鍵: 提交登入
- PF3鍵: 結束應用程式
- 其他鍵: 顯示錯誤訊息

**錯誤訊息**:
| 訊息代碼 | 訊息內容 | 顯示條件 |
|---------|---------|---------|
| ERR-001 | "Please enter User ID ..." | 使用者ID為空 |
| ERR-002 | "Please enter Password ..." | 密碼為空 |
| ERR-003 | "User not found. Try again ..." | 使用者不存在 |
| ERR-004 | "Wrong Password. Try again ..." | 密碼錯誤 |
| ERR-005 | "Unable to verify the User ..." | 系統錯誤 |
| ERR-006 | "Invalid key pressed ..." | 無效按鍵 |

### 10.2 程式介面 - CICS命令

#### CICS RECEIVE MAP
```cobol
EXEC CICS RECEIVE
     MAP('COSGN0A')
     MAPSET('COSGN00')
     RESP(WS-RESP-CD)
     RESP2(WS-REAS-CD)
END-EXEC
```
- **功能**: 接收使用者輸入的畫面資料
- **輸入**: 無
- **輸出**: COSGN0AI (畫面輸入區)
- **回應碼**: WS-RESP-CD, WS-REAS-CD
- **錯誤處理**: 檢查RESP-CD

#### CICS SEND MAP
```cobol
EXEC CICS SEND
     MAP('COSGN0A')
     MAPSET('COSGN00')
     FROM(COSGN0AO)
     ERASE
     CURSOR
END-EXEC
```
- **功能**: 發送登入畫面至終端機
- **輸入**: COSGN0AO (畫面輸出區)
- **輸出**: 無
- **選項**: ERASE (清除畫面), CURSOR (自動定位游標)
- **錯誤處理**: 無需檢查

#### CICS SEND TEXT
```cobol
EXEC CICS SEND TEXT
     FROM(WS-MESSAGE)
     LENGTH(LENGTH OF WS-MESSAGE)
     ERASE
     FREEKB
END-EXEC
```
- **功能**: 發送純文字訊息
- **輸入**: WS-MESSAGE
- **輸出**: 無
- **選項**: ERASE (清除畫面), FREEKB (釋放鍵盤)
- **錯誤處理**: 無需檢查

### 10.3 檔案介面 - VSAM I/O

#### CICS READ (USRSEC)
```cobol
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
- **功能**: 讀取使用者安全資料
- **檔案**: USRSEC
- **存取方法**: 隨機讀取 (Random Read)
- **鍵值**: WS-USER-ID (8 bytes)
- **記錄格式**: SEC-USER-DATA (80 bytes)
- **回應碼**:
  - 0: 成功
  - 13 (NOTFND): 記錄不存在
  - 其他: 系統錯誤
- **錯誤處理**: 檢查RESP-CD並顯示對應錯誤訊息

### 10.4 程式轉移介面 - XCTL

#### XCTL至COADM01C (管理員選單)
```cobol
EXEC CICS XCTL
     PROGRAM ('COADM01C')
     COMMAREA(CARDDEMO-COMMAREA)
END-EXEC
```
- **條件**: CDEMO-USRTYP-ADMIN = TRUE
- **COMMAREA**: CARDDEMO-COMMAREA
- **COMMAREA長度**: LENGTH OF CARDDEMO-COMMAREA
- **傳遞資料**:
  - CDEMO-FROM-TRANID: 'CC00'
  - CDEMO-FROM-PROGRAM: 'COSGN00C'
  - CDEMO-USER-ID: 使用者ID
  - CDEMO-USER-TYPE: 'A'
  - CDEMO-PGM-CONTEXT: 0

#### XCTL至COMEN01C (主選單)
```cobol
EXEC CICS XCTL
     PROGRAM ('COMEN01C')
     COMMAREA(CARDDEMO-COMMAREA)
END-EXEC
```
- **條件**: CDEMO-USRTYP-ADMIN = FALSE
- **COMMAREA**: CARDDEMO-COMMAREA
- **COMMAREA長度**: LENGTH OF CARDDEMO-COMMAREA
- **傳遞資料**:
  - CDEMO-FROM-TRANID: 'CC00'
  - CDEMO-FROM-PROGRAM: 'COSGN00C'
  - CDEMO-USER-ID: 使用者ID
  - CDEMO-USER-TYPE: 'U'
  - CDEMO-PGM-CONTEXT: 0

### 10.5 系統介面

#### CICS ASSIGN (APPLID)
```cobol
EXEC CICS ASSIGN
     APPLID(APPLIDO OF COSGN0AO)
END-EXEC
```
- **功能**: 取得CICS應用程式ID
- **輸出**: APPLIDO (8 bytes)

#### CICS ASSIGN (SYSID)
```cobol
EXEC CICS ASSIGN
     SYSID(SYSIDO OF COSGN0AO)
END-EXEC
```
- **功能**: 取得CICS系統ID
- **輸出**: SYSIDO (8 bytes)

#### FUNCTION CURRENT-DATE
```cobol
MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA
```
- **功能**: 取得當前日期時間
- **輸出**: WS-CURDATE-DATA (21 bytes)
- **格式**: YYYYMMDDHHMMSSTHHMM

---

## 11. 控制流程分析 (Control Flow Analysis)

### 11.1 主控制流程圖

```
開始 (MAIN-PARA)
    │
    ├─ 初始化
    │   ├─ SET ERR-FLG-OFF
    │   ├─ MOVE SPACES TO WS-MESSAGE
    │   └─ MOVE SPACES TO ERRMSGO
    │
    ├─ 檢查EIBCALEN
    │   │
    │   ├─ = 0 ──┐
    │   │         ├─ MOVE LOW-VALUES TO COSGN0AO
    │   │         ├─ MOVE -1 TO USERIDL
    │   │         └─ PERFORM SEND-SIGNON-SCREEN
    │   │
    │   └─ > 0 ──┐
    │             │
    │             ├─ EVALUATE EIBAID
    │             │   │
    │             │   ├─ DFHENTER ──► PERFORM PROCESS-ENTER-KEY
    │             │   │
    │             │   ├─ DFHPF3 ────┐
    │             │   │              ├─ MOVE 感謝訊息 TO WS-MESSAGE
    │             │   │              └─ PERFORM SEND-PLAIN-TEXT
    │             │   │
    │             │   └─ OTHER ─────┐
    │             │                  ├─ MOVE 'Y' TO WS-ERR-FLG
    │             │                  ├─ MOVE 無效按鍵訊息 TO WS-MESSAGE
    │             │                  └─ PERFORM SEND-SIGNON-SCREEN
    │             │
    │             └─ END-EVALUATE
    │
    └─ EXEC CICS RETURN
        TRANSID (WS-TRANID)
        COMMAREA (CARDDEMO-COMMAREA)
    │
結束
```

### 11.2 PROCESS-ENTER-KEY流程圖

```
開始 (PROCESS-ENTER-KEY)
    │
    ├─ EXEC CICS RECEIVE MAP
    │
    ├─ EVALUATE TRUE
    │   │
    │   ├─ USERIDI = SPACES OR LOW-VALUES ──┐
    │   │                                    ├─ MOVE 'Y' TO WS-ERR-FLG
    │   │                                    ├─ MOVE 錯誤訊息 TO WS-MESSAGE
    │   │                                    ├─ MOVE -1 TO USERIDL
    │   │                                    └─ PERFORM SEND-SIGNON-SCREEN
    │   │
    │   ├─ PASSWDI = SPACES OR LOW-VALUES ──┐
    │   │                                    ├─ MOVE 'Y' TO WS-ERR-FLG
    │   │                                    ├─ MOVE 錯誤訊息 TO WS-MESSAGE
    │   │                                    ├─ MOVE -1 TO PASSWDL
    │   │                                    └─ PERFORM SEND-SIGNON-SCREEN
    │   │
    │   └─ OTHER ──► CONTINUE
    │
    ├─ MOVE FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID, CDEMO-USER-ID
    │
    ├─ MOVE FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD
    │
    └─ IF NOT ERR-FLG-ON
        └─ PERFORM READ-USER-SEC-FILE
    │
結束
```

### 11.3 READ-USER-SEC-FILE流程圖

```
開始 (READ-USER-SEC-FILE)
    │
    ├─ EXEC CICS READ
    │   DATASET (WS-USRSEC-FILE)
    │   INTO (SEC-USER-DATA)
    │   RIDFLD (WS-USER-ID)
    │
    └─ EVALUATE WS-RESP-CD
        │
        ├─ WHEN 0 (成功) ──┐
        │                   │
        │                   ├─ IF SEC-USR-PWD = WS-USER-PWD
        │                   │   │
        │                   │   ├─ TRUE ──┐
        │                   │   │          ├─ MOVE WS-TRANID TO CDEMO-FROM-TRANID
        │                   │   │          ├─ MOVE WS-PGMNAME TO CDEMO-FROM-PROGRAM
        │                   │   │          ├─ MOVE WS-USER-ID TO CDEMO-USER-ID
        │                   │   │          ├─ MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE
        │                   │   │          ├─ MOVE ZEROS TO CDEMO-PGM-CONTEXT
        │                   │   │          │
        │                   │   │          └─ IF CDEMO-USRTYP-ADMIN
        │                   │   │              │
        │                   │   │              ├─ TRUE ──► EXEC CICS XCTL
        │                   │   │              │           PROGRAM ('COADM01C')
        │                   │   │              │
        │                   │   │              └─ FALSE ─► EXEC CICS XCTL
        │                   │   │                          PROGRAM ('COMEN01C')
        │                   │   │
        │                   │   └─ FALSE ─┐
        │                   │              ├─ MOVE 密碼錯誤訊息 TO WS-MESSAGE
        │                   │              ├─ MOVE -1 TO PASSWDL
        │                   │              └─ PERFORM SEND-SIGNON-SCREEN
        │                   │
        │                   └─ END-IF
        │
        ├─ WHEN 13 (NOTFND) ──┐
        │                      ├─ MOVE 'Y' TO WS-ERR-FLG
        │                      ├─ MOVE 使用者不存在訊息 TO WS-MESSAGE
        │                      ├─ MOVE -1 TO USERIDL
        │                      └─ PERFORM SEND-SIGNON-SCREEN
        │
        └─ WHEN OTHER ─────────┐
                               ├─ MOVE 'Y' TO WS-ERR-FLG
                               ├─ MOVE 系統錯誤訊息 TO WS-MESSAGE
                               ├─ MOVE -1 TO USERIDL
                               └─ PERFORM SEND-SIGNON-SCREEN
    │
結束
```

### 11.4 錯誤處理流程

```
錯誤發生
    │
    ├─ 設定錯誤旗標
    │   └─ MOVE 'Y' TO WS-ERR-FLG
    │
    ├─ 設定錯誤訊息
    │   └─ MOVE 錯誤訊息 TO WS-MESSAGE
    │
    ├─ 設定游標位置
    │   ├─ 使用者ID錯誤 ──► MOVE -1 TO USERIDL
    │   └─ 密碼錯誤 ──────► MOVE -1 TO PASSWDL
    │
    └─ 重新顯示畫面
        └─ PERFORM SEND-SIGNON-SCREEN
```

### 11.5 決策樹

```
EIBCALEN檢查
├─ = 0
│  └─ 初始化並顯示登入畫面
│
└─ > 0
   └─ 按鍵檢查
      ├─ ENTER
      │  └─ 欄位驗證
      │     ├─ 使用者ID為空
      │     │  └─ 顯示錯誤訊息
      │     │
      │     ├─ 密碼為空
      │     │  └─ 顯示錯誤訊息
      │     │
      │     └─ 欄位都有值
      │        └─ 檔案讀取
      │           ├─ 使用者不存在 (RESP=13)
      │           │  └─ 顯示錯誤訊息
      │           │
      │           ├─ 系統錯誤 (RESP<>0,13)
      │           │  └─ 顯示錯誤訊息
      │           │
      │           └─ 讀取成功 (RESP=0)
      │              └─ 密碼比對
      │                 ├─ 密碼錯誤
      │                 │  └─ 顯示錯誤訊息
      │                 │
      │                 └─ 密碼正確
      │                    └─ 使用者類型判斷
      │                       ├─ 管理員 (TYPE='A')
      │                       │  └─ XCTL至COADM01C
      │                       │
      │                       └─ 一般使用者 (TYPE<>'A')
      │                          └─ XCTL至COMEN01C
      │
      ├─ PF3
      │  └─ 顯示感謝訊息並結束
      │
      └─ 其他按鍵
         └─ 顯示無效按鍵錯誤訊息
```

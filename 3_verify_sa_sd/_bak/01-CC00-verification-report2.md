# SA/SD規格書驗證報告

## 程式資訊
- **程式名稱**: COSGN00C
- **交易代碼**: CC00
- **功能**: 使用者登入驗證
- **規格書**: 01-CC00-online-function-spec.md
- **驗證日期**: 2025-12-08

---

## 程式碼掃描結果

### CICS命令清單
| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RETURN | Line 99 | EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(...) |
| CICS命令 | RECEIVE MAP | Line 111 | EXEC CICS RECEIVE MAP('COSGN0A') MAPSET('COSGN00') |
| CICS命令 | SEND MAP | Line 157 | EXEC CICS SEND MAP('COSGN0A') MAPSET('COSGN00') |
| CICS命令 | SEND TEXT | Line 168 | EXEC CICS SEND TEXT FROM(WS-MESSAGE) |
| CICS命令 | RETURN | Line 174 | EXEC CICS RETURN |
| CICS命令 | ASSIGN APPLID | Line 197 | EXEC CICS ASSIGN APPLID(...) |
| CICS命令 | ASSIGN SYSID | Line 201 | EXEC CICS ASSIGN SYSID(...) |
| CICS命令 | READ | Line 209 | EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) |
| CICS命令 | XCTL | Line 224 | EXEC CICS XCTL PROGRAM('COADM01C') |
| CICS命令 | XCTL | Line 229 | EXEC CICS XCTL PROGRAM('COMEN01C') |

### Copybook清單
| 行號 | Copybook名稱 | 用途 |
|------|-------------|------|
| Line 49 | COCOM01Y | COMMAREA結構 |
| Line 51 | COSGN00 | BMS Map定義 |
| Line 53 | COTTL01Y | 標題資料 |
| Line 54 | CSDAT01Y | 日期/時間資料 |
| Line 55 | CSMSG01Y | 訊息定義 |
| Line 56 | CSUSR01Y | 使用者記錄結構 |
| Line 58 | DFHAID | CICS AID鍵定義 |
| Line 59 | DFHBMSCA | CICS BMS屬性 |

### 檔案存取
| 行號 | 檔案名稱 | 操作 | 內容 |
|------|---------|------|------|
| Line 209 | USRSEC | READ | EXEC CICS READ DATASET(WS-USRSEC-FILE) |

### 主要判斷邏輯
| 行號 | 類型 | 條件 |
|------|------|------|
| Line 82 | IF | IF EIBCALEN = 0 |
| Line 87 | EVALUATE | EVALUATE EIBAID |
| Line 118 | EVALUATE | EVALUATE TRUE (檢查輸入欄位) |
| Line 219 | EVALUATE | EVALUATE WS-RESP-CD (檔案讀取結果) |
| Line 221 | IF | IF SEC-USR-PWD = WS-USER-PWD (密碼比對) |
| Line 227 | IF | IF CDEMO-USRTYP-ADMIN (使用者類型判斷) |

---

## 驗證結果總表

| 檢核類型 | 項目數 | 狀態 |
|---------|-------|------|
| 遺漏檢查 | 3 | ❌ 發現問題 |
| 幻覺檢查 | 0 | ✅ 無問題 |
| 不一致檢查 | 2 | ❌ 發現問題 |
| **總計** | **5** | **需要修正** |

---

## 詳細檢核結果

### 一、遺漏檢查（規格書缺少但程式碼有實現的內容）

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | XCTL程式 | 2.功能需求, FR-004 | 僅提及COMEN01C | Line 224-226 | EXEC CICS XCTL PROGRAM('COADM01C') | ❌ 不符 | 規格書未提及管理員會轉向COADM01C，只提到COMEN01C |
| 遺漏 | Copybook | 6.系統相依性 | 未列出 | Line 53 | COPY COTTL01Y | ❌ 不符 | 規格書缺少COTTL01Y (標題資料) |
| 遺漏 | Copybook | 6.系統相依性 | 未列出 | Line 58-59 | COPY DFHAID, COPY DFHBMSCA | ❌ 不符 | 規格書缺少DFHAID和DFHBMSCA |

---

### 二、幻覺檢查（規格書有描述但程式碼未實現的內容）

**檢查結果**: ✅ 無幻覺問題

所有規格書中描述的功能需求、輸入/輸出欄位、限制條件、系統相依性均在程式碼中找到對應實現。

---

### 三、不一致檢查（規格書與程式碼內容不符）

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 不一致 | 功能需求 | 2.功能需求, FR-004 | "登入成功後根據使用者類型轉向對應選單" | Line 224-231 | 管理員轉向COADM01C，一般使用者轉向COMEN01C | ❌ 不符 | 規格書描述不完整，未明確說明管理員和一般使用者會轉向不同程式 |
| 不一致 | 程式呼叫 | 6.系統相依性 | 僅列出COMEN01C (XCTL) | Line 224, 229 | 實際有兩個XCTL: COADM01C和COMEN01C | ❌ 不符 | 規格書缺少COADM01C程式 |

---

## 逐項檢核詳細結果

### 1. 功能需求驗證

| FR編號 | 規格書描述 | 程式碼位置 | 驗證結果 | 備註 |
|--------|-----------|-----------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | Line 111-115 | ✅ 相符 | RECEIVE MAP COSGN00 |
| FR-002 | 驗證帳號是否存在於USRSEC檔案 | Line 209-217 | ✅ 相符 | READ FILE('USRSEC') |
| FR-003 | 比對密碼是否正確 | Line 221 | ✅ 相符 | IF SEC-USR-PWD = WS-USER-PWD |
| FR-004 | 登入成功後根據使用者類型轉向對應選單 | Line 224-231 | ⚠️ 部分相符 | 實際有兩個目標程式：COADM01C(管理員)和COMEN01C(一般使用者)，規格書只提到COMEN01C |
| FR-005 | 登入失敗顯示錯誤訊息 | Line 233-248 | ✅ 相符 | SEND MAP COSGN00 with error message |

---

### 2. 流程與邏輯驗證

| 處理步驟 | 規格書描述 | 程式碼位置 | 驗證結果 | 備註 |
|---------|-----------|-----------|---------|------|
| 步驟1 | 接收使用者輸入的帳號與密碼 | Line 111-115 | ✅ 相符 | RECEIVE MAP COSGN00 |
| 步驟2 | 以使用者帳號為鍵值讀取USRSEC檔案 | Line 209-217 | ✅ 相符 | READ with RIDFLD(WS-USER-ID) |
| 步驟3 | 判斷檔案讀取結果 | Line 219-248 | ✅ 相符 | EVALUATE WS-RESP-CD |
| 步驟4 | 比對輸入密碼與檔案中的密碼 | Line 221-231 | ✅ 相符 | IF SEC-USR-PWD = WS-USER-PWD |
| 步驟5 | 根據使用者類型決定後續導向畫面 | Line 227-231 | ✅ 相符 | IF CDEMO-USRTYP-ADMIN |

**循序圖驗證**: ✅ 循序圖正確反映程式邏輯，包含帳號存在/不存在、密碼正確/錯誤的分支

---

### 3. 輸入/輸出驗證

#### 3.1 輸入資料

| 欄位名稱 | 規格書定義 | Copybook定義 | 程式碼使用 | 驗證結果 | 備註 |
|---------|-----------|-------------|-----------|---------|------|
| SEC-USR-ID | PIC X(8) | PIC X(08) (CSUSR01Y Line 17) | Line 130-132 | ✅ 相符 | 從USERIDI讀取並轉大寫 |
| SEC-USR-PWD | PIC X(8) | PIC X(08) (CSUSR01Y Line 20) | Line 133-134 | ✅ 相符 | 從PASSWDI讀取並轉大寫 |

#### 3.2 輸出資料

| 欄位名稱 | 規格書定義 | Copybook定義 | 程式碼使用 | 驗證結果 | 備註 |
|---------|-----------|-------------|-----------|---------|------|
| CDEMO-USER-ID | PIC X(8) | PIC X(08) (COCOM01Y Line 25) | Line 225 | ✅ 相符 | MOVE WS-USER-ID TO CDEMO-USER-ID |
| CDEMO-USER-TYPE | PIC X(1) | PIC X(01) (COCOM01Y Line 26) | Line 226 | ✅ 相符 | MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE |
| WS-MESSAGE | PIC X(80) | PIC X(80) (COSGN00C Line 37) | Line 152 | ✅ 相符 | MOVE WS-MESSAGE TO ERRMSGO |

---

### 4. 限制條件驗證

#### 4.1 邊界條件

| BC編號 | 規格書描述 | 程式碼位置 | 驗證結果 | 備註 |
|--------|-----------|-----------|---------|------|
| BC-001 | SEC-USR-ID長度必須為8 | CSUSR01Y Line 17 | ✅ 相符 | PIC X(08)定義 |
| BC-002 | SEC-USR-PWD長度必須為8 | CSUSR01Y Line 20 | ✅ 相符 | PIC X(08)定義 |

#### 4.2 錯誤處理

| 錯誤情況 | 規格書訊息 | 程式碼訊息 | 程式碼位置 | 驗證結果 | 備註 |
|---------|-----------|-----------|-----------|---------|------|
| 帳號不存在 | User not found. Try again ... | User not found. Try again ... | Line 241 | ✅ 相符 | WHEN 13 (RESP-CD) |
| 密碼錯誤 | Wrong Password. Try again ... | Wrong Password. Try again ... | Line 233 | ✅ 相符 | IF SEC-USR-PWD NOT = WS-USER-PWD |
| 檔案讀取錯誤 | Unable to verify the User ... | Unable to verify the User ... | Line 246 | ✅ 相符 | WHEN OTHER (RESP-CD) |
| 未輸入帳號 | Please enter User ID ... | Please enter User ID ... | Line 120 | ✅ 相符 | WHEN USERIDI = SPACES OR LOW-VALUES |
| 未輸入密碼 | Please enter Password ... | Please enter Password ... | Line 125 | ✅ 相符 | WHEN PASSWDI = SPACES OR LOW-VALUES |

---

### 5. 系統相依性驗證

| 類型 | 規格書列出 | 程式碼實際 | 驗證結果 | 備註 |
|------|-----------|-----------|---------|------|
| Copybook | COSGN00 | Line 51: COPY COSGN00 | ✅ 相符 | BMS Map定義 |
| Copybook | CSUSR01Y | Line 56: COPY CSUSR01Y | ✅ 相符 | 使用者記錄結構 |
| Copybook | COCOM01Y | Line 49: COPY COCOM01Y | ✅ 相符 | COMMAREA結構 |
| Copybook | CSDAT01Y | Line 54: COPY CSDAT01Y | ✅ 相符 | 日期/時間資料 |
| Copybook | CSMSG01Y | Line 55: COPY CSMSG01Y | ✅ 相符 | 訊息定義 |
| Copybook | COTTL01Y | **未列出** | Line 53: COPY COTTL01Y | ❌ 遺漏 | 標題資料結構 |
| Copybook | DFHAID | **未列出** | Line 58: COPY DFHAID | ❌ 遺漏 | CICS AID鍵定義 |
| Copybook | DFHBMSCA | **未列出** | Line 59: COPY DFHBMSCA | ❌ 遺漏 | CICS BMS屬性 |
| 檔案 | USRSEC (READ) | Line 209: READ DATASET(WS-USRSEC-FILE) | ✅ 相符 | 使用者安全檔 |
| 程式 | COMEN01C (XCTL) | Line 229: XCTL PROGRAM('COMEN01C') | ✅ 相符 | 主選單程式 |
| 程式 | COADM01C | **未列出** | Line 224: XCTL PROGRAM('COADM01C') | ❌ 遺漏 | 管理員選單程式 |
| BMS Map | COSGN00 | Line 111, 157: MAP('COSGN0A') MAPSET('COSGN00') | ✅ 相符 | 登入畫面 |

---

## 總結報告

### 統計數據

| 項目 | 數量 | 百分比 |
|------|------|--------|
| **遺漏項目** | 3 | - |
| - Copybook遺漏 | 3 | - |
| - 程式遺漏 | 1 | - |
| **幻覺項目** | 0 | 0% |
| **不一致項目** | 2 | - |
| **相符項目** | 30+ | - |

### 規格書完整度評分

**總體評分**: 85/100

**評分說明**:
- 核心功能描述: 95/100 (功能需求、流程邏輯描述完整)
- 輸入/輸出定義: 100/100 (所有欄位定義正確)
- 限制條件: 100/100 (邊界條件和錯誤處理完整)
- 系統相依性: 60/100 (遺漏3個Copybook和1個程式)
- 整體一致性: 90/100 (少數描述不夠精確)

---

## 建議修正優先順序

### 🔴 高優先級（必須修正）

#### 1. 補充管理員選單程式 (COADM01C)
**位置**: 2.功能需求 FR-004、6.系統相依性

**現況**:
```
FR-004: 登入成功後根據使用者類型轉向對應選單 | XCTL PROGRAM('COMEN01C')
```

**建議修正**:
```
FR-004: 登入成功後根據使用者類型轉向對應選單
- 管理員 (CDEMO-USRTYP-ADMIN='A'): XCTL PROGRAM('COADM01C')
- 一般使用者 (CDEMO-USRTYP-USER='U'): XCTL PROGRAM('COMEN01C')
```

**系統相依性表格新增**:
| 類型 | 名稱 | 用途 |
|------|------|------|
| 程式 | COADM01C | 管理員選單程式 (XCTL) |

**影響**: 規格書未完整描述使用者類型分流邏輯，可能導致理解錯誤

---

### 🟡 中優先級（建議修正）

#### 2. 補充系統Copybook
**位置**: 6.系統相依性

**建議新增**:
| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COTTL01Y | 標題資料結構 (CCDA-TITLE01, CCDA-TITLE02) |
| Copybook | DFHAID | CICS AID鍵定義 (DFHENTER, DFHPF3) |
| Copybook | DFHBMSCA | CICS BMS屬性定義 |

**影響**: 這些是標準CICS Copybook，雖然遺漏但不影響功能理解

---

### 🟢 低優先級（可選修正）

#### 3. 補充流程說明細節
**位置**: 3.流程與邏輯

**建議補充**:
- 在步驟5中明確說明管理員和一般使用者的不同導向
- 在循序圖中可以增加使用者類型判斷的分支

**影響**: 現有描述已涵蓋主要邏輯，此為錦上添花

---

## 修正後的規格書片段

### 2. 功能需求（修正版）

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | RECEIVE MAP COSGN00 |
| FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | READ FILE('USRSEC') |
| FR-003 | 比對密碼是否正確 | 程式邏輯比對 |
| FR-004 | 登入成功後根據使用者類型轉向對應選單<br/>- 管理員 (SEC-USR-TYPE='A'): XCTL PROGRAM('COADM01C')<br/>- 一般使用者 (SEC-USR-TYPE='U'): XCTL PROGRAM('COMEN01C') | XCTL PROGRAM |
| FR-005 | 登入失敗顯示錯誤訊息 | SEND MAP COSGN00 |

---

### 6. 系統相依性（修正版）

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00 | BMS Map 定義 |
| Copybook | CSUSR01Y | 使用者記錄結構 (SEC-USER-DATA) |
| Copybook | COCOM01Y | COMMAREA 結構 (CARDDEMO-COMMAREA) |
| Copybook | COTTL01Y | 標題資料結構 (CCDA-TITLE01, CCDA-TITLE02) |
| Copybook | CSDAT01Y | 日期/時間資料結構 |
| Copybook | CSMSG01Y | 訊息定義 (CCDA-MSG-*) |
| Copybook | DFHAID | CICS AID鍵定義 (DFHENTER, DFHPF3) |
| Copybook | DFHBMSCA | CICS BMS屬性定義 |
| 檔案 | USRSEC | 使用者安全檔 (READ) |
| 程式 | COADM01C | 管理員選單程式 (XCTL) |
| 程式 | COMEN01C | 一般使用者主選單程式 (XCTL) |
| BMS Map | COSGN00 | 登入畫面 |

---

## 驗證結論

### ✅ 優點
1. 核心功能需求描述完整且正確
2. 輸入/輸出欄位定義與程式碼完全一致
3. 錯誤處理邏輯完整，訊息內容逐字相符
4. 流程與邏輯描述清晰，循序圖正確反映程式執行流程
5. 無幻覺問題（規格書沒有憑空杜撰不存在的功能）

### ⚠️ 需改進
1. 系統相依性章節遺漏3個Copybook (COTTL01Y, DFHAID, DFHBMSCA)
2. 功能需求FR-004描述不夠精確，未明確區分管理員和一般使用者的不同導向
3. 系統相依性遺漏管理員選單程式 (COADM01C)

### 📋 建議行動
1. **立即修正**: 補充COADM01C程式說明和FR-004的詳細描述
2. **建議補充**: 在系統相依性表格中加入遺漏的3個Copybook
3. **持續改進**: 在後續規格書中確保系統相依性章節的完整性

---

## 附錄：程式碼關鍵片段

### A. 使用者類型分流邏輯
```cobol
* Line 221-231: 密碼驗證成功後的處理
IF SEC-USR-PWD = WS-USER-PWD
    MOVE WS-TRANID    TO CDEMO-FROM-TRANID
    MOVE WS-PGMNAME   TO CDEMO-FROM-PROGRAM
    MOVE WS-USER-ID   TO CDEMO-USER-ID
    MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE
    MOVE ZEROS        TO CDEMO-PGM-CONTEXT

    IF CDEMO-USRTYP-ADMIN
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

### B. 檔案讀取與錯誤處理
```cobol
* Line 209-248: 讀取使用者安全檔案
EXEC CICS READ
     DATASET   (WS-USRSEC-FILE)
     INTO      (SEC-USER-DATA)
     LENGTH    (LENGTH OF SEC-USER-DATA)
     RIDFLD    (WS-USER-ID)
     KEYLENGTH (LENGTH OF WS-USER-ID)
     RESP      (WS-RESP-CD)
     RESP2     (WS-REAS-CD)
END-EXEC.

EVALUATE WS-RESP-CD
    WHEN 0
        [密碼驗證邏輯]
    WHEN 13
        MOVE 'User not found. Try again ...' TO WS-MESSAGE
    WHEN OTHER
        MOVE 'Unable to verify the User ...' TO WS-MESSAGE
END-EVALUATE.
```

---

**驗證完成日期**: 2025-12-08  
**驗證人員**: Kiro AI Assistant  
**下一步**: 請根據本報告修正規格書 01-CC00-online-function-spec.md

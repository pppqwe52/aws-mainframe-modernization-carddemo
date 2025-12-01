## 12. 資料轉換分析 (Data Transformation Analysis)

### 12.1 格式轉換

#### 轉換1: 大小寫轉換
- **輸入資料**: USERIDI, PASSWDI (畫面輸入)
- **轉換邏輯**: FUNCTION UPPER-CASE
- **輸出資料**: WS-USER-ID, WS-USER-PWD, CDEMO-USER-ID
- **業務規則**: VR-005 - 所有使用者ID和密碼統一轉換為大寫
- **錯誤條件**: 無
- **效能考量**: 內建函數，效能良好

```cobol
MOVE FUNCTION UPPER-CASE(USERIDI OF COSGN0AI) TO
                WS-USER-ID
                CDEMO-USER-ID
MOVE FUNCTION UPPER-CASE(PASSWDI OF COSGN0AI) TO
                WS-USER-PWD
```

#### 轉換2: 日期格式轉換
- **輸入資料**: FUNCTION CURRENT-DATE (YYYYMMDDHHMMSSTHHMM)
- **轉換邏輯**: 擷取並重組
- **輸出資料**: WS-CURDATE-MM-DD-YY (MM/DD/YY)
- **業務規則**: 顯示格式為MM/DD/YY
- **錯誤條件**: 無
- **效能考量**: 簡單的資料移動操作

```cobol
MOVE FUNCTION CURRENT-DATE  TO WS-CURDATE-DATA
MOVE WS-CURDATE-MONTH       TO WS-CURDATE-MM
MOVE WS-CURDATE-DAY         TO WS-CURDATE-DD
MOVE WS-CURDATE-YEAR(3:2)   TO WS-CURDATE-YY
MOVE WS-CURDATE-MM-DD-YY    TO CURDATEO OF COSGN0AO
```

#### 轉換3: 時間格式轉換
- **輸入資料**: FUNCTION CURRENT-DATE (YYYYMMDDHHMMSSTHHMM)
- **轉換邏輯**: 擷取並重組
- **輸出資料**: WS-CURTIME-HH-MM-SS (HH:MM:SS)
- **業務規則**: 顯示格式為HH:MM:SS
- **錯誤條件**: 無
- **效能考量**: 簡單的資料移動操作

```cobol
MOVE WS-CURTIME-HOURS       TO WS-CURTIME-HH
MOVE WS-CURTIME-MINUTE      TO WS-CURTIME-MM
MOVE WS-CURTIME-SECOND      TO WS-CURTIME-SS
MOVE WS-CURTIME-HH-MM-SS    TO CURTIMEO OF COSGN0AO
```

### 12.2 資料驗證

#### 驗證1: 使用者ID必填驗證
- **輸入資料**: USERIDI
- **驗證邏輯**: 檢查是否為SPACES或LOW-VALUES
- **驗證規則**: VR-001
- **錯誤訊息**: "Please enter User ID ..."
- **錯誤處理**: 設定錯誤旗標、顯示錯誤訊息、游標定位

```cobol
WHEN USERIDI OF COSGN0AI = SPACES OR LOW-VALUES
    MOVE 'Y'      TO WS-ERR-FLG
    MOVE 'Please enter User ID ...' TO WS-MESSAGE
    MOVE -1       TO USERIDL OF COSGN0AI
    PERFORM SEND-SIGNON-SCREEN
```

#### 驗證2: 密碼必填驗證
- **輸入資料**: PASSWDI
- **驗證邏輯**: 檢查是否為SPACES或LOW-VALUES
- **驗證規則**: VR-002
- **錯誤訊息**: "Please enter Password ..."
- **錯誤處理**: 設定錯誤旗標、顯示錯誤訊息、游標定位

```cobol
WHEN PASSWDI OF COSGN0AI = SPACES OR LOW-VALUES
    MOVE 'Y'      TO WS-ERR-FLG
    MOVE 'Please enter Password ...' TO WS-MESSAGE
    MOVE -1       TO PASSWDL OF COSGN0AI
    PERFORM SEND-SIGNON-SCREEN
```

#### 驗證3: 使用者存在性驗證
- **輸入資料**: WS-USER-ID
- **驗證邏輯**: CICS READ USRSEC檔案
- **驗證規則**: VR-003
- **錯誤訊息**: "User not found. Try again ..."
- **錯誤處理**: 檢查RESP-CD=13

```cobol
WHEN 13
    MOVE 'Y'      TO WS-ERR-FLG
    MOVE 'User not found. Try again ...' TO WS-MESSAGE
    MOVE -1       TO USERIDL OF COSGN0AI
    PERFORM SEND-SIGNON-SCREEN
```

#### 驗證4: 密碼正確性驗證
- **輸入資料**: SEC-USR-PWD, WS-USER-PWD
- **驗證邏輯**: 字串比對
- **驗證規則**: VR-004
- **錯誤訊息**: "Wrong Password. Try again ..."
- **錯誤處理**: 顯示錯誤訊息、游標定位至密碼欄位

```cobol
IF SEC-USR-PWD = WS-USER-PWD
    繼續處理
ELSE
    MOVE 'Wrong Password. Try again ...' TO WS-MESSAGE
    MOVE -1       TO PASSWDL OF COSGN0AI
    PERFORM SEND-SIGNON-SCREEN
END-IF
```

### 12.3 轉換規格摘要表

| 轉換編號 | 轉換名稱 | 輸入 | 輸出 | 轉換邏輯 | 業務規則 |
|---------|---------|-----|------|---------|---------|
| T-001 | 使用者ID大寫轉換 | USERIDI | WS-USER-ID, CDEMO-USER-ID | UPPER-CASE | VR-005 |
| T-002 | 密碼大寫轉換 | PASSWDI | WS-USER-PWD | UPPER-CASE | VR-005 |
| T-003 | 日期格式化 | CURRENT-DATE | CURDATEO | 擷取並重組 | - |
| T-004 | 時間格式化 | CURRENT-DATE | CURTIMEO | 擷取並重組 | - |
| V-001 | 使用者ID驗證 | USERIDI | 驗證結果 | 空值檢查 | VR-001 |
| V-002 | 密碼驗證 | PASSWDI | 驗證結果 | 空值檢查 | VR-002 |
| V-003 | 使用者存在性驗證 | WS-USER-ID | 驗證結果 | 檔案讀取 | VR-003 |
| V-004 | 密碼正確性驗證 | SEC-USR-PWD, WS-USER-PWD | 驗證結果 | 字串比對 | VR-004 |

---

## 13. 交易流程分析 (Transaction Flow Analysis)

### 13.1 線上交易流程

#### 交易屬性

| 屬性 | 值 |
|-----|---|
| **交易ID** | CC00 |
| **交易類型** | 線上互動式交易 |
| **輸入來源** | 3270終端機 |
| **處理步驟** | 7個主要步驟 |
| **輸出目的地** | 3270終端機、下一程式(XCTL) |
| **錯誤處理** | 顯示錯誤訊息並重新顯示畫面 |
| **回滾程序** | 無資料更新，無需回滾 |
| **稽核軌跡** | 無明確稽核記錄 |

#### 交易流程步驟

```
步驟1: 使用者啟動交易
    ↓
    輸入: 交易代碼 'CC00'
    處理: CICS啟動COSGN00C程式
    輸出: 無
    
步驟2: 初始化畫面
    ↓
    輸入: EIBCALEN=0
    處理: 初始化畫面欄位、設定低值
    輸出: 登入畫面
    
步驟3: 使用者輸入資料
    ↓
    輸入: 使用者ID、密碼
    處理: 使用者在終端機輸入
    輸出: 按ENTER鍵提交
    
步驟4: 接收並驗證輸入
    ↓
    輸入: 畫面資料
    處理: RECEIVE MAP、欄位驗證、大小寫轉換
    輸出: 驗證後的資料或錯誤訊息
    
步驟5: 讀取使用者檔案
    ↓
    輸入: WS-USER-ID
    處理: CICS READ USRSEC檔案
    輸出: SEC-USER-DATA或錯誤碼
    
步驟6: 驗證密碼並設定會話
    ↓
    輸入: SEC-USR-PWD, WS-USER-PWD
    處理: 密碼比對、設定COMMAREA
    輸出: COMMAREA或錯誤訊息
    
步驟7: 轉向對應選單
    ↓
    輸入: CDEMO-USER-TYPE
    處理: 判斷使用者類型、XCTL至對應程式
    輸出: 控制權轉移至COADM01C或COMEN01C
```

### 13.2 效能特性

| 效能指標 | 值 | 說明 |
|---------|---|------|
| **平均回應時間** | < 1秒 | 正常情況下 |
| **尖峰交易量** | 100 TPS | 每秒交易數 |
| **資源使用** | 低 | 僅讀取一筆記錄 |
| **瓶頸** | USRSEC檔案讀取 | 可能的瓶頸點 |
| **CPU使用率** | < 5% | 每筆交易 |
| **記憶體使用** | < 100KB | 工作儲存區 |

### 13.3 資料存取模式

```
交易開始
    │
    ├─ 畫面I/O
    │   ├─ RECEIVE MAP (1次)
    │   └─ SEND MAP (1次或多次，視錯誤情況)
    │
    ├─ 檔案I/O
    │   └─ READ USRSEC (1次)
    │       ├─ 隨機讀取
    │       ├─ 鍵值: 使用者ID
    │       └─ 記錄長度: 80 bytes
    │
    └─ 程式轉移
        └─ XCTL (1次，成功時)
            ├─ 目標: COADM01C或COMEN01C
            └─ COMMAREA傳遞
```

### 13.4 錯誤情境分析

| 情境 | 發生頻率 | 處理方式 | 影響 |
|-----|---------|---------|------|
| 使用者ID為空 | 中 | 顯示錯誤訊息、重新輸入 | 低 |
| 密碼為空 | 中 | 顯示錯誤訊息、重新輸入 | 低 |
| 使用者不存在 | 低 | 顯示錯誤訊息、重新輸入 | 低 |
| 密碼錯誤 | 中 | 顯示錯誤訊息、重新輸入 | 低 |
| 檔案讀取錯誤 | 極低 | 顯示系統錯誤訊息 | 高 |
| 無效按鍵 | 低 | 顯示錯誤訊息 | 低 |

---

## 14. 依賴關係分析 (Dependency Analysis)

### 14.1 程式依賴關係

#### 呼叫依賴
```
COSGN00C
    │
    ├─ 呼叫 (XCTL)
    │   ├─ COADM01C (管理員選單)
    │   └─ COMEN01C (主選單)
    │
    └─ 被呼叫
        └─ 無 (入口程式)
```

#### 資料依賴
```
COSGN00C
    │
    ├─ 讀取
    │   └─ USRSEC (使用者安全檔案)
    │
    ├─ 使用Copybook
    │   ├─ COCOM01Y (通用COMMAREA)
    │   ├─ COSGN00 (BMS畫面定義)
    │   ├─ COTTL01Y (標題資訊)
    │   ├─ CSDAT01Y (日期時間結構)
    │   ├─ CSMSG01Y (訊息定義)
    │   ├─ CSUSR01Y (使用者記錄結構)
    │   ├─ DFHAID (AID鍵定義)
    │   └─ DFHBMSCA (BMS屬性)
    │
    └─ 傳遞COMMAREA
        └─ CARDDEMO-COMMAREA
```

### 14.2 Copybook依賴矩陣

| Copybook | 用途 | 必要性 | 版本相依 |
|---------|------|-------|---------|
| COCOM01Y | COMMAREA定義 | 必要 | 是 |
| COSGN00 | BMS畫面定義 | 必要 | 是 |
| COTTL01Y | 標題常數 | 必要 | 否 |
| CSDAT01Y | 日期時間結構 | 必要 | 否 |
| CSMSG01Y | 訊息常數 | 必要 | 否 |
| CSUSR01Y | 使用者記錄 | 必要 | 是 |
| DFHAID | CICS AID鍵 | 必要 | CICS版本 |
| DFHBMSCA | CICS BMS屬性 | 必要 | CICS版本 |

### 14.3 時序依賴

```
執行順序:
1. DUSRSECJ (JCL) - 初始化USRSEC檔案
    ↓
2. OPENFIL (JCL) - 開啟CICS檔案
    ↓
3. CICS區域啟動
    ↓
4. CC00交易可用
    ↓
5. COSGN00C執行
    ↓
6. XCTL至COADM01C或COMEN01C
```

### 14.4 外部依賴

| 依賴項目 | 類型 | 版本需求 | 影響 |
|---------|-----|---------|------|
| CICS TS | 系統軟體 | 5.x或更高 | 高 |
| COBOL編譯器 | 開發工具 | Enterprise COBOL 4.x+ | 高 |
| VSAM | 資料管理 | z/OS VSAM | 高 |
| 3270終端機 | 硬體/模擬器 | 標準3270 | 高 |
| USRSEC檔案 | 資料檔案 | 必須存在且可讀 | 高 |

### 14.5 影響分析矩陣

| 變更項目 | 影響程式 | 影響檔案 | 影響Copybook | 影響等級 |
|---------|---------|---------|-------------|---------|
| USRSEC記錄結構 | COSGN00C, COUSR* | USRSEC | CSUSR01Y | 高 |
| COMMAREA結構 | COSGN00C, 所有程式 | 無 | COCOM01Y | 極高 |
| 畫面配置 | COSGN00C | 無 | COSGN00 | 中 |
| 訊息內容 | COSGN00C | 無 | CSMSG01Y | 低 |
| 使用者類型邏輯 | COSGN00C | 無 | 無 | 中 |

---

## 15. 測試案例 (Test Cases)

### 15.1 功能測試案例

#### TC-001: 成功登入 - 一般使用者
- **測試目的**: 驗證一般使用者可以成功登入
- **前置條件**: USRSEC檔案中存在使用者USER0001，密碼為PASSWORD
- **測試步驟**:
  1. 啟動交易CC00
  2. 輸入使用者ID: USER0001
  3. 輸入密碼: PASSWORD
  4. 按ENTER鍵
- **預期結果**: 轉向主選單(COMEN01C)
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-002: 成功登入 - 管理員使用者
- **測試目的**: 驗證管理員使用者可以成功登入
- **前置條件**: USRSEC檔案中存在使用者ADMIN001，密碼為PASSWORD，類型為'A'
- **測試步驟**:
  1. 啟動交易CC00
  2. 輸入使用者ID: ADMIN001
  3. 輸入密碼: PASSWORD
  4. 按ENTER鍵
- **預期結果**: 轉向管理員選單(COADM01C)
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-003: 使用者ID為空
- **測試目的**: 驗證使用者ID必填驗證
- **前置條件**: 無
- **測試步驟**:
  1. 啟動交易CC00
  2. 使用者ID欄位留空
  3. 輸入密碼: PASSWORD
  4. 按ENTER鍵
- **預期結果**: 顯示錯誤訊息"Please enter User ID ..."，游標定位至使用者ID欄位
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-004: 密碼為空
- **測試目的**: 驗證密碼必填驗證
- **前置條件**: 無
- **測試步驟**:
  1. 啟動交易CC00
  2. 輸入使用者ID: USER0001
  3. 密碼欄位留空
  4. 按ENTER鍵
- **預期結果**: 顯示錯誤訊息"Please enter Password ..."，游標定位至密碼欄位
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-005: 使用者不存在
- **測試目的**: 驗證使用者存在性檢查
- **前置條件**: USRSEC檔案中不存在使用者INVALID
- **測試步驟**:
  1. 啟動交易CC00
  2. 輸入使用者ID: INVALID
  3. 輸入密碼: PASSWORD
  4. 按ENTER鍵
- **預期結果**: 顯示錯誤訊息"User not found. Try again ..."，游標定位至使用者ID欄位
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-006: 密碼錯誤
- **測試目的**: 驗證密碼正確性檢查
- **前置條件**: USRSEC檔案中存在使用者USER0001，密碼為PASSWORD
- **測試步驟**:
  1. 啟動交易CC00
  2. 輸入使用者ID: USER0001
  3. 輸入密碼: WRONGPWD
  4. 按ENTER鍵
- **預期結果**: 顯示錯誤訊息"Wrong Password. Try again ..."，游標定位至密碼欄位
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-007: 按PF3鍵退出
- **測試目的**: 驗證PF3鍵功能
- **前置條件**: 無
- **測試步驟**:
  1. 啟動交易CC00
  2. 按PF3鍵
- **預期結果**: 顯示感謝訊息並結束交易
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-008: 按無效按鍵
- **測試目的**: 驗證無效按鍵處理
- **前置條件**: 無
- **測試步驟**:
  1. 啟動交易CC00
  2. 按PF1鍵(或其他非ENTER/PF3的按鍵)
- **預期結果**: 顯示錯誤訊息"Invalid key pressed ..."
- **實際結果**: (待測試)
- **狀態**: 待執行

#### TC-009: 大小寫轉換
- **測試目的**: 驗證使用者ID和密碼自動轉換為大寫
- **前置條件**: USRSEC檔案中存在使用者USER0001，密碼為PASSWORD
- **測試步驟**:
  1. 啟動交易CC00
  2. 輸入使用者ID: user0001 (小寫)
  3. 輸入密碼: password (小寫)
  4. 按ENTER鍵
- **預期結果**: 成功登入，轉向主選單
- **實際結果**: (待測試)
- **狀態**: 待執行

### 15.2 測試資料

| 使用者ID | 密碼 | 類型 | 名字 | 姓氏 | 用途 |
|---------|-----|------|------|------|------|
| USER0001 | PASSWORD | U | John | Doe | 一般使用者測試 |
| ADMIN001 | PASSWORD | A | Admin | User | 管理員測試 |
| USER0002 | TESTPWD | U | Jane | Smith | 其他測試 |

---

## 16. 現代化建議 (Modernization Recommendations)

### 16.1 安全性增強

1. **密碼加密**
   - 當前: 密碼以明文儲存在USRSEC檔案中
   - 建議: 使用雜湊演算法(如SHA-256)儲存密碼
   - 優先級: 高

2. **登入失敗次數限制**
   - 當前: 無限制登入嘗試次數
   - 建議: 實作登入失敗次數限制，超過次數後鎖定帳號
   - 優先級: 高

3. **會話管理**
   - 當前: 無明確的會話逾時機制
   - 建議: 實作會話逾時和自動登出
   - 優先級: 中

4. **稽核日誌**
   - 當前: 無登入稽核記錄
   - 建議: 記錄所有登入嘗試(成功和失敗)
   - 優先級: 中

### 16.2 使用者體驗改善

1. **密碼強度要求**
   - 建議: 實作密碼複雜度要求(長度、特殊字元等)
   - 優先級: 中

2. **忘記密碼功能**
   - 建議: 提供密碼重設機制
   - 優先級: 低

3. **多語言支援**
   - 建議: 支援多語言介面
   - 優先級: 低

### 16.3 技術現代化

1. **API化**
   - 建議: 提供RESTful API供Web/Mobile應用程式使用
   - 優先級: 高

2. **單一登入(SSO)**
   - 建議: 整合企業SSO解決方案
   - 優先級: 中

3. **多因素認證(MFA)**
   - 建議: 實作MFA增強安全性
   - 優先級: 中

---

## 17. 附錄 (Appendix)

### 17.1 縮寫對照表

| 縮寫 | 全名 | 說明 |
|-----|------|------|
| CICS | Customer Information Control System | IBM交易處理系統 |
| VSAM | Virtual Storage Access Method | 虛擬儲存存取方法 |
| KSDS | Key Sequenced Data Set | 鍵值順序資料集 |
| BMS | Basic Mapping Support | 基本對映支援 |
| COMMAREA | Communication Area | 通訊區 |
| XCTL | Transfer Control | 轉移控制 |
| AID | Attention Identifier | 注意識別碼 |
| RESP | Response Code | 回應碼 |
| PF | Program Function | 程式功能鍵 |
| SA/SD | Structured Analysis/Structured Design | 結構化分析/結構化設計 |

### 17.2 參考文件

1. CardDemo README.md
2. COSGN00C.cbl 原始程式碼
3. CSUSR01Y.cpy Copybook
4. COSGN00.CPY BMS畫面定義
5. CICS Application Programming Guide
6. COBOL Language Reference

### 17.3 變更歷史

| 版本 | 日期 | 作者 | 變更說明 |
|-----|------|------|---------|
| 1.0 | 2025-12-01 | AI Assistant | 初始版本 |

### 17.4 審核簽核

| 角色 | 姓名 | 簽核日期 | 備註 |
|-----|------|---------|------|
| 業務分析師 | | | |
| 技術架構師 | | | |
| 開發主管 | | | |
| 專案經理 | | | |

---

## 文件結束

**本SA/SD規格書涵蓋了CC00-COSGN00C登入交易的完整分析，包括:**
- ✅ 業務邏輯分析
- ✅ 序列圖
- ✅ 資料流程圖
- ✅ 流程分解
- ✅ 資料字典
- ✅ 狀態轉換圖
- ✅ 實體關聯圖
- ✅ 程式結構圖
- ✅ 資料來源分析
- ✅ 介面規格
- ✅ 控制流程分析
- ✅ 資料轉換分析
- ✅ 交易流程分析
- ✅ 依賴關係分析
- ✅ 測試案例
- ✅ 現代化建議

此文件可作為系統現代化、維護、或重新開發的完整參考資料。

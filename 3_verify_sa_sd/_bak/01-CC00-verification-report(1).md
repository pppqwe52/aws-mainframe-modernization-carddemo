# SA/SD 規格書驗證報告

## 規格書資訊
- **規格書編號**: 01-CC00-online-function-spec.md
- **功能編號**: F-001
- **功能名稱**: 使用者登入驗證
- **對應程式**: COSGN00C
- **交易代碼**: CC00
- **驗證日期**: 2025-12-08

---

## 驗證結果總覽

| 檢核類型 | 發現數量 | 狀態 |
|---------|---------|------|
| ✅ 相符項目 | 28 | 通過 |
| ❌ 遺漏項目 | 3 | 需補充 |
| ❌ 幻覺項目 | 0 | 通過 |
| ❌ 不一致項目 | 1 | 需修正 |
| **總計** | **32** | **87.5% 正確** |

---

## 詳細檢核結果

### 一、遺漏檢查（規格書缺少但程式碼有實現的內容）

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | Copybook | 6.系統相依性 | 未列出 | Line 54, WORKING-STORAGE | COPY COTTL01Y | ❌ 不符 | 規格書缺少 COTTL01Y (標題資料結構) |
| 遺漏 | Copybook | 6.系統相依性 | 未列出 | Line 58, WORKING-STORAGE | COPY DFHAID | ❌ 不符 | 規格書缺少 DFHAID (CICS AID 鍵定義) |
| 遺漏 | Copybook | 6.系統相依性 | 未列出 | Line 59, WORKING-STORAGE | COPY DFHBMSCA | ❌ 不符 | 規格書缺少 DFHBMSCA (BMS 屬性定義) |

### 二、幻覺檢查（規格書有描述但程式碼未實現的內容）

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 功能需求 FR-001 | 2.功能需求 | 接受使用者輸入帳號與密碼 | Line 119-124, PROCESS-ENTER-KEY | EXEC CICS RECEIVE MAP | ✅ 相符 | 功能已實現 |
| 一致 | 功能需求 FR-002 | 2.功能需求 | 驗證帳號是否存在於 USRSEC 檔案 | Line 213-221, READ-USER-SEC-FILE | EXEC CICS READ DATASET | ✅ 相符 | 功能已實現 |
| 一致 | 功能需求 FR-003 | 2.功能需求 | 比對密碼是否正確 | Line 225, READ-USER-SEC-FILE | IF SEC-USR-PWD = WS-USER-PWD | ✅ 相符 | 功能已實現 |
| 一致 | 功能需求 FR-004 | 2.功能需求 | 登入成功後根據使用者類型轉向對應選單 | Line 232-242, READ-USER-SEC-FILE | EXEC CICS XCTL PROGRAM | ✅ 相符 | 功能已實現，包含 COADM01C 和 COMEN01C |
| 一致 | 功能需求 FR-005 | 2.功能需求 | 登入失敗顯示錯誤訊息 | Line 244-247, READ-USER-SEC-FILE | PERFORM SEND-SIGNON-SCREEN | ✅ 相符 | 功能已實現 |
| 一致 | 處理步驟 1 | 3.流程與邏輯 | 接收使用者輸入的帳號與密碼 | Line 119-124, PROCESS-ENTER-KEY | EXEC CICS RECEIVE MAP | ✅ 相符 | 步驟已實現 |
| 一致 | 處理步驟 2 | 3.流程與邏輯 | 以使用者帳號為鍵值讀取 USRSEC 檔案 | Line 213-221, READ-USER-SEC-FILE | RIDFLD(WS-USER-ID) | ✅ 相符 | 步驟已實現 |
| 一致 | 處理步驟 3 | 3.流程與邏輯 | 判斷檔案讀取結果 | Line 223-258, READ-USER-SEC-FILE | EVALUATE WS-RESP-CD | ✅ 相符 | 步驟已實現 |
| 一致 | 處理步驟 4 | 3.流程與邏輯 | 比對輸入密碼與檔案中的密碼 | Line 225, READ-USER-SEC-FILE | IF SEC-USR-PWD = WS-USER-PWD | ✅ 相符 | 步驟已實現 |
| 一致 | 處理步驟 5 | 3.流程與邏輯 | 根據使用者類型決定後續導向畫面 | Line 232-242, READ-USER-SEC-FILE | IF CDEMO-USRTYP-ADMIN | ✅ 相符 | 步驟已實現 |
| 一致 | 輸入欄位 | 4.輸入/輸出 | SEC-USR-ID | Line 126, PROCESS-ENTER-KEY | USERIDI OF COSGN0AI | ✅ 相符 | 欄位已使用 |
| 一致 | 輸入欄位 | 4.輸入/輸出 | SEC-USR-PWD | Line 131, PROCESS-ENTER-KEY | PASSWDI OF COSGN0AI | ✅ 相符 | 欄位已使用 |
| 一致 | 輸出欄位 | 4.輸入/輸出 | CDEMO-USER-ID | Line 138, PROCESS-ENTER-KEY | CDEMO-USER-ID | ✅ 相符 | 欄位已設定 |
| 一致 | 輸出欄位 | 4.輸入/輸出 | CDEMO-USER-TYPE | Line 229, READ-USER-SEC-FILE | MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE | ✅ 相符 | 欄位已設定 |
| 一致 | 輸出欄位 | 4.輸入/輸出 | WS-MESSAGE | Line 165, SEND-SIGNON-SCREEN | MOVE WS-MESSAGE TO ERRMSGO | ✅ 相符 | 欄位已設定 |
| 一致 | 邊界條件 BC-001 | 5.限制條件 | SEC-USR-ID 長度必須為 8 | CSUSR01Y.cpy Line 17 | SEC-USR-ID PIC X(08) | ✅ 相符 | 長度定義一致 |
| 一致 | 邊界條件 BC-002 | 5.限制條件 | SEC-USR-PWD 長度必須為 8 | CSUSR01Y.cpy Line 20 | SEC-USR-PWD PIC X(08) | ✅ 相符 | 長度定義一致 |
| 一致 | 錯誤處理 | 5.限制條件 | 帳號不存在 | Line 249-253, READ-USER-SEC-FILE | WHEN 13 | ✅ 相符 | 錯誤處理已實現 |
| 一致 | 錯誤處理 | 5.限制條件 | 密碼錯誤 | Line 244-247, READ-USER-SEC-FILE | ELSE (after password check) | ✅ 相符 | 錯誤處理已實現 |
| 一致 | 錯誤處理 | 5.限制條件 | 檔案讀取錯誤 | Line 254-258, READ-USER-SEC-FILE | WHEN OTHER | ✅ 相符 | 錯誤處理已實現 |
| 一致 | 錯誤處理 | 5.限制條件 | 未輸入帳號 | Line 126-130, PROCESS-ENTER-KEY | WHEN USERIDI = SPACES OR LOW-VALUES | ✅ 相符 | 錯誤處理已實現 |
| 一致 | 錯誤處理 | 5.限制條件 | 未輸入密碼 | Line 131-135, PROCESS-ENTER-KEY | WHEN PASSWDI = SPACES OR LOW-VALUES | ✅ 相符 | 錯誤處理已實現 |
| 一致 | Copybook | 6.系統相依性 | COSGN00 | Line 52, WORKING-STORAGE | COPY COSGN00 | ✅ 相符 | Copybook 已使用 |
| 一致 | Copybook | 6.系統相依性 | CSUSR01Y | Line 57, WORKING-STORAGE | COPY CSUSR01Y | ✅ 相符 | Copybook 已使用 |
| 一致 | Copybook | 6.系統相依性 | COCOM01Y | Line 50, WORKING-STORAGE | COPY COCOM01Y | ✅ 相符 | Copybook 已使用 |
| 一致 | Copybook | 6.系統相依性 | CSDAT01Y | Line 55, WORKING-STORAGE | COPY CSDAT01Y | ✅ 相符 | Copybook 已使用 |
| 一致 | Copybook | 6.系統相依性 | CSMSG01Y | Line 56, WORKING-STORAGE | COPY CSMSG01Y | ✅ 相符 | Copybook 已使用 |
| 一致 | 檔案 | 6.系統相依性 | USRSEC (READ) | Line 213-221, READ-USER-SEC-FILE | EXEC CICS READ DATASET | ✅ 相符 | 檔案存取已實現 |
| 一致 | 程式 | 6.系統相依性 | COMEN01C (XCTL) | Line 238-241, READ-USER-SEC-FILE | EXEC CICS XCTL PROGRAM('COMEN01C') | ✅ 相符 | 程式呼叫已實現 |

### 三、不一致檢查（規格書與程式碼內容不符）

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 不一致 | 程式呼叫 | 6.系統相依性 | 僅列出 COMEN01C | Line 232-237, READ-USER-SEC-FILE | EXEC CICS XCTL PROGRAM('COADM01C') | ❌ 不符 | 規格書未列出管理員選單程式 COADM01C (XCTL) |

---

## 修正建議

### 優先順序 1 - 高（影響功能理解）
1. **補充程式呼叫**: 在「6.系統相依性」的程式清單中新增 COADM01C (管理員選單程式, XCTL)

### 優先順序 2 - 中（影響完整性）
2. **補充 Copybook**: 在「6.系統相依性」中新增以下 Copybook：
   - COTTL01Y (標題資料結構)
   - DFHAID (CICS AID 鍵定義)
   - DFHBMSCA (BMS 屬性定義)

---

## 規格書完整度評分

- **總檢核項目**: 32
- **相符項目**: 28 (87.5%)
- **不符項目**: 4 (12.5%)
  - 遺漏: 3 項
  - 幻覺: 0 項
  - 不一致: 1 項

**整體評分**: 87.5% ✅

---

## 總結

此規格書整體品質良好，主要功能需求、流程邏輯、輸入輸出、限制條件均與程式碼一致。主要問題為：

1. **系統相依性不完整**: 缺少 3 個 Copybook 和 1 個程式呼叫的定義
2. **管理員流程未完整描述**: 規格書未明確說明管理員使用者會導向 COADM01C 而非 COMEN01C

建議優先補充管理員流程的說明，以及完整的系統相依性清單，以提升規格書的完整性。

---

## 驗證人員
- 驗證工具: Kiro AI Assistant
- 驗證方法: 自動化程式碼比對
- 驗證範圍: COSGN00C.cbl 及相關 Copybook

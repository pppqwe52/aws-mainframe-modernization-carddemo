# SA/SD 規格書驗證報告

## 功能編號: F-001
## 功能名稱: 使用者登入驗證
## 對應程式: COSGN00C
## 交易代碼: CC00
## 驗證日期: 2025-12-08

---

## 檢核結果總表

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 功能需求 | 2.功能需求, FR-001 | 接受使用者輸入帳號與密碼 | Line 119-124, PROCESS-ENTER-KEY | EXEC CICS RECEIVE MAP('COSGN0A') | ✅ 相符 | 功能正確實現 |
| 一致 | 功能需求 | 2.功能需求, FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | Line 217-225, READ-USER-SEC-FILE | EXEC CICS READ DATASET(WS-USRSEC-FILE) | ✅ 相符 | 功能正確實現 |
| 一致 | 功能需求 | 2.功能需求, FR-003 | 比對密碼是否正確 | Line 229, READ-USER-SEC-FILE | IF SEC-USR-PWD = WS-USER-PWD | ✅ 相符 | 功能正確實現 |
| 不一致 | 功能需求 | 2.功能需求, FR-004 | 登入成功後根據使用者類型轉向對應選單 | Line 236-245, READ-USER-SEC-FILE | XCTL PROGRAM('COADM01C') 或 PROGRAM('COMEN01C') | ⚠️ 待確認 | 規格書僅提及 COMEN01C，但程式碼會根據管理員身分轉向 COADM01C |
| 一致 | 功能需求 | 2.功能需求, FR-005 | 登入失敗顯示錯誤訊息 | Line 247-250, 254-258, 260-264 | PERFORM SEND-SIGNON-SCREEN | ✅ 相符 | 功能正確實現 |
| 一致 | 輸入欄位 | 4.輸入/輸出, 輸入資料表 | SEC-USR-ID PIC X(8) | Line 138-140, PROCESS-ENTER-KEY | MOVE FUNCTION UPPER-CASE(USERIDI) TO WS-USER-ID | ✅ 相符 | 欄位定義一致 |
| 一致 | 輸入欄位 | 4.輸入/輸出, 輸入資料表 | SEC-USR-PWD PIC X(8) | Line 141-142, PROCESS-ENTER-KEY | MOVE FUNCTION UPPER-CASE(PASSWDI) TO WS-USER-PWD | ✅ 相符 | 欄位定義一致 |
| 一致 | 輸出欄位 | 4.輸入/輸出, 輸出資料表 | CDEMO-USER-ID PIC X(8) | Line 138-140, 233 | MOVE WS-USER-ID TO CDEMO-USER-ID | ✅ 相符 | 欄位定義一致 |
| 一致 | 輸出欄位 | 4.輸入/輸出, 輸出資料表 | CDEMO-USER-TYPE PIC X(1) | Line 234 | MOVE SEC-USR-TYPE TO CDEMO-USER-TYPE | ✅ 相符 | 欄位定義一致 |
| 一致 | 輸出欄位 | 4.輸入/輸出, 輸出資料表 | WS-MESSAGE PIC X(80) | Line 38, 159 | MOVE WS-MESSAGE TO ERRMSGO | ✅ 相符 | 欄位定義一致 |
| 一致 | 邊界條件 | 5.限制條件, BC-001 | SEC-USR-ID 長度必須為 8 | CSUSR01Y.cpy Line 18 | SEC-USR-ID PIC X(08) | ✅ 相符 | 長度定義一致 |
| 一致 | 邊界條件 | 5.限制條件, BC-002 | SEC-USR-PWD 長度必須為 8 | CSUSR01Y.cpy Line 21 | SEC-USR-PWD PIC X(08) | ✅ 相符 | 長度定義一致 |
| 一致 | 錯誤處理 | 5.限制條件, 錯誤處理表 | 帳號不存在 | Line 253-258 | WHEN 13, 'User not found. Try again ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤處理 | 5.限制條件, 錯誤處理表 | 密碼錯誤 | Line 246-250 | 'Wrong Password. Try again ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤處理 | 5.限制條件, 錯誤處理表 | 檔案讀取錯誤 | Line 259-264 | WHEN OTHER, 'Unable to verify the User ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤處理 | 5.限制條件, 錯誤處理表 | 未輸入帳號 | Line 126-130 | 'Please enter User ID ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤處理 | 5.限制條件, 錯誤處理表 | 未輸入密碼 | Line 131-135 | 'Please enter Password ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | Copybook | 6.系統相依性 | COSGN00 | Line 54 | COPY COSGN00 | ✅ 相符 | Copybook 正確引用 |
| 一致 | Copybook | 6.系統相依性 | CSUSR01Y | Line 59 | COPY CSUSR01Y | ✅ 相符 | Copybook 正確引用 |
| 一致 | Copybook | 6.系統相依性 | COCOM01Y | Line 52 | COPY COCOM01Y | ✅ 相符 | Copybook 正確引用 |
| 一致 | Copybook | 6.系統相依性 | CSDAT01Y | Line 57 | COPY CSDAT01Y | ✅ 相符 | Copybook 正確引用 |
| 一致 | Copybook | 6.系統相依性 | CSMSG01Y | Line 58 | COPY CSMSG01Y | ✅ 相符 | Copybook 正確引用 |
| 一致 | 檔案 | 6.系統相依性 | USRSEC (READ) | Line 217-225 | EXEC CICS READ DATASET(WS-USRSEC-FILE) | ✅ 相符 | 檔案存取正確 |
| 遺漏 | 程式 | 6.系統相依性 | COADM01C | Line 237-240 | EXEC CICS XCTL PROGRAM('COADM01C') | ❌ 不符 | 規格書未列出管理員選單程式 COADM01C |
| 一致 | 程式 | 6.系統相依性 | COMEN01C (XCTL) | Line 242-245 | EXEC CICS XCTL PROGRAM('COMEN01C') | ✅ 相符 | 程式呼叫正確 |
| 一致 | BMS Map | 6.系統相依性 | COSGN00 | Line 119-124, 159-166 | MAP('COSGN0A') MAPSET('COSGN00') | ✅ 相符 | BMS Map 正確使用 |
| 遺漏 | Copybook | 6.系統相依性 | COTTL01Y | Line 56 | COPY COTTL01Y | ❌ 不符 | 規格書未列出此 Copybook |
| 遺漏 | Copybook | 6.系統相依性 | DFHAID | Line 61 | COPY DFHAID | ❌ 不符 | 規格書未列出此系統 Copybook |
| 遺漏 | Copybook | 6.系統相依性 | DFHBMSCA | Line 62 | COPY DFHBMSCA | ❌ 不符 | 規格書未列出此系統 Copybook |
| 遺漏 | 處理邏輯 | 3.流程與邏輯 | PF3 鍵處理 | Line 103-105 | WHEN DFHPF3, MOVE CCDA-MSG-THANK-YOU TO WS-MESSAGE | ❌ 不符 | 規格書未描述 PF3 鍵的處理邏輯 |
| 遺漏 | 處理邏輯 | 3.流程與邏輯 | 無效按鍵處理 | Line 106-109 | WHEN OTHER, MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE | ❌ 不符 | 規格書未描述無效按鍵的處理邏輯 |
| 遺漏 | 處理邏輯 | 3.流程與邏輯 | 首次進入處理 | Line 93-96 | IF EIBCALEN = 0, MOVE LOW-VALUES TO COSGN0AO | ❌ 不符 | 規格書未描述首次進入時的初始化邏輯 |
| 遺漏 | 處理邏輯 | 3.流程與邏輯 | 畫面標題資訊填充 | Line 182-211, POPULATE-HEADER-INFO | 設定日期、時間、系統資訊 | ❌ 不符 | 規格書未描述畫面標題資訊的處理 |
| 遺漏 | 輸出欄位 | 4.輸入/輸出 | CDEMO-FROM-TRANID | Line 231 | MOVE WS-TRANID TO CDEMO-FROM-TRANID | ❌ 不符 | 規格書未列出此輸出欄位 |
| 遺漏 | 輸出欄位 | 4.輸入/輸出 | CDEMO-FROM-PROGRAM | Line 232 | MOVE WS-PGMNAME TO CDEMO-FROM-PROGRAM | ❌ 不符 | 規格書未列出此輸出欄位 |
| 遺漏 | 輸出欄位 | 4.輸入/輸出 | CDEMO-PGM-CONTEXT | Line 235 | MOVE ZEROS TO CDEMO-PGM-CONTEXT | ❌ 不符 | 規格書未列出此輸出欄位 |

---

## 總結報告

### 統計數據
- **遺漏項目總數**: 11 項
- **幻覺項目總數**: 0 項
- **不一致項目總數**: 1 項
- **一致項目總數**: 21 項
- **總檢核項目**: 33 項

### 規格書完整度評分
**67.6%** (21 相符 + 1 待確認) / 33 總項目

---

## 建議修正優先順序

### 高優先級（影響功能正確性）
1. **FR-004 功能需求不完整**
   - 問題：規格書僅提及轉向 COMEN01C，但程式碼會根據使用者類型轉向 COADM01C（管理員）或 COMEN01C（一般使用者）
   - 建議：更新功能需求表，明確說明管理員與一般使用者的不同導向邏輯

2. **系統相依性缺少 COADM01C 程式**
   - 問題：程式碼會呼叫 COADM01C，但規格書未列出
   - 建議：在系統相依性表中新增 COADM01C (XCTL)

### 中優先級（影響規格書完整性）
3. **缺少 PF3 鍵處理邏輯**
   - 問題：程式碼實現了 PF3 鍵結束功能，但規格書未描述
   - 建議：在流程與邏輯章節新增 PF3 鍵處理步驟

4. **缺少無效按鍵處理邏輯**
   - 問題：程式碼實現了無效按鍵的錯誤處理，但規格書未描述
   - 建議：在錯誤處理表中新增無效按鍵的處理方式

5. **缺少首次進入處理邏輯**
   - 問題：程式碼判斷 EIBCALEN = 0 進行初始化，但規格書未描述
   - 建議：在流程與邏輯章節新增首次進入的處理步驟

6. **缺少 COMMAREA 輸出欄位**
   - 問題：程式碼設定了 CDEMO-FROM-TRANID、CDEMO-FROM-PROGRAM、CDEMO-PGM-CONTEXT，但規格書未列出
   - 建議：在輸出資料表中新增這些欄位

### 低優先級（補充資訊）
7. **缺少系統 Copybook**
   - 問題：COTTL01Y、DFHAID、DFHBMSCA 未列在系統相依性表中
   - 建議：在系統相依性表中補充這些 Copybook（可標註為系統標準 Copybook）

8. **缺少畫面標題資訊處理**
   - 問題：POPULATE-HEADER-INFO 段落處理日期、時間、系統資訊，但規格書未描述
   - 建議：在流程與邏輯章節補充畫面標題資訊的處理說明

---

## 詳細修正建議

### 1. 更新功能需求表（第 2 章）

**原內容**：
| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-004 | 登入成功後根據使用者類型轉向對應選單 | XCTL PROGRAM('COMEN01C') |

**建議修改為**：
| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-004 | 登入成功後根據使用者類型轉向對應選單 | XCTL PROGRAM('COADM01C') 或 PROGRAM('COMEN01C') |
| FR-006 | 處理 PF3 鍵結束交易 | WHEN DFHPF3 |
| FR-007 | 處理無效按鍵輸入 | WHEN OTHER |
| FR-008 | 首次進入時初始化畫面 | IF EIBCALEN = 0 |

---

### 2. 更新流程與邏輯（第 3 章）

**建議在處理步驟中新增**：
```
0. 判斷是否首次進入 (EIBCALEN = 0)
   - 是 → 初始化畫面，顯示登入畫面
   - 否 → 繼續步驟 1
1. 判斷使用者按鍵：
   - ENTER 鍵 → 繼續步驟 2
   - PF3 鍵 → 顯示感謝訊息，結束交易
   - 其他按鍵 → 顯示「無效按鍵」錯誤訊息
2. 接收使用者輸入的帳號與密碼 (RECEIVE MAP COSGN00)
3. 驗證輸入欄位：
   - 帳號為空 → 顯示「請輸入帳號」錯誤訊息
   - 密碼為空 → 顯示「請輸入密碼」錯誤訊息
   - 皆有輸入 → 繼續步驟 4
4. 以使用者帳號為鍵值讀取 USRSEC 檔案
5. 判斷檔案讀取結果：
   - NOTFND → 顯示「帳號不存在」錯誤訊息
   - NORMAL → 繼續步驟 6
   - 其他錯誤 → 顯示「無法驗證使用者」錯誤訊息
6. 比對輸入密碼與檔案中的密碼：
   - 相符 → 繼續步驟 7
   - 不符 → 顯示「密碼錯誤」訊息
7. 儲存使用者資訊至 COMMAREA (CDEMO-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-USER-ID, CDEMO-USER-TYPE, CDEMO-PGM-CONTEXT)
8. 根據使用者類型決定後續導向：
   - 管理員 (SEC-USR-TYPE = 'A') → XCTL 至 COADM01C (管理員選單)
   - 一般使用者 (SEC-USR-TYPE = 'U') → XCTL 至 COMEN01C (主選單)
```

---

### 3. 更新輸入/輸出（第 4 章）

**建議在輸出資料表中新增**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CDEMO-FROM-TRANID | PIC X(4) | COMMAREA | COCOM01Y | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y | 來源程式名稱 |
| CDEMO-PGM-CONTEXT | PIC 9(1) | COMMAREA | COCOM01Y | 程式執行環境 (0=首次進入) |

---

### 4. 更新限制條件（第 5 章）

**建議在錯誤處理表中新增**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 無效按鍵 | Invalid key pressed ... | 顯示訊息，停留登入畫面 | WHEN OTHER (EIBAID) |

---

### 5. 更新系統相依性（第 6 章）

**建議修改為**：
| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00 | BMS Map 定義 |
| Copybook | CSUSR01Y | 使用者記錄結構 (SEC-USER-DATA) |
| Copybook | COCOM01Y | COMMAREA 結構 (CARDDEMO-COMMAREA) |
| Copybook | COTTL01Y | 畫面標題資料結構 |
| Copybook | CSDAT01Y | 日期/時間資料結構 |
| Copybook | CSMSG01Y | 訊息定義 (CCDA-MSG-*) |
| Copybook | DFHAID | CICS 系統 Copybook (按鍵定義) |
| Copybook | DFHBMSCA | CICS 系統 Copybook (BMS 屬性定義) |
| 檔案 | USRSEC | 使用者安全檔 (READ) |
| 程式 | COADM01C | 管理員選單程式 (XCTL) |
| 程式 | COMEN01C | 主選單程式 (XCTL) |
| BMS Map | COSGN00 | 登入畫面 |

---

## 結論

此規格書整體品質良好，核心功能描述正確，但在以下方面需要補充：

1. **管理員與一般使用者的分流邏輯**：這是功能性的重要差異，必須在規格書中明確說明
2. **按鍵處理邏輯**：PF3 鍵和無效按鍵的處理應該記錄在規格書中
3. **COMMAREA 欄位完整性**：所有傳遞至下一個程式的欄位都應該在輸出資料表中列出
4. **系統相依性完整性**：所有使用的 Copybook 和呼叫的程式都應該列在系統相依性表中

建議優先修正高優先級項目，以確保規格書能正確反映程式的實際功能。

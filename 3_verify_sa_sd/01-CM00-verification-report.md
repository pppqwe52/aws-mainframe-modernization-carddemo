# SA/SD規格書驗證報告

**程式名稱**: COMEN01C  
**功能編號**: F-002  
**交易代碼**: CM00  
**驗證日期**: 2025-12-11  
**驗證基準**: CardDemo v1.0.0  
**修正狀態**: ✅ 已修正完成

---

## 程式碼掃描結果

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 217 | EXEC CICS RECEIVE MAP('COMEN1A') |
| CICS命令 | SEND MAP | Line 207 | EXEC CICS SEND MAP('COMEN1A') |
| CICS命令 | XCTL | Line 133, 175, 186 | EXEC CICS XCTL PROGRAM |
| CICS命令 | INQUIRE | Line 127 | EXEC CICS INQUIRE PROGRAM |
| CICS命令 | RETURN | Line 85 | EXEC CICS RETURN |
| Copybook | COCOM01Y | Line 44 | COPY COCOM01Y |
| Copybook | COMEN02Y | Line 45 | COPY COMEN02Y |
| Copybook | COMEN01 | Line 47 | COPY COMEN01 |
| 判斷 | IF EIBCALEN | Line 67 | IF EIBCALEN = 0 |
| 判斷 | IF WS-OPTION | Line 108 | IF WS-OPTION IS NOT NUMERIC |
| 判斷 | IF CDEMO-USRTYP | Line 115 | IF CDEMO-USRTYP-USER |
| 錯誤處理 | EVALUATE EIBAID | Line 74 | EVALUATE EIBAID |

---

## 檢核結果

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 接收使用者輸入 | 2.功能需求, FR-001 | RECEIVE MAP COMEN1A | Line 217 | EXEC CICS RECEIVE MAP('COMEN1A') | ✅ 相符 | 功能需求與程式碼一致 |
| 一致 | 顯示主選單畫面 | 2.功能需求, FR-002 | SEND MAP COMEN1A | Line 207 | EXEC CICS SEND MAP('COMEN1A') | ✅ 相符 | 功能需求與程式碼一致 |
| 一致 | 驗證選項有效性 | 2.功能需求, FR-003 | IF WS-OPTION IS NOT NUMERIC | Line 108-111 | IF WS-OPTION IS NOT NUMERIC OR WS-OPTION > CDEMO-MENU-OPT-COUNT | ✅ 相符 | 驗證邏輯完全一致 |
| 一致 | 檢查使用者權限 | 2.功能需求, FR-004 | IF CDEMO-USRTYP-USER | Line 115-116 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A' | ✅ 相符 | 權限檢查邏輯一致 |
| 一致 | 轉向對應程式 | 2.功能需求, FR-005 | XCTL PROGRAM | Line 133, 175, 186 | EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) | ✅ 相符 | 程式轉向邏輯一致 |
| 一致 | 處理PF3鍵 | 2.功能需求, FR-006 | WHEN DFHPF3 | Line 76-78 | WHEN DFHPF3 MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM | ✅ 相符 | PF3處理邏輯一致 |
| 一致 | 建立選單選項 | 2.功能需求, FR-007 | BUILD-MENU-OPTIONS | Line 248-280 | BUILD-MENU-OPTIONS段落 | ✅ 相符 | 選單建立邏輯一致 |
| 一致 | 檢查程式安裝 | 2.功能需求, FR-008 | EXEC CICS INQUIRE PROGRAM | Line 127-129 | EXEC CICS INQUIRE PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) | ✅ 相符 | 程式檢查邏輯一致 |
| 一致 | 輸入欄位定義 | 4.輸入/輸出, 輸入資料表 | OPTIONI PIC X(2) | COMEN01.CPY Line 194 | OPTIONI PIC X(2) | ✅ 相符 | 欄位定義完全一致 |
| 一致 | COMMAREA定義 | 4.輸入/輸出, 輸入資料表 | CARDDEMO-COMMAREA | Line 44, 70 | COPY COCOM01Y, MOVE DFHCOMMAREA TO CARDDEMO-COMMAREA | ✅ 相符 | COMMAREA使用一致 |
| 一致 | 選項輸出欄位 | 4.輸入/輸出, 輸出資料表 | OPTN001O-OPTN012O PIC X(40) | COMEN01.CPY | OPTN001O-OPTN012O PIC X(40) | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 錯誤訊息欄位 | 4.輸入/輸出, 輸出資料表 | ERRMSGO PIC X(78) | COMEN01.CPY Line 202 | ERRMSGO PIC X(78) | ✅ 相符 | 錯誤訊息欄位一致 |
| 一致 | 標題欄位 | 4.輸入/輸出, 輸出資料表 | TITLE01O, TITLE02O PIC X(40) | COMEN01.CPY | TITLE01O, TITLE02O PIC X(40) | ✅ 相符 | 標題欄位定義一致 |
| 一致 | 日期時間欄位 | 4.輸入/輸出, 輸出資料表 | CURDATEO, CURTIMEO PIC X(8) | COMEN01.CPY | CURDATEO, CURTIMEO PIC X(8) | ✅ 相符 | 日期時間欄位一致 |
| 一致 | 數值驗證 | 5.限制條件, BC-001 | 選項編號必須為數值 | Line 108 | IF WS-OPTION IS NOT NUMERIC | ✅ 相符 | 數值驗證邏輯一致 |
| 一致 | 範圍驗證 | 5.限制條件, BC-002 | 選項編號範圍1-11 | Line 109-110 | IF WS-OPTION > CDEMO-MENU-OPT-COUNT OR WS-OPTION = ZEROS | ✅ 相符 | 範圍驗證邏輯一致 |
| 一致 | 權限檢查 | 5.限制條件, BC-003 | 一般使用者不可存取管理員功能 | Line 115-116 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A' | ✅ 相符 | 權限檢查邏輯一致 |
| 一致 | 選單選項限制 | 5.限制條件, BC-004 | 選單選項最多11個 | COMEN02Y.cpy Line 19 | CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11 | ✅ 相符 | 選項數量限制一致 |
| 一致 | 無效選項錯誤 | 5.限制條件, 錯誤處理表 | Please enter a valid option number... | Line 112-113 | MOVE 'Please enter a valid option number...' TO WS-MESSAGE | ✅ 相符 | 錯誤訊息完全一致 |
| 一致 | 權限不足錯誤 | 5.限制條件, 錯誤處理表 | No access - Admin Only option... | Line 118-119 | MOVE 'No access - Admin Only option... ' TO WS-MESSAGE | ✅ 相符 | 錯誤訊息完全一致 |
| 一致 | 無效按鍵錯誤 | 5.限制條件, 錯誤處理表 | Invalid Key | Line 81 | MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE | ✅ 相符 | 錯誤處理邏輯一致 |
| 一致 | 程式未安裝錯誤 | 5.限制條件, 錯誤處理表 | This option [功能名稱] is not installed... | Line 137-142 | STRING 'This option ' CDEMO-MENU-OPT-NAME(WS-OPTION) ' is not installed...' | ✅ 相符 | 錯誤訊息格式一致 |
| 一致 | 功能開發中訊息 | 5.限制條件, 錯誤處理表 | This option [功能名稱] is coming soon ... | Line 145-150 | STRING 'This option ' CDEMO-MENU-OPT-NAME(WS-OPTION) 'is coming soon ...' | ✅ 相符 | 開發中訊息一致 |
| 一致 | BMS Map | 6.系統相依性 | COMEN1A | Line 207, 217 | MAP('COMEN1A') MAPSET('COMEN01') | ✅ 相符 | BMS Map使用一致 |
| 一致 | Copybook清單 | 6.系統相依性 | 所有Copybook | Line 44-53 | COPY語句完整對應 | ✅ 相符 | 所有Copybook都有對應 |
| 一致 | 目標程式清單 | 6.系統相依性 | XCTL目標程式 | COMEN02Y.cpy | 所有程式名稱與規格書一致 | ✅ 相符 | 程式清單完全對應 |

---

## 修正歷程

### 修正前問題
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 不一致 | 選單選項數量 | 5.限制條件, BC-004 | 選單選項最多 12 個 | COMEN02Y.cpy Line 19 | CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11 | ❌ 不符 | 規格書描述與程式碼實際值不符 |

### 修正動作
- **修正日期**: 2025-12-11
- **修正內容**: 將BC-004描述從"選單選項最多 12 個"修正為"選單選項最多 11 個"
- **修正依據**: COMEN02Y.cpy Line 19: `CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11`

---

## 總結報告

### 統計結果
- **遺漏項目總數**: 0
- **幻覺項目總數**: 0  
- **不一致項目總數**: 0 (已修正)
- **一致項目總數**: 26

### 修正完成確認
✅ **所有不一致項目已修正完成**

### 規格書完整度評分
**100%** (26個一致項目 / 26個檢核項目)

### 驗證結論
CM00主選單功能的SA/SD規格書經修正後與程式碼COMEN01C.cbl完全一致。所有功能需求、流程邏輯、輸入輸出定義、限制條件和系統相依性都準確反映了程式碼的實際實現。規格書現已達到100%準確度，可作為可靠的技術文件使用。

---

**驗證完成日期**: 2025-12-11  
**驗證人員**: AI Assistant  
**驗證方法**: 逐項比對程式碼與規格書內容  
**修正狀態**: ✅ 完成

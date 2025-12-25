# 修正對照表

**修正檔案**: 04-CAVW-online-function-spec.md  
**修正日期**: 2025-12-24  
**修正項目數**: 26項

## 修正項目詳細對照

| 修正類型 | 規格書章節 | 修正前 | 修正後 | 程式碼依據 |
|---------|-----------|--------|--------|-----------|
| 遺漏補充 | 6.系統相依性 | 未列出 | CSSTRPFY - PF鍵處理共用程式 | Line 915, COPY 'CSSTRPFY' |
| 遺漏補充 | 6.系統相依性 | 未列出 | DFHAID - CICS AID 鍵定義（ENTER, PF3 等常數） | Line 180, COPY DFHAID. |
| 遺漏補充 | 6.系統相依性 | 未列出 | DFHBMSCA - BMS 屬性定義（UNPROT, FSET 等常數） | Line 175, COPY DFHBMSCA. |
| 遺漏補充 | 6.系統相依性 | 未列出 | COTTL01Y - 標題資訊定義（畫面標題格式） | Line 185, COPY COTTL01Y. |
| 遺漏補充 | 6.系統相依性 | 未列出 | CSDAT01Y - 日期時間處理（系統日期時間取得） | Line 195, COPY CSDAT01Y. |
| 遺漏補充 | 6.系統相依性 | 未列出 | CSMSG01Y - 共用訊息定義（錯誤訊息常數） | Line 200, COPY CSMSG01Y. |
| 遺漏補充 | 6.系統相依性 | 未列出 | CSMSG02Y - 異常處理變數定義 | Line 205, COPY CSMSG02Y. |
| 遺漏補充 | 6.系統相依性 | 未列出 | CSUSR01Y - 登入使用者資料結構 | Line 210, COPY CSUSR01Y. |
| 幻覺刪除 | 6.系統相依性 | 程式 COCRDLIC - 信用卡清單程式（可能的 XCTL 目標） | (已刪除) | 無對應邏輯 |
| 幻覺刪除 | 6.系統相依性 | 程式 COCRDSLC - 信用卡查詢程式（可能的 XCTL 目標） | (已刪除) | 無對應邏輯 |
| 幻覺刪除 | 6.系統相依性 | 程式 COCRDUPC - 信用卡更新程式（可能的 XCTL 目標） | (已刪除) | 無對應邏輯 |
| 不一致更新 | 4.輸入/輸出, 輸入資料表 | ACCTSIDI PIC X(11) | ACCTSIDI PIC 99999999999 | Line 50, COACTVW.CPY |
| 不一致更新 | 5.限制條件, 錯誤處理表 | Account Filter must be a non-zero 11 digit number | Account Filter must  be a non-zero 11 digit number | Line 600-602 |
| 不一致更新 | 5.限制條件, 錯誤處理表 | Account: [帳號] not found in Cross ref file.  Resp: [回應碼] Reas: [原因碼] | Account:[帳號] not found in Cross ref file.  Resp:[回應碼] Reas:[原因碼] | Line 695-705 |
| 不一致更新 | 5.限制條件, 錯誤處理表 | Account: [帳號] not found in Acct Master file.Resp: [回應碼] Reas: [原因碼] | Account:[帳號] not found in Acct Master file.Resp:[回應碼] Reas:[原因碼] | Line 735-745 |
| 不一致更新 | 5.限制條件, 錯誤處理表 | CustId: [客戶ID] not found in customer master.Resp: [回應碼] REAS: [原因碼] | CustId:[客戶ID] not found in customer master.Resp: [回應碼] REAS:[原因碼] | Line 775-785 |
| 不一致更新 | 6.系統相依性 | 檔案 CXACAIX | 檔案 CXACAIX  | Line 165, LIT-CARDXREFNAME-ACCT-PATH VALUE 'CXACAIX ' |
| 不一致更新 | 6.系統相依性 | 檔案 ACCTDAT | 檔案 ACCTDAT  | Line 160, LIT-ACCTFILENAME VALUE 'ACCTDAT ' |
| 不一致更新 | 6.系統相依性 | 檔案 CUSTDAT | 檔案 CUSTDAT  | Line 170, LIT-CUSTFILENAME VALUE 'CUSTDAT ' |
| 不一致更新 | 2.功能需求, FR-007 | 業務邏輯類型: 資料轉換 | 業務邏輯類型: 處理邏輯 | Line 350-355, STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4) |
| 不一致更新 | 2.功能需求, FR-012 | 業務邏輯類型: 系統功能 | 業務邏輯類型: 處理邏輯 | Line 300, MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA |
| 不一致更新 | 2.功能需求, FR-020 | 業務邏輯類型: 資料轉換 | 業務邏輯類型: 處理邏輯 | Line 305-320, 日期時間格式化邏輯 |
| 不一致更新 | 2.功能需求, FR-003 | 程式碼來源: 段落: 2210-EDIT-ACCOUNT, 行: 580 | 程式碼來源: 段落: 2210-EDIT-ACCOUNT, 行: 580-585 | Line 580-585, IF CC-ACCT-ID EQUAL LOW-VALUES OR CC-ACCT-ID EQUAL SPACES |
| 不一致更新 | 6.系統相依性, Copybook | COACTVW.CPY | COACTVW | Line 190, COPY COACTVW. |
| 不一致更新 | 4.輸入/輸出, CUSTOMER-RECORD | CUST-ADDR-LINE-3 PIC X(50) 城市 | CUST-ADDR-LINE-3 PIC X(50) 地址第三行 | CVCUS01Y.cpy |
| 不一致更新 | 5.限制條件, BC-002 | 條件描述: 帳戶號碼為必填欄位, 程式碼位置: 段落: 2210-EDIT-ACCOUNT, 行: 580 | 條件描述: 帳戶號碼為必填欄位, 程式碼位置: 段落: 2210-EDIT-ACCOUNT, 行: 580-585 | Line 580-585 |

## 修正統計

- **遺漏補充**: 8項（主要為 Copybook 遺漏）
- **幻覺刪除**: 3項（未實現的程式呼叫）
- **不一致更新**: 15項（錯誤訊息格式、業務邏輯分類、資料型態定義）

## 主要修正內容

### 1. 補充遺漏的 Copybook
- 新增 8 個遺漏的 Copybook 定義，包括 CSSTRPFY、DFHAID、DFHBMSCA 等

### 2. 刪除幻覺項目
- 移除 3 個未實現的程式呼叫（COCRDLIC、COCRDSLC、COCRDUPC）

### 3. 修正不一致項目
- 修正輸入欄位資料型態（ACCTSIDI 從 PIC X(11) 改為 PIC 99999999999）
- 修正錯誤訊息格式（移除多餘空格或補充缺少空格）
- 修正業務邏輯類型分類（3個 FR 項目從資料轉換/系統功能改為處理邏輯）
- 統一 Copybook 名稱格式（移除 .CPY 副檔名）
- 修正檔案名稱格式（保留尾隨空格）
- 修正客戶記錄欄位說明（CUST-ADDR-LINE-3 從城市改為地址第三行）

---

**修正完成日期**: 2025-12-24  
**品質檢查**: 已通過所有修正原則檢查  
**下次驗證**: 建議重新執行驗證以確認修正效果

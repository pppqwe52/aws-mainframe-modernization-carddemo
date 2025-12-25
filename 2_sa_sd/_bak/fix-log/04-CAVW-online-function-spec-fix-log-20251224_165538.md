# SA/SD規格書修正對照表

**修正檔案**: 04-CAVW-online-function-spec.md  
**修正日期**: 2025-12-24  
**驗證報告**: /3_verify_sa_sd/04-CAVW-verification-report.md  

## 修正統計
- 遺漏補充：8項
- 幻覺刪除：3項  
- 不一致更新：15項
- **總計修正項目：26項**

## 詳細修正對照表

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
| 不一致更新 | 6.系統相依性 | CXACAIX  | CXACAIX  | Line 165, LIT-CARDXREFNAME-ACCT-PATH VALUE 'CXACAIX ' |
| 不一致更新 | 6.系統相依性 | ACCTDAT  | ACCTDAT  | Line 160, LIT-ACCTFILENAME VALUE 'ACCTDAT ' |
| 不一致更新 | 6.系統相依性 | CUSTDAT  | CUSTDAT  | Line 170, LIT-CUSTFILENAME VALUE 'CUSTDAT ' |
| 不一致更新 | 2.功能需求, FR-007 | 業務邏輯類型: 資料轉換 | 業務邏輯類型: 處理邏輯 | Line 350-355, STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4) |
| 不一致更新 | 2.功能需求, FR-012 | 業務邏輯類型: 系統功能 | 業務邏輯類型: 處理邏輯 | Line 300, MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA |
| 不一致更新 | 2.功能需求, FR-020 | 業務邏輯類型: 資料轉換 | 業務邏輯類型: 處理邏輯 | Line 305-320, 日期時間格式化邏輯 |
| 不一致更新 | 2.功能需求, FR-003 | 程式碼來源: 段落: 2210-EDIT-ACCOUNT, 行: 580 | 程式碼來源: 段落: 2210-EDIT-ACCOUNT, 行: 580-585 | Line 580-585, IF CC-ACCT-ID EQUAL LOW-VALUES OR CC-ACCT-ID EQUAL SPACES |
| 不一致更新 | 6.系統相依性 | Copybook 名稱包含 .CPY 副檔名 | Copybook 名稱不含副檔名 | Line 190, COPY COACTVW. |
| 不一致更新 | 4.輸入/輸出, CUSTOMER-RECORD | CUST-ADDR-LINE-3 PIC X(50) 城市 | CUST-ADDR-LINE-3 PIC X(50) 地址第三行 | CVCUS01Y.cpy |
| 不一致更新 | 5.限制條件, BC-002 | 條件描述: 帳戶號碼為必填欄位, 程式碼位置: 段落: 2210-EDIT-ACCOUNT, 行: 580 | 條件描述: 帳戶號碼為必填欄位, 程式碼位置: 段落: 2210-EDIT-ACCOUNT, 行: 580-585 | Line 580-585 |

## 修正說明

### 遺漏補充項目 (8項)
1. **CSSTRPFY**: PF鍵處理共用程式，程式中有 COPY 'CSSTRPFY' 語句
2. **DFHAID**: CICS AID 鍵定義，提供 ENTER, PF3 等常數
3. **DFHBMSCA**: BMS 屬性定義，提供 UNPROT, FSET 等常數  
4. **COTTL01Y**: 標題資訊定義，用於畫面標題格式
5. **CSDAT01Y**: 日期時間處理，用於系統日期時間取得
6. **CSMSG01Y**: 共用訊息定義，提供錯誤訊息常數
7. **CSMSG02Y**: 異常處理變數定義
8. **CSUSR01Y**: 登入使用者資料結構

### 幻覺刪除項目 (3項)
1. **COCRDLIC**: 程式中無呼叫此信用卡清單程式的邏輯
2. **COCRDSLC**: 程式中無呼叫此信用卡查詢程式的邏輯  
3. **COCRDUPC**: 程式中無呼叫此信用卡更新程式的邏輯

### 不一致更新項目 (15項)
1. **輸入欄位型態**: ACCTSIDI 實際為數值型態 PIC 99999999999，非文字型態
2. **錯誤訊息格式**: 修正程式碼中實際的空格位置和格式
3. **業務邏輯分類**: FR-007, FR-012, FR-020 應歸類為「處理邏輯」而非「資料轉換」或「系統功能」
4. **程式碼來源標註**: 補充完整的行號範圍
5. **Copybook 命名**: 統一不含 .CPY 副檔名的格式
6. **客戶記錄欄位**: CUST-ADDR-LINE-3 實際為地址第三行，非城市

## 品質檢查結果

修正後的規格書已通過以下檢查：
- [x] 所有「❌ 不符」的項目都已修正
- [x] 修正內容與程式碼完全一致  
- [x] 表格格式正確（欄位對齊、分隔符號正確）
- [x] 編號連續無跳號（FR-001, FR-002...）
- [x] 修正記錄已加入檔案開頭
- [x] 修正對照表已產出
- [x] 原有的章節結構（1-6項）未改變
- [x] Mermaid循序圖語法正確

---

**修正完成日期**: 2025-12-24  
**修正人員**: AI Assistant  
**輸出檔案**: 04-CAVW-online-function-spec-fixed.md

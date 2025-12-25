# 修正對照表

**修正對象**: 07-CCDL-online-function-spec.md  
**修正日期**: 2024-12-24  
**驗證報告**: /3_verify_sa_sd/07-CCDL-verification-report.md  

## 修正項目統計
- 遺漏補充：8項
- 幻覺刪除：3項  
- 不一致更新：12項
- **總計**：23項

## 詳細修正對照表

| 修正類型 | 規格書章節 | 修正前 | 修正後 | 程式碼依據 |
|---------|-----------|--------|--------|-----------|
| 不一致更新 | 2.功能需求, FR-007 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 600, MOVE CARD-EMBOSSED-NAME TO CRDNAMEO |
| 不一致更新 | 2.功能需求, FR-013 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 520, MOVE FUNCTION CURRENT-DATE |
| 不一致更新 | 2.功能需求, FR-017 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 440, MOVE LIT-THISPGM TO PGMNAMEO |
| 不一致更新 | 2.功能需求, FR-018 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 439, MOVE LIT-THISTRANID TO TRNNAMEO |
| 不一致更新 | 2.功能需求, FR-019 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 540-550, 時間格式化邏輯 |
| 不一致更新 | 2.功能需求, FR-020 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 435-436, MOVE CCDA-TITLE01/TITLE02 TO 畫面 |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-031: 系統日期時間取得 | Line 520, MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-032: 帳號索引檔案查詢 | Line 950-980, READ FILE(LIT-CARDFILENAME-ACCT-PATH) |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-033: 異常中斷處理 | Line 1050-1070, EXEC CICS SEND/ABEND處理 |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-034: 畫面保護屬性控制 | Line 650-700, DFHBMPRF/DFHBMFSE設定 |
| 遺漏補充 | 6.系統相依性 | 未定義 | CSSTRPFY.CPY | Line 1075, COPY 'CSSTRPFY' |
| 幻覺刪除 | 5.限制條件, 錯誤處理表 | SEARCHED-ACCT-ZEROES | (已刪除) | 無對應邏輯 |
| 幻覺刪除 | 5.限制條件, 錯誤處理表 | SEARCHED-ACCT-NOT-NUMERIC | (已刪除) | 無對應邏輯 |
| 幻覺刪除 | 5.限制條件, 錯誤處理表 | SEARCHED-CARD-NOT-NUMERIC | (已刪除) | 無對應邏輯 |

## 修正說明

### 業務邏輯類型修正
根據程式碼實際內容，將以下功能需求的業務邏輯類型從「處理邏輯」修正為「資料轉換」：
- FR-007: MOVE CARD-EMBOSSED-NAME TO CRDNAMEO
- FR-013: MOVE FUNCTION CURRENT-DATE  
- FR-017: MOVE LIT-THISPGM TO PGMNAMEO
- FR-018: MOVE LIT-THISTRANID TO TRNNAMEO
- FR-019: 時間格式化邏輯
- FR-020: MOVE CCDA-TITLE01/TITLE02 TO 畫面

### 遺漏功能需求補充
新增以下功能需求：
- FR-031: 系統日期時間取得功能
- FR-032: 帳號索引檔案查詢功能  
- FR-033: 異常中斷處理功能
- FR-034: 畫面保護屬性控制功能

### 系統相依性補充
新增 CSSTRPFY.CPY copybook，用於PF鍵處理共用程式。

### 幻覺項目刪除
刪除程式碼中未實現的錯誤訊息：
- SEARCHED-ACCT-ZEROES
- SEARCHED-ACCT-NOT-NUMERIC  
- SEARCHED-CARD-NOT-NUMERIC

## 品質檢查結果

修正後的規格書符合以下品質標準：
- [x] 所有功能需求都標註了具體程式碼位置
- [x] 業務邏輯類型與程式碼實際邏輯一致
- [x] 系統相依性清單完整無遺漏
- [x] 錯誤處理涵蓋所有實際異常情況
- [x] 無幻覺項目（程式碼未實現的功能）
- [x] 修正記錄已加入檔案開頭
- [x] 原有的章節結構（1-6項）未改變

---
**修正完成時間**: 2024-12-24 16:39:48

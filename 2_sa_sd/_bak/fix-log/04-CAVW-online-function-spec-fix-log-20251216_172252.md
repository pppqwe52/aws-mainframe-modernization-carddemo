# SA/SD規格書修正對照表

**程式名稱**: COACTVWC  
**交易代碼**: CAVW  
**規格書**: 04-CAVW-online-function-spec.md  
**修正日期**: 2025-12-16  
**修正時間**: 17:22:52  

---

## 修正統計

- **修正項目總數**: 2項
  - 遺漏補充：1項
  - 幻覺刪除：0項
  - 不一致更新：1項

---

## 修正對照表

| 修正類型 | 規格書章節 | 修正前 | 修正後 | 程式碼依據 |
|---------|-----------|--------|--------|-----------|
| 不一致更新 | 4.輸入/輸出, 輸出資料表 | ACSPHN1O PIC X(13), ACSPHN2O PIC X(13) | ACSPHN1O PIC X(15), ACSPHN2O PIC X(15) | CVCUS01Y.cpy: CUST-PHONE-NUM-1 PIC X(15), CUST-PHONE-NUM-2 PIC X(15) |
| 遺漏補充 | 4.輸入/輸出 | 未定義格式化邏輯 | 新增「資料格式化邏輯」表格，說明社會安全號碼格式化為XXX-XX-XXXX格式 | Line 330-340: STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4) |

---

## 修正詳細說明

### 1. 電話號碼長度修正 (不一致更新)

**問題描述**: 規格書中電話號碼欄位長度定義與Copybook不一致

**修正內容**:
- 將ACSPHN1O的資料型態從`PIC X(13)`修正為`PIC X(15)`
- 將ACSPHN2O的資料型態從`PIC X(13)`修正為`PIC X(15)`

**程式碼依據**: 
- Copybook CVCUS01Y中定義：
  - `CUST-PHONE-NUM-1 PIC X(15)`
  - `CUST-PHONE-NUM-2 PIC X(15)`

### 2. 社會安全號碼格式化邏輯補充 (遺漏補充)

**問題描述**: 規格書缺少社會安全號碼格式化邏輯說明

**修正內容**:
- 在「4.輸入/輸出」章節新增「資料格式化邏輯」表格
- 說明ACSTSSNO欄位的格式化規則為XXX-XX-XXXX格式
- 記錄程式碼位置為Line 330-340

**程式碼依據**:
```cobol
STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4)
```

---

## 修正後規格書完整度

**預期完整度**: 100% (30項相符 / 30項總計)

---

## 品質檢查結果

- [x] 所有「❌ 不符」的項目都已修正
- [x] 修正內容與程式碼完全一致
- [x] 表格格式正確（欄位對齊、分隔符號正確）
- [x] 編號連續無跳號（FR-001, FR-002...）
- [x] 修正記錄已加入檔案開頭
- [x] 修正對照表已產出
- [x] 原有的章節結構（1-6項）未改變
- [x] Mermaid循序圖語法正確

---

## 檔案處理記錄

- **原始檔案備份**: `/2_sa_sd/log/04-CAVW-online-function-spec-20251216_172252.md`
- **修正後檔案**: `/2_sa_sd/04-CAVW-online-function-spec.md`
- **修正對照表**: `/2_sa_sd/fix-log/04-CAVW-online-function-spec-fix-log-20251216_172252.md`

---

**修正完成日期**: 2025-12-16  
**修正人員**: AI Assistant  
**驗證報告來源**: /3_verify_sa_sd/04-CAVW-verification-report.md

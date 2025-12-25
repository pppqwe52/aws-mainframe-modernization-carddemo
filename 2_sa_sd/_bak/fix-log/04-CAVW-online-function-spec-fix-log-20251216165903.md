# SA/SD規格書修正對照表

**程式名稱**: COACTVWC  
**交易代碼**: CAVW  
**修正日期**: 2025-12-16  
**修正時間**: 16:59:03  

---

## 修正項目統計

- **遺漏補充**: 12項
- **幻覺刪除**: 0項  
- **不一致更新**: 5項
- **總修正項目**: 17項

---

## 修正對照表

| 修正類型 | 規格書章節 | 修正前 | 修正後 | 程式碼依據 |
|---------|-----------|--------|--------|-----------|
| 不一致更新 | 4.輸入/輸出, 輸入資料表 | ACCTSIDI PIC X(11) | ACCTSIDI PIC 99999999999 | BMS Map COACTVW.CPY Line 60 |
| 不一致更新 | 4.輸入/輸出, 輸出資料表 | ACSPHN1O PIC X(15) | ACSPHN1O PIC X(13) | BMS Map COACTVW.CPY Line 425 |
| 不一致更新 | 4.輸入/輸出, 輸出資料表 | ACSPHN2O PIC X(15) | ACSPHN2O PIC X(13) | BMS Map COACTVW.CPY Line 435 |
| 不一致更新 | 4.輸入/輸出, 輸出資料表 | ACSZIPCO PIC X(10) | ACSZIPCO PIC X(5) | BMS Map COACTVW.CPY Line 410 |
| 不一致更新 | 4.輸入/輸出, 輸出資料表 | ACSTSSNO PIC X(11) | ACSTSSNO PIC X(12) | BMS Map COACTVW.CPY Line 356 |
| 遺漏補充 | 3.流程與邏輯, 處理步驟 | 未定義 | 9200-GETCARDXREF-BYACCT段落：卡片交叉參照查詢處理 | Line 508-540 |
| 遺漏補充 | 3.流程與邏輯, 處理步驟 | 未定義 | 9300-GETACCTDATA-BYACCT段落：帳戶資料查詢處理 | Line 548-580 |
| 遺漏補充 | 3.流程與邏輯, 處理步驟 | 未定義 | 9400-GETCUSTDATA-BYCUST段落：客戶資料查詢處理 | Line 588-620 |
| 遺漏補充 | 5.限制條件, 錯誤處理表 | 未定義 | 'Account number must be a non zero 11 digit number' | Line 465 |
| 遺漏補充 | 5.限制條件, 錯誤處理表 | 未定義 | 'Account:' + WS-CARD-RID-ACCT-ID-X + ' not found in Cross ref file' | Line 520-527 |
| 遺漏補充 | 5.限制條件, 錯誤處理表 | 未定義 | 'Account:' + WS-CARD-RID-ACCT-ID-X + ' not found in Acct Master file' | Line 560-567 |
| 遺漏補充 | 5.限制條件, 錯誤處理表 | 未定義 | 'CustId:' + WS-CARD-RID-CUST-ID-X + ' not found in customer master' | Line 600-607 |
| 遺漏補充 | 4.輸入/輸出, 工作變數表 | 未定義 | WS-FILE-READ-FLAGS結構 | Line 83-86 |
| 遺漏補充 | 4.輸入/輸出, 工作變數表 | 未定義 | WS-FILE-ERROR-MESSAGE結構 | Line 87-102 |
| 遺漏補充 | 4.輸入/輸出, 工作變數表 | 未定義 | WS-LONG-MSG | Line 107-108 |
| 遺漏補充 | 4.輸入/輸出, 工作變數表 | 未定義 | WS-INFO-MSG相關88條件 | Line 109-115 |
| 遺漏補充 | 4.輸入/輸出, 工作變數表 | 未定義 | WS-RETURN-MSG相關88條件 | Line 116-140 |

---

## 修正說明

### 不一致項目修正
1. **ACCTSIDI欄位型態**: 根據BMS Map實際定義，從字元型態改為數字型態
2. **電話號碼欄位長度**: 根據BMS Map實際定義，從15位改為13位
3. **郵遞區號欄位長度**: 根據BMS Map實際定義，從10位改為5位
4. **社會安全號碼長度**: 根據BMS Map實際定義，從11位改為12位

### 遺漏項目補充
1. **處理段落**: 補充三個主要查詢處理段落的說明
2. **錯誤訊息**: 補充程式碼中實際使用的錯誤訊息定義
3. **工作變數**: 補充關鍵的工作變數結構和條件定義

---

**修正完成時間**: 2025-12-16 16:59:03

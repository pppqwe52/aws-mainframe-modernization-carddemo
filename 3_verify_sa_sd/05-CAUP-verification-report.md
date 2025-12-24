# SA/SD 驗證報告 - CAUP 帳戶更新功能

**驗證日期**: 2025-12-16  
**規格書**: 2_sa_sd/05-CAUP-online-function-spec.md  
**程式**: app/cbl/COACTUPC.cbl  
**交易代碼**: CAUP  

## 程式碼掃描結果

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 1100+ | EXEC CICS RECEIVE MAP(LIT-THISMAP) |
| CICS命令 | SEND MAP | Line 3400+ | EXEC CICS SEND MAP(CCARD-NEXT-MAP) |
| CICS命令 | READ FILE | Line 9200+ | EXEC CICS READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) |
| CICS命令 | READ FILE | Line 9300+ | EXEC CICS READ DATASET(LIT-ACCTFILENAME) |
| CICS命令 | READ FILE | Line 9400+ | EXEC CICS READ DATASET(LIT-CUSTFILENAME) |
| CICS命令 | REWRITE FILE | Line 9600+ | EXEC CICS REWRITE FILE(LIT-ACCTFILENAME) |
| CICS命令 | REWRITE FILE | Line 9600+ | EXEC CICS REWRITE FILE(LIT-CUSTFILENAME) |
| Copybook | COPY | Line 400+ | COPY CVCRD01Y, COACTUP, CVACT01Y, CVACT03Y, CVCUS01Y |
| 檔案 | ACCTDAT | Line 9300+ | 帳戶主檔 READ/REWRITE |
| 檔案 | CUSTDAT | Line 9400+ | 客戶主檔 READ/REWRITE |
| 檔案 | CXACAIX | Line 9200+ | 卡片帳戶關聯檔 READ |

## 檢核結果

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | BMS Map名稱 | 6.系統相依性 | 未定義 | Line 580+ | LIT-THISMAP VALUE 'CACTUPA' | ❌ 不符 | 規格書缺少實際BMS Map名稱 |
| 遺漏 | 詳細輸入驗證 | 5.限制條件 | 簡化描述 | Line 1200+ | 完整的欄位驗證邏輯 | ❌ 不符 | 規格書缺少詳細驗證規則 |
| 遺漏 | 電話號碼驗證 | 5.限制條件 | 未定義 | Line 1260+ | US-PHONE-NUM驗證邏輯 | ❌ 不符 | 規格書缺少電話號碼格式驗證 |
| 遺漏 | SSN驗證 | 5.限制條件 | 未定義 | Line 1265+ | US-SSN驗證邏輯 | ❌ 不符 | 規格書缺少SSN格式驗證 |
| 遺漏 | 州別郵遞區號驗證 | 5.限制條件 | 未定義 | Line 1280+ | US-STATE-ZIP-CD驗證 | ❌ 不符 | 規格書缺少州別郵遞區號交叉驗證 |
| 遺漏 | FICO分數驗證 | 5.限制條件 | 未定義 | Line 1275+ | FICO分數範圍驗證(300-850) | ❌ 不符 | 規格書缺少FICO分數範圍限制 |
| 遺漏 | 資料變更檢查 | 3.流程與邏輯 | 未描述 | Line 9700+ | 併發更新檢查邏輯 | ❌ 不符 | 規格書缺少併發控制描述 |
| 遺漏 | 交易回滾 | 5.限制條件 | 未定義 | Line 9600+ | SYNCPOINT ROLLBACK | ❌ 不符 | 規格書缺少錯誤回滾機制 |
| 幻覺 | Copybook名稱 | 6.系統相依性 | CVACT01Y | 程式中存在 | COPY CVACT01Y | ✅ 相符 | 正確 |
| 幻覺 | 檔案存取 | 6.系統相依性 | ACCTDAT READ/REWRITE | Line 9300+, 9600+ | 實際實現 | ✅ 相符 | 正確 |
| 不一致 | 程式名稱 | 6.系統相依性 | COACTUP | Line 580 | LIT-THISPGM VALUE 'COACTUPC' | ❌ 不符 | 規格書程式名稱不完整 |
| 不一致 | 輸入欄位定義 | 4.輸入/輸出 | 部分欄位 | Line 1100+ | 完整的輸入欄位處理 | ❌ 不符 | 規格書欄位定義不完整 |
| 一致 | 交易代碼 | 1.背景與目的 | CAUP | Line 580 | LIT-THISTRANID VALUE 'CAUP' | ✅ 相符 | 交易代碼一致 |
| 一致 | 基本功能 | 2.功能需求 | 帳戶更新 | Line 9600+ | 帳戶和客戶資料更新 | ✅ 相符 | 基本功能描述正確 |

## 總結報告

### 遺漏項目總數: 8項
主要缺少詳細的輸入驗證規則、併發控制機制和錯誤處理邏輯。

### 幻覺項目總數: 0項
規格書中描述的項目在程式碼中都有對應實現。

### 不一致項目總數: 3項
主要是程式名稱和輸入欄位定義的不完整。

### 建議修正優先順序:
1. **高優先級**: 補充詳細的輸入驗證規則和邊界條件
2. **高優先級**: 添加併發控制和資料變更檢查描述
3. **中優先級**: 完善輸入/輸出欄位定義
4. **低優先級**: 修正程式名稱和BMS Map名稱

### 規格書完整度評分: 65%

**主要問題**:
- 輸入驗證規則描述過於簡化
- 缺少重要的業務邏輯驗證(電話、SSN、FICO等)
- 併發控制機制未描述
- 錯誤處理和回滾機制不完整

**建議改善**:
1. 詳細描述所有輸入欄位的驗證規則
2. 添加併發更新控制的說明
3. 完善錯誤處理和回滾機制描述
4. 補充完整的系統相依性資訊

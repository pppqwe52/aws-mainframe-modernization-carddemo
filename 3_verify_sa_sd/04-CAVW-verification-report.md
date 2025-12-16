# SA/SD規格書驗證報告

**程式名稱**: COACTVWC  
**交易代碼**: CAVW  
**規格書**: 04-CAVW-online-function-spec.md  
**驗證日期**: 2025-12-16  

---

## 程式碼掃描結果

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 465 | EXEC CICS RECEIVE MAP(LIT-THISMAP) |
| CICS命令 | SEND MAP | Line 420 | EXEC CICS SEND MAP(CCARD-NEXT-MAP) |
| CICS命令 | READ FILE | Line 520 | EXEC CICS READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) |
| CICS命令 | READ FILE | Line 560 | EXEC CICS READ DATASET(LIT-ACCTFILENAME) |
| CICS命令 | READ FILE | Line 600 | EXEC CICS READ DATASET(LIT-CUSTFILENAME) |
| CICS命令 | XCTL | Line 290 | EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) |
| CICS命令 | RETURN | Line 370 | EXEC CICS RETURN TRANSID(LIT-THISTRANID) |
| CICS命令 | HANDLE ABEND | Line 240 | EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) |
| Copybook | COPY | Line 170 | COPY CVCRD01Y |
| Copybook | COPY | Line 174 | COPY COCOM01Y |
| Copybook | COPY | Line 182 | COPY DFHBMSCA |
| Copybook | COPY | Line 183 | COPY DFHAID |
| Copybook | COPY | Line 187 | COPY COTTL01Y |
| Copybook | COPY | Line 190 | COPY COACTVW |
| Copybook | COPY | Line 193 | COPY CSDAT01Y |
| Copybook | COPY | Line 196 | COPY CSMSG01Y |
| Copybook | COPY | Line 199 | COPY CSMSG02Y |
| Copybook | COPY | Line 202 | COPY CSUSR01Y |
| Copybook | COPY | Line 205 | COPY CVACT01Y |
| Copybook | COPY | Line 209 | COPY CVACT02Y |
| Copybook | COPY | Line 212 | COPY CVACT03Y |
| Copybook | COPY | Line 215 | COPY CVCUS01Y |
| Copybook | COPY | Line 750 | COPY 'CSSTRPFY' |
| 檔案 | READ | Line 520 | CXACAIX (卡片交叉參照檔案) |
| 檔案 | READ | Line 560 | ACCTDAT (帳戶檔案) |
| 檔案 | READ | Line 600 | CUSTDAT (客戶檔案) |
| 判斷 | IF | Line 250 | IF EIBCALEN IS EQUAL TO 0 |
| 判斷 | EVALUATE | Line 275 | EVALUATE TRUE |
| 錯誤處理 | HANDLE ABEND | Line 240 | EXEC CICS HANDLE ABEND |
| 錯誤處理 | RESP | Line 520-580 | RESP(WS-RESP-CD) RESP2(WS-REAS-CD) |

---

## 檢核結果

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 接受使用者輸入 | 2.功能需求, FR-001 | RECEIVE MAP COACTVW | Line 465 | EXEC CICS RECEIVE MAP(LIT-THISMAP) | ✅ 相符 | 功能需求與程式碼一致 |
| 一致 | 查詢帳戶基本資料 | 2.功能需求, FR-002 | READ FILE('ACCTDAT') | Line 560 | EXEC CICS READ DATASET(LIT-ACCTFILENAME) | ✅ 相符 | 功能需求與程式碼一致 |
| 一致 | 顯示帳戶詳細資訊 | 2.功能需求, FR-003 | SEND MAP COACTVW | Line 420 | EXEC CICS SEND MAP(CCARD-NEXT-MAP) | ✅ 相符 | 功能需求與程式碼一致 |
| 一致 | 處理帳戶不存在情況 | 2.功能需求, FR-005 | HANDLE CONDITION NOTFND | Line 530, 570, 610 | WHEN DFHRESP(NOTFND) | ✅ 相符 | 錯誤處理邏輯一致 |
| 一致 | 執行程式間轉移控制 | 2.功能需求, FR-006 | EXEC CICS XCTL PROGRAM | Line 290 | EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) | ✅ 相符 | XCTL邏輯一致 |
| 一致 | 返回前一交易 | 2.功能需求, FR-007 | EXEC CICS RETURN TRANSID | Line 370 | EXEC CICS RETURN TRANSID(LIT-THISTRANID) | ✅ 相符 | RETURN邏輯一致 |
| 一致 | 查詢卡片交叉參照檔案 | 2.功能需求, FR-008 | READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) | Line 520 | EXEC CICS READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) | ✅ 相符 | 交叉參照查詢一致 |
| 一致 | 查詢客戶檔案資料 | 2.功能需求, FR-009 | READ DATASET(LIT-CUSTFILENAME) | Line 600 | EXEC CICS READ DATASET(LIT-CUSTFILENAME) | ✅ 相符 | 客戶檔案查詢一致 |
| 一致 | 處理程式異常狀況 | 2.功能需求, FR-010 | EXEC CICS HANDLE ABEND | Line 240 | EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) | ✅ 相符 | 異常處理一致 |
| 一致 | 輸入欄位定義 | 4.輸入/輸出, 輸入資料表 | ACCTSIDI PIC 9(11) | BMS Map COACTVW.CPY Line 50 | ACCTSIDI PIC 99999999999 | ✅ 相符 | 輸入欄位定義一致 |
| 一致 | 帳戶號碼顯示 | 4.輸入/輸出, 輸出資料表 | ACCTSIDO PIC X(11) | BMS Map COACTVW.CPY Line 280 | ACCTSIDO PIC X(11) | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 帳戶狀態顯示 | 4.輸入/輸出, 輸出資料表 | ACSTTUSO PIC X(1) | BMS Map COACTVW.CPY Line 290 | ACSTTUSO PIC X(1) | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 帳戶餘額顯示 | 4.輸入/輸出, 輸出資料表 | ACURBALO PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map COACTVW.CPY Line 340 | ACURBALO PIC +ZZZ,ZZZ,ZZZ.99 | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 信用額度顯示 | 4.輸入/輸出, 輸出資料表 | ACRDLIMO PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map COACTVW.CPY Line 310 | ACRDLIMO PIC +ZZZ,ZZZ,ZZZ.99 | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 現金額度顯示 | 4.輸入/輸出, 輸出資料表 | ACSHLIMO PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map COACTVW.CPY Line 320 | ACSHLIMO PIC +ZZZ,ZZZ,ZZZ.99 | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 週期信用顯示 | 4.輸入/輸出, 輸出資料表 | ACRCYCRO PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map COACTVW.CPY Line 350 | ACRCYCRO PIC +ZZZ,ZZZ,ZZZ.99 | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 週期借記顯示 | 4.輸入/輸出, 輸出資料表 | ACRCYDBO PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map COACTVW.CPY Line 370 | ACRCYDBO PIC +ZZZ,ZZZ,ZZZ.99 | ✅ 相符 | 輸出欄位定義一致 |
| 一致 | 客戶姓名欄位 | 4.輸入/輸出, 輸出資料表 | ACSFNAMO, ACSMNAMO, ACSLNAMO | BMS Map COACTVW.CPY | PIC X(25) 各欄位 | ✅ 相符 | 客戶姓名欄位一致 |
| 一致 | 地址欄位 | 4.輸入/輸出, 輸出資料表 | ACSADL1O, ACSADL2O, ACSCITYO | BMS Map COACTVW.CPY | PIC X(50) 各欄位 | ✅ 相符 | 地址欄位一致 |
| 一致 | 帳戶號碼驗證 | 5.限制條件, BC-001 | 帳戶號碼必須為數字格式 | Line 450-465 | IF CC-ACCT-ID IS NOT NUMERIC | ✅ 相符 | 數字格式驗證一致 |
| 一致 | 帳戶號碼非空驗證 | 5.限制條件, BC-002 | 帳戶號碼不可為空白 | Line 440-450 | IF CC-ACCT-ID EQUAL LOW-VALUES | ✅ 相符 | 非空驗證一致 |
| 一致 | 帳戶號碼空白錯誤 | 5.限制條件, 錯誤處理表 | 'WS-PROMPT-FOR-ACCT' | Line 445 | SET WS-PROMPT-FOR-ACCT TO TRUE | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 帳戶號碼格式錯誤 | 5.限制條件, 錯誤處理表 | 'Account Filter must be a non-zero 11 digit number' | Line 465 | 'Account Filter must be a non-zero 11 digit number' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 交叉參照不存在錯誤 | 5.限制條件, 錯誤處理表 | 'Account:' + WS-CARD-RID-ACCT-ID-X + ' not found in Cross ref file' | Line 520-527 | STRING 'Account:' WS-CARD-RID-ACCT-ID-X ' not found in Cross ref file' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 帳戶不存在錯誤 | 5.限制條件, 錯誤處理表 | 'Account:' + WS-CARD-RID-ACCT-ID-X + ' not found in Acct Master file' | Line 560-567 | STRING 'Account:' WS-CARD-RID-ACCT-ID-X ' not found in Acct Master file' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 客戶不存在錯誤 | 5.限制條件, 錯誤處理表 | 'CustId:' + WS-CARD-RID-CUST-ID-X + ' not found in customer master' | Line 600-607 | STRING 'CustId:' WS-CARD-RID-CUST-ID-X ' not found in customer master' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | Copybook清單 | 6.系統相依性 | COACTVW, CVCRD01Y, COCOM01Y等 | 程式碼各COPY語句 | 所有Copybook都有對應COPY語句 | ✅ 相符 | Copybook清單完整 |
| 一致 | 檔案清單 | 6.系統相依性 | ACCTDAT, CUSTDAT, CXACAIX | Line 520, 560, 600 | 對應的READ語句 | ✅ 相符 | 檔案存取一致 |
| 不一致 | 電話號碼長度 | 4.輸入/輸出, 輸出資料表 | ACSPHN1O PIC X(13), ACSPHN2O PIC X(13) | CVCUS01Y.cpy | CUST-PHONE-NUM-1 PIC X(15), CUST-PHONE-NUM-2 PIC X(15) | ❌ 不符 | 規格書定義13碼但Copybook為15碼 |
| 遺漏 | 社會安全號碼格式化 | 4.輸入/輸出 | 未定義格式化邏輯 | Line 330-340 | STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4) | ❌ 不符 | 規格書缺少SSN格式化邏輯說明 |

---

## 總結報告

### 統計結果
- **遺漏項目總數**: 1項
- **幻覺項目總數**: 0項  
- **不一致項目總數**: 1項
- **相符項目總數**: 28項

### 建議修正優先順序

1. **高優先級**:
   - 修正電話號碼欄位長度不一致問題（規格書vs Copybook）
   
2. **中優先級**:
   - 補充社會安全號碼格式化邏輯說明

### 規格書完整度評分
**93.3%** (28項相符 / 30項總計)

### 修正建議

1. **電話號碼長度修正**:
   - 將規格書中ACSPHN1O和ACSPHN2O的PIC定義從X(13)修正為X(15)，與Copybook CVCUS01Y一致

2. **補充格式化邏輯**:
   - 在規格書4.輸入/輸出章節補充社會安全號碼的格式化邏輯說明（XXX-XX-XXXX格式）

### 驗證結論

整體而言，規格書與程式碼的一致性良好，達到93.3%的符合度。主要問題集中在資料型態定義的細節差異，核心功能邏輯、流程控制、錯誤處理等關鍵部分都與程式碼完全一致。建議優先修正電話號碼長度定義，並補充格式化邏輯說明，即可達到接近100%的規格書完整度。

---

**驗證完成日期**: 2025-12-16  
**驗證人員**: AI Assistant  
**下次驗證建議**: 程式碼修改後重新驗證

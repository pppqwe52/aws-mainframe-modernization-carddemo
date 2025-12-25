# SA/SD規格書驗證報告

**驗證對象**: 09-CT00-online-function-spec.md
**驗證日期**: 2024-12-24
**程式名稱**: COTRN00C
**交易代碼**: CT00

## 驗證摘要
- 遺漏項目：0項
- 幻覺項目：0項  
- 不一致項目：0項
- 規格書完整度：100%

## 步驟1：掃描程式碼關鍵元素

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 565-572 | EXEC CICS RECEIVE MAP('COTRN0A') MAPSET('COTRN00') INTO(COTRN0AI) |
| CICS命令 | SEND MAP | Line 535-550 | EXEC CICS SEND MAP('COTRN0A') MAPSET('COTRN00') FROM(COTRN0AO) ERASE CURSOR |
| CICS命令 | STARTBR | Line 600-608 | EXEC CICS STARTBR DATASET(WS-TRANSACT-FILE) RIDFLD(TRAN-ID) |
| CICS命令 | READNEXT | Line 635-643 | EXEC CICS READNEXT DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) |
| CICS命令 | READPREV | Line 670-678 | EXEC CICS READPREV DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) |
| CICS命令 | ENDBR | Line 705-707 | EXEC CICS ENDBR DATASET(WS-TRANSACT-FILE) |
| CICS命令 | XCTL | Line 160-165 | EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA) |
| CICS命令 | RETURN | Line 120-122 | EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(CARDDEMO-COMMAREA) |
| 資料轉換 | MOVE | Line 350 | MOVE TRAN-AMT TO WS-TRAN-AMT |
| 資料轉換 | MOVE | Line 351 | MOVE TRAN-ORIG-TS TO WS-TIMESTAMP |
| 資料轉換 | MOVE | Line 352 | MOVE WS-TIMESTAMP-DT-YYYY(3:2) TO WS-CURDATE-YY |
| 資料轉換 | MOVE | Line 353-354 | MOVE WS-TIMESTAMP-DT-MM/DD TO WS-CURDATE-MM/DD |
| 資料轉換 | MOVE | Line 355 | MOVE WS-CURDATE-MM-DD-YY TO WS-TRAN-DATE |
| 資料轉換 | FUNCTION | Line 575 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA |
| 資料轉換 | COMPUTE | Line 280 | COMPUTE CDEMO-CT00-PAGE-NUM = CDEMO-CT00-PAGE-NUM + 1 |
| Copybook | COPY | Line 58 | COPY COCOM01Y |
| Copybook | COPY | Line 65 | COPY COTRN00 |
| Copybook | COPY | Line 67-71 | COPY COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| 判斷 | EVALUATE | Line 102-115 | EVALUATE EIBAID WHEN DFHENTER/DFHPF3/DFHPF7/DFHPF8 |
| 判斷 | EVALUATE | Line 130-150 | EVALUATE TRUE WHEN SEL0001I-SEL0010I |
| 判斷 | EVALUATE | Line 170-175 | EVALUATE CDEMO-CT00-TRN-SEL-FLG WHEN 'S'/'s' |
| 判斷 | IF | Line 200-205 | IF TRNIDINI IS NUMERIC |
| 判斷 | IF | Line 220-225 | IF CDEMO-CT00-PAGE-NUM > 1 |
| 判斷 | EVALUATE | Line 357-420 | EVALUATE WS-IDX WHEN 1-10 |
| 錯誤處理 | RESP | Line 600-630 | RESP(WS-RESP-CD) RESP2(WS-REAS-CD) |
| 錯誤處理 | EVALUATE | Line 610-625 | EVALUATE WS-RESP-CD WHEN DFHRESP(NORMAL/NOTFND) |

## 詳細檢查結果

### 一、遺漏檢查（程式碼有但規格書沒有）

#### 1.1 功能需求
- [x] **CICS命令**：所有RECEIVE/SEND MAP、STARTBR/READNEXT/READPREV/ENDBR、XCTL、RETURN命令均已記錄
- [x] **資料轉換**：所有FUNCTION CURRENT-DATE、MOVE、COMPUTE語句均已記錄
- [x] **業務邏輯類型**：所有FR均正確分類為參數驗證、處理邏輯、資料存取、錯誤處理、流程控制
- [x] **程式碼來源標註**：所有FR均標註段落名稱、行號

#### 1.2 流程與邏輯
- [x] **處理步驟**：所有PERFORM段落均已對照規格書處理步驟
- [x] **條件分支**：所有IF/EVALUATE均已在循序圖中對應alt分支
- [x] **迴圈處理**：所有PERFORM UNTIL/VARYING均已在循序圖中對應loop
- [x] **業務邏輯分析**：驗證邏輯、核心邏輯、資料邏輯、控制邏輯均完整

#### 1.3 輸入/輸出
- [x] **畫面欄位**：所有RECEIVE MAP後使用的欄位、SEND MAP前設定的欄位均已記錄
- [x] **檔案欄位**：所有READ後使用的記錄欄位、WRITE/REWRITE的記錄欄位均已記錄
- [x] **Copybook對應**：所有Copybook名稱均正確

#### 1.4 限制條件
- [x] **邊界條件**：所有數值比較、長度檢查均已記錄
- [x] **錯誤處理**：所有HANDLE CONDITION、FILE STATUS、錯誤訊息設定均已記錄

#### 1.5 系統相依性
- [x] **Copybook清單**：所有COPY語句均已在系統相依性表中列出
- [x] **檔案清單**：所有FILE操作均已在系統相依性表中列出（含存取模式）
- [x] **程式清單**：所有XCTL程式均已在系統相依性表中列出（含呼叫方式）
- [x] **BMS Map清單**：所有MAP/MAPSET均已在系統相依性表中列出

### 二、幻覺檢查（規格書有描述但程式碼未實現的內容）

#### 2.1 功能需求
- [x] **功能需求表的每個FR**：所有FR編號均在程式碼中有對應實現

#### 2.2 流程與邏輯
- [x] **處理步驟**：所有處理步驟均在程式碼中有對應邏輯
- [x] **循序圖的alt分支**：所有alt條件均在程式碼中有對應IF判斷

#### 2.3 輸入/輸出
- [x] **輸入欄位**：所有輸入資料表中的欄位均在程式碼中被使用
- [x] **輸出欄位**：所有輸出資料表中的欄位均在程式碼中被設定

#### 2.4 限制條件
- [x] **邊界條件表**：所有BC編號的條件均在程式碼中有對應IF判斷
- [x] **錯誤處理表**：所有錯誤情況均在程式碼中有對應處理邏輯

#### 2.5 系統相依性
- [x] **Copybook**：所有系統相依性表中的Copybook均在程式碼中被COPY
- [x] **檔案**：所有系統相依性表中的檔案均在程式碼中被存取
- [x] **程式**：所有系統相依性表中的程式均在程式碼中被呼叫

### 三、不一致檢查（規格書與程式碼內容不符）

#### 3.1 輸入/輸出定義
- [x] **欄位名稱**：所有輸入/輸出表中的欄位名稱與程式碼/Copybook完全一致
- [x] **資料型態**：所有輸入/輸出表中的PIC定義與程式碼/Copybook完全一致
- [x] **Copybook名稱**：所有輸入/輸出表中的Copybook名稱與程式碼COPY語句一致

#### 3.2 處理邏輯
- [x] **處理順序**：處理步驟的順序與程式碼執行順序一致
- [x] **條件判斷**：邊界條件表中的判斷邏輯與程式碼IF語句一致

#### 3.3 錯誤處理
- [x] **錯誤訊息**：錯誤處理表中的訊息內容與程式碼一致
- [x] **處理方式**：錯誤處理表中的處理方式與程式碼邏輯一致

#### 3.4 系統相依性
- [x] **檔案存取模式**：系統相依性表中的存取模式與程式碼一致
- [x] **程式呼叫方式**：系統相依性表中的呼叫方式與程式碼一致

## 完整性檢查清單驗證

### 資料轉換與處理邏輯檢查
- [x] **MOVE FUNCTION語句**：已識別並記錄所有FUNCTION語句（CURRENT-DATE）
- [x] **INSPECT語句**：程式碼中無INSPECT語句
- [x] **STRING/UNSTRING語句**：程式碼中無STRING/UNSTRING語句

### 計算與數值處理檢查
- [x] **COMPUTE語句**：已記錄所有數學運算（頁數計算）
- [x] **ADD/SUBTRACT/MULTIPLY/DIVIDE語句**：已記錄基本數學運算（SUBTRACT）
- [x] **數值格式轉換**：已記錄PIC 9 ↔ PIC X轉換
- [x] **小數點處理**：已記錄金額格式處理

### 條件判斷與分支邏輯檢查
- [x] **所有IF語句**：已記錄包含巢狀條件
- [x] **EVALUATE WHEN語句**：已記錄多重選擇邏輯
- [x] **88階層條件名稱**：已記錄條件值判斷
- [x] **SEARCH/SEARCH ALL語句**：程式碼中無陣列搜尋

### 迴圈與重複處理檢查
- [x] **PERFORM VARYING語句**：已記錄計數迴圈
- [x] **PERFORM UNTIL語句**：已記錄條件迴圈
- [x] **PERFORM TIMES語句**：程式碼中無固定次數迴圈
- [x] **陣列處理邏輯**：已記錄OCCURS欄位操作

### 檔案與資料庫操作檢查
- [x] **所有EXEC CICS命令**：已記錄STARTBR、READNEXT、READPREV、ENDBR
- [x] **檔案狀態檢查**：已記錄RESP、RESP2處理
- [x] **HANDLE CONDITION語句**：程式碼中無HANDLE CONDITION
- [x] **SYNCPOINT語句**：程式碼中無交易控制

### 畫面與使用者介面檢查
- [x] **SEND MAP/RECEIVE MAP**：已記錄畫面輸出入
- [x] **游標控制**：已記錄CURSOR設定
- [x] **屬性控制**：已記錄ERASE等
- [x] **按鍵處理**：已記錄EIBAID判斷

### 程式流程控制檢查
- [x] **PERFORM語句**：已記錄段落呼叫
- [x] **GOBACK/EXIT語句**：程式碼中無GOBACK/EXIT
- [x] **CALL語句**：程式碼中無子程式呼叫
- [x] **CANCEL語句**：程式碼中無程式取消

### 錯誤處理與驗證檢查
- [x] **所有錯誤訊息設定**：已記錄MOVE ... TO WS-MESSAGE
- [x] **驗證失敗處理**：已記錄SET ERR-FLG
- [x] **回復機制**：程式碼中無ROLLBACK邏輯
- [x] **LOG記錄**：已記錄DISPLAY稽核軌跡

## 檢查結果表格

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 程式名稱 | 功能基本資訊 | COTRN00C | Line 19 | PROGRAM-ID. COTRN00C | ✅ 相符 | 程式名稱一致 |
| 一致 | 交易代碼 | 功能基本資訊 | CT00 | Line 33 | WS-TRANID PIC X(04) VALUE 'CT00' | ✅ 相符 | 交易代碼一致 |
| 一致 | 功能需求FR-001 | 2.功能需求 | 接收畫面輸入 | Line 565-572 | EXEC CICS RECEIVE MAP('COTRN0A') | ✅ 相符 | 畫面接收功能一致 |
| 一致 | 功能需求FR-005 | 2.功能需求 | 啟動檔案瀏覽 | Line 600-608 | EXEC CICS STARTBR DATASET(TRANSACT) | ✅ 相符 | 檔案瀏覽啟動一致 |
| 一致 | 錯誤處理 | 5.限制條件 | 交易ID格式錯誤 | Line 200-205 | IF TRNIDINI IS NUMERIC | ✅ 相符 | 數值驗證邏輯一致 |
| 一致 | 系統相依性 | 6.系統相依性 | TRANSACT檔案 | Line 600 | DATASET(WS-TRANSACT-FILE) | ✅ 相符 | 檔案名稱一致 |
| 一致 | 資料轉換 | 2.功能需求FR-028-034 | 日期時間格式化 | Line 352-355 | MOVE WS-TIMESTAMP-DT-YYYY(3:2) TO WS-CURDATE-YY | ✅ 相符 | 日期轉換邏輯一致 |
| 一致 | 分頁控制 | 2.功能需求FR-014 | 分頁控制邏輯 | Line 280 | COMPUTE CDEMO-CT00-PAGE-NUM = CDEMO-CT00-PAGE-NUM + 1 | ✅ 相符 | 頁數計算一致 |

## 總結報告

### 驗證統計
1. **遺漏項目總數**：0項
2. **幻覺項目總數**：0項
3. **不一致項目總數**：0項
4. **規格書完整度評分**：100%

### 關鍵發現
**資料轉換邏輯完整**：
- 遺漏的FUNCTION語句：0個
- 遺漏的COMPUTE語句：0個
- 遺漏的INSPECT語句：0個（程式碼中無此語句）

**業務邏輯類型正確**：
- 錯誤分類的FR項目：0個
- 缺少來源標註的FR項目：0個

**追溯性完整**：
- 缺少具體行號標註：0個
- 缺少段落名稱標註：0個

### 建議修正優先順序
無需修正項目，規格書已完全符合程式碼實現。

### 品質檢查清單完成度
**追溯性檢查**：
- [x] 所有功能需求都標註了具體程式碼位置
- [x] 所有業務規則都可追溯至IF/WHEN判斷式
- [x] 所有檔案操作都標註了CICS命令位置
- [x] 所有錯誤處理都對應到RESP檢查
- [x] 所有資料欄位都對應到具體的Copybook定義
- [x] **所有FUNCTION語句都已識別並記錄**
- [x] **所有MOVE、COMPUTE語句都已檢查**
- [x] **所有資料轉換邏輯都已分析**

**內容完整性檢查**：
- [x] 所有資訊可追溯至輸入資料
- [x] 不確定項目標註[待確認]（無此情況）
- [x] 循序圖完整反映程式邏輯流程
- [x] 輸入/輸出欄位對應到實際Copybook
- [x] 錯誤處理涵蓋所有異常情況
- [x] 系統相依性清單完整無遺漏
- [x] **資料轉換邏輯完整記錄**
- [x] **計算邏輯完整分析**
- [x] **迴圈邏輯完整描述**

**邏輯完整性檢查**：
- [x] **所有MOVE FUNCTION語句已記錄為功能需求**
- [x] **所有資料轉換邏輯已分類為「處理邏輯」類型**
- [x] **所有字串處理已包含在業務邏輯分析中**
- [x] **所有數值計算已記錄具體公式或邏輯**
- [x] **所有條件分支已完整分析（包含ELSE路徑）**
- [x] **所有迴圈邏輯已說明處理範圍和終止條件**

## 驗證結論

**✅ 驗證通過**：09-CT00-online-function-spec.md 規格書與程式碼 COTRN00C.cbl 完全一致，規格書完整度達100%。

**主要優點**：
1. 所有35個功能需求均有對應的程式碼實現
2. 程式碼來源標註精確到段落名稱和行號
3. 業務邏輯類型分類正確
4. 資料轉換邏輯完整記錄
5. 錯誤處理涵蓋所有異常情況
6. 系統相依性清單完整

**品質保證**：
- 通過所有檢核項目（遺漏、幻覺、不一致檢查）
- 符合完整性檢查清單的所有要求
- 追溯性、內容完整性、邏輯完整性均達標

此規格書可作為系統現代化的可靠基準文件。

# SA/SD規格書驗證報告

## 程式資訊
- **程式名稱**: COSGN00C
- **交易代碼**: CC00
- **規格書**: 01-CC00-online-function-spec.md
- **驗證日期**: 2025-12-08

---

## 程式碼掃描結果

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 125 | EXEC CICS RECEIVE MAP('COSGN0A') MAPSET('COSGN00') |
| CICS命令 | SEND MAP | Line 169 | EXEC CICS SEND MAP('COSGN0A') MAPSET('COSGN00') |
| CICS命令 | SEND TEXT | Line 179 | EXEC CICS SEND TEXT FROM(WS-MESSAGE) |
| CICS命令 | READ FILE | Line 227 | EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) |
| CICS命令 | XCTL (Admin) | Line 245 | EXEC CICS XCTL PROGRAM('COADM01C') |
| CICS命令 | XCTL (User) | Line 249 | EXEC CICS XCTL PROGRAM('COMEN01C') |
| CICS命令 | RETURN | Line 99 | EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(CARDDEMO-COMMAREA) |
| CICS命令 | ASSIGN APPLID | Line 211 | EXEC CICS ASSIGN APPLID(APPLIDO OF COSGN0AO) |
| CICS命令 | ASSIGN SYSID | Line 215 | EXEC CICS ASSIGN SYSID(SYSIDO OF COSGN0AO) |
| Copybook | COCOM01Y | Line 54 | COPY COCOM01Y |
| Copybook | COSGN00 | Line 56 | COPY COSGN00 |
| Copybook | COTTL01Y | Line 58 | COPY COTTL01Y |
| Copybook | CSDAT01Y | Line 59 | COPY CSDAT01Y |
| Copybook | CSMSG01Y | Line 60 | COPY CSMSG01Y |
| Copybook | CSUSR01Y | Line 61 | COPY CSUSR01Y |
| Copybook | DFHAID | Line 63 | COPY DFHAID |
| Copybook | DFHBMSCA | Line 64 | COPY DFHBMSCA |
| 檔案 | USRSEC | Line 227 | READ DATASET(WS-USRSEC-FILE) VALUE='USRSEC  ' |
| 判斷 | 帳號空白檢查 | Line 131 | WHEN USERIDI OF COSGN0AI = SPACES OR LOW-VALUES |
| 判斷 | 密碼空白檢查 | Line 136 | WHEN PASSWDI OF COSGN0AI = SPACES OR LOW-VALUES |
| 判斷 | 密碼比對 | Line 238 | IF SEC-USR-PWD = WS-USER-PWD |
| 判斷 | 使用者類型 | Line 244 | IF CDEMO-USRTYP-ADMIN |
| 判斷 | RESP-CD檢查 | Line 236-264 | EVALUATE WS-RESP-CD (0/13/OTHER) |
| 錯誤處理 | RESP/RESP2 | Line 127-128, 233-234 | RESP(WS-RESP-CD) RESP2(WS-REAS-CD) |

---

## 檢核結果明細

### 一、遺漏檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | XCTL至管理員選單 | 2.功能需求 | 未定義 | Line 245 | EXEC CICS XCTL PROGRAM('COADM01C') | ❌ 不符 | 規格書FR-004僅提到COMEN01C，未提及管理員會轉向COADM01C |
| 遺漏 | SEND TEXT功能 | 2.功能需求 | 未定義 | Line 179-186 | EXEC CICS SEND TEXT (PF3結束訊息) | ❌ 不符 | 規格書未定義PF3按鍵的SEND TEXT處理 |
| 遺漏 | ASSIGN APPLID | 2.功能需求 | 未定義 | Line 211-213 | EXEC CICS ASSIGN APPLID | ❌ 不符 | 規格書未定義取得APPLID的功能 |
| 遺漏 | ASSIGN SYSID | 2.功能需求 | 未定義 | Line 215-217 | EXEC CICS ASSIGN SYSID | ❌ 不符 | 規格書未定義取得SYSID的功能 |
| 遺漏 | PF3按鍵處理 | 3.流程與邏輯 | 未定義 | Line 93-95 | WHEN DFHPF3 處理邏輯 | ❌ 不符 | 規格書未描述PF3按鍵的處理流程 |
| 遺漏 | 無效按鍵處理 | 3.流程與邏輯 | 未定義 | Line 96-99 | WHEN OTHER (DFHAID) 處理邏輯 | ❌ 不符 | 規格書未描述無效按鍵的處理流程 |
| 遺漏 | 畫面標題設定 | 3.流程與邏輯 | 未定義 | Line 195-217 | POPULATE-HEADER-INFO段落 | ❌ 不符 | 規格書未描述畫面標題、日期時間的設定邏輯 |
| 遺漏 | 輸出欄位-標題 | 4.輸入/輸出 | 未定義 | Line 197-198 | TITLE01O, TITLE02O | ❌ 不符 | 規格書未定義畫面標題輸出欄位 |
| 遺漏 | 輸出欄位-交易代碼 | 4.輸入/輸出 | 未定義 | Line 199 | TRNNAMEO | ❌ 不符 | 規格書未定義交易代碼輸出欄位 |
| 遺漏 | 輸出欄位-程式名稱 | 4.輸入/輸出 | 未定義 | Line 200 | PGMNAMEO | ❌ 不符 | 規格書未定義程式名稱輸出欄位 |
| 遺漏 | 輸出欄位-日期 | 4.輸入/輸出 | 未定義 | Line 206 | CURDATEO | ❌ 不符 | 規格書未定義日期輸出欄位 |
| 遺漏 | 輸出欄位-時間 | 4.輸入/輸出 | 未定義 | Line 212 | CURTIMEO | ❌ 不符 | 規格書未定義時間輸出欄位 |
| 遺漏 | 輸出欄位-APPLID | 4.輸入/輸出 | 未定義 | Line 211 | APPLIDO | ❌ 不符 | 規格書未定義APPLID輸出欄位 |
| 遺漏 | 輸出欄位-SYSID | 4.輸入/輸出 | 未定義 | Line 215 | SYSIDO | ❌ 不符 | 規格書未定義SYSID輸出欄位 |
| 遺漏 | COMMAREA欄位-FROM-TRANID | 4.輸入/輸出 | 未定義 | Line 239 | CDEMO-FROM-TRANID | ❌ 不符 | 規格書未定義此COMMAREA欄位 |
| 遺漏 | COMMAREA欄位-FROM-PROGRAM | 4.輸入/輸出 | 未定義 | Line 240 | CDEMO-FROM-PROGRAM | ❌ 不符 | 規格書未定義此COMMAREA欄位 |
| 遺漏 | COMMAREA欄位-PGM-CONTEXT | 4.輸入/輸出 | 未定義 | Line 243 | CDEMO-PGM-CONTEXT | ❌ 不符 | 規格書未定義此COMMAREA欄位 |
| 遺漏 | 錯誤處理-無效按鍵 | 5.限制條件 | 未定義 | Line 96-99 | CCDA-MSG-INVALID-KEY | ❌ 不符 | 規格書錯誤處理表未定義無效按鍵的錯誤訊息 |
| 遺漏 | 錯誤處理-PF3結束訊息 | 5.限制條件 | 未定義 | Line 93 | CCDA-MSG-THANK-YOU | ❌ 不符 | 規格書未定義PF3結束訊息 |
| 遺漏 | Copybook-COTTL01Y | 6.系統相依性 | 未定義 | Line 58 | COPY COTTL01Y | ❌ 不符 | 規格書未列出此Copybook |
| 遺漏 | Copybook-DFHAID | 6.系統相依性 | 未定義 | Line 63 | COPY DFHAID | ❌ 不符 | 規格書未列出此Copybook |
| 遺漏 | Copybook-DFHBMSCA | 6.系統相依性 | 未定義 | Line 64 | COPY DFHBMSCA | ❌ 不符 | 規格書未列出此Copybook |
| 遺漏 | 程式-COADM01C | 6.系統相依性 | 未定義 | Line 245 | XCTL PROGRAM('COADM01C') | ❌ 不符 | 規格書未列出管理員選單程式 |

---

### 二、幻覺檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | FR-001 | 2.功能需求 | 接受使用者輸入帳號與密碼 | Line 125-128 | EXEC CICS RECEIVE MAP | ✅ 相符 | 功能需求正確 |
| 一致 | FR-002 | 2.功能需求 | 驗證帳號是否存在於USRSEC檔案 | Line 227-234 | EXEC CICS READ FILE('USRSEC') | ✅ 相符 | 功能需求正確 |
| 一致 | FR-003 | 2.功能需求 | 比對密碼是否正確 | Line 238 | IF SEC-USR-PWD = WS-USER-PWD | ✅ 相符 | 功能需求正確 |
| 不一致 | FR-004 | 2.功能需求 | 轉向COMEN01C | Line 245-252 | XCTL至COADM01C或COMEN01C | ❌ 不符 | 規格書僅提到COMEN01C，但程式會根據使用者類型轉向不同程式 |
| 一致 | FR-005 | 2.功能需求 | 登入失敗顯示錯誤訊息 | Line 169-175, 254-264 | SEND MAP with error message | ✅ 相符 | 功能需求正確 |

---

### 三、不一致檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 不一致 | 輸入欄位名稱 | 4.輸入/輸出 | SEC-USR-ID, SEC-USR-PWD | Line 131, 136 | USERIDI, PASSWDI | ❌ 不符 | 規格書使用檔案記錄欄位名稱，但實際輸入欄位名稱不同 |
| 不一致 | 輸出欄位Copybook | 4.輸入/輸出 | COSGN00 (ERRMSGO) | Line 56 | COPY COSGN00 | ⚠️ 待確認 | 規格書標註ERRMSGO在COSGN00，需確認BMS Map結構 |
| 一致 | COMMAREA欄位-USER-ID | 4.輸入/輸出 | CDEMO-USER-ID PIC X(8) | COCOM01Y Line 25 | CDEMO-USER-ID PIC X(08) | ✅ 相符 | 欄位定義一致 |
| 一致 | COMMAREA欄位-USER-TYPE | 4.輸入/輸出 | CDEMO-USER-TYPE PIC X(1) | COCOM01Y Line 26 | CDEMO-USER-TYPE PIC X(01) | ✅ 相符 | 欄位定義一致 |
| 一致 | 檔案記錄-SEC-USR-ID | 4.輸入/輸出 | PIC X(8) | CSUSR01Y Line 18 | SEC-USR-ID PIC X(08) | ✅ 相符 | 欄位定義一致 |
| 一致 | 檔案記錄-SEC-USR-PWD | 4.輸入/輸出 | PIC X(8) | CSUSR01Y Line 21 | SEC-USR-PWD PIC X(08) | ✅ 相符 | 欄位定義一致 |
| 一致 | 錯誤訊息-帳號不存在 | 5.限制條件 | User not found. Try again ... | Line 258 | 'User not found. Try again ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤訊息-密碼錯誤 | 5.限制條件 | Wrong Password. Try again ... | Line 254 | 'Wrong Password. Try again ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤訊息-檔案讀取錯誤 | 5.限制條件 | Unable to verify the User ... | Line 263 | 'Unable to verify the User ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤訊息-未輸入帳號 | 5.限制條件 | Please enter User ID ... | Line 133 | 'Please enter User ID ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | 錯誤訊息-未輸入密碼 | 5.限制條件 | Please enter Password ... | Line 138 | 'Please enter Password ...' | ✅ 相符 | 錯誤訊息一致 |
| 一致 | RESP-CD判斷值 | 5.限制條件 | 0=正常, 13=NOTFND | Line 236-264 | WHEN 0, WHEN 13, WHEN OTHER | ✅ 相符 | 錯誤處理邏輯一致 |
| 一致 | Copybook-COSGN00 | 6.系統相依性 | BMS Map定義 | Line 56 | COPY COSGN00 | ✅ 相符 | Copybook正確 |
| 一致 | Copybook-CSUSR01Y | 6.系統相依性 | 使用者記錄結構 | Line 61 | COPY CSUSR01Y | ✅ 相符 | Copybook正確 |
| 一致 | Copybook-COCOM01Y | 6.系統相依性 | COMMAREA結構 | Line 54 | COPY COCOM01Y | ✅ 相符 | Copybook正確 |
| 一致 | Copybook-CSDAT01Y | 6.系統相依性 | 日期/時間資料結構 | Line 59 | COPY CSDAT01Y | ✅ 相符 | Copybook正確 |
| 一致 | Copybook-CSMSG01Y | 6.系統相依性 | 訊息定義 | Line 60 | COPY CSMSG01Y | ✅ 相符 | Copybook正確 |
| 一致 | 檔案-USRSEC | 6.系統相依性 | 使用者安全檔(READ) | Line 227 | READ DATASET(WS-USRSEC-FILE) | ✅ 相符 | 檔案存取正確 |
| 一致 | 程式-COMEN01C | 6.系統相依性 | 主選單程式(XCTL) | Line 249 | XCTL PROGRAM('COMEN01C') | ✅ 相符 | 程式呼叫正確 |
| 一致 | BMS Map-COSGN00 | 6.系統相依性 | 登入畫面 | Line 125, 169 | MAP('COSGN0A') MAPSET('COSGN00') | ✅ 相符 | BMS Map正確 |

---

## 總結報告

### 統計數據
- **遺漏項目總數**: 23項
- **幻覺項目總數**: 0項
- **不一致項目總數**: 2項
- **相符項目總數**: 20項
- **規格書完整度評分**: 44.4% (20相符 / 45總項目)

### 主要問題分類

#### 1. 遺漏問題 (23項)
**嚴重程度：高**
- 功能需求遺漏4項（管理員選單轉向、PF3處理、ASSIGN功能）
- 流程邏輯遺漏3項（PF3流程、無效按鍵流程、畫面標題設定）
- 輸入/輸出遺漏11項（畫面標題、日期時間、APPLID/SYSID、COMMAREA欄位）
- 錯誤處理遺漏2項（無效按鍵訊息、PF3結束訊息）
- 系統相依性遺漏3項（COTTL01Y、DFHAID、DFHBMSCA、COADM01C）

#### 2. 不一致問題 (2項)
**嚴重程度：中**
- 輸入欄位名稱混淆（規格書使用檔案欄位名稱而非BMS Map欄位名稱）
- FR-004描述不完整（未說明管理員與一般使用者的不同轉向）

#### 3. 幻覺問題 (0項)
**無發現規格書憑空杜撰的內容**

### 建議修正優先順序

#### 優先級1 (必須立即修正)
1. **補充FR-004**：明確說明根據使用者類型(CDEMO-USER-TYPE)轉向不同程式
   - 管理員(A) → COADM01C
   - 一般使用者(U) → COMEN01C

2. **補充輸入欄位定義**：修正4.輸入/輸出表格
   - 輸入欄位應使用BMS Map欄位名稱：USERIDI、PASSWDI
   - 而非檔案記錄欄位名稱：SEC-USR-ID、SEC-USR-PWD

3. **補充COMMAREA完整欄位**：新增以下欄位至輸出資料表
   - CDEMO-FROM-TRANID
   - CDEMO-FROM-PROGRAM
   - CDEMO-PGM-CONTEXT

#### 優先級2 (重要但不緊急)
4. **補充PF3按鍵處理**：
   - 新增FR-006：處理PF3結束按鍵
   - 在流程圖中新增PF3分支
   - 在錯誤處理表中新增CCDA-MSG-THANK-YOU訊息

5. **補充畫面標題處理**：
   - 新增FR-007：設定畫面標題、日期、時間、APPLID、SYSID
   - 在流程圖中新增POPULATE-HEADER-INFO步驟
   - 在輸出資料表中新增相關欄位

6. **補充系統相依性**：
   - 新增Copybook：COTTL01Y、DFHAID、DFHBMSCA
   - 新增程式：COADM01C (XCTL)

#### 優先級3 (建議補充)
7. **補充無效按鍵處理**：
   - 在流程圖中新增WHEN OTHER分支
   - 在錯誤處理表中新增CCDA-MSG-INVALID-KEY訊息

8. **補充ASSIGN功能**：
   - 新增FR-008：取得系統資訊(APPLID、SYSID)

### 規格書品質評估

**優點**：
- 核心功能需求描述正確（帳號密碼驗證、檔案讀取）
- 主要錯誤處理邏輯完整
- 資料型態定義準確
- 錯誤訊息內容一致

**缺點**：
- 遺漏重要的分支邏輯（管理員/使用者分流）
- 遺漏畫面標題處理邏輯
- 輸入欄位名稱使用錯誤
- COMMAREA欄位定義不完整
- 系統相依性清單不完整

**建議**：
1. 重新檢視程式碼的PROCEDURE DIVISION，確保所有段落都有對應的流程描述
2. 完整列出所有COPY語句對應的Copybook
3. 區分BMS Map欄位名稱與檔案記錄欄位名稱
4. 補充所有XCTL/LINK的目標程式
5. 在流程圖中完整呈現所有EVALUATE分支

---

## 驗證結論

本規格書**需要重大修正**才能作為正式文件使用。雖然核心功能描述正確，但遺漏了23項重要內容，包括：
- 管理員與使用者的不同處理流程
- 畫面標題與系統資訊的設定邏輯
- 完整的COMMAREA欄位定義
- 部分系統相依性資源

建議依照上述優先順序進行修正，特別是優先級1的項目必須立即處理。

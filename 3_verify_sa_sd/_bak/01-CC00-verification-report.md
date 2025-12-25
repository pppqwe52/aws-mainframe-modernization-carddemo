# CC00 登入功能規格書驗證報告

**驗證日期**: 2025-12-14  
**驗證對象**: 2_sa_sd/01-CC00-online-function-spec.md  
**程式碼**: app/cbl/COSGN00C.cbl  
**驗證方法**: 按照 3_verify_sa_sd_spec.md 檢核清單逐項比對

---

## 步驟1：程式碼掃描結果

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 108 | EXEC CICS RECEIVE MAP('COSGN0A') MAPSET('COSGN00') |
| CICS命令 | SEND MAP | Line 147 | EXEC CICS SEND MAP('COSGN0A') MAPSET('COSGN00') |
| CICS命令 | SEND TEXT | Line 157 | EXEC CICS SEND TEXT FROM(WS-MESSAGE) |
| CICS命令 | READ FILE | Line 201 | EXEC CICS READ DATASET(WS-USRSEC-FILE) |
| CICS命令 | XCTL ADMIN | Line 220 | EXEC CICS XCTL PROGRAM('COADM01C') |
| CICS命令 | XCTL USER | Line 224 | EXEC CICS XCTL PROGRAM('COMEN01C') |
| CICS命令 | RETURN | Line 89 | EXEC CICS RETURN TRANSID(WS-TRANID) |
| CICS命令 | ASSIGN APPLID | Line 184 | EXEC CICS ASSIGN APPLID(APPLIDO OF COSGN0AO) |
| CICS命令 | ASSIGN SYSID | Line 187 | EXEC CICS ASSIGN SYSID(SYSIDO OF COSGN0AO) |
| Copybook | COCOM01Y | Line 44 | COPY COCOM01Y |
| Copybook | COSGN00 | Line 46 | COPY COSGN00 |
| Copybook | COTTL01Y | Line 48 | COPY COTTL01Y |
| Copybook | CSDAT01Y | Line 49 | COPY CSDAT01Y |
| Copybook | CSMSG01Y | Line 50 | COPY CSMSG01Y |
| Copybook | CSUSR01Y | Line 51 | COPY CSUSR01Y |
| Copybook | DFHAID | Line 53 | COPY DFHAID |
| Copybook | DFHBMSCA | Line 54 | COPY DFHBMSCA |
| 檔案 | READ USRSEC | Line 201 | EXEC CICS READ DATASET(WS-USRSEC-FILE) |
| 判斷 | EIBCALEN | Line 74 | IF EIBCALEN = 0 |
| 判斷 | EIBAID | Line 79 | EVALUATE EIBAID |
| 判斷 | USERID空白 | Line 111 | WHEN USERIDI OF COSGN0AI = SPACES OR LOW-VALUES |
| 判斷 | PASSWORD空白 | Line 116 | WHEN PASSWDI OF COSGN0AI = SPACES OR LOW-VALUES |
| 判斷 | 密碼比對 | Line 212 | IF SEC-USR-PWD = WS-USER-PWD |
| 判斷 | 使用者類型 | Line 219 | IF CDEMO-USRTYP-ADMIN |
| 錯誤處理 | RESP碼 | Line 210 | EVALUATE WS-RESP-CD |

---

## 步驟2：檢核結果

### 一、遺漏檢查（規格書缺少但程式碼有實現的內容）

#### 1.1 功能需求檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | ASSIGN APPLID | 2.功能需求 | 未定義 | Line 184-186 | EXEC CICS ASSIGN APPLID(APPLIDO OF COSGN0AO) | ❌ 不符 | 規格書缺少取得應用系統ID功能 |
| 遺漏 | ASSIGN SYSID | 2.功能需求 | 未定義 | Line 187-189 | EXEC CICS ASSIGN SYSID(SYSIDO OF COSGN0AO) | ❌ 不符 | 規格書缺少取得系統ID功能 |
| 遺漏 | SEND TEXT | 2.功能需求 | 未定義 | Line 157-162 | EXEC CICS SEND TEXT FROM(WS-MESSAGE) | ❌ 不符 | 規格書缺少純文字訊息顯示功能 |
| 遺漏 | 日期時間處理 | 2.功能需求 | 未定義 | Line 167-182 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA | ❌ 不符 | 規格書缺少日期時間格式化功能 |

#### 1.2 流程與邏輯檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 首次進入判斷 | 3.流程與邏輯 | 判斷是否首次進入（EIBCALEN = 0） | Line 74 | IF EIBCALEN = 0 | ✅ 相符 | 流程描述正確 |
| 一致 | ENTER鍵處理 | 3.流程與邏輯 | ENTER 鍵：執行登入驗證流程 | Line 80 | WHEN DFHENTER | ✅ 相符 | 流程描述正確 |
| 一致 | PF3鍵處理 | 3.流程與邏輯 | PF3 鍵：顯示感謝訊息並結束 | Line 82 | WHEN DFHPF3 | ✅ 相符 | 流程描述正確 |
| 一致 | 輸入驗證 | 3.流程與邏輯 | 驗證必填欄位（使用者ID、密碼） | Line 111-121 | WHEN USERIDI/PASSWDI = SPACES OR LOW-VALUES | ✅ 相符 | 流程描述正確 |

#### 1.3 輸入/輸出檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | USERIDI欄位 | 4.輸入/輸出 | USERIDI PIC X(8) | COSGN00.CPY Line 95 | USERIDI PIC X(8) | ✅ 相符 | 欄位定義一致 |
| 一致 | PASSWDI欄位 | 4.輸入/輸出 | PASSWDI PIC X(8) | COSGN00.CPY Line 103 | PASSWDI PIC X(8) | ✅ 相符 | 欄位定義一致 |
| 一致 | ERRMSGO欄位 | 4.輸入/輸出 | ERRMSGO PIC X(78) | COSGN00.CPY Line 175 | ERRMSGO PIC X(78) | ✅ 相符 | 欄位定義一致 |
| 一致 | 工作變數 | 4.輸入/輸出 | WS-PGMNAME等變數定義 | Line 30-40 | 01 WS-VARIABLES各欄位 | ✅ 相符 | 變數定義正確 |

#### 1.4 限制條件檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 使用者ID空白檢查 | 5.限制條件 | BC-003: 使用者ID不可為空白 | Line 111-115 | WHEN USERIDI = SPACES OR LOW-VALUES | ✅ 相符 | 邊界條件正確 |
| 一致 | 密碼空白檢查 | 5.限制條件 | BC-004: 密碼不可為空白 | Line 116-120 | WHEN PASSWDI = SPACES OR LOW-VALUES | ✅ 相符 | 邊界條件正確 |
| 一致 | 錯誤處理 | 5.限制條件 | 各種錯誤情況處理 | Line 210-242 | EVALUATE WS-RESP-CD | ✅ 相符 | 錯誤處理完整 |

#### 1.5 系統相依性檢查

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | Copybook清單 | 6.系統相依性 | 所有COPY語句 | Line 44-54 | COPY COCOM01Y等 | ✅ 相符 | Copybook清單完整 |
| 一致 | 檔案存取 | 6.系統相依性 | USRSEC檔案READ | Line 201 | EXEC CICS READ DATASET(WS-USRSEC-FILE) | ✅ 相符 | 檔案存取正確 |
| 一致 | 程式呼叫 | 6.系統相依性 | COADM01C/COMEN01C XCTL | Line 220/224 | EXEC CICS XCTL PROGRAM | ✅ 相符 | 程式呼叫正確 |

### 二、幻覺檢查（規格書有描述但程式碼未實現的內容）

**檢查結果**: 未發現幻覺項目。規格書中描述的所有功能都在程式碼中有對應實現。

### 三、不一致檢查（規格書與程式碼內容不符）

**檢查結果**: 未發現不一致項目。規格書與程式碼的內容定義完全一致。

---

## 總結報告

### 統計結果
- **遺漏項目總數**: 4項
- **幻覺項目總數**: 0項  
- **不一致項目總數**: 0項
- **一致項目總數**: 15項

### 遺漏項目詳細說明

1. **ASSIGN APPLID功能** (FR-011)
   - 程式碼位置: Line 184-186
   - 建議: 在功能需求表中新增「取得應用系統ID」功能

2. **ASSIGN SYSID功能** (FR-012)  
   - 程式碼位置: Line 187-189
   - 建議: 在功能需求表中新增「取得系統ID」功能

3. **SEND TEXT功能** (FR-013)
   - 程式碼位置: Line 157-162  
   - 建議: 在功能需求表中新增「顯示純文字訊息」功能

4. **日期時間處理功能** (FR-014)
   - 程式碼位置: Line 167-182
   - 建議: 在功能需求表中新增「格式化日期時間顯示」功能

### 建議修正優先順序

1. **高優先級**: 補充ASSIGN APPLID/SYSID功能描述（系統識別相關）
2. **中優先級**: 補充SEND TEXT功能描述（錯誤處理相關）  
3. **低優先級**: 補充日期時間處理功能描述（顯示格式相關）

### 規格書完整度評分

**評分**: 79% (15/19項目完整)

**評分說明**:
- 核心功能描述完整且正確
- 主要流程邏輯準確
- 輸入輸出定義精確
- 錯誤處理涵蓋完整
- 僅缺少4項輔助功能描述

### 建議改善措施

1. **立即修正**: 在功能需求表中補充4項遺漏的功能描述
2. **品質提升**: 建立程式碼與規格書同步更新機制
3. **流程改善**: 在規格書撰寫時進行完整程式碼掃描

---

**驗證完成日期**: 2025-12-14  
**驗證人員**: AI Assistant  
**下次驗證建議**: 規格書修正後重新驗證

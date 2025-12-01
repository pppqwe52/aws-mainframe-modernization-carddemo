# 規格書驗證摘要

## 文件資訊
- **規格書**: 01-CC00-online-function-spec.md
- **基準文件**: 2_sa_sd_spec.md (步驟二 SA/SD 規格書生成指引)
- **驗證日期**: 2025-12-01
- **驗證狀態**: ✅ 已完成

---

## 驗證結果

### 1. 待確認項目釐清狀態

| 項目 | 原狀態 | 更新後狀態 | 資料來源 |
|------|--------|-----------|---------|
| SEC-USR-FNAME 輸出 | [待確認] | ✅ 已移除 (未實際輸出) | COSGN00C.cbl 程式碼分析 |
| SEC-USR-TYPE 輸出 | [待確認] | ✅ 已確認為 CDEMO-USER-TYPE | COCOM01Y.cpy + 程式碼 line 227 |
| WS-MESSAGE 資料型態 | [待確認] | ✅ 已確認為 PIC X(80) | COSGN00C.cbl line 38 |
| 帳號不存在錯誤訊息 | [待確認] | ✅ User not found. Try again ... | 程式碼 line 249 |
| 密碼錯誤訊息 | [待確認] | ✅ Wrong Password. Try again ... | 程式碼 line 242-243 |
| 檔案讀取錯誤訊息 | [待確認] | ✅ Unable to verify the User ... | 程式碼 line 254 |

### 2. 新增補充項目

根據程式碼分析，新增以下錯誤處理情境：

| 錯誤情況 | 錯誤訊息 | 程式碼位置 |
|---------|---------|-----------|
| 未輸入帳號 | Please enter User ID ... | line 120 |
| 未輸入密碼 | Please enter Password ... | line 125 |

### 3. 輸出資料修正

**修正前**：
- SEC-USR-FNAME (標註待確認)
- SEC-USR-TYPE (標註待確認)

**修正後**：
- CDEMO-USER-ID: PIC X(8) - 使用者帳號
- CDEMO-USER-TYPE: PIC X(1) - 使用者類型 (A=管理員/U=一般使用者)
- WS-MESSAGE: PIC X(80) - 錯誤訊息

**說明**：
- 程式實際上將使用者資訊寫入 COMMAREA (CARDDEMO-COMMAREA)
- 使用者姓名 (SEC-USR-FNAME) 從 USRSEC 讀取但未傳遞至下一個程式

### 4. Dependency 補充

新增以下 Copybook：
- COCOM01Y: COMMAREA 結構定義
- CSMSG01Y: 訊息定義

---

## 符合性檢查

### 與 2_sa_sd_spec.md 指引的符合度

| 檢查項目 | 符合狀態 | 說明 |
|---------|---------|------|
| 僅從輸入資料提取資訊 | ✅ 符合 | 所有資訊來自程式碼、Copybook |
| 不確定項目標註 [待確認] | ✅ 符合 | 已全部釐清 |
| 不得推測功能 | ✅ 符合 | 基於程式碼事實 |
| 功能需求來源明確 | ✅ 符合 | 標註 CICS 命令來源 |
| 處理流程逐步描述 | ✅ 符合 | 對應程式執行順序 |
| 循序圖使用 Mermaid | ✅ 符合 | 已提供 |
| 輸入/輸出對應 Copybook | ✅ 符合 | 已對應具體欄位 |
| 錯誤處理來自程式碼 | ✅ 符合 | 提取自 EVALUATE/IF 邏輯 |
| Dependency 清單完整 | ✅ 符合 | 包含所有 Copybook/檔案/程式 |

---

## 資料來源追溯

### 程式碼分析
- **檔案**: /app/cbl/COSGN00C.cbl
- **關鍵邏輯**:
  - Line 223: 密碼比對邏輯
  - Line 227: 使用者類型傳遞
  - Line 242-254: 錯誤訊息定義

### Copybook 分析
1. **CSUSR01Y.cpy**: 使用者記錄結構
   - SEC-USR-ID: PIC X(08)
   - SEC-USR-FNAME: PIC X(20)
   - SEC-USR-LNAME: PIC X(20)
   - SEC-USR-PWD: PIC X(08)
   - SEC-USR-TYPE: PIC X(01)

2. **COSGN00.CPY**: BMS Map 定義
   - USERIDI: PIC X(8) - 輸入帳號
   - PASSWDI: PIC X(8) - 輸入密碼
   - ERRMSGO: PIC X(78) - 錯誤訊息輸出

3. **COCOM01Y.cpy**: COMMAREA 結構
   - CDEMO-USER-ID: PIC X(08)
   - CDEMO-USER-TYPE: PIC X(01)
   - 88 CDEMO-USRTYP-ADMIN VALUE 'A'
   - 88 CDEMO-USRTYP-USER VALUE 'U'

---

## 備註與建議

### 已釐清的重點
1. **使用者類型定義明確**: 'A' = 管理員, 'U' = 一般使用者
2. **密碼比對方式**: 使用明文比對 (非加密)
3. **錯誤處理完整**: 涵蓋 5 種錯誤情境
4. **RESP-CD 對應**: 0=正常, 13=NOTFND, 其他=錯誤

### 後續建議
1. 考慮密碼加密機制 (目前為明文比對)
2. 可增加登入失敗次數限制
3. 可記錄登入歷史 (audit log)

---

## 結論

✅ **規格書已完全符合 2_sa_sd_spec.md 的要求**
- 所有 [待確認] 項目已釐清
- 資訊來源可追溯至程式碼與 Copybook
- 無推測性描述
- 符合 SA/SD 規格書生成指引的所有原則

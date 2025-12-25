---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：6項
  - 遺漏補充：5項
  - 幻覺刪除：0項
  - 不一致更新：1項
- 驗證報告：/3_verify_sa_sd/06-CCLI-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-006
#### 功能名稱: 信用卡清單瀏覽
#### 對應程式: COCRDLIC
#### 交易代碼: CCLI

---

##### 1. 背景與目的

**功能存在原因**：
- 提供信用卡資料的清單瀏覽功能，支援分頁顯示
- 根據使用者權限控制顯示範圍（管理員可查看所有卡片，一般使用者僅能查看關聯帳戶的卡片）
- 提供篩選條件以縮小查詢範圍

**要解決的問題**：
- 大量信用卡資料的分頁瀏覽
- 支援帳戶編號和卡號的篩選查詢
- 提供選擇功能以進入詳細查詢或更新作業

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 程式初始化處理 | 流程控制 | INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE, WS-COMMAREA (段落: 0000-MAIN) |
| FR-002 | COMMAREA長度檢查 | 參數驗證 | IF EIBCALEN = 0 (段落: 0000-MAIN) |
| FR-003 | 程式來源檢查 | 參數驗證 | IF (CDEMO-PGM-ENTER AND CDEMO-FROM-PROGRAM NOT EQUAL LIT-THISPGM) (段落: 0000-MAIN) |
| FR-004 | PF鍵有效性檢查 | 參數驗證 | SET PFK-INVALID TO TRUE, IF CCARD-AID-ENTER OR CCARD-AID-PFK03... (段落: 0000-MAIN) |
| FR-005 | 畫面屬性設定 | 處理邏輯 | MOVE DFHBMPRF TO CRDSEL1A, MOVE DFHRED TO CRDSEL1C (段落: 1250-SETUP-ARRAY-ATTRIBS) |
| FR-006 | 游標位置控制 | 處理邏輯 | MOVE -1 TO ACCTSIDL, MOVE -1 TO CARDSIDL (段落: 1300-SETUP-SCREEN-ATTRS) |
| FR-007 | 接收畫面輸入（篩選條件和選擇動作） | 參數驗證 | RECEIVE MAP CCRDLIA (段落: 2100-RECEIVE-SCREEN) |
| FR-008 | 驗證帳戶編號篩選條件格式 | 參數驗證 | IF CC-ACCT-ID IS NOT NUMERIC (段落: 2210-EDIT-ACCOUNT) |
| FR-009 | 驗證卡號篩選條件格式 | 參數驗證 | IF CC-CARD-NUM IS NOT NUMERIC (段落: 2220-EDIT-CARD) |
| FR-010 | 驗證選擇動作代碼 | 參數驗證 | EVALUATE SELECT-OK(I) (段落: 2250-EDIT-ARRAY) |
| FR-011 | 檢查單一選擇限制 | 參數驗證 | IF I > +1 (段落: 2250-EDIT-ARRAY) |
| FR-012 | 瀏覽信用卡檔案 | 資料存取 | STARTBR DATASET(LIT-CARD-FILE) (段落: 9000-READ-FORWARD) |
| FR-013 | 順向讀取信用卡記錄 | 資料存取 | READNEXT DATASET(LIT-CARD-FILE) (段落: 9000-READ-FORWARD) |
| FR-014 | 逆向讀取信用卡記錄 | 資料存取 | READPREV DATASET(LIT-CARD-FILE) (段落: 9100-READ-BACKWARDS) |
| FR-015 | 篩選記錄條件判斷 | 處理邏輯 | IF CARD-ACCT-ID = CC-ACCT-ID (段落: 9500-FILTER-RECORDS) |
| FR-016 | 分頁控制邏輯 | 處理邏輯 | IF WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES (段落: 9000-READ-FORWARD) |
| FR-017 | 畫面資料陣列填入 | 處理邏輯 | MOVE CARD-NUM TO WS-ROW-CARD-NUM (段落: 9000-READ-FORWARD) |
| FR-018 | 按鍵功能處理 | 流程控制 | EVALUATE CCARD-AID-ENTER/PFK07/PFK08 (段落: 0000-MAIN) |
| FR-019 | 轉向信用卡詳細查詢 | 流程控制 | XCTL PROGRAM(LIT-CARDDTLPGM) (段落: 0000-MAIN) |
| FR-020 | 轉向信用卡更新作業 | 流程控制 | XCTL PROGRAM(LIT-CARDUPDPGM) (段落: 0000-MAIN) |
| FR-021 | 返回主選單 | 流程控制 | XCTL PROGRAM(LIT-MENUPGM) (段落: 0000-MAIN) |
| FR-022 | 檔案瀏覽結束處理 | 錯誤處理 | ENDBR FILE(LIT-CARD-FILE) (段落: 9000-READ-FORWARD-EXIT) |
| FR-023 | 檔案操作錯誤處理 | 錯誤處理 | WHEN DFHRESP(ENDFILE) (段落: 9000-READ-FORWARD) |
| FR-024 | 輸入驗證錯誤處理 | 錯誤處理 | SET INPUT-ERROR TO TRUE (段落: 2210-EDIT-ACCOUNT) |
| FR-025 | 系統日期時間取得 | 處理邏輯 | FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: 1100-SCREEN-INIT) |
| FR-026 | 選擇動作計數處理 | 處理邏輯 | INSPECT WS-EDIT-SELECT-FLAGS TALLYING I (段落: 2250-EDIT-ARRAY) |
| FR-027 | 錯誤旗標設定處理 | 處理邏輯 | INSPECT WS-EDIT-SELECT-ERROR-FLAGS REPLACING (段落: 2250-EDIT-ARRAY) |
| FR-028 | 逆向瀏覽計數器計算 | 處理邏輯 | COMPUTE WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES + 1 (段落: 9100-READ-BACKWARDS) |
| FR-029 | 程式返回處理 | 流程控制 | EXEC CICS RETURN TRANSID(LIT-THISTRANID) (段落: COMMON-RETURN) |

---

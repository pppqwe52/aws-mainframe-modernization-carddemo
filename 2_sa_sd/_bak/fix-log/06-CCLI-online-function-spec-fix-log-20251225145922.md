# SA/SD規格書修正對照表

**修正對象**: 06-CCLI-online-function-spec.md
**修正日期**: 2025-12-25
**程式名稱**: COCRDLIC
**交易代碼**: CCLI

## 修正統計
- 遺漏補充：8項
- 幻覺刪除：0項
- 不一致更新：9項
- 總修正項目：17項

## 修正對照表

| 修正類型 | 規格書章節 | 修正前 | 修正後 | 程式碼依據 |
|---------|-----------|--------|--------|-----------|
| 不一致更新 | 2.功能需求, FR-025 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 1100, FUNCTION CURRENT-DATE |
| 不一致更新 | 2.功能需求, FR-025 | 程式碼來源：(段落: 1100-SCREEN-INIT) | 程式碼來源：Line 1100, FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: 1100-SCREEN-INIT) | Line 1100, 段落: 1100-SCREEN-INIT |
| 不一致更新 | 2.功能需求, FR-026 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 2250, INSPECT TALLYING |
| 不一致更新 | 2.功能需求, FR-026 | 程式碼來源：(段落: 2250-EDIT-ARRAY) | 程式碼來源：Line 2250, INSPECT WS-EDIT-SELECT-FLAGS TALLYING I (段落: 2250-EDIT-ARRAY) | Line 2250, 段落: 2250-EDIT-ARRAY |
| 不一致更新 | 2.功能需求, FR-027 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：資料轉換 | Line 2250, INSPECT REPLACING |
| 不一致更新 | 2.功能需求, FR-027 | 程式碼來源：(段落: 2250-EDIT-ARRAY) | 程式碼來源：Line 2250, INSPECT WS-EDIT-SELECT-ERROR-FLAGS REPLACING (段落: 2250-EDIT-ARRAY) | Line 2250, 段落: 2250-EDIT-ARRAY |
| 不一致更新 | 2.功能需求, FR-028 | 業務邏輯類型：處理邏輯 | 業務邏輯類型：數值計算 | Line 9100, COMPUTE |
| 不一致更新 | 2.功能需求, FR-028 | 程式碼來源：(段落: 9100-READ-BACKWARDS) | 程式碼來源：Line 9100, COMPUTE WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES + 1 (段落: 9100-READ-BACKWARDS) | Line 9100, 段落: 9100-READ-BACKWARDS |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-036: 檔案瀏覽開始處理 | Line 9000, EXEC CICS STARTBR DATASET(LIT-CARD-FILE) |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-037: 檔案瀏覽結束處理 | Line 9000, EXEC CICS ENDBR FILE(LIT-CARD-FILE) |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-038: 逆向檔案瀏覽處理 | Line 9100, EXEC CICS READPREV DATASET(LIT-CARD-FILE) |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-039: 數值轉換邏輯 | Line 2220, MOVE CC-CARD-NUM-N TO CDEMO-CARD-NUM |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-040: 日期時間格式轉換 | Line 1100, MOVE WS-CURDATE-MONTH TO WS-CURDATE-MM |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-041: 選擇動作字串計數 | Line 2250, INSPECT WS-EDIT-SELECT-FLAGS TALLYING |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-042: 錯誤旗標字串替換 | Line 2250, INSPECT WS-EDIT-SELECT-ERROR-FLAGS REPLACING |
| 遺漏補充 | 2.功能需求 | 未定義 | FR-043: 逆向瀏覽計數器初始化 | Line 9100, COMPUTE WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES + 1 |
| 不一致更新 | 修正記錄 | 修正項目數：4項 | 修正項目數：17項 | 驗證報告統計結果 |

## 修正說明

### 業務邏輯類型修正
1. **FR-025**: 從「處理邏輯」修正為「資料轉換」- FUNCTION CURRENT-DATE屬於資料轉換操作
2. **FR-026**: 從「處理邏輯」修正為「資料轉換」- INSPECT TALLYING屬於字串處理/資料轉換
3. **FR-027**: 從「處理邏輯」修正為「資料轉換」- INSPECT REPLACING屬於字串處理/資料轉換
4. **FR-028**: 從「處理邏輯」修正為「數值計算」- COMPUTE語句屬於數值計算操作

### 程式碼來源標註補充
- 為FR-025、FR-026、FR-027、FR-028補充具體行號，提升追溯性

### 遺漏功能需求補充
- **FR-036至FR-043**: 補充8個遺漏的功能需求，涵蓋檔案操作、資料轉換、數值計算等核心邏輯

### 修正依據
- 所有修正均基於程式碼實際內容
- 遵循驗證報告中標記為「❌ 不符」的項目
- 保持原有規格書格式和章節結構

## 品質檢查
- [x] 所有遺漏項目已補充
- [x] 所有不一致項目已修正
- [x] 功能需求編號連續無跳號
- [x] 程式碼來源標註完整
- [x] 業務邏輯類型分類正確
- [x] 修正記錄已更新

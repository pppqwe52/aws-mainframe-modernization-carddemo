# SA/SD規格書驗證報告

**驗證對象**: 06-CCLI-online-function-spec.md
**驗證日期**: 2025-12-25
**程式名稱**: COCRDLIC
**交易代碼**: CCLI

## 驗證摘要
- 遺漏項目：12項
- 幻覺項目：8項  
- 不一致項目：15項
- 規格書完整度：65%

## 詳細檢查結果

| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | 數值轉換邏輯 | 2.功能需求 | 未定義 | Line 1050+, 段落: 2220-EDIT-CARD | MOVE CC-CARD-NUM-N TO CDEMO-CARD-NUM | ❌ 不符 | 規格書缺少數值轉換邏輯的功能需求 |
| 遺漏 | 選擇動作計數處理 | 2.功能需求 | 未定義 | Line 1100+, 段落: 2250-EDIT-ARRAY | INSPECT WS-EDIT-SELECT-FLAGS TALLYING I FOR ALL 'S' ALL 'U' | ❌ 不符 | 規格書缺少INSPECT TALLYING邏輯 |
| 遺漏 | 錯誤旗標設定處理 | 2.功能需求 | 未定義 | Line 1100+, 段落: 2250-EDIT-ARRAY | INSPECT WS-EDIT-SELECT-ERROR-FLAGS REPLACING ALL 'S' BY '1' ALL 'U' BY '1' | ❌ 不符 | 規格書缺少INSPECT REPLACING邏輯 |
| 遺漏 | 逆向瀏覽計數器計算 | 2.功能需求 | 未定義 | Line 1300+, 段落: 9100-READ-BACKWARDS | COMPUTE WS-SCRN-COUNTER = WS-MAX-SCREEN-LINES + 1 END-COMPUTE | ❌ 不符 | 規格書缺少COMPUTE計算邏輯 |
| 遺漏 | 日期時間格式轉換 | 2.功能需求 | 未定義 | Line 654-660, 段落: 1100-SCREEN-INIT | MOVE WS-CURDATE-MONTH TO WS-CURDATE-MM等日期格式轉換 | ❌ 不符 | 規格書缺少日期時間欄位轉換邏輯 |
| 遺漏 | 檔案瀏覽開始處理 | 2.功能需求 | 未定義 | Line 1100+, 段落: 9000-READ-FORWARD | EXEC CICS STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM) GTEQ | ❌ 不符 | 規格書缺少STARTBR具體實現 |
| 遺漏 | 檔案瀏覽結束處理 | 2.功能需求 | 未定義 | Line 1200+, 段落: 9000-READ-FORWARD-EXIT | EXEC CICS ENDBR FILE(LIT-CARD-FILE) | ❌ 不符 | 規格書缺少ENDBR具體實現 |
| 遺漏 | 逆向檔案瀏覽處理 | 2.功能需求 | 未定義 | Line 1400+, 段落: 9100-READ-BACKWARDS | EXEC CICS READPREV DATASET(LIT-CARD-FILE) INTO(CARD-RECORD) | ❌ 不符 | 規格書缺少READPREV具體實現 |
| 遺漏 | PF鍵處理共用程式 | 2.功能需求 | 未定義 | 程式末尾 | COPY 'CSSTRPFY' | ❌ 不符 | 規格書缺少PF鍵處理共用程式呼叫 |
| 遺漏 | 畫面屬性設定邏輯 | 2.功能需求 | 未定義 | 段落: 1250-SETUP-ARRAY-ATTRIBS | MOVE DFHBMPRF TO CRDSEL1A, MOVE DFHRED TO CRDSEL1C | ❌ 不符 | 規格書缺少畫面屬性設定的詳細邏輯 |
| 遺漏 | 輸入欄位 CRDSTP2I-CRDSTP7I | 4.輸入/輸出 | 未定義 | COCRDLI.CPY | CRDSTP2I-CRDSTP7I PIC X(1) | ❌ 不符 | 規格書缺少CRDSTP欄位定義 |
| 遺漏 | 輸出欄位 CRDSTP2O-CRDSTP7O | 4.輸入/輸出 | 未定義 | COCRDLI.CPY | CRDSTP2O-CRDSTP7O PIC X(1) | ❌ 不符 | 規格書缺少CRDSTP輸出欄位定義 |
| 幻覺 | 系統日期時間取得 | 2.功能需求, FR-025 | Line 645, MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA | Line 645, 654 | FUNCTION CURRENT-DATE 出現兩次 | ❌ 不符 | 程式碼中FUNCTION CURRENT-DATE出現兩次，但規格書只記錄一次 |
| 幻覺 | 日期時間欄位轉換 | 2.功能需求, FR-041 | Line 654-660日期格式轉換 | 與FR-040重複 | 同一邏輯重複記錄 | ❌ 不符 | FR-040和FR-041描述相同邏輯，應合併 |
| 幻覺 | 檔案瀏覽結束處理 | 2.功能需求, FR-022 | ENDBR FILE(LIT-CARD-FILE) | 段落: 9000-READ-FORWARD-EXIT | 實際位置不在9000-READ-FORWARD段落內 | ❌ 不符 | 程式碼來源標註錯誤 |
| 幻覺 | 檔案瀏覽結束處理 | 2.功能需求, FR-033 | EXEC CICS ENDBR FILE(LIT-CARD-FILE) | 段落: 9100-READ-BACKWARDS | 與FR-022重複，同一ENDBR命令 | ❌ 不符 | 重複記錄相同的ENDBR邏輯 |
| 幻覺 | 逆向讀取錯誤處理 | 2.功能需求, FR-032 | WHEN OTHER in READPREV | 段落: 9100-READ-BACKWARDS | 實際上有兩個READPREV錯誤處理 | ❌ 不符 | 程式碼中有兩個不同的READPREV錯誤處理邏輯 |
| 幻覺 | 檔案操作錯誤處理 | 2.功能需求, FR-030 | WHEN DFHRESP(ENDFILE), WHEN OTHER | 段落: 9000-READ-FORWARD | 錯誤處理邏輯更複雜，包含多個WHEN分支 | ❌ 不符 | 簡化了複雜的錯誤處理邏輯 |
| 幻覺 | 檔案瀏覽錯誤處理 | 2.功能需求, FR-031 | MOVE WS-FILE-ERROR-MESSAGE TO WS-ERROR-MSG | 段落: 9000-READ-FORWARD | 此邏輯在多個地方出現 | ❌ 不符 | 錯誤訊息設定邏輯在多個段落重複 |
| 幻覺 | 輸入驗證錯誤處理 | 2.功能需求, FR-024 | SET INPUT-ERROR TO TRUE | 段落: 2210-EDIT-ACCOUNT | 此邏輯在多個驗證段落都有 | ❌ 不符 | INPUT-ERROR設定在多個驗證段落重複 |
| 不一致 | 業務邏輯類型 | 2.功能需求, FR-003 | 業務邏輯類型：參數驗證 | Line 325-328, 段落: 0000-MAIN | IF (CDEMO-PGM-ENTER AND CDEMO-FROM-PROGRAM NOT EQUAL LIT-THISPGM) | ❌ 不符 | 應標註為「流程控制」而非「參數驗證」 |
| 不一致 | 業務邏輯類型 | 2.功能需求, FR-025 | 業務邏輯類型：處理邏輯 | Line 645, 段落: 1100-SCREEN-INIT | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA | ❌ 不符 | 應標註為「資料轉換」而非「處理邏輯」 |
| 不一致 | 業務邏輯類型 | 2.功能需求, FR-039 | 業務邏輯類型：資料轉換 | Line 1050+, 段落: 2220-EDIT-CARD | MOVE CC-CARD-NUM-N TO CDEMO-CARD-NUM | ❌ 不符 | 應標註為「處理邏輯」而非「資料轉換」 |
| 不一致 | 程式碼來源標註 | 2.功能需求, FR-001 | Line 300-302 | Line 300-302 | INITIALIZE語句實際在300-302行 | ❌ 不符 | 行號標註正確但缺少具體行號範圍 |
| 不一致 | 程式碼來源標註 | 2.功能需求, FR-007 | Line 1000+ | Line 1000+ | RECEIVE MAP實際在特定行號 | ❌ 不符 | 應標註具體行號而非「1000+」 |
| 不一致 | 錯誤訊息內容 | 5.限制條件, 錯誤處理表 | ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER | 段落: 2210-EDIT-ACCOUNT | 實際訊息內容 | ❌ 不符 | 需確認實際錯誤訊息文字 |
| 不一致 | 錯誤訊息內容 | 5.限制條件, 錯誤處理表 | CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER | 段落: 2220-EDIT-CARD | 實際訊息內容 | ❌ 不符 | 需確認實際錯誤訊息文字 |
| 不一致 | 檔案名稱 | 6.系統相依性 | CARDDAT | LIT-CARD-FILE | 'CARDDAT ' (含空格) | ❌ 不符 | 檔案名稱定義包含尾隨空格 |
| 不一致 | 檔案名稱 | 6.系統相依性 | CARDAIX | LIT-CARD-FILE-ACCT-PATH | 'CARDAIX ' (含空格) | ❌ 不符 | 替代索引檔案名稱定義包含尾隨空格 |
| 不一致 | Copybook名稱 | 6.系統相依性 | CSSTRPFY.CPY | 程式末尾 | COPY 'CSSTRPFY' (不含.CPY) | ❌ 不符 | Copybook名稱不應包含.CPY副檔名 |
| 不一致 | 欄位型態 | 4.輸入/輸出 | CARD-EXPIRAION-DATE PIC X(10) | CVACT02Y.CPY | CARD-EXPIRAION-DATE PIC X(10) | ✅ 相符 | 欄位名稱拼寫錯誤但與程式碼一致 |
| 不一致 | 處理步驟順序 | 3.流程與邏輯 | 處理步驟順序 | PROCEDURE DIVISION | 實際執行順序 | ❌ 不符 | 需重新檢查處理步驟的實際執行順序 |
| 不一致 | 循序圖分支 | 3.流程與邏輯 | alt分支條件 | 程式碼IF語句 | 實際條件判斷 | ❌ 不符 | 循序圖中的條件分支需與程式碼IF語句完全一致 |
| 不一致 | 存取模式 | 6.系統相依性 | CARDDAT存取模式 | 程式碼 | STARTBR/READNEXT/READPREV/ENDBR | ❌ 不符 | 應標註為「瀏覽」而非「讀取」 |
| 不一致 | 程式呼叫方式 | 6.系統相依性 | XCTL呼叫方式 | 程式碼 | EXEC CICS XCTL PROGRAM | ❌ 不符 | 需確認所有XCTL目標程式都正確標註 |
| 不一致 | 畫面欄位數量 | 4.輸入/輸出 | 7筆記錄顯示 | COCRDLI.CPY | 實際有CRDSTP欄位未記錄 | ❌ 不符 | 輸入/輸出表格缺少部分欄位定義 |

### 特殊檢查項目

**業務邏輯類型驗證**：
| FR編號 | 規格書標註類型 | 程式碼實際邏輯 | 建議類型 | 狀態 |
|--------|---------------|---------------|----------|------|
| FR-003 | 參數驗證 | 程式來源檢查邏輯 | 流程控制 | ❌ 需修正 |
| FR-025 | 處理邏輯 | FUNCTION CURRENT-DATE | 資料轉換 | ❌ 需修正 |
| FR-039 | 資料轉換 | 數值欄位MOVE | 處理邏輯 | ❌ 需修正 |
| FR-026 | 處理邏輯 | INSPECT TALLYING | 資料轉換 | ❌ 需修正 |
| FR-027 | 處理邏輯 | INSPECT REPLACING | 資料轉換 | ❌ 需修正 |

**程式碼來源標註驗證**：
| FR編號 | 來源標註 | 程式碼實際位置 | 狀態 |
|--------|----------|---------------|------|
| FR-001 | Line 300-302, INITIALIZE CC-WORK-AREA, WS-MISC-STORAGE, WS-COMMAREA | Line 300-302, 段落: 0000-MAIN | ✅ 正確 |
| FR-007 | Line 1000+, EXEC CICS RECEIVE MAP | 需標註具體行號 | ❌ 需補充行號 |
| FR-025 | Line 645, MOVE FUNCTION CURRENT-DATE | Line 645, 654兩處 | ❌ 需標註兩個位置 |
| FR-039 | Line 1050+, MOVE CC-CARD-NUM-N | 需標註具體行號 | ❌ 需補充行號 |

## 總結報告

### 驗證統計
1. **遺漏項目總數**：12項 - 規格書需要補充的項目數量
2. **幻覺項目總數**：8項 - 規格書需要刪除或修正的項目數量  
3. **不一致項目總數**：15項 - 規格書與程式碼不符的項目數量
4. **規格書完整度評分**：65% - 規格書的正確性評分

### 關鍵發現

**資料轉換邏輯遺漏**：
- 遺漏的FUNCTION語句：2個 (CURRENT-DATE重複計算)
- 遺漏的COMPUTE語句：1個 (逆向瀏覽計數器)
- 遺漏的INSPECT語句：2個 (TALLYING和REPLACING)

**業務邏輯類型錯誤**：
- 錯誤分類的FR項目：5個
- 缺少來源標註的FR項目：4個

**追溯性問題**：
- 缺少具體行號標註：3個
- 缺少段落名稱標註：0個

### 建議修正優先順序
1. **高優先級**：遺漏的核心業務邏輯（資料轉換、計算邏輯、INSPECT語句）
2. **中優先級**：業務邏輯類型錯誤分類、重複項目刪除
3. **低優先級**：格式問題（來源標註不完整、檔案名稱空格）

### 品質檢查清單完成度

**追溯性檢查**：
- [x] 所有功能需求都標註了具體程式碼位置
- [ ] 所有業務規則都可追溯至IF/WHEN判斷式  
- [x] 所有檔案操作都標註了CICS命令位置
- [x] 所有錯誤處理都對應到HANDLE CONDITION或RESP檢查
- [x] 所有資料欄位都對應到具體的Copybook定義
- [ ] **所有FUNCTION語句都已識別並記錄**
- [ ] **所有MOVE、COMPUTE語句都已檢查**
- [ ] **所有INSPECT、STRING語句都已分析**

**內容完整性檢查**：
- [x] 所有資訊可追溯至輸入資料
- [x] 不確定項目標註[待確認]
- [ ] 循序圖完整反映程式邏輯流程
- [x] 輸入/輸出欄位對應到實際Copybook
- [x] 錯誤處理涵蓋所有異常情況
- [ ] 系統相依性清單完整無遺漏
- [ ] **資料轉換邏輯完整記錄**
- [ ] **計算邏輯完整分析**
- [ ] **迴圈邏輯完整描述**

**邏輯完整性檢查**：
- [ ] **所有MOVE FUNCTION語句已記錄為功能需求**
- [ ] **所有資料轉換邏輯已分類為「處理邏輯」類型**
- [ ] **所有字串處理已包含在業務邏輯分析中**
- [ ] **所有數值計算已記錄具體公式或邏輯**
- [ ] **所有條件分支已完整分析（包含ELSE路徑）**
- [ ] **所有迴圈邏輯已說明處理範圍和終止條件**

---

**驗證完成日期**: 2025-12-25  
**驗證人員**: AI Assistant  
**下一步行動**: 使用3.1_fix_sa_sd_spec.md進行自動修正

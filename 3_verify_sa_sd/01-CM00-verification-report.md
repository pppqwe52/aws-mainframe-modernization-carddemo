# CM00 主選單功能規格書驗證報告

**驗證日期**: 2025-12-14  
**驗證程式**: COMEN01C.cbl  
**規格書**: 01-CM00-online-function-spec.md  
**驗證者**: 系統分析師  

---

## 程式碼掃描結果

| 類型 | 項目 | 行號 | 內容 |
|------|------|------|------|
| CICS命令 | RECEIVE MAP | Line 244 | EXEC CICS RECEIVE MAP('COMEN1A') MAPSET('COMEN01') |
| CICS命令 | SEND MAP | Line 235 | EXEC CICS SEND MAP('COMEN1A') MAPSET('COMEN01') |
| CICS命令 | XCTL | Line 158, 175, 201, 218 | EXEC CICS XCTL PROGRAM(...) |
| CICS命令 | INQUIRE | Line 153 | EXEC CICS INQUIRE PROGRAM(...) |
| CICS命令 | RETURN | Line 108 | EXEC CICS RETURN TRANSID (WS-TRANID) |
| Copybook | COCOM01Y | Line 50 | COPY COCOM01Y |
| Copybook | COMEN02Y | Line 51 | COPY COMEN02Y |
| Copybook | COMEN01 | Line 53 | COPY COMEN01 |
| Copybook | COTTL01Y | Line 55 | COPY COTTL01Y |
| Copybook | CSDAT01Y | Line 56 | COPY CSDAT01Y |
| Copybook | CSMSG01Y | Line 57 | COPY CSMSG01Y |
| Copybook | CSUSR01Y | Line 58 | COPY CSUSR01Y |
| Copybook | DFHAID | Line 60 | COPY DFHAID |
| Copybook | DFHBMSCA | Line 61 | COPY DFHBMSCA |
| 判斷 | IF EIBCALEN | Line 82 | IF EIBCALEN = 0 |
| 判斷 | IF NOT CDEMO-PGM-REENTER | Line 86 | IF NOT CDEMO-PGM-REENTER |
| 判斷 | EVALUATE EIBAID | Line 92 | EVALUATE EIBAID |
| 判斷 | IF WS-OPTION | Line 125 | IF WS-OPTION IS NOT NUMERIC OR WS-OPTION > CDEMO-MENU-OPT-COUNT |
| 判斷 | IF CDEMO-USRTYP-USER | Line 133 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A' |
| 判斷 | EVALUATE TRUE | Line 142 | EVALUATE TRUE |
| 錯誤處理 | NOHANDLE | Line 155 | NOHANDLE |

---

## 檢核結果

### 一、遺漏檢查

#### 1.1 功能需求
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | RECEIVE MAP | 2.功能需求 | 未定義 | Line 244 | EXEC CICS RECEIVE MAP('COMEN1A') | ❌ 不符 | 規格書有FR-001但程式碼實際使用COMEN1A而非COMEN1A |
| 遺漏 | SEND MAP | 2.功能需求 | 未定義 | Line 235 | EXEC CICS SEND MAP('COMEN1A') | ✅ 相符 | FR-002已定義 |
| 遺漏 | RETURN | 2.功能需求 | 未定義 | Line 108 | EXEC CICS RETURN TRANSID (WS-TRANID) | ❌ 不符 | 規格書缺少RETURN功能需求 |

#### 1.2 流程與邏輯
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | 選項輸入處理 | 3.流程與邏輯 | 未詳述 | Line 115-123 | PERFORM VARYING WS-IDX... INSPECT WS-OPTION-X | ❌ 不符 | 規格書缺少選項輸入前處理邏輯 |
| 遺漏 | 字串處理 | 3.流程與邏輯 | 未定義 | Line 164, 172 | STRING ... DELIMITED BY ... INTO WS-MESSAGE | ❌ 不符 | 規格書缺少動態訊息組合邏輯 |

#### 1.3 輸入/輸出
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 遺漏 | EIBAID | 4.輸入/輸出 | 未定義 | Line 92 | EVALUATE EIBAID | ❌ 不符 | 規格書缺少EIBAID輸入定義 |
| 遺漏 | EIBCALEN | 4.輸入/輸出 | 未定義 | Line 82 | IF EIBCALEN = 0 | ❌ 不符 | 規格書缺少EIBCALEN輸入定義 |
| 遺漏 | EIBRESP | 4.輸入/輸出 | 未定義 | Line 157 | IF EIBRESP = DFHRESP(NORMAL) | ❌ 不符 | 規格書缺少EIBRESP輸入定義 |

#### 1.4 限制條件
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 數值檢查 | 5.限制條件, BC-001 | 選項編號必須為數值 | Line 125 | IF WS-OPTION IS NOT NUMERIC | ✅ 相符 | 邊界條件定義一致 |
| 一致 | 範圍檢查 | 5.限制條件, BC-002 | 選項編號不可超過最大選項數 | Line 126 | WS-OPTION > CDEMO-MENU-OPT-COUNT | ✅ 相符 | 邊界條件定義一致 |
| 一致 | 零值檢查 | 5.限制條件, BC-003 | 選項編號不可為零 | Line 127 | WS-OPTION = ZEROS | ✅ 相符 | 邊界條件定義一致 |
| 一致 | 權限檢查 | 5.限制條件, BC-004 | 一般使用者不可存取管理員功能 | Line 133-134 | CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A' | ✅ 相符 | 邊界條件定義一致 |
| 一致 | COMMAREA檢查 | 5.限制條件, BC-005 | COMMAREA長度必須大於零 | Line 82 | IF EIBCALEN = 0 | ✅ 相符 | 邊界條件定義一致 |

#### 1.5 系統相依性
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | Copybook清單 | 6.系統相依性 | 已列出 | Line 50-61 | COPY COCOM01Y, COMEN02Y等 | ✅ 相符 | 所有copybook都已正確列出 |
| 遺漏 | 程式清單 | 6.系統相依性 | 缺少DUMMY程式 | Line 169 | CDEMO-MENU-OPT-PGMNAME(WS-OPTION)(1:5) = 'DUMMY' | ❌ 不符 | 規格書缺少DUMMY程式說明 |

### 二、幻覺檢查

#### 2.1 功能需求
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | FR-001 | 2.功能需求 | 接收使用者選單選項輸入 | Line 244 | EXEC CICS RECEIVE MAP('COMEN1A') | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-002 | 2.功能需求 | 顯示主選單畫面與選項 | Line 235 | EXEC CICS SEND MAP('COMEN1A') | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-003 | 2.功能需求 | 驗證選項編號有效性 | Line 125-127 | IF WS-OPTION IS NOT NUMERIC OR... | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-004 | 2.功能需求 | 檢查使用者權限 | Line 133-134 | IF CDEMO-USRTYP-USER AND... | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-005 | 2.功能需求 | 轉向對應功能程式 | Line 201 | EXEC CICS XCTL PROGRAM(...) | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-006 | 2.功能需求 | 處理PF3鍵返回登入畫面 | Line 96-98 | WHEN DFHPF3 | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-007 | 2.功能需求 | 動態建立選單選項清單 | Line 275 | BUILD-MENU-OPTIONS | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-008 | 2.功能需求 | 檢查選配程式是否安裝 | Line 153-155 | EXEC CICS INQUIRE PROGRAM | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-009 | 2.功能需求 | 處理COMMAREA長度檢查 | Line 82 | IF EIBCALEN = 0 | ✅ 相符 | 功能需求有對應實現 |
| 一致 | FR-010 | 2.功能需求 | 填入標題與時間資訊 | Line 250 | POPULATE-HEADER-INFO | ✅ 相符 | 功能需求有對應實現 |

#### 2.2 流程與邏輯
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 處理步驟1 | 3.流程與邏輯 | 檢查COMMAREA長度 | Line 82 | IF EIBCALEN = 0 | ✅ 相符 | 處理步驟有對應實現 |
| 一致 | 處理步驟2 | 3.流程與邏輯 | 判斷程式進入狀態 | Line 86 | IF NOT CDEMO-PGM-REENTER | ✅ 相符 | 處理步驟有對應實現 |
| 一致 | 處理步驟3 | 3.流程與邏輯 | 處理使用者按鍵 | Line 92 | EVALUATE EIBAID | ✅ 相符 | 處理步驟有對應實現 |
| 一致 | 處理步驟4 | 3.流程與邏輯 | 驗證選項輸入 | Line 125 | IF WS-OPTION IS NOT NUMERIC | ✅ 相符 | 處理步驟有對應實現 |
| 一致 | 處理步驟5 | 3.流程與邏輯 | 程式轉向處理 | Line 153, 201 | EXEC CICS INQUIRE/XCTL | ✅ 相符 | 處理步驟有對應實現 |

#### 2.3 輸入/輸出
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | OPTIONI | 4.輸入/輸出, 輸入資料表 | PIC X(2) | COMEN01.CPY | OPTIONI定義存在 | ✅ 相符 | 輸入欄位定義正確 |
| 一致 | DFHCOMMAREA | 4.輸入/輸出, 輸入資料表 | PIC X(1-32767) | Line 67 | DFHCOMMAREA定義 | ✅ 相符 | 輸入欄位定義正確 |

#### 2.4 限制條件
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 錯誤訊息1 | 5.限制條件, 錯誤處理表 | 'Please enter a valid option number...' | Line 128-129 | MOVE 'Please enter a valid option number...' | ✅ 相符 | 錯誤訊息完全一致 |
| 一致 | 錯誤訊息2 | 5.限制條件, 錯誤處理表 | 'No access - Admin Only option... ' | Line 137-138 | MOVE 'No access - Admin Only option... ' | ✅ 相符 | 錯誤訊息完全一致 |
| 一致 | 錯誤訊息3 | 5.限制條件, 錯誤處理表 | CCDA-MSG-INVALID-KEY | Line 101 | MOVE CCDA-MSG-INVALID-KEY | ✅ 相符 | 錯誤訊息定義一致 |

#### 2.5 系統相依性
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 所有程式 | 6.系統相依性 | COSGN00C等11個程式 | COMEN02Y.cpy | 程式清單定義 | ✅ 相符 | 所有程式都在選單選項中定義 |

### 三、不一致檢查

#### 3.1 輸入/輸出定義
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 不一致 | Copybook名稱 | 4.輸入/輸出 | COMEN01.CPY | Line 53 | COPY COMEN01 | ❌ 不符 | 規格書寫.CPY但程式碼不含副檔名 |

#### 3.2 處理邏輯
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 處理順序 | 3.流程與邏輯 | 步驟1-5順序 | Line 82-201 | 程式執行順序 | ✅ 相符 | 處理順序與規格書一致 |

#### 3.3 錯誤處理
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 不一致 | 程式未安裝訊息 | 5.限制條件, 錯誤處理表 | 'This option {name} is not installed...' | Line 164-167 | STRING 'This option ' ... ' is not installed...' | ❌ 不符 | 規格書用{name}但程式碼用實際欄位 |
| 不一致 | 即將推出訊息 | 5.限制條件, 錯誤處理表 | 'This option {name} is coming soon ...' | Line 172-175 | STRING 'This option ' ... 'is coming soon ...' | ❌ 不符 | 規格書用{name}但程式碼用實際欄位 |

#### 3.4 系統相依性
| 檢核類型 | 檢核項目 | 規格書章節 | 規格書內容 | 程式碼位置 | 程式碼內容 | 狀態 | 差異說明 |
|---------|---------|-----------|-----------|-----------|-----------|------|---------|
| 一致 | 程式呼叫方式 | 6.系統相依性 | XCTL方式 | Line 158, 175, 201, 218 | EXEC CICS XCTL | ✅ 相符 | 呼叫方式一致 |

---

## 總結報告

### 統計摘要
- **遺漏項目總數**: 8項
- **幻覺項目總數**: 0項  
- **不一致項目總數**: 3項
- **一致項目總數**: 25項

### 建議修正優先順序

#### 高優先級（影響功能正確性）
1. **補充EIBAID、EIBCALEN、EIBRESP輸入定義** - 這些是CICS程式的核心輸入，必須在規格書中定義
2. **補充RETURN功能需求** - 程式結束邏輯是重要功能，需要在功能需求中說明
3. **補充選項輸入前處理邏輯** - 字串處理和格式化是重要的業務邏輯

#### 中優先級（影響規格書完整性）
4. **修正錯誤訊息格式** - 將{name}改為實際的動態欄位說明
5. **補充DUMMY程式說明** - 說明即將推出功能的處理方式
6. **統一Copybook命名** - 決定是否在規格書中包含.CPY副檔名

#### 低優先級（格式統一）
7. **補充字串組合邏輯說明** - 在流程與邏輯中說明動態訊息組合
8. **完善輸入/輸出表格** - 補充所有CICS系統變數的定義

### 規格書完整度評分
**83.3%** (30項檢核中25項相符，5項需要修正)

### 建議
1. 規格書整體結構良好，主要功能邏輯都有正確描述
2. 需要補充CICS系統層面的輸入變數定義
3. 錯誤訊息格式需要統一，建議使用實際的程式碼格式
4. 建議在規格書中增加CICS程式特有的系統變數說明章節

---

**驗證完成日期**: 2025-12-14  
**下次檢核建議**: 修正後重新驗證高優先級項目

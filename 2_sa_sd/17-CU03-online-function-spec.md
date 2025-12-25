---
**修正記錄**
- 修正日期：2025-12-25
- 修正項目數：15項
- 修正類型：依據驗證報告修正遺漏、幻覺、不一致項目
- 驗證報告：/3_verify_sa_sd/17-CU03-verification-report.md
- 主要修正：新增遺漏的資料轉換邏輯、修正COMMAREA結構、補充程式碼來源標註
---

# 功能規格書（線上交易）

#### 功能編號: F-017
#### 功能名稱: 刪除使用者
#### 對應程式: COUSR03C
#### 交易代碼: CU03

---

##### 1. 背景與目的

**功能存在原因**：
- 提供管理員刪除系統使用者帳號的功能，維護使用者資料的完整性
- 支援使用者生命週期管理，當使用者離職或不再需要系統存取權限時進行帳號清理

**要解決的問題**：
- 從使用者安全檔案 (USRSEC) 中永久移除指定的使用者記錄
- 提供安全的刪除確認機制，避免誤刪重要使用者帳號
- 確保刪除操作的完整性和可追蹤性

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入要刪除的使用者ID | 流程控制 | RECEIVE MAP COUSR3A (段落: RECEIVE-USRDEL-SCREEN, 行: 225) |
| FR-002 | 驗證使用者ID不可為空白 | 參數驗證 | IF USRIDINI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY, 行: 119; DELETE-USER-INFO, 行: 175) |
| FR-003 | 查詢使用者安全檔案確認使用者存在 | 資料存取 | READ DATASET('USRSEC') KEY(SEC-USR-ID) UPDATE (段落: READ-USER-SEC-FILE, 行: 268-276) |
| FR-004 | 顯示使用者基本資訊供確認 | 處理邏輯 | MOVE SEC-USR-FNAME TO FNAMEI (段落: PROCESS-ENTER-KEY, 行: 158-160) |
| FR-005 | 執行使用者記錄刪除操作 | 資料存取 | DELETE DATASET('USRSEC') (段落: DELETE-USER-SEC-FILE, 行: 318-322) |
| FR-006 | 處理使用者不存在的錯誤情況 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: READ-USER-SEC-FILE, 行: 287; DELETE-USER-SEC-FILE, 行: 340) |
| FR-007 | 處理檔案存取異常 | 錯誤處理 | WHEN OTHER (段落: READ-USER-SEC-FILE, 行: 293; DELETE-USER-SEC-FILE, 行: 346) |
| FR-008 | 組合刪除成功確認訊息 | 處理邏輯 | STRING 'User ' SEC-USR-ID ' has been deleted ...' (段落: DELETE-USER-SEC-FILE, 行: 334-338) |
| FR-009 | 清空畫面欄位 | 流程控制 | PERFORM INITIALIZE-ALL-FIELDS (段落: CLEAR-CURRENT-SCREEN, 行: 356) |
| FR-010 | 返回上一個程式或選單 | 流程控制 | XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: RETURN-TO-PREV-SCREEN, 行: 194-197) |
| FR-011 | 處理功能鍵操作 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA, 行: 115) |
| FR-012 | 維持交易狀態 | 流程控制 | RETURN TRANSID('CU03') (段落: MAIN-PARA, 行: 170-172) |
| FR-013 | 取得系統當前日期時間 | 處理邏輯 | FUNCTION CURRENT-DATE (段落: POPULATE-HEADER-INFO, 行: 244) |
| FR-014 | 設定訊息顯示屬性 | 處理邏輯 | MOVE DFHGREEN/DFHNEUTR TO ERRMSGC (段落: READ-USER-SEC-FILE, 行: 284; DELETE-USER-SEC-FILE, 行: 332) |
| FR-015 | 除錯資訊輸出 | 錯誤處理 | DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD (段落: READ-USER-SEC-FILE, 行: 295; DELETE-USER-SEC-FILE, 行: 349) |
| FR-016 | 使用條件名稱進行狀態判斷 | 處理邏輯 | 88階層條件名稱 ERR-FLG-ON/OFF, USR-MODIFIED-YES/NO (段落: MAIN-PARA, 行: 35-40定義, 多處使用) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化交易狀態
   - 處理：轉向登入程式 COSGN00C

2. **初始化畫面** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 畫面初始化
   - 處理：MOVE LOW-VALUES TO COUSR3AO
   - 預設游標：MOVE -1 TO USRIDINL

3. **處理預選使用者** (段落: MAIN-PARA)
   - 檢查：IF CDEMO-CU03-USR-SELECTED NOT = SPACES AND LOW-VALUES
   - 業務邏輯：處理邏輯 - 從其他程式傳入的使用者ID
   - 處理：MOVE CDEMO-CU03-USR-SELECTED TO USRIDINI
   - 自動執行：PERFORM PROCESS-ENTER-KEY

4. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行查詢使用者資訊
   - PF3 鍵：返回上一個程式
   - PF4 鍵：清空畫面
   - PF5 鍵：執行刪除操作
   - PF12 鍵：返回管理員選單
   - 其他：顯示無效按鍵錯誤

5. **輸入參數驗證** (段落: PROCESS-ENTER-KEY, DELETE-USER-INFO)
   - 業務邏輯：參數驗證 - 使用者ID必填檢查
   - 使用者ID必填：IF USRIDINI = SPACES OR LOW-VALUES
   - 錯誤處理：設定錯誤旗標和訊息 'User ID can NOT be empty...'

6. **使用者資料查詢** (段落: READ-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 使用者安全檔案讀取
   - 執行：EXEC CICS READ DATASET('USRSEC') KEY(SEC-USR-ID) UPDATE
   - 成功：顯示 'Press PF5 key to delete this user ...'
   - 失敗：NOTFND 顯示 'User ID NOT found...'

7. **顯示使用者資訊** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 使用者資料顯示
   - 姓名顯示：MOVE SEC-USR-FNAME TO FNAMEI
   - 姓氏顯示：MOVE SEC-USR-LNAME TO LNAMEI
   - 類型顯示：MOVE SEC-USR-TYPE TO USRTYPEI

8. **執行刪除操作** (段落: DELETE-USER-SEC-FILE)
   - 業務邏輯：資料存取 - 使用者記錄刪除
   - 執行：EXEC CICS DELETE DATASET('USRSEC')
   - 成功：顯示刪除成功訊息並清空欄位
   - 失敗：顯示相應錯誤訊息

9. **畫面欄位初始化** (段落: INITIALIZE-ALL-FIELDS)
   - 業務邏輯：處理邏輯 - 畫面狀態重置
   - 清空所有輸入欄位：MOVE SPACES TO USRIDINI, FNAMEI, LNAMEI, USRTYPEI
   - 重設游標位置：MOVE -1 TO USRIDINL

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY, DELETE-USER-INFO)：
- **使用者ID驗證**：
  - 必填檢查：`IF USRIDINI = SPACES OR LOW-VALUES` → 錯誤訊息 'User ID can NOT be empty...'
  - 游標設定：`MOVE -1 TO USRIDINL` 將游標定位到使用者ID欄位

**核心邏輯** (段落: READ-USER-SEC-FILE, DELETE-USER-SEC-FILE)：
- **使用者查詢** (段落: READ-USER-SEC-FILE)：
  - 執行：`EXEC CICS READ DATASET('USRSEC') INTO(SEC-USER-DATA) RIDFLD(SEC-USR-ID) UPDATE`
  - 成功：`WHEN DFHRESP(NORMAL)` → 顯示確認訊息 'Press PF5 key to delete this user ...'
  - 不存在：`WHEN DFHRESP(NOTFND)` → 錯誤訊息 'User ID NOT found...'
  - 其他錯誤：`WHEN OTHER` → 錯誤訊息 'Unable to lookup User...'

- **使用者刪除** (段落: DELETE-USER-SEC-FILE)：
  - 執行：`EXEC CICS DELETE DATASET('USRSEC')`
  - 成功：`WHEN DFHRESP(NORMAL)` → 組合成功訊息並清空欄位
  - 不存在：`WHEN DFHRESP(NOTFND)` → 錯誤訊息 'User ID NOT found...'
  - 其他錯誤：`WHEN OTHER` → 錯誤訊息 'Unable to Update User...'

**資料邏輯** (段落: READ-USER-SEC-FILE, DELETE-USER-SEC-FILE)：
- **檔案讀取**：
  - 命令：`EXEC CICS READ DATASET('USRSEC') UPDATE`
  - 存取方式：隨機讀取並鎖定記錄 (UPDATE)
  - 主鍵：使用者ID (SEC-USR-ID)

- **檔案刪除**：
  - 命令：`EXEC CICS DELETE DATASET('USRSEC')`
  - 前提：必須先執行 READ UPDATE 鎖定記錄
  - 刪除後自動釋放記錄鎖定

**控制邏輯** (段落: RETURN-TO-PREV-SCREEN, MAIN-PARA)：
- **成功路徑** (段落: RETURN-TO-PREV-SCREEN)：
  - `EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)`
  - 預設程式：如果 CDEMO-TO-PROGRAM 為空，則轉向 'COSGN00C'

- **持續路徑** (段落: MAIN-PARA)：
  - `EXEC CICS RETURN TRANSID('CU03') COMMAREA(CARDDEMO-COMMAREA)`
  - 維持交易狀態，等待下次使用者操作

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COUSR03C as COUSR03C<br/>刪除使用者程式
    participant USRSEC as USRSEC<br/>使用者安全檔案
    participant PrevPgm as 上一個程式

    User->>COUSR03C: 輸入使用者ID (ENTER)
    COUSR03C->>COUSR03C: 驗證ID不為空 (PROCESS-ENTER-KEY)
    
    alt ID為空
        COUSR03C->>User: 顯示錯誤訊息 'User ID can NOT be empty...'
    else ID不為空
        COUSR03C->>USRSEC: READ UPDATE (READ-USER-SEC-FILE)
        
        alt 使用者不存在
            USRSEC->>COUSR03C: NOTFND
            COUSR03C->>User: 'User ID NOT found...'
        else 使用者存在
            USRSEC->>COUSR03C: 回傳使用者資料
            COUSR03C->>User: 顯示使用者資訊<br/>'Press PF5 key to delete this user ...'
            
            User->>COUSR03C: 按 PF5 確認刪除
            COUSR03C->>COUSR03C: 再次驗證ID (DELETE-USER-INFO)
            COUSR03C->>USRSEC: READ UPDATE (read-USER-SEC-FILE)
            COUSR03C->>USRSEC: DELETE (DELETE-USER-SEC-FILE)
            
            alt 刪除成功
                USRSEC->>COUSR03C: NORMAL
                COUSR03C->>COUSR03C: 清空欄位 (INITIALIZE-ALL-FIELDS)
                COUSR03C->>User: 'User XXX has been deleted ...'
            else 刪除失敗
                USRSEC->>COUSR03C: ERROR
                COUSR03C->>User: 顯示錯誤訊息
            end
        end
    end
    
    alt 按 PF3/PF12
        User->>COUSR03C: 返回上一程式
        COUSR03C->>PrevPgm: XCTL (RETURN-TO-PREV-SCREEN)
        PrevPgm->>User: 顯示上一程式畫面
    else 按 PF4
        User->>COUSR03C: 清空畫面
        COUSR03C->>COUSR03C: 初始化欄位 (CLEAR-CURRENT-SCREEN)
        COUSR03C->>User: 顯示清空畫面
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| USRIDINI | PIC X(8) | BMS Map | COUSR03.CPY | Y | 要刪除的使用者ID |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| FNAMEO | PIC X(20) | BMS Map | COUSR03.CPY | 使用者名字顯示 |
| LNAMEO | PIC X(20) | BMS Map | COUSR03.CPY | 使用者姓氏顯示 |
| USRTYPEO | PIC X(1) | BMS Map | COUSR03.CPY | 使用者類型顯示 |
| ERRMSGO | PIC X(78) | BMS Map | COUSR03.CPY | 錯誤或確認訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COUSR03.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COUSR03.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COUSR03.CPY | 畫面標題1 |
| TITLE02O | PIC X(40) | BMS Map | COUSR03.CPY | 畫面標題2 |
| CURDATEO | PIC X(8) | BMS Map | COUSR03.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COUSR03.CPY | 當前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COUSR03C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CU03' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-USRSEC-FILE | PIC X(8) | 'USRSEC  ' | 使用者安全檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-USR-MODIFIED | PIC X(1) | 'N' | 使用者修改旗標 (Y/N) |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM READ UPDATE/DELETE | 使用者安全檔案 |

**USRSEC 記錄結構** (來源: CSUSR01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| SEC-USR-ID | PIC X(8) | 使用者ID (主鍵) |
| SEC-USR-FNAME | PIC X(20) | 使用者名字 |
| SEC-USR-LNAME | PIC X(20) | 使用者姓氏 |
| SEC-USR-PWD | PIC X(8) | 使用者密碼 |
| SEC-USR-TYPE | PIC X(1) | 使用者類型 |
| SEC-USR-FILLER | PIC X(23) | 保留欄位 |

**COMMAREA 結構** (來源: COCOM01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CDEMO-FROM-TRANID | PIC X(4) | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | 來源程式名稱 |
| CDEMO-TO-TRANID | PIC X(4) | 目標交易代碼 |
| CDEMO-TO-PROGRAM | PIC X(8) | 目標程式名稱 |
| CDEMO-USER-ID | PIC X(8) | 登入使用者ID |
| CDEMO-USER-TYPE | PIC X(1) | 使用者類型 |
| CDEMO-PGM-CONTEXT | PIC 9(1) | 程式進入狀態 |

**注意**: 程式中定義了CDEMO-CU03-INFO結構但實際未使用，此結構包含：
- CDEMO-CU03-USRID-FIRST (PIC X(8)) - 未使用
- CDEMO-CU03-USRID-LAST (PIC X(8)) - 未使用  
- CDEMO-CU03-PAGE-NUM (PIC 9(8)) - 未使用
- CDEMO-CU03-NEXT-PAGE-FLG (PIC X(1)) - 未使用
- CDEMO-CU03-USR-SEL-FLG (PIC X(1)) - 未使用
- CDEMO-CU03-USR-SELECTED (PIC X(8)) - 僅在初始化時使用

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 使用者ID不可為空白或LOW-VALUES | 段落: PROCESS-ENTER-KEY (行: 119), DELETE-USER-INFO (行: 175) |
| BC-002 | 使用者ID長度限制為8位 | Copybook: COUSR03.CPY, CSUSR01Y.CPY |
| BC-003 | 刪除操作前必須先執行READ UPDATE鎖定記錄 | 段落: READ-USER-SEC-FILE (行: 268-276), DELETE-USER-SEC-FILE (行: 318-322) |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 使用者ID空白 | User ID can NOT be empty... | 停留原畫面，游標定位到使用者ID欄位 | 段落: PROCESS-ENTER-KEY (行: 121-124), DELETE-USER-INFO (行: 177-180) |
| 使用者不存在 (查詢時) | User ID NOT found... | 停留原畫面，游標定位到使用者ID欄位 | 段落: READ-USER-SEC-FILE (行: 287-291) |
| 使用者不存在 (刪除時) | User ID NOT found... | 停留原畫面，游標定位到使用者ID欄位 | 段落: DELETE-USER-SEC-FILE (行: 340-344) |
| 檔案讀取失敗 | Unable to lookup User... | 停留原畫面，游標定位到名字欄位 | 段落: READ-USER-SEC-FILE (行: 293-297) |
| 檔案刪除失敗 | Unable to Update User... | 停留原畫面，游標定位到名字欄位 | 段落: DELETE-USER-SEC-FILE (行: 346-350) |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA (行: 162-165) |
| 刪除成功 | User {使用者ID} has been deleted ... | 清空所有欄位，顯示綠色成功訊息 | 段落: DELETE-USER-SEC-FILE (行: 326-338) |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COUSR03 | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COCOM01Y | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | CSUSR01Y | 使用者安全檔案記錄結構 |
| Copybook | COTTL01Y | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y | 共用訊息定義 (錯誤訊息常數) |
| Copybook | DFHAID | CICS AID 鍵定義 (ENTER, PF3, PF4, PF5, PF12 等常數) |
| Copybook | DFHBMSCA | BMS 屬性定義 (DFHGREEN, DFHNEUTR 等常數) |
| 檔案 | USRSEC | 使用者安全檔案 (READ UPDATE, DELETE, 隨機存取) |
| 程式 | COSGN00C | 登入程式 (XCTL 目標程式，當無前一程式時) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標程式，PF12 返回) |
| BMS Map | COUSR3A | 刪除使用者畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2025-12-25  
**最後更新日期**: 2025-12-25  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COUSR03C.cbl (主程式)
- COUSR03.CPY (BMS Map)
- CSUSR01Y.CPY (使用者檔案記錄)
- COCOM01Y.CPY (COMMAREA 定義)

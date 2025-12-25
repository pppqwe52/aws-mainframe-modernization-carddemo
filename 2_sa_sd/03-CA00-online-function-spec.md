---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：6項
  - 遺漏補充：3項
  - 幻覺刪除：1項
  - 不一致更新：2項
- 驗證報告：/3_verify_sa_sd/03-CA00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能基本資訊
#### 功能編號: F-003
#### 功能名稱: 管理者選單
#### 對應程式: COADM01C
#### 交易代碼: CA00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供管理者專用的功能選單介面，集中管理系統管理功能
- 根據管理者權限提供使用者管理與交易類型管理功能
- 作為管理者登入後的主要導航中心

**要解決的問題**：
- 提供管理者友善的選單介面，顯示可用的管理功能選項
- 驗證使用者選擇的選項有效性，並導向對應的管理程式
- 處理選項選擇錯誤與程式不存在的異常情況

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 判斷是否首次進入 | 流程控制 | IF EIBCALEN = 0 (段落: MAIN-PARA) |
| FR-002 | 初始化畫面顯示 | 流程控制 | PERFORM SEND-MENU-SCREEN (段落: MAIN-PARA) |
| FR-003 | 接收使用者選項輸入 | 參數驗證 | RECEIVE MAP COADM1A (段落: RECEIVE-MENU-SCREEN) |
| FR-004 | 處理使用者按鍵操作 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA) |
| FR-005 | 處理選項輸入格式轉換 | 處理邏輯 | INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0' (段落: PROCESS-ENTER-KEY) |
| FR-006 | 驗證選項數值有效性 | 參數驗證 | IF WS-OPTION IS NOT NUMERIC (段落: PROCESS-ENTER-KEY) |
| FR-007 | 驗證選項範圍有效性 | 參數驗證 | IF WS-OPTION > CDEMO-ADMIN-OPT-COUNT (段落: PROCESS-ENTER-KEY) |
| FR-008 | 檢查程式是否可用 | 安全控制 | IF CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)(1:5) NOT = 'DUMMY' (段落: PROCESS-ENTER-KEY) |
| FR-009 | 轉向選定的管理程式 | 流程控制 | XCTL PROGRAM(CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)) (段落: PROCESS-ENTER-KEY) |
| FR-010 | 返回登入畫面 | 流程控制 | XCTL PROGRAM(CDEMO-TO-PROGRAM) (段落: RETURN-TO-SIGNON-SCREEN) |
| FR-011 | 動態建立選單選項 | 處理邏輯 | PERFORM BUILD-MENU-OPTIONS (段落: BUILD-MENU-OPTIONS) |
| FR-012 | 填入畫面標題資訊 | 處理邏輯 | PERFORM POPULATE-HEADER-INFO (段落: POPULATE-HEADER-INFO) |
| FR-013 | 取得系統日期時間 | 處理邏輯 | FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO) |
| FR-014 | 處理程式不存在錯誤 | 錯誤處理 | HANDLE CONDITION PGMIDERR (段落: PGMIDERR-ERR-PARA) |
| FR-015 | 顯示錯誤訊息 | 錯誤處理 | MOVE WS-MESSAGE TO ERRMSGO (段落: SEND-MENU-SCREEN) |
| FR-016 | 選單選項字串組合 | 處理邏輯 | STRING CDEMO-ADMIN-OPT-NUM '. ' CDEMO-ADMIN-OPT-NAME INTO WS-ADMIN-OPT-TXT (段落: BUILD-MENU-OPTIONS, 行: 207) |
| FR-017 | 尾端空白處理 | 處理邏輯 | PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI BY -1 UNTIL OPTIONI(WS-IDX:1) NOT = SPACES OR WS-IDX = 1 (段落: PROCESS-ENTER-KEY, 行: 100-103) |
| FR-018 | 日期時間格式轉換 | 處理邏輯 | MOVE WS-CURDATE-MONTH TO WS-CURDATE-MM 等格式轉換 (段落: POPULATE-HEADER-INFO, 行: 175-182) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷程式進入方式** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 區分首次進入與重新進入
   - 首次進入：設定來源程式為 COSGN00C，返回登入畫面
   - 重新進入：從 COMMAREA 取得傳遞資料

2. **初始化畫面狀態** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 畫面初始化控制
   - 設定重新進入旗標：SET CDEMO-PGM-REENTER TO TRUE
   - 清空輸出區域：MOVE LOW-VALUES TO COADM1AO
   - 顯示選單畫面：PERFORM SEND-MENU-SCREEN

3. **接收使用者輸入** (段落: RECEIVE-MENU-SCREEN)
   - 業務邏輯：參數驗證 - 使用者操作接收
   - 執行：EXEC CICS RECEIVE MAP('COADM1A') MAPSET('COADM01')
   - 回應碼檢查：RESP(WS-RESP-CD) RESP2(WS-REAS-CD)

4. **處理按鍵操作** (段落: MAIN-PARA)
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM PROCESS-ENTER-KEY
   - PF3 鍵：返回登入畫面
   - 其他鍵：顯示無效按鍵錯誤訊息

5. **選項輸入處理** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 - 輸入資料標準化
   - 去除尾端空白：PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI
   - 空白轉零：INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'
   - 數值轉換：MOVE WS-OPTION-X TO WS-OPTION

6. **選項有效性驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 選項範圍與格式檢查
   - 數值檢查：IF WS-OPTION IS NOT NUMERIC
   - 範圍檢查：IF WS-OPTION > CDEMO-ADMIN-OPT-COUNT
   - 零值檢查：IF WS-OPTION = ZEROS

7. **程式可用性檢查** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：安全控制 - 程式存在性驗證
   - 檢查：IF CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)(1:5) NOT = 'DUMMY'
   - 可用程式：執行 XCTL 轉向目標程式
   - 不可用程式：顯示「選項未安裝」訊息

8. **選單選項動態建立** (段落: BUILD-MENU-OPTIONS)
   - 業務邏輯：處理邏輯 - 選單內容動態組合
   - 迴圈處理：PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > CDEMO-ADMIN-OPT-COUNT
   - 字串組合：STRING CDEMO-ADMIN-OPT-NUM + '. ' + CDEMO-ADMIN-OPT-NAME
   - 畫面欄位對應：EVALUATE WS-IDX 分派至 OPTN001O 到 OPTN010O

9. **標題資訊填入** (段落: POPULATE-HEADER-INFO)
   - 業務邏輯：處理邏輯 - 畫面標題與時間資訊設定
   - 系統日期時間：FUNCTION CURRENT-DATE TO WS-CURDATE-DATA
   - 日期格式化：WS-CURDATE-MM-DD-YY TO CURDATEO
   - 時間格式化：WS-CURTIME-HH-MM-SS TO CURTIMEO

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **選項格式驗證**：
  - 數值檢查：`IF WS-OPTION IS NOT NUMERIC` → 錯誤訊息 'Please enter a valid option number...'
  - 範圍檢查：`IF WS-OPTION > CDEMO-ADMIN-OPT-COUNT` → 錯誤訊息 'Please enter a valid option number...'
  - 零值檢查：`IF WS-OPTION = ZEROS` → 錯誤訊息 'Please enter a valid option number...'

**核心邏輯** (段落: PROCESS-ENTER-KEY, BUILD-MENU-OPTIONS)：
- **選項處理** (段落: PROCESS-ENTER-KEY)：
  - 尾端空白處理：`PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI BY -1 UNTIL OPTIONI(WS-IDX:1) NOT = SPACES`
  - 空白補零：`INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'`
  - 數值轉換：`MOVE WS-OPTION-X TO WS-OPTION`

- **選單建立** (段落: BUILD-MENU-OPTIONS)：
  - 迴圈控制：`PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > CDEMO-ADMIN-OPT-COUNT`
  - 字串組合：`STRING CDEMO-ADMIN-OPT-NUM(WS-IDX) '. ' CDEMO-ADMIN-OPT-NAME(WS-IDX) INTO WS-ADMIN-OPT-TXT`
  - 畫面對應：`EVALUATE WS-IDX` 分派至對應的輸出欄位

**資料邏輯** (段落: POPULATE-HEADER-INFO)：
- **日期時間處理**：
  - 系統日期取得：`FUNCTION CURRENT-DATE TO WS-CURDATE-DATA`
  - 日期格式轉換：`WS-CURDATE-MONTH TO WS-CURDATE-MM`, `WS-CURDATE-DAY TO WS-CURDATE-DD`
  - 時間格式轉換：`WS-CURTIME-HOURS TO WS-CURTIME-HH`, `WS-CURTIME-MINUTE TO WS-CURTIME-MM`

**控制邏輯** (段落: MAIN-PARA, PROCESS-ENTER-KEY)：
- **成功路徑** (段落: PROCESS-ENTER-KEY)：
  - 程式轉向：`EXEC CICS XCTL PROGRAM(CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)) COMMAREA(CARDDEMO-COMMAREA)`
  - COMMAREA 設定：`MOVE WS-TRANID TO CDEMO-FROM-TRANID`, `MOVE WS-PGMNAME TO CDEMO-FROM-PROGRAM`

- **失敗路徑** (段落: MAIN-PARA, PROCESS-ENTER-KEY)：
  - 錯誤顯示：`PERFORM SEND-MENU-SCREEN`
  - 交易維持：`EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(CARDDEMO-COMMAREA)`

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COADM01C as COADM01C<br/>管理選單
    participant COUSR00C as COUSR00C<br/>使用者清單
    participant COSGN00C as COSGN00C<br/>登入畫面

    User->>COADM01C: 進入管理選單
    
    alt 首次進入 (EIBCALEN = 0)
        COADM01C->>COSGN00C: XCTL 返回登入
        COSGN00C->>User: 顯示登入畫面
    else 正常進入
        COADM01C->>COADM01C: 初始化畫面 (MAIN-PARA)
        COADM01C->>COADM01C: 建立選單選項 (BUILD-MENU-OPTIONS)
        COADM01C->>User: 顯示管理選單
        
        User->>COADM01C: 輸入選項並按 ENTER
        COADM01C->>COADM01C: 接收輸入 (RECEIVE-MENU-SCREEN)
        COADM01C->>COADM01C: 處理選項 (PROCESS-ENTER-KEY)
        
        alt 選項格式錯誤
            COADM01C->>User: 顯示錯誤訊息
        else 選項有效
            alt 程式不存在
                COADM01C->>User: 顯示「選項未安裝」訊息
            else 程式存在
                COADM01C->>COUSR00C: XCTL 轉向管理程式
                COUSR00C->>User: 顯示使用者管理畫面
            end
        end
        
        alt 按 PF3
            COADM01C->>COSGN00C: XCTL 返回登入
            COSGN00C->>User: 顯示登入畫面
        end
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| OPTIONI | PIC X(2) | BMS Map | COADM01.CPY | Y | 使用者選擇的選項編號 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO | PIC X(4) | BMS Map | COADM01.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COADM01.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COADM01.CPY | 主標題顯示 |
| TITLE02O | PIC X(40) | BMS Map | COADM01.CPY | 副標題顯示 |
| CURDATEO | PIC X(8) | BMS Map | COADM01.CPY | 系統日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COADM01.CPY | 系統時間顯示 |
| OPTN001O-OPTN010O | PIC X(40) | BMS Map | COADM01.CPY | 選單選項顯示 |
| OPTIONO | PIC X(2) | BMS Map | COADM01.CPY | 選項回顯 |
| ERRMSGO | PIC X(78) | BMS Map | COADM01.CPY | 錯誤訊息顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COADM01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CA00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-OPTION-X | PIC X(2) | - | 選項字串工作區 |
| WS-OPTION | PIC 9(2) | 0 | 選項數值工作區 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 迴圈索引 |
| WS-ADMIN-OPT-TXT | PIC X(40) | SPACES | 選項文字組合區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| 無 | - | - | 此程式不直接存取檔案 |

**COMMAREA 結構** (來源: COCOM01Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CDEMO-FROM-TRANID | PIC X(4) | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | 來源程式名稱 |
| CDEMO-TO-TRANID | PIC X(4) | 目標交易代碼 |
| CDEMO-TO-PROGRAM | PIC X(8) | 目標程式名稱 |
| CDEMO-USER-ID | PIC X(8) | 使用者帳號 |
| CDEMO-USER-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| CDEMO-PGM-CONTEXT | PIC 9(1) | 程式進入狀態 (0=首次, 1=重新進入) |

**管理選單選項** (來源: COADM02Y.CPY)：
| 選項編號 | 選項名稱 | 程式名稱 | 說明 |
|---------|---------|---------|------|
| 1 | User List (Security) | COUSR00C | 使用者清單管理 |
| 2 | User Add (Security) | COUSR01C | 新增使用者 |
| 3 | User Update (Security) | COUSR02C | 更新使用者 |
| 4 | User Delete (Security) | COUSR03C | 刪除使用者 |
| 5 | Transaction Type List/Update (Db2) | COTRTLIC | 交易類型清單/更新 |
| 6 | Transaction Type Maintenance (Db2) | COTRTUPC | 交易類型維護 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 選項編號必須為數值 | 段落: PROCESS-ENTER-KEY |
| BC-002 | 選項編號範圍 1-6 | 段落: PROCESS-ENTER-KEY |
| BC-003 | 選項編號不可為零 | 段落: PROCESS-ENTER-KEY |
| BC-004 | 最多支援 10 個選單選項顯示 | 段落: BUILD-MENU-OPTIONS |
| BC-005 | COMMAREA 長度必須大於 0 | 段落: MAIN-PARA |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 選項非數值 | Please enter a valid option number... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 選項超出範圍 | Please enter a valid option number... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 選項為零 | Please enter a valid option number... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 程式不存在 | This option is not installed ... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA |
| 程式識別錯誤 | This option is not installed ... | 停留原畫面顯示錯誤訊息 | 段落: PGMIDERR-ERR-PARA |
| COMMAREA 長度為零 | - | 返回登入畫面 | 段落: MAIN-PARA |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COADM01.CPY | BMS Map 定義 (管理選單畫面欄位) |
| Copybook | COADM02Y.CPY | 管理選單選項定義 (選項清單與程式對應) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CSUSR01Y.CPY | 使用者檔案記錄結構 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 程式 | COUSR00C | 使用者清單管理 (XCTL 目標程式) |
| 程式 | COUSR01C | 新增使用者 (XCTL 目標程式) |
| 程式 | COUSR02C | 更新使用者 (XCTL 目標程式) |
| 程式 | COUSR03C | 刪除使用者 (XCTL 目標程式) |
| 程式 | COTRTLIC | 交易類型清單/更新 (XCTL 目標程式) |
| 程式 | COTRTUPC | 交易類型維護 (XCTL 目標程式) |
| 程式 | COSGN00C | 登入畫面 (XCTL 目標程式) |
| BMS Map | COADM1A | 管理選單畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2025-12-24  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COADM01C.cbl (主程式)
- COADM01.CPY (BMS Map)
- COADM02Y.CPY (管理選單選項定義)
- COCOM01Y.CPY (COMMAREA 定義)
- COTTL01Y.CPY (標題資訊定義)
- CSDAT01Y.CPY (日期時間處理)

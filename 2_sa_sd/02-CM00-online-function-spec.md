---
**修正記錄**
- 修正日期：2024-12-24
- 修正項目數：7項
  - 遺漏補充：3項
  - 幻覺刪除：0項
  - 不一致更新：4項
- 驗證報告：/3_verify_sa_sd/02-CM00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能基本資訊
#### 功能編號: F-002
#### 功能名稱: 主選單畫面
#### 對應程式: COMEN01C
#### 交易代碼: CM00

---

##### 1. 背景與目的

**功能存在原因**：
- 根據程式開頭註解：提供一般使用者的主選單功能 (Main Menu for the Regular users)
- 作為使用者登入後的主要導航介面，提供各項功能的入口點

**要解決的問題**：
- 根據使用者權限動態顯示可用的選單選項
- 提供統一的功能導航介面
- 控制使用者對不同功能模組的存取權限
- 維持交易狀態並支援程式間的流程控制

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 判斷是否首次進入 | 流程控制 | IF EIBCALEN = 0 (段落: MAIN-PARA, 行: 78) |
| FR-002 | 初始化畫面並顯示選單 | 流程控制 | PERFORM SEND-MENU-SCREEN (段落: MAIN-PARA, 行: 86) |
| FR-003 | 接收使用者輸入 | 參數驗證 | EXEC CICS RECEIVE MAP('COMEN1A') (段落: RECEIVE-MENU-SCREEN, 行: 244) |
| FR-004 | 處理按鍵操作 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA, 行: 89) |
| FR-005 | 驗證選項輸入格式 | 參數驗證 | IF WS-OPTION IS NOT NUMERIC OR WS-OPTION > CDEMO-MENU-OPT-COUNT OR WS-OPTION = ZEROS (段落: PROCESS-ENTER-KEY, 行: 120-122) |
| FR-006 | 檢查選項範圍有效性 | 參數驗證 | WS-OPTION > CDEMO-MENU-OPT-COUNT (段落: PROCESS-ENTER-KEY, 行: 121) |
| FR-007 | 去除輸入選項的空白字元 | 處理邏輯 | INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0' (段落: PROCESS-ENTER-KEY, 行: 115) |
| FR-008 | 去除輸入選項的尾端空白 | 處理邏輯 | PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI BY -1 UNTIL OPTIONI(WS-IDX:1) NOT = SPACES (段落: PROCESS-ENTER-KEY, 行: 108-112) |
| FR-009 | 檢查使用者權限 | 安全控制 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A' (段落: PROCESS-ENTER-KEY, 行: 128) |
| FR-010 | 檢查程式是否已安裝 | 處理邏輯 | EXEC CICS INQUIRE PROGRAM (段落: PROCESS-ENTER-KEY, 行: 137) |
| FR-011 | 轉向選定的功能程式 | 流程控制 | EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME) (段落: PROCESS-ENTER-KEY, 行: 142) |
| FR-012 | 建立選單選項顯示文字 | 處理邏輯 | STRING CDEMO-MENU-OPT-NUM DELIMITED BY SIZE (段落: BUILD-MENU-OPTIONS, 行: 290) |
| FR-013 | 組裝程式未安裝錯誤訊息 | 處理邏輯 | STRING 'This option ' DELIMITED BY SIZE CDEMO-MENU-OPT-NAME(WS-OPTION) DELIMITED BY '  ' ' is not installed...' (段落: PROCESS-ENTER-KEY, 行: 147-151) |
| FR-014 | 組裝功能即將推出訊息 | 處理邏輯 | STRING 'This option ' DELIMITED BY SIZE CDEMO-MENU-OPT-NAME(WS-OPTION) DELIMITED BY SPACE 'is coming soon ...' (段落: PROCESS-ENTER-KEY, 行: 156-160) |
| FR-015 | 填入畫面標題資訊 | 處理邏輯 | MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA (段落: POPULATE-HEADER-INFO, 行: 254) |
| FR-016 | 處理PF3鍵返回登入畫面 | 流程控制 | MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM (段落: MAIN-PARA, 行: 92) |
| FR-017 | 顯示錯誤訊息 | 錯誤處理 | MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE (段落: MAIN-PARA, 行: 96) |

##### 3. 流程與邏輯

**處理步驟**：

1. **判斷程式進入方式** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 區分首次進入或重新進入
   - 首次進入：設定來源程式為 COSGN00C，返回登入畫面
   - 重新進入：從 COMMAREA 取得傳遞資料

2. **初始化畫面顯示** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 畫面初始化控制
   - 設定重新進入旗標：SET CDEMO-PGM-REENTER TO TRUE
   - 清除輸出區域：MOVE LOW-VALUES TO COMEN1AO
   - 顯示選單畫面：PERFORM SEND-MENU-SCREEN

3. **使用者輸入處理** (段落: MAIN-PARA)
   - 業務邏輯：參數驗證 + 流程控制 - 使用者操作分派
   - 接收畫面輸入：PERFORM RECEIVE-MENU-SCREEN
   - 按鍵判斷：EVALUATE EIBAID
     - DFHENTER：執行選項處理
     - DFHPF3：返回登入畫面
     - OTHER：顯示無效按鍵錯誤

4. **選項輸入驗證** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 + 處理邏輯 - 輸入格式標準化
   - 去除尾端空白：PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI BY -1 UNTIL OPTIONI(WS-IDX:1) NOT = SPACES OR WS-IDX = 1
   - 空白替換為零：INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'
   - 數值轉換：MOVE WS-OPTION-X TO WS-OPTION
   - 格式驗證：IF WS-OPTION IS NOT NUMERIC OR WS-OPTION > CDEMO-MENU-OPT-COUNT OR WS-OPTION = ZEROS

5. **權限控制檢查** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：安全控制 - 功能存取權限驗證
   - 使用者類型檢查：IF CDEMO-USRTYP-USER
   - 選項權限檢查：CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'
   - 拒絕存取：顯示 "No access - Admin Only option..."

6. **程式存在性檢查與轉向** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：處理邏輯 + 流程控制 - 程式可用性驗證與導航
   - 特殊程式檢查：CDEMO-MENU-OPT-PGMNAME(WS-OPTION) = 'COPAUS0C'
   - 程式查詢：EXEC CICS INQUIRE PROGRAM
   - 程式轉向：EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME)
   - 虛擬程式處理：CDEMO-MENU-OPT-PGMNAME(1:5) = 'DUMMY'

7. **畫面資訊建立** (段落: POPULATE-HEADER-INFO, BUILD-MENU-OPTIONS)
   - 業務邏輯：處理邏輯 - 畫面資料組裝
   - 系統日期時間：FUNCTION CURRENT-DATE
   - 標題資訊：CCDA-TITLE01, CCDA-TITLE02
   - 選單選項組裝：STRING CDEMO-MENU-OPT-NUM + '. ' + CDEMO-MENU-OPT-NAME

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **選項格式驗證**：
  - 複合條件檢查：`IF WS-OPTION IS NOT NUMERIC OR WS-OPTION > CDEMO-MENU-OPT-COUNT OR WS-OPTION = ZEROS` → 錯誤訊息 'Please enter a valid option number...'
  - 數值檢查：確保輸入為有效數值
  - 範圍檢查：確保選項在可用範圍內 (1 到 CDEMO-MENU-OPT-COUNT)
  - 零值檢查：拒絕無效的零選項

**核心邏輯** (段落: PROCESS-ENTER-KEY)：
- **權限控制** (段落: PROCESS-ENTER-KEY)：
  - 使用者類型判斷：`IF CDEMO-USRTYP-USER`
  - 選項權限檢查：`CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'`
  - 拒絕存取：`SET ERR-FLG-ON TO TRUE` + 錯誤訊息 'No access - Admin Only option...'

- **程式可用性檢查** (段落: PROCESS-ENTER-KEY)：
  - 特殊程式：`CDEMO-MENU-OPT-PGMNAME(WS-OPTION) = 'COPAUS0C'`
  - 程式查詢：`EXEC CICS INQUIRE PROGRAM(CDEMO-MENU-OPT-PGMNAME)`
  - 回應檢查：`IF EIBRESP = DFHRESP(NORMAL)`
  - 虛擬程式：`CDEMO-MENU-OPT-PGMNAME(1:5) = 'DUMMY'`
  - 程式未安裝訊息組裝：`STRING 'This option ' DELIMITED BY SIZE CDEMO-MENU-OPT-NAME(WS-OPTION) DELIMITED BY '  ' ' is not installed...' DELIMITED BY SIZE INTO WS-MESSAGE`
  - 功能即將推出訊息組裝：`STRING 'This option ' DELIMITED BY SIZE CDEMO-MENU-OPT-NAME(WS-OPTION) DELIMITED BY SPACE 'is coming soon ...' DELIMITED BY SIZE INTO WS-MESSAGE`

**資料邏輯** (段落: BUILD-MENU-OPTIONS)：
- **選單選項建立**：
  - 迴圈處理：`PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > CDEMO-MENU-OPT-COUNT`
  - 文字組合：`STRING CDEMO-MENU-OPT-NUM + '. ' + CDEMO-MENU-OPT-NAME INTO WS-MENU-OPT-TXT`
  - 畫面欄位對應：`EVALUATE WS-IDX` 分派至 OPTN001O 到 OPTN012O

**控制邏輯** (段落: MAIN-PARA, PROCESS-ENTER-KEY)：
- **成功路徑** (段落: PROCESS-ENTER-KEY)：
  - 設定來源資訊：`MOVE WS-TRANID TO CDEMO-FROM-TRANID`
  - 程式轉向：`EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME) COMMAREA(CARDDEMO-COMMAREA)`
  
- **失敗路徑** (段落: MAIN-PARA, PROCESS-ENTER-KEY)：
  - 錯誤旗標：`MOVE 'Y' TO WS-ERR-FLG`
  - 顯示錯誤：`PERFORM SEND-MENU-SCREEN`
  - 維持交易：`RETURN TRANSID(WS-TRANID) COMMAREA(CARDDEMO-COMMAREA)`

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COMEN01C as COMEN01C<br/>主選單程式
    participant COMEN02Y as COMEN02Y<br/>選單選項資料
    participant TargetPGM as 目標程式<br/>(如COACTVWC)

    User->>COMEN01C: 進入主選單 (CM00)
    
    alt 首次進入 (EIBCALEN = 0)
        COMEN01C->>User: 返回登入畫面
    else 重新進入
        COMEN01C->>COMEN01C: 初始化畫面 (MAIN-PARA)
        COMEN01C->>COMEN01C: 建立標題資訊 (POPULATE-HEADER-INFO)
        COMEN01C->>COMEN02Y: 讀取選單選項資料
        COMEN02Y->>COMEN01C: 回傳選單選項清單
        COMEN01C->>COMEN01C: 建立選單顯示 (BUILD-MENU-OPTIONS)
        COMEN01C->>User: 顯示主選單畫面 (SEND-MENU-SCREEN)
        
        User->>COMEN01C: 輸入選項並按ENTER
        COMEN01C->>COMEN01C: 接收輸入 (RECEIVE-MENU-SCREEN)
        COMEN01C->>COMEN01C: 驗證選項格式 (PROCESS-ENTER-KEY)
        
        alt 格式錯誤
            COMEN01C->>User: 顯示格式錯誤訊息
        else 格式正確
            COMEN01C->>COMEN01C: 檢查使用者權限
            
            alt 權限不足
                COMEN01C->>User: 顯示權限不足訊息
            else 權限足夠
                COMEN01C->>COMEN01C: 檢查程式可用性 (INQUIRE PROGRAM)
                
                alt 程式不存在
                    COMEN01C->>User: 顯示程式未安裝訊息
                else 虛擬程式 (DUMMY)
                    COMEN01C->>User: 顯示功能即將推出訊息
                else 程式存在
                    COMEN01C->>TargetPGM: XCTL 轉向目標程式
                    TargetPGM->>User: 顯示目標功能畫面
                end
            end
        end
        
        alt 按PF3鍵
            COMEN01C->>User: 返回登入畫面 (COSGN00C)
        else 其他按鍵
            COMEN01C->>User: 顯示無效按鍵錯誤
        end
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| OPTIONI | PIC X(2) | BMS Map | COMEN01 | Y | 使用者選擇的選單選項編號 |
| EIBAID | - | CICS系統 | DFHAID | - | 使用者按鍵識別碼 |
| EIBCALEN | - | CICS系統 | - | - | COMMAREA 長度 |
| CARDDEMO-COMMAREA | - | 程式間傳遞 | COCOM01Y | - | 程式間共用資料區 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO | PIC X(4) | BMS Map | COMEN01 | 交易代碼顯示 (CM00) |
| PGMNAMEO | PIC X(8) | BMS Map | COMEN01 | 程式名稱顯示 (COMEN01C) |
| TITLE01O | PIC X(40) | BMS Map | COMEN01 | 主標題顯示 |
| TITLE02O | PIC X(40) | BMS Map | COMEN01 | 副標題顯示 |
| CURDATEO | PIC X(8) | BMS Map | COMEN01 | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COMEN01 | 當前時間顯示 |
| OPTN001O-OPTN012O | PIC X(40) | BMS Map | COMEN01 | 選單選項1-12顯示文字 |
| OPTIONO | PIC X(2) | BMS Map | COMEN01 | 使用者輸入的選項回顯 |
| ERRMSGO | PIC X(78) | BMS Map | COMEN01 | 錯誤訊息顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COMEN01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CM00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-OPTION-X | PIC X(2) | - | 選項輸入處理工作區 |
| WS-OPTION | PIC 9(2) | 0 | 選項數值 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 迴圈索引 |
| WS-MENU-OPT-TXT | PIC X(40) | SPACES | 選單選項文字組裝區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| 無實體檔案 | - | - | 本程式不直接存取檔案 |

**選單選項資料結構** (來源: COMEN02Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| CDEMO-MENU-OPT-COUNT | PIC 9(2) | 選單選項總數 (值: 11) |
| CDEMO-MENU-OPT-NUM | PIC 9(2) | 選項編號 |
| CDEMO-MENU-OPT-NAME | PIC X(35) | 選項名稱 |
| CDEMO-MENU-OPT-PGMNAME | PIC X(8) | 對應程式名稱 |
| CDEMO-MENU-OPT-USRTYPE | PIC X(1) | 使用者類型限制 (U=一般使用者, A=管理員) |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 選項輸入複合驗證 (數值、範圍、非零) | 段落: PROCESS-ENTER-KEY, 行: 120-122 |
| BC-002 | 選項編號範圍由CDEMO-MENU-OPT-COUNT決定 | 段落: PROCESS-ENTER-KEY, 行: 121 |
| BC-003 | 選項編號不可為零 | 段落: PROCESS-ENTER-KEY, 行: 122 |
| BC-004 | 選單選項最多支援12個顯示欄位 | 段落: BUILD-MENU-OPTIONS, 行: 312 |
| BC-005 | 使用者類型限定值 (U/A) | 段落: PROCESS-ENTER-KEY, 行: 128 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 選項格式錯誤 | Please enter a valid option number... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 權限不足 | No access - Admin Only option... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 程式未安裝 | This option [選項名稱] is not installed... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 功能未實作 | This option [選項名稱] is coming soon... | 停留原畫面顯示訊息 | 段落: PROCESS-ENTER-KEY |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA |
| 畫面接收失敗 | 系統錯誤 | 程式異常終止 | 段落: RECEIVE-MENU-SCREEN |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COMEN01 | BMS Map 定義 (主選單畫面欄位) |
| Copybook | COCOM01Y | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | COMEN02Y | 選單選項資料定義 (選項清單與程式對應) |
| Copybook | COTTL01Y | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CSUSR01Y | 使用者資料定義 (使用者類型判斷) |
| Copybook | DFHAID | CICS AID 鍵定義 (ENTER, PF3 等常數) |
| Copybook | DFHBMSCA | BMS 屬性定義 (顏色、保護屬性等常數) |
| 程式 | COSGN00C | 登入程式 (PF3 返回目標, XCTL 目標程式) |
| 程式 | COACTVWC | 帳戶檢視程式 (選項1, XCTL 目標程式) |
| 程式 | COACTUPC | 帳戶更新程式 (選項2, XCTL 目標程式) |
| 程式 | COCRDLIC | 信用卡清單程式 (選項3, XCTL 目標程式) |
| 程式 | COCRDSLC | 信用卡檢視程式 (選項4, XCTL 目標程式) |
| 程式 | COCRDUPC | 信用卡更新程式 (選項5, XCTL 目標程式) |
| 程式 | COTRN00C | 交易清單程式 (選項6, XCTL 目標程式) |
| 程式 | COTRN01C | 交易檢視程式 (選項7, XCTL 目標程式) |
| 程式 | COTRN02C | 交易新增程式 (選項8, XCTL 目標程式) |
| 程式 | CORPT00C | 交易報表程式 (選項9, XCTL 目標程式) |
| 程式 | COBIL00C | 帳單付款程式 (選項10, XCTL 目標程式) |
| 程式 | COPAUS0C | 待授權檢視程式 (選項11, XCTL 目標程式) |
| BMS Map | COMEN1A | 主選單畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COMEN01C.cbl (主程式)
- COMEN01.CPY (BMS Map)
- COMEN02Y.CPY (選單選項資料)
- COCOM01Y.CPY (COMMAREA 定義)

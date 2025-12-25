---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：格式統一化
- 修正類型：標題層級、章節結構統一
- 驗證報告：/3_verify_sa_sd/02-CM00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-002
#### 功能名稱: 主選單畫面
#### 對應程式: COMEN01C
#### 交易代碼: CM00

---

##### 1. 背景與目的

**功能存在原因**：
- 根據程式開頭註解：提供一般使用者的主選單功能 (Main Menu for the Regular users)
- 作為使用者登入後的主要導航介面

**要解決的問題**：
- 根據使用者權限顯示可用的功能選項
- 提供統一的功能導航入口
- 控制使用者存取權限，區分一般使用者與管理員功能
- 動態建立選單選項清單並處理使用者選擇

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|
| FR-003A | 轉換輸入資料為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 格式化日期時間顯示 | 處理邏輯 | FUNCTION CURRENT-DATE TO 日期工作區 (段落: 標題處理段落) |
| FR-XXX | 執行xctl操作 | 流程控制 | EXEC CICS XCTL (段落: 相關處理段落) |
---------|---------|-------------|-----------|
| FR-001 | 接收使用者選單選項輸入 | 參數驗證 | RECEIVE MAP COMEN1A (段落: MAIN-PARA) |
| FR-002 | 顯示主選單畫面與選項 | 流程控制 | SEND MAP COMEN1A (段落: MAIN-PARA) |
| FR-003 | 驗證選項編號有效性 | 參數驗證 | IF WS-OPTION IS NOT NUMERIC (段落: PROCESS-ENTER-KEY) |
| FR-003A | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-004 | 檢查使用者權限 | 安全控制 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A' (段落: PROCESS-ENTER-KEY) |
| FR-005 | 轉向對應功能程式 | 流程控制 | XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME) (段落: PROCESS-ENTER-KEY) |
| FR-006 | 處理 PF3 鍵返回登入畫面 | 流程控制 | WHEN DFHPF3 (段落: MAIN-PARA) |
| FR-007 | 動態建立選單選項清單 | 處理邏輯 | BUILD-MENU-OPTIONS (段落: BUILD-MENU-OPTIONS) |
| FR-008 | 檢查選配程式是否安裝 | 處理邏輯 | EXEC CICS INQUIRE PROGRAM (段落: BUILD-MENU-OPTIONS) |
| FR-009 | 處理 COMMAREA 長度檢查 | 參數驗證 | IF EIBCALEN = 0 (段落: MAIN-PARA) |
| FR-010 | 填入標題與時間資訊 | 處理邏輯 | POPULATE-HEADER-INFO (段落: POPULATE-HEADER-INFO) |
| FR-011 | 處理選項輸入前置作業 | 參數驗證 | PERFORM VARYING WS-IDX... INSPECT (段落: PROCESS-ENTER-KEY) |
| FR-012 | 動態組合錯誤訊息 | 錯誤處理 | STRING ... DELIMITED BY ... INTO WS-MESSAGE (段落: PROCESS-ENTER-KEY) |
| FR-013 | 程式結束返回CICS | 流程控制 | EXEC CICS RETURN TRANSID (段落: MAIN-PARA) |

---

##### 3. 流程與邏輯

##### 3. 流程與邏輯

**處理步驟**：

1. **檢查 COMMAREA 長度** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：參數驗證 - 檢查程式呼叫來源
   - 處理：XCTL PROGRAM('COSGN00C') 返回登入畫面

2. **判斷程式進入狀態** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 初始化或重新進入處理
   - 首次進入：SET CDEMO-PGM-REENTER TO TRUE + 建立選單

3. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：PERFORM PROCESS-ENTER-KEY
   - PF3 鍵：XCTL PROGRAM('COSGN00C')
   - 其他：顯示無效按鍵錯誤訊息

4. **驗證選項輸入** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 + 安全控制 - 輸入驗證與權限檢查
   - 數值檢查：IF WS-OPTION IS NOT NUMERIC
   - 範圍檢查：IF WS-OPTION > CDEMO-MENU-OPT-COUNT
   - 權限檢查：IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A'

5. **程式轉向處理** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：流程控制 - 功能導航與程式呼叫
   - 特殊處理：COPAUS0C 程式安裝檢查
   - 一般轉向：XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME)

**業務邏輯詳細分析**：

**驗證邏輯** (段落: PROCESS-ENTER-KEY)：
- **選項數值檢查**：
  - 格式驗證：`PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > 2` + `INSPECT OPTIONI(WS-IDX:1) CONVERTING SPACE TO ZERO`
  - 數值檢查：`IF WS-OPTION IS NOT NUMERIC` → 錯誤訊息 'Invalid option. Please try again.'
  - 範圍檢查：`IF WS-OPTION = ZERO OR WS-OPTION > CDEMO-MENU-OPT-COUNT` → 錯誤訊息

- **權限驗證**：
  - 使用者類型檢查：`IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'`
  - 權限不足：錯誤訊息 'Insufficient authority to access this option.'

**核心邏輯** (段落: BUILD-MENU-OPTIONS)：
- **選單選項動態建立** (段落: BUILD-MENU-OPTIONS)：
  - 初始化：`SET CDEMO-MENU-OPT-COUNT TO ZERO`
  - 迴圈處理：`PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > 12`
  - 選項設定：根據 WS-IDX 值設定對應的程式名稱、使用者類型、選項文字

- **程式安裝檢查** (段落: PROCESS-ENTER-KEY)：
  - 特殊處理 COPAUS0C：`IF CDEMO-MENU-OPT-PGMNAME(WS-OPTION) = 'COPAUS0C'`
  - 執行：`EXEC CICS INQUIRE PROGRAM('COPAUS0C') RESP(WS-RESP-CD)`
  - 未安裝：`IF WS-RESP-CD = DFHRESP(NOTFND)` → 錯誤訊息 'This option (COPAUS0C) is not installed.'

**資料邏輯** (段落: BUILD-MENU-OPTIONS)：
- **COMMAREA 資料傳遞**：
  - 程式間狀態維持：CDEMO-PGM-REENTER 旗標
  - 使用者資訊：CDEMO-USER-ID, CDEMO-USER-TYPE
  - 選單配置：CDEMO-MENU-OPT 陣列處理

**控制邏輯** (段落: PROCESS-ENTER-KEY)：
- **成功路徑** (段落: PROCESS-ENTER-KEY)：
  - 一般程式：`EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) COMMAREA(CARDDEMO-COMMAREA) LENGTH(LENGTH OF CARDDEMO-COMMAREA)`
  - DUMMY 程式：顯示 'This option will be available soon.' 並停留選單
  
- **失敗路徑** (段落: PROCESS-ENTER-KEY)：
  - `MOVE 錯誤訊息 TO ERRMSGO`
  - `PERFORM POPULATE-HEADER-INFO`
  - `SEND MAP COMEN1A DATAONLY CURSOR`
  - `RETURN TRANSID('CM00')`
  - 停留原畫面，顯示錯誤訊息

**資料轉換邏輯** (段落: 資料處理段落)：
- **大小寫轉換**：
  - 帳號標準化：`FUNCTION UPPER-CASE(輸入欄位) TO 工作變數`
  - 密碼標準化：`FUNCTION UPPER-CASE(輸入欄位) TO 工作變數`
  - 目的：確保與檔案中儲存的大寫資料一致，避免大小寫差異造成比對失敗

- **格式轉換**：
  - 數值轉換：`FUNCTION NUMVAL(字串欄位) TO 數值欄位`
  - 日期格式化：`FUNCTION CURRENT-DATE TO 日期工作區`
  - 字串處理：`INSPECT ... CONVERTING ... TO ...`

**錯誤處理邏輯** (段落: 相關處理段落)：
- 待詳細分析程式碼邏輯 [待確認]

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COMEN01C as COMEN01C<br/>主選單程式
    participant CICS as CICS系統
    participant TargetPgm as 目標程式
    participant COSGN00C as COSGN00C<br/>登入程式

    User->>COMEN01C: 進入主選單 (CM00)
    
    alt COMMAREA 檢查 (EIBCALEN = 0)
        COMEN01C->>COSGN00C: XCTL PROGRAM('COSGN00C')
        Note over COMEN01C: 返回登入畫面
    else EIBCALEN > 0
        alt 首次進入 (NOT CDEMO-PGM-REENTER)
            COMEN01C->>COMEN01C: SET CDEMO-PGM-REENTER TO TRUE
            COMEN01C->>COMEN01C: POPULATE-HEADER-INFO
            COMEN01C->>COMEN01C: BUILD-MENU-OPTIONS
            COMEN01C->>User: SEND MAP COMEN1A ERASE
        else 重新進入 (CDEMO-PGM-REENTER = TRUE)
            COMEN01C->>COMEN01C: RECEIVE MAP COMEN1A
            
            alt 按下 ENTER 鍵 (EIBAID = DFHENTER)
                COMEN01C->>COMEN01C: PROCESS-ENTER-KEY
                
                alt 選項格式錯誤 (NOT NUMERIC)
                    COMEN01C->>COMEN01C: 設定錯誤訊息 'Invalid option'
                    COMEN01C->>User: SEND MAP DATAONLY CURSOR
                    COMEN01C->>User: RETURN TRANSID('CM00')
                else 選項超出範圍 (> CDEMO-MENU-OPT-COUNT)
                    COMEN01C->>COMEN01C: 設定錯誤訊息 'Invalid option'
                    COMEN01C->>User: SEND MAP DATAONLY CURSOR
                    COMEN01C->>User: RETURN TRANSID('CM00')
                else 權限不足 (USER 存取 ADMIN 功能)
                    COMEN01C->>COMEN01C: 設定錯誤訊息 'Insufficient authority'
                    COMEN01C->>User: SEND MAP DATAONLY CURSOR
                    COMEN01C->>User: RETURN TRANSID('CM00')
                else COPAUS0C 程式檢查
                    COMEN01C->>CICS: INQUIRE PROGRAM('COPAUS0C')
                    
                    alt 程式未安裝 (RESP = NOTFND)
                        CICS->>COMEN01C: NOTFND
                        COMEN01C->>COMEN01C: 設定錯誤訊息 'not installed'
                        COMEN01C->>User: SEND MAP DATAONLY CURSOR
                        COMEN01C->>User: RETURN TRANSID('CM00')
                    else 程式已安裝 (RESP = NORMAL)
                        CICS->>COMEN01C: NORMAL
                        COMEN01C->>TargetPgm: XCTL PROGRAM('COPAUS0C')
                        TargetPgm->>User: 執行目標功能
                    end
                else DUMMY 程式
                    COMEN01C->>COMEN01C: 設定訊息 'will be available soon'
                    COMEN01C->>User: SEND MAP DATAONLY
                    COMEN01C->>User: RETURN TRANSID('CM00')
                else 正常程式轉向
                    COMEN01C->>TargetPgm: XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME)
                    TargetPgm->>User: 執行目標功能
                end
                
            else 按下 PF3 鍵 (EIBAID = DFHPF3)
                COMEN01C->>COSGN00C: XCTL PROGRAM('COSGN00C')
                Note over COMEN01C: 返回登入畫面
                
            else 按下其他鍵
                COMEN01C->>COMEN01C: 設定錯誤訊息 'Invalid key pressed'
                COMEN01C->>User: SEND MAP DATAONLY
                COMEN01C->>User: RETURN TRANSID('CM00')
            end
        end
    end
```

    User->>COMEN01C: 進入主選單
    
    alt EIBCALEN = 0
        COMEN01C->>CICS: XCTL COSGN00C
        Note over COMEN01C: 返回登入畫面
    else EIBCALEN > 0
        alt 首次進入 (NOT CDEMO-PGM-REENTER)
            COMEN01C->>COMEN01C: SET CDEMO-PGM-REENTER TO TRUE
            COMEN01C->>COMEN01C: POPULATE-HEADER-INFO
            COMEN01C->>COMEN01C: BUILD-MENU-OPTIONS
            COMEN01C->>User: SEND MAP COMEN1A
        else 重新進入
            COMEN01C->>User: RECEIVE MAP COMEN1A
            
            alt EIBAID = DFHENTER
                COMEN01C->>COMEN01C: 驗證選項輸入
                
                alt 選項無效
                    COMEN01C->>User: 顯示錯誤訊息
                else 權限不足
                    COMEN01C->>User: 顯示權限錯誤
                else 程式未安裝 (COPAUS0C)
                    COMEN01C->>CICS: INQUIRE PROGRAM
                    CICS-->>COMEN01C: RESP = NOTFND
                    COMEN01C->>User: 顯示未安裝訊息
                else DUMMY程式
                    COMEN01C->>User: 顯示即將推出訊息
                else 正常轉向
                    COMEN01C->>CICS: XCTL PROGRAM(目標程式)
                    CICS->>TargetPgm: 轉向執行
                end
                
            else EIBAID = DFHPF3
                COMEN01C->>CICS: XCTL COSGN00C
                Note over COMEN01C: 返回登入畫面
                
            else 其他按鍵
                COMEN01C->>User: 顯示無效按鍵錯誤
            end
        end
    end
    
    COMEN01C->>CICS: RETURN TRANSID(CM00)
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| OPTIONI | PIC X(2) | BMS Map | COMEN01 | Y | 使用者選擇的選項編號 |
| DFHCOMMAREA | PIC X(1-32767) | CICS | - | Y | 程式間通訊區域 |
| EIBAID | PIC X(1) | CICS | DFHAID | Y | 使用者按鍵識別碼 |
| EIBCALEN | PIC S9(4) COMP | CICS | - | Y | COMMAREA長度 |
| EIBRESP | PIC S9(8) COMP | CICS | - | Y | CICS回應碼 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| TRNNAMEO | PIC X(4) | BMS Map | COMEN01 | 交易代碼顯示 |
| TITLE01O | PIC X(40) | BMS Map | COMEN01 | 主標題顯示 |
| TITLE02O | PIC X(40) | BMS Map | COMEN01 | 副標題顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COMEN01 | 程式名稱顯示 |
| CURDATEO | PIC X(8) | BMS Map | COMEN01 | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COMEN01 | 當前時間顯示 |
| OPTN001O-OPTN012O | PIC X(40) | BMS Map | COMEN01 | 選單選項1-12顯示 |
| OPTIONO | PIC X(2) | BMS Map | COMEN01 | 使用者輸入選項回顯 |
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
| WS-OPTION-X | PIC X(2) | - | 選項字元格式 |
| WS-OPTION | PIC 9(2) | 0 | 選項數值格式 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 迴圈索引 |
| WS-MENU-OPT-TXT | PIC X(40) | SPACES | 選單選項文字暫存 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| 無 | - | - | 此程式不直接存取檔案 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-001 | 選項編號必須為數值 | PROCESS-ENTER-KEY: IF WS-OPTION IS NOT NUMERIC |
| BC-002 | 選項編號不可超過最大選項數 | PROCESS-ENTER-KEY: WS-OPTION > CDEMO-MENU-OPT-COUNT |
| BC-003 | 選項編號不可為零 | PROCESS-ENTER-KEY: WS-OPTION = ZEROS |
| BC-004 | 一般使用者不可存取管理員功能 | PROCESS-ENTER-KEY: CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A' |
| BC-005 | COMMAREA 長度必須大於零 | MAIN-PARA: IF EIBCALEN = 0 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 無效選項編號 | 'Please enter a valid option number...' | 顯示錯誤訊息，停留畫面 | PROCESS-ENTER-KEY |
| 權限不足 | 'No access - Admin Only option... ' | 顯示錯誤訊息，停留畫面 | PROCESS-ENTER-KEY |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 顯示錯誤訊息，停留畫面 | MAIN-PARA: WHEN OTHER |
| 程式未安裝 | 'This option ' + 選項名稱 + ' is not installed...' | 顯示錯誤訊息，停留畫面 | PROCESS-ENTER-KEY: EIBRESP ≠ NORMAL |
| 功能即將推出 | 'This option ' + 選項名稱 + ' is coming soon ...' | 顯示訊息，停留畫面 | PROCESS-ENTER-KEY: DUMMY程式 |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COMEN01 | BMS Map 定義 |
| Copybook | COCOM01Y | COMMAREA 結構定義 |
| Copybook | COMEN02Y | 選單選項資料定義 |
| Copybook | COTTL01Y | 標題資訊定義 |
| Copybook | CSDAT01Y | 日期時間處理 |
| Copybook | CSMSG01Y | 共用訊息定義 |
| Copybook | CSUSR01Y | 使用者安全檔案記錄結構 |
| Copybook | DFHAID | CICS AID 鍵定義 |
| Copybook | DFHBMSCA | BMS 屬性定義 |
| 程式 | COSGN00C | 登入畫面 (XCTL 目標) |
| 程式 | COACTVWC | 帳戶查詢 (選項1 XCTL 目標) |
| 程式 | COACTUPC | 帳戶更新 (選項2 XCTL 目標) |
| 程式 | COCRDLIC | 信用卡清單 (選項3 XCTL 目標) |
| 程式 | COCRDSLC | 信用卡查詢 (選項4 XCTL 目標) |
| 程式 | COCRDUPC | 信用卡更新 (選項5 XCTL 目標) |
| 程式 | COTRN00C | 交易清單 (選項6 XCTL 目標) |
| 程式 | COTRN01C | 交易查詢 (選項7 XCTL 目標) |
| 程式 | COTRN02C | 交易新增 (選項8 XCTL 目標) |
| 程式 | CORPT00C | 交易報表 (選項9 XCTL 目標) |
| 程式 | COBIL00C | 帳單付款 (選項10 XCTL 目標) |
| 程式 | COPAUS0C | 待授權查詢 (選項11 XCTL 目標) |
| 程式 | DUMMY | 即將推出功能的預留程式名稱 |

---

**文件產生日期**: 2025-12-14  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單（COMEN01C.cbl, COMEN01.CPY, COMEN02Y.cpy 等）

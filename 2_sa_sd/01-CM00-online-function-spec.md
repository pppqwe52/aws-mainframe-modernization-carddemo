---
**修正記錄**
- 修正日期：2025-12-11
- 修正項目數：1項
  - 遺漏補充：0項
  - 幻覺刪除：0項
  - 不一致更新：1項
- 驗證報告：/3_verify_sa_sd/01-CM00-verification-report.md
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

**要解決的問題**：
- 根據使用者權限顯示可用的功能選項
- 提供統一的功能導航入口
- 控制使用者存取權限，區分一般使用者與管理員功能

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接收使用者選單選項輸入 | RECEIVE MAP COMEN1A |
| FR-002 | 顯示主選單畫面與選項 | SEND MAP COMEN1A |
| FR-003 | 驗證選項編號有效性 | IF WS-OPTION IS NOT NUMERIC OR WS-OPTION > CDEMO-MENU-OPT-COUNT |
| FR-004 | 檢查使用者權限 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A' |
| FR-005 | 轉向對應功能程式 | XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) |
| FR-006 | 處理 PF3 鍵返回登入畫面 | WHEN DFHPF3 |
| FR-007 | 動態建立選單選項清單 | BUILD-MENU-OPTIONS |
| FR-008 | 檢查選配程式是否安裝 | EXEC CICS INQUIRE PROGRAM |

---

##### 3. 流程與邏輯

**處理步驟**：
1. 檢查 COMMAREA 長度：
   - EIBCALEN = 0 → 返回登入畫面
   - EIBCALEN > 0 → 繼續處理
2. 判斷程式進入狀態：
   - 首次進入 → 顯示選單畫面
   - 重新進入 → 接收使用者輸入
3. 處理使用者按鍵：
   - ENTER 鍵 → 處理選項選擇
   - PF3 鍵 → 返回登入畫面
   - 其他鍵 → 顯示錯誤訊息
4. 驗證選項輸入：
   - 檢查數值有效性
   - 檢查選項範圍 (1-11)
   - 檢查使用者權限
5. 執行選項功能：
   - 檢查程式是否安裝 (針對 COPAUS0C)
   - 轉向對應程式或顯示訊息

**循序圖**：
```mermaid
sequenceDiagram
    participant U as 使用者
    participant P as COMEN01C
    participant M as 選單選項資料
    participant T as 目標程式

    U->>P: 進入主選單 (CM00)
    P->>P: 檢查 COMMAREA
    alt 首次進入
        P->>M: 讀取選單選項
        P->>P: 建立選單畫面
        P-->>U: 顯示主選單
    else 重新進入
        P->>P: 接收使用者輸入
        alt ENTER 鍵
            P->>P: 驗證選項編號
            P->>P: 檢查使用者權限
            alt 權限檢查通過
                P->>P: 檢查程式是否安裝
                alt 程式已安裝
                    P->>T: XCTL 轉向目標程式
                    T-->>U: 顯示目標功能
                else 程式未安裝
                    P-->>U: 顯示「功能未安裝」訊息
                end
            else 權限不足
                P-->>U: 顯示「僅限管理員」訊息
            end
        else PF3 鍵
            P->>P: 返回登入畫面
        else 其他按鍵
            P-->>U: 顯示「無效按鍵」訊息
        end
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| OPTIONI | PIC X(2) | 畫面 COMEN1A | COMEN01.CPY | Y | 使用者選擇的選項編號 |
| CARDDEMO-COMMAREA | 結構 | COMMAREA | COCOM01Y.CPY | Y | 程式間通訊區域 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| OPTN001O-OPTN012O | PIC X(40) | 畫面 COMEN1A | COMEN01.CPY | 選單選項顯示 |
| OPTIONO | PIC X(2) | 畫面 COMEN1A | COMEN01.CPY | 回顯選項編號 |
| ERRMSGO | PIC X(78) | 畫面 COMEN1A | COMEN01.CPY | 錯誤訊息 |
| TITLE01O, TITLE02O | PIC X(40) | 畫面 COMEN1A | COMEN01.CPY | 畫面標題 |
| CURDATEO | PIC X(8) | 畫面 COMEN1A | COMEN01.CPY | 目前日期 |
| CURTIMEO | PIC X(8) | 畫面 COMEN1A | COMEN01.CPY | 目前時間 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 選項編號必須為數值 | IF WS-OPTION IS NOT NUMERIC |
| BC-002 | 選項編號範圍 1-11 | IF WS-OPTION > CDEMO-MENU-OPT-COUNT OR WS-OPTION = ZEROS |
| BC-003 | 一般使用者不可存取管理員功能 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A' |
| BC-004 | 選單選項最多 11 個 | CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 無效選項編號 | Please enter a valid option number... | 顯示訊息，停留選單畫面 | WS-MESSAGE |
| 權限不足 | No access - Admin Only option... | 顯示訊息，停留選單畫面 | WS-MESSAGE |
| 無效按鍵 | Invalid Key | 顯示訊息，停留選單畫面 | CCDA-MSG-INVALID-KEY |
| 程式未安裝 | This option [功能名稱] is not installed... | 顯示訊息，停留選單畫面 | STRING INTO WS-MESSAGE |
| 功能開發中 | This option [功能名稱] is coming soon ... | 顯示訊息，停留選單畫面 | DUMMY 程式名稱判斷 |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COMEN01.CPY | BMS Map 定義 |
| Copybook | COMEN02Y.CPY | 選單選項資料結構 |
| Copybook | COCOM01Y.CPY | COMMAREA 結構 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 |
| Copybook | COTTL01Y.CPY | 畫面標題定義 |
| Copybook | CSMSG01Y.CPY | 訊息定義 |
| Copybook | CSUSR01Y.CPY | 使用者資料結構 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 |
| BMS Map | COMEN1A | 主選單畫面 |
| 程式 | COSGN00C | 登入程式 (XCTL 目標) |
| 程式 | COACTVWC | 帳戶查詢 (XCTL 目標) |
| 程式 | COACTUPC | 帳戶更新 (XCTL 目標) |
| 程式 | COCRDLIC | 信用卡清單 (XCTL 目標) |
| 程式 | COCRDSLC | 信用卡查詢 (XCTL 目標) |
| 程式 | COCRDUPC | 信用卡更新 (XCTL 目標) |
| 程式 | COTRN00C | 交易清單 (XCTL 目標) |
| 程式 | COTRN01C | 交易查詢 (XCTL 目標) |
| 程式 | COTRN02C | 交易新增 (XCTL 目標) |
| 程式 | CORPT00C | 交易報表 (XCTL 目標) |
| 程式 | COBIL00C | 帳單付款 (XCTL 目標) |
| 程式 | COPAUS0C | 待授權交易查詢 (XCTL 目標，選配) |

---

##### 7. 選單選項配置

根據 COMEN02Y.CPY 定義的選單選項：

| 選項編號 | 功能名稱 | 對應程式 | 使用者類型 | 說明 |
|---------|---------|---------|-----------|------|
| 1 | Account View | COACTVWC | U | 帳戶查詢 |
| 2 | Account Update | COACTUPC | U | 帳戶更新 |
| 3 | Credit Card List | COCRDLIC | U | 信用卡清單 |
| 4 | Credit Card View | COCRDSLC | U | 信用卡查詢 |
| 5 | Credit Card Update | COCRDUPC | U | 信用卡更新 |
| 6 | Transaction List | COTRN00C | U | 交易清單 |
| 7 | Transaction View | COTRN01C | U | 交易查詢 |
| 8 | Transaction Add | COTRN02C | U | 交易新增 |
| 9 | Transaction Reports | CORPT00C | U | 交易報表 |
| 10 | Bill Payment | COBIL00C | U | 帳單付款 |
| 11 | Pending Authorization View | COPAUS0C | U | 待授權交易查詢 (選配功能) |

**說明**：
- 所有選項均標示為 'U' (一般使用者)，表示此選單專為一般使用者設計
- 選項 11 (COPAUS0C) 為選配功能，程式會檢查是否已安裝
- 程式名稱以 'DUMMY' 開頭的選項會顯示「功能開發中」訊息

---

**文件產生日期**: 2025-12-11  
**最後更新日期**: 2025-12-11  
**分析基準**: CardDemo v1.0.0  
**資料來源**: COMEN01C.cbl, COMEN02Y.cpy, COMEN01.cpy, COCOM01Y.cpy

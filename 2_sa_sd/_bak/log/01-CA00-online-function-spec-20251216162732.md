---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：2項
  - 遺漏補充：0項
  - 幻覺刪除：0項
  - 不一致更新：2項
- 驗證報告：/3_verify_sa_sd/01-CA00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-CA00
#### 功能名稱: 管理者選單
#### 對應程式: COADM01C
#### 交易代碼: CA00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供管理者專用的功能選單介面
- 整合管理者相關的系統管理功能
- 作為管理者功能的統一入口點

**要解決的問題**：
- 提供管理者功能選單導航
- 整合使用者管理與交易類型管理功能
- 確保管理者權限控制和功能存取

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 顯示管理者功能選單畫面 | SEND MAP COADM01 |
| FR-002 | 接受使用者選單選擇輸入 | RECEIVE MAP COADM01 |
| FR-003 | 透過選項1提供使用者管理功能入口 | XCTL 轉向邏輯 |
| FR-004 | 透過選項2提供交易類型管理功能入口 | XCTL 轉向邏輯 |
| FR-005 | 處理功能選項導向 | XCTL 轉向邏輯 |
| FR-006 | 處理返回上層選單功能 | PF3 按鍵處理 |
| FR-007 | 處理程式錯誤異常狀況 | HANDLE CONDITION PGMIDERR |

##### 3. 流程與邏輯

**處理步驟**：
1. 設定錯誤處理條件（HANDLE CONDITION PGMIDERR）
2. 判斷是否首次進入（EIBCALEN = 0）
3. 初始化畫面並顯示管理者選單
4. 接收使用者輸入
5. 處理使用者按鍵（ENTER/PF3/其他）
6. 根據選擇項目轉向對應功能
7. 錯誤處理與訊息顯示

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COADM01C as COADM01C程式
    participant Map as COADM01畫面
    participant Target as 目標程式

    User->>COADM01C: 進入CA00交易
    
    COADM01C->>COADM01C: 設定HANDLE CONDITION PGMIDERR
    
    alt 首次進入 (EIBCALEN = 0)
        COADM01C->>Map: 初始化並顯示選單
        Map-->>User: 顯示管理者選單畫面
    end
    
    User->>COADM01C: 輸入選擇並按ENTER
    COADM01C->>Map: 接收使用者輸入
    
    alt 按下PF3
        COADM01C->>User: 返回上層選單
    else 選擇有效選項
        COADM01C->>COADM01C: 驗證輸入（數值、範圍、非零）
        alt 驗證通過
            COADM01C->>Target: XCTL轉向目標程式
        else 驗證失敗
            COADM01C->>Map: 顯示錯誤訊息
            Map-->>User: 重新顯示選單
        end
    else 無效選擇
        COADM01C->>Map: 顯示錯誤訊息
        Map-->>User: 重新顯示選單
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| OPTIONI | PIC X(2) | BMS Map | COADM01 | Y | 選單選擇項目 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COADM01 | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COADM01 | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COADM01 | 程式名稱顯示 |
| OPTN001O | PIC X(40) | BMS Map | COADM01 | 選單選項1文字 |
| OPTN002O | PIC X(40) | BMS Map | COADM01 | 選單選項2文字 |
| OPTN003O | PIC X(40) | BMS Map | COADM01 | 選單選項3文字 |
| OPTN004O | PIC X(40) | BMS Map | COADM01 | 選單選項4文字 |
| OPTN005O | PIC X(40) | BMS Map | COADM01 | 選單選項5文字 |
| OPTN006O | PIC X(40) | BMS Map | COADM01 | 選單選項6文字 |
| OPTN007O | PIC X(40) | BMS Map | COADM01 | 選單選項7文字 |
| OPTN008O | PIC X(40) | BMS Map | COADM01 | 選單選項8文字 |
| OPTN009O | PIC X(40) | BMS Map | COADM01 | 選單選項9文字 |
| OPTN010O | PIC X(40) | BMS Map | COADM01 | 選單選項10文字 |
| OPTN011O | PIC X(40) | BMS Map | COADM01 | 選單選項11文字 |
| OPTN012O | PIC X(40) | BMS Map | COADM01 | 選單選項12文字 |
| TITLE01O | PIC X(40) | BMS Map | COADM01 | 畫面標題1 |
| TITLE02O | PIC X(40) | BMS Map | COADM01 | 畫面標題2 |
| CURDATEO | PIC X(8) | BMS Map | COADM01 | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COADM01 | 當前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COADM01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CA00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-OPTION-X | PIC X(2) | SPACES | 選項輸入暫存 |
| WS-OPTION | PIC 9(2) | ZEROS | 選項數值轉換 |
| WS-IDX | PIC S9(4) COMP | ZEROS | 迴圈索引 |
| WS-ADMIN-OPT-TXT | PIC X(40) | SPACES | 管理選項文字 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-001 | 選擇項目必須為數值 | Line 118 |
| BC-002 | 選擇項目必須在有效範圍內 | Line 118 |
| BC-003 | 選擇項目不可為零 | Line 118 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 非數值輸入 | 'Please enter a valid option number...' | 顯示錯誤訊息並重新顯示選單 | Line 120-121 |
| 超出範圍 | 'Please enter a valid option number...' | 顯示錯誤訊息並重新顯示選單 | Line 120-121 |
| 程式錯誤 | 'This option is not installed ...' | 異常處理並返回 | Line 275-280 |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COADM01 | BMS Map 定義 |
| Copybook | COADM02Y | 管理功能共用資料結構 |
| Copybook | COCOM01Y | COMMAREA 結構定義 |
| Copybook | COTTL01Y | 標題資訊定義 |
| Copybook | CSDAT01Y | 日期時間處理 |
| Copybook | CSMSG01Y | 共用訊息定義 |
| Copybook | CSUSR01Y | 使用者資訊定義 |
| Copybook | DFHAID | CICS AID 鍵定義 |
| Copybook | DFHBMSCA | BMS 屬性定義 |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單 (CA00 | COADM01C | 管理者選單)

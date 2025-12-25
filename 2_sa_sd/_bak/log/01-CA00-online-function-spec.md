---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：初始建立
- 修正類型：功能規格書建立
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
| FR-003 | 提供使用者管理功能入口 | 程式邏輯推導 |
| FR-004 | 提供交易類型管理功能入口 | 程式邏輯推導 |
| FR-005 | 處理功能選項導向 | XCTL 轉向邏輯 |
| FR-006 | 處理返回上層選單功能 | PF3 按鍵處理 |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 初始化畫面並顯示管理者選單
3. 接收使用者輸入
4. 處理使用者按鍵（ENTER/PF3/其他）
5. 根據選擇項目轉向對應功能
6. 錯誤處理與訊息顯示

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COADM01C as COADM01C程式
    participant Map as COADM01畫面
    participant COADM02Y as COADM02Y程式
    participant CSDAT01Y as CSDAT01Y程式

    User->>COADM01C: 進入CA00交易
    
    alt 首次進入 (EIBCALEN = 0)
        COADM01C->>CSDAT01Y: 取得系統日期時間
        CSDAT01Y-->>COADM01C: 返回日期時間
        COADM01C->>Map: 初始化並顯示選單
        Map-->>User: 顯示管理者選單畫面
    end
    
    User->>COADM01C: 輸入選擇並按ENTER
    COADM01C->>Map: 接收使用者輸入
    
    alt 按下PF3
        COADM01C->>User: 返回上層選單
    else 選擇使用者管理
        COADM01C->>COADM02Y: XCTL轉向使用者管理
    else 選擇交易類型管理
        COADM01C->>COADM02Y: XCTL轉向交易管理
    else 無效選擇
        COADM01C->>Map: 顯示錯誤訊息
        Map-->>User: 重新顯示選單
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| SELECTI | PIC X(1) | BMS Map | COADM01.CPY | Y | 選單選擇項目 |
| [待確認] | [待確認] | BMS Map | COADM01.CPY | [待確認] | 其他輸入欄位 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COADM01.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COADM01.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COADM01.CPY | 程式名稱顯示 |
| [待確認] | [待確認] | BMS Map | COADM01.CPY | 其他輸出欄位 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COADM01C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CA00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-001 | 選擇項目必須為有效值 | [待確認] |
| BC-002 | 僅限管理者權限使用者存取 | [待確認] |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 無效選擇 | [待確認] | 顯示錯誤訊息並重新顯示選單 | [待確認] |
| 權限不足 | [待確認] | 拒絕存取並返回 | [待確認] |
| 系統錯誤 | [待確認] | 顯示系統錯誤訊息 | [待確認] |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COADM01.CPY | BMS Map 定義 |
| 程式 | COADM02Y | 使用者管理功能 (XCTL 目標) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單 (CA00 | COADM01C | 管理者選單)

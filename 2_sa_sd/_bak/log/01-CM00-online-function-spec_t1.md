# 功能編號: F-002 | 主選單畫面 | COMEN01C | CM00

## 1. 背景與目的

### 存在原因
- 提供一般使用者登入後的主要功能選單介面
- 作為 CardDemo 應用系統的功能導航中心

### 解決問題
- 統一管理和展示系統功能選項
- 根據使用者權限控制功能存取
- 提供友善的使用者介面進行功能選擇和導航

## 2. 功能需求

| 編號 | 描述 | 來源 |
|------|------|------|
| FR-001 | 顯示主選單畫面 | EXEC CICS SEND MAP('COMEN1A') |
| FR-002 | 接收使用者選項輸入 | EXEC CICS RECEIVE MAP('COMEN1A') |
| FR-003 | 動態建構選單選項清單 | PERFORM BUILD-MENU-OPTIONS |
| FR-004 | 驗證選項輸入有效性 | IF WS-OPTION IS NOT NUMERIC |
| FR-005 | 檢查使用者權限控制 | IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A' |
| FR-006 | 轉向選定的功能程式 | EXEC CICS XCTL PROGRAM |
| FR-007 | 處理程式不存在情況 | EXEC CICS INQUIRE PROGRAM |
| FR-008 | 處理未實作功能 | WHEN CDEMO-MENU-OPT-PGMNAME(1:5) = 'DUMMY' |
| FR-009 | 處理 PF3 鍵返回登入畫面 | WHEN DFHPF3 |
| FR-010 | 處理無效按鍵輸入 | WHEN OTHER |
| FR-011 | 返回登入畫面功能 | PERFORM RETURN-TO-SIGNON-SCREEN |

## 3. 流程與邏輯

### 處理步驟
1. 初始化選單畫面 → 2. 動態建構選單選項 → 3. 接收使用者輸入 → 4. 驗證選項有效性 → 5. 檢查權限控制 → 6. 轉向對應功能程式

### 代碼表定義

#### 交易代碼
- **CM00**: 主選單交易

#### 選單選項編號與對應程式
| 選項 | 功能名稱 | 程式名稱 | 權限 |
|------|----------|----------|------|
| 1 | Account View | COACTVWC | U |
| 2 | Account Update | COACTUPC | U |
| 3 | Credit Card List | COCRDLIC | U |
| 4 | Credit Card View | COCRDSLC | U |
| 5 | Credit Card Update | COCRDUPC | U |
| 6 | Transaction List | COTRN00C | U |
| 7 | Transaction View | COTRN01C | U |
| 8 | Transaction Add | COTRN02C | U |
| 9 | Transaction Reports | CORPT00C | U |
| 10 | Bill Payment | COBIL00C | U |
| 11 | Pending Authorization View | COPAUS0C | U |

#### 使用者權限碼
- **U**: 一般使用者權限
- **A**: 管理員權限

#### 錯誤訊息
- `'Please enter a valid option number...'`: 無效選項輸入
- `'No access - Admin Only option... '`: 權限不足
- `'This option [name] is not installed...'`: 程式未安裝
- `'This option [name] is coming soon ...'`: 功能未實作

### 循序圖

```mermaid
sequenceDiagram
    participant U as 使用者
    participant M as COMEN01C
    participant S as COSGN00C
    participant F as 功能程式

    alt 初次進入
        U->>M: 從登入畫面轉入 (COMMAREA)
        M->>M: 設定 CDEMO-PGM-REENTER
        M->>M: PERFORM BUILD-MENU-OPTIONS
        M->>U: 顯示主選單畫面
    else 重新進入
        U->>M: 輸入選項 (ENTER)
        M->>M: RECEIVE MAP('COMEN1A')
        
        alt 選項驗證
            M->>M: 檢查選項數值有效性
            alt 無效選項
                M->>U: 顯示錯誤訊息
            end
        end
        
        alt 權限檢查
            M->>M: 檢查使用者權限
            alt 權限不足
                M->>U: 顯示權限錯誤訊息
            end
        end
        
        alt 程式存在檢查
            M->>M: INQUIRE PROGRAM
            alt 程式不存在
                M->>U: 顯示程式未安裝訊息
            else 程式為 DUMMY
                M->>U: 顯示功能未實作訊息
            else 正常轉向
                M->>F: XCTL (傳遞 COMMAREA)
            end
        end
    end
    
    alt PF3 鍵
        U->>M: 按 PF3
        M->>S: XCTL 返回登入畫面
    end
```

## 4. 輸入/輸出

### 輸入

| 欄位 | 型態 | 來源 | Copybook | 說明 |
|------|------|------|----------|------|
| OPTIONI | PIC X(2) | 畫面 COMEN1A | COMEN01.CPY | 使用者選擇的選項編號 |
| CARDDEMO-COMMAREA | 結構 | 前一程式 | COCOM01Y.CPY | 程式間通訊區域 |

### 輸出

| 欄位 | 型態 | 目的地 | Copybook | 說明 |
|------|------|--------|----------|------|
| OPTN001O-OPTN012O | PIC X(40) | 畫面 COMEN1A | COMEN01.CPY | 選單選項顯示 |
| OPTIONO | PIC X(2) | 畫面 COMEN1A | COMEN01.CPY | 選項輸入回顯 |
| ERRMSGO | PIC X(78) | 畫面 COMEN1A | COMEN01.CPY | 錯誤訊息顯示 |
| CDEMO-FROM-TRANID | PIC X(4) | COMMAREA | COCOM01Y.CPY | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y.CPY | 來源程式名稱 |
| CDEMO-PGM-CONTEXT | PIC 9(1) | COMMAREA | COCOM01Y.CPY | 程式執行環境 |

### 工作變數

| 變數名稱 | 型態 | 用途 | 初始值 |
|----------|------|------|--------|
| WS-PGMNAME | PIC X(8) | 程式名稱 | 'COMEN01C' |
| WS-TRANID | PIC X(4) | 交易代碼 | 'CM00' |
| WS-MESSAGE | PIC X(80) | 訊息暫存 | SPACES |
| WS-ERR-FLG | PIC X(1) | 錯誤旗標 | 'N' |
| WS-RESP-CD | PIC S9(9) COMP | CICS 回應碼 | ZEROS |
| WS-REAS-CD | PIC S9(9) COMP | CICS 原因碼 | ZEROS |
| WS-OPTION-X | PIC X(2) | 選項字串暫存 | - |
| WS-OPTION | PIC 9(2) | 選項數值 | 0 |
| WS-IDX | PIC S9(4) COMP | 迴圈索引 | ZEROS |
| WS-MENU-OPT-TXT | PIC X(40) | 選單選項文字 | SPACES |

## 5. 限制條件

### 邊界條件
- 選項輸入範圍：1-11（對應 CDEMO-MENU-OPT-COUNT）
- 選項輸入必須為數值
- 選項不可為 0 或空白

### 錯誤處理邏輯
- **無效選項**：顯示錯誤訊息，停留在選單畫面
- **權限不足**：顯示權限錯誤訊息，停留在選單畫面
- **程式不存在**：顯示程式未安裝訊息，停留在選單畫面
- **功能未實作**：顯示功能開發中訊息，停留在選單畫面
- **無效按鍵**：顯示無效按鍵訊息，停留在選單畫面

### 權限控制邏輯
- 一般使用者（U）無法存取管理員專用功能（A）
- 目前所有選單選項均設定為一般使用者權限（U）
- 權限檢查在選項驗證之後執行

### 程式可用性檢查
- 使用 EXEC CICS INQUIRE PROGRAM 檢查程式是否存在
- 特別處理 COPAUS0C 程式的存在性檢查
- DUMMY 開頭的程式名稱視為未實作功能

## 6. 系統相依性

### Copybook 相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| BMS Map | COMEN01.CPY | 主選單畫面輸入/輸出欄位定義 |
| 通訊區域 | COCOM01Y.CPY | 程式間資料傳遞結構 |
| 選單選項 | COMEN02Y.CPY | 選單選項定義與程式對應 |
| 系統資料 | CSDAT01Y.CPY | 系統日期時間處理 |
| 標題資料 | COTTL01Y.CPY | 畫面標題定義 |
| 訊息資料 | CSMSG01Y.CPY | 系統訊息定義 |
| 使用者資料 | CSUSR01Y.CPY | 使用者資料結構 |
| CICS 標準 | DFHAID.CPY | CICS AID 鍵定義 |
| CICS 標準 | DFHBMSCA.CPY | BMS 屬性定義 |

### 檔案相依性
- 無直接檔案存取

### 程式相依性

| 程式名稱 | 呼叫方式 | 條件 | 傳遞資料 |
|---------|---------|------|----------|
| COSGN00C | XCTL | PF3 或初始化失敗 | 無 COMMAREA |
| COACTVWC | XCTL | 選項 1 | CARDDEMO-COMMAREA |
| COACTUPC | XCTL | 選項 2 | CARDDEMO-COMMAREA |
| COCRDLIC | XCTL | 選項 3 | CARDDEMO-COMMAREA |
| COCRDSLC | XCTL | 選項 4 | CARDDEMO-COMMAREA |
| COCRDUPC | XCTL | 選項 5 | CARDDEMO-COMMAREA |
| COTRN00C | XCTL | 選項 6 | CARDDEMO-COMMAREA |
| COTRN01C | XCTL | 選項 7 | CARDDEMO-COMMAREA |
| COTRN02C | XCTL | 選項 8 | CARDDEMO-COMMAREA |
| CORPT00C | XCTL | 選項 9 | CARDDEMO-COMMAREA |
| COBIL00C | XCTL | 選項 10 | CARDDEMO-COMMAREA |
| COPAUS0C | XCTL | 選項 11（需檢查存在性） | CARDDEMO-COMMAREA |

### BMS Map 相依性

| Map 名稱 | Mapset 名稱 | 用途 |
|---------|------------|------|
| COMEN1A | COMEN01 | 主選單畫面顯示與輸入接收 |

### 交易相依性

| 交易代碼 | 關係 | 說明 |
|---------|------|------|
| CM00 | 本身 | 主選單交易 |
| CC00 | 前置 | 登入交易（透過 COSGN00C） |
| CAVW | 後續 | 帳戶查詢（透過 COACTVWC） |
| CAUP | 後續 | 帳戶更新（透過 COACTUPC） |
| CCLI | 後續 | 信用卡清單（透過 COCRDLIC） |
| CCDL | 後續 | 信用卡查詢（透過 COCRDSLC） |
| CCUP | 後續 | 信用卡更新（透過 COCRDUPC） |
| CT00 | 後續 | 交易清單（透過 COTRN00C） |
| CT01 | 後續 | 交易查詢（透過 COTRN01C） |
| CT02 | 後續 | 交易新增（透過 COTRN02C） |
| CR00 | 後續 | 交易報表（透過 CORPT00C） |
| CB00 | 後續 | 帳單付款（透過 COBIL00C） |
| CPVS | 後續 | 待授權交易摘要（透過 COPAUS0C） |

### 選單配置相依性

| 配置項目 | 來源 | 說明 |
|---------|------|------|
| 選單選項數量 | CDEMO-MENU-OPT-COUNT (11) | 最大支援 12 個選項 |
| 選項編號 | CDEMO-MENU-OPT-NUM | 1-11 |
| 選項名稱 | CDEMO-MENU-OPT-NAME | 35 字元功能描述 |
| 對應程式 | CDEMO-MENU-OPT-PGMNAME | 8 字元程式名稱 |
| 權限要求 | CDEMO-MENU-OPT-USRTYPE | U/A 權限控制 |

---

**文件版本**: 1.0  
**建立日期**: 2025-12-13  
**最後更新**: 2025-12-13  
**分析來源**: COMEN01C.cbl, COMEN02Y.cpy, COCOM01Y.cpy, COMEN01.cpy

# 功能編號: F-001 | 使用者登入驗證 | COSGN00C | CC00

## 1. 背景與目的

### 存在原因
- 提供 CardDemo 應用系統的使用者身分驗證機制
- 作為系統安全控制的第一道防線，確保只有合法使用者能夠存取系統

### 解決問題
- 驗證使用者身分的合法性
- 根據使用者類型（管理員/一般使用者）導向不同的功能選單
- 防止未授權存取系統資源

## 2. 功能需求

| 編號 | 描述 | 來源 |
|------|------|------|
| FR-001 | 顯示登入畫面並接受使用者輸入 | EXEC CICS SEND MAP('COSGN0A') |
| FR-002 | 接收使用者帳號密碼輸入 | EXEC CICS RECEIVE MAP('COSGN0A') |
| FR-003 | 驗證輸入欄位完整性 | IF USERIDI = SPACES OR LOW-VALUES |
| FR-004 | 讀取使用者安全檔案驗證帳號存在性 | EXEC CICS READ DATASET(USRSEC) |
| FR-005 | 比對密碼正確性 | IF SEC-USR-PWD = WS-USER-PWD |
| FR-006 | 管理員使用者轉向管理選單 | EXEC CICS XCTL PROGRAM('COADM01C') |
| FR-007 | 一般使用者轉向主選單 | EXEC CICS XCTL PROGRAM('COMEN01C') |
| FR-008 | 處理錯誤情況並顯示錯誤訊息 | MOVE 'Wrong Password...' TO WS-MESSAGE |
| FR-009 | 支援 PF3 鍵結束交易 | WHEN DFHPF3 |

## 3. 商業邏輯

### 處理步驟
1. 初始進入 → 顯示登入畫面
2. 接收使用者輸入 → 驗證欄位完整性
3. 讀取 USRSEC 檔案 → 驗證帳號存在性
4. 比對密碼 → 驗證密碼正確性
5. 根據使用者類型轉向對應選單

### 邊界條件與驗證
- 使用者帳號長度：8 個字元
- 密碼長度：8 個字元
- 使用者帳號不可為空白或 LOW-VALUES
- 密碼不可為空白或 LOW-VALUES
- 帳號必須存在於 USRSEC 檔案中
- 密碼必須與檔案中記錄完全匹配

### 錯誤處理
- **帳號空白**：顯示 "Please enter User ID ..." 訊息
- **密碼空白**：顯示 "Please enter Password ..." 訊息
- **帳號不存在**：顯示 "User not found. Try again ..." 訊息
- **密碼錯誤**：顯示 "Wrong Password. Try again ..." 訊息
- **檔案讀取失敗**：顯示 "Unable to verify the User ..." 訊息
- **無效按鍵**：顯示 CCDA-MSG-INVALID-KEY 訊息

### 代碼表定義
- **交易代碼 CC00**：使用者登入交易
- **使用者類型碼**：
  - U = 一般使用者
  - A = 管理員
- **CICS 回應碼**：
  - 0 = 正常
  - 13 = 記錄不存在
- **錯誤訊息代碼**：
  - CCDA-MSG-THANK-YOU：感謝訊息
  - CCDA-MSG-INVALID-KEY：無效按鍵訊息

```mermaid
sequenceDiagram
    participant U as 使用者
    participant P as COSGN00C
    participant F as USRSEC檔案
    participant A as COADM01C
    participant M as COMEN01C

    U->>P: 初始進入 (EIBCALEN=0)
    P-->>U: 顯示登入畫面

    U->>P: 輸入帳號密碼 (ENTER)
    P->>P: 驗證輸入完整性
    
    alt 輸入驗證失敗
        P-->>U: 顯示錯誤訊息
    else 輸入驗證成功
        P->>F: READ (SEC-USR-ID)
        
        alt 帳號不存在 (RESP=13)
            P-->>U: 顯示帳號不存在錯誤
        else 帳號存在 (RESP=0)
            P->>P: 比對密碼
            
            alt 密碼錯誤
                P-->>U: 顯示密碼錯誤訊息
            else 密碼正確
                alt 管理員 (SEC-USR-TYPE='A')
                    P->>A: XCTL (傳遞 COMMAREA)
                else 一般使用者 (SEC-USR-TYPE='U')
                    P->>M: XCTL (傳遞 COMMAREA)
                end
            end
        end
    end

    U->>P: 按 PF3 鍵
    P-->>U: 顯示感謝訊息並結束
```

## 4. 輸入/輸出

### 輸入
| 欄位 | 型態 | 來源 | Copybook | 說明 |
|------|------|------|----------|------|
| USERIDI | PIC X(8) | 畫面 COSGN0A | COSGN00.CPY | 使用者帳號 |
| PASSWDI | PIC X(8) | 畫面 COSGN0A | COSGN00.CPY | 使用者密碼 |

### 輸出
| 欄位 | 型態 | 目的地 | Copybook | 說明 |
|------|------|--------|----------|------|
| CDEMO-USER-ID | PIC X(8) | COMMAREA | COCOM01Y | 登入成功的使用者帳號 |
| CDEMO-USER-TYPE | PIC X(1) | COMMAREA | COCOM01Y | 使用者類型 (A/U) |
| CDEMO-FROM-TRANID | PIC X(4) | COMMAREA | COCOM01Y | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y | 來源程式名稱 |
| ERRMSGO | PIC X(78) | 畫面 COSGN0A | COSGN00.CPY | 錯誤訊息 |

### 工作變數
| 變數名稱 | 型態 | 用途 | 初始值 |
|----------|------|------|--------|
| WS-PGMNAME | PIC X(8) | 程式名稱 | 'COSGN00C' |
| WS-TRANID | PIC X(4) | 交易代碼 | 'CC00' |
| WS-MESSAGE | PIC X(80) | 訊息暫存 | SPACES |
| WS-USRSEC-FILE | PIC X(8) | 檔案名稱 | 'USRSEC  ' |
| WS-ERR-FLG | PIC X(1) | 錯誤旗標 | 'N' |
| WS-RESP-CD | PIC S9(9) COMP | CICS 回應碼 | ZEROS |
| WS-REAS-CD | PIC S9(9) COMP | CICS 原因碼 | ZEROS |
| WS-USER-ID | PIC X(8) | 使用者帳號暫存 | - |
| WS-USER-PWD | PIC X(8) | 使用者密碼暫存 | - |

## 5. 系統相依性

| 類型 | 名稱 | 用途 | 說明 |
|------|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義 | 登入畫面欄位定義 |
| Copybook | COCOM01Y.cpy | 通訊區域定義 | 程式間資料傳遞 |
| Copybook | CSUSR01Y.cpy | 使用者記錄定義 | USRSEC 檔案記錄結構 |
| Copybook | COTTL01Y.cpy | 標題定義 | 畫面標題常數 |
| Copybook | CSDAT01Y.cpy | 日期時間定義 | 系統日期時間處理 |
| Copybook | CSMSG01Y.cpy | 訊息定義 | 系統訊息常數 |
| 檔案 | USRSEC | 使用者安全檔 | 使用者帳號密碼驗證 (READ) |
| 程式 | COADM01C | 管理者選單程式 | 管理員使用者轉向 (XCTL) |
| 程式 | COMEN01C | 主選單程式 | 一般使用者轉向 (XCTL) |
| BMS Map | COSGN0A | 登入畫面 | 使用者介面顯示 |

### 檔案存取模式
- **USRSEC**：隨機讀取 (RIDFLD = WS-USER-ID)
  - 主鍵：SEC-USR-ID (8 bytes)
  - 存取方式：EXEC CICS READ

### 程式呼叫模式
- **COADM01C**：XCTL 轉移控制，傳遞 CARDDEMO-COMMAREA
- **COMEN01C**：XCTL 轉移控制，傳遞 CARDDEMO-COMMAREA

### 畫面互動模式
- **COSGN0A**：
  - SEND MAP：顯示登入畫面
  - RECEIVE MAP：接收使用者輸入
  - 支援 CURSOR 定位到錯誤欄位

## 6. 特殊處理

### 安全考量
- 密碼以明文方式儲存和比對 [待確認：是否需要加密處理]
- 使用者帳號和密碼轉換為大寫進行比對
- 錯誤訊息不洩露系統內部資訊

### 效能考量
- 單一檔案讀取操作，效能良好
- 使用 RIDFLD 進行主鍵直接存取

### 可用性考量
- 支援 CURSOR 自動定位到錯誤欄位
- 提供清楚的錯誤訊息指引使用者
- 支援 PF3 鍵快速結束交易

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
| FR-004 | 讀取使用者安全檔案驗證帳號存在性 | EXEC CICS READ DATASET('USRSEC') |
| FR-005 | 比對密碼正確性 | IF SEC-USR-PWD = WS-USER-PWD |
| FR-006 | 管理員使用者轉向管理選單 | EXEC CICS XCTL PROGRAM('COADM01C') |
| FR-007 | 一般使用者轉向主選單 | EXEC CICS XCTL PROGRAM('COMEN01C') |
| FR-008 | 處理登入失敗情況並顯示錯誤訊息 | MOVE 'Wrong Password. Try again ...' TO WS-MESSAGE |
| FR-009 | 處理 PF3 鍵結束交易 | WHEN DFHPF3 |
| FR-010 | 處理無效按鍵輸入 | WHEN OTHER |

## 3. 流程與邏輯

### 處理步驟
1. 初始化畫面 → 2. 接收使用者輸入 → 3. 驗證輸入完整性 → 4. 讀取 USRSEC 檔案 → 5. 驗證密碼 → 6. 根據使用者類型轉向對應選單

### 代碼表定義

#### 交易代碼
- **CC00**: 使用者登入交易

#### 使用者類型碼
- **A**: 管理員使用者 (Admin)
- **U**: 一般使用者 (User)

#### 錯誤碼與訊息
- **RESP-CD = 0**: 檔案讀取成功
- **RESP-CD = 13**: 記錄不存在（帳號不存在）
- **其他 RESP-CD**: 檔案存取錯誤

#### 錯誤訊息
- `'Please enter User ID ...'`: 使用者帳號未輸入
- `'Please enter Password ...'`: 密碼未輸入
- `'Wrong Password. Try again ...'`: 密碼錯誤
- `'User not found. Try again ...'`: 帳號不存在
- `'Unable to verify the User ...'`: 檔案存取錯誤

### 循序圖

```mermaid
sequenceDiagram
    participant U as 使用者
    participant P as COSGN00C
    participant F as USRSEC檔案
    participant A as COADM01C
    participant M as COMEN01C

    U->>P: 啟動 CC00 交易
    P->>U: 顯示登入畫面
    U->>P: 輸入帳號密碼 (ENTER)
    
    alt 輸入驗證
        P->>P: 檢查帳號是否為空
        P->>P: 檢查密碼是否為空
        alt 輸入不完整
            P->>U: 顯示錯誤訊息
        end
    end
    
    P->>F: READ (SEC-USR-ID)
    alt 帳號存在 (RESP-CD = 0)
        F-->>P: 回傳使用者記錄
        alt 密碼正確
            P->>P: 設定 COMMAREA 資訊
            alt 管理員 (SEC-USR-TYPE = 'A')
                P->>A: XCTL (傳遞 COMMAREA)
            else 一般使用者 (SEC-USR-TYPE = 'U')
                P->>M: XCTL (傳遞 COMMAREA)
            end
        else 密碼錯誤
            P->>U: 顯示密碼錯誤訊息
        end
    else 帳號不存在 (RESP-CD = 13)
        P->>U: 顯示帳號不存在訊息
    else 其他錯誤
        P->>U: 顯示系統錯誤訊息
    end
    
    alt PF3 鍵
        U->>P: 按 PF3
        P->>U: 顯示感謝訊息並結束
    end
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
| CDEMO-FROM-TRANID | PIC X(4) | COMMAREA | COCOM01Y | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y | 來源程式名稱 |
| CDEMO-USER-ID | PIC X(8) | COMMAREA | COCOM01Y | 使用者帳號 |
| CDEMO-USER-TYPE | PIC X(1) | COMMAREA | COCOM01Y | 使用者類型 |
| CDEMO-PGM-CONTEXT | PIC 9(1) | COMMAREA | COCOM01Y | 程式執行環境 |
| ERRMSGO | PIC X(78) | 畫面 COSGN0A | COSGN00.CPY | 錯誤訊息顯示 |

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

## 5. 限制條件

### 邊界條件
- 使用者帳號長度：最大 8 個字元
- 密碼長度：最大 8 個字元
- 帳號與密碼不可為空白或 LOW-VALUES
- 帳號與密碼會自動轉換為大寫進行比對

### 錯誤處理邏輯
- **輸入驗證失敗**：顯示提示訊息，游標定位到錯誤欄位，停留在登入畫面
- **帳號不存在**：顯示錯誤訊息，游標定位到帳號欄位
- **密碼錯誤**：顯示錯誤訊息，游標定位到密碼欄位
- **檔案存取錯誤**：顯示系統錯誤訊息
- **無效按鍵**：顯示無效按鍵訊息

### 安全限制
- 密碼以明文方式儲存和比對 [待確認：是否需要加密]
- 無登入失敗次數限制 [待確認：是否需要帳號鎖定機制]
- 無密碼複雜度要求 [待確認：是否需要密碼政策]

## 6. 系統相依性

### Copybook 相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| BMS Map | COSGN00.CPY | 登入畫面輸入/輸出欄位定義 |
| 通訊區域 | COCOM01Y.CPY | 程式間資料傳遞結構 |
| 使用者資料 | CSUSR01Y.CPY | 使用者安全檔記錄結構 |
| 系統資料 | CSDAT01Y.CPY | 系統日期時間處理 |
| 標題資料 | COTTL01Y.CPY | 畫面標題定義 |
| 訊息資料 | CSMSG01Y.CPY | 系統訊息定義 |
| CICS 標準 | DFHAID.CPY | CICS AID 鍵定義 |
| CICS 標準 | DFHBMSCA.CPY | BMS 屬性定義 |

### 檔案相依性

| 檔案名稱 | 存取模式 | 用途 | 記錄結構 |
|---------|---------|------|----------|
| USRSEC | READ | 使用者身分驗證 | CSUSR01Y (80 bytes) |

### 程式相依性

| 程式名稱 | 呼叫方式 | 條件 | 傳遞資料 |
|---------|---------|------|----------|
| COADM01C | XCTL | 使用者類型 = 'A' | CARDDEMO-COMMAREA |
| COMEN01C | XCTL | 使用者類型 = 'U' | CARDDEMO-COMMAREA |

### BMS Map 相依性

| Map 名稱 | Mapset 名稱 | 用途 |
|---------|------------|------|
| COSGN0A | COSGN00 | 登入畫面顯示與輸入接收 |

### 交易相依性

| 交易代碼 | 關係 | 說明 |
|---------|------|------|
| CC00 | 本身 | 登入交易 |
| CA00 | 後續 | 管理員選單（透過 COADM01C） |
| CM00 | 後續 | 一般使用者選單（透過 COMEN01C） |

---

**文件版本**: 1.0  
**建立日期**: 2025-12-13  
**最後更新**: 2025-12-13  
**分析來源**: COSGN00C.cbl, CSUSR01Y.cpy, COCOM01Y.cpy, COSGN00.cpy

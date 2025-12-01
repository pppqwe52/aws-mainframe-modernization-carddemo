# 功能規格書 - 使用者登入驗證

## 功能編號: F-001
## 功能名稱: 使用者登入驗證
## 對應程式: COSGN00C
## 交易代碼: CC00

---

## 1. 背景與目的

**功能存在原因**：
- 提供使用者身分驗證機制，確保系統安全性

**要解決的問題**：
- 驗證使用者帳號與密碼的正確性
- 區分一般使用者與管理員權限
- 根據使用者類型導向不同的功能選單

---

## 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | RECEIVE MAP COSGN00 |
| FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | READ FILE('USRSEC') |
| FR-003 | 比對密碼是否正確 | 程式邏輯比對 |
| FR-004 | 登入成功後根據使用者類型轉向對應選單 | XCTL PROGRAM('COMEN01C') |
| FR-005 | 登入失敗顯示錯誤訊息 | SEND MAP COSGN00 |

---

## 3. 流程與邏輯

**處理步驟**：
1. 接收使用者輸入的帳號與密碼 (RECEIVE MAP COSGN00)
2. 以使用者帳號為鍵值讀取 USRSEC 檔案
3. 判斷檔案讀取結果：
   - NOTFND → 顯示「帳號不存在」錯誤訊息
   - NORMAL → 繼續步驟 4
4. 比對輸入密碼與檔案中的密碼：
   - 相符 → 儲存使用者資訊至 COMMAREA，XCTL 至 COMEN01C (主選單)
   - 不符 → 顯示「密碼錯誤」訊息
5. 根據使用者類型決定後續導向畫面

**循序圖**：
```mermaid 
sequenceDiagram
    participant U as User<br/>使用者
    participant P as COSGN00C
    participant F as USRSEC<br/>檔案
    participant M as COMEN01C

    U->>P: 輸入帳號密碼
    P->>F: READ(SEC-USR-ID)
    
    alt 帳號存在
        F-->>P: 回傳使用者記錄
        P->>P: 比對密碼
        
        alt 密碼正確
            P->>M: XCTL(傳遞使用者資訊)
            M-->>U: 顯示主選單
        else 密碼錯誤
            P-->>U: 顯示錯誤訊息
        end
        
    else 帳號不存在
        F-->>P: NOTFND
        P-->>U: 顯示錯誤訊息
    end
```

---

## 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| SEC-USR-ID | PIC X(8) | 畫面 COSGN00 | COSGN00 | Y | 使用者帳號 |
| SEC-USR-PWD | PIC X(8) | 畫面 COSGN00 | COSGN00 | Y | 使用者密碼 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CDEMO-USER-ID | PIC X(8) | COMMAREA | COCOM01Y | 使用者帳號 |
| CDEMO-USER-TYPE | PIC X(1) | COMMAREA | COCOM01Y | 使用者類型 (A=管理員/U=一般使用者) |
| WS-MESSAGE | PIC X(80) | 畫面 COSGN00 | COSGN00 (ERRMSGO) | 錯誤訊息 |

---

## 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | SEC-USR-ID 長度必須為 8 | 根據 Copybook CSUSR01Y 定義 |
| BC-002 | SEC-USR-PWD 長度必須為 8 | 根據 Copybook CSUSR01Y 定義 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳號不存在 | User not found. Try again ... | 顯示訊息，停留登入畫面 | WHEN 13 (RESP-CD) |
| 密碼錯誤 | Wrong Password. Try again ... | 顯示訊息，停留登入畫面 | IF SEC-USR-PWD NOT = WS-USER-PWD |
| 檔案讀取錯誤 | Unable to verify the User ... | 顯示系統錯誤 | WHEN OTHER (RESP-CD) |
| 未輸入帳號 | Please enter User ID ... | 顯示訊息，停留登入畫面 | WHEN USERIDI = SPACES OR LOW-VALUES |
| 未輸入密碼 | Please enter Password ... | 顯示訊息，停留登入畫面 | WHEN PASSWDI = SPACES OR LOW-VALUES |

**呼叫的 Dependency**：
| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00 | BMS Map 定義 |
| Copybook | CSUSR01Y | 使用者記錄結構 (SEC-USER-DATA) |
| Copybook | COCOM01Y | COMMAREA 結構 (CARDDEMO-COMMAREA) |
| Copybook | CSDAT01Y | 日期/時間資料結構 |
| Copybook | CSMSG01Y | 訊息定義 (CCDA-MSG-*) |
| 檔案 | USRSEC | 使用者安全檔 (READ) |
| 程式 | COMEN01C | 主選單程式 (XCTL) |
| BMS Map | COSGN00 | 登入畫面 |

---

## 備註

- 本規格書基於程式清單資訊產生
- 使用者類型 (SEC-USR-TYPE) 定義：
  - 'A' = 管理員 (Admin)
  - 'U' = 一般使用者 (User)
- 密碼比對使用明文比對方式 (IF SEC-USR-PWD = WS-USER-PWD)
- 登入成功後，使用者資訊會透過 COMMAREA 傳遞至 COMEN01C 主選單程式
- 程式使用 RESP-CD 判斷檔案讀取結果：
  - 0 = 正常讀取
  - 13 = 記錄不存在 (NOTFND)
  - 其他 = 系統錯誤

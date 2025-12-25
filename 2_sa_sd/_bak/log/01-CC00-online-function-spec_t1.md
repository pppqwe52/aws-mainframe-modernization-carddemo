---
**修正記錄**
- 修正日期：2025-12-08
- 修正項目數：20項
  - 遺漏補充：13項
  - 幻覺刪除：0項
  - 不一致更新：7項
- 驗證報告：/3_verify_sa_sd/01-CC00-verification-report.md
---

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
| FR-004 | 登入成功後根據使用者類型轉向對應選單：管理員導向COADM01C，一般使用者導向COMEN01C | XCTL PROGRAM('COADM01C' or 'COMEN01C') |
| FR-005 | 登入失敗顯示錯誤訊息 | SEND MAP COSGN00 |
| FR-006 | 提供PF3鍵結束功能，顯示感謝訊息 | SEND TEXT |
| FR-007 | 保持交易持續性，透過RETURN TRANSID維持會話 | RETURN TRANSID(CC00) |
| FR-008 | 取得並顯示系統資訊（APPLID、SYSID） | ASSIGN APPLID/SYSID |

---

## 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）：
   - 是：初始化畫面，設定游標至帳號欄位
   - 否：繼續步驟 2
2. 判斷按鍵類型（EIBAID）：
   - ENTER鍵：執行登入驗證流程（步驟 3-7）
   - PF3鍵：顯示感謝訊息並結束
   - 其他鍵：顯示「無效按鍵」錯誤訊息
3. 接收使用者輸入的帳號與密碼 (RECEIVE MAP COSGN00)
4. 驗證輸入完整性：
   - 帳號為空：顯示「請輸入帳號」錯誤訊息
   - 密碼為空：顯示「請輸入密碼」錯誤訊息
5. 將輸入轉換為大寫（FUNCTION UPPER-CASE）
6. 以使用者帳號為鍵值讀取 USRSEC 檔案
7. 判斷檔案讀取結果（RESP-CD）：
   - 0（正常）：比對密碼
     - 密碼相符：儲存使用者資訊至COMMAREA，根據使用者類型XCTL至對應選單
       - 管理員（CDEMO-USRTYP-ADMIN）：XCTL至COADM01C
       - 一般使用者：XCTL至COMEN01C
     - 密碼不符：顯示「密碼錯誤」訊息
   - 13（NOTFND）：顯示「帳號不存在」錯誤訊息
   - 其他：顯示「無法驗證使用者」系統錯誤訊息
8. 執行RETURN TRANSID保持交易持續性

**循序圖**：
```mermaid 
sequenceDiagram
    participant U as User<br/>使用者
    participant P as COSGN00C
    participant F as USRSEC<br/>檔案
    participant A as COADM01C<br/>管理員選單
    participant M as COMEN01C<br/>主選單

    alt 首次進入
        U->>P: 啟動交易CC00
        P-->>U: 顯示登入畫面
    end

    U->>P: 輸入帳號密碼並按ENTER
    P->>P: 轉換為大寫
    P->>F: READ(WS-USER-ID)
    
    alt 帳號存在
        F-->>P: 回傳使用者記錄
        P->>P: 比對密碼
        
        alt 密碼正確
            P->>P: 判斷使用者類型
            alt 管理員
                P->>A: XCTL(傳遞COMMAREA)
                A-->>U: 顯示管理員選單
            else 一般使用者
                P->>M: XCTL(傳遞COMMAREA)
                M-->>U: 顯示主選單
            end
        else 密碼錯誤
            P-->>U: 顯示錯誤訊息
        end
        
    else 帳號不存在
        F-->>P: NOTFND (RESP-CD=13)
        P-->>U: 顯示錯誤訊息
    end

    alt PF3鍵
        U->>P: 按PF3
        P-->>U: 顯示感謝訊息並結束
    end
```

---

## 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| USERIDI | PIC X(8) | 畫面 COSGN00 | COSGN00 | Y | 使用者帳號（BMS Map輸入欄位） |
| PASSWDI | PIC X(8) | 畫面 COSGN00 | COSGN00 | Y | 使用者密碼（BMS Map輸入欄位） |

**工作變數**：
| 欄位名稱 | 資料型態 | Copybook | 說明 |
|---------|---------|----------|------|
| WS-USER-ID | PIC X(8) | COSGN00C | 轉換為大寫後的帳號 |
| WS-USER-PWD | PIC X(8) | COSGN00C | 轉換為大寫後的密碼 |
| WS-MESSAGE | PIC X(80) | COSGN00C | 錯誤訊息工作變數 |

**檔案欄位**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 說明 |
|---------|---------|------|----------|------|
| SEC-USR-ID | PIC X(8) | USRSEC檔案 | CSUSR01Y | 檔案中的使用者帳號 |
| SEC-USR-PWD | PIC X(8) | USRSEC檔案 | CSUSR01Y | 檔案中的使用者密碼 |
| SEC-USR-TYPE | PIC X(1) | USRSEC檔案 | CSUSR01Y | 使用者類型 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| CDEMO-USER-ID | PIC X(8) | COMMAREA | COCOM01Y | 使用者帳號 |
| CDEMO-USER-TYPE | PIC X(1) | COMMAREA | COCOM01Y | 使用者類型 (A=管理員/U=一般使用者) |
| CDEMO-FROM-TRANID | PIC X(4) | COMMAREA | COCOM01Y | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | COMMAREA | COCOM01Y | 來源程式名稱 |
| CDEMO-PGM-CONTEXT | 數值 | COMMAREA | COCOM01Y | 程式上下文 |
| ERRMSGO | PIC X(80) | 畫面 COSGN00 | COSGN00 | 錯誤訊息顯示欄位（BMS Map輸出欄位） |
| TITLE01O | PIC X | 畫面 COSGN00 | COSGN00 | 畫面標題第一行 |
| TITLE02O | PIC X | 畫面 COSGN00 | COSGN00 | 畫面標題第二行 |
| TRNNAMEO | PIC X(4) | 畫面 COSGN00 | COSGN00 | 交易代碼 |
| PGMNAMEO | PIC X(8) | 畫面 COSGN00 | COSGN00 | 程式名稱 |
| CURDATEO | PIC X(8) | 畫面 COSGN00 | COSGN00 | 當前日期 (MM/DD/YY) |
| CURTIMEO | PIC X(8) | 畫面 COSGN00 | COSGN00 | 當前時間 (HH:MM:SS) |
| APPLIDO | PIC X | 畫面 COSGN00 | COSGN00 | 應用程式ID |
| SYSIDO | PIC X | 畫面 COSGN00 | COSGN00 | 系統ID |

---

## 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳號長度為8（根據Copybook CSUSR01Y定義，非程式邏輯檢查） | Copybook CSUSR01Y |
| BC-002 | 密碼長度為8（根據Copybook CSUSR01Y定義，非程式邏輯檢查） | Copybook CSUSR01Y |
| BC-003 | 帳號不可為空白或LOW-VALUES | Line 127, WHEN USERIDI = SPACES OR LOW-VALUES |
| BC-004 | 密碼不可為空白或LOW-VALUES | Line 132, WHEN PASSWDI = SPACES OR LOW-VALUES |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳號不存在 | User not found. Try again ... | 顯示訊息，停留登入畫面 | Line 256-259, WHEN 13 (RESP-CD=NOTFND) |
| 密碼錯誤 | Wrong Password. Try again ... | 顯示訊息，停留登入畫面 | Line 252-255, IF SEC-USR-PWD NOT = WS-USER-PWD |
| 檔案讀取錯誤 | Unable to verify the User ... | 顯示系統錯誤 | Line 261-265, WHEN OTHER (RESP-CD) |
| 未輸入帳號 | Please enter User ID ... | 顯示訊息，停留登入畫面 | Line 127-130, WHEN USERIDI = SPACES OR LOW-VALUES |
| 未輸入密碼 | Please enter Password ... | 顯示訊息，停留登入畫面 | Line 132-135, WHEN PASSWDI = SPACES OR LOW-VALUES |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 顯示訊息，停留登入畫面 | Line 100-103, WHEN OTHER (EIBAID) |
| PF3鍵 | CCDA-MSG-THANK-YOU | 顯示感謝訊息並結束 | Line 97-99, WHEN DFHPF3 |

---

## 6. 系統相依性

| 類型 | 名稱 | 用途 | 存取模式/呼叫方式 |
|------|------|------|------------------|
| Copybook | COSGN00 | BMS Map 定義 | - |
| Copybook | CSUSR01Y | 使用者記錄結構 (SEC-USER-DATA) | - |
| Copybook | COCOM01Y | COMMAREA 結構 (CARDDEMO-COMMAREA) | - |
| Copybook | CSDAT01Y | 日期/時間資料結構 | - |
| Copybook | CSMSG01Y | 訊息定義 (CCDA-MSG-*) | - |
| Copybook | COTTL01Y | 標題資訊定義 (CCDA-TITLE01/02) | - |
| Copybook | DFHAID | CICS按鍵定義 (DFHENTER, DFHPF3) | - |
| Copybook | DFHBMSCA | BMS屬性定義 | - |
| 檔案 | USRSEC | 使用者安全檔 | READ |
| 程式 | COMEN01C | 主選單程式（一般使用者） | XCTL |
| 程式 | COADM01C | 管理員選單程式 | XCTL |
| BMS Map | COSGN00 | 登入畫面 (Map名稱: COSGN0A) | RECEIVE/SEND |

---

## 備註

- 本規格書基於程式清單資訊產生
- 使用者類型 (SEC-USR-TYPE) 定義：
  - 'A' = 管理員 (Admin) → 導向COADM01C
  - 'U' = 一般使用者 (User) → 導向COMEN01C
- 密碼比對使用明文比對方式 (IF SEC-USR-PWD = WS-USER-PWD)
- 登入成功後，使用者資訊會透過 COMMAREA 傳遞至對應選單程式
- 程式使用 RESP-CD 判斷檔案讀取結果：
  - 0 = 正常讀取 (NORMAL)
  - 13 = 記錄不存在 (NOTFND)
  - 其他 = 系統錯誤
- 所有輸入會自動轉換為大寫 (FUNCTION UPPER-CASE)
- 畫面標題資訊在每次顯示時動態產生（日期、時間、APPLID、SYSID）
- BMS Map名稱為COSGN0A，Mapset名稱為COSGN00

---

**文件產生日期**: 2025-12-11  
**最後更新日期**: 2025-12-11  
**分析基準**: CardDemo v1.0.0  
**資料來源**: COSGN00C.cbl, COSGN00.CPY, CSUSR01Y.cpy, COCOM01Y.cpy, 01-program-inventory.md, 02-database-schema.md

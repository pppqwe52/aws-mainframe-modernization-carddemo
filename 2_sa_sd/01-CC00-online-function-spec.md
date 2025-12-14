---
**修正記錄**
- 修正日期：2025-12-14
- 修正項目數：4項
  - 遺漏補充：4項
  - 幻覺刪除：0項
  - 不一致更新：0項
- 驗證報告：/3_verify_sa_sd/01-CC00-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-001
#### 功能名稱: 使用者登入驗證  
#### 對應程式: COSGN00C
#### 交易代碼: CC00

---

##### 1. 背景與目的

**功能存在原因**：
- 提供 CardDemo 應用系統的使用者身分驗證機制，確保系統安全性
- 作為系統的入口點，控制使用者存取權限

**要解決的問題**：
- 驗證使用者帳號與密碼的正確性
- 區分一般使用者與管理員權限
- 根據使用者類型導向不同的功能選單
- 提供友善的登入介面與錯誤訊息

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | RECEIVE MAP COSGN0A |
| FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | READ FILE('USRSEC') |
| FR-003 | 驗證密碼正確性 | IF SEC-USR-PWD = WS-USER-PWD |
| FR-004 | 區分使用者類型（管理員/一般使用者） | SEC-USR-TYPE 欄位判斷 |
| FR-005 | 管理員轉向管理選單 | XCTL PROGRAM('COADM01C') |
| FR-006 | 一般使用者轉向主選單 | XCTL PROGRAM('COMEN01C') |
| FR-007 | 顯示錯誤訊息 | 錯誤情況下更新 ERRMSGO |
| FR-008 | 處理 PF3 鍵退出功能 | WHEN DFHPF3 |
| FR-009 | 顯示系統資訊（日期、時間、系統ID） | POPULATE-HEADER-INFO |
| FR-010 | 輸入欄位驗證（必填檢查） | IF USERIDI/PASSWDI = SPACES |
| FR-011 | 取得應用系統ID | EXEC CICS ASSIGN APPLID |
| FR-012 | 取得系統ID | EXEC CICS ASSIGN SYSID |
| FR-013 | 顯示純文字訊息 | EXEC CICS SEND TEXT |
| FR-014 | 格式化日期時間顯示 | MOVE FUNCTION CURRENT-DATE |

---

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
   - 首次進入：初始化畫面並顯示登入畫面
   - 非首次：處理使用者輸入
2. 處理使用者按鍵
   - ENTER 鍵：執行登入驗證流程
   - PF3 鍵：顯示感謝訊息並結束
   - 其他鍵：顯示無效按鍵錯誤訊息
3. 登入驗證流程
   - 接收畫面輸入資料
   - 驗證必填欄位（使用者ID、密碼）
   - 讀取使用者安全檔案
   - 驗證密碼正確性
4. 驗證結果處理
   - 成功：根據使用者類型轉向對應選單
   - 失敗：顯示錯誤訊息並重新顯示登入畫面

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COSGN00C as COSGN00C程式
    participant USRSEC as USRSEC檔案
    participant COADM01C as 管理員選單
    participant COMEN01C as 一般使用者選單

    User->>COSGN00C: 啟動交易 CC00
    
    alt 首次進入 (EIBCALEN = 0)
        COSGN00C->>COSGN00C: 初始化畫面
        COSGN00C->>User: 顯示登入畫面
    else 非首次進入
        alt 按下 ENTER 鍵
            COSGN00C->>COSGN00C: 接收畫面輸入
            
            alt 輸入驗證失敗
                COSGN00C->>User: 顯示錯誤訊息
            else 輸入驗證成功
                COSGN00C->>USRSEC: 讀取使用者資料
                
                alt 使用者不存在 (RESP=13)
                    COSGN00C->>User: 顯示「使用者不存在」錯誤
                else 使用者存在
                    alt 密碼錯誤
                        COSGN00C->>User: 顯示「密碼錯誤」訊息
                    else 密碼正確
                        alt 管理員使用者 (TYPE='A')
                            COSGN00C->>COADM01C: XCTL 轉向管理選單
                        else 一般使用者 (TYPE='U')
                            COSGN00C->>COMEN01C: XCTL 轉向主選單
                        end
                    end
                end
            end
        else 按下 PF3 鍵
            COSGN00C->>User: 顯示感謝訊息並結束
        else 按下其他鍵
            COSGN00C->>User: 顯示無效按鍵錯誤
        end
    end
```

---

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| USERIDI | PIC X(8) | BMS Map | COSGN00.CPY | Y | 使用者帳號 |
| PASSWDI | PIC X(8) | BMS Map | COSGN00.CPY | Y | 使用者密碼 |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COSGN00.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COSGN00.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COSGN00.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COSGN00.CPY | 標題一顯示 |
| TITLE02O | PIC X(40) | BMS Map | COSGN00.CPY | 標題二顯示 |
| CURDATEO | PIC X(8) | BMS Map | COSGN00.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(9) | BMS Map | COSGN00.CPY | 當前時間顯示 |
| APPLIDO | PIC X(8) | BMS Map | COSGN00.CPY | 應用系統ID |
| SYSIDO | PIC X(8) | BMS Map | COSGN00.CPY | 系統ID |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COSGN00C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CC00' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-USRSEC-FILE | PIC X(8) | 'USRSEC  ' | 使用者安全檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-USER-ID | PIC X(8) | - | 使用者帳號工作區 |
| WS-USER-PWD | PIC X(8) | - | 使用者密碼工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| USRSEC | SEC-USER-DATA | RANDOM READ | 使用者安全驗證檔案 |

**COMMAREA 結構**：
| 欄位名稱 | 資料型態 | 用途說明 |
|---------|---------|----------|
| CDEMO-FROM-TRANID | PIC X(4) | 來源交易代碼 |
| CDEMO-FROM-PROGRAM | PIC X(8) | 來源程式名稱 |
| CDEMO-USER-ID | PIC X(8) | 登入使用者ID |
| CDEMO-USER-TYPE | PIC X(1) | 使用者類型 (A=管理員, U=一般使用者) |
| CDEMO-PGM-CONTEXT | PIC 9(1) | 程式執行環境 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 使用者ID 長度限制 8 字元 | PIC X(8) 定義 |
| BC-002 | 密碼長度限制 8 字元 | PIC X(8) 定義 |
| BC-003 | 使用者ID 不可為空白或 LOW-VALUES | PROCESS-ENTER-KEY 段落 |
| BC-004 | 密碼不可為空白或 LOW-VALUES | PROCESS-ENTER-KEY 段落 |
| BC-005 | 使用者類型限制為 'A' 或 'U' | SEC-USR-TYPE 欄位 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|-----------|
| 使用者ID 空白 | 'Please enter User ID ...' | 停留畫面，游標定位至使用者ID欄位 | PROCESS-ENTER-KEY |
| 密碼空白 | 'Please enter Password ...' | 停留畫面，游標定位至密碼欄位 | PROCESS-ENTER-KEY |
| 使用者不存在 | 'User not found. Try again ...' | 停留畫面，游標定位至使用者ID欄位 | READ-USER-SEC-FILE (RESP=13) |
| 密碼錯誤 | 'Wrong Password. Try again ...' | 停留畫面，游標定位至密碼欄位 | READ-USER-SEC-FILE |
| 檔案讀取錯誤 | 'Unable to verify the User ...' | 停留畫面，游標定位至使用者ID欄位 | READ-USER-SEC-FILE (OTHER) |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 停留畫面 | MAIN-PARA (WHEN OTHER) |
| PF3 退出 | CCDA-MSG-THANK-YOU | 顯示純文字訊息並結束 | MAIN-PARA (WHEN DFHPF3) |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義 |
| 檔案 | USRSEC | 使用者安全檔案 (READ) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標) |
| 程式 | COMEN01C | 一般使用者選單 (XCTL 目標) |
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 |
| Copybook | CSUSR01Y.CPY | 使用者安全檔案記錄結構 |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 |
| Copybook | COTTL01Y.CPY | 標題資訊定義 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 |

---

**文件產生日期**: 2025-12-14  
**最後更新日期**: 2025-12-14  
**分析基準**: CardDemo v1.0.0  
**資料來源**: COSGN00C.cbl, COSGN00.CPY, COCOM01Y.cpy, CSUSR01Y.cpy

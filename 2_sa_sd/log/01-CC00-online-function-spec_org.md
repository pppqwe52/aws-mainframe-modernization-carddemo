---
**修正記錄**
- 修正日期：2025-12-13
- 修正項目數：格式統一化
- 修正類型：標題層級、章節結構統一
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
- 根據使用者類型導向不同的功能選單（主選單或管理選單）
- 提供友善的登入介面與錯誤訊息

---

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳號與密碼 | RECEIVE MAP COSGN0A |
| FR-002 | 驗證帳號是否存在於 USRSEC 檔案 | READ FILE('USRSEC') |
| FR-003 | 驗證密碼正確性 | IF SEC-USR-PWD = WS-USER-PWD |
| FR-004 | 根據使用者類型轉向不同選單 | IF CDEMO-USRTYP-ADMIN XCTL COADM01C ELSE XCTL COMEN01C |
| FR-005 | 顯示錯誤訊息給使用者 | MOVE message TO ERRMSGO |
| FR-006 | 處理 PF3 鍵退出功能 | WHEN DFHPF3 |
| FR-007 | 驗證輸入欄位不可為空白 | IF field = SPACES OR LOW-VALUES |
| FR-008 | 維持交易持續性 | RETURN TRANSID (WS-TRANID) |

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
   - 比對密碼
4. 驗證結果處理
   - 成功：根據使用者類型轉向對應選單
   - 失敗：顯示錯誤訊息並重新顯示登入畫面

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant COSGN00C as CC00程式
    participant USRSEC as 使用者安全檔
    participant COADM01C as 管理選單
    participant COMEN01C as 主選單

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
                        alt 管理員使用者
                            COSGN00C->>COADM01C: XCTL 轉向管理選單
                        else 一般使用者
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
| USERIDI | PIC X(8) | 畫面輸入 | COSGN00.CPY | Y | 使用者帳號 |
| PASSWDI | PIC X(8) | 畫面輸入 | COSGN00.CPY | Y | 使用者密碼 |
| EIBAID | 系統欄位 | CICS | DFHAID | Y | 按鍵識別碼 |
| EIBCALEN | 系統欄位 | CICS | - | Y | COMMAREA 長度 |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | 畫面顯示 | COSGN00.CPY | 錯誤訊息 |
| TRNNAMEO | PIC X(4) | 畫面顯示 | COSGN00.CPY | 交易代碼 |
| PGMNAMEO | PIC X(8) | 畫面顯示 | COSGN00.CPY | 程式名稱 |
| CURDATEO | PIC X(8) | 畫面顯示 | COSGN00.CPY | 目前日期 |
| CURTIMEO | PIC X(9) | 畫面顯示 | COSGN00.CPY | 目前時間 |
| APPLIDO | PIC X(8) | 畫面顯示 | COSGN00.CPY | 應用系統ID |
| SYSIDO | PIC X(8) | 畫面顯示 | COSGN00.CPY | 系統ID |
| CARDDEMO-COMMAREA | 結構 | 程式間傳遞 | COCOM01Y.cpy | 通訊區域 |

---

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 使用者ID長度限制為8個字元 | PIC X(8) 定義 |
| BC-002 | 密碼長度限制為8個字元 | PIC X(8) 定義 |
| BC-003 | 使用者ID不可為空白或LOW-VALUES | PROCESS-ENTER-KEY段落 |
| BC-004 | 密碼不可為空白或LOW-VALUES | PROCESS-ENTER-KEY段落 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 使用者ID為空 | 'Please enter User ID ...' | 游標定位到使用者ID欄位，重新顯示畫面 | PROCESS-ENTER-KEY |
| 密碼為空 | 'Please enter Password ...' | 游標定位到密碼欄位，重新顯示畫面 | PROCESS-ENTER-KEY |
| 使用者不存在 | 'User not found. Try again ...' | 游標定位到使用者ID欄位，重新顯示畫面 | READ-USER-SEC-FILE (RESP=13) |
| 密碼錯誤 | 'Wrong Password. Try again ...' | 游標定位到密碼欄位，重新顯示畫面 | READ-USER-SEC-FILE |
| 檔案讀取錯誤 | 'Unable to verify the User ...' | 游標定位到使用者ID欄位，重新顯示畫面 | READ-USER-SEC-FILE (OTHER) |
| 無效按鍵 | CCDA-MSG-INVALID-KEY | 重新顯示登入畫面 | MAIN-PARA |
| PF3退出 | CCDA-MSG-THANK-YOU | 顯示純文字訊息並結束 | MAIN-PARA |

---

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COSGN00.CPY | BMS Map 定義（畫面輸入輸出） |
| Copybook | COCOM01Y.cpy | 通訊區域定義 |
| Copybook | COTTL01Y.cpy | 標題資訊定義 |
| Copybook | CSDAT01Y.cpy | 日期時間處理 |
| Copybook | CSMSG01Y.cpy | 訊息定義 |
| Copybook | CSUSR01Y.cpy | 使用者安全檔案記錄定義 |
| Copybook | DFHAID | CICS 按鍵定義 |
| Copybook | DFHBMSCA | CICS BMS 屬性定義 |
| 檔案 | USRSEC | 使用者安全檔案 (READ) |
| 程式 | COADM01C | 管理員選單 (XCTL 目標) |
| 程式 | COMEN01C | 主選單 (XCTL 目標) |
| BMS Map | COSGN0A | 登入畫面定義 |
| BMS Mapset | COSGN00 | 登入畫面集合 |

---

**文件產生日期**: 2025-12-13  
**最後更新日期**: 2025-12-13  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單（COSGN00C.cbl, COSGN00.CPY, CSUSR01Y.cpy, COCOM01Y.cpy 等）

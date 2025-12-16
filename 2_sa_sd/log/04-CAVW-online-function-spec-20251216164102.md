---
**修正記錄**
- 修正日期：2025-12-16
- 修正項目數：初始建立
- 修正類型：新建功能規格書
- 驗證報告：/3_verify_sa_sd/04-CAVW-verification-report.md
---

# 功能規格書（線上交易）

#### 功能編號: F-004
#### 功能名稱: 帳戶查詢
#### 對應程式: COACTVWC
#### 交易代碼: CAVW

---

##### 1. 背景與目的

**功能存在原因**：
- 提供使用者查詢帳戶詳細資訊的功能
- 支援帳戶資料的即時查詢與顯示

**要解決的問題**：
- 查詢並顯示指定帳戶的完整資訊
- 提供帳戶資料的即時存取介面
- 整合多個資料來源以提供完整的帳戶視圖

##### 2. 功能需求

| 需求編號 | 需求描述 | 來源 |
|---------|---------|------|
| FR-001 | 接受使用者輸入帳戶號碼 | RECEIVE MAP COACTVW |
| FR-002 | 查詢帳戶基本資料 | READ FILE('ACCTDAT') |
| FR-003 | 顯示帳戶詳細資訊 | SEND MAP COACTVW |
| FR-004 | 處理查詢結果回應 | 程式邏輯處理 |
| FR-005 | 處理帳戶不存在情況 | HANDLE CONDITION NOTFND |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 處理使用者按鍵（ENTER/PF3/其他）
3. 帳戶查詢處理流程
4. 查詢結果顯示處理

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CAVW as COACTVWC
    participant ACCTDAT as 帳戶檔案
    participant Screen as 畫面

    User->>CAVW: 啟動交易 CAVW
    
    alt 首次進入 (EIBCALEN = 0)
        CAVW->>Screen: 顯示空白查詢畫面
        Screen->>User: 等待輸入
    else 後續處理
        User->>CAVW: 輸入帳戶號碼 + ENTER
        CAVW->>CAVW: 驗證輸入資料
        
        alt 輸入有效
            CAVW->>ACCTDAT: READ 帳戶資料
            
            alt 帳戶存在
                ACCTDAT->>CAVW: 回傳帳戶資料
                CAVW->>Screen: 顯示帳戶詳細資訊
                Screen->>User: 顯示查詢結果
            else 帳戶不存在
                ACCTDAT->>CAVW: NOTFND
                CAVW->>Screen: 顯示錯誤訊息
                Screen->>User: 帳戶不存在訊息
            end
            
        else 輸入無效
            CAVW->>Screen: 顯示輸入錯誤訊息
            Screen->>User: 錯誤訊息
        end
        
        alt PF3 按鍵
            User->>CAVW: PF3 (返回)
            CAVW->>CAVW: RETURN 至前一交易
        end
    end
```

##### 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACCTNUMI | PIC X(11) | BMS Map | COACTVW.CPY | Y | 帳戶號碼 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ACCTNUMO | PIC X(11) | BMS Map | COACTVW.CPY | 帳戶號碼顯示 |
| ACCTNAMEO | PIC X(25) | BMS Map | COACTVW.CPY | 帳戶名稱 |
| ACCTBALO | PIC X(13) | BMS Map | COACTVW.CPY | 帳戶餘額 |
| ACCTTYPO | PIC X(10) | BMS Map | COACTVW.CPY | 帳戶類型 |
| ACCTSTATO | PIC X(1) | BMS Map | COACTVW.CPY | 帳戶狀態 |
| ERRMSGO | PIC X(78) | BMS Map | COACTVW.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COACTVW.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COACTVW.CPY | 程式名稱顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COACTVWC' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CAVW' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-ACCTDAT-FILE | PIC X(8) | 'ACCTDAT ' | 帳戶檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-ACCT-NUM | PIC X(11) | - | 帳戶號碼工作區 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| ACCTDAT | ACCOUNT-RECORD | RANDOM READ | 帳戶主檔資料查詢 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-001 | 帳戶號碼長度必須為11位 | 輸入驗證段落 |
| BC-002 | 帳戶號碼必須為數字格式 | 輸入驗證段落 |
| BC-003 | 帳戶號碼不可為空白 | 輸入驗證段落 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 帳戶號碼空白 | '請輸入帳戶號碼' | 停留畫面，要求重新輸入 | 輸入驗證段落 |
| 帳戶號碼格式錯誤 | '帳戶號碼格式不正確' | 停留畫面，要求重新輸入 | 輸入驗證段落 |
| 帳戶不存在 | '查無此帳戶資料' | 停留畫面，清除輸入欄位 | 檔案讀取段落 |
| 檔案讀取錯誤 | '系統錯誤，請稍後再試' | 停留畫面，記錄錯誤 | 錯誤處理段落 |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COACTVW.CPY | BMS Map 定義 |
| Copybook | CVACT01Y.CPY | 帳戶檢視共用結構 |
| Copybook | CSDAT01Y.CPY | 日期時間處理 |
| 檔案 | ACCTDAT | 帳戶主檔 (READ) |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-16  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析（COACTVWC, CVACT01Y, CSDAT01Y, ACCTDAT）

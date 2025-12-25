---
**修正記錄**
- 修正日期：2025-12-24
- 修正項目數：2項
  - 遺漏補充：1項
  - 幻覺刪除：0項
  - 不一致更新：1項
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
- 整合帳戶、客戶及卡片交叉參照資料

**要解決的問題**：
- 查詢並顯示指定帳戶的完整資訊
- 提供帳戶資料的即時存取介面
- 整合多個資料來源以提供完整的帳戶視圖
- 顯示關聯客戶的詳細資訊

##### 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
||---------|---------|-------------|-----------|
| FR-003A | 轉換輸入資料為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 格式化日期時間顯示 | 處理邏輯 | FUNCTION CURRENT-DATE TO 日期工作區 (段落: 標題處理段落) |
| FR-XXX | 執行xctl操作 | 流程控制 | EXEC CICS XCTL (段落: 相關處理段落) |
---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入帳戶號碼 | 參數驗證 | RECEIVE MAP COACTVW (段落: MAIN-PARA) |
| FR-002 | 查詢帳戶基本資料 | 資料存取 | READ FILE('ACCTDAT') KEY(WS-ACCT-ID) (段落: READ-ACCT-DATA) |
| FR-003 | 顯示帳戶詳細資訊 | 流程控制 | SEND MAP COACTVW DATAONLY (段落: MAIN-PARA) |
| FR-003A | 轉換帳號為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-003B | 轉換密碼為大寫 | 處理邏輯 | FUNCTION UPPER-CASE(輸入欄位) TO 工作變數 (段落: 資料處理段落) |
| FR-004 | 處理查詢結果回應 | 處理邏輯 | EVALUATE WS-RESP-CD (段落: READ-ACCT-DATA) |
| FR-005 | 處理帳戶不存在情況 | 錯誤處理 | WHEN DFHRESP(NOTFND) (段落: READ-ACCT-DATA) |
| FR-006 | 執行程式間轉移控制 | 流程控制 | EXEC CICS XCTL PROGRAM (段落: PROCESS-PF-KEY) |
| FR-007 | 返回前一交易 | 流程控制 | EXEC CICS RETURN TRANSID (段落: MAIN-PARA) |
| FR-008 | 查詢卡片交叉參照檔案 | 資料存取 | READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) (段落: READ-CARD-XREF-FILE) |
| FR-009 | 查詢客戶檔案資料 | 資料存取 | READ DATASET(LIT-CUSTFILENAME) (段落: READ-CUST-DATA) |
| FR-010 | 處理程式異常狀況 | 錯誤處理 | EXEC CICS HANDLE ABEND (段落: MAIN-PARA) |
| FR-011 | 驗證帳戶號碼格式 | 參數驗證 | IF ACCTSIDI = SPACES OR LOW-VALUES (段落: PROCESS-ENTER-KEY) |
| FR-012 | 填入標題與時間資訊 | 處理邏輯 | POPULATE-HEADER-INFO (段落: POPULATE-HEADER-INFO) |
| FR-013 | 處理 PF 鍵功能 | 流程控制 | EVALUATE EIBAID (段落: MAIN-PARA) |

##### 3. 流程與邏輯

**處理步驟**：
1. 判斷是否首次進入（EIBCALEN = 0）
2. 處理使用者按鍵（ENTER/PF3/其他）
3. 帳戶查詢處理流程
4. 多檔案關聯查詢（CARDXREF、ACCTDAT、CUSTDAT）
5. 查詢結果顯示處理
6. 錯誤處理與訊息顯示
7. 9200-GETCARDXREF-BYACCT段落：卡片交叉參照查詢處理
8. 9300-GETACCTDATA-BYACCT段落：帳戶資料查詢處理
9. 9400-GETCUSTDATA-BYCUST段落：客戶資料查詢處理

**循序圖**：
```mermaid
sequenceDiagram
    participant User as 使用者
    participant CAVW as COACTVWC
    participant CARDXREF as 卡片交叉參照檔
    participant ACCTDAT as 帳戶檔案
    participant CUSTDAT as 客戶檔案
    participant Screen as 畫面

    User->>CAVW: 啟動交易 CAVW
    
    alt 首次進入 (EIBCALEN = 0)
        CAVW->>Screen: 顯示空白查詢畫面
        Screen->>User: 等待輸入
    else 後續處理
        User->>CAVW: 輸入帳戶號碼 + ENTER
        CAVW->>CAVW: 驗證輸入資料
        
        alt 輸入有效
            CAVW->>CARDXREF: READ 卡片交叉參照
            
            alt 交叉參照存在
                CARDXREF->>CAVW: 回傳客戶ID和卡號
                CAVW->>ACCTDAT: READ 帳戶資料
                
                alt 帳戶存在
                    ACCTDAT->>CAVW: 回傳帳戶資料
                    CAVW->>CUSTDAT: READ 客戶資料
                    
                    alt 客戶存在
                        CUSTDAT->>CAVW: 回傳客戶資料
                        CAVW->>Screen: 顯示完整帳戶及客戶資訊
                        Screen->>User: 顯示查詢結果
                    else 客戶不存在
                        CUSTDAT->>CAVW: NOTFND
                        CAVW->>Screen: 顯示客戶資料錯誤訊息
                        Screen->>User: 客戶不存在訊息
                    end
                    
                else 帳戶不存在
                    ACCTDAT->>CAVW: NOTFND
                    CAVW->>Screen: 顯示帳戶錯誤訊息
                    Screen->>User: 帳戶不存在訊息
                end
                
            else 交叉參照不存在
                CARDXREF->>CAVW: NOTFND
                CAVW->>Screen: 顯示交叉參照錯誤訊息
                Screen->>User: 帳戶交叉參照不存在訊息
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
| ACCTSIDI | PIC 9(11) | BMS Map | COACTVW | Y | 帳戶號碼 |

**輸出資料**：
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ACCTSIDO | PIC X(11) | BMS Map | COACTVW | 帳戶號碼顯示 |
| ACSTTUSO | PIC X(1) | BMS Map | COACTVW | 帳戶狀態 |
| ACURBALO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 帳戶餘額 |
| ACRDLIMO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 信用額度 |
| ACSHLIMO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 現金額度 |
| ACRCYCRO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 週期信用 |
| ACRCYDBO | PIC +ZZZ,ZZZ,ZZZ.99 | BMS Map | COACTVW | 週期借記 |
| ADTOPENO | PIC X(10) | BMS Map | COACTVW | 開戶日期 |
| AEXPDTO | PIC X(10) | BMS Map | COACTVW | 到期日期 |
| AREISDTO | PIC X(10) | BMS Map | COACTVW | 重發日期 |
| AADDGRPO | PIC X(10) | BMS Map | COACTVW | 地址群組 |
| ACSTNUMO | PIC X(9) | BMS Map | COACTVW | 客戶號碼 |
| ACSFNAMO | PIC X(25) | BMS Map | COACTVW | 客戶名字 |
| ACSMNAMO | PIC X(25) | BMS Map | COACTVW | 客戶中間名 |
| ACSLNAMO | PIC X(25) | BMS Map | COACTVW | 客戶姓氏 |
| ACSADL1O | PIC X(50) | BMS Map | COACTVW | 地址第一行 |
| ACSADL2O | PIC X(50) | BMS Map | COACTVW | 地址第二行 |
| ACSCITYO | PIC X(50) | BMS Map | COACTVW | 城市 |
| ACSSTTEO | PIC X(2) | BMS Map | COACTVW | 州別 |
| ACSZIPCO | PIC X(5) | BMS Map | COACTVW | 郵遞區號 |
| ACSCTRYO | PIC X(3) | BMS Map | COACTVW | 國家代碼 |
| ACSPHN1O | PIC X(15) | BMS Map | COACTVW | 電話號碼1 |
| ACSPHN2O | PIC X(15) | BMS Map | COACTVW | 電話號碼2 |
| ACSTSSNO | PIC X(12) | BMS Map | COACTVW | 社會安全號碼 |
| ACSTFCOO | PIC X(3) | BMS Map | COACTVW | FICO信用評分 |
| ACSTDOBO | PIC X(10) | BMS Map | COACTVW | 出生日期 |
| ACSGOVTO | PIC X(20) | BMS Map | COACTVW | 政府核發ID |
| ACSEFTCO | PIC X(10) | BMS Map | COACTVW | EFT帳戶ID |
| ACSPFLGO | PIC X(1) | BMS Map | COACTVW | 主要持卡人標誌 |
| ERRMSGO | PIC X(78) | BMS Map | COACTVW | 錯誤訊息顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COACTVW | 程式名稱顯示 |

**資料格式化邏輯**：
| 欄位名稱 | 格式化規則 | 程式碼位置 | 說明 |
|---------|-----------|-----------|------|
| ACSTSSNO | XXX-XX-XXXX | Line 330-340 | 社會安全號碼格式化為標準格式，使用STRING指令將9位數字格式化為XXX-XX-XXXX格式 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-TRANID | PIC X(4) | SPACES | 交易代碼識別 |
| WS-INPUT-FLAG | PIC X(1) | LOW-VALUES | 輸入驗證旗標 |
| WS-PFK-FLAG | PIC X(1) | LOW-VALUES | PF鍵驗證旗標 |
| WS-EDIT-ACCT-FLAG | PIC X(1) | SPACES | 帳戶驗證旗標 |
| WS-EDIT-CUST-FLAG | PIC X(1) | SPACES | 客戶驗證旗標 |
| WS-XREF-RID | - | - | 交叉參照記錄ID結構 |
| WS-CARD-RID-CARDNUM | PIC X(16) | - | 卡號 |
| WS-CARD-RID-CUST-ID | PIC 9(09) | - | 客戶ID |
| WS-CARD-RID-ACCT-ID | PIC 9(11) | - | 帳戶ID |
| WS-ACCOUNT-MASTER-READ-FLAG | PIC X(1) | - | 帳戶主檔讀取旗標 |
| WS-CUST-MASTER-READ-FLAG | PIC X(1) | - | 客戶主檔讀取旗標 |
| WS-FILE-READ-FLAGS | - | - | 檔案讀取旗標結構 |
| WS-FILE-ERROR-MESSAGE | - | - | 檔案錯誤訊息結構 |
| WS-LONG-MSG | PIC X(500) | - | 長訊息變數 |
| WS-INFO-MSG | PIC X(40) | - | 資訊訊息變數 |
| WS-RETURN-MSG | PIC X(75) | - | 回傳訊息變數 |
| LIT-ACCTFILENAME | PIC X(8) | 'ACCTDAT ' | 帳戶檔案名稱 |
| LIT-CUSTFILENAME | PIC X(8) | 'CUSTDAT ' | 客戶檔案名稱 |
| LIT-CARDXREFNAME-ACCT-PATH | PIC X(8) | 'CXACAIX ' | 卡片交叉參照檔案名稱 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| ACCTDAT | ACCOUNT-RECORD | RANDOM READ | 帳戶主檔資料查詢 |
| CUSTDAT | CUSTOMER-RECORD | RANDOM READ | 客戶主檔資料查詢 |
| CXACAIX | CARD-XREF-RECORD | RANDOM READ | 卡片交叉參照檔案查詢 |

##### 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|----------|
| BC-001 | 帳戶號碼必須為數字格式 | 輸入驗證段落 |
| BC-002 | 帳戶號碼不可為空白 | 輸入驗證段落 |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|----------|----------|
| 帳戶號碼空白 | 'WS-PROMPT-FOR-ACCT' | 停留畫面，要求重新輸入 | 輸入驗證段落 |
| 帳戶號碼格式錯誤 | 'Account Filter must  be a non-zero 11 digit number' | 停留畫面，要求重新輸入 | Line 465 |
| 卡片交叉參照不存在 | 'Account:' + WS-CARD-RID-ACCT-ID-X + ' not found in Cross ref file' | 停留畫面，顯示錯誤訊息 | Line 520-527 |
| 帳戶不存在 | 'Account:' + WS-CARD-RID-ACCT-ID-X + ' not found in Acct Master file' | 停留畫面，顯示錯誤訊息 | Line 560-567 |
| 客戶不存在 | 'CustId:' + WS-CARD-RID-CUST-ID-X + ' not found in customer master' | 停留畫面，記錄錯誤 | Line 600-607 |
| 交叉參照檔案讀取錯誤 | 'Error reading account card xref File' | 停留畫面，記錄錯誤 | 9200-GETCARDXREF-BYACCT段落 |
| 帳戶檔案讀取錯誤 | 'Error reading account master File' | 停留畫面，記錄錯誤 | 9300-GETACCTDATA-BYACCT段落 |
| 客戶檔案讀取錯誤 | 'Error reading customer master File' | 停留畫面，記錄錯誤 | 9400-GETCUSTDATA-BYCUST段落 |

##### 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COACTVW | BMS Map 定義 |
| Copybook | CVCRD01Y | 卡片相關資料結構 |
| Copybook | COCOM01Y | 共用通訊區域 |
| Copybook | COTTL01Y | 畫面標題定義 |
| Copybook | CSDAT01Y | 日期時間處理 |
| Copybook | CSMSG01Y | 共用訊息定義 |
| Copybook | CSMSG02Y | 異常處理變數 |
| Copybook | CSUSR01Y | 登入使用者資料 |
| Copybook | CVACT01Y | 帳戶記錄結構 |
| Copybook | CVACT02Y | 客戶記錄結構 |
| Copybook | CVACT03Y | 卡片交叉參照結構 |
| Copybook | CVCUS01Y | 客戶資料結構 |
| Copybook | DFHAID | CICS AID 鍵定義 |
| Copybook | DFHBMSCA | BMS 屬性定義 |
| Copybook | CSSTRPFY | PF鍵處理共用程式 |
| 檔案 | ACCTDAT | 帳戶主檔 (READ) |
| 檔案 | CUSTDAT | 客戶主檔 (READ) |
| 檔案 | CXACAIX | 卡片交叉參照檔案 (READ) |

---

**文件產生日期**: 2025-12-16  
**最後更新日期**: 2025-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式模組清單分析（COACTVWC, COACTVW, CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y, CVCRD01Y, COCOM01Y, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CSSTRPFY）

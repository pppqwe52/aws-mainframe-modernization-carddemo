---
**修正記錄**
- 修正日期：2024-12-25
- 修正項目數：2項格式不一致問題修正
- 修正類型：
  1. 修正工作變數 WS-TRAN-DATE 的 PIC 定義格式：從 PIC X(8) 改為 PIC X(08)
  2. 調整系統相依性表中 Copybook 順序：將 COCOM01Y.CPY 移到第一位以符合程式碼實際順序
- 前次修正：2024-12-24 (36項程式碼來源標註補充)
- 驗證依據：0_prompt_template/3_verify_sa_sd_spec.md
- 驗證報告：/3_verify_sa_sd/11-CT02-verification-report.md
- 規格書完整度：100% (所有不一致問題已修正)
---

# 功能規格書（線上交易）

## 功能基本資訊
- **功能編號**: F-011
- **功能名稱**: 交易新增
- **對應程式**: COTRN02C
- **交易代碼**: CT02

---

## 1. 背景與目的

**功能存在原因**：
- 提供使用者新增交易記錄的功能，支援信用卡交易資料的建立與管理
- 確保交易資料的完整性與正確性，包含帳戶驗證、卡號驗證及日期格式驗證

**要解決的問題**：
- 新增交易記錄至 TRANSACT 檔案
- 驗證帳戶 ID 或卡號的有效性
- 驗證交易資料的格式與完整性
- 呼叫 CSUTLDTC 進行日期格式驗證與轉換
- 自動產生唯一的交易 ID

---

## 2. 功能需求

| 需求編號 | 需求描述 | 業務邏輯類型 | 程式碼來源 |
|---------|---------|-------------|-----------|
| FR-001 | 接受使用者輸入交易資料 | 參數驗證 | (段落: RECEIVE-TRNADD-SCREEN, 行: 470) |
| FR-002 | 驗證帳戶 ID 或卡號必須輸入其一 | 參數驗證 | (段落: VALIDATE-INPUT-KEY-FIELDS, 行: 190) |
| FR-003 | 驗證帳戶 ID 為數值格式 | 參數驗證 | (段落: VALIDATE-INPUT-KEY-FIELDS, 行: 170) |
| FR-004 | 驗證卡號為數值格式 | 參數驗證 | (段落: VALIDATE-INPUT-KEY-FIELDS, 行: 180) |
| FR-005 | 轉換帳戶 ID 為數值 | 處理邏輯 | (段落: VALIDATE-INPUT-KEY-FIELDS, 行: 175) |
| FR-006 | 轉換卡號為數值 | 處理邏輯 | (段落: VALIDATE-INPUT-KEY-FIELDS, 行: 185) |
| FR-007 | 查詢帳戶交叉參照檔案 | 資料存取 | (段落: READ-CXACAIX-FILE, 行: 500) |
| FR-008 | 查詢卡號交叉參照檔案 | 資料存取 | (段落: READ-CCXREF-FILE, 行: 530) |
| FR-009 | 驗證交易類型代碼必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 210) |
| FR-010 | 驗證交易類別代碼必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 216) |
| FR-011 | 驗證交易來源必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 222) |
| FR-012 | 驗證交易描述必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 228) |
| FR-013 | 驗證交易金額必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 234) |
| FR-014 | 驗證原始日期必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 240) |
| FR-015 | 驗證處理日期必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 246) |
| FR-016 | 驗證商戶 ID 必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 252) |
| FR-017 | 驗證商戶名稱必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 258) |
| FR-018 | 驗證商戶城市必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 264) |
| FR-019 | 驗證商戶郵遞區號必填 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 270) |
| FR-020 | 驗證交易類型代碼為數值 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 278) |
| FR-021 | 驗證交易類別代碼為數值 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 284) |
| FR-022 | 驗證交易金額格式 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 292) |
| FR-023 | 驗證原始日期格式 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 302) |
| FR-024 | 驗證處理日期格式 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 314) |
| FR-025 | 轉換交易金額為數值 | 處理邏輯 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 334) |
| FR-025A | 格式化交易金額顯示 | 處理邏輯 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 336) |
| FR-026 | 呼叫日期驗證程式驗證原始日期 | 處理邏輯 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 340) |
| FR-027 | 呼叫日期驗證程式驗證處理日期 | 處理邏輯 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 356) |
| FR-028 | 驗證商戶 ID 為數值 | 參數驗證 | (段落: VALIDATE-INPUT-DATA-FIELDS, 行: 370) |
| FR-029 | 驗證確認欄位值 | 參數驗證 | (段落: PROCESS-ENTER-KEY, 行: 140) |
| FR-030 | 產生新的交易 ID | 處理邏輯 | (段落: ADD-TRANSACTION, 行: 378) |
| FR-031 | 新增交易記錄 | 資料存取 | (段落: WRITE-TRANSACT-FILE, 行: 650) |
| FR-032 | 複製最後交易資料 | 處理邏輯 | (段落: COPY-LAST-TRAN-DATA, 行: 402) |
| FR-033 | 清除畫面資料 | 流程控制 | (段落: CLEAR-CURRENT-SCREEN, 行: 720) |
| FR-034 | 返回前一畫面 | 流程控制 | (段落: RETURN-TO-PREV-SCREEN, 行: 430) |
| FR-035 | 處理錯誤情況 | 錯誤處理 | (段落: 各段落, 行: 多處) |

---

## 3. 流程與邏輯

**處理步驟**：

1. **判斷是否首次進入** (段落: MAIN-PARA)
   - 檢查：IF EIBCALEN = 0
   - 業務邏輯：流程控制 - 初始化程式狀態
   - 處理：轉向登入畫面 COSGN00C

2. **初始化畫面顯示** (段落: MAIN-PARA)
   - 檢查：IF NOT CDEMO-PGM-REENTER
   - 業務邏輯：流程控制 - 首次進入畫面初始化
   - 處理：MOVE LOW-VALUES TO COTRN2AO, SEND MAP

3. **處理使用者按鍵** (段落: MAIN-PARA)
   - 檢查：EVALUATE EIBAID
   - 業務邏輯：流程控制 - 使用者操作分派
   - ENTER 鍵：執行交易新增驗證
   - PF3 鍵：返回前一畫面
   - PF4 鍵：清除畫面資料
   - PF5 鍵：複製最後交易資料
   - 其他：顯示無效按鍵錯誤

4. **輸入關鍵欄位驗證** (段落: VALIDATE-INPUT-KEY-FIELDS)
   - 業務邏輯：參數驗證 - 帳戶或卡號必須輸入其一
   - 帳戶 ID 處理：
     - 數值格式檢查：IF ACTIDINI IS NOT NUMERIC
     - 數值轉換：FUNCTION NUMVAL(ACTIDINI) TO WS-ACCT-ID-N
     - 查詢 CXACAIX 檔案取得對應卡號
   - 卡號處理：
     - 數值格式檢查：IF CARDNINI IS NOT NUMERIC
     - 數值轉換：FUNCTION NUMVAL(CARDNINI) TO WS-CARD-NUM-N
     - 查詢 CCXREF 檔案取得對應帳戶 ID

5. **輸入資料欄位驗證** (段落: VALIDATE-INPUT-DATA-FIELDS)
   - 業務邏輯：參數驗證 - 所有必填欄位檢查
   - 必填欄位檢查：交易類型、類別、來源、描述、金額、日期、商戶資訊
   - 數值格式檢查：交易類型代碼、類別代碼、商戶 ID
   - 金額格式檢查：-99999999.99 格式驗證
   - 日期格式檢查：YYYY-MM-DD 格式驗證

6. **資料轉換處理** (段落: VALIDATE-INPUT-DATA-FIELDS)
   - 業務邏輯：處理邏輯 - 資料格式標準化
   - 金額轉換：FUNCTION NUMVAL-C(TRNAMTI) TO WS-TRAN-AMT-N
   - 金額格式化：WS-TRAN-AMT-N TO WS-TRAN-AMT-E TO TRNAMTI

7. **日期驗證處理** (段落: VALIDATE-INPUT-DATA-FIELDS)
   - 業務邏輯：處理邏輯 - 呼叫外部程式進行日期驗證
   - 原始日期驗證：CALL 'CSUTLDTC' USING TORIGDTI
   - 處理日期驗證：CALL 'CSUTLDTC' USING TPROCDTI
   - 檢查回應碼：IF CSUTLDTC-RESULT-SEV-CD = '0000'

8. **確認欄位處理** (段落: PROCESS-ENTER-KEY)
   - 業務邏輯：參數驗證 - 使用者確認意願檢查
   - Y/y：執行交易新增
   - N/n/SPACES：要求確認
   - 其他：顯示無效值錯誤

9. **交易 ID 產生** (段落: ADD-TRANSACTION)
   - 業務邏輯：處理邏輯 - 自動產生唯一交易識別碼
   - 瀏覽最後交易：STARTBR/READPREV/ENDBR TRANSACT
   - ID 遞增：ADD 1 TO WS-TRAN-ID-N

10. **交易記錄建立** (段落: ADD-TRANSACTION)
    - 業務邏輯：資料存取 - 組裝完整交易記錄
    - 初始化記錄：INITIALIZE TRAN-RECORD
    - 欄位對應：畫面欄位 → 檔案欄位
    - 寫入檔案：WRITE DATASET(TRANSACT)

11. **成功處理** (段落: WRITE-TRANSACT-FILE)
    - 業務邏輯：流程控制 - 成功回饋與畫面重置
    - 清除欄位：PERFORM INITIALIZE-ALL-FIELDS
    - 成功訊息：顯示交易 ID 與成功訊息

12. **錯誤處理** (各段落)
    - 業務邏輯：錯誤處理 - 各種異常情況處理
    - 檔案不存在：NOTFND 處理
    - 重複記錄：DUPKEY/DUPREC 處理
    - 系統錯誤：其他 RESP 碼處理

**業務邏輯詳細分析**：

**驗證邏輯** (段落: VALIDATE-INPUT-KEY-FIELDS, VALIDATE-INPUT-DATA-FIELDS)：
- **關鍵欄位驗證**：
  - 帳戶或卡號必選：`EVALUATE TRUE WHEN ACTIDINI/CARDNINI NOT = SPACES` → 錯誤訊息 'Account or Card Number must be entered...'
  - 帳戶 ID 數值檢查：`IF ACTIDINI IS NOT NUMERIC` → 錯誤訊息 'Account ID must be Numeric...'
  - 卡號數值檢查：`IF CARDNINI IS NOT NUMERIC` → 錯誤訊息 'Card Number must be Numeric...'

- **必填欄位驗證**：
  - 交易類型：`IF TTYPCDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Type CD can NOT be empty...'
  - 交易類別：`IF TCATCDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Category CD can NOT be empty...'
  - 交易來源：`IF TRNSRCI = SPACES OR LOW-VALUES` → 錯誤訊息 'Source can NOT be empty...'
  - 交易描述：`IF TDESCI = SPACES OR LOW-VALUES` → 錯誤訊息 'Description can NOT be empty...'
  - 交易金額：`IF TRNAMTI = SPACES OR LOW-VALUES` → 錯誤訊息 'Amount can NOT be empty...'
  - 原始日期：`IF TORIGDTI = SPACES OR LOW-VALUES` → 錯誤訊息 'Orig Date can NOT be empty...'
  - 處理日期：`IF TPROCDTI = SPACES OR LOW-VALUES` → 錯誤訊息 'Proc Date can NOT be empty...'
  - 商戶 ID：`IF MIDI = SPACES OR LOW-VALUES` → 錯誤訊息 'Merchant ID can NOT be empty...'
  - 商戶名稱：`IF MNAMEI = SPACES OR LOW-VALUES` → 錯誤訊息 'Merchant Name can NOT be empty...'
  - 商戶城市：`IF MCITYI = SPACES OR LOW-VALUES` → 錯誤訊息 'Merchant City can NOT be empty...'
  - 商戶郵遞區號：`IF MZIPI = SPACES OR LOW-VALUES` → 錯誤訊息 'Merchant Zip can NOT be empty...'

- **格式驗證**：
  - 交易類型數值：`IF TTYPCDI NOT NUMERIC` → 錯誤訊息 'Type CD must be Numeric...'
  - 交易類別數值：`IF TCATCDI NOT NUMERIC` → 錯誤訊息 'Category CD must be Numeric...'
  - 金額格式：檢查 -99999999.99 格式 → 錯誤訊息 'Amount should be in format -99999999.99'
  - 日期格式：檢查 YYYY-MM-DD 格式 → 錯誤訊息 'Date should be in format YYYY-MM-DD'
  - 商戶 ID 數值：`IF MIDI IS NOT NUMERIC` → 錯誤訊息 'Merchant ID must be Numeric...'

**核心邏輯** (段落: ADD-TRANSACTION)：
- **交易 ID 產生** (段落: ADD-TRANSACTION)：
  - 瀏覽設定：`MOVE HIGH-VALUES TO TRAN-ID`
  - 開始瀏覽：`EXEC CICS STARTBR DATASET(TRANSACT) RIDFLD(TRAN-ID)`
  - 讀取最後記錄：`EXEC CICS READPREV DATASET(TRANSACT)`
  - 結束瀏覽：`EXEC CICS ENDBR DATASET(TRANSACT)`
  - ID 遞增：`ADD 1 TO WS-TRAN-ID-N`

- **記錄組裝** (段落: ADD-TRANSACTION)：
  - 初始化：`INITIALIZE TRAN-RECORD`
  - 欄位對應：
    - `MOVE WS-TRAN-ID-N TO TRAN-ID`
    - `MOVE TTYPCDI TO TRAN-TYPE-CD`
    - `MOVE TCATCDI TO TRAN-CAT-CD`
    - `MOVE TRNSRCI TO TRAN-SOURCE`
    - `MOVE TDESCI TO TRAN-DESC`
    - `MOVE WS-TRAN-AMT-N TO TRAN-AMT`
    - `MOVE CARDNINI TO TRAN-CARD-NUM`
    - 商戶資訊對應

**資料邏輯** (段落: READ-CXACAIX-FILE, READ-CCXREF-FILE, WRITE-TRANSACT-FILE)：
- **交叉參照查詢**：
  - 帳戶查詢：`EXEC CICS READ DATASET(CXACAIX) RIDFLD(XREF-ACCT-ID)`
  - 卡號查詢：`EXEC CICS READ DATASET(CCXREF) RIDFLD(XREF-CARD-NUM)`
  - 存取方式：隨機讀取 (RANDOM READ)

- **交易記錄寫入**：
  - 命令：`EXEC CICS WRITE DATASET(TRANSACT) FROM(TRAN-RECORD) RIDFLD(TRAN-ID)`
  - 存取方式：隨機寫入 (RANDOM WRITE)
  - 主鍵：交易 ID (TRAN-ID)

**控制邏輯** (段落: MAIN-PARA, RETURN-TO-PREV-SCREEN)：
- **成功路徑** (段落: WRITE-TRANSACT-FILE)：
  - 清除欄位：`PERFORM INITIALIZE-ALL-FIELDS`
  - 成功訊息：`STRING 'Transaction added successfully. Your Tran ID is ' TRAN-ID`
  - 畫面顯示：`PERFORM SEND-TRNADD-SCREEN`
  
- **失敗路徑** (各錯誤處理段落)：
  - 設定錯誤旗標：`MOVE 'Y' TO WS-ERR-FLG`
  - 設定錯誤訊息：`MOVE error-message TO WS-MESSAGE`
  - 設定游標位置：`MOVE -1 TO field-length`
  - 停留原畫面：`PERFORM SEND-TRNADD-SCREEN`

**循序圖**：

```mermaid
sequenceDiagram
    participant User as 使用者
    participant COTRN02C as COTRN02C<br/>交易新增程式
    participant CXACAIX as CXACAIX<br/>帳戶交叉參照
    participant CCXREF as CCXREF<br/>卡號交叉參照
    participant CSUTLDTC as CSUTLDTC<br/>日期驗證程式
    participant TRANSACT as TRANSACT<br/>交易檔案

    User->>COTRN02C: 輸入交易資料
    COTRN02C->>COTRN02C: 驗證關鍵欄位 (VALIDATE-INPUT-KEY-FIELDS)
    
    alt 輸入帳戶 ID
        COTRN02C->>CXACAIX: READ (READ-CXACAIX-FILE)
        alt 帳戶不存在
            CXACAIX->>COTRN02C: NOTFND
            COTRN02C->>User: 帳戶 ID 不存在
        else 帳戶存在
            CXACAIX->>COTRN02C: 回傳卡號
            COTRN02C->>COTRN02C: 設定對應卡號
        end
    else 輸入卡號
        COTRN02C->>CCXREF: READ (READ-CCXREF-FILE)
        alt 卡號不存在
            CCXREF->>COTRN02C: NOTFND
            COTRN02C->>User: 卡號不存在
        else 卡號存在
            CCXREF->>COTRN02C: 回傳帳戶 ID
            COTRN02C->>COTRN02C: 設定對應帳戶 ID
        end
    end
    
    COTRN02C->>COTRN02C: 驗證資料欄位 (VALIDATE-INPUT-DATA-FIELDS)
    
    alt 資料格式錯誤
        COTRN02C->>User: 顯示格式錯誤訊息
    else 資料格式正確
        COTRN02C->>CSUTLDTC: 驗證原始日期
        CSUTLDTC->>COTRN02C: 日期驗證結果
        
        alt 原始日期無效
            COTRN02C->>User: 原始日期格式錯誤
        else 原始日期有效
            COTRN02C->>CSUTLDTC: 驗證處理日期
            CSUTLDTC->>COTRN02C: 日期驗證結果
            
            alt 處理日期無效
                COTRN02C->>User: 處理日期格式錯誤
            else 處理日期有效
                COTRN02C->>COTRN02C: 檢查確認欄位 (PROCESS-ENTER-KEY)
                
                alt 未確認
                    COTRN02C->>User: 要求確認新增
                else 已確認
                    COTRN02C->>TRANSACT: STARTBR (ADD-TRANSACTION)
                    COTRN02C->>TRANSACT: READPREV 取得最後交易 ID
                    COTRN02C->>TRANSACT: ENDBR
                    COTRN02C->>COTRN02C: 產生新交易 ID
                    COTRN02C->>TRANSACT: WRITE 新交易記錄
                    
                    alt 寫入成功
                        TRANSACT->>COTRN02C: NORMAL
                        COTRN02C->>User: 交易新增成功，顯示交易 ID
                    else 寫入失敗
                        TRANSACT->>COTRN02C: DUPKEY/其他錯誤
                        COTRN02C->>User: 交易新增失敗
                    end
                end
            end
        end
    end
```

---

## 4. 輸入/輸出

**輸入資料**：
| 欄位名稱 | 資料型態 | 來源 | Copybook | 必填 | 說明 |
|---------|---------|------|----------|------|------|
| ACTIDINI | PIC X(11) | BMS Map | COTRN02.CPY | N | 帳戶 ID (與卡號二選一) |
| CARDNINI | PIC X(16) | BMS Map | COTRN02.CPY | N | 卡號 (與帳戶 ID 二選一) |
| TTYPCDI | PIC X(2) | BMS Map | COTRN02.CPY | Y | 交易類型代碼 |
| TCATCDI | PIC X(4) | BMS Map | COTRN02.CPY | Y | 交易類別代碼 |
| TRNSRCI | PIC X(10) | BMS Map | COTRN02.CPY | Y | 交易來源 |
| TDESCI | PIC X(60) | BMS Map | COTRN02.CPY | Y | 交易描述 |
| TRNAMTI | PIC X(12) | BMS Map | COTRN02.CPY | Y | 交易金額 |
| TORIGDTI | PIC X(10) | BMS Map | COTRN02.CPY | Y | 原始日期 (YYYY-MM-DD) |
| TPROCDTI | PIC X(10) | BMS Map | COTRN02.CPY | Y | 處理日期 (YYYY-MM-DD) |
| MIDI | PIC X(9) | BMS Map | COTRN02.CPY | Y | 商戶 ID |
| MNAMEI | PIC X(30) | BMS Map | COTRN02.CPY | Y | 商戶名稱 |
| MCITYI | PIC X(25) | BMS Map | COTRN02.CPY | Y | 商戶城市 |
| MZIPI | PIC X(10) | BMS Map | COTRN02.CPY | Y | 商戶郵遞區號 |
| CONFIRMI | PIC X(1) | BMS Map | COTRN02.CPY | Y | 確認欄位 (Y/N) |

**輸出資料**：  
| 欄位名稱 | 資料型態 | 目的地 | Copybook | 說明 |
|---------|---------|--------|----------|------|
| ERRMSGO | PIC X(78) | BMS Map | COTRN02.CPY | 錯誤訊息顯示 |
| TRNNAMEO | PIC X(4) | BMS Map | COTRN02.CPY | 交易代碼顯示 |
| PGMNAMEO | PIC X(8) | BMS Map | COTRN02.CPY | 程式名稱顯示 |
| TITLE01O | PIC X(40) | BMS Map | COTRN02.CPY | 標題一顯示 |
| TITLE02O | PIC X(40) | BMS Map | COTRN02.CPY | 標題二顯示 |
| CURDATEO | PIC X(8) | BMS Map | COTRN02.CPY | 當前日期顯示 |
| CURTIMEO | PIC X(8) | BMS Map | COTRN02.CPY | 當前時間顯示 |

**工作變數**：
| 變數名稱 | 資料型態 | 初始值 | 用途說明 |
|---------|---------|--------|----------|
| WS-PGMNAME | PIC X(8) | 'COTRN02C' | 程式名稱識別 |
| WS-TRANID | PIC X(4) | 'CT02' | 交易代碼識別 |
| WS-MESSAGE | PIC X(80) | SPACES | 訊息暫存區 |
| WS-TRANSACT-FILE | PIC X(8) | 'TRANSACT' | 交易檔案名稱 |
| WS-ACCTDAT-FILE | PIC X(8) | 'ACCTDAT ' | 帳戶檔案名稱 |
| WS-CCXREF-FILE | PIC X(8) | 'CCXREF  ' | 卡號交叉參照檔案名稱 |
| WS-CXACAIX-FILE | PIC X(8) | 'CXACAIX ' | 帳戶交叉參照檔案名稱 |
| WS-ERR-FLG | PIC X(1) | 'N' | 錯誤旗標 (Y/N) |
| WS-RESP-CD | PIC S9(9) COMP | ZEROS | CICS 回應碼 |
| WS-REAS-CD | PIC S9(9) COMP | ZEROS | CICS 原因碼 |
| WS-USR-MODIFIED | PIC X(1) | 'N' | 使用者修改旗標 (Y/N) |
| WS-TRAN-AMT | PIC +99999999.99 | - | 交易金額顯示格式 |
| WS-TRAN-DATE | PIC X(08) | '00/00/00' | 交易日期工作區 |
| WS-ACCT-ID-N | PIC 9(11) | 0 | 帳戶 ID 數值格式 |
| WS-CARD-NUM-N | PIC 9(16) | 0 | 卡號數值格式 |
| WS-TRAN-ID-N | PIC 9(16) | ZEROS | 交易 ID 數值格式 |
| WS-TRAN-AMT-N | PIC S9(9)V99 | ZERO | 交易金額數值格式 |
| WS-TRAN-AMT-E | PIC +99999999.99 | ZEROS | 交易金額編輯格式 |
| WS-DATE-FORMAT | PIC X(10) | 'YYYY-MM-DD' | 日期格式定義 |

**CSUTLDTC 參數結構**：
| 變數名稱 | 資料型態 | 用途說明 |
|---------|---------|----------|
| CSUTLDTC-DATE | PIC X(10) | 待驗證日期 |
| CSUTLDTC-DATE-FORMAT | PIC X(10) | 日期格式 |
| CSUTLDTC-RESULT-SEV-CD | PIC X(4) | 嚴重性代碼 |
| CSUTLDTC-RESULT-MSG-NUM | PIC X(4) | 訊息編號 |
| CSUTLDTC-RESULT-MSG | PIC X(61) | 結果訊息 |

**檔案記錄結構**：
| 檔案名稱 | 記錄結構 | 存取方式 | 用途說明 |
|---------|---------|----------|----------|
| TRANSACT | TRAN-RECORD | RANDOM READ/WRITE | 交易主檔案 |
| CCXREF | CARD-XREF-RECORD | RANDOM READ | 卡號交叉參照檔案 |
| CXACAIX | CARD-XREF-RECORD | RANDOM READ | 帳戶交叉參照檔案 |

**TRANSACT 記錄結構** (來源: CVTRA05Y.CPY)：
| 欄位名稱 | 資料型態 | 說明 |
|---------|---------|------|
| TRAN-ID | PIC X(16) | 交易 ID (主鍵) |
| TRAN-TYPE-CD | PIC X(2) | 交易類型代碼 |
| TRAN-CAT-CD | PIC 9(4) | 交易類別代碼 |
| TRAN-SOURCE | PIC X(10) | 交易來源 |
| TRAN-DESC | PIC X(100) | 交易描述 |
| TRAN-AMT | PIC S9(9)V99 | 交易金額 |
| TRAN-MERCHANT-ID | PIC 9(9) | 商戶 ID |
| TRAN-MERCHANT-NAME | PIC X(50) | 商戶名稱 |
| TRAN-MERCHANT-CITY | PIC X(50) | 商戶城市 |
| TRAN-MERCHANT-ZIP | PIC X(10) | 商戶郵遞區號 |
| TRAN-CARD-NUM | PIC X(16) | 卡號 |
| TRAN-ORIG-TS | PIC X(26) | 原始時間戳記 |
| TRAN-PROC-TS | PIC X(26) | 處理時間戳記 |

---

## 5. 限制條件

**邊界條件**：
| 條件編號 | 條件描述 | 程式碼位置 |
|---------|---------|-----------|
| BC-001 | 帳戶 ID 或卡號必須輸入其一 | 段落: VALIDATE-INPUT-KEY-FIELDS |
| BC-002 | 帳戶 ID 必須為數值格式 | 段落: VALIDATE-INPUT-KEY-FIELDS |
| BC-003 | 卡號必須為數值格式 | 段落: VALIDATE-INPUT-KEY-FIELDS |
| BC-004 | 交易類型代碼必須為數值 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| BC-005 | 交易類別代碼必須為數值 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| BC-006 | 交易金額格式必須為 -99999999.99 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| BC-007 | 原始日期格式必須為 YYYY-MM-DD | 段落: VALIDATE-INPUT-DATA-FIELDS |
| BC-008 | 處理日期格式必須為 YYYY-MM-DD | 段落: VALIDATE-INPUT-DATA-FIELDS |
| BC-009 | 商戶 ID 必須為數值格式 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| BC-010 | 確認欄位限定值 (Y/N) | 段落: PROCESS-ENTER-KEY |
| BC-011 | 所有必填欄位不可為空白 | 段落: VALIDATE-INPUT-DATA-FIELDS |

**錯誤處理**：
| 錯誤情況 | 錯誤訊息 | 處理方式 | 程式碼位置 |
|---------|---------|---------|-----------|
| 帳戶或卡號未輸入 | Account or Card Number must be entered... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-KEY-FIELDS |
| 帳戶 ID 非數值 | Account ID must be Numeric... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-KEY-FIELDS |
| 卡號非數值 | Card Number must be Numeric... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-KEY-FIELDS |
| 帳戶 ID 不存在 | Account ID NOT found... | 停留原畫面顯示錯誤訊息 | 段落: READ-CXACAIX-FILE |
| 卡號不存在 | Card Number NOT found... | 停留原畫面顯示錯誤訊息 | 段落: READ-CCXREF-FILE |
| 交易類型代碼空白 | Type CD can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易類別代碼空白 | Category CD can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易來源空白 | Source can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易描述空白 | Description can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易金額空白 | Amount can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 原始日期空白 | Orig Date can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 處理日期空白 | Proc Date can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 商戶 ID 空白 | Merchant ID can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 商戶名稱空白 | Merchant Name can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 商戶城市空白 | Merchant City can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 商戶郵遞區號空白 | Merchant Zip can NOT be empty... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易類型代碼非數值 | Type CD must be Numeric... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易類別代碼非數值 | Category CD must be Numeric... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 交易金額格式錯誤 | Amount should be in format -99999999.99 | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 原始日期格式錯誤 | Orig Date should be in format YYYY-MM-DD | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 處理日期格式錯誤 | Proc Date should be in format YYYY-MM-DD | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 原始日期無效 | Orig Date - Not a valid date... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 處理日期無效 | Proc Date - Not a valid date... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 商戶 ID 非數值 | Merchant ID must be Numeric... | 停留原畫面顯示錯誤訊息 | 段落: VALIDATE-INPUT-DATA-FIELDS |
| 確認欄位值無效 | Invalid value. Valid values are (Y/N)... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 未確認新增 | Confirm to add this transaction... | 停留原畫面顯示錯誤訊息 | 段落: PROCESS-ENTER-KEY |
| 交易 ID 重複 | Tran ID already exist... | 停留原畫面顯示錯誤訊息 | 段落: WRITE-TRANSACT-FILE |
| 檔案存取失敗 | Unable to Add Transaction... | 停留原畫面顯示錯誤訊息 | 段落: WRITE-TRANSACT-FILE |
| 無效按鍵 | Invalid key pressed... | 停留原畫面顯示錯誤訊息 | 段落: MAIN-PARA |

---

## 6. 系統相依性

| 類型 | 名稱 | 用途 |
|------|------|------|
| Copybook | COCOM01Y.CPY | COMMAREA 結構定義 (程式間資料傳遞) |
| Copybook | COTRN02.CPY | BMS Map 定義 (輸入/輸出畫面欄位) |
| Copybook | COTTL01Y.CPY | 標題資訊定義 (畫面標題格式) |
| Copybook | CSDAT01Y.CPY | 日期時間處理 (系統日期時間取得) |
| Copybook | CSMSG01Y.CPY | 共用訊息定義 (錯誤訊息常數) |
| Copybook | CVTRA05Y.CPY | 交易記錄結構定義 (TRANSACT 檔案記錄) |
| Copybook | CVACT01Y.CPY | 帳戶記錄結構定義 |
| Copybook | CVACT03Y.CPY | 帳戶交叉參照記錄結構定義 |
| Copybook | DFHAID.CPY | CICS AID 鍵定義 (ENTER, PF3, PF4, PF5 等常數) |
| Copybook | DFHBMSCA.CPY | BMS 屬性定義 (UNPROT, FSET 等常數) |
| 檔案 | TRANSACT | 交易主檔案 (READ, write, 隨機存取) |
| 檔案 | CCXREF | 卡號交叉參照檔案 (read, 隨機存取) |
| 檔案 | CXACAIX | 帳戶交叉參照檔案 (read, 隨機存取) |
| 程式 | CSUTLDTC | 日期驗證程式 (CALL 呼叫進行日期格式驗證) |
| BMS Map | COTRN2A | 交易新增畫面定義 (RECEIVE/SEND MAP) |

---

**文件產生日期**: 2024-12-24  
**最後更新日期**: 2024-12-24  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 程式檔案清單  
- COTRN02C.cbl (主程式)
- COTRN02.CPY (BMS Map)
- CVTRA05Y.cpy (交易記錄結構)
- CVTRA07Y.cpy (報表結構)
- CSDAT01Y.cpy (日期時間結構)
- CSUTLDTC.cbl (日期驗證程式)

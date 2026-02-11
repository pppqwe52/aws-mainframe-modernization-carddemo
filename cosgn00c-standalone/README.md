# COSGN00C 獨立測試包

COBOL CICS 登入程式 (交易代碼: CC00) 的獨立抽取包。

## 目錄結構

```
cosgn00c-standalone/
├── cbl/
│   └── COSGN00C.cbl        # 主程式 - 登入畫面處理
├── cpy/
│   ├── COCOM01Y.cpy         # COMMAREA 通訊區定義
│   ├── COTTL01Y.cpy         # 畫面標題定義
│   ├── CSDAT01Y.cpy         # 日期時間工作區
│   ├── CSMSG01Y.cpy         # 共用訊息定義
│   └── CSUSR01Y.cpy         # 使用者安全記錄結構 (USRSEC)
├── cpy-bms/
│   └── COSGN00.CPY          # BMS 生成的畫面 I/O 區 copybook
├── bms/
│   └── COSGN00.bms          # BMS 畫面定義 (登入畫面)
└── README.md
```

## 程式功能

1. 顯示登入畫面，接收使用者 ID 和密碼
2. 讀取 USRSEC 檔案驗證帳密
3. 依使用者類型 (A=管理員/U=一般) 轉向不同選單
4. 支援 PF3 結束交易

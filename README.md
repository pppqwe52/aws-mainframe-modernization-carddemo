# CC00 登入功能現代化

將主機 COBOL 程式 COSGN00C (CC00 交易) 轉換為現代化前後端分離架構的登入系統。

## 專案結構

```
cc00-login-modernization/
├── backend/                 # Spring Boot 後端
│   ├── src/
│   │   ├── main/java/
│   │   └── test/java/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/               # React 前端
│   ├── src/
│   ├── package.json
│   └── Dockerfile
├── database/              # 資料庫初始化腳本
├── docker-compose.yml     # 完整環境
├── docker-compose.dev.yml # 開發環境
└── README.md
```

## 技術棧

### 後端
- Java 17 LTS
- Spring Boot 3.2.x
- Spring Security 6.x + JWT
- PostgreSQL 15+
- Maven 3.9+

### 前端
- React 18.x + TypeScript 5.x
- Material-UI (MUI) v5
- React Router v6
- Vite 5.x

## 快速開始

### 開發環境設置

1. **啟動開發資料庫**
   ```bash
   docker-compose -f docker-compose.dev.yml up -d
   ```

2. **啟動後端**
   ```bash
   cd backend
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```

3. **啟動前端**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

### 使用 Docker Compose

1. **啟動完整環境**
   ```bash
   docker-compose up -d
   ```

2. **查看日誌**
   ```bash
   docker-compose logs -f
   ```

3. **停止環境**
   ```bash
   docker-compose down
   ```

## API 端點

- 後端 API: http://localhost:8080/api
- 前端應用: http://localhost:3000
- 健康檢查: http://localhost:8080/api/actuator/health

## 測試資料

系統預設包含以下測試使用者：

| 使用者ID | 密碼 | 類型 | 說明 |
|---------|------|------|------|
| ADMIN001 | PASSWORD | A | 管理員 |
| USER0001 | PASSWORD | U | 一般使用者 |

## 開發指南

### 後端開發

```bash
cd backend
./mvnw test                    # 執行測試
./mvnw spring-boot:run        # 啟動應用
./mvnw clean package          # 建置應用
```

### 前端開發

```bash
cd frontend
npm run test                  # 執行測試
npm run dev                   # 開發模式
npm run build                 # 建置生產版本
npm run lint                  # 程式碼檢查
```

## 資料庫

### 連線資訊

- **開發環境**: localhost:5432/carddemo_dev
- **測試環境**: localhost:5433/carddemo_dev  
- **生產環境**: localhost:5432/carddemo

### 資料庫遷移

使用 Flyway 進行資料庫版本控制，遷移腳本位於 `backend/src/main/resources/db/migration/`

## 部署

### Docker 部署

```bash
# 建置並啟動所有服務
docker-compose up --build -d

# 僅啟動資料庫（用於本地開發）
docker-compose -f docker-compose.dev.yml up -d
```

## 監控

- 健康檢查: `/actuator/health`
- 應用資訊: `/actuator/info`
- 日誌檔案: `backend/logs/cc00-login.log`

## 安全性

- JWT Token 認證
- CORS 配置
- 輸入驗證
- SQL 注入防護
- XSS 防護

## 授權

本專案為 CardDemo 現代化專案的一部分。
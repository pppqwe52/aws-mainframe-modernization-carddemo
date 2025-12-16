# CardDemo API 文件

## 概述

CardDemo API 提供現代化的 REST API 端點，用於存取 CardDemo 主機應用系統的核心功能。本 API 採用 RESTful 設計原則，使用 JSON 格式進行資料交換，並透過 JWT (JSON Web Token) 進行身分認證。

### 技術棧

- **後端框架**: Spring Boot 3.2.x
- **程式語言**: Java 17
- **安全機制**: Spring Security + JWT
- **資料庫**: PostgreSQL 15
- **API 文件**: SpringDoc OpenAPI 3.0

### 基本資訊

- **Base URL**: `http://localhost:8080/api`
- **API 版本**: 1.0.0
- **內容類型**: `application/json`
- **字元編碼**: UTF-8

### 認證方式

除了登入端點 (`POST /auth/signin`) 外，所有 API 端點都需要在 HTTP Header 中提供 JWT Token：

```
Authorization: Bearer <your-jwt-token>
```

JWT Token 可透過登入 API 取得，有效期限為 24 小時。

---

## API 端點總覽

| 端點 | 方法 | 描述 | 需要認證 | COBOL 對應 |
|------|------|------|----------|-----------|
| `/auth/signin` | POST | 使用者登入 | ❌ | CC00 (COSGN00C) |
| `/auth/signout` | POST | 使用者登出 | ✅ | - |
| `/menu/options` | GET | 取得選單選項 | ✅ | CM00 (COMEN01C) |

---

## 認證 API

### 1. 使用者登入

使用者透過提供使用者ID和密碼進行身分驗證，成功後取得 JWT Token。

**端點**: `POST /auth/signin`

**對應 COBOL**: CC00 交易 (COSGN00C 程式)

**需要認證**: ❌

#### 請求

**Headers**:
```
Content-Type: application/json
```

**Body**:
```json
{
  "userId": "USER0001",
  "password": "PASSWORD"
}
```

**欄位說明**:

| 欄位 | 類型 | 必填 | 長度限制 | 說明 |
|------|------|------|----------|------|
| userId | string | ✅ | 1-8 字元 | 使用者ID，只能包含大寫字母和數字 |
| password | string | ✅ | 1-8 字元 | 使用者密碼 |

**驗證規則**:
- `userId` 不可為空白或純空格
- `password` 不可為空白或純空格
- `userId` 長度不可超過 8 字元
- `password` 長度不可超過 8 字元

#### 回應

**成功回應 (200 OK)**:
```json
{
  "success": true,
  "message": "登入成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJVU0VSMDAwMSIsInVzZXJUeXBlIjoiVSIsImlhdCI6MTcwMjU0MDgwMCwiZXhwIjoxNzAyNjI3MjAwfQ.abc123...",
    "userId": "USER0001",
    "userName": "Regular User",
    "userType": "U"
  },
  "timestamp": "2025-12-14T10:30:00"
}
```

**回應欄位說明**:

| 欄位 | 類型 | 說明 |
|------|------|------|
| success | boolean | 請求是否成功 |
| message | string | 回應訊息 |
| data.token | string | JWT Token，用於後續 API 請求認證 |
| data.userId | string | 使用者ID |
| data.userName | string | 使用者名稱 |
| data.userType | string | 使用者類型 ("A"=管理員, "U"=一般使用者) |
| timestamp | string | 回應時間戳記 (ISO 8601 格式) |

**錯誤回應**:

**400 Bad Request** - 參數驗證失敗:
```json
{
  "success": false,
  "message": "驗證失敗",
  "data": {
    "userId": "使用者ID不可為空",
    "password": "密碼不可為空"
  },
  "timestamp": "2025-12-14T10:30:00"
}
```

**401 Unauthorized** - 認證失敗:
```json
{
  "success": false,
  "message": "使用者ID或密碼錯誤",
  "errorCode": "AUTH_FAILED",
  "timestamp": "2025-12-14T10:30:00"
}
```

**500 Internal Server Error** - 系統錯誤:
```json
{
  "success": false,
  "message": "系統錯誤，請稍後再試",
  "timestamp": "2025-12-14T10:30:00"
}
```

#### 範例

**cURL**:
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER0001",
    "password": "PASSWORD"
  }'
```

**JavaScript (Fetch API)**:
```javascript
const response = await fetch('http://localhost:8080/api/auth/signin', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    userId: 'USER0001',
    password: 'PASSWORD'
  })
});

const result = await response.json();
console.log(result.data.token); // JWT Token
```

**Python (requests)**:
```python
import requests

response = requests.post(
    'http://localhost:8080/api/auth/signin',
    json={
        'userId': 'USER0001',
        'password': 'PASSWORD'
    }
)

result = response.json()
print(result['data']['token'])  # JWT Token
```

---

### 2. 使用者登出

清除使用者的認證狀態。

**端點**: `POST /auth/signout`

**需要認證**: ✅

#### 請求

**Headers**:
```
Content-Type: application/json
Authorization: Bearer <your-jwt-token>
```

**Body**: 無

#### 回應

**成功回應 (200 OK)**:
```json
{
  "success": true,
  "message": "登出成功",
  "data": null,
  "timestamp": "2025-12-14T10:35:00"
}
```

**錯誤回應**:

**401 Unauthorized** - 未認證或 Token 無效:
```json
{
  "success": false,
  "message": "未授權",
  "timestamp": "2025-12-14T10:35:00"
}
```

#### 範例

**cURL**:
```bash
curl -X POST http://localhost:8080/api/auth/signout \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**JavaScript (Fetch API)**:
```javascript
const token = localStorage.getItem('auth-token');

const response = await fetch('http://localhost:8080/api/auth/signout', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  }
});

const result = await response.json();
console.log(result.message); // "登出成功"
```

---

## 選單 API

### 3. 取得選單選項

取得根據使用者權限過濾後的主選單選項清單。

**端點**: `GET /menu/options`

**對應 COBOL**: CM00 交易 (COMEN01C 程式)

**需要認證**: ✅

#### 請求

**Headers**:
```
Authorization: Bearer <your-jwt-token>
```

**Query Parameters**: 無

#### 回應

**成功回應 (200 OK)**:

**管理員使用者 (userType="A")**:
```json
{
  "success": true,
  "message": "取得選單成功",
  "data": [
    {
      "number": 1,
      "name": "Account View",
      "programName": "COACTVWC",
      "requiredUserType": "U",
      "route": "/accounts",
      "isAvailable": true
    },
    {
      "number": 2,
      "name": "Account Update",
      "programName": "COACTUPC",
      "requiredUserType": "U",
      "route": "/accounts/update",
      "isAvailable": true
    },
    {
      "number": 3,
      "name": "Card List",
      "programName": "COCRDLIC",
      "requiredUserType": "U",
      "route": "/cards",
      "isAvailable": true
    },
    {
      "number": 4,
      "name": "Card View",
      "programName": "COCRDSLC",
      "requiredUserType": "U",
      "route": "/cards/view",
      "isAvailable": true
    },
    {
      "number": 5,
      "name": "Card Update",
      "programName": "COCRDUPC",
      "requiredUserType": "U",
      "route": "/cards/update",
      "isAvailable": true
    },
    {
      "number": 6,
      "name": "Transaction List",
      "programName": "COTRN00C",
      "requiredUserType": "U",
      "route": "/transactions",
      "isAvailable": true
    },
    {
      "number": 7,
      "name": "Transaction View",
      "programName": "COTRN01C",
      "requiredUserType": "U",
      "route": "/transactions/view",
      "isAvailable": true
    },
    {
      "number": 8,
      "name": "Transaction Add",
      "programName": "COTRN02C",
      "requiredUserType": "U",
      "route": "/transactions/add",
      "isAvailable": true
    },
    {
      "number": 9,
      "name": "Transaction Report",
      "programName": "CORPT00C",
      "requiredUserType": "U",
      "route": "/reports/transactions",
      "isAvailable": true
    },
    {
      "number": 10,
      "name": "Bill Payment",
      "programName": "COBIL00C",
      "requiredUserType": "U",
      "route": "/bills",
      "isAvailable": true
    },
    {
      "number": 11,
      "name": "Pending Auth",
      "programName": "COPAUS0C",
      "requiredUserType": "U",
      "route": "/auth/pending",
      "isAvailable": true
    }
  ],
  "timestamp": "2025-12-14T10:40:00"
}
```

**一般使用者 (userType="U")**:
```json
{
  "success": true,
  "message": "取得選單成功",
  "data": [
    {
      "number": 1,
      "name": "Account View",
      "programName": "COACTVWC",
      "requiredUserType": "U",
      "route": "/accounts",
      "isAvailable": true
    },
    {
      "number": 2,
      "name": "Account Update",
      "programName": "COACTUPC",
      "requiredUserType": "U",
      "route": "/accounts/update",
      "isAvailable": true
    }
    // ... 其他 "U" 類型的選單選項
  ],
  "timestamp": "2025-12-14T10:40:00"
}
```

**回應欄位說明**:

| 欄位 | 類型 | 說明 |
|------|------|------|
| success | boolean | 請求是否成功 |
| message | string | 回應訊息 |
| data | array | 選單選項陣列 |
| data[].number | integer | 選單選項編號 |
| data[].name | string | 選單選項名稱 |
| data[].programName | string | 對應的 COBOL 程式名稱 |
| data[].requiredUserType | string | 需要的使用者類型 ("A"=管理員, "U"=一般使用者) |
| data[].route | string | 前端路由路徑 |
| data[].isAvailable | boolean | 功能是否已實作 |
| timestamp | string | 回應時間戳記 (ISO 8601 格式) |

**選單過濾邏輯**:
- **管理員 (A)**: 顯示所有選單選項
- **一般使用者 (U)**: 只顯示 `requiredUserType` 為 "U" 的選項

**錯誤回應**:

**401 Unauthorized** - 未認證或 Token 無效:
```json
{
  "success": false,
  "message": "未授權",
  "timestamp": "2025-12-14T10:40:00"
}
```

#### 範例

**cURL**:
```bash
curl -X GET http://localhost:8080/api/menu/options \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**JavaScript (Fetch API)**:
```javascript
const token = localStorage.getItem('auth-token');

const response = await fetch('http://localhost:8080/api/menu/options', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

const result = await response.json();
console.log(result.data); // 選單選項陣列
```

**Python (requests)**:
```python
import requests

token = 'your-jwt-token'

response = requests.get(
    'http://localhost:8080/api/menu/options',
    headers={
        'Authorization': f'Bearer {token}'
    }
)

result = response.json()
print(result['data'])  # 選單選項陣列
```

---

## 統一回應格式

所有 API 端點都使用統一的回應格式 `ApiResponse<T>`：

```typescript
interface ApiResponse<T> {
  success: boolean;      // 請求是否成功
  message: string;       // 回應訊息
  data: T | null;        // 回應資料（泛型）
  errorCode?: string;    // 錯誤代碼（僅在失敗時）
  timestamp: string;     // 回應時間戳記 (ISO 8601)
}
```

### 成功回應範例

```json
{
  "success": true,
  "message": "操作成功",
  "data": { /* 實際資料 */ },
  "timestamp": "2025-12-14T10:30:00"
}
```

### 錯誤回應範例

```json
{
  "success": false,
  "message": "錯誤訊息",
  "errorCode": "ERROR_CODE",
  "timestamp": "2025-12-14T10:30:00"
}
```

---

## HTTP 狀態碼

| 狀態碼 | 說明 | 使用情境 |
|--------|------|----------|
| 200 OK | 請求成功 | 成功處理請求並回傳資料 |
| 400 Bad Request | 請求參數錯誤 | 參數驗證失敗、格式錯誤 |
| 401 Unauthorized | 未授權 | 未提供 Token、Token 無效或過期 |
| 403 Forbidden | 禁止存取 | 權限不足 |
| 404 Not Found | 資源不存在 | 請求的資源不存在 |
| 500 Internal Server Error | 伺服器錯誤 | 系統內部錯誤 |

---

## 錯誤處理

### 常見錯誤代碼

| 錯誤代碼 | 說明 | HTTP 狀態碼 |
|----------|------|-------------|
| AUTH_FAILED | 認證失敗 | 401 |
| INVALID_TOKEN | Token 無效 | 401 |
| TOKEN_EXPIRED | Token 已過期 | 401 |
| VALIDATION_ERROR | 參數驗證錯誤 | 400 |
| PERMISSION_DENIED | 權限不足 | 403 |
| RESOURCE_NOT_FOUND | 資源不存在 | 404 |
| INTERNAL_ERROR | 系統內部錯誤 | 500 |

### 錯誤回應處理建議

1. **檢查 `success` 欄位**: 判斷請求是否成功
2. **讀取 `message` 欄位**: 取得錯誤訊息顯示給使用者
3. **檢查 `errorCode` 欄位**: 根據錯誤代碼進行特定處理
4. **處理 401 錯誤**: 自動清除 Token 並導向登入頁面
5. **記錄錯誤**: 將錯誤資訊記錄到日誌系統

---

## JWT Token 規格

### Token 結構

JWT Token 由三部分組成，以 `.` 分隔：

```
<header>.<payload>.<signature>
```

### Payload 內容

```json
{
  "sub": "USER0001",           // 使用者ID
  "userType": "U",             // 使用者類型 ("A" 或 "U")
  "userName": "Regular User",  // 使用者名稱
  "iat": 1702540800,           // 發行時間 (Unix timestamp)
  "exp": 1702627200            // 過期時間 (Unix timestamp)
}
```

### Token 有效期限

- **有效期限**: 24 小時
- **過期處理**: Token 過期後需要重新登入
- **自動續期**: 目前不支援（未來可能加入）

### Token 使用方式

在所有需要認證的 API 請求中，將 Token 放在 HTTP Header：

```
Authorization: Bearer <your-jwt-token>
```

---

## 資料模型

### UserSecurity (使用者安全資料)

對應 COBOL USRSEC VSAM 檔案和 CSUSR01Y.cpy Copybook

| 欄位 | 類型 | 長度 | 必填 | 說明 | COBOL 對應 |
|------|------|------|------|------|-----------|
| secUsrId | string | 8 | ✅ | 使用者ID | SEC-USR-ID |
| secUsrPwd | string | 8 | ✅ | 密碼 | SEC-USR-PWD |
| secUsrFname | string | 20 | ❌ | 名字 | SEC-USR-FNAME |
| secUsrLname | string | 20 | ❌ | 姓氏 | SEC-USR-LNAME |
| secUsrType | string | 1 | ✅ | 使用者類型 | SEC-USR-TYPE |
| createdAt | datetime | - | ✅ | 建立時間 | - |
| updatedAt | datetime | - | ✅ | 更新時間 | - |

**使用者類型**:
- `A`: 管理員 (Admin)
- `U`: 一般使用者 (User)

---

## 測試資料

### 測試使用者帳號

| 使用者ID | 密碼 | 使用者類型 | 名稱 |
|----------|------|-----------|------|
| ADMIN001 | PASSWORD | A (管理員) | Administrator |
| USER0001 | PASSWORD | U (一般使用者) | Regular User |

---

## 開發工具

### Swagger UI

Swagger UI 提供互動式的 API 文件介面，可以直接在瀏覽器中測試 API。

**存取位置**: http://localhost:8080/api/swagger-ui.html

**功能**:
- 瀏覽所有 API 端點
- 查看請求/回應格式
- 直接測試 API（Try it out）
- 查看範例請求和回應

### OpenAPI JSON

OpenAPI 規格的 JSON 格式文件，可用於產生客戶端 SDK 或匯入到其他工具。

**存取位置**: http://localhost:8080/api/api-docs

---

## 版本歷史

### v1.0.0 (2025-12-14)

**初始版本**:
- ✅ 使用者登入 API (POST /auth/signin)
- ✅ 使用者登出 API (POST /auth/signout)
- ✅ 選單選項 API (GET /menu/options)
- ✅ JWT Token 認證機制
- ✅ 統一 API 回應格式
- ✅ OpenAPI 3.0 文件

---

## 聯絡資訊

- **專案**: CardDemo Modernization
- **團隊**: CardDemo Team
- **Email**: support@carddemo.com
- **文件版本**: 1.0.0
- **最後更新**: 2025-12-14

---

## 附錄

### A. COBOL 程式對應表

| COBOL 程式 | CICS 交易 | REST API 端點 | HTTP 方法 |
|-----------|----------|--------------|----------|
| COSGN00C | CC00 | /auth/signin | POST |
| COMEN01C | CM00 | /menu/options | GET |

### B. 資料庫表格對應

| VSAM 檔案 | PostgreSQL 表格 | 說明 |
|----------|----------------|------|
| USRSEC | user_security | 使用者安全資料 |

### C. 環境變數

| 變數名稱 | 說明 | 預設值 |
|---------|------|--------|
| JWT_SECRET | JWT Token 簽章密鑰 | carddemo-secret-key-for-development-only-change-in-production |
| SPRING_DATASOURCE_URL | 資料庫連線 URL | jdbc:postgresql://localhost:5432/carddemo |
| SPRING_DATASOURCE_USERNAME | 資料庫使用者名稱 | carddemo |
| SPRING_DATASOURCE_PASSWORD | 資料庫密碼 | carddemo123 |

### D. 相關文件

- [部署指南](deployment-guide.md)
- [開發指南](../README.md)
- [資料庫 Schema](../backend/src/main/resources/db/migration/)
- [設計文件](../.kiro/specs/carddemo-modernization/design.md)
- [需求文件](../.kiro/specs/carddemo-modernization/requirements.md)

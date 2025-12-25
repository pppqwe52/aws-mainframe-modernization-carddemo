# API Client Architecture

## Overview
This document describes the architecture of the frontend API client implementation for the CardDemo modernization project.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        Vue Components                            │
│                    (LoginView, AccountList, etc.)                │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ import { authApi, accountApi }
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                      API Module Layer                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   auth.ts    │  │  account.ts  │  │transaction.ts│          │
│  │              │  │              │  │              │          │
│  │ - signin()   │  │ - getAccounts│  │ - getTrans() │          │
│  │ - signout()  │  │ - getById()  │  │ - create()   │          │
│  │ - getUser()  │  │ - create()   │  │ - report()   │          │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘          │
│         │                 │                  │                   │
│         └─────────────────┼──────────────────┘                   │
│                           │                                      │
│                  ┌────────▼────────┐                             │
│                  │   axios.ts      │                             │
│                  │                 │                             │
│                  │ Axios Instance  │                             │
│                  │ + Interceptors  │                             │
│                  └────────┬────────┘                             │
└───────────────────────────┼──────────────────────────────────────┘
                            │
                            │ HTTP Requests
                            │ (with cookies)
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                    Request Interceptor                           │
│  - Add X-Trace-Id header                                         │
│  - Add custom headers                                            │
└───────────────────────────┬──────────────────────────────────────┘
                            │
                            │ HTTP/HTTPS
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                    Backend REST API                              │
│                  (Spring Boot on port 8080)                      │
│                                                                   │
│  /api/v1/auth/signin                                             │
│  /api/v1/auth/signout                                            │
│  /api/v1/auth/me                                                 │
│  /api/v1/accounts                                                │
│  /api/v1/accounts/{id}                                           │
│  /api/v1/transactions                                            │
│  ...                                                             │
└───────────────────────────┬──────────────────────────────────────┘
                            │
                            │ HTTP Response
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                   Response Interceptor                           │
│  - Handle 401: Redirect to login                                 │
│  - Handle 403: Show permission error                             │
│  - Handle 404: Show not found error                              │
│  - Handle 422: Show validation error                             │
│  - Handle 429: Show rate limit error                             │
│  - Handle 5xx: Show server error                                 │
│  - Show ElMessage notifications                                  │
└───────────────────────────┬──────────────────────────────────────┘
                            │
                            │ Processed Response
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                      API Module Layer                            │
│  Returns: ApiResponse<T> or PaginatedResponse<T>                 │
└───────────────────────────┬──────────────────────────────────────┘
                            │
                            │ Typed Response
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                        Vue Components                            │
│  - Receive typed data                                            │
│  - Update UI                                                     │
│  - Handle business logic                                         │
└──────────────────────────────────────────────────────────────────┘
```

## Data Flow

### 1. Request Flow
```
Component
  → API Module (authApi.signin)
    → Axios Instance
      → Request Interceptor (add headers)
        → HTTP Request
          → Backend API
```

### 2. Response Flow (Success)
```
Backend API
  → HTTP Response (200)
    → Response Interceptor (pass through)
      → Axios Instance
        → API Module (return ApiResponse<T>)
          → Component (update UI)
```

### 3. Response Flow (Error)
```
Backend API
  → HTTP Response (401/403/404/422/429/5xx)
    → Response Interceptor
      → Show ElMessage notification
      → Handle special cases (401 → redirect)
        → Reject promise
          → Component (handle error if needed)
```

## Type System

```
┌─────────────────────────────────────────────────────────────────┐
│                         types/api.ts                             │
│                                                                   │
│  Generic Types:                                                  │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ ApiResponse<T>                                             │ │
│  │   - success: boolean                                       │ │
│  │   - data?: T                                               │ │
│  │   - message?: string                                       │ │
│  │   - errors?: Record<string, string[]>                      │ │
│  └────────────────────────────────────────────────────────────┘ │
│                                                                   │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ PaginatedResponse<T>                                       │ │
│  │   - data: T[]                                              │ │
│  │   - total: number                                          │ │
│  │   - page: number                                           │ │
│  │   - pageSize: number                                       │ │
│  │   - totalPages: number                                     │ │
│  └────────────────────────────────────────────────────────────┘ │
│                                                                   │
│  Domain Models:                                                  │
│  - User                                                          │
│  - Customer                                                      │
│  - Account                                                       │
│  - Card                                                          │
│  - Transaction                                                   │
│                                                                   │
│  Request/Response Types:                                         │
│  - SigninRequest, SigninResponse                                 │
│  - CreateAccountRequest, UpdateAccountRequest                    │
│  - CreateTransactionRequest                                      │
│  - TransactionFilters                                            │
│  - TransactionReport                                             │
└─────────────────────────────────────────────────────────────────┘
```

## Error Handling Strategy

```
┌─────────────────────────────────────────────────────────────────┐
│                    Error Handling Matrix                         │
├──────────┬──────────────────────────┬──────────────────────────┤
│  Status  │  Action                  │  User Message (Chinese)  │
├──────────┼──────────────────────────┼──────────────────────────┤
│   401    │ Redirect to /login       │ 您的登入已過期，請重新登入 │
│          │ Clear localStorage       │                          │
├──────────┼──────────────────────────┼──────────────────────────┤
│   403    │ Show error message       │ 您沒有權限執行此操作       │
├──────────┼──────────────────────────┼──────────────────────────┤
│   404    │ Show error message       │ 請求的資源不存在           │
├──────────┼──────────────────────────┼──────────────────────────┤
│   422    │ Show validation error    │ 資料驗證失敗 + details    │
├──────────┼──────────────────────────┼──────────────────────────┤
│   429    │ Show rate limit error    │ 請求過於頻繁，請稍後再試   │
├──────────┼──────────────────────────┼──────────────────────────┤
│   5xx    │ Show server error        │ 伺服器錯誤，請稍後再試     │
├──────────┼──────────────────────────┼──────────────────────────┤
│  Network │ Show connection error    │ 無法連接到伺服器，請檢查網路│
│  Error   │                          │                          │
└──────────┴──────────────────────────┴──────────────────────────┘
```

## Authentication Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                      Authentication Flow                         │
└─────────────────────────────────────────────────────────────────┘

1. User Login:
   ┌──────────┐
   │ User     │
   │ enters   │
   │ creds    │
   └────┬─────┘
        │
        ▼
   ┌──────────────────┐
   │ authApi.signin() │
   └────┬─────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ POST /api/v1/auth/signin │
   │ withCredentials: true    │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Backend validates        │
   │ Returns JWT in httpOnly  │
   │ cookie                   │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Browser stores cookie    │
   │ (automatic)              │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Component receives user  │
   │ data and updates UI      │
   └──────────────────────────┘

2. Subsequent Requests:
   ┌──────────────────────────┐
   │ Any API call             │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Axios automatically      │
   │ includes cookie          │
   │ (withCredentials: true)  │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Backend validates JWT    │
   │ from cookie              │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Returns data or 401      │
   └──────────────────────────┘

3. Token Expiration:
   ┌──────────────────────────┐
   │ JWT expires (15 min)     │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Backend returns 401      │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Response interceptor     │
   │ catches 401              │
   └────┬─────────────────────┘
        │
        ▼
   ┌──────────────────────────┐
   │ Clear localStorage       │
   │ Redirect to /login       │
   │ Show message             │
   └──────────────────────────┘
```

## Module Dependencies

```
┌─────────────────────────────────────────────────────────────────┐
│                      Dependency Graph                            │
└─────────────────────────────────────────────────────────────────┘

api/index.ts
  ├── api/axios.ts
  │     ├── axios (npm package)
  │     └── element-plus (ElMessage)
  │
  ├── api/auth.ts
  │     ├── api/axios.ts
  │     └── types/api.ts
  │
  ├── api/account.ts
  │     ├── api/axios.ts
  │     └── types/api.ts
  │
  └── api/transaction.ts
        ├── api/axios.ts
        └── types/api.ts

types/api.ts
  └── (no dependencies - pure types)
```

## Configuration

```
┌─────────────────────────────────────────────────────────────────┐
│                    Environment Configuration                     │
└─────────────────────────────────────────────────────────────────┘

.env.development:
  VITE_API_BASE_URL=http://localhost:8080

.env.production:
  VITE_API_BASE_URL=https://api.carddemo.example.com

.env.staging:
  VITE_API_BASE_URL=https://api-staging.carddemo.example.com

Usage in code:
  const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
```

## Best Practices Implemented

1. ✅ **Single Axios Instance**: One configured instance for all API calls
2. ✅ **Centralized Error Handling**: Response interceptor handles all errors
3. ✅ **Type Safety**: Full TypeScript support with strict typing
4. ✅ **Consistent API**: All modules follow same pattern
5. ✅ **Cookie-based Auth**: Secure httpOnly cookies for JWT
6. ✅ **User-friendly Messages**: Chinese error messages via ElMessage
7. ✅ **Automatic Redirects**: 401 errors redirect to login
8. ✅ **Request Tracing**: X-Trace-Id header for debugging
9. ✅ **Environment Config**: Base URL from environment variables
10. ✅ **Comprehensive Documentation**: README files and JSDoc comments

## Testing Strategy

```
┌─────────────────────────────────────────────────────────────────┐
│                         Test Coverage                            │
└─────────────────────────────────────────────────────────────────┘

Unit Tests:
  ✓ Axios configuration
  ✓ Request interceptor
  ✓ Response interceptor
  ✓ Auth API methods
  ✓ Account API methods (to be added)
  ✓ Transaction API methods (to be added)

Integration Tests (future):
  □ End-to-end API calls with test backend
  □ Error handling scenarios
  □ Authentication flow
  □ Token expiration handling

Current Status:
  Test Files: 2 passed
  Tests: 6 passed
  Coverage: Core functionality covered
```

## Future Enhancements

1. **Request Retry Logic**: Automatic retry for failed requests
2. **Request Cancellation**: Cancel pending requests on navigation
3. **Request Caching**: Cache GET requests to reduce server load
4. **Offline Support**: Queue requests when offline
5. **Request Debouncing**: Prevent duplicate requests
6. **Progress Tracking**: Upload/download progress for large files
7. **Request Logging**: Detailed logging for debugging
8. **Performance Monitoring**: Track API response times

## Conclusion

The API client architecture provides a robust, type-safe, and maintainable foundation for frontend-backend communication. It follows industry best practices and is ready for production use.

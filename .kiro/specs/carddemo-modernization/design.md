# Design Document

## Overview

本設計文件描述 CardDemo 主機應用系統現代化的技術架構，將 COBOL/CICS 程式轉換為基於 Java Spring Boot 和 React 的前後端分離架構。

### 設計目標

1. **功能等價性**：保持與原始 COBOL 程式相同的業務邏輯和使用者體驗
2. **現代化架構**：採用業界標準的微服務和前後端分離架構
3. **可擴展性**：支援水平擴展和雲端原生部署
4. **安全性**：實作現代化的認證授權機制（JWT）
5. **可維護性**：清晰的分層架構和完整的測試覆蓋

### 技術棧選擇

**後端技術棧：**
- Java 17 LTS（長期支援版本）
- Spring Boot 3.2.x（企業級框架）
- Spring Security 6.x + JWT（安全認證）
- Spring Data JPA + Hibernate 6.x（ORM）
- PostgreSQL 15+（關聯式資料庫）
- Maven 3.9+（依賴管理）

**前端技術棧：**
- React 18.x（UI 框架）
- TypeScript 5.x（型別安全）
- Material-UI v5（UI 元件庫）
- Zustand（輕量級狀態管理）
- React Query / TanStack Query（伺服器狀態管理）
- React Router v6（路由管理）
- Vite 5.x（建構工具）

**開發與部署：**
- Docker（容器化）
- GitHub Actions（CI/CD）
- AWS ECS（容器編排）
- AWS RDS PostgreSQL（資料庫服務）
- AWS S3 + CloudFront（靜態資源 CDN）

---

## Architecture

### 整體架構圖

```
┌─────────────────────────────────────────────────────────────┐
│                        使用者瀏覽器                          │
│                    (React + TypeScript)                     │
└────────────────────────┬────────────────────────────────────┘
                         │ HTTPS
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    AWS CloudFront (CDN)                     │
└────────────────────────┬────────────────────────────────────┘
                         │
        ┌────────────────┴────────────────┐
        │                                 │
        ▼                                 ▼
┌──────────────────┐            ┌──────────────────┐
│   AWS S3         │            │   AWS ALB        │
│  (靜態資源)       │            │  (負載平衡)       │
└──────────────────┘            └────────┬─────────┘
                                         │
                                         ▼
                              ┌──────────────────────┐
                              │   AWS ECS (Fargate)  │
                              │  Spring Boot Backend │
                              └──────────┬───────────┘
                                         │
                                         ▼
                              ┌──────────────────────┐
                              │   AWS RDS            │
                              │   PostgreSQL 15      │
                              └──────────────────────┘
```

### 後端分層架構

```
┌─────────────────────────────────────────────────────────┐
│                    Controller Layer                     │
│  - AuthController (POST /api/auth/signin, /signout)    │
│  - MenuController (GET /api/menu/options)              │
│  - 處理 HTTP 請求/回應、參數驗證、錯誤處理                │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                     Service Layer                       │
│  - AuthenticationService (登入驗證、JWT 產生)           │
│  - MenuService (選單選項管理、權限檢查)                  │
│  - 業務邏輯實作、交易管理、例外處理                       │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                   Repository Layer                      │
│  - UserSecurityRepository (使用者查詢)                  │
│  - Spring Data JPA 介面、自動查詢生成                   │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                     Entity Layer                        │
│  - UserSecurity (對應 USRSEC VSAM 檔案)                │
│  - JPA 實體、資料庫映射、關聯關係                        │
└─────────────────────────────────────────────────────────┘
```


### 前端架構

```
src/
├── components/              # 可重用元件
│   ├── ui/                 # 基礎 UI 元件
│   │   ├── Button.tsx
│   │   ├── TextField.tsx
│   │   └── Alert.tsx
│   ├── forms/              # 表單元件
│   │   └── SigninForm.tsx
│   └── layout/             # 版面元件
│       ├── AppLayout.tsx
│       └── Header.tsx
├── pages/                  # 頁面元件
│   ├── SignonPage.tsx      # 登入頁面 (對應 CC00)
│   └── DashboardPage.tsx   # 主控台頁面 (對應 CM00)
├── services/               # API 服務
│   ├── apiClient.ts        # Axios 配置
│   ├── authService.ts      # 認證 API
│   └── menuService.ts      # 選單 API
├── stores/                 # Zustand 狀態管理
│   └── authStore.ts        # 認證狀態
├── hooks/                  # 自定義 Hooks
│   ├── useAuth.ts          # 認證相關 Hook
│   └── useMenu.ts          # 選單相關 Hook
├── types/                  # TypeScript 型別
│   ├── auth.ts
│   └── menu.ts
├── theme/                  # 設計系統
│   ├── designTokens.ts     # Figma Design Tokens
│   └── muiTheme.ts         # Material-UI 主題
└── utils/                  # 工具函數
    ├── validation.ts
    └── formatting.ts
```

### COBOL 到現代架構對應

| COBOL 概念 | 後端對應 | 前端對應 | 說明 |
|-----------|---------|---------|------|
| COSGN00C 程式 | AuthenticationService | SignonPage.tsx | 登入驗證邏輯 |
| COMEN01C 程式 | MenuService | DashboardPage.tsx | 主選單邏輯 |
| CC00 交易 | POST /api/auth/signin | /signin 路由 | 登入端點 |
| CM00 交易 | GET /api/menu/options | /dashboard 路由 | 選單端點 |
| USRSEC 檔案 | user_security 表格 | - | 使用者資料 |
| SEC-USER-DATA | UserSecurity Entity | User 介面 | 使用者記錄 |
| COMMAREA | JWT Token Payload | authStore | 程式間通訊 |
| BMS Map COSGN0A | - | SigninForm 元件 | 登入畫面 |
| BMS Map COMEN1A | - | MenuList 元件 | 選單畫面 |
| XCTL PROGRAM | Service 方法呼叫 | navigate() | 程式轉向 |
| EXEC CICS READ | Repository.findById() | API 呼叫 | 檔案讀取 |

---

## Components and Interfaces

### 後端元件

#### 1. Entity 層

**UserSecurity Entity**
```java
@Entity
@Table(name = "user_security")
public class UserSecurity {
    @Id
    @Column(name = "sec_usr_id", length = 8)
    private String secUsrId;           // 對應 SEC-USR-ID
    
    @Column(name = "sec_usr_pwd", length = 8, nullable = false)
    private String secUsrPwd;          // 對應 SEC-USR-PWD
    
    @Column(name = "sec_usr_fname", length = 20)
    private String secUsrFname;        // 對應 SEC-USR-FNAME
    
    @Column(name = "sec_usr_lname", length = 20)
    private String secUsrLname;        // 對應 SEC-USR-LNAME
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sec_usr_type", length = 1)
    private UserType secUsrType;       // 對應 SEC-USR-TYPE (A/U)
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum UserType {
        A,  // Admin
        U   // User
    }
}
```

#### 2. Repository 層

**UserSecurityRepository**
```java
@Repository
public interface UserSecurityRepository extends JpaRepository<UserSecurity, String> {
    // 對應 COBOL: READ FILE('USRSEC') INTO(SEC-USER-DATA)
    Optional<UserSecurity> findBySecUsrIdAndSecUsrPwd(String userId, String password);
    
    // 檢查使用者是否存在
    boolean existsBySecUsrId(String userId);
    
    // 依使用者類型查詢
    List<UserSecurity> findBySecUsrTypeOrderBySecUsrId(UserType userType);
}
```

#### 3. Service 層

**AuthenticationService**
```java
@Service
@Transactional
public class AuthenticationService {
    private final UserSecurityRepository userSecurityRepository;
    private final JwtTokenProvider jwtTokenProvider;
    
    // 對應 COBOL PROCESS-ENTER-KEY 段落
    public SigninResponseDto signin(SigninRequestDto request) {
        // 1. 驗證必填欄位 (對應 COBOL 空白檢查)
        validateSigninRequest(request);
        
        // 2. 讀取使用者資料 (對應 READ-USER-SEC-FILE)
        UserSecurity user = userSecurityRepository
            .findBySecUsrIdAndSecUsrPwd(request.getUserId(), request.getPassword())
            .orElseThrow(() -> new AuthenticationException("使用者ID或密碼錯誤"));
        
        // 3. 驗證使用者類型 (對應 SEC-USR-TYPE 檢查)
        if (user.getSecUsrType() != UserType.A && user.getSecUsrType() != UserType.U) {
            throw new AuthenticationException("使用者狀態異常");
        }
        
        // 4. 產生 JWT Token (取代 COMMAREA)
        String token = jwtTokenProvider.generateToken(
            user.getSecUsrId(), 
            user.getSecUsrType().name()
        );
        
        // 5. 回傳登入結果
        return SigninResponseDto.builder()
            .token(token)
            .userId(user.getSecUsrId())
            .userName(user.getSecUsrFname())
            .userType(user.getSecUsrType().name())
            .build();
    }
    
    public void signout(String userId) {
        // 登出邏輯（可實作 Token 黑名單）
    }
}
```

**MenuService**
```java
@Service
public class MenuService {
    // 對應 COMEN02Y.cpy 選單選項定義
    private static final List<MenuOption> MENU_OPTIONS = Arrays.asList(
        new MenuOption(1, "Account View", "COACTVWC", "U"),
        new MenuOption(2, "Account Update", "COACTUPC", "U"),
        new MenuOption(3, "Card List", "COCRDLIC", "U"),
        new MenuOption(4, "Card View", "COCRDSLC", "U"),
        new MenuOption(5, "Card Update", "COCRDUPC", "U"),
        new MenuOption(6, "Transaction List", "COTRN00C", "U"),
        new MenuOption(7, "Transaction View", "COTRN01C", "U"),
        new MenuOption(8, "Transaction Add", "COTRN02C", "U"),
        new MenuOption(9, "Transaction Report", "CORPT00C", "U"),
        new MenuOption(10, "Bill Payment", "COBIL00C", "U"),
        new MenuOption(11, "Pending Auth", "COPAUS0C", "U")
    );
    
    // 對應 COBOL BUILD-MENU-OPTIONS 段落
    public List<MenuOptionDto> getMenuOptions(String userType) {
        return MENU_OPTIONS.stream()
            .filter(option -> "A".equals(userType) || "U".equals(option.getRequiredUserType()))
            .map(this::toDto)
            .collect(Collectors.toList());
    }
    
    // 對應 COBOL 權限檢查邏輯
    public boolean hasAccess(String userType, int optionNumber) {
        return MENU_OPTIONS.stream()
            .filter(opt -> opt.getNumber() == optionNumber)
            .findFirst()
            .map(opt -> "A".equals(userType) || "U".equals(opt.getRequiredUserType()))
            .orElse(false);
    }
}
```


#### 4. Controller 層

**AuthController**
```java
@RestController
@RequestMapping("/api/auth")
@Tag(name = "認證", description = "使用者認證相關 API")
public class AuthController {
    private final AuthenticationService authenticationService;
    
    // 對應 CC00 交易
    @PostMapping("/signin")
    @Operation(summary = "使用者登入", description = "對應 COSGN00C 程式")
    public ResponseEntity<ApiResponse<SigninResponseDto>> signin(
            @Valid @RequestBody SigninRequestDto request) {
        try {
            SigninResponseDto response = authenticationService.signin(request);
            return ResponseEntity.ok(ApiResponse.success(response, "登入成功"));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("認證失敗: " + e.getMessage()));
        }
    }
    
    @PostMapping("/signout")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> signout(Authentication authentication) {
        authenticationService.signout(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "登出成功"));
    }
}
```

**MenuController**
```java
@RestController
@RequestMapping("/api/menu")
@Tag(name = "選單", description = "主選單相關 API")
public class MenuController {
    private final MenuService menuService;
    
    // 對應 CM00 交易
    @GetMapping("/options")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "取得選單選項", description = "對應 COMEN01C 程式")
    public ResponseEntity<ApiResponse<List<MenuOptionDto>>> getMenuOptions(
            Authentication authentication) {
        String userType = extractUserType(authentication);
        List<MenuOptionDto> options = menuService.getMenuOptions(userType);
        return ResponseEntity.ok(ApiResponse.success(options, "取得選單成功"));
    }
}
```

#### 5. DTO 類別

**SigninRequestDto**
```java
public class SigninRequestDto {
    @NotBlank(message = "使用者ID不可為空")
    @Size(max = 8, message = "使用者ID不可超過8字元")
    private String userId;
    
    @NotBlank(message = "密碼不可為空")
    @Size(max = 8, message = "密碼不可超過8字元")
    private String password;
}
```

**SigninResponseDto**
```java
public class SigninResponseDto {
    private String token;
    private String userId;
    private String userName;
    private String userType;  // "A" or "U"
}
```

**ApiResponse<T>**
```java
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private String errorCode;
    private LocalDateTime timestamp;
    
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
```

### 前端元件

#### 1. 型別定義

**types/auth.ts**
```typescript
export interface User {
  userId: string;
  userName: string;
  userType: 'A' | 'U';  // Admin | User
}

export interface SigninRequest {
  userId: string;
  password: string;
}

export interface SigninResponse {
  token: string;
  userId: string;
  userName: string;
  userType: 'A' | 'U';
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errorCode?: string;
  timestamp: string;
}
```

**types/menu.ts**
```typescript
export interface MenuOption {
  number: number;
  name: string;
  programName: string;
  requiredUserType: 'A' | 'U';
  route: string;
  isAvailable: boolean;
}
```

#### 2. 狀態管理

**stores/authStore.ts**
```typescript
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
  signin: (credentials: SigninRequest) => Promise<void>;
  signout: () => void;
  clearError: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      isAuthenticated: false,
      isLoading: false,
      error: null,
      
      signin: async (credentials) => {
        set({ isLoading: true, error: null });
        try {
          const response = await authService.signin(credentials);
          set({ 
            user: response.user, 
            isAuthenticated: true,
            isLoading: false
          });
        } catch (error) {
          set({ 
            error: error.message,
            isLoading: false
          });
          throw error;
        }
      },
      
      signout: () => {
        set({ user: null, isAuthenticated: false, error: null });
        authService.signout();
      },
      
      clearError: () => set({ error: null })
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({ 
        user: state.user, 
        isAuthenticated: state.isAuthenticated 
      })
    }
  )
);
```

#### 3. API 服務

**services/apiClient.ts**
```typescript
import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 請求攔截器 - 自動加入 JWT Token
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('auth-token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 回應攔截器 - 處理 401 未授權
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('auth-token');
      window.location.href = '/signin';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

**services/authService.ts**
```typescript
import apiClient from './apiClient';

export const authService = {
  signin: async (credentials: SigninRequest): Promise<SigninResponse> => {
    const response = await apiClient.post<ApiResponse<SigninResponse>>(
      '/auth/signin', 
      credentials
    );
    
    if (response.data.success && response.data.data.token) {
      localStorage.setItem('auth-token', response.data.data.token);
    }
    
    return response.data.data;
  },
  
  signout: async (): Promise<void> => {
    try {
      await apiClient.post('/auth/signout');
    } finally {
      localStorage.removeItem('auth-token');
    }
  }
};
```


#### 4. React Hooks

**hooks/useAuth.ts**
```typescript
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';

export const useSignin = () => {
  const queryClient = useQueryClient();
  const { signin: setAuthState } = useAuthStore();
  
  return useMutation({
    mutationFn: (credentials: SigninRequest) => authService.signin(credentials),
    onSuccess: (data) => {
      setAuthState(data);
      queryClient.invalidateQueries({ queryKey: ['user'] });
    }
  });
};
```

**hooks/useMenu.ts**
```typescript
import { useQuery } from '@tanstack/react-query';
import { menuService } from '@/services/menuService';

export const useMenuOptions = () => {
  const { user } = useAuthStore();
  
  return useQuery({
    queryKey: ['menu-options', user?.userType],
    queryFn: () => menuService.getMenuOptions(),
    enabled: !!user,
    staleTime: 5 * 60 * 1000  // 5 minutes
  });
};
```

#### 5. 頁面元件

**pages/SignonPage.tsx** (對應 COSGN00C)
```typescript
import React from 'react';
import { Card, CardContent, TextField, Button, Box, Typography, Alert } from '@mui/material';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate } from 'react-router-dom';
import { useSignin } from '@/hooks/useAuth';

const signonSchema = z.object({
  userId: z.string()
    .min(1, '請輸入使用者ID')
    .max(8, '使用者ID不可超過8字元')
    .regex(/^[A-Z0-9]+$/, '使用者ID只能包含大寫字母和數字'),
  password: z.string()
    .min(1, '請輸入密碼')
    .max(8, '密碼不可超過8字元')
});

const SignonPage: React.FC = () => {
  const navigate = useNavigate();
  const signinMutation = useSignin();
  
  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(signonSchema)
  });

  const onSubmit = async (data) => {
    try {
      await signinMutation.mutateAsync(data);
      navigate('/dashboard');
    } catch (error) {
      // 錯誤已由 mutation 處理
    }
  };

  return (
    <Container maxWidth="sm">
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <Card sx={{ width: '100%', maxWidth: 400 }}>
          <CardContent sx={{ p: 4 }}>
            <Typography variant="h4" component="h1" gutterBottom align="center" color="primary">
              CardDemo 系統
            </Typography>
            
            {signinMutation.error && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {signinMutation.error.message}
              </Alert>
            )}
            
            <Box component="form" onSubmit={handleSubmit(onSubmit)}>
              <TextField
                {...register('userId')}
                fullWidth
                label="使用者ID"
                error={!!errors.userId}
                helperText={errors.userId?.message}
                margin="normal"
                autoFocus
                inputProps={{ maxLength: 8, style: { textTransform: 'uppercase' } }}
              />
              
              <TextField
                {...register('password')}
                fullWidth
                label="密碼"
                type="password"
                error={!!errors.password}
                helperText={errors.password?.message}
                margin="normal"
                inputProps={{ maxLength: 8 }}
              />
              
              <Button
                type="submit"
                fullWidth
                variant="contained"
                size="large"
                disabled={signinMutation.isPending}
                sx={{ mt: 3 }}
              >
                {signinMutation.isPending ? '登入中...' : '登入'}
              </Button>
            </Box>
          </CardContent>
        </Card>
      </Box>
    </Container>
  );
};
```

**pages/DashboardPage.tsx** (對應 COMEN01C)
```typescript
import React from 'react';
import { Box, Typography, List, ListItem, ListItemButton, ListItemText, Paper } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useMenuOptions } from '@/hooks/useMenu';
import { useAuthStore } from '@/stores/authStore';

const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const { data: menuOptions, isLoading } = useMenuOptions();

  const handleMenuClick = (option: MenuOption) => {
    if (!option.isAvailable) {
      // 顯示「即將推出」訊息
      return;
    }
    navigate(option.route);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" gutterBottom>
        主選單
      </Typography>
      
      <Typography variant="subtitle1" color="text.secondary" gutterBottom>
        歡迎, {user?.userName} ({user?.userType === 'A' ? '管理員' : '一般使用者'})
      </Typography>
      
      <Paper sx={{ mt: 3 }}>
        <List>
          {menuOptions?.map((option) => (
            <ListItem key={option.number} disablePadding>
              <ListItemButton 
                onClick={() => handleMenuClick(option)}
                disabled={!option.isAvailable}
              >
                <ListItemText 
                  primary={`${option.number}. ${option.name}`}
                  secondary={!option.isAvailable ? '即將推出' : ''}
                />
              </ListItemButton>
            </ListItem>
          ))}
        </List>
      </Paper>
    </Box>
  );
};
```

---

## Data Models

### 資料庫 Schema

#### user_security 表格
對應 COBOL USRSEC VSAM 檔案和 CSUSR01Y.cpy Copybook

```sql
CREATE TABLE user_security (
    sec_usr_id VARCHAR(8) PRIMARY KEY,           -- 使用者ID (對應 SEC-USR-ID)
    sec_usr_pwd VARCHAR(8) NOT NULL,             -- 密碼 (對應 SEC-USR-PWD)
    sec_usr_fname VARCHAR(20),                   -- 名字 (對應 SEC-USR-FNAME)
    sec_usr_lname VARCHAR(20),                   -- 姓氏 (對應 SEC-USR-LNAME)
    sec_usr_type CHAR(1) CHECK (sec_usr_type IN ('A', 'U')),  -- 使用者類型
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 索引對應 VSAM AIX
CREATE INDEX idx_user_security_type ON user_security(sec_usr_type);

-- 初始測試資料
INSERT INTO user_security (sec_usr_id, sec_usr_pwd, sec_usr_fname, sec_usr_type) VALUES 
('ADMIN001', 'PASSWORD', 'Administrator', 'A'),
('USER0001', 'PASSWORD', 'Regular User', 'U');
```

### JWT Token Payload
取代 COBOL COMMAREA (COCOM01Y.cpy)

```json
{
  "sub": "USER0001",              // 對應 CDEMO-USER-ID
  "userType": "U",                // 對應 CDEMO-USER-TYPE
  "userName": "Regular User",
  "iat": 1702540800,              // 發行時間
  "exp": 1702627200               // 過期時間 (24小時)
}
```

### API 請求/回應格式

#### POST /api/auth/signin
**Request:**
```json
{
  "userId": "USER0001",
  "password": "PASSWORD"
}
```

**Response (成功):**
```json
{
  "success": true,
  "message": "登入成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "USER0001",
    "userName": "Regular User",
    "userType": "U"
  },
  "timestamp": "2025-12-14T10:30:00"
}
```

**Response (失敗):**
```json
{
  "success": false,
  "message": "使用者ID或密碼錯誤",
  "errorCode": "AUTH_FAILED",
  "timestamp": "2025-12-14T10:30:00"
}
```

#### GET /api/menu/options
**Response:**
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
  ],
  "timestamp": "2025-12-14T10:30:00"
}
```


---

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: 空白輸入驗證
*For any* 登入請求，如果使用者ID或密碼為空白（包含空字串、純空格字串），系統應該拒絕請求並回傳對應的驗證錯誤訊息
**Validates: Requirements 1.2, 1.3**

### Property 2: 無效使用者處理
*For any* 不存在於資料庫的使用者ID，登入請求應該回傳「使用者不存在」錯誤，且不洩漏密碼是否正確的資訊
**Validates: Requirements 1.4**

### Property 3: 密碼驗證一致性
*For any* 存在的使用者，提交錯誤的密碼應該始終回傳「密碼錯誤」訊息，無論密碼內容為何
**Validates: Requirements 1.5**

### Property 4: JWT Token 完整性
*For any* 成功的登入請求，產生的 JWT Token 應該包含正確的使用者ID、使用者類型，且能夠被系統成功驗證
**Validates: Requirements 1.6, 2.3**

### Property 5: 使用者類型導航
*For any* 成功登入的使用者，系統應該根據使用者類型（管理員或一般使用者）導向對應的主控台頁面
**Validates: Requirements 1.7, 1.8**

### Property 6: JWT Token 過期時間
*For any* 產生的 JWT Token，其過期時間應該設定為發行時間後的 24 小時
**Validates: Requirements 2.4**

### Property 7: API 回應格式一致性
*For any* API 端點的回應（無論成功或失敗），都應該符合 ApiResponse<T> 的統一格式，包含 success、message、data、timestamp 欄位
**Validates: Requirements 2.5, 2.6**

### Property 8: 認證狀態清除
*For any* 登出操作，系統應該清除 localStorage 中的 JWT Token 和 Zustand store 中的使用者狀態
**Validates: Requirements 2.8, 4.6**

### Property 9: 即時表單驗證
*For any* 使用者在登入表單的輸入，系統應該即時驗證格式（長度、字元限制）並顯示對應的錯誤提示
**Validates: Requirements 3.2**

### Property 10: 表單提交狀態管理
*For any* 表單驗證失敗的狀態，提交按鈕應該被禁用；在提交過程中，應該顯示載入狀態並防止重複提交
**Validates: Requirements 3.3, 3.4**

### Property 11: Token 自動儲存
*For any* 成功的登入 API 回應，JWT Token 應該自動儲存到 localStorage，且認證狀態應該更新到 Zustand store
**Validates: Requirements 3.5, 3.6**

### Property 12: 錯誤訊息顯示
*For any* API 錯誤回應，前端應該顯示 Material-UI Alert 元件呈現錯誤訊息
**Validates: Requirements 3.7**

### Property 13: 選單權限過濾
*For any* 使用者類型，主選單應該只顯示該使用者有權限存取的選單選項（一般使用者只看到 'U' 選項，管理員看到所有選項）
**Validates: Requirements 4.3, 4.4**

### Property 14: 選單導航正確性
*For any* 可用的選單選項，點擊後應該導向對應的路由；對於未實作的選項，應該顯示「即將推出」訊息
**Validates: Requirements 4.5, 4.7**

### Property 15: 權限檢查
*For any* 一般使用者嘗試存取標記為管理員專用的功能，系統應該阻止存取並顯示「權限不足」錯誤訊息
**Validates: Requirements 4.8**

### Property 16: 資料遷移完整性
*For any* 從 VSAM 遷移到 PostgreSQL 的使用者記錄，所有欄位值應該保持一致，且資料型態應該正確轉換
**Validates: Requirements 5.4**

### Property 17: 自動時間戳記
*For any* 新插入的使用者記錄，created_at 和 updated_at 應該自動設定為當前時間；對於任何更新操作，updated_at 應該自動更新
**Validates: Requirements 5.5, 5.6**

### Property 18: HTTP 攔截器 Token 注入
*For any* 需要認證的 API 請求，HTTP 攔截器應該自動在 Authorization header 加入 Bearer Token
**Validates: Requirements 7.1**

### Property 19: 401 錯誤處理
*For any* API 回應 401 未授權狀態碼，系統應該自動清除認證狀態、移除 Token，並導向登入頁面
**Validates: Requirements 7.2**

### Property 20: HTTP 錯誤狀態處理
*For any* API 回應 403 或 500 錯誤狀態碼，系統應該顯示對應的錯誤訊息（權限不足或伺服器錯誤）
**Validates: Requirements 7.3, 7.4**

### Property 21: 自動重試機制
*For any* 失敗的 API 請求（非 4xx 錯誤），React Query 應該根據配置自動重試，最多重試 3 次
**Validates: Requirements 7.6**

---

## Error Handling

### 後端錯誤處理策略

#### 1. 全域例外處理器
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(
            AuthenticationException ex) {
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error("驗證失敗", errors));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("未預期的錯誤", ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("系統錯誤，請稍後再試"));
    }
}
```

#### 2. 自定義例外類別
```java
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}

public class AuthorizationException extends RuntimeException {
    public AuthorizationException(String message) {
        super(message);
    }
}

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
```

### 前端錯誤處理策略

#### 1. API 錯誤攔截
```typescript
// services/apiClient.ts
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const message = error.response?.data?.message || '發生錯誤';
    
    switch (status) {
      case 401:
        // 清除認證狀態並導向登入頁面
        localStorage.removeItem('auth-token');
        useAuthStore.getState().signout();
        window.location.href = '/signin';
        break;
      case 403:
        // 顯示權限不足錯誤
        toast.error('權限不足');
        break;
      case 500:
        // 顯示伺服器錯誤
        toast.error('伺服器錯誤，請稍後再試');
        break;
      default:
        toast.error(message);
    }
    
    return Promise.reject(error);
  }
);
```

#### 2. React Query 錯誤處理
```typescript
// hooks/useAuth.ts
export const useSignin = () => {
  return useMutation({
    mutationFn: authService.signin,
    onError: (error: AxiosError<ApiResponse<void>>) => {
      const message = error.response?.data?.message || '登入失敗';
      toast.error(message);
    },
    retry: false  // 登入失敗不重試
  });
};
```

#### 3. 錯誤邊界元件
```typescript
// components/ErrorBoundary.tsx
class ErrorBoundary extends React.Component<Props, State> {
  componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error('Error caught by boundary:', error, errorInfo);
    // 可以整合 Sentry 等錯誤追蹤服務
  }
  
  render() {
    if (this.state.hasError) {
      return (
        <Box textAlign="center" p={4}>
          <Typography variant="h5">發生錯誤</Typography>
          <Button onClick={() => window.location.reload()}>
            重新載入
          </Button>
        </Box>
      );
    }
    return this.props.children;
  }
}
```

### 錯誤訊息對應表

| 錯誤情況 | HTTP 狀態碼 | 錯誤訊息 | 對應 COBOL 錯誤 |
|---------|-----------|---------|---------------|
| 使用者ID空白 | 400 | 請輸入使用者ID | USERIDI = SPACES |
| 密碼空白 | 400 | 請輸入密碼 | PASSWDI = SPACES |
| 使用者不存在 | 401 | 使用者不存在 | RESP=13 (NOTFND) |
| 密碼錯誤 | 401 | 密碼錯誤 | SEC-USR-PWD ≠ WS-USER-PWD |
| Token 過期 | 401 | 登入已過期，請重新登入 | - |
| 權限不足 | 403 | 權限不足 | CDEMO-USRTYP-USER check |
| 資料庫錯誤 | 500 | 系統錯誤 | FILE I/O ERROR |
| 網路逾時 | 408 | 請求逾時 | - |


---

## Testing Strategy

### 測試金字塔

```
        ┌─────────────────┐
        │   E2E Tests     │ ← Playwright (10%)
        │   (少量)        │
        ├─────────────────┤
        │ Integration     │ ← Testcontainers + MSW (30%)
        │ Tests (中量)    │
        ├─────────────────┤
        │  Unit Tests     │ ← JUnit + Jest (60%)
        │  (大量)         │
        └─────────────────┘
```

### 後端測試策略

#### 1. 單元測試 (JUnit 5 + Mockito)

**測試範圍：**
- Service 層業務邏輯
- Repository 查詢方法
- DTO 驗證邏輯
- 工具類別方法

**範例：AuthenticationService 單元測試**
```java
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    
    @Mock
    private UserSecurityRepository userSecurityRepository;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @InjectMocks
    private AuthenticationService authenticationService;
    
    @Test
    @DisplayName("Property 4: 成功登入應產生有效的 JWT Token")
    void signin_ValidCredentials_ReturnsValidToken() {
        // Given
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("USER0001")
            .password("PASSWORD")
            .build();
            
        UserSecurity user = UserSecurity.builder()
            .secUsrId("USER0001")
            .secUsrPwd("PASSWORD")
            .secUsrFname("Test User")
            .secUsrType(UserType.U)
            .build();
            
        when(userSecurityRepository.findBySecUsrIdAndSecUsrPwd("USER0001", "PASSWORD"))
            .thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken("USER0001", "U"))
            .thenReturn("mock-jwt-token");
        
        // When
        SigninResponseDto response = authenticationService.signin(request);
        
        // Then
        assertThat(response.getToken()).isEqualTo("mock-jwt-token");
        assertThat(response.getUserId()).isEqualTo("USER0001");
        assertThat(response.getUserType()).isEqualTo("U");
        
        verify(userSecurityRepository).findBySecUsrIdAndSecUsrPwd("USER0001", "PASSWORD");
        verify(jwtTokenProvider).generateToken("USER0001", "U");
    }
    
    @Test
    @DisplayName("Property 2: 不存在的使用者應回傳錯誤")
    void signin_UserNotFound_ThrowsException() {
        // Given
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("INVALID")
            .password("PASSWORD")
            .build();
            
        when(userSecurityRepository.findBySecUsrIdAndSecUsrPwd("INVALID", "PASSWORD"))
            .thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> authenticationService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("使用者ID或密碼錯誤");
    }
}
```

#### 2. 整合測試 (Spring Boot Test + Testcontainers)

**測試範圍：**
- Controller 層 API 端點
- 資料庫整合
- JWT 認證流程
- 完整的請求/回應週期

**範例：AuthController 整合測試**
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
class AuthControllerIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
        .withDatabaseName("carddemo_test")
        .withUsername("test")
        .withPassword("test");
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private UserSecurityRepository userSecurityRepository;
    
    @BeforeEach
    void setUp() {
        // 準備測試資料
        UserSecurity user = UserSecurity.builder()
            .secUsrId("USER0001")
            .secUsrPwd("PASSWORD")
            .secUsrFname("Test User")
            .secUsrType(UserType.U)
            .build();
        userSecurityRepository.save(user);
    }
    
    @Test
    @DisplayName("Property 7: API 回應應符合統一格式")
    void signin_ValidCredentials_ReturnsStandardApiResponse() {
        // Given
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("USER0001")
            .password("PASSWORD")
            .build();
        
        // When
        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
            "/api/auth/signin", 
            request, 
            ApiResponse.class
        );
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().isSuccess()).isTrue();
        assertThat(response.getBody().getMessage()).isEqualTo("登入成功");
        assertThat(response.getBody().getData()).isNotNull();
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }
}
```

### 前端測試策略

#### 1. 單元測試 (Jest + React Testing Library)

**測試範圍：**
- React 元件渲染
- 使用者互動
- 狀態管理邏輯
- 工具函數

**範例：SignonPage 單元測試**
```typescript
// pages/SignonPage.test.tsx
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { BrowserRouter } from 'react-router-dom';
import SignonPage from './SignonPage';
import { authService } from '@/services/authService';

jest.mock('@/services/authService');

describe('SignonPage', () => {
  const queryClient = new QueryClient();
  
  const renderComponent = () => {
    return render(
      <QueryClientProvider client={queryClient}>
        <BrowserRouter>
          <SignonPage />
        </BrowserRouter>
      </QueryClientProvider>
    );
  };
  
  test('Property 1: 應顯示使用者ID和密碼輸入欄位', () => {
    renderComponent();
    
    expect(screen.getByLabelText(/使用者ID/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/密碼/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /登入/i })).toBeInTheDocument();
  });
  
  test('Property 9: 空白使用者ID應顯示驗證錯誤', async () => {
    renderComponent();
    
    const submitButton = screen.getByRole('button', { name: /登入/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/請輸入使用者ID/i)).toBeInTheDocument();
    });
  });
  
  test('Property 11: 成功登入應儲存 Token 並導向主控台', async () => {
    const mockSignin = authService.signin as jest.Mock;
    mockSignin.mockResolvedValue({
      token: 'mock-token',
      userId: 'USER0001',
      userName: 'Test User',
      userType: 'U'
    });
    
    renderComponent();
    
    fireEvent.change(screen.getByLabelText(/使用者ID/i), {
      target: { value: 'USER0001' }
    });
    fireEvent.change(screen.getByLabelText(/密碼/i), {
      target: { value: 'PASSWORD' }
    });
    fireEvent.click(screen.getByRole('button', { name: /登入/i }));
    
    await waitFor(() => {
      expect(localStorage.getItem('auth-token')).toBe('mock-token');
    });
  });
});
```

#### 2. 整合測試 (MSW - Mock Service Worker)

**測試範圍：**
- API 整合
- 錯誤處理
- 載入狀態
- 完整的使用者流程

**範例：API 整合測試**
```typescript
// tests/integration/auth.test.tsx
import { rest } from 'msw';
import { setupServer } from 'msw/node';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';

const server = setupServer(
  rest.post('/api/auth/signin', (req, res, ctx) => {
    const { userId, password } = req.body;
    
    if (userId === 'USER0001' && password === 'PASSWORD') {
      return res(
        ctx.json({
          success: true,
          message: '登入成功',
          data: {
            token: 'mock-token',
            userId: 'USER0001',
            userName: 'Test User',
            userType: 'U'
          }
        })
      );
    }
    
    return res(
      ctx.status(401),
      ctx.json({
        success: false,
        message: '使用者ID或密碼錯誤'
      })
    );
  })
);

beforeAll(() => server.listen());
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

test('Property 12: API 錯誤應顯示 Alert 元件', async () => {
  renderComponent();
  
  fireEvent.change(screen.getByLabelText(/使用者ID/i), {
    target: { value: 'INVALID' }
  });
  fireEvent.change(screen.getByLabelText(/密碼/i), {
    target: { value: 'WRONG' }
  });
  fireEvent.click(screen.getByRole('button', { name: /登入/i }));
  
  await waitFor(() => {
    expect(screen.getByRole('alert')).toHaveTextContent('使用者ID或密碼錯誤');
  });
});
```

#### 3. E2E 測試 (Playwright)

**測試範圍：**
- 完整的使用者流程
- 跨頁面導航
- 真實的瀏覽器行為
- 視覺回歸測試

**範例：登入流程 E2E 測試**
```typescript
// e2e/signin.spec.ts
import { test, expect } from '@playwright/test';

test.describe('使用者登入流程', () => {
  test('Property 5: 一般使用者登入後應導向主控台', async ({ page }) => {
    await page.goto('/signin');
    
    // 填寫登入表單
    await page.fill('[data-testid="userId"]', 'USER0001');
    await page.fill('[data-testid="password"]', 'PASSWORD');
    
    // 點擊登入按鈕
    await page.click('[data-testid="signin-button"]');
    
    // 驗證導向主控台
    await expect(page).toHaveURL('/dashboard');
    await expect(page.locator('h4')).toContainText('主選單');
  });
  
  test('Property 2: 錯誤的登入資訊應顯示錯誤訊息', async ({ page }) => {
    await page.goto('/signin');
    
    await page.fill('[data-testid="userId"]', 'INVALID');
    await page.fill('[data-testid="password"]', 'WRONG');
    await page.click('[data-testid="signin-button"]');
    
    // 驗證錯誤訊息
    await expect(page.locator('[role="alert"]')).toContainText('使用者ID或密碼錯誤');
    
    // 驗證停留在登入頁面
    await expect(page).toHaveURL('/signin');
  });
  
  test('Property 13: 主選單應根據使用者權限顯示選項', async ({ page }) => {
    // 以一般使用者登入
    await page.goto('/signin');
    await page.fill('[data-testid="userId"]', 'USER0001');
    await page.fill('[data-testid="password"]', 'PASSWORD');
    await page.click('[data-testid="signin-button"]');
    
    await page.waitForURL('/dashboard');
    
    // 驗證只顯示一般使用者選項
    const menuItems = await page.locator('[role="listitem"]').count();
    expect(menuItems).toBeGreaterThan(0);
    
    // 驗證不顯示管理員專用選項
    await expect(page.locator('text=Admin Only')).not.toBeVisible();
  });
});
```

### Property-Based Testing

針對關鍵的 correctness properties，我們將使用 property-based testing 框架：

**後端：jqwik (Java)**
```java
@Property
@Label("Property 17: 自動時間戳記應正確設定")
void autoTimestamps_ShouldBeSetCorrectly(@ForAll @StringLength(min = 1, max = 8) String userId) {
    // Given
    UserSecurity user = UserSecurity.builder()
        .secUsrId(userId)
        .secUsrPwd("PASSWORD")
        .secUsrFname("Test")
        .secUsrType(UserType.U)
        .build();
    
    LocalDateTime beforeSave = LocalDateTime.now();
    
    // When
    UserSecurity saved = userSecurityRepository.save(user);
    
    LocalDateTime afterSave = LocalDateTime.now();
    
    // Then
    assertThat(saved.getCreatedAt()).isBetween(beforeSave, afterSave);
    assertThat(saved.getUpdatedAt()).isBetween(beforeSave, afterSave);
}
```

**前端：fast-check (TypeScript)**
```typescript
import fc from 'fast-check';

test('Property 1: 任何空白輸入都應該被驗證拒絕', () => {
  fc.assert(
    fc.property(
      fc.string().filter(s => s.trim() === ''),  // 生成空白字串
      (emptyString) => {
        const result = signonSchema.safeParse({
          userId: emptyString,
          password: 'PASSWORD'
        });
        
        expect(result.success).toBe(false);
      }
    ),
    { numRuns: 100 }
  );
});
```

### 測試覆蓋率目標

- **後端程式碼覆蓋率**：≥ 80%
  - Service 層：≥ 90%
  - Controller 層：≥ 80%
  - Repository 層：≥ 70%
  
- **前端程式碼覆蓋率**：≥ 80%
  - 元件：≥ 85%
  - Hooks：≥ 90%
  - Services：≥ 85%
  - Utils：≥ 90%

### CI/CD 測試流程

```yaml
# .github/workflows/ci.yml
name: CI Pipeline

on: [push, pull_request]

jobs:
  backend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run Unit Tests
        run: ./mvnw test
      - name: Run Integration Tests
        run: ./mvnw verify -P integration-tests
      - name: Upload Coverage
        uses: codecov/codecov-action@v3
  
  frontend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '18'
      - name: Install Dependencies
        run: npm ci
      - name: Run Unit Tests
        run: npm run test:coverage
      - name: Run E2E Tests
        run: npm run test:e2e
      - name: Upload Coverage
        uses: codecov/codecov-action@v3
```

---

**文件產生日期**: 2025-12-14  
**最後更新日期**: 2025-12-14  
**版本**: 1.0.0  
**作者**: CardDemo Modernization Team

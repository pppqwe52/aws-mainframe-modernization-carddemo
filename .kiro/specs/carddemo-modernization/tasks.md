# Implementation Plan

## 專案結構設定

- [x] 1. 建立專案基礎結構
  - 建立 `4_transform_code/` 根目錄
  - 建立後端專案目錄結構 `backend/`
  - 建立前端專案目錄結構 `frontend/`
  - 建立設計系統目錄 `design-system/`
  - 建立文件目錄 `docs/`
  - _Requirements: 所有需求_

- [x] 2. 設定後端專案 (Spring Boot)
  - 建立 Maven `pom.xml` 配置檔案（Java 17, Spring Boot 3.2.x）
  - 配置 Spring Data JPA、PostgreSQL、Spring Security 依賴
  - 建立 `application.yml` 配置檔案（開發環境）
  - 建立 `application-prod.yml` 配置檔案（生產環境）
  - 建立主應用程式類別 `CardDemoApplication.java`
  - _Requirements: 2.1, 5.7, 9.1_

- [x] 3. 設定前端專案 (React + Vite)
  - 建立 `package.json` 配置檔案
  - 配置 Vite、React 18、TypeScript 5、Material-UI v5 依賴
  - 建立 `vite.config.ts` 配置檔案
  - 建立 `tsconfig.json` TypeScript 配置
  - 建立 `.env.development` 和 `.env.production` 環境變數檔案
  - 建立主應用程式入口 `main.tsx` 和 `App.tsx`
  - _Requirements: 3.1, 7.7, 7.8_

## 資料庫層實作

- [x] 4. 資料庫 Schema 與遷移
- [x] 4.1 建立 Flyway 資料庫遷移腳本
  - 建立 `V1__Initial_Schema.sql`（user_security 表格結構）
  - 建立索引（sec_usr_type）
  - _Requirements: 5.1, 5.2, 5.3_

- [x] 4.2 建立測試資料遷移腳本
  - 建立 `V2__Sample_Data.sql`（插入測試使用者資料）
  - 插入 ADMIN001 和 USER0001 測試帳號
  - _Requirements: 5.4_

- [ ]* 4.3 撰寫資料庫遷移測試
  - **Property 17: 自動時間戳記**
  - **Validates: Requirements 5.5, 5.6**

## 後端核心功能實作

- [x] 5. 實作 Entity 層
- [x] 5.1 建立 UserSecurity Entity
  - 建立 `entity/UserSecurity.java`
  - 定義 JPA 註解和欄位映射（對應 USRSEC Copybook）
  - 定義 UserType 列舉（A=Admin, U=User）
  - 配置自動時間戳記（@CreationTimestamp, @UpdateTimestamp）
  - _Requirements: 5.1, 5.2, 5.5, 5.6_

- [ ]* 5.2 撰寫 Entity 單元測試
  - 測試欄位映射正確性
  - 測試自動時間戳記功能
  - _Requirements: 5.5, 5.6_

- [x] 6. 實作 Repository 層
- [x] 6.1 建立 UserSecurityRepository
  - 建立 `repository/UserSecurityRepository.java`
  - 定義查詢方法 `findBySecUsrIdAndSecUsrPwd()`
  - 定義查詢方法 `existsBySecUsrId()`
  - 定義查詢方法 `findBySecUsrTypeOrderBySecUsrId()`
  - _Requirements: 2.2_

- [ ]* 6.2 撰寫 Repository 整合測試
  - 使用 Testcontainers 啟動 PostgreSQL
  - 測試使用者查詢功能
  - **Property 2: 無效使用者處理**
  - **Validates: Requirements 1.4, 2.2**


- [x] 7. 實作 DTO 類別
- [x] 7.1 建立認證相關 DTO
  - 建立 `dto/SigninRequestDto.java`（使用者ID、密碼）
  - 建立 `dto/SigninResponseDto.java`（Token、使用者資訊）
  - 加入 Bean Validation 註解（@NotBlank, @Size）
  - _Requirements: 1.1, 1.9, 1.10, 2.1_

- [x] 7.2 建立統一 API 回應格式
  - 建立 `dto/ApiResponse.java`（泛型回應包裝類別）
  - 實作 `success()` 和 `error()` 靜態工廠方法
  - _Requirements: 2.5, 2.6_

- [x] 7.3 建立選單相關 DTO
  - 建立 `dto/MenuOptionDto.java`
  - 定義選單選項屬性（編號、名稱、程式名稱、權限）
  - _Requirements: 4.2_

- [ ]* 7.4 撰寫 DTO 驗證測試
  - 測試 Bean Validation 註解
  - **Property 1: 空白輸入驗證**
  - **Validates: Requirements 1.2, 1.3, 2.1**

- [x] 8. 實作 JWT Token 機制
- [x] 8.1 建立 JWT Token Provider
  - 建立 `security/JwtTokenProvider.java`
  - 實作 `generateToken()` 方法（包含使用者ID、類型）
  - 實作 `validateToken()` 方法
  - 實作 `getUserIdFromToken()` 方法
  - 設定 Token 有效期限為 24 小時
  - _Requirements: 1.6, 2.3, 2.4_

- [ ]* 8.2 撰寫 JWT Token 測試
  - **Property 4: JWT Token 完整性**
  - **Property 6: JWT Token 過期時間**
  - **Validates: Requirements 1.6, 2.3, 2.4**

- [x] 9. 實作 Service 層
- [x] 9.1 建立 AuthenticationService
  - 建立 `service/AuthenticationService.java`
  - 實作 `signin()` 方法（對應 COSGN00C 登入邏輯）
  - 實作輸入驗證（空白檢查）
  - 實作使用者查詢和密碼驗證
  - 實作 JWT Token 產生
  - 實作 `signout()` 方法
  - _Requirements: 1.2, 1.3, 1.4, 1.5, 1.6, 2.8_

- [ ]* 9.2 撰寫 AuthenticationService 單元測試
  - Mock UserSecurityRepository 和 JwtTokenProvider
  - **Property 1: 空白輸入驗證**
  - **Property 2: 無效使用者處理**
  - **Property 3: 密碼驗證一致性**
  - **Property 4: JWT Token 完整性**
  - **Validates: Requirements 1.2, 1.3, 1.4, 1.5, 1.6**

- [x] 9.3 建立 MenuService
  - 建立 `service/MenuService.java`
  - 定義選單選項常數（對應 COMEN02Y.cpy）
  - 實作 `getMenuOptions()` 方法（根據使用者類型過濾）
  - 實作 `hasAccess()` 方法（權限檢查）
  - _Requirements: 4.2, 4.3, 4.4, 4.8_

- [ ]* 9.4 撰寫 MenuService 單元測試
  - **Property 13: 選單權限過濾**
  - **Property 15: 權限檢查**
  - **Validates: Requirements 4.3, 4.4, 4.8**

- [x] 10. 實作 Controller 層
- [x] 10.1 建立全域例外處理器
  - 建立 `exception/GlobalExceptionHandler.java`
  - 處理 AuthenticationException（401）
  - 處理 MethodArgumentNotValidException（400）
  - 處理通用 Exception（500）
  - _Requirements: 2.7_

- [x] 10.2 建立 AuthController
  - 建立 `controller/AuthController.java`
  - 實作 POST `/api/auth/signin` 端點（對應 CC00 交易）
  - 實作 POST `/api/auth/signout` 端點
  - 加入 OpenAPI 註解（@Tag, @Operation）
  - _Requirements: 1.1, 1.6, 2.8_

- [ ]* 10.3 撰寫 AuthController 整合測試
  - 使用 TestRestTemplate 測試 API 端點
  - **Property 7: API 回應格式一致性**
  - **Validates: Requirements 2.5, 2.6**

- [x] 10.4 建立 MenuController
  - 建立 `controller/MenuController.java`
  - 實作 GET `/api/menu/options` 端點（對應 CM00 交易）
  - 加入權限檢查 @PreAuthorize
  - _Requirements: 4.2_

- [ ]* 10.5 撰寫 MenuController 整合測試
  - 測試權限過濾邏輯
  - **Property 13: 選單權限過濾**
  - **Validates: Requirements 4.3, 4.4**

- [x] 11. 實作 Spring Security 配置
- [x] 11.1 建立 Security 配置類別
  - 建立 `config/SecurityConfig.java`
  - 配置 JWT 認證過濾器
  - 配置 CORS 設定
  - 配置公開端點（/api/auth/signin）
  - 配置受保護端點（需要認證）
  - _Requirements: 1.6, 7.7, 7.8_

- [x] 11.2 建立 JWT 認證過濾器
  - 建立 `security/JwtAuthenticationFilter.java`
  - 從 HTTP Header 提取 JWT Token
  - 驗證 Token 並設定 SecurityContext
  - _Requirements: 7.1_

- [x] 12. Checkpoint - 確保所有後端測試通過
  - 執行所有單元測試
  - 執行所有整合測試
  - 確認測試覆蓋率 ≥ 80%
  - 如有問題請詢問使用者

## 前端核心功能實作

- [x] 13. 設定設計系統
- [x] 13.1 建立 Figma Design Tokens
  - 建立 `design-system/figma-tokens.json`
  - 定義色彩系統（primary, secondary, semantic, neutral）
  - 定義字體系統（fontFamily, fontSize, fontWeight）
  - 定義間距系統（spacing scale）
  - _Requirements: 6.1, 6.2, 6.3, 6.4_

- [x] 13.2 建立 Material-UI 主題
  - 建立 `frontend/src/theme/designTokens.ts`
  - 建立 `frontend/src/theme/muiTheme.ts`
  - 整合 Figma Design Tokens 到 MUI 主題
  - 配置色彩、字體、間距、元件樣式
  - _Requirements: 6.5, 6.6_

- [x] 14. 實作型別定義
- [x] 14.1 建立認證相關型別
  - 建立 `frontend/src/types/auth.ts`
  - 定義 User, SigninRequest, SigninResponse 介面
  - 定義 ApiResponse<T> 泛型介面
  - _Requirements: 1.1, 1.6_

- [x] 14.2 建立選單相關型別
  - 建立 `frontend/src/types/menu.ts`
  - 定義 MenuOption 介面
  - _Requirements: 4.2_

- [x] 15. 實作 API 服務層
- [x] 15.1 建立 Axios 客戶端
  - 建立 `frontend/src/services/apiClient.ts`
  - 配置 baseURL 和 timeout
  - 實作請求攔截器（自動加入 JWT Token）
  - 實作回應攔截器（處理 401 錯誤）
  - _Requirements: 7.1, 7.2_

- [ ]* 15.2 撰寫 API 攔截器測試
  - **Property 18: HTTP 攔截器 Token 注入**
  - **Property 19: 401 錯誤處理**
  - **Validates: Requirements 7.1, 7.2**

- [x] 15.3 建立認證服務
  - 建立 `frontend/src/services/authService.ts`
  - 實作 `signin()` 方法
  - 實作 `signout()` 方法
  - 實作 Token 儲存到 localStorage
  - _Requirements: 1.6, 2.8, 3.5_

- [x] 15.4 建立選單服務
  - 建立 `frontend/src/services/menuService.ts`
  - 實作 `getMenuOptions()` 方法
  - _Requirements: 4.2_


- [x] 16. 實作狀態管理 (Zustand)
- [x] 16.1 建立認證狀態 Store
  - 建立 `frontend/src/stores/authStore.ts`
  - 定義 AuthState 介面（user, isAuthenticated, isLoading, error）
  - 實作 `signin()` action
  - 實作 `signout()` action
  - 實作 `clearError()` action
  - 配置 persist middleware（儲存到 localStorage）
  - _Requirements: 3.5, 3.6, 4.6_

- [x]* 16.2 撰寫 authStore 測試
  - **Property 8: 認證狀態清除**
  - **Property 11: Token 自動儲存**
  - **Validates: Requirements 2.8, 3.5, 3.6, 4.6**

- [x] 17. 實作 React Hooks
- [x] 17.1 建立認證相關 Hooks
  - 建立 `frontend/src/hooks/useAuth.ts`
  - 實作 `useSignin()` Hook（使用 React Query mutation）
  - 實作 `useSignout()` Hook
  - 整合 authStore 狀態更新
  - _Requirements: 1.6, 2.8_

- [x] 17.2 建立選單相關 Hooks
  - 建立 `frontend/src/hooks/useMenu.ts`
  - 實作 `useMenuOptions()` Hook（使用 React Query）
  - 配置快取策略（staleTime: 5 分鐘）
  - _Requirements: 4.2_

- [ ]* 17.3 撰寫 Hooks 測試
  - 使用 @testing-library/react-hooks
  - **Property 21: 自動重試機制**
  - **Validates: Requirements 7.6**

- [x] 18. 實作表單驗證 (Zod)
- [x] 18.1 建立登入表單驗證 Schema
  - 建立 `frontend/src/utils/validation.ts`
  - 定義 signonSchema（使用者ID、密碼驗證規則）
  - 配置長度限制（max 8 字元）
  - 配置格式驗證（大寫字母和數字）
  - _Requirements: 1.2, 1.3, 1.9, 1.10, 3.2_

- [ ]* 18.2 撰寫驗證 Schema 測試
  - **Property 9: 即時表單驗證**
  - **Validates: Requirements 1.2, 1.3, 3.2**

- [x] 19. 實作登入頁面 (對應 CC00)
- [x] 19.1 建立 SignonPage 元件
  - 建立 `frontend/src/pages/SignonPage.tsx`
  - 使用 Material-UI Card、TextField、Button 元件
  - 整合 React Hook Form + Zod 驗證
  - 整合 useSignin Hook
  - 實作表單提交處理
  - 實作錯誤訊息顯示（Alert 元件）
  - 實作載入狀態（禁用按鈕、顯示載入文字）
  - 成功登入後導向 /dashboard
  - _Requirements: 1.1, 1.2, 1.3, 3.2, 3.3, 3.4, 3.7_

- [ ]* 19.2 撰寫 SignonPage 單元測試
  - 使用 React Testing Library
  - **Property 10: 表單提交狀態管理**
  - **Property 12: 錯誤訊息顯示**
  - **Validates: Requirements 3.3, 3.4, 3.7**

- [x] 19.3 加入無障礙功能
  - 加入適當的 ARIA 標籤
  - 配置鍵盤導航
  - 配置焦點管理
  - _Requirements: 3.9, 3.10_

- [x] 20. 實作主選單頁面 (對應 CM00)
- [x] 20.1 建立 DashboardPage 元件
  - 建立 `frontend/src/pages/DashboardPage.tsx`
  - 使用 Material-UI List、ListItem、Paper 元件
  - 整合 useMenuOptions Hook
  - 顯示使用者資訊（名稱、類型）
  - 實作選單選項點擊處理
  - 實作「即將推出」訊息顯示
  - _Requirements: 4.1, 4.2, 4.5, 4.7, 4.9_

- [ ]* 20.2 撰寫 DashboardPage 單元測試
  - **Property 13: 選單權限過濾**
  - **Property 14: 選單導航正確性**
  - **Validates: Requirements 4.3, 4.4, 4.5, 4.7**

- [x] 20.3 建立 AppLayout 元件
  - 建立 `frontend/src/components/layout/AppLayout.tsx`
  - 實作頁面標題（顯示日期、時間、使用者資訊）
  - 實作登出按鈕
  - _Requirements: 4.6, 4.9_

- [x] 21. 實作路由配置
- [x] 21.1 建立路由配置
  - 建立 `frontend/src/App.tsx` 路由配置
  - 配置 `/signin` 路由（SignonPage）
  - 配置 `/dashboard` 路由（DashboardPage）
  - 實作 ProtectedRoute 元件（檢查認證狀態）
  - 實作未認證時自動導向登入頁面
  - _Requirements: 1.7, 1.8, 4.1_

- [ ]* 21.2 撰寫路由測試
  - **Property 5: 使用者類型導航**
  - **Validates: Requirements 1.7, 1.8**

- [x] 22. 實作錯誤處理
- [x] 22.1 建立 ErrorBoundary 元件
  - 建立 `frontend/src/components/ErrorBoundary.tsx`
  - 捕獲 React 元件錯誤
  - 顯示友善的錯誤訊息
  - 提供重新載入按鈕
  - _Requirements: 7.4_

- [x] 22.2 整合錯誤處理到 API 攔截器
  - 處理 403 錯誤（顯示權限不足）
  - 處理 500 錯誤（顯示伺服器錯誤）
  - 處理網路逾時（顯示逾時訊息）
  - _Requirements: 7.3, 7.4, 7.5_

- [ ]* 22.3 撰寫錯誤處理測試
  - **Property 20: HTTP 錯誤狀態處理**
  - **Validates: Requirements 7.3, 7.4**

- [x] 23. Checkpoint - 確保所有前端測試通過
  - 執行所有單元測試
  - 執行所有整合測試（MSW）
  - 確認測試覆蓋率 ≥ 80%
  - 如有問題請詢問使用者

## 整合測試與 E2E 測試

- [x] 24. 實作 E2E 測試 (Playwright)
- [x] 24.1 設定 Playwright
  - 建立 `frontend/playwright.config.ts`
  - 配置測試瀏覽器（Chromium, Firefox, WebKit）
  - 配置 baseURL 和 timeout
  - _Requirements: 8.4_

- [x] 24.2 撰寫登入流程 E2E 測試
  - 建立 `frontend/e2e/signin.spec.ts`
  - 測試成功登入流程（一般使用者）
  - 測試成功登入流程（管理員）
  - 測試錯誤登入流程（無效使用者、錯誤密碼）
  - **Property 5: 使用者類型導航**
  - **Validates: Requirements 1.4, 1.5, 1.7, 1.8**

- [x] 24.3 撰寫主選單流程 E2E 測試
  - 建立 `frontend/e2e/dashboard.spec.ts`
  - 測試選單權限過濾（一般使用者 vs 管理員）
  - 測試選單導航
  - 測試登出功能
  - **Property 13: 選單權限過濾**
  - **Property 14: 選單導航正確性**
  - **Validates: Requirements 4.3, 4.4, 4.5, 4.6**

## 部署與容器化

- [x] 25. 建立 Docker 配置
- [x] 25.1 建立後端 Dockerfile
  - 建立 `backend/Dockerfile`
  - 使用多階段建構（builder + runtime）
  - 使用 OpenJDK 17 JRE slim 映像檔
  - _Requirements: 9.1_

- [x] 25.2 建立前端 Dockerfile
  - 建立 `frontend/Dockerfile`
  - 使用多階段建構（builder + nginx）
  - 使用 Nginx Alpine 映像檔
  - _Requirements: 9.2_

- [x] 25.3 建立 Docker Compose 配置
  - 建立 `docker-compose.yml`
  - 配置 PostgreSQL 服務
  - 配置後端服務（依賴 PostgreSQL）
  - 配置前端服務
  - 配置網路和 volumes
  - _Requirements: 9.3_

- [x] 25.4 建立 Nginx 配置
  - 建立 `nginx.conf`
  - 配置靜態資源服務
  - 配置 API 反向代理
  - 配置 HTTPS 和安全標頭
  - _Requirements: 7.8_

- [-] 26. 建立 CI/CD 流程
- [ ] 26.1 建立 GitHub Actions 工作流程
  - 建立 `.github/workflows/ci-cd.yml`
  - 配置後端測試 job
  - 配置前端測試 job
  - 配置程式碼品質檢查（SonarQube, ESLint）
  - _Requirements: 8.7, 9.4_

- [x] 26.2 配置自動部署
  - 配置 staging 環境部署（develop 分支）
  - 配置 production 環境部署（main 分支）
  - _Requirements: 9.5_


## 文件與監控

- [x] 27. 建立 API 文件
- [x] 27.1 配置 SpringDoc OpenAPI
  - 在 `pom.xml` 加入 springdoc-openapi 依賴
  - 配置 OpenAPI 資訊（標題、版本、描述）
  - 確保所有 Controller 都有 @Tag 和 @Operation 註解
  - _Requirements: 2.5_

- [x] 27.2 產生 API 文件
  - 建立 `docs/api-documentation.md`
  - 記錄所有 API 端點、請求/回應格式
  - 包含範例請求和回應
  - _Requirements: 2.5_

- [x] 28. 建立元件庫文件
- [x] 28.1 設定 Storybook
  - 安裝 Storybook 7.x
  - 配置 Storybook for React + Vite
  - 整合 Material-UI 主題
  - _Requirements: 6.8_

- [x] 28.2 建立元件 Stories
  - 建立 Button 元件 Story
  - 建立 TextField 元件 Story
  - 建立 Alert 元件 Story
  - 建立 SigninForm 元件 Story
  - _Requirements: 6.8_

- [x] 28.3 產生元件庫文件
  - 建立 `docs/component-library.md`
  - 記錄所有可重用元件的使用方式
  - 包含 props 說明和範例
  - _Requirements: 6.8_

- [ ] 29. 實作監控與日誌
- [ ] 29.1 配置後端監控
  - 配置 Spring Boot Actuator 端點
  - 配置 Micrometer Prometheus 匯出
  - 配置結構化日誌（JSON 格式）
  - _Requirements: 10.1, 10.2, 10.4, 10.6_

- [ ] 29.2 配置前端錯誤追蹤
  - 整合 Sentry（可選）
  - 實作前端錯誤日誌記錄
  - _Requirements: 10.3_

- [ ] 30. 建立部署指南
- [ ] 30.1 撰寫部署文件
  - 建立 `docs/deployment-guide.md`
  - 記錄本地開發環境設定步驟
  - 記錄 Docker 部署步驟
  - 記錄 AWS ECS 部署步驟
  - 記錄環境變數配置
  - _Requirements: 9.1, 9.2, 9.3, 9.5_

- [ ] 30.2 建立故障排除指南
  - 建立 `docs/troubleshooting.md`
  - 記錄常見問題和解決方案
  - 記錄日誌查詢方法
  - _Requirements: 10.5_

- [ ] 31. 建立專案 README
- [ ] 31.1 撰寫 README.md
  - 建立 `4_transform_code/README.md`
  - 專案概述和架構說明
  - 技術棧清單
  - 快速開始指南
  - 開發指南
  - 測試指南
  - 部署指南
  - 貢獻指南
  - _Requirements: 所有需求_

## 最終驗證

- [ ] 32. 完整系統測試
- [ ] 32.1 執行所有測試
  - 執行後端單元測試（mvn test）
  - 執行後端整合測試（mvn verify）
  - 執行前端單元測試（npm run test）
  - 執行前端 E2E 測試（npm run test:e2e）
  - 確認所有測試通過
  - _Requirements: 8.1, 8.2, 8.3, 8.4_

- [ ] 32.2 驗證測試覆蓋率
  - 確認後端測試覆蓋率 ≥ 80%
  - 確認前端測試覆蓋率 ≥ 80%
  - 產生覆蓋率報告
  - _Requirements: 8.5_

- [ ] 32.3 執行程式碼品質檢查
  - 執行 SonarQube 分析（後端）
  - 執行 ESLint 檢查（前端）
  - 執行 Prettier 格式檢查（前端）
  - 修正所有 critical 和 major 問題
  - _Requirements: 8.6, 8.7_

- [ ] 33. 功能驗證
- [ ] 33.1 手動測試登入功能
  - 測試一般使用者登入（USER0001）
  - 測試管理員登入（ADMIN001）
  - 測試無效使用者登入
  - 測試錯誤密碼登入
  - 驗證錯誤訊息正確顯示
  - _Requirements: 1.1-1.10_

- [ ] 33.2 手動測試主選單功能
  - 驗證一般使用者只看到允許的選項
  - 驗證管理員看到所有選項
  - 測試選單導航
  - 測試登出功能
  - _Requirements: 4.1-4.10_

- [ ] 33.3 驗證 COBOL 功能等價性
  - 比對登入流程與 COSGN00C 行為
  - 比對主選單與 COMEN01C 行為
  - 確認所有錯誤訊息與原始 COBOL 一致
  - 確認使用者體驗符合預期
  - _Requirements: 所有需求_

- [ ] 34. 效能測試
- [ ] 34.1 API 效能測試
  - 測試登入 API 回應時間（< 500ms）
  - 測試選單 API 回應時間（< 200ms）
  - 測試並發請求處理能力
  - _Requirements: 9.7_

- [ ] 34.2 前端效能測試
  - 測試首次載入時間
  - 測試頁面切換時間
  - 驗證 Code Splitting 正常運作
  - 驗證 Lazy Loading 正常運作
  - _Requirements: 3.8_

- [ ] 35. 安全性驗證
- [x] 35.1 安全性測試
  - 驗證 JWT Token 正確實作
  - 驗證 CORS 配置正確
  - 驗證輸入驗證防止注入攻擊
  - 驗證 HTTPS 配置（生產環境）
  - 驗證安全標頭配置
  - _Requirements: 1.6, 7.7, 7.8_

- [x] 36. 部署驗證
- [x] 36.1 本地 Docker 部署測試
  - 使用 docker-compose 啟動所有服務
  - 驗證前後端正常通訊
  - 驗證資料庫連線正常
  - 驗證健康檢查端點正常
  - _Requirements: 9.3, 9.8_

- [x] 36.2 AWS 部署測試（可選）
  - 部署到 AWS ECS
  - 驗證 RDS 連線正常
  - 驗證 S3 + CloudFront 靜態資源服務
  - 驗證 ALB 負載平衡正常
  - _Requirements: 9.5, 9.6, 9.7_

- [ ] 37. 最終 Checkpoint - 專案完成驗證
  - 所有測試通過
  - 所有文件完成
  - 程式碼品質符合標準
  - 功能與 COBOL 程式等價
  - 部署成功運行
  - 如有任何問題請詢問使用者

---

**任務總數**: 37 個主要任務，包含 100+ 個子任務  
**預估工作量**: 4-6 週（1-2 位全端工程師）  
**關鍵里程碑**:
1. 後端核心功能完成（任務 1-12）
2. 前端核心功能完成（任務 13-23）
3. 整合測試完成（任務 24）
4. 部署配置完成（任務 25-26）
5. 文件與監控完成（任務 27-31）
6. 最終驗證完成（任務 32-37）

**注意事項**:
- 標記 `*` 的子任務為可選的測試任務，可根據專案需求決定是否實作
- 每個 Checkpoint 任務都需要確保所有測試通過後才能繼續
- 建議按照任務順序執行，確保依賴關係正確
- 遇到問題時請參考設計文件和需求文件

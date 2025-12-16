# Requirements Document

## Introduction

本專案旨在將 CardDemo 主機應用系統的 COBOL 程式現代化，轉換為前後端分離的架構。此階段專注於兩個核心線上交易功能：使用者登入驗證（CC00）和主選單畫面（CM00）。

現代化架構將採用：
- **後端**：Java 17 + Spring Boot 3.2.x + PostgreSQL
- **前端**：React 18 + TypeScript 5 + Material-UI v5
- **設計系統**：基於 Figma 的統一設計語言

## Glossary

- **COBOL Program**: 原始主機 COBOL 應用程式
- **CICS Transaction**: 客戶資訊控制系統交易代碼
- **BMS Map**: 基本映射支援畫面定義
- **VSAM File**: 虛擬儲存存取方法檔案
- **COMMAREA**: CICS 程式間通訊區域
- **REST API**: 表現層狀態轉換應用程式介面
- **JWT**: JSON Web Token 認證機制
- **Entity**: JPA 資料實體類別
- **DTO**: 資料傳輸物件
- **Repository**: Spring Data JPA 資料存取層
- **Service**: 業務邏輯服務層
- **Controller**: REST API 控制器層
- **Component**: React 可重用元件
- **Hook**: React 自定義 Hook
- **Store**: Zustand 狀態管理
- **Design Token**: Figma 設計系統變數

## Requirements

### Requirement 1: 使用者登入驗證功能

**User Story:** 作為系統使用者，我希望能夠透過現代化的 Web 介面登入系統，以便安全地存取 CardDemo 應用功能。

#### Acceptance Criteria

1. WHEN 使用者訪問登入頁面 THEN 系統 SHALL 顯示包含使用者ID和密碼輸入欄位的登入表單
2. WHEN 使用者提交空白的使用者ID THEN 系統 SHALL 顯示錯誤訊息「請輸入使用者ID」並保持在登入頁面
3. WHEN 使用者提交空白的密碼 THEN 系統 SHALL 顯示錯誤訊息「請輸入密碼」並保持在登入頁面
4. WHEN 使用者提交不存在的使用者ID THEN 系統 SHALL 顯示錯誤訊息「使用者不存在」並保持在登入頁面
5. WHEN 使用者提交錯誤的密碼 THEN 系統 SHALL 顯示錯誤訊息「密碼錯誤」並保持在登入頁面
6. WHEN 使用者提交正確的登入資訊 THEN 系統 SHALL 驗證使用者身分並產生 JWT Token
7. WHEN 管理員使用者成功登入 THEN 系統 SHALL 導向管理員主控台頁面
8. WHEN 一般使用者成功登入 THEN 系統 SHALL 導向一般使用者主控台頁面
9. WHEN 使用者ID長度超過8字元 THEN 系統 SHALL 限制輸入並顯示錯誤訊息
10. WHEN 密碼長度超過8字元 THEN 系統 SHALL 限制輸入並顯示錯誤訊息

### Requirement 2: 後端認證服務實作

**User Story:** 作為後端開發者，我希望實作符合 Spring Security 標準的認證服務，以便提供安全的 API 端點。

#### Acceptance Criteria

1. WHEN 後端接收登入請求 THEN 系統 SHALL 驗證請求參數的完整性和格式
2. WHEN 後端查詢使用者資料 THEN 系統 SHALL 從 PostgreSQL user_security 表格讀取使用者記錄
3. WHEN 使用者密碼驗證成功 THEN 系統 SHALL 產生包含使用者ID和類型的 JWT Token
4. WHEN JWT Token 產生 THEN 系統 SHALL 設定 24 小時的有效期限
5. WHEN API 回應成功 THEN 系統 SHALL 回傳統一格式的 ApiResponse 物件
6. WHEN API 回應失敗 THEN 系統 SHALL 回傳包含錯誤訊息的 ApiResponse 物件
7. WHEN 資料庫連線失敗 THEN 系統 SHALL 記錄錯誤日誌並回傳適當的 HTTP 狀態碼
8. WHEN 使用者登出 THEN 系統 SHALL 清除認證狀態

### Requirement 3: 前端登入頁面實作

**User Story:** 作為前端開發者，我希望實作符合設計系統規範的登入頁面，以便提供一致的使用者體驗。

#### Acceptance Criteria

1. WHEN 登入頁面載入 THEN 系統 SHALL 顯示符合 Figma 設計系統的 UI 元件
2. WHEN 使用者輸入資料 THEN 系統 SHALL 即時驗證輸入格式並顯示錯誤提示
3. WHEN 表單驗證失敗 THEN 系統 SHALL 禁用提交按鈕
4. WHEN 使用者提交表單 THEN 系統 SHALL 顯示載入狀態並禁用重複提交
5. WHEN API 回應成功 THEN 系統 SHALL 儲存 JWT Token 到 localStorage
6. WHEN API 回應成功 THEN 系統 SHALL 更新 Zustand 認證狀態
7. WHEN API 回應失敗 THEN 系統 SHALL 顯示 Material-UI Alert 元件呈現錯誤訊息
8. WHEN 頁面在行動裝置顯示 THEN 系統 SHALL 自動調整為響應式佈局
9. WHEN 使用者使用鍵盤導航 THEN 系統 SHALL 提供清晰的焦點指示器
10. WHEN 螢幕閱讀器存取頁面 THEN 系統 SHALL 提供適當的 ARIA 標籤

### Requirement 4: 主選單功能實作

**User Story:** 作為已登入的使用者，我希望看到根據我的權限客製化的主選單，以便快速導航到所需功能。

#### Acceptance Criteria

1. WHEN 使用者成功登入 THEN 系統 SHALL 顯示主選單頁面
2. WHEN 主選單載入 THEN 系統 SHALL 從後端 API 取得可用的選單選項清單
3. WHEN 使用者為一般使用者 THEN 系統 SHALL 只顯示一般使用者可存取的選單選項
4. WHEN 使用者為管理員 THEN 系統 SHALL 顯示所有選單選項包含管理功能
5. WHEN 使用者點擊選單選項 THEN 系統 SHALL 導向對應的功能頁面
6. WHEN 使用者點擊登出按鈕 THEN 系統 SHALL 清除認證狀態並返回登入頁面
7. WHEN 選單選項對應的功能未實作 THEN 系統 SHALL 顯示「即將推出」訊息
8. WHEN 一般使用者嘗試存取管理員功能 THEN 系統 SHALL 顯示「權限不足」錯誤訊息
9. WHEN 主選單顯示 THEN 系統 SHALL 在頁面標題顯示當前日期、時間和使用者資訊
10. WHEN 使用者在主選單停留 THEN 系統 SHALL 定期檢查 JWT Token 有效性

### Requirement 5: 資料庫遷移與整合

**User Story:** 作為資料庫管理員，我希望將 VSAM 檔案資料遷移到 PostgreSQL，以便支援現代化應用架構。

#### Acceptance Criteria

1. WHEN 執行資料庫初始化 THEN 系統 SHALL 建立 user_security 表格結構
2. WHEN 建立 user_security 表格 THEN 系統 SHALL 包含所有必要欄位對應 USRSEC Copybook
3. WHEN 建立表格索引 THEN 系統 SHALL 在 sec_usr_type 欄位建立索引以優化查詢效能
4. WHEN 遷移使用者資料 THEN 系統 SHALL 保持資料完整性和一致性
5. WHEN 插入使用者記錄 THEN 系統 SHALL 自動設定 created_at 和 updated_at 時間戳記
6. WHEN 更新使用者記錄 THEN 系統 SHALL 自動更新 updated_at 時間戳記
7. WHEN 資料庫連線建立 THEN 系統 SHALL 使用 HikariCP 連線池管理連線

### Requirement 6: 設計系統整合

**User Story:** 作為 UI/UX 設計師，我希望建立統一的設計系統，以便確保所有頁面的視覺一致性。

#### Acceptance Criteria

1. WHEN 設計系統建立 THEN 系統 SHALL 定義主要色彩、次要色彩和語意色彩
2. WHEN 設計系統建立 THEN 系統 SHALL 定義字體家族、字重和字級系統
3. WHEN 設計系統建立 THEN 系統 SHALL 定義 8px 基礎的間距系統
4. WHEN 設計系統建立 THEN 系統 SHALL 定義響應式斷點（Mobile、Tablet、Desktop）
5. WHEN 前端應用載入 THEN 系統 SHALL 套用 Material-UI 主題配置
6. WHEN UI 元件渲染 THEN 系統 SHALL 使用設計 Token 定義的樣式變數
7. WHEN 色彩對比檢查 THEN 系統 SHALL 符合 WCAG 2.1 AA 標準（最小對比度 4.5:1）
8. WHEN 建立新元件 THEN 系統 SHALL 遵循 Atomic Design 原則（Atoms、Molecules、Organisms）

### Requirement 7: API 整合與錯誤處理

**User Story:** 作為全端開發者，我希望建立穩健的 API 整合機制，以便處理各種網路和業務邏輯錯誤。

#### Acceptance Criteria

1. WHEN 前端發送 API 請求 THEN 系統 SHALL 自動在 HTTP Header 加入 JWT Token
2. WHEN API 回應 401 未授權 THEN 系統 SHALL 自動清除認證狀態並導向登入頁面
3. WHEN API 回應 403 禁止存取 THEN 系統 SHALL 顯示權限不足錯誤訊息
4. WHEN API 回應 500 伺服器錯誤 THEN 系統 SHALL 顯示通用錯誤訊息並記錄錯誤
5. WHEN 網路請求逾時 THEN 系統 SHALL 顯示逾時錯誤訊息並提供重試選項
6. WHEN API 請求失敗 THEN 系統 SHALL 使用 React Query 的重試機制自動重試
7. WHEN 開發環境執行 THEN 系統 SHALL 使用 Vite Proxy 代理後端 API 請求
8. WHEN 生產環境執行 THEN 系統 SHALL 使用 Nginx 反向代理處理 API 請求

### Requirement 8: 測試覆蓋與品質保證

**User Story:** 作為品質保證工程師，我希望建立完整的測試策略，以便確保程式碼品質和功能正確性。

#### Acceptance Criteria

1. WHEN 後端單元測試執行 THEN 系統 SHALL 使用 JUnit 5 和 Mockito 測試業務邏輯
2. WHEN 後端整合測試執行 THEN 系統 SHALL 使用 Testcontainers 啟動 PostgreSQL 容器
3. WHEN 前端單元測試執行 THEN 系統 SHALL 使用 Jest 和 React Testing Library 測試元件
4. WHEN 前端 E2E 測試執行 THEN 系統 SHALL 使用 Playwright 測試完整使用者流程
5. WHEN 測試覆蓋率計算 THEN 系統 SHALL 達到至少 80% 的程式碼覆蓋率
6. WHEN 程式碼提交 THEN 系統 SHALL 執行 ESLint 和 Prettier 檢查前端程式碼
7. WHEN 程式碼提交 THEN 系統 SHALL 執行 SonarQube 分析後端程式碼品質
8. WHEN CI/CD 流程執行 THEN 系統 SHALL 自動執行所有測試並產生報告

### Requirement 9: 部署與容器化

**User Story:** 作為 DevOps 工程師，我希望建立自動化的部署流程，以便快速且可靠地部署應用程式。

#### Acceptance Criteria

1. WHEN 後端容器化 THEN 系統 SHALL 使用多階段 Dockerfile 建立最小化映像檔
2. WHEN 前端容器化 THEN 系統 SHALL 使用 Nginx Alpine 作為生產環境伺服器
3. WHEN 開發環境啟動 THEN 系統 SHALL 使用 Docker Compose 編排所有服務
4. WHEN 程式碼推送到 main 分支 THEN 系統 SHALL 自動觸發 CI/CD 流程
5. WHEN CI/CD 測試通過 THEN 系統 SHALL 自動部署到 AWS ECS
6. WHEN 部署到生產環境 THEN 系統 SHALL 使用 AWS RDS PostgreSQL 作為資料庫
7. WHEN 前端靜態資源部署 THEN 系統 SHALL 使用 AWS S3 和 CloudFront CDN
8. WHEN 應用程式執行 THEN 系統 SHALL 透過 Spring Boot Actuator 提供健康檢查端點

### Requirement 10: 監控與日誌

**User Story:** 作為系統管理員，我希望建立完整的監控和日誌機制，以便快速診斷和解決問題。

#### Acceptance Criteria

1. WHEN 應用程式執行 THEN 系統 SHALL 記錄所有 API 請求和回應到日誌檔案
2. WHEN 錯誤發生 THEN 系統 SHALL 記錄完整的錯誤堆疊追蹤和上下文資訊
3. WHEN 前端錯誤發生 THEN 系統 SHALL 使用 Sentry 捕獲並回報錯誤
4. WHEN 後端指標收集 THEN 系統 SHALL 透過 Micrometer 匯出 Prometheus 格式指標
5. WHEN 監控儀表板查詢 THEN 系統 SHALL 顯示 API 回應時間、錯誤率和吞吐量
6. WHEN 日誌查詢 THEN 系統 SHALL 提供結構化的 JSON 格式日誌便於搜尋
7. WHEN 效能問題發生 THEN 系統 SHALL 記錄慢查詢和效能瓶頸資訊

---

**文件產生日期**: 2025-12-14  
**最後更新日期**: 2025-12-14  
**分析基準**: CardDemo v1.0.0  
**資料來源**: 01-CC00-online-function-spec.md, 01-CM00-online-function-spec.md

# 步驟四、現代化前後端分離架構轉換

## 任務目標
根據 SA/SD 規格書，將主機 COBOL 程式轉換為現代化前後端分離架構：
- **後端**：Java Spring Boot REST API
- **前端**：React 現代化 UI
- **設計系統**：基於 Figma 統一產品風格

---

## 子規格文件結構

### 4.1 設計系統與 UI/UX 規範
- [4.1 設計系統規範](./4.1_design_system_spec.md)
  - Figma 設計系統整合
  - 現代化 UI 設計原則
  - 從主機畫面到現代 UI 的轉換對應

### 4.2 後端架構轉換
- [4.2 後端架構規範](./4.2_backend_spec.md)
  - Java Spring Boot 技術棧
  - 實體類別、Repository、Service、Controller 設計
  - 資料庫遷移與 AWS RDS 整合

### 4.3 前端架構轉換
- [4.3 前端架構規範](./4.3_frontend_spec.md)
  - React + TypeScript 技術棧
  - 現代化元件設計
  - 狀態管理與 API 整合

### 4.4 整合與部署
- [4.4 整合部署規範](./4.4_integration_spec.md)
  - 前後端整合
  - 配置檔案管理
  - 部署與測試策略

---

## 輸入資料（必須完全依據以下內容，不得推測或延伸）
- SA/SD 規格書 (`2_sa_sd/`)
- 資料庫 Schema (`02-database-schema.md`)
- 整合介面清單 (`03-integration-interfaces.md`)
- 系統指引 (`0_system_prompt.md`)

**重要提醒**：
- 僅從輸入資料中提取資訊
- 若輸入資料中無明確說明，必須標註 `[待確認]`
- 不得根據經驗推測業務邏輯
- 不得添加規格書中未提及的功能

---

## 轉換對應規則

### COBOL 到現代架構對應
| COBOL 概念 | 後端對應 | 前端對應 |
|-----------|---------|---------|
| CICS 交易 | REST API 端點 | 頁面路由 |
| COBOL 程式 | Service 類別 | 業務邏輯 Hook |
| Copybook | Entity/DTO 類別 | TypeScript 介面 |
| VSAM 檔案 | AWS RDS PostgreSQL 表格 | 資料模型 |
| BMS Map | - | React 元件 |
| CALL/LINK | Service 方法呼叫 | API 呼叫 |
| 檔案 I/O | JPA Repository | React Query |

---

## 品質要求

### 設計系統一致性
- 所有 UI 元件必須遵循 Figma 設計系統規範
- 統一的視覺語言和互動模式
- 響應式設計支援多裝置

### 程式碼品質
- 遵循 Java/React/TypeScript 最佳實務
- 包含適當的錯誤處理
- 添加必要的註解說明
- 保持程式碼可讀性

### 功能完整性
- 保持與 COBOL 程式相同的業務邏輯
- 確保資料完整性
- 維持交易一致性

### 現代化特性
- 無障礙設計 (WCAG 2.1 AA)
- 效能優化 (Code Splitting, Lazy Loading)
- 安全性最佳實務
- 測試覆蓋率

---

## 輸出檔案結構

```
4_transform_code/
├── design-system/
│   ├── figma-tokens.json       # 從 Figma 匯出的設計 Token
│   ├── component-specs.md      # 元件規格文件
│   └── style-guide.md         # 視覺風格指南
├── backend/
│   ├── src/main/java/com/carddemo/
│   │   ├── entity/          # 實體類別
│   │   ├── repository/      # 資料存取層
│   │   ├── service/         # 業務邏輯層
│   │   ├── controller/      # 控制器層
│   │   └── dto/            # DTO 類別
│   ├── src/main/resources/
│   │   ├── application.yml  # 配置檔案
│   │   └── db/migration/    # 資料庫遷移腳本
│   └── pom.xml             # Maven 配置 (Java 17)
├── frontend/
│   ├── src/
│   │   ├── components/      # 可重用元件
│   │   │   ├── ui/         # 基礎 UI 元件
│   │   │   ├── forms/      # 表單元件
│   │   │   └── layout/     # 版面元件
│   │   ├── pages/          # 頁面元件
│   │   ├── services/       # API 服務
│   │   ├── stores/         # 狀態管理 (Zustand)
│   │   ├── hooks/          # 自定義 Hooks
│   │   ├── theme/          # 設計系統主題
│   │   ├── types/          # TypeScript 型別定義
│   │   └── utils/          # 工具函數
│   ├── public/             # 靜態資源
│   ├── stories/            # Storybook 故事
│   ├── package.json        # NPM 配置
│   ├── vite.config.ts      # Vite 配置
│   └── tsconfig.json       # TypeScript 配置
├── docs/
│   ├── api-documentation.md    # API 文件
│   ├── component-library.md   # 元件庫文件
│   └── deployment-guide.md    # 部署指南
└── README.md               # 專案說明
```

---

## 注意事項

1. **設計系統一致性**：所有 UI 元件必須遵循 Figma 設計系統規範
2. **可追溯性**：每個轉換決策應能追溯到原始 COBOL 程式碼
3. **標註說明**：若遇到無法直接轉換的邏輯，應標註 `[轉換說明]`
4. **待確認項目**：若規格書中資訊不足，應標註 `[待確認]`
5. **相容性**：確保生成的程式碼與指定的技術版本相容
6. **安全性**：包含適當的輸入驗證與安全控制
7. **無障礙性**：遵循 WCAG 2.1 AA 無障礙標準
8. **效能優化**：實作 Code Splitting、Lazy Loading 等現代化優化技術
9. **測試覆蓋**：包含單元測試、整合測試、E2E 測試
10. **文件完整性**：提供完整的 API 文件和元件庫文件

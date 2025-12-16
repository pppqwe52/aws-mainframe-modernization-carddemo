import { defineConfig, devices } from '@playwright/test';

/**
 * Playwright E2E Testing Configuration
 * 對應 Requirements 8.4
 * 
 * 配置說明：
 * - testDir: E2E 測試檔案目錄
 * - fullyParallel: 平行執行測試以提升速度
 * - retries: CI 環境重試失敗的測試
 * - baseURL: 應用程式基礎 URL
 * - timeout: 每個測試的逾時時間（30秒）
 * - projects: 測試瀏覽器配置（Chromium, Firefox, WebKit）
 */
export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 0,
  workers: process.env.CI ? 1 : undefined,
  reporter: 'html',
  
  // 全域測試配置
  use: {
    baseURL: 'http://localhost:3000',
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
    video: 'retain-on-failure',
    // 增加逾時時間以處理較慢的操作
    actionTimeout: 10000,
    navigationTimeout: 30000,
  },

  // 測試逾時配置
  timeout: 30000,
  expect: {
    timeout: 5000,
  },

  // 測試瀏覽器配置
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'firefox',
      use: { ...devices['Desktop Firefox'] },
    },
    {
      name: 'webkit',
      use: { ...devices['Desktop Safari'] },
    },
  ],

  // 開發伺服器配置
  webServer: {
    command: 'npm run dev',
    url: 'http://localhost:3000',
    reuseExistingServer: !process.env.CI,
    timeout: 120 * 1000,
  },
});

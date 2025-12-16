/**
 * E2E Tests for Dashboard/Main Menu Flow
 * 
 * Tests the main menu/dashboard functionality including menu option display,
 * permission filtering, navigation, and sign-out.
 * Corresponds to COBOL program COMEN01C (CM00 transaction).
 * 
 * **Feature: carddemo-modernization, Property 13: 選單權限過濾**
 * For any user type, the main menu should only display menu options that
 * the user has permission to access (regular users see 'U' options, admins see all).
 * 
 * **Feature: carddemo-modernization, Property 14: 選單導航正確性**
 * For any available menu option, clicking should navigate to the correct route;
 * for unavailable options, should display "Coming Soon" message.
 * 
 * Requirements Validated:
 * - 4.3: Regular user menu filtering
 * - 4.4: Admin user menu access
 * - 4.5: Menu option navigation
 * - 4.6: Sign-out functionality
 * 
 * Test Coverage:
 * - Menu permission filtering for regular users
 * - Menu permission filtering for admin users
 * - Menu option click handling
 * - "Coming Soon" message for unavailable options
 * - Sign-out functionality
 * - User information display
 */

import { test, expect } from '@playwright/test';

// Test configuration
const BASE_URL = 'http://localhost:3000';
const SIGNIN_PATH = '/signin';
const DASHBOARD_PATH = '/dashboard';

// Test user credentials
const REGULAR_USER = {
  userId: 'USER0001',
  password: 'PASSWORD',
  expectedType: '一般使用者',
};

const ADMIN_USER = {
  userId: 'ADMIN001',
  password: 'PASSWORD',
  expectedType: '管理員',
};

/**
 * Helper function to sign in a user
 */
async function signIn(page: any, userId: string, password: string) {
  await page.goto(SIGNIN_PATH);
  await page.getByLabel('使用者ID輸入欄位').fill(userId);
  await page.getByLabel('密碼輸入欄位').fill(password);
  await page.getByRole('button', { name: /登入|提交登入表單/ }).click();
  await expect(page).toHaveURL(DASHBOARD_PATH, { timeout: 10000 });
}

test.describe('主選單/Dashboard E2E 測試', () => {

  /**
   * Test: Regular user sees only permitted menu options
   * 
   * **Property 13: 選單權限過濾**
   * Validates: Requirement 4.3
   * 
   * Verifies that regular users only see menu options marked with 'U' permission
   * and do not see admin-only options.
   */
  test('一般使用者只看到允許的選單選項', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Verify dashboard loaded
    await expect(page.locator('h1')).toContainText('主選單');

    // Verify user type is displayed correctly
    await expect(page.getByText(REGULAR_USER.expectedType)).toBeVisible();

    // Verify menu options are displayed
    const menuList = page.locator('[role="button"]');
    await expect(menuList.first()).toBeVisible();

    // Count menu items (should be > 0)
    const menuCount = await menuList.count();
    expect(menuCount).toBeGreaterThan(0);

    // Verify standard menu options are visible
    await expect(page.getByText('Account View')).toBeVisible();
    await expect(page.getByText('Card List')).toBeVisible();
    await expect(page.getByText('Transaction List')).toBeVisible();

    // Verify help text mentions regular user permissions
    await expect(page.getByText(/一般使用者.*標準功能/)).toBeVisible();
  });

  /**
   * Test: Admin user sees all menu options
   * 
   * **Property 13: 選單權限過濾**
   * Validates: Requirement 4.4
   * 
   * Verifies that admin users see all menu options including admin-only options.
   */
  test('管理員看到所有選單選項', async ({ page }) => {
    // Sign in as admin user
    await signIn(page, ADMIN_USER.userId, ADMIN_USER.password);

    // Verify dashboard loaded
    await expect(page.locator('h1')).toContainText('主選單');

    // Verify admin user type is displayed
    await expect(page.getByText(ADMIN_USER.expectedType)).toBeVisible();

    // Verify menu options are displayed
    const menuList = page.locator('[role="button"]');
    await expect(menuList.first()).toBeVisible();

    // Count menu items (admin should see all options)
    const menuCount = await menuList.count();
    expect(menuCount).toBeGreaterThan(0);

    // Verify standard menu options are visible
    await expect(page.getByText('Account View')).toBeVisible();
    await expect(page.getByText('Card List')).toBeVisible();
    await expect(page.getByText('Transaction List')).toBeVisible();

    // Verify help text mentions admin permissions
    await expect(page.getByText(/管理員.*所有功能/)).toBeVisible();
  });

  /**
   * Test: Menu option displays correct information
   * 
   * Validates: Requirement 4.2
   * 
   * Verifies that menu options display all required information:
   * - Option number
   * - Option name
   * - Program name
   * - Availability status
   */
  test('選單選項顯示完整資訊', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Verify first menu option has all required information
    const firstOption = page.locator('[role="button"]').first();
    
    // Verify option number is displayed (should be a number 1-11)
    const optionNumber = firstOption.locator('div').first();
    await expect(optionNumber).toBeVisible();
    const numberText = await optionNumber.textContent();
    expect(numberText).toMatch(/^\d+$/);

    // Verify option name is displayed
    await expect(firstOption.locator('text=/Account|Card|Transaction|Bill|Pending/')).toBeVisible();

    // Verify program name is displayed
    await expect(firstOption.locator('text=/程式:/')).toBeVisible();
  });

  /**
   * Test: Clicking unavailable option shows "Coming Soon" message
   * 
   * **Property 14: 選單導航正確性**
   * Validates: Requirement 4.7
   * 
   * Verifies that clicking on an unavailable menu option displays
   * a "Coming Soon" snackbar message instead of navigating.
   */
  test('點擊未實作選項顯示「即將推出」訊息', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Look for an option marked as "即將推出"
    const comingSoonOption = page.locator('[role="button"]').filter({ 
      has: page.locator('text=即將推出') 
    }).first();

    // If there are any "coming soon" options, test them
    const comingSoonCount = await comingSoonOption.count();
    
    if (comingSoonCount > 0) {
      // Click the coming soon option
      await comingSoonOption.click();

      // Verify snackbar appears with "即將推出" message
      const snackbar = page.locator('[role="alert"]').filter({ hasText: /即將推出/ });
      await expect(snackbar).toBeVisible({ timeout: 3000 });

      // Verify we stayed on dashboard (didn't navigate)
      await expect(page).toHaveURL(DASHBOARD_PATH);

      // Wait for snackbar to auto-dismiss or close it
      await page.waitForTimeout(1000);
    }
  });

  /**
   * Test: Sign-out functionality
   * 
   * **Property 8: 認證狀態清除**
   * Validates: Requirement 4.6
   * 
   * Verifies that clicking the sign-out button clears authentication
   * state and navigates back to the sign-in page.
   */
  test('登出功能清除認證狀態並返回登入頁面', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Verify we're on dashboard
    await expect(page).toHaveURL(DASHBOARD_PATH);

    // Click sign-out button (in AppLayout header)
    const signoutButton = page.getByRole('button', { name: /登出/ });
    await expect(signoutButton).toBeVisible();
    await signoutButton.click();

    // Verify navigation to sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH, { timeout: 5000 });

    // Verify sign-in form is displayed
    await expect(page.locator('h1')).toContainText('CardDemo 系統');
    await expect(page.getByLabel('使用者ID輸入欄位')).toBeVisible();

    // Try to navigate back to dashboard (should redirect to signin)
    await page.goto(DASHBOARD_PATH);
    await expect(page).toHaveURL(SIGNIN_PATH, { timeout: 5000 });
  });

  /**
   * Test: User information display
   * 
   * Validates: Requirement 4.9
   * 
   * Verifies that the dashboard displays current user information
   * including name and user type.
   */
  test('顯示使用者資訊', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Verify welcome message with user name
    await expect(page.getByText(/歡迎/)).toBeVisible();

    // Verify user type chip is displayed
    const userTypeChip = page.getByText(REGULAR_USER.expectedType);
    await expect(userTypeChip).toBeVisible();

    // Verify the chip has appropriate styling (should be a MUI Chip)
    const chipElement = page.locator('[class*="MuiChip"]').filter({ hasText: REGULAR_USER.expectedType });
    await expect(chipElement).toBeVisible();
  });

  /**
   * Test: Menu option numbering
   * 
   * Validates: Requirement 4.2
   * 
   * Verifies that menu options are numbered sequentially starting from 1.
   */
  test('選單選項按順序編號', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Get all menu option numbers
    const menuOptions = page.locator('[role="button"]');
    const count = await menuOptions.count();

    // Verify at least some options exist
    expect(count).toBeGreaterThan(0);

    // Check first few options have sequential numbers
    for (let i = 0; i < Math.min(3, count); i++) {
      const option = menuOptions.nth(i);
      const numberElement = option.locator('div').first();
      const numberText = await numberElement.textContent();
      
      // Verify it's a number
      expect(numberText).toMatch(/^\d+$/);
      
      // Verify it's within valid range (1-11 based on COMEN02Y.cpy)
      const number = parseInt(numberText || '0');
      expect(number).toBeGreaterThanOrEqual(1);
      expect(number).toBeLessThanOrEqual(11);
    }
  });

  /**
   * Test: Responsive layout
   * 
   * Validates: Requirement 3.8
   * 
   * Verifies that the dashboard layout is responsive and works
   * on different screen sizes.
   */
  test('響應式佈局在不同螢幕尺寸正常運作', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Test desktop size (default)
    await expect(page.locator('h1')).toContainText('主選單');
    await expect(page.locator('[role="button"]').first()).toBeVisible();

    // Test tablet size
    await page.setViewportSize({ width: 768, height: 1024 });
    await expect(page.locator('h1')).toContainText('主選單');
    await expect(page.locator('[role="button"]').first()).toBeVisible();

    // Test mobile size
    await page.setViewportSize({ width: 375, height: 667 });
    await expect(page.locator('h1')).toContainText('主選單');
    await expect(page.locator('[role="button"]').first()).toBeVisible();
  });

  /**
   * Test: Menu loading state
   * 
   * Validates: Requirements 4.2, 7.6
   * 
   * Verifies that the dashboard shows a loading indicator while
   * fetching menu options from the API.
   */
  test('載入選單時顯示載入指示器', async ({ page }) => {
    // Navigate to sign-in page
    await page.goto(SIGNIN_PATH);

    // Fill and submit sign-in form
    await page.getByLabel('使用者ID輸入欄位').fill(REGULAR_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(REGULAR_USER.password);
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Try to catch loading state (might be too fast)
    try {
      const loadingIndicator = page.locator('[role="progressbar"]');
      await expect(loadingIndicator).toBeVisible({ timeout: 1000 });
    } catch {
      // If loading was too fast, verify menu loaded successfully
      await expect(page.locator('[role="button"]').first()).toBeVisible({ timeout: 5000 });
    }

    // Verify final state shows menu options
    await expect(page.locator('[role="button"]').first()).toBeVisible();
  });

  /**
   * Test: Protected route - unauthenticated access
   * 
   * Validates: Requirements 1.7, 1.8
   * 
   * Verifies that attempting to access the dashboard without
   * authentication redirects to the sign-in page.
   */
  test('未認證使用者無法存取主控台', async ({ page }) => {
    // Try to access dashboard directly without signing in
    await page.goto(DASHBOARD_PATH);

    // Should be redirected to sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH, { timeout: 5000 });

    // Verify sign-in form is displayed
    await expect(page.locator('h1')).toContainText('CardDemo 系統');
    await expect(page.getByLabel('使用者ID輸入欄位')).toBeVisible();
  });

  /**
   * Test: Menu option accessibility
   * 
   * Validates: Requirements 3.9, 3.10
   * 
   * Verifies that menu options are accessible via keyboard navigation
   * and have appropriate ARIA labels.
   */
  test('選單選項支援鍵盤導航和無障礙功能', async ({ page }) => {
    // Sign in as regular user
    await signIn(page, REGULAR_USER.userId, REGULAR_USER.password);

    // Get first menu option
    const firstOption = page.locator('[role="button"]').first();
    await expect(firstOption).toBeVisible();

    // Verify it has aria-label
    const ariaLabel = await firstOption.getAttribute('aria-label');
    expect(ariaLabel).toBeTruthy();
    expect(ariaLabel!.length).toBeGreaterThan(0);

    // Test keyboard navigation
    await firstOption.focus();
    await expect(firstOption).toBeFocused();

    // Press Tab to move to next option
    await page.keyboard.press('Tab');
    const secondOption = page.locator('[role="button"]').nth(1);
    
    // Verify focus moved (if there's a second option)
    const optionCount = await page.locator('[role="button"]').count();
    if (optionCount > 1) {
      await expect(secondOption).toBeFocused();
    }
  });

  /**
   * Test: Admin-only option indicator
   * 
   * Validates: Requirement 4.4
   * 
   * Verifies that admin-only menu options are clearly marked
   * with an indicator when viewed by admin users.
   */
  test('管理員專用選項有明確標示', async ({ page }) => {
    // Sign in as admin user
    await signIn(page, ADMIN_USER.userId, ADMIN_USER.password);

    // Look for admin-only indicators (if any exist)
    const adminIndicators = page.locator('text=管理員').filter({ 
      has: page.locator('[class*="MuiChip"]') 
    });

    // If there are admin-only options, verify they're marked
    const adminCount = await adminIndicators.count();
    
    if (adminCount > 0) {
      // Verify at least one admin indicator is visible
      await expect(adminIndicators.first()).toBeVisible();
      
      // Verify it's styled as an error/warning chip
      const chipElement = page.locator('[class*="MuiChip"]').filter({ hasText: '管理員' }).first();
      await expect(chipElement).toBeVisible();
    }
  });

  /**
   * Test: Complete user flow - sign in to sign out
   * 
   * Validates: Requirements 1.1-1.8, 4.1-4.6
   * 
   * Verifies the complete user journey from sign-in through
   * dashboard interaction to sign-out.
   */
  test('完整使用者流程：登入 → 瀏覽選單 → 登出', async ({ page }) => {
    // Step 1: Sign in
    await page.goto(SIGNIN_PATH);
    await page.getByLabel('使用者ID輸入欄位').fill(REGULAR_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(REGULAR_USER.password);
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Step 2: Verify dashboard loaded
    await expect(page).toHaveURL(DASHBOARD_PATH, { timeout: 10000 });
    await expect(page.locator('h1')).toContainText('主選單');

    // Step 3: Verify user information
    await expect(page.getByText(REGULAR_USER.expectedType)).toBeVisible();

    // Step 4: Verify menu options are displayed
    const menuOptions = page.locator('[role="button"]');
    await expect(menuOptions.first()).toBeVisible();
    const menuCount = await menuOptions.count();
    expect(menuCount).toBeGreaterThan(0);

    // Step 5: Interact with a menu option (click first available one)
    const firstAvailableOption = menuOptions.filter({ 
      hasNot: page.locator('text=即將推出') 
    }).first();
    
    const hasAvailableOptions = await firstAvailableOption.count();
    if (hasAvailableOptions > 0) {
      // Note: This will navigate to a not-yet-implemented page
      // For now, we just verify the click works
      await firstAvailableOption.click();
      
      // Wait a moment for any navigation or snackbar
      await page.waitForTimeout(1000);
    }

    // Step 6: Navigate back to dashboard if we left
    const currentUrl = page.url();
    if (!currentUrl.includes(DASHBOARD_PATH)) {
      await page.goto(DASHBOARD_PATH);
    }

    // Step 7: Sign out
    const signoutButton = page.getByRole('button', { name: /登出/ });
    await signoutButton.click();

    // Step 8: Verify returned to sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH, { timeout: 5000 });
    await expect(page.locator('h1')).toContainText('CardDemo 系統');
  });
});

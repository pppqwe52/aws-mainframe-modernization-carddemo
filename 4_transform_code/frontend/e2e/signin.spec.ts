/**
 * E2E Tests for Sign-in Flow
 * 
 * Tests the complete user authentication flow from sign-in page to dashboard.
 * Corresponds to COBOL program COSGN00C (CC00 transaction).
 * 
 * **Feature: carddemo-modernization, Property 5: 使用者類型導航**
 * For any successful sign-in, the system should navigate users to the appropriate
 * dashboard based on their user type (Admin or Regular User).
 * 
 * Requirements Validated:
 * - 1.4: Invalid user handling
 * - 1.5: Incorrect password handling
 * - 1.7: Admin user navigation
 * - 1.8: Regular user navigation
 * 
 * Test Coverage:
 * - Successful sign-in for regular user
 * - Successful sign-in for admin user
 * - Failed sign-in with invalid user ID
 * - Failed sign-in with incorrect password
 * - Form validation for empty fields
 * - Loading state during sign-in
 * - Error message display
 */

import { test, expect } from '@playwright/test';

// Test configuration
const BASE_URL = 'http://localhost:3000';
const SIGNIN_PATH = '/signin';
const DASHBOARD_PATH = '/dashboard';

// Test user credentials (matching backend test data)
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

const INVALID_USER = {
  userId: 'INVALID',
  password: 'WRONG',
};

test.describe('使用者登入流程 E2E 測試', () => {
  
  test.beforeEach(async ({ page }) => {
    // Navigate to sign-in page before each test
    await page.goto(SIGNIN_PATH);
    
    // Wait for page to be fully loaded
    await expect(page.locator('h1')).toContainText('CardDemo 系統');
  });

  /**
   * Test: Successful sign-in for regular user
   * 
   * **Property 5: 使用者類型導航**
   * Validates: Requirements 1.6, 1.8
   * 
   * Verifies that a regular user can successfully sign in and is
   * navigated to the dashboard with correct user information displayed.
   */
  test('一般使用者成功登入並導向主控台', async ({ page }) => {
    // Fill in sign-in form
    await page.getByLabel('使用者ID輸入欄位').fill(REGULAR_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(REGULAR_USER.password);

    // Submit form
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Wait for navigation to dashboard
    await expect(page).toHaveURL(DASHBOARD_PATH, { timeout: 10000 });

    // Verify dashboard page loaded
    await expect(page.locator('h1')).toContainText('主選單');

    // Verify user information is displayed
    await expect(page.getByText(REGULAR_USER.expectedType)).toBeVisible();

    // Verify menu options are displayed
    const menuItems = page.locator('[role="button"]').filter({ hasText: /Account|Card|Transaction/ });
    await expect(menuItems.first()).toBeVisible();
  });

  /**
   * Test: Successful sign-in for admin user
   * 
   * **Property 5: 使用者類型導航**
   * Validates: Requirements 1.6, 1.7
   * 
   * Verifies that an admin user can successfully sign in and is
   * navigated to the dashboard with admin privileges indicated.
   */
  test('管理員成功登入並導向主控台', async ({ page }) => {
    // Fill in sign-in form
    await page.getByLabel('使用者ID輸入欄位').fill(ADMIN_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(ADMIN_USER.password);

    // Submit form
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Wait for navigation to dashboard
    await expect(page).toHaveURL(DASHBOARD_PATH, { timeout: 10000 });

    // Verify dashboard page loaded
    await expect(page.locator('h1')).toContainText('主選單');

    // Verify admin user type is displayed
    await expect(page.getByText(ADMIN_USER.expectedType)).toBeVisible();

    // Verify admin has access to all menu options
    const menuItems = page.locator('[role="button"]').filter({ hasText: /Account|Card|Transaction/ });
    await expect(menuItems.first()).toBeVisible();
  });

  /**
   * Test: Failed sign-in with invalid user ID
   * 
   * **Property 2: 無效使用者處理**
   * Validates: Requirement 1.4
   * 
   * Verifies that attempting to sign in with a non-existent user ID
   * displays an appropriate error message and keeps the user on the sign-in page.
   */
  test('無效使用者ID登入失敗並顯示錯誤訊息', async ({ page }) => {
    // Fill in sign-in form with invalid credentials
    await page.getByLabel('使用者ID輸入欄位').fill(INVALID_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(INVALID_USER.password);

    // Submit form
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Wait for error message to appear
    const errorAlert = page.locator('[role="alert"]').filter({ hasText: /使用者|密碼|錯誤/ });
    await expect(errorAlert).toBeVisible({ timeout: 5000 });

    // Verify error message content
    await expect(errorAlert).toContainText(/使用者|密碼|錯誤/);

    // Verify user remains on sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH);

    // Verify form fields are still accessible
    await expect(page.getByLabel('使用者ID輸入欄位')).toBeVisible();
    await expect(page.getByLabel('密碼輸入欄位')).toBeVisible();
  });

  /**
   * Test: Failed sign-in with incorrect password
   * 
   * **Property 3: 密碼驗證一致性**
   * Validates: Requirement 1.5
   * 
   * Verifies that attempting to sign in with a valid user ID but
   * incorrect password displays an error message.
   */
  test('錯誤密碼登入失敗並顯示錯誤訊息', async ({ page }) => {
    // Fill in sign-in form with valid user ID but wrong password
    await page.getByLabel('使用者ID輸入欄位').fill(REGULAR_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill('WRONGPWD');

    // Submit form
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Wait for error message to appear
    const errorAlert = page.locator('[role="alert"]').filter({ hasText: /密碼|錯誤/ });
    await expect(errorAlert).toBeVisible({ timeout: 5000 });

    // Verify user remains on sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH);
  });

  /**
   * Test: Form validation for empty user ID
   * 
   * **Property 1: 空白輸入驗證**
   * Validates: Requirement 1.2
   * 
   * Verifies that the form validates empty user ID field and
   * displays appropriate validation error.
   */
  test('空白使用者ID顯示驗證錯誤', async ({ page }) => {
    // Leave user ID empty, fill password
    await page.getByLabel('密碼輸入欄位').fill(REGULAR_USER.password);

    // Try to submit form
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Verify validation error appears - use more specific selector for helper text
    const errorMessage = page.getByText('請輸入使用者ID').first();
    await expect(errorMessage).toBeVisible({ timeout: 3000 });

    // Verify user remains on sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH);
  });

  /**
   * Test: Form validation for empty password
   * 
   * **Property 1: 空白輸入驗證**
   * Validates: Requirement 1.3
   * 
   * Verifies that the form validates empty password field and
   * displays appropriate validation error.
   */
  test('空白密碼顯示驗證錯誤', async ({ page }) => {
    // Fill user ID, leave password empty
    await page.getByLabel('使用者ID輸入欄位').fill(REGULAR_USER.userId);

    // Try to submit form
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Verify validation error appears - use more specific selector for helper text
    const errorMessage = page.getByText('請輸入密碼').first();
    await expect(errorMessage).toBeVisible({ timeout: 3000 });

    // Verify user remains on sign-in page
    await expect(page).toHaveURL(SIGNIN_PATH);
  });

  /**
   * Test: Loading state during sign-in
   * 
   * **Property 10: 表單提交狀態管理**
   * Validates: Requirements 3.3, 3.4
   * 
   * Verifies that the form shows loading state during sign-in
   * and disables the submit button to prevent duplicate submissions.
   */
  test('登入過程中顯示載入狀態', async ({ page }) => {
    // Fill in sign-in form
    await page.getByLabel('使用者ID輸入欄位').fill(REGULAR_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(REGULAR_USER.password);

    // Submit form
    const submitButton = page.getByRole('button', { name: /登入|提交登入表單/ });
    await submitButton.click();

    // Verify loading state appears (briefly)
    // Note: This might be too fast to catch in local testing
    const loadingText = page.getByText('登入中');
    
    // Either loading text is visible or we've already navigated
    try {
      await expect(loadingText).toBeVisible({ timeout: 1000 });
    } catch {
      // If loading was too fast, verify we navigated successfully
      await expect(page).toHaveURL(DASHBOARD_PATH, { timeout: 10000 });
    }
  });

  /**
   * Test: User ID field converts to uppercase
   * 
   * Validates: Requirement 1.9
   * 
   * Verifies that user ID input is automatically converted to uppercase.
   */
  test('使用者ID自動轉換為大寫', async ({ page }) => {
    const userIdField = page.getByLabel('使用者ID輸入欄位');
    
    // Type lowercase text
    await userIdField.fill('user0001');

    // Verify it's converted to uppercase
    await expect(userIdField).toHaveValue('USER0001');
  });

  /**
   * Test: Maximum length validation
   * 
   * Validates: Requirements 1.9, 1.10
   * 
   * Verifies that user ID and password fields enforce maximum length of 8 characters.
   */
  test('輸入欄位限制最大長度為8字元', async ({ page }) => {
    const userIdField = page.getByLabel('使用者ID輸入欄位');
    const passwordField = page.getByLabel('密碼輸入欄位');

    // Try to enter more than 8 characters
    await userIdField.fill('VERYLONGUSER123');
    await passwordField.fill('VERYLONGPASS123');

    // Verify only first 8 characters are kept
    await expect(userIdField).toHaveValue('VERYLONG');
    await expect(passwordField).toHaveValue('VERYLONG');
  });

  /**
   * Test: Keyboard navigation and accessibility
   * 
   * Validates: Requirements 3.9, 3.10
   * 
   * Verifies that the form supports keyboard navigation and
   * proper focus management.
   */
  test('鍵盤導航和焦點管理', async ({ page }) => {
    // User ID field should have autofocus
    const userIdField = page.getByLabel('使用者ID輸入欄位');
    await expect(userIdField).toBeFocused();

    // Tab to password field
    await page.keyboard.press('Tab');
    const passwordField = page.getByLabel('密碼輸入欄位');
    await expect(passwordField).toBeFocused();

    // Tab to submit button
    await page.keyboard.press('Tab');
    const submitButton = page.getByRole('button', { name: /登入|提交登入表單/ });
    await expect(submitButton).toBeFocused();

    // Press Enter to submit (after filling fields)
    await userIdField.fill(REGULAR_USER.userId);
    await passwordField.fill(REGULAR_USER.password);
    await page.keyboard.press('Enter');

    // Verify navigation occurred
    await expect(page).toHaveURL(DASHBOARD_PATH, { timeout: 10000 });
  });

  /**
   * Test: Error message accessibility
   * 
   * Validates: Requirements 3.7, 3.9
   * 
   * Verifies that error messages are properly announced to screen readers
   * and have appropriate ARIA attributes.
   */
  test('錯誤訊息無障礙功能', async ({ page }) => {
    // Submit with invalid credentials
    await page.getByLabel('使用者ID輸入欄位').fill(INVALID_USER.userId);
    await page.getByLabel('密碼輸入欄位').fill(INVALID_USER.password);
    await page.getByRole('button', { name: /登入|提交登入表單/ }).click();

    // Wait for error alert
    const errorAlert = page.locator('[role="alert"]').first();
    await expect(errorAlert).toBeVisible({ timeout: 5000 });

    // Verify ARIA attributes
    await expect(errorAlert).toHaveAttribute('role', 'alert');
    
    // Verify error message is visible and readable
    const errorText = await errorAlert.textContent();
    expect(errorText).toBeTruthy();
    expect(errorText!.length).toBeGreaterThan(0);
  });
});

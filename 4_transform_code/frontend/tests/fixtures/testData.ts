/**
 * Test Data Configuration for Login Authentication Tests
 * 
 * Provides test users and scenarios corresponding to COBOL CC00 transaction
 * Based on functional requirements from 01-CC00-online-function-spec.md
 */

export interface TestUser {
  userId: string;
  password: string;
  firstName: string;
  lastName: string;
  userType: 'A' | 'U';
  description: string;
}

export interface TestScenario {
  name: string;
  description: string;
  userId: string;
  password: string;
  expectedResult: 'success' | 'error';
  expectedMessage?: string;
  expectedRedirect?: string;
}

/**
 * Test users for different authentication scenarios
 * Corresponds to USRSEC file records in COBOL system
 */
export const testUsers: Record<string, TestUser> = {
  // FR-012: Admin user for management functions
  admin: {
    userId: 'ADMIN001',
    password: 'adminpass',
    firstName: 'Admin',
    lastName: 'User',
    userType: 'A',
    description: 'Administrator with full system access'
  },
  
  // FR-013: Regular user for standard functions
  regular: {
    userId: 'USER0001',
    password: 'userpass',
    firstName: 'Regular',
    lastName: 'User',
    userType: 'U',
    description: 'Regular user with standard access'
  },
  
  // Legacy user with plaintext password (for migration testing)
  legacy: {
    userId: 'LEGACY01',
    password: 'PASSWORD',
    firstName: 'Legacy',
    lastName: 'User',
    userType: 'U',
    description: 'Legacy user with plaintext password'
  },
  
  // Additional test users for edge cases
  shortId: {
    userId: 'A',
    password: 'pass123',
    firstName: 'Short',
    lastName: 'ID',
    userType: 'U',
    description: 'User with minimum length ID'
  },
  
  maxId: {
    userId: 'MAXLNGTH',
    password: 'maxpass1',
    firstName: 'Maximum',
    lastName: 'Length',
    userType: 'U',
    description: 'User with maximum length ID (8 chars)'
  }
};

/**
 * Test scenarios for comprehensive authentication testing
 * Covers all functional requirements and edge cases
 */
export const testScenarios: TestScenario[] = [
  // Successful login scenarios
  {
    name: 'admin_login_success',
    description: 'FR-012: Admin user successful login',
    userId: 'ADMIN001',
    password: 'adminpass',
    expectedResult: 'success',
    expectedMessage: '登入成功',
    expectedRedirect: '/dashboard'
  },
  
  {
    name: 'regular_user_login_success',
    description: 'FR-013: Regular user successful login',
    userId: 'USER0001',
    password: 'userpass',
    expectedResult: 'success',
    expectedMessage: '登入成功',
    expectedRedirect: '/dashboard'
  },
  
  // Validation error scenarios
  {
    name: 'empty_user_id',
    description: 'FR-005: Empty user ID validation',
    userId: '',
    password: 'password',
    expectedResult: 'error',
    expectedMessage: '請輸入使用者 ID'
  },
  
  {
    name: 'empty_password',
    description: 'FR-006: Empty password validation',
    userId: 'USER0001',
    password: '',
    expectedResult: 'error',
    expectedMessage: '請輸入密碼'
  },
  
  // Authentication failure scenarios
  {
    name: 'user_not_found',
    description: 'FR-014: Non-existent user',
    userId: 'NOTFOUND',
    password: 'password',
    expectedResult: 'error',
    expectedMessage: '使用者 ID 或密碼錯誤'
  },
  
  {
    name: 'wrong_password',
    description: 'FR-015: Incorrect password',
    userId: 'USER0001',
    password: 'wrongpass',
    expectedResult: 'error',
    expectedMessage: '使用者 ID 或密碼錯誤'
  },
  
  // Edge case scenarios
  {
    name: 'case_insensitive_login',
    description: 'FR-007: Case insensitive user ID',
    userId: 'user0001',
    password: 'userpass',
    expectedResult: 'success',
    expectedMessage: '登入成功'
  },
  
  {
    name: 'whitespace_user_id',
    description: 'Whitespace-only user ID',
    userId: '   ',
    password: 'password',
    expectedResult: 'error',
    expectedMessage: '請輸入使用者 ID'
  },
  
  {
    name: 'whitespace_password',
    description: 'Whitespace-only password',
    userId: 'USER0001',
    password: '   ',
    expectedResult: 'error',
    expectedMessage: '請輸入密碼'
  }
];

/**
 * Error messages for different scenarios
 * Corresponds to COBOL error message constants
 */
export const errorMessages = {
  // Validation errors (FR-005, FR-006)
  emptyUserId: '請輸入使用者 ID',
  emptyPassword: '請輸入密碼',
  
  // Authentication errors (FR-014, FR-015)
  invalidCredentials: '使用者 ID 或密碼錯誤',
  userNotFound: 'User not found. Try again ...',
  wrongPassword: 'Wrong Password. Try again ...',
  
  // System errors (FR-016)
  systemError: 'Unable to verify the User ...',
  networkError: '登入失敗，請檢查網路連線',
  serverError: '伺服器錯誤，請稍後再試',
  rateLimitError: '登入嘗試次數過多，請稍後再試',
  
  // Field validation errors
  userIdTooLong: '使用者 ID 不可超過8字元',
  passwordTooLong: '密碼不可超過8字元',
  invalidCharacters: '使用者 ID 只能包含大寫字母和數字'
};

/**
 * Success messages for different scenarios
 */
export const successMessages = {
  loginSuccess: '登入成功',
  logoutSuccess: '登出成功'
};

/**
 * API response templates for mocking
 */
export const apiResponses = {
  loginSuccess: (userId: string, userType: string) => ({
    success: true,
    message: 'Login successful',
    data: {
      token: 'mock.jwt.token.here',
      userId: userId,
      userName: userType === 'A' ? 'Admin User' : 'Regular User',
      userType: userType
    }
  }),
  
  loginFailure: (message: string) => ({
    success: false,
    message: message
  }),
  
  logoutSuccess: () => ({
    success: true,
    message: 'Logout successful'
  }),
  
  getCurrentUser: (userId: string, userType: string) => ({
    success: true,
    data: {
      userId: userId,
      firstName: userType === 'A' ? 'Admin' : 'Regular',
      lastName: 'User',
      userType: userType
    }
  })
};

/**
 * Test configuration constants
 */
export const testConfig = {
  // Timeouts
  defaultTimeout: 10000,
  loginTimeout: 5000,
  navigationTimeout: 3000,
  
  // URLs
  baseUrl: 'http://localhost',
  apiUrl: 'http://localhost:8080/api',
  loginPath: '/login',
  dashboardPath: '/dashboard',
  
  // Selectors
  selectors: {
    userIdInput: '[data-testid="user-id-input"]',
    passwordInput: '[data-testid="password-input"]',
    loginButton: '[data-testid="login-button"]',
    errorMessage: '[data-testid="error-message"]',
    successMessage: '.el-message--success',
    loginForm: '[data-testid="login-form"]',
    adminMenu: '[data-testid="admin-menu"]',
    userMenu: '[data-testid="user-menu"]'
  },
  
  // Field limits (corresponding to COBOL PIC clauses)
  fieldLimits: {
    userIdMaxLength: 8,
    passwordMaxLength: 100, // Modern system allows longer passwords
    errorMessageMaxLength: 78
  }
};

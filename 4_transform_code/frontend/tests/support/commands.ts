/**
 * Custom Cypress Commands for BDD Testing
 * 
 * Provides reusable commands for login authentication testing
 * corresponding to COBOL CC00 transaction functionality
 */

/**
 * Login with predefined test user credentials
 */
Cypress.Commands.add('loginAs', (userType: 'admin' | 'regular' | 'legacy') => {
  const testUsers = Cypress.env('testUsers');
  const user = testUsers[userType];
  
  if (!user) {
    throw new Error(`Test user type '${userType}' not found`);
  }
  
  // Set up successful login mock
  cy.mockSuccessfulLogin(user.userId, user.type);
  
  // Navigate to login page
  cy.visit('/login');
  
  // Fill in credentials
  cy.getByTestId('user-id-input').type(user.userId);
  cy.getByTestId('password-input').type(user.password);
  
  // Submit form
  cy.getByTestId('login-button').click();
  
  // Wait for redirect
  cy.url().should('include', '/dashboard');
});

/**
 * Set up successful login mock for specific user
 */
Cypress.Commands.add('mockSuccessfulLogin', (userId: string, userType: string) => {
  cy.intercept('POST', '/api/v1/auth/signin', (req) => {
    if (req.body.userId === userId) {
      req.reply({
        statusCode: 200,
        body: {
          success: true,
          message: 'Login successful',
          data: {
            token: 'mock.jwt.token.here',
            userId: userId,
            userName: userType === 'A' ? 'Admin User' : 'Regular User',
            userType: userType
          }
        }
      });
    } else {
      req.reply({
        statusCode: 401,
        body: {
          success: false,
          message: 'Invalid user ID or password'
        }
      });
    }
  }).as('successfulLogin');
});

/**
 * Set up failed login mock
 */
Cypress.Commands.add('mockFailedLogin', (errorMessage = 'Invalid user ID or password') => {
  cy.intercept('POST', '/api/v1/auth/signin', {
    statusCode: 401,
    body: {
      success: false,
      message: errorMessage
    }
  }).as('failedLogin');
});

/**
 * Wait for page to be fully loaded
 */
Cypress.Commands.add('waitForPageLoad', () => {
  // Wait for Vue app to be mounted and login container to appear
  cy.get('.login-container', { timeout: 15000 }).should('exist');
  
  // Wait for any loading indicators to disappear
  cy.get('.el-loading-mask').should('not.exist');
  
  // Wait for network requests to complete
  cy.window().its('document.readyState').should('equal', 'complete');
});

/**
 * Check accessibility with axe-core
 */
Cypress.Commands.add('checkAccessibility', () => {
  if (Cypress.env('enableA11yTesting')) {
    cy.injectAxe();
    cy.checkA11y(undefined, {
      rules: {
        // Customize accessibility rules as needed
        'color-contrast': { enabled: true },
        'keyboard-navigation': { enabled: true },
        'focus-management': { enabled: true }
      }
    });
  }
});

/**
 * Get element by test ID or fallback to Element Plus selectors
 */
Cypress.Commands.add('getByTestId', (testId: string) => {
  // Map test IDs to Element Plus selectors
  const selectorMap = {
    'user-id-input': 'input[placeholder*="使用者"]',
    'password-input': 'input[placeholder*="密碼"]',
    'login-button': '.el-button[type="submit"], .el-button:contains("登入")',
    'system-title': 'h1:contains("CardDemo")',
    'error-message': '.el-alert--error',
    'login-form': '.el-form'
  };
  
  const fallbackSelector = selectorMap[testId];
  if (fallbackSelector) {
    return cy.get(fallbackSelector);
  }
  
  return cy.get(`[data-testid="${testId}"]`);
});

/**
 * Tab to next focusable element
 */
Cypress.Commands.add('tab', { prevSubject: 'optional' }, (subject) => {
  if (subject) {
    cy.wrap(subject).trigger('keydown', { key: 'Tab' });
  } else {
    cy.focused().trigger('keydown', { key: 'Tab' });
  }
  return cy;
});

// Additional utility commands for form testing

/**
 * Fill login form with credentials
 */
Cypress.Commands.add('fillLoginForm', (userId: string, password: string) => {
  cy.getByTestId('user-id-input').clear().type(userId);
  cy.getByTestId('password-input').clear().type(password);
});

/**
 * Submit login form
 */
Cypress.Commands.add('submitLoginForm', () => {
  cy.getByTestId('login-button').click();
});

/**
 * Verify error message is displayed
 */
Cypress.Commands.add('verifyErrorMessage', (expectedMessage: string) => {
  cy.getByTestId('error-message')
    .should('be.visible')
    .and('contain.text', expectedMessage);
});

/**
 * Verify success message is displayed
 */
Cypress.Commands.add('verifySuccessMessage', (expectedMessage: string) => {
  cy.get('.el-message--success')
    .should('be.visible')
    .and('contain.text', expectedMessage);
});

/**
 * Verify user is redirected to dashboard
 */
Cypress.Commands.add('verifyDashboardRedirect', (userType: 'admin' | 'user') => {
  cy.url().should('include', '/dashboard');
  
  if (userType === 'admin') {
    cy.getByTestId('admin-menu').should('be.visible');
  } else {
    cy.getByTestId('user-menu').should('be.visible');
  }
});

/**
 * Verify JWT token is stored
 */
Cypress.Commands.add('verifyTokenStored', () => {
  cy.getCookie('accessToken').should('exist');
});

/**
 * Clear authentication state
 */
Cypress.Commands.add('clearAuthState', () => {
  cy.clearCookies();
  cy.clearLocalStorage();
  cy.clearAllSessionStorage();
});

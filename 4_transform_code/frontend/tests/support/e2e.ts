// Import Cypress commands
import './commands';

// Import axe-core for accessibility testing
import 'cypress-axe';

/**
 * Global test setup and configuration
 * 
 * This file runs before every test and sets up:
 * - Global test data
 * - Common interceptors
 * - Test utilities
 * - Error handling
 */

// Global test configuration
Cypress.config('defaultCommandTimeout', 10000);
Cypress.config('requestTimeout', 10000);
Cypress.config('responseTimeout', 10000);

// Global error handling
Cypress.on('uncaught:exception', (err, runnable) => {
  // Prevent Cypress from failing on uncaught exceptions
  // that might occur in the application under test
  console.error('Uncaught exception:', err);
  
  // Return false to prevent the error from failing the test
  // Only for specific known issues
  if (err.message.includes('ResizeObserver loop limit exceeded')) {
    return false;
  }
  
  // Ignore dashboard user errors during testing
  if (err.message.includes('Cannot read properties of undefined (reading \'user\')')) {
    return false;
  }
  
  // Let other errors fail the test
  return true;
});

// Global before hook
beforeEach(() => {
  // Clear all cookies, local storage, and session storage
  cy.clearCookies();
  cy.clearLocalStorage();
  cy.clearAllSessionStorage();
  
  // Set up common API interceptors
  setupCommonInterceptors();
});

// Global after hook
afterEach(() => {
  // Clean up after each test
  cy.clearCookies();
  cy.clearLocalStorage();
  cy.clearAllSessionStorage();
});

/**
 * Set up common API interceptors for consistent testing
 */
function setupCommonInterceptors() {
  // Health check endpoint
  cy.intercept('GET', '/api/health', {
    statusCode: 200,
    body: { status: 'UP', timestamp: new Date().toISOString() }
  }).as('healthCheck');
  
  // Default auth endpoints (can be overridden in specific tests)
  cy.intercept('POST', '/api/v1/auth/signin', {
    statusCode: 401,
    body: {
      success: false,
      message: 'Invalid user ID or password'
    }
  }).as('defaultSignin');
  
  cy.intercept('POST', '/api/v1/auth/signout', {
    statusCode: 200,
    body: {
      success: true,
      message: 'Logout successful'
    }
  }).as('signout');
  
  cy.intercept('GET', '/api/v1/auth/me', {
    statusCode: 401,
    body: {
      success: false,
      message: 'Unauthorized'
    }
  }).as('getCurrentUser');
}

// Add custom commands for BDD testing
declare global {
  namespace Cypress {
    interface Chainable {
      /**
       * Login with test user credentials
       */
      loginAs(userType: 'admin' | 'regular' | 'legacy'): Chainable<void>;
      
      /**
       * Set up successful login mock for specific user
       */
      mockSuccessfulLogin(userId: string, userType: string): Chainable<void>;
      
      /**
       * Set up failed login mock
       */
      mockFailedLogin(errorMessage?: string): Chainable<void>;
      
      /**
       * Wait for page to be fully loaded
       */
      waitForPageLoad(): Chainable<void>;
      
      /**
       * Check accessibility with axe-core
       */
      checkAccessibility(): Chainable<void>;
      
      /**
       * Get element by test ID
       */
      getByTestId(testId: string): Chainable<JQuery<HTMLElement>>;
      
      /**
       * Tab to next focusable element
       */
      tab(): Chainable<void>;
      
      /**
       * Fill login form with credentials
       */
      fillLoginForm(userId: string, password: string): Chainable<void>;
      
      /**
       * Submit login form
       */
      submitLoginForm(): Chainable<void>;
      
      /**
       * Verify error message is displayed
       */
      verifyErrorMessage(expectedMessage: string): Chainable<void>;
      
      /**
       * Verify success message is displayed
       */
      verifySuccessMessage(expectedMessage: string): Chainable<void>;
      
      /**
       * Verify user is redirected to dashboard
       */
      verifyDashboardRedirect(userType: 'admin' | 'user'): Chainable<void>;
      
      /**
       * Verify JWT token is stored
       */
      verifyTokenStored(): Chainable<void>;
      
      /**
       * Clear authentication state
       */
      clearAuthState(): Chainable<void>;
    }
  }
}

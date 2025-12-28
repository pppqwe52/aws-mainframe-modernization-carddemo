/// <reference types="cypress" />

declare namespace Cypress {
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

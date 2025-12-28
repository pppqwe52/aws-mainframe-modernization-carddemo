describe('Login Basic Tests', () => {
  beforeEach(() => {
    // Handle uncaught exceptions from the application
    cy.on('uncaught:exception', (err, runnable) => {
      // Ignore errors related to undefined user in dashboard
      if (err.message.includes('Cannot read properties of undefined (reading \'user\')')) {
        return false;
      }
      return true;
    });

    cy.intercept('GET', '/api/actuator/health', { statusCode: 200, body: { status: 'UP' } });
    cy.intercept('POST', '/api/v1/auth/signin', { 
      statusCode: 401, 
      body: { success: false, message: '使用者 ID 或密碼錯誤' } 
    }).as('defaultSignin');
    
    cy.visit('http://localhost/login');
    cy.wait(3000);
  });

  it('should display login form elements', () => {
    cy.get('[data-testid="user-id-input"]', { timeout: 10000 }).should('be.visible');
    cy.get('[data-testid="password-input"]', { timeout: 10000 }).should('be.visible');
    cy.get('[data-testid="login-button"]', { timeout: 10000 }).should('be.visible');
    cy.get('[data-testid="system-title"]', { timeout: 10000 }).should('be.visible');
  });

  it('should type in user ID field', () => {
    cy.get('[data-testid="user-id-input"]').type('USER0001');
    cy.get('[data-testid="user-id-input"]').should('contain.value', 'USER0001');
  });

  it('should type in password field', () => {
    cy.get('[data-testid="password-input"]').type('PASSWORD');
    cy.get('[data-testid="password-input"]').should('contain.value', 'PASSWORD');
  });

  it('should show error for empty User ID', () => {
    cy.get('[data-testid="password-input"]').type('password123');
    cy.get('[data-testid="login-button"]').click();
    // Check for any error message that appears
    cy.get('[data-testid="error-message"]', { timeout: 5000 })
      .should('be.visible');
  });

  it('should handle successful login', () => {
    // Mock successful login and user data
    cy.intercept('POST', '/api/v1/auth/signin', {
      statusCode: 200,
      body: {
        success: true,
        message: 'Login successful',
        data: {
          token: 'mock.jwt.token',
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U'
        }
      }
    }).as('successfulLogin');

    // Mock the current user endpoint for dashboard
    cy.intercept('GET', '/api/v1/auth/me', {
      statusCode: 200,
      body: {
        success: true,
        data: {
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U'
        }
      }
    }).as('getCurrentUser');

    cy.get('[data-testid="user-id-input"]').type('USER0001');
    cy.get('[data-testid="password-input"]').type('PASSWORD');
    cy.get('[data-testid="login-button"]').click();
    
    cy.wait('@successfulLogin');
    cy.url({ timeout: 10000 }).should('include', '/dashboard');
  });
});

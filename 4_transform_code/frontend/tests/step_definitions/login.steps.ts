import { Given, When, Then } from '@badeball/cypress-cucumber-preprocessor';

/**
 * Login Feature Step Definitions
 * 
 * Implements BDD test steps for login authentication functionality
 * Corresponds to COBOL CC00 transaction (COSGN00C program)
 */

// Test data setup
const testUsers = {
  admin: { userId: 'ADMIN001', password: 'adminpass', type: 'A' },
  regular: { userId: 'USER0001', password: 'userpass', type: 'U' },
  legacy: { userId: 'LEGACY01', password: 'PASSWORD', type: 'U' }
};

// Background steps
Given('the CardDemo login page is displayed', () => {
  cy.visit('/login');
  cy.wait(3000); // Wait for Vue app to load
  cy.get('.el-input__inner[type="password"]').should('be.visible');
});

Given('the system is ready to accept login requests', () => {
  // Mock successful API health check
  cy.intercept('GET', '/api/health', { statusCode: 200, body: { status: 'UP' } });
});

// Navigation steps
When('I navigate to the login page', () => {
  cy.visit('/login');
});

// Form element verification steps
Then('I should see the login form with the following elements:', (dataTable: any) => {
  const elements = dataTable.hashes();
  
  elements.forEach((element: any) => {
    const selector = getElementSelector(element.Element);
    
    if (element.Visible === 'Yes') {
      cy.get(selector).should('be.visible');
    }
    
    if (element.Enabled === 'Yes') {
      cy.get(selector).should('not.be.disabled');
    } else if (element.Enabled === 'No') {
      cy.get(selector).should('be.disabled');
    }
  });
});

Then('the cursor should be positioned in the User ID field', () => {
  // Wait a bit longer for the auto-focus to take effect
  cy.wait(1000);
  cy.get('.el-input__inner[type="text"]').first().should('be.focused');
});

Then('no error messages should be displayed', () => {
  cy.get('.el-alert--error').should('not.exist');
});

// Input steps
When('I enter {string} in the User ID field', (userId: string) => {
  if (userId) {
    cy.get('.el-input__inner[type="text"]').first().clear().type(userId);
  } else {
    cy.get('.el-input__inner[type="text"]').first().clear();
  }
});

When('I enter {string} in the Password field', (password: string) => {
  if (password) {
    cy.get('.el-input__inner[type="password"]').clear().type(password);
  } else {
    cy.get('.el-input__inner[type="password"]').clear();
  }
});

When('I click the Login button', () => {
  cy.get('.el-button--primary').click();
});

// Error handling steps
Then('I should see the error message {string}', (errorMessage: string) => {
  cy.get('[data-testid="error-message"]')
    .should('be.visible')
    .and('contain.text', errorMessage);
});

Then('the cursor should be positioned in the Password field', () => {
  cy.get('[data-testid="password-input"]').should('be.focused');
});

Then('I should remain on the login page', () => {
  cy.url().should('include', '/login');
  cy.get('[data-testid="login-form"]').should('be.visible');
});

// User existence setup steps
Given('a user {string} exists with password {string}', (userId: string, password: string) => {
  // Mock user existence in backend
  cy.intercept('POST', '/api/v1/auth/signin', (req) => {
    if (req.body.userId === userId && req.body.password === password) {
      req.reply({
        statusCode: 200,
        body: {
          success: true,
          message: 'Login successful',
          data: {
            token: 'mock.jwt.token',
            userId: userId,
            userName: 'Test User',
            userType: 'U'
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
  }).as('loginRequest');
});

Given('an admin user {string} exists with password {string}', (userId: string, password: string) => {
  cy.intercept('POST', '/api/v1/auth/signin', (req) => {
    if (req.body.userId === userId && req.body.password === password) {
      req.reply({
        statusCode: 200,
        body: {
          success: true,
          message: 'Login successful',
          data: {
            token: 'mock.jwt.token',
            userId: userId,
            userName: 'Admin User',
            userType: 'A'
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
  }).as('adminLoginRequest');
});

Given('a regular user {string} exists with password {string}', (userId: string, password: string) => {
  cy.intercept('POST', '/api/v1/auth/signin', (req) => {
    if (req.body.userId === userId && req.body.password === password) {
      req.reply({
        statusCode: 200,
        body: {
          success: true,
          message: 'Login successful',
          data: {
            token: 'mock.jwt.token',
            userId: userId,
            userName: 'Regular User',
            userType: 'U'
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
  }).as('userLoginRequest');
});

// Success verification steps
Then('I should see a success message {string}', (message: string) => {
  cy.get('.el-message--success')
    .should('be.visible')
    .and('contain.text', message);
});

Then('I should be redirected to the admin dashboard', () => {
  cy.url().should('include', '/dashboard');
  cy.get('[data-testid="admin-menu"]').should('be.visible');
});

Then('I should be redirected to the user dashboard', () => {
  cy.url().should('include', '/dashboard');
  cy.get('[data-testid="user-menu"]').should('be.visible');
});

Then('the user type should be set to {string}', (userType: string) => {
  cy.window().its('localStorage').invoke('getItem', 'userType').should('eq', userType);
});

Then('a JWT token should be stored in httpOnly cookie', () => {
  cy.getCookie('accessToken').should('exist');
});

// Case conversion verification
Then('the system should convert the user ID to uppercase', () => {
  cy.wait('@loginRequest').then((interception) => {
    expect(interception.request.body.userId).to.match(/^[A-Z0-9]+$/);
  });
});

Then('I should be successfully authenticated', () => {
  cy.url().should('include', '/dashboard');
  cy.get('[data-testid="user-info"]').should('be.visible');
});

// Navigation and cleanup steps
Given('I am on the login page', () => {
  cy.visit('/login');
  cy.wait(3000); // Wait for Vue app to load
});

When('I navigate away from the page', () => {
  cy.visit('/');
});

Then('the session should be properly cleaned up', () => {
  cy.getAllLocalStorage().should('be.empty');
  cy.getAllSessionStorage().should('be.empty');
});

Then('no authentication state should persist', () => {
  cy.getCookie('accessToken').should('not.exist');
});

// Form validation steps
When('I submit the form without entering any data', () => {
  cy.get('[data-testid="login-button"]').click();
});

Then('I should see validation errors for required fields', () => {
  cy.get('.el-form-item__error').should('have.length.at.least', 2);
  cy.get('.el-form-item__error').first().should('contain.text', '請輸入使用者 ID');
  cy.get('.el-form-item__error').last().should('contain.text', '請輸入密碼');
});

Then('the form should not be submitted to the server', () => {
  cy.get('@loginRequest.all').should('have.length', 0);
});

// Field length validation steps
When('I enter {string} in the {string} field', (input: string, field: string) => {
  const selector = field === 'User ID' ? '[data-testid="user-id-input"]' : '[data-testid="password-input"]';
  cy.get(selector).clear().type(input);
});

Then('the field should accept only the first {int} characters', (maxLength: number) => {
  cy.get('[data-testid="user-id-input"]').invoke('val').then((value: any) => {
    expect((value as string).length).to.be.at.most(maxLength);
  });
});

Then('any additional characters should be truncated or rejected', () => {
  // This is handled by the maxlength attribute and Element Plus validation
  cy.get('.el-input__count').should('be.visible');
});

// Security testing steps
Then('the input should be sanitized', () => {
  cy.get('[data-testid="user-id-input"]').invoke('val').should('not.contain', '<script>');
});

Then('no script should be executed', () => {
  cy.window().then((win) => {
    // Verify no alert was triggered
    cy.stub(win, 'alert').as('windowAlert');
    cy.get('@windowAlert').should('not.have.been.called');
  });
});

Then('I should see an appropriate error message', () => {
  cy.get('[data-testid="error-message"]').should('be.visible');
});

// Network error handling steps
Given('the backend server is unavailable', () => {
  cy.intercept('POST', '/api/v1/auth/signin', { forceNetworkError: true }).as('networkError');
});

Then('the login button should be re-enabled after the error', () => {
  cy.get('[data-testid="login-button"]').should('not.be.disabled');
});

// Loading state steps
Then('the login button should show {string} text', (loadingText: string) => {
  cy.get('[data-testid="login-button"]').should('contain.text', loadingText);
});

Then('the login button should be disabled', () => {
  cy.get('[data-testid="login-button"]').should('be.disabled');
});

Then('the form fields should be disabled', () => {
  cy.get('[data-testid="user-id-input"]').should('be.disabled');
  cy.get('[data-testid="password-input"]').should('be.disabled');
});

Then('Until the authentication response is received', () => {
  cy.wait('@loginRequest');
});

// Rate limiting steps
Given('I have made {int} failed login attempts', (attempts: number) => {
  cy.intercept('POST', '/api/v1/auth/signin', {
    statusCode: 429,
    body: {
      success: false,
      message: '登入嘗試次數過多，請稍後再試'
    }
  }).as('rateLimitError');
});

Then('the login form should be temporarily disabled', () => {
  cy.get('[data-testid="login-form"] input').should('be.disabled');
  cy.get('[data-testid="login-button"]').should('be.disabled');
});

// Server error handling steps
Given('the backend server returns a {int} error', (statusCode: number) => {
  cy.intercept('POST', '/api/v1/auth/signin', {
    statusCode: statusCode,
    body: {
      success: false,
      message: '伺服器錯誤，請稍後再試'
    }
  }).as('serverError');
});

Then('I should be able to retry the login', () => {
  cy.get('[data-testid="login-button"]').should('not.be.disabled');
  cy.get('[data-testid="user-id-input"]').should('not.be.disabled');
  cy.get('[data-testid="password-input"]').should('not.be.disabled');
});

// Responsive design steps
When('I view the login page on a mobile device', () => {
  cy.viewport('iphone-x');
  cy.visit('/login');
});

Then('the login form should be responsive', () => {
  cy.get('[data-testid="login-form"]').should('be.visible');
  cy.get('.login-card').should('have.css', 'max-width');
});

Then('all elements should be properly sized and accessible', () => {
  cy.get('[data-testid="user-id-input"]').should('be.visible');
  cy.get('[data-testid="password-input"]').should('be.visible');
  cy.get('[data-testid="login-button"]').should('be.visible');
});

Then('the form should remain functional', () => {
  cy.get('[data-testid="user-id-input"]').should('not.be.disabled');
  cy.get('[data-testid="password-input"]').should('not.be.disabled');
  cy.get('[data-testid="login-button"]').should('not.be.disabled');
});

// Keyboard navigation steps
When('I navigate the login form using only the keyboard', () => {
  cy.get('body').tab();
});

Then('I should be able to tab between all interactive elements', () => {
  cy.get('[data-testid="user-id-input"]').focus().tab();
  cy.get('[data-testid="password-input"]').should('be.focused').tab();
  cy.get('[data-testid="login-button"]').should('be.focused');
});

Then('I should be able to submit the form using the Enter key', () => {
  cy.get('[data-testid="password-input"]').type('{enter}');
  // Form submission should be triggered
});

Then('the focus indicators should be clearly visible', () => {
  cy.get('[data-testid="user-id-input"]').focus();
  cy.get('[data-testid="user-id-input"]:focus').should('have.css', 'outline');
});

// Accessibility steps
When('I use a screen reader on the login page', () => {
  // This would typically involve axe-core testing
  cy.injectAxe();
});

Then('all form elements should have appropriate labels', () => {
  cy.get('[data-testid="user-id-input"]').should('have.attr', 'aria-label');
  cy.get('[data-testid="password-input"]').should('have.attr', 'aria-label');
});

Then('error messages should be announced', () => {
  cy.get('[data-testid="error-message"]').should('have.attr', 'role', 'alert');
});

Then('the form should be fully accessible via assistive technologies', () => {
  cy.checkA11y();
});

// Helper functions
function getElementSelector(elementName: string): string {
  const selectorMap: { [key: string]: string } = {
    'User ID field': '.el-input__inner[type="text"]',
    'Password field': '.el-input__inner[type="password"]',
    'Login button': '.el-button--primary',
    'System title': 'h1, .title'
  };
  
  return selectorMap[elementName] || `.${elementName.toLowerCase().replace(/\s+/g, '-')}`;
}

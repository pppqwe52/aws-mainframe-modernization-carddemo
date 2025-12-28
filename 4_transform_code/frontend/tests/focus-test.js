// Simple focus test
describe('Login Focus Test', () => {
  it('should focus the User ID field on page load', () => {
    cy.visit('http://localhost:3000/login');
    cy.wait(3000); // Wait for Vue app to load
    
    // Check if the User ID input field is focused
    cy.get('.el-input__inner[type="text"]').first().should('be.focused');
  });
});

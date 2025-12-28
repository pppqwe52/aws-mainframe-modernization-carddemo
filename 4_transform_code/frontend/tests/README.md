# CardDemo Login Authentication Tests

This directory contains comprehensive test suites for the CardDemo login authentication functionality, corresponding to the COBOL CC00 transaction (COSGN00C program).

## Test Structure

```
tests/
├── features/                    # BDD Gherkin feature files
│   └── login.feature           # Login authentication scenarios
├── step_definitions/           # Cypress step definitions
│   └── login.steps.ts         # Implementation of Gherkin steps
├── support/                   # Test support files
│   ├── e2e.ts                # Global test configuration
│   └── commands.ts           # Custom Cypress commands
├── fixtures/                  # Test data and configuration
│   └── testData.ts           # Test users and scenarios
├── cypress.config.ts         # Cypress configuration
└── package.json             # Test dependencies and scripts
```

## Test Coverage

### Java Unit Tests (Backend)

Located in `backend/src/test/java/com/carddemo/`:

1. **AuthServiceTest.java** - Service layer unit tests
   - FR-005: User ID validation
   - FR-006: Password validation  
   - FR-009, FR-014: User not found handling
   - FR-010, FR-015: Password verification
   - FR-011, FR-012: Admin user authentication
   - FR-011, FR-013: Regular user authentication
   - Legacy password migration
   - Edge cases and error handling

2. **AuthControllerTest.java** - REST API integration tests
   - HTTP endpoint validation
   - Request/response handling
   - Cookie management
   - Error response formatting

### BDD Frontend Tests (Gherkin + Cypress)

Located in `frontend/tests/`:

1. **login.feature** - Comprehensive BDD scenarios
   - Initial screen display (FR-001, FR-002)
   - Field validation (FR-005, FR-006)
   - Authentication success/failure (FR-009-FR-016)
   - User type routing (FR-012, FR-013)
   - Security testing (XSS prevention)
   - Accessibility compliance
   - Responsive design
   - Error handling

## Prerequisites

### Backend Tests
- Java 17+
- Maven 3.9+
- Spring Boot Test dependencies

### Frontend Tests  
- Node.js 18+
- npm or yarn
- Chrome/Firefox browser

## Installation

### Backend Test Setup
```bash
cd backend
mvn clean install
```

### Frontend Test Setup
```bash
cd frontend/tests
npm install
```

## Running Tests

### Java Unit Tests
```bash
# Run all authentication tests
cd backend
mvn test -Dtest="*Auth*Test"

# Run specific test class
mvn test -Dtest="AuthServiceTest"

# Run with coverage report
mvn test jacoco:report
```

### BDD Frontend Tests
```bash
cd frontend/tests

# Run all BDD tests headlessly
npm run test:bdd

# Open Cypress Test Runner
npm run test:bdd:open

# Run in specific browser
npm run test:bdd:chrome
npm run test:bdd:firefox

# Run headless
npm run test:bdd:headless
```

## Test Configuration

### Environment Variables

Create `.env` file in `frontend/tests/`:
```env
CYPRESS_baseUrl=http://localhost
CYPRESS_apiUrl=http://localhost:8080/api
CYPRESS_enableA11yTesting=true
CYPRESS_enableVisualTesting=false
```

### Test Users

The tests use predefined test users from `testData.ts`:

| User ID   | Password  | Type | Description |
|-----------|-----------|------|-------------|
| ADMIN001  | adminpass | A    | Administrator |
| USER0001  | userpass  | U    | Regular user |
| LEGACY01  | PASSWORD  | U    | Legacy user |

## Test Scenarios

### Functional Requirements Coverage

| FR Code | Description | Test Type | Status |
|---------|-------------|-----------|--------|
| FR-001  | First entry check | Unit + BDD | ✅ |
| FR-002  | Initialize screen | BDD | ✅ |
| FR-005  | User ID validation | Unit + BDD | ✅ |
| FR-006  | Password validation | Unit + BDD | ✅ |
| FR-009  | User file query | Unit | ✅ |
| FR-010  | Password comparison | Unit | ✅ |
| FR-011  | User type check | Unit | ✅ |
| FR-012  | Admin routing | Unit + BDD | ✅ |
| FR-013  | User routing | Unit + BDD | ✅ |
| FR-014  | User not found | Unit + BDD | ✅ |
| FR-015  | Wrong password | Unit + BDD | ✅ |

### Additional Test Coverage

- **Security**: XSS prevention, input sanitization
- **Accessibility**: WCAG compliance, screen reader support
- **Performance**: Loading states, timeout handling
- **Responsive**: Mobile/desktop compatibility
- **Error Handling**: Network errors, server errors
- **Edge Cases**: Boundary values, special characters

## Test Reports

### Backend Reports
- JUnit XML: `backend/target/surefire-reports/`
- Coverage: `backend/target/site/jacoco/`

### Frontend Reports
- Cypress: `frontend/tests/cypress/reports/`
- Cucumber HTML: `frontend/tests/cypress/reports/cucumber-html-report.html`
- Screenshots: `frontend/tests/cypress/screenshots/`
- Videos: `frontend/tests/cypress/videos/`

## Continuous Integration

### GitHub Actions Example
```yaml
name: Authentication Tests

on: [push, pull_request]

jobs:
  backend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
      - run: cd backend && mvn test -Dtest="*Auth*Test"
      
  frontend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '18'
      - run: cd frontend/tests && npm ci
      - run: cd frontend/tests && npm run test:bdd:headless
```

## Debugging Tests

### Backend Debugging
```bash
# Run with debug output
mvn test -Dtest="AuthServiceTest" -X

# Run specific test method
mvn test -Dtest="AuthServiceTest#shouldAuthenticateAdminUser"
```

### Frontend Debugging
```bash
# Open Cypress with debug mode
DEBUG=cypress:* npm run test:bdd:open

# Run with verbose logging
npm run test:bdd -- --config video=true,screenshotOnRunFailure=true
```

## Best Practices

### Test Data Management
- Use isolated test data for each scenario
- Clean up state between tests
- Mock external dependencies consistently

### Test Maintenance
- Keep tests focused and atomic
- Use descriptive test names
- Update tests when requirements change
- Maintain test documentation

### Performance
- Run tests in parallel when possible
- Use appropriate timeouts
- Optimize test data setup

## Troubleshooting

### Common Issues

1. **Tests fail with network errors**
   - Ensure backend is running on port 8080
   - Check API endpoint configuration

2. **Cypress tests timeout**
   - Increase timeout values in cypress.config.ts
   - Check element selectors are correct

3. **Authentication mocks not working**
   - Verify interceptor setup in step definitions
   - Check request/response format matches API

### Getting Help

- Check test logs in `cypress/logs/`
- Review screenshots for visual debugging
- Use Cypress Test Runner for interactive debugging
- Consult team documentation for project-specific setup

## Contributing

When adding new tests:

1. Follow existing naming conventions
2. Add appropriate test data to `testData.ts`
3. Update this README with new scenarios
4. Ensure tests are deterministic and isolated
5. Add proper error handling and cleanup

# E2E Tests - Quick Start Guide

## Overview

This directory contains End-to-End (E2E) tests for the CardDemo modernization project using Playwright.

## Test Files

- **signin.spec.ts** - Sign-in flow tests (11 scenarios)
- **dashboard.spec.ts** - Dashboard/menu flow tests (13 scenarios)

## Prerequisites

### 1. Install Dependencies

```bash
npm install
```

### 2. Install Playwright Browsers

```bash
npx playwright install
```

### 3. Backend Requirements

The tests require a running backend API with test users:
- `USER0001` / `PASSWORD` (Regular User)
- `ADMIN001` / `PASSWORD` (Admin User)

**Note**: The Playwright config will automatically start the frontend dev server.

## Running Tests

### Run All Tests

```bash
npm run test:e2e
```

### Run Specific Browser

```bash
# Chromium only
npx playwright test --project=chromium

# Firefox only
npx playwright test --project=firefox

# WebKit only
npx playwright test --project=webkit
```

### Run Specific Test File

```bash
# Sign-in tests only
npx playwright test signin.spec.ts

# Dashboard tests only
npx playwright test dashboard.spec.ts
```

### Run Specific Test

```bash
# Run test by name
npx playwright test -g "一般使用者成功登入"
```

### Debug Mode

```bash
# Run in headed mode (see browser)
npx playwright test --headed

# Run in debug mode (step through)
npx playwright test --debug

# Debug specific test
npx playwright test --debug -g "一般使用者成功登入"
```

### UI Mode (Interactive)

```bash
# Open Playwright UI for interactive testing
npx playwright test --ui
```

## Test Reports

### View HTML Report

```bash
npx playwright show-report
```

### Generate Report

```bash
npx playwright test --reporter=html
```

## Test Coverage

### Sign-in Tests (signin.spec.ts)

✅ Successful sign-in (regular user & admin)  
✅ Failed sign-in (invalid user & wrong password)  
✅ Form validation (empty fields)  
✅ Input restrictions (length, uppercase)  
✅ Loading states  
✅ Keyboard navigation  
✅ Accessibility features  

### Dashboard Tests (dashboard.spec.ts)

✅ Menu permission filtering  
✅ Menu option display  
✅ Navigation handling  
✅ Sign-out functionality  
✅ User information display  
✅ Responsive layout  
✅ Protected routes  
✅ Accessibility features  

## Troubleshooting

### Tests Fail with "Connection Refused"

**Problem**: Backend API is not running.

**Solution**: Start the backend server or configure API mocking.

### Tests Fail with "User Not Found"

**Problem**: Test users don't exist in database.

**Solution**: Run database migrations and seed test data.

### Tests Timeout

**Problem**: Application is slow to load or respond.

**Solution**: 
- Increase timeout in `playwright.config.ts`
- Check network conditions
- Verify backend performance

### Browser Not Installed

**Problem**: Playwright browsers not installed.

**Solution**:
```bash
npx playwright install --with-deps
```

## CI/CD Integration

### GitHub Actions Example

```yaml
- name: Install dependencies
  run: npm ci

- name: Install Playwright browsers
  run: npx playwright install --with-deps

- name: Run E2E tests
  run: npm run test:e2e

- name: Upload test results
  if: always()
  uses: actions/upload-artifact@v3
  with:
    name: playwright-report
    path: playwright-report/
```

## Configuration

Test configuration is in `playwright.config.ts`:

- **Base URL**: `http://localhost:3000`
- **Timeout**: 30 seconds per test
- **Retries**: 2 in CI, 0 locally
- **Browsers**: Chromium, Firefox, WebKit
- **Screenshots**: On failure
- **Videos**: On failure
- **Traces**: On first retry

## Best Practices

1. **Run tests locally** before pushing
2. **Keep tests independent** - each test should work in isolation
3. **Use descriptive names** - test names should explain what they test
4. **Wait for elements** - use proper wait strategies
5. **Clean up state** - ensure tests don't affect each other
6. **Document changes** - update tests when features change

## Resources

- [Playwright Documentation](https://playwright.dev/)
- [Test Design Document](../../../.kiro/specs/carddemo-modernization/design.md)
- [Requirements Document](../../../.kiro/specs/carddemo-modernization/requirements.md)
- [Implementation Summary](./E2E_TEST_IMPLEMENTATION_SUMMARY.md)

## Support

For issues or questions:
1. Check the [Implementation Summary](./E2E_TEST_IMPLEMENTATION_SUMMARY.md)
2. Review test comments for property and requirement references
3. Consult the design and requirements documents
4. Check Playwright documentation for API details

---

**Last Updated**: 2025-12-15  
**Test Count**: 72 tests (24 scenarios × 3 browsers)  
**Status**: ✅ Ready for execution

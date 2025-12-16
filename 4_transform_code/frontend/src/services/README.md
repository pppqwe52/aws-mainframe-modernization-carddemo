# Services Layer

This directory contains the API service layer for the CardDemo frontend application.

## Overview

The services layer provides a clean abstraction for all backend API interactions, including:
- HTTP client configuration with interceptors
- Authentication services (sign-in, sign-out)
- Menu services (fetching menu options)

## Files

### `apiClient.ts`
Axios HTTP client configuration with:
- Base URL from environment variables
- 10-second timeout
- Request interceptor for automatic JWT token injection
- Response interceptor for 401 error handling

**Requirements**: 7.1, 7.2

### `authService.ts`
Authentication-related API calls:
- `signin(credentials)` - User sign-in with JWT token storage
- `signout()` - User sign-out with token cleanup
- `getToken()` - Retrieve current JWT token
- `isAuthenticated()` - Check authentication status

**Requirements**: 1.6, 2.8, 3.5

### `menuService.ts`
Menu-related API calls:
- `getMenuOptions()` - Fetch menu options filtered by user permissions
- `isOptionAvailable()` - Check if a menu option is available
- `getOptionByNumber()` - Get specific menu option
- `filterByAvailability()` - Filter options by availability

**Requirements**: 4.2

### `index.ts`
Barrel export file for clean imports throughout the application.

## Usage Examples

### Authentication

```typescript
import { authService } from '@/services';

// Sign in
try {
  const response = await authService.signin({
    userId: 'USER0001',
    password: 'PASSWORD'
  });
  console.log('Signed in:', response.userName);
} catch (error) {
  console.error('Sign-in failed:', error);
}

// Sign out
await authService.signout();

// Check authentication
if (authService.isAuthenticated()) {
  console.log('User is authenticated');
}
```

### Menu Options

```typescript
import { menuService } from '@/services';

// Get menu options (automatically filtered by user type)
try {
  const options = await menuService.getMenuOptions();
  console.log('Available options:', options);
} catch (error) {
  console.error('Failed to fetch menu:', error);
}

// Check if option is available
const isAvailable = menuService.isOptionAvailable(options, 1);

// Get specific option
const option = menuService.getOptionByNumber(options, 1);
```

### Direct API Client Usage

```typescript
import { apiClient } from '@/services';

// Make custom API calls
const response = await apiClient.get('/custom/endpoint');
const data = await apiClient.post('/custom/endpoint', { data: 'value' });
```

## Error Handling

All services use the configured `apiClient` which automatically:
1. Adds JWT token to requests (if available)
2. Redirects to sign-in page on 401 errors
3. Clears authentication state on unauthorized access

Services throw errors that should be caught by the calling code:

```typescript
try {
  await authService.signin(credentials);
} catch (error) {
  if (axios.isAxiosError(error)) {
    const message = error.response?.data?.message || 'An error occurred';
    // Handle error appropriately
  }
}
```

## Testing

Services can be tested using MSW (Mock Service Worker) to mock API responses:

```typescript
import { rest } from 'msw';
import { setupServer } from 'msw/node';
import { authService } from '@/services';

const server = setupServer(
  rest.post('/api/auth/signin', (req, res, ctx) => {
    return res(ctx.json({
      success: true,
      data: { token: 'mock-token', userId: 'USER0001' }
    }));
  })
);

beforeAll(() => server.listen());
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

test('signin should return user data', async () => {
  const result = await authService.signin({
    userId: 'USER0001',
    password: 'PASSWORD'
  });
  expect(result.token).toBe('mock-token');
});
```

## Correctness Properties

The services layer implements several correctness properties:

- **Property 18**: HTTP interceptor automatically injects JWT token into all requests
- **Property 19**: 401 errors automatically clear auth state and redirect to sign-in
- **Property 11**: JWT token is automatically stored in localStorage on successful sign-in
- **Property 8**: Sign-out clears authentication state from localStorage
- **Property 13**: Menu options are filtered by user permissions

## Related Files

- Types: `src/types/auth.ts`, `src/types/menu.ts`
- Stores: `src/stores/authStore.ts` (to be implemented)
- Hooks: `src/hooks/useAuth.ts`, `src/hooks/useMenu.ts` (to be implemented)

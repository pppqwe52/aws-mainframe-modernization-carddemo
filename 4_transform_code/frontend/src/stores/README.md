# Authentication Store

This directory contains the Zustand state management stores for the CardDemo frontend application.

## authStore

The `authStore` manages authentication state across the application using Zustand with persistence middleware.

### Features

- **Centralized Authentication State**: Single source of truth for user authentication
- **Persistent Sessions**: User authentication persists across browser sessions via localStorage
- **Loading States**: Built-in loading state management for async operations
- **Error Handling**: Centralized error state for authentication failures
- **Type Safety**: Full TypeScript support with strict typing

### Usage

#### Basic Usage

```typescript
import { useAuthStore } from '@/stores/authStore';

function MyComponent() {
  const { user, isAuthenticated, isLoading, error, signin, signout, clearError } = useAuthStore();

  // Check if user is authenticated
  if (isAuthenticated) {
    console.log('Logged in as:', user?.userName);
  }

  // Handle sign in
  const handleSignin = async () => {
    try {
      await signin({ userId: 'USER0001', password: 'PASSWORD' });
      // User is now authenticated
    } catch (error) {
      // Error is automatically set in store
      console.error('Sign in failed:', error);
    }
  };

  // Handle sign out
  const handleSignout = () => {
    signout();
    // User is now logged out
  };

  return (
    <div>
      {error && <Alert onClose={clearError}>{error}</Alert>}
      {isLoading && <Spinner />}
      {isAuthenticated ? (
        <button onClick={handleSignout}>Sign Out</button>
      ) : (
        <button onClick={handleSignin}>Sign In</button>
      )}
    </div>
  );
}
```

#### Selective State Subscription

For better performance, you can subscribe to only the state you need:

```typescript
// Only subscribe to user
const user = useAuthStore((state) => state.user);

// Only subscribe to authentication status
const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

// Only subscribe to error
const error = useAuthStore((state) => state.error);
```

#### Using Actions Outside Components

You can access store actions outside of React components:

```typescript
import { useAuthStore } from '@/stores/authStore';

// In a utility function or middleware
async function checkAuth() {
  const { isAuthenticated, user } = useAuthStore.getState();
  
  if (!isAuthenticated) {
    throw new Error('Not authenticated');
  }
  
  return user;
}

// Sign out programmatically
function forceSignout() {
  useAuthStore.getState().signout();
}
```

### State Structure

```typescript
interface AuthState {
  user: User | null;              // Current authenticated user
  isAuthenticated: boolean;       // Whether user is authenticated
  isLoading: boolean;             // Whether auth operation is in progress
  error: string | null;           // Current error message
  signin: (credentials) => Promise<void>;  // Sign in action
  signout: () => void;            // Sign out action
  clearError: () => void;         // Clear error action
}
```

### Persistence

The store uses Zustand's `persist` middleware to save authentication state to localStorage:

- **Persisted**: `user`, `isAuthenticated`
- **Not Persisted**: `isLoading`, `error` (transient states)
- **Storage Key**: `auth-storage`

This means users remain logged in even after closing and reopening the browser.

### Properties Validated

- **Property 8**: 認證狀態清除 (Authentication state clearing on signout)
- **Property 11**: Token 自動儲存 (Automatic token storage via authService)

### Requirements

- Requirements 3.5: JWT Token storage in localStorage
- Requirements 3.6: Zustand state management integration
- Requirements 4.6: Authentication state persistence

### Testing

The store is fully tested with unit tests covering:
- Initial state
- Sign in success and failure
- Loading state management
- Error handling
- Sign out functionality
- State persistence
- Error clearing

Run tests with:
```bash
npm test authStore.test.ts
```

### Integration with Other Services

The authStore integrates with:
- **authService**: Handles actual API calls for signin/signout
- **apiClient**: Automatically includes JWT token in requests
- **React Router**: Can be used in route guards for protected routes
- **React Query**: Can be used to invalidate queries on auth state changes

### Example: Protected Route

```typescript
import { Navigate } from 'react-router-dom';
import { useAuthStore } from '@/stores/authStore';

function ProtectedRoute({ children }) {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  
  if (!isAuthenticated) {
    return <Navigate to="/signin" replace />;
  }
  
  return children;
}
```

### Example: User Type Based Rendering

```typescript
import { useAuthStore } from '@/stores/authStore';

function AdminPanel() {
  const user = useAuthStore((state) => state.user);
  
  if (user?.userType !== 'A') {
    return <div>Access Denied: Admin Only</div>;
  }
  
  return <div>Admin Panel Content</div>;
}
```

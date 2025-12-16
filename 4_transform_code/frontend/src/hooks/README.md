# React Custom Hooks

This directory contains custom React hooks for the CardDemo frontend application. These hooks provide reusable logic for authentication and menu management using React Query for data fetching and caching.

## Overview

The hooks are organized into two main categories:

1. **Authentication Hooks** (`useAuth.ts`) - Handle user authentication, sign-in, and sign-out operations
2. **Menu Hooks** (`useMenu.ts`) - Manage menu options and navigation based on user permissions

## Authentication Hooks

### `useAuth()`

A convenience wrapper around `useAuthStore` that provides access to the current authentication state.

```typescript
import { useAuth } from '@/hooks';

function MyComponent() {
  const { user, isAuthenticated, isLoading, error, signin, signout } = useAuth();
  
  if (!isAuthenticated) {
    return <Navigate to="/signin" />;
  }
  
  return <div>Welcome, {user?.userName}</div>;
}
```

**Returns:**
- `user`: Current authenticated user (null if not authenticated)
- `isAuthenticated`: Boolean indicating authentication status
- `isLoading`: Boolean indicating if an auth operation is in progress
- `error`: Error message (null if no error)
- `signin`: Function to sign in a user
- `signout`: Function to sign out the current user
- `clearError`: Function to clear error messages

### `useSignin()`

A React Query mutation hook for signing in users. Automatically updates the auth store and invalidates related queries on success.

```typescript
import { useSignin } from '@/hooks';
import { useNavigate } from 'react-router-dom';

function LoginForm() {
  const navigate = useNavigate();
  const signinMutation = useSignin();
  
  const handleSubmit = async (data: SigninRequest) => {
    try {
      await signinMutation.mutateAsync(data);
      navigate('/dashboard');
    } catch (error) {
      // Error is already handled by mutation
      console.error('Login failed:', error);
    }
  };
  
  return (
    <form onSubmit={handleSubmit}>
      {signinMutation.isPending && <Spinner />}
      {signinMutation.error && <Alert>{signinMutation.error.message}</Alert>}
      <button disabled={signinMutation.isPending}>Sign In</button>
    </form>
  );
}
```

**Features:**
- Automatic loading state management
- Error handling with detailed error messages
- Integration with authStore for global state updates
- Query cache invalidation on success
- No retry on authentication failures

**Properties Validated:**
- Property 4: JWT Token 完整性
- Property 11: Token 自動儲存

### `useSignout()`

A hook that returns a function to sign out the current user. Clears authentication state and query cache.

```typescript
import { useSignout } from '@/hooks';
import { useNavigate } from 'react-router-dom';

function Header() {
  const navigate = useNavigate();
  const signout = useSignout();
  
  const handleSignout = () => {
    signout();
    navigate('/signin');
  };
  
  return <button onClick={handleSignout}>Sign Out</button>;
}
```

**Features:**
- Automatic state cleanup through authStore
- Query cache clearing to remove sensitive data
- Token removal from localStorage

**Properties Validated:**
- Property 8: 認證狀態清除

## Menu Hooks

### `useMenuOptions()`

Fetches menu options from the backend with intelligent caching. Menu options are automatically filtered by the backend based on the user's type (Admin vs Regular User).

```typescript
import { useMenuOptions } from '@/hooks';

function DashboardPage() {
  const { data: menuOptions, isLoading, error } = useMenuOptions();
  
  if (isLoading) return <Spinner />;
  if (error) return <Alert>Failed to load menu</Alert>;
  
  return (
    <List>
      {menuOptions?.map(option => (
        <ListItem key={option.number}>
          <ListItemText primary={option.name} />
        </ListItem>
      ))}
    </List>
  );
}
```

**Features:**
- Automatic caching with 5-minute stale time
- Only fetches when user is authenticated
- Automatic refetch when user type changes
- Background refetching on window focus
- Smart retry logic (no retry on 401 errors)

**Properties Validated:**
- Property 13: 選單權限過濾

### `useMenuOptionAvailable(optionNumber)`

Checks if a specific menu option is available for the current user.

```typescript
import { useMenuOptionAvailable } from '@/hooks';

function AccountUpdateButton() {
  const { isAvailable, isLoading, option } = useMenuOptionAvailable(2);
  
  if (isLoading) return <Skeleton />;
  if (!isAvailable) return null;
  
  return (
    <Button onClick={() => navigate('/accounts/update')}>
      Update Account
    </Button>
  );
}
```

**Returns:**
- `isAvailable`: Boolean indicating if the option is available
- `isLoading`: Boolean indicating if data is loading
- `option`: The menu option object (undefined if not found)

**Properties Validated:**
- Property 14: 選單導航正確性

### `useFilteredMenuOptions(availableOnly)`

Returns menu options filtered by availability status.

```typescript
import { useFilteredMenuOptions } from '@/hooks';

function MenuList() {
  // Only show available options
  const { data: availableOptions, isLoading } = useFilteredMenuOptions(true);
  
  // Or show all options including "coming soon"
  const { data: allOptions } = useFilteredMenuOptions(false);
  
  return (
    <List>
      {availableOptions?.map(option => (
        <MenuItem key={option.number} option={option} />
      ))}
    </List>
  );
}
```

**Parameters:**
- `availableOnly` (boolean, default: true): If true, return only available options

### `useMenuOption(optionNumber)`

Fetches menu options and returns a specific option by its number.

```typescript
import { useMenuOption } from '@/hooks';

function MenuOptionDetail({ optionNumber }: { optionNumber: number }) {
  const { data: option, isLoading } = useMenuOption(optionNumber);
  
  if (isLoading) return <Spinner />;
  if (!option) return <NotFound />;
  
  return (
    <Card>
      <CardContent>
        <Typography variant="h5">{option.name}</Typography>
        <Typography>Program: {option.programName}</Typography>
        <Typography>
          Status: {option.isAvailable ? 'Available' : 'Coming Soon'}
        </Typography>
      </CardContent>
    </Card>
  );
}
```

**Returns:**
- All properties from `useMenuOptions()` plus:
- `data`: The specific menu option (undefined if not found)

## Testing

All hooks have comprehensive test coverage in their respective `.test.ts` files:

- `useAuth.test.ts` - Tests for authentication hooks
- `useMenu.test.ts` - Tests for menu hooks

Run tests with:

```bash
npm test src/hooks
```

## Requirements Validated

These hooks implement the following requirements from the design document:

- **Requirements 1.6, 2.8**: Authentication and sign-out functionality
- **Requirements 4.2, 4.3, 4.4**: Menu options and permission filtering
- **Requirements 4.5, 4.7**: Menu navigation and availability checking

## Integration

These hooks integrate with:

- **Zustand Store** (`@/stores/authStore`) - For global authentication state
- **React Query** (`@tanstack/react-query`) - For server state management and caching
- **Services** (`@/services/authService`, `@/services/menuService`) - For API calls

## Best Practices

1. **Always use hooks at the top level** of your React components
2. **Handle loading and error states** appropriately in your UI
3. **Use the provided hooks** instead of calling services directly
4. **Leverage React Query's caching** to minimize API calls
5. **Check authentication status** before rendering protected content

## Future Enhancements

Potential improvements for these hooks:

- Add optimistic updates for better UX
- Implement background sync for offline support
- Add more granular permission checking
- Support for role-based access control (RBAC)
- Add hooks for other menu operations (search, filter, etc.)

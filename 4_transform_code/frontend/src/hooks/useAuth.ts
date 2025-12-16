/**
 * Authentication Custom Hooks
 * 
 * This module provides React hooks for authentication operations using React Query.
 * These hooks integrate with the authStore for state management and provide
 * optimized data fetching, caching, and mutation handling.
 * 
 * Requirements: 1.6, 2.8
 * 
 * Properties validated:
 * - Property 4: JWT Token 完整性 (JWT Token integrity)
 * - Property 8: 認證狀態清除 (Authentication state clearing)
 * - Property 11: Token 自動儲存 (Automatic token storage)
 */

import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import type { SigninRequest } from '@/types/auth';

/**
 * Hook for user sign-in operation
 * 
 * Provides a mutation for signing in users with optimistic updates
 * and automatic state management through authStore.
 * 
 * Features:
 * - Automatic loading state management
 * - Error handling with detailed error messages
 * - Integration with authStore for global state updates
 * - Query cache invalidation on success
 * 
 * Property 4: JWT Token 完整性
 * Property 11: Token 自動儲存
 * Validates: Requirements 1.6, 3.5, 3.6
 * 
 * @returns React Query mutation object with signin function
 * 
 * @example
 * ```typescript
 * function LoginForm() {
 *   const signinMutation = useSignin();
 *   
 *   const handleSubmit = async (data: SigninRequest) => {
 *     try {
 *       await signinMutation.mutateAsync(data);
 *       navigate('/dashboard');
 *     } catch (error) {
 *       // Error is already handled by mutation
 *       console.error('Login failed:', error);
 *     }
 *   };
 *   
 *   return (
 *     <form onSubmit={handleSubmit}>
 *       {signinMutation.isPending && <Spinner />}
 *       {signinMutation.error && <Alert>{signinMutation.error.message}</Alert>}
 *       <button disabled={signinMutation.isPending}>Sign In</button>
 *     </form>
 *   );
 * }
 * ```
 */
export const useSignin = () => {
  const queryClient = useQueryClient();
  const { signin: setAuthState } = useAuthStore();

  return useMutation({
    /**
     * Mutation function that calls authStore signin
     * This triggers the authentication flow and updates global state
     */
    mutationFn: (credentials: SigninRequest) => setAuthState(credentials),

    /**
     * On successful sign-in, invalidate user-related queries
     * This ensures any cached user data is refreshed
     */
    onSuccess: () => {
      // Invalidate user-related queries to trigger refetch
      queryClient.invalidateQueries({ queryKey: ['user'] });
      queryClient.invalidateQueries({ queryKey: ['menu-options'] });
    },

    /**
     * Error handling is done by authStore
     * The error is re-thrown so calling code can handle it
     */
    onError: (error) => {
      console.error('Sign-in mutation error:', error);
    },

    /**
     * Don't retry sign-in on failure
     * Authentication failures are typically due to invalid credentials
     * which won't be resolved by retrying
     */
    retry: false,
  });
};

/**
 * Hook for user sign-out operation
 * 
 * Provides a function for signing out users with automatic
 * state cleanup and query cache clearing.
 * 
 * Features:
 * - Automatic state cleanup through authStore
 * - Query cache clearing to remove sensitive data
 * - Token removal from localStorage
 * 
 * Property 8: 認證狀態清除
 * Validates: Requirements 2.8, 4.6
 * 
 * @returns Function to trigger sign-out
 * 
 * @example
 * ```typescript
 * function Header() {
 *   const signout = useSignout();
 *   
 *   const handleSignout = () => {
 *     signout();
 *     navigate('/signin');
 *   };
 *   
 *   return (
 *     <button onClick={handleSignout}>
 *       Sign Out
 *     </button>
 *   );
 * }
 * ```
 */
export const useSignout = () => {
  const queryClient = useQueryClient();
  const { signout: clearAuthState } = useAuthStore();

  return () => {
    // Clear authentication state through authStore
    // This also calls authService.signout() to notify backend
    clearAuthState();

    // Clear all cached queries to remove sensitive data
    // This is important for security when user signs out
    queryClient.clear();

    // Note: Navigation to sign-in page should be handled by calling code
    // This allows flexibility in how sign-out is handled in different contexts
  };
};

/**
 * Hook to get current authentication state
 * 
 * Provides convenient access to authentication state from authStore.
 * This is a simple wrapper around useAuthStore for better ergonomics.
 * 
 * @returns Current authentication state
 * 
 * @example
 * ```typescript
 * function UserProfile() {
 *   const { user, isAuthenticated, isLoading, error } = useAuth();
 *   
 *   if (!isAuthenticated) {
 *     return <Navigate to="/signin" />;
 *   }
 *   
 *   return (
 *     <div>
 *       <h1>Welcome, {user?.userName}</h1>
 *       <p>User Type: {user?.userType === 'A' ? 'Admin' : 'User'}</p>
 *     </div>
 *   );
 * }
 * ```
 */
export const useAuth = () => {
  return useAuthStore();
};

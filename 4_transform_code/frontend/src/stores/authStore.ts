/**
 * Authentication State Store (Zustand)
 * 
 * This module provides centralized authentication state management using Zustand.
 * It handles user authentication state, loading states, and error handling.
 * 
 * The store uses the persist middleware to save authentication state to localStorage,
 * allowing users to remain logged in across browser sessions.
 * 
 * Requirements: 3.5, 3.6, 4.6
 * 
 * Properties validated:
 * - Property 8: 認證狀態清除 (Authentication state clearing)
 * - Property 11: Token 自動儲存 (Automatic token storage)
 */

import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { authService } from '@/services/authService';
import type { User, SigninRequest } from '@/types/auth';

/**
 * Authentication state interface
 * Defines the shape of the authentication store
 */
interface AuthState {
  /** Current authenticated user (null if not authenticated) */
  user: User | null;
  
  /** Whether the user is currently authenticated */
  isAuthenticated: boolean;
  
  /** Whether an authentication operation is in progress */
  isLoading: boolean;
  
  /** Current error message (null if no error) */
  error: string | null;
  
  /**
   * Sign in a user with credentials
   * 
   * Calls the authService to authenticate the user and updates the store state.
   * On success, sets the user and isAuthenticated to true.
   * On failure, sets the error message.
   * 
   * Property 11: Token 自動儲存
   * Validates: Requirements 1.6, 3.5, 3.6
   * 
   * @param credentials - User ID and password
   * @throws Error if authentication fails
   */
  signin: (credentials: SigninRequest) => Promise<void>;
  
  /**
   * Sign out the current user
   * 
   * Calls the authService to sign out and clears all authentication state.
   * This includes clearing the user, setting isAuthenticated to false,
   * and clearing any error messages.
   * 
   * Property 8: 認證狀態清除
   * Validates: Requirements 2.8, 4.6
   */
  signout: () => void;
  
  /**
   * Clear the current error message
   * 
   * Useful for dismissing error alerts in the UI.
   */
  clearError: () => void;
}

/**
 * Authentication store
 * 
 * Uses Zustand with persist middleware to maintain authentication state
 * across browser sessions. Only user and isAuthenticated are persisted;
 * loading and error states are transient.
 * 
 * @example
 * ```typescript
 * // In a React component
 * const { user, isAuthenticated, signin, signout } = useAuthStore();
 * 
 * // Sign in
 * await signin({ userId: 'USER0001', password: 'PASSWORD' });
 * 
 * // Check authentication
 * if (isAuthenticated) {
 *   console.log('User:', user?.userName);
 * }
 * 
 * // Sign out
 * signout();
 * ```
 */
export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      // Initial state
      user: null,
      isAuthenticated: false,
      isLoading: false,
      error: null,

      // Sign in action
      signin: async (credentials: SigninRequest) => {
        // Set loading state and clear any previous errors
        set({ isLoading: true, error: null });
        
        try {
          // Call authentication service
          const response = await authService.signin(credentials);
          
          // Extract user information from response
          const user: User = {
            userId: response.userId,
            userName: response.userName,
            userType: response.userType,
          };
          
          // Update state with authenticated user
          // Property 11: Token is automatically saved by authService
          set({
            user,
            isAuthenticated: true,
            isLoading: false,
            error: null,
          });
        } catch (error) {
          // Handle authentication failure
          const errorMessage = error instanceof Error 
            ? error.message 
            : '登入失敗，請稍後再試';
          
          set({
            user: null,
            isAuthenticated: false,
            isLoading: false,
            error: errorMessage,
          });
          
          // Re-throw error so calling code can handle it
          throw error;
        }
      },

      // Sign out action
      signout: () => {
        // Call authentication service to notify backend
        // This is fire-and-forget; we don't wait for the response
        authService.signout().catch((error) => {
          console.error('Sign-out error:', error);
        });
        
        // Property 8: Clear all authentication state immediately
        set({
          user: null,
          isAuthenticated: false,
          isLoading: false,
          error: null,
        });
      },

      // Clear error action
      clearError: () => {
        set({ error: null });
      },
    }),
    {
      // Persist configuration
      name: 'auth-storage', // localStorage key
      
      // Only persist user and isAuthenticated
      // Loading and error states should not persist across sessions
      partialize: (state) => ({
        user: state.user,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
);

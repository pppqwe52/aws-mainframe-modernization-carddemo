/**
 * Authentication Service
 * 
 * This module provides authentication-related API calls including:
 * - User sign-in (login)
 * - User sign-out (logout)
 * - JWT token management in localStorage
 * 
 * Corresponds to backend AuthController endpoints:
 * - POST /api/auth/signin (CC00 transaction - COSGN00C program)
 * - POST /api/auth/signout
 * 
 * Requirements: 1.6, 2.8, 3.5
 */

import apiClient from './apiClient';
import type { SigninRequest, SigninResponse, ApiResponse } from '@/types/auth';

/**
 * Authentication service object containing all auth-related API methods
 */
export const authService = {
  /**
   * Sign in a user with credentials
   * 
   * Sends user credentials to the backend authentication endpoint.
   * On success, stores the JWT token in localStorage for subsequent requests.
   * 
   * Property 4: JWT Token 完整性
   * Property 11: Token 自動儲存
   * Validates: Requirements 1.6, 3.5
   * 
   * @param credentials - User ID and password
   * @returns Promise resolving to sign-in response with token and user info
   * @throws AxiosError if authentication fails or network error occurs
   * 
   * @example
   * ```typescript
   * const response = await authService.signin({
   *   userId: 'USER0001',
   *   password: 'PASSWORD'
   * });
   * console.log(response.token); // JWT token
   * console.log(response.userType); // 'A' or 'U'
   * ```
   */
  signin: async (credentials: SigninRequest): Promise<SigninResponse> => {
    // Send POST request to /api/auth/signin endpoint
    const response = await apiClient.post<ApiResponse<SigninResponse>>(
      '/api/auth/signin',
      credentials
    );

    // Validate response structure
    if (!response.data.success || !response.data.data) {
      throw new Error(response.data.message || '登入失敗');
    }

    const signinData = response.data.data;

    // Store JWT token in localStorage for subsequent authenticated requests
    // This token will be automatically injected by apiClient request interceptor
    if (signinData.token) {
      localStorage.setItem('auth-token', signinData.token);
    }

    return signinData;
  },

  /**
   * Sign out the current user
   * 
   * Sends sign-out request to backend and clears authentication state.
   * Always clears the token from localStorage, even if the API call fails,
   * to ensure the user is logged out on the client side.
   * 
   * Property 8: 認證狀態清除
   * Validates: Requirements 2.8, 3.5
   * 
   * @returns Promise that resolves when sign-out is complete
   * 
   * @example
   * ```typescript
   * await authService.signout();
   * // User is now logged out, token is cleared
   * ```
   */
  signout: async (): Promise<void> => {
    try {
      // Attempt to notify backend of sign-out
      // This allows backend to invalidate the token (e.g., add to blacklist)
      await apiClient.post('/api/auth/signout');
    } catch (error) {
      // Log error but don't throw - we still want to clear local state
      console.error('Sign-out API call failed:', error);
    } finally {
      // Always clear authentication token from localStorage
      // This ensures user is logged out on client side regardless of API result
      localStorage.removeItem('auth-token');
    }
  },
};


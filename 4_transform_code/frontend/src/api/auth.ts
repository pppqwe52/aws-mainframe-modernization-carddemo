import apiClient from './axios';
import type { ApiResponse, SigninRequest, SigninResponse, User } from '@/types/api';

/**
 * Authentication API module
 * Handles user authentication operations
 */
export const authApi = {
  /**
   * Sign in with user credentials
   * @param credentials - User ID and password
   * @returns Promise with signin response containing user data
   */
  async signin(credentials: SigninRequest): Promise<ApiResponse<SigninResponse>> {
    const response = await apiClient.post<ApiResponse<SigninResponse>>(
      '/v1/auth/signin',
      credentials
    );
    return response.data;
  },

  /**
   * Sign out the current user
   * @returns Promise with success message
   */
  async signout(): Promise<ApiResponse<void>> {
    const response = await apiClient.post<ApiResponse<void>>('/v1/auth/signout');
    return response.data;
  },

  /**
   * Get current authenticated user information
   * @returns Promise with current user data
   */
  async getCurrentUser(): Promise<ApiResponse<User>> {
    const response = await apiClient.get<ApiResponse<User>>('/v1/auth/me');
    return response.data;
  },
};

export default authApi;

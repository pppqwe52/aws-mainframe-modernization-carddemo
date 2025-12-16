/**
 * Authentication Service Unit Tests
 * 
 * Tests for the authService module to verify:
 * - Sign-in functionality and token storage
 * - Sign-out functionality and token cleanup
 * - Error handling
 * 
 * Requirements: 1.6, 2.8, 3.5
 */

import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { authService } from './authService';
import apiClient from './apiClient';
import type { ApiResponse, SigninResponse } from '@/types/auth';

// Mock the apiClient module
vi.mock('./apiClient');

describe('authService', () => {
  // Mock localStorage
  const localStorageMock = (() => {
    let store: Record<string, string> = {};
    return {
      getItem: (key: string) => store[key] || null,
      setItem: (key: string, value: string) => {
        store[key] = value;
      },
      removeItem: (key: string) => {
        delete store[key];
      },
      clear: () => {
        store = {};
      },
    };
  })();

  beforeEach(() => {
    // Replace global localStorage with mock
    Object.defineProperty(window, 'localStorage', {
      value: localStorageMock,
      writable: true,
    });
    localStorageMock.clear();
    vi.clearAllMocks();
  });

  afterEach(() => {
    localStorageMock.clear();
  });

  describe('signin', () => {
    it('should successfully sign in and store token in localStorage', async () => {
      // Arrange
      const mockResponse: ApiResponse<SigninResponse> = {
        success: true,
        message: '登入成功',
        data: {
          token: 'mock-jwt-token-12345',
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U',
        },
        timestamp: '2025-12-14T10:30:00',
      };

      vi.mocked(apiClient.post).mockResolvedValue({ data: mockResponse });

      // Act
      const result = await authService.signin({
        userId: 'USER0001',
        password: 'PASSWORD',
      });

      // Assert
      expect(apiClient.post).toHaveBeenCalledWith('/auth/signin', {
        userId: 'USER0001',
        password: 'PASSWORD',
      });
      expect(result).toEqual(mockResponse.data);
      expect(localStorage.getItem('auth-token')).toBe('mock-jwt-token-12345');
    });

    it('should throw error when response is not successful', async () => {
      // Arrange
      const mockResponse: ApiResponse<SigninResponse> = {
        success: false,
        message: '使用者ID或密碼錯誤',
        data: null,
        errorCode: 'AUTH_FAILED',
        timestamp: '2025-12-14T10:30:00',
      };

      vi.mocked(apiClient.post).mockResolvedValue({ data: mockResponse });

      // Act & Assert
      await expect(
        authService.signin({
          userId: 'INVALID',
          password: 'WRONG',
        })
      ).rejects.toThrow('使用者ID或密碼錯誤');

      // Token should not be stored on failure
      expect(localStorage.getItem('auth-token')).toBeNull();
    });

    it('should throw error when response data is null', async () => {
      // Arrange
      const mockResponse: ApiResponse<SigninResponse> = {
        success: true,
        message: '登入成功',
        data: null,
        timestamp: '2025-12-14T10:30:00',
      };

      vi.mocked(apiClient.post).mockResolvedValue({ data: mockResponse });

      // Act & Assert
      await expect(
        authService.signin({
          userId: 'USER0001',
          password: 'PASSWORD',
        })
      ).rejects.toThrow('登入成功');
    });

    it('should handle network errors', async () => {
      // Arrange
      const networkError = new Error('Network Error');
      vi.mocked(apiClient.post).mockRejectedValue(networkError);

      // Act & Assert
      await expect(
        authService.signin({
          userId: 'USER0001',
          password: 'PASSWORD',
        })
      ).rejects.toThrow('Network Error');

      // Token should not be stored on error
      expect(localStorage.getItem('auth-token')).toBeNull();
    });
  });

  describe('signout', () => {
    it('should successfully sign out and remove token from localStorage', async () => {
      // Arrange
      localStorage.setItem('auth-token', 'existing-token');
      vi.mocked(apiClient.post).mockResolvedValue({ data: { success: true } });

      // Act
      await authService.signout();

      // Assert
      expect(apiClient.post).toHaveBeenCalledWith('/auth/signout');
      expect(localStorage.getItem('auth-token')).toBeNull();
    });

    it('should remove token even if API call fails', async () => {
      // Arrange
      localStorage.setItem('auth-token', 'existing-token');
      const apiError = new Error('API Error');
      vi.mocked(apiClient.post).mockRejectedValue(apiError);

      // Mock console.error to avoid test output noise
      const consoleErrorSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

      // Act
      await authService.signout();

      // Assert
      expect(apiClient.post).toHaveBeenCalledWith('/auth/signout');
      expect(localStorage.getItem('auth-token')).toBeNull();
      expect(consoleErrorSpy).toHaveBeenCalledWith('Sign-out API call failed:', apiError);

      // Cleanup
      consoleErrorSpy.mockRestore();
    });

    it('should handle case when no token exists', async () => {
      // Arrange
      vi.mocked(apiClient.post).mockResolvedValue({ data: { success: true } });

      // Act
      await authService.signout();

      // Assert
      expect(apiClient.post).toHaveBeenCalledWith('/auth/signout');
      expect(localStorage.getItem('auth-token')).toBeNull();
    });
  });
});


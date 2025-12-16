/**
 * Authentication Store Tests
 * 
 * Tests for the Zustand authentication store, validating:
 * - Property 8: 認證狀態清除 (Authentication state clearing)
 * - Property 11: Token 自動儲存 (Automatic token storage)
 * 
 * Requirements: 3.5, 3.6, 4.6
 */

import { describe, it, expect, beforeEach, vi } from 'vitest';
import { useAuthStore } from './authStore';
import { authService } from '@/services/authService';
import type { SigninRequest, SigninResponse } from '@/types/auth';

// Mock the authService
vi.mock('@/services/authService', () => ({
  authService: {
    signin: vi.fn(),
    signout: vi.fn(),
  },
}));

describe('authStore', () => {
  beforeEach(() => {
    // Reset store state before each test
    useAuthStore.setState({
      user: null,
      isAuthenticated: false,
      isLoading: false,
      error: null,
    });
    
    // Clear all mocks
    vi.clearAllMocks();
    
    // Clear localStorage
    localStorage.clear();
  });

  describe('Initial State', () => {
    it('should have correct initial state', () => {
      const state = useAuthStore.getState();
      
      expect(state.user).toBeNull();
      expect(state.isAuthenticated).toBe(false);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBeNull();
    });
  });

  describe('signin action', () => {
    it('Property 11: should successfully sign in and update state', async () => {
      // Arrange
      const mockResponse: SigninResponse = {
        token: 'mock-jwt-token',
        userId: 'USER0001',
        userName: 'Test User',
        userType: 'U',
      };
      
      vi.mocked(authService.signin).mockResolvedValue(mockResponse);
      
      const credentials: SigninRequest = {
        userId: 'USER0001',
        password: 'PASSWORD',
      };
      
      // Act
      await useAuthStore.getState().signin(credentials);
      
      // Assert
      const state = useAuthStore.getState();
      expect(state.user).toEqual({
        userId: 'USER0001',
        userName: 'Test User',
        userType: 'U',
      });
      expect(state.isAuthenticated).toBe(true);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBeNull();
      
      // Verify authService was called with correct credentials
      expect(authService.signin).toHaveBeenCalledWith(credentials);
      expect(authService.signin).toHaveBeenCalledTimes(1);
    });

    it('should set loading state during signin', async () => {
      // Arrange
      const mockResponse: SigninResponse = {
        token: 'mock-jwt-token',
        userId: 'USER0001',
        userName: 'Test User',
        userType: 'U',
      };
      
      // Create a promise we can control
      let resolveSignin: (value: SigninResponse) => void;
      const signinPromise = new Promise<SigninResponse>((resolve) => {
        resolveSignin = resolve;
      });
      
      vi.mocked(authService.signin).mockReturnValue(signinPromise);
      
      const credentials: SigninRequest = {
        userId: 'USER0001',
        password: 'PASSWORD',
      };
      
      // Act - start signin but don't await
      const signinCall = useAuthStore.getState().signin(credentials);
      
      // Assert - loading should be true
      expect(useAuthStore.getState().isLoading).toBe(true);
      expect(useAuthStore.getState().error).toBeNull();
      
      // Complete the signin
      resolveSignin!(mockResponse);
      await signinCall;
      
      // Assert - loading should be false
      expect(useAuthStore.getState().isLoading).toBe(false);
    });

    it('should handle signin failure and set error', async () => {
      // Arrange
      const errorMessage = '使用者ID或密碼錯誤';
      vi.mocked(authService.signin).mockRejectedValue(new Error(errorMessage));
      
      const credentials: SigninRequest = {
        userId: 'INVALID',
        password: 'WRONG',
      };
      
      // Act & Assert
      await expect(
        useAuthStore.getState().signin(credentials)
      ).rejects.toThrow(errorMessage);
      
      const state = useAuthStore.getState();
      expect(state.user).toBeNull();
      expect(state.isAuthenticated).toBe(false);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBe(errorMessage);
    });

    it('should clear previous error on new signin attempt', async () => {
      // Arrange - set initial error state
      useAuthStore.setState({ error: 'Previous error' });
      
      const mockResponse: SigninResponse = {
        token: 'mock-jwt-token',
        userId: 'USER0001',
        userName: 'Test User',
        userType: 'U',
      };
      
      vi.mocked(authService.signin).mockResolvedValue(mockResponse);
      
      // Act
      await useAuthStore.getState().signin({
        userId: 'USER0001',
        password: 'PASSWORD',
      });
      
      // Assert
      expect(useAuthStore.getState().error).toBeNull();
    });
  });

  describe('signout action', () => {
    it('Property 8: should clear all authentication state on signout', async () => {
      // Arrange - set authenticated state
      useAuthStore.setState({
        user: {
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U',
        },
        isAuthenticated: true,
        isLoading: false,
        error: null,
      });
      
      vi.mocked(authService.signout).mockResolvedValue();
      
      // Act
      useAuthStore.getState().signout();
      
      // Assert - state should be cleared immediately
      const state = useAuthStore.getState();
      expect(state.user).toBeNull();
      expect(state.isAuthenticated).toBe(false);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBeNull();
      
      // Verify authService.signout was called
      expect(authService.signout).toHaveBeenCalledTimes(1);
    });

    it('should clear state even if signout service fails', async () => {
      // Arrange - set authenticated state
      useAuthStore.setState({
        user: {
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U',
        },
        isAuthenticated: true,
      });
      
      // Mock signout to fail
      vi.mocked(authService.signout).mockRejectedValue(new Error('Network error'));
      
      // Act
      useAuthStore.getState().signout();
      
      // Assert - state should still be cleared
      const state = useAuthStore.getState();
      expect(state.user).toBeNull();
      expect(state.isAuthenticated).toBe(false);
    });
  });

  describe('clearError action', () => {
    it('should clear error message', () => {
      // Arrange
      useAuthStore.setState({ error: 'Some error message' });
      
      // Act
      useAuthStore.getState().clearError();
      
      // Assert
      expect(useAuthStore.getState().error).toBeNull();
    });

    it('should not affect other state when clearing error', () => {
      // Arrange
      const initialState = {
        user: {
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U' as const,
        },
        isAuthenticated: true,
        isLoading: false,
        error: 'Some error',
      };
      
      useAuthStore.setState(initialState);
      
      // Act
      useAuthStore.getState().clearError();
      
      // Assert
      const state = useAuthStore.getState();
      expect(state.user).toEqual(initialState.user);
      expect(state.isAuthenticated).toBe(true);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBeNull();
    });
  });

  describe('Persistence', () => {
    it('should persist user and isAuthenticated to localStorage', async () => {
      // Arrange
      const mockResponse: SigninResponse = {
        token: 'mock-jwt-token',
        userId: 'USER0001',
        userName: 'Test User',
        userType: 'U',
      };
      
      vi.mocked(authService.signin).mockResolvedValue(mockResponse);
      
      // Act
      await useAuthStore.getState().signin({
        userId: 'USER0001',
        password: 'PASSWORD',
      });
      
      // Assert - check localStorage
      const stored = localStorage.getItem('auth-storage');
      expect(stored).toBeTruthy();
      
      if (stored) {
        const parsed = JSON.parse(stored);
        expect(parsed.state.user).toEqual({
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U',
        });
        expect(parsed.state.isAuthenticated).toBe(true);
        
        // Loading and error should NOT be persisted
        expect(parsed.state.isLoading).toBeUndefined();
        expect(parsed.state.error).toBeUndefined();
      }
    });

    it('should not persist loading and error states', () => {
      // Arrange
      useAuthStore.setState({
        user: {
          userId: 'USER0001',
          userName: 'Test User',
          userType: 'U',
        },
        isAuthenticated: true,
        isLoading: true,
        error: 'Some error',
      });
      
      // Assert
      const stored = localStorage.getItem('auth-storage');
      expect(stored).toBeTruthy();
      
      if (stored) {
        const parsed = JSON.parse(stored);
        expect(parsed.state.isLoading).toBeUndefined();
        expect(parsed.state.error).toBeUndefined();
      }
    });
  });
});

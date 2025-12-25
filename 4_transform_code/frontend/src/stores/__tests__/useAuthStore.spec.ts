import { describe, it, expect, vi, beforeEach } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useAuthStore } from '../useAuthStore';
import { authApi } from '@/api/auth';
import type { ApiResponse, SigninResponse, User } from '@/types/api';

// Mock the auth API
vi.mock('@/api/auth', () => ({
  authApi: {
    signin: vi.fn(),
    signout: vi.fn(),
    getCurrentUser: vi.fn(),
  },
}));

describe('useAuthStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia());
    vi.clearAllMocks();
  });

  describe('initial state', () => {
    it('should have null user initially', () => {
      const store = useAuthStore();
      expect(store.user).toBeNull();
      expect(store.isAuthenticated).toBe(false);
      expect(store.loading).toBe(false);
      expect(store.error).toBeNull();
    });
  });

  describe('login', () => {
    it('should authenticate user successfully', async () => {
      const store = useAuthStore();
      const mockUser: User = {
        userId: 'USER001',
        firstName: 'John',
        lastName: 'Doe',
        userType: 'U',
      };

      const mockResponse: ApiResponse<SigninResponse> = {
        success: true,
        data: {
          user: mockUser,
          message: 'Login successful',
        },
      };

      vi.mocked(authApi.signin).mockResolvedValue(mockResponse);

      await store.login({ userId: 'USER001', password: 'password123' });

      expect(authApi.signin).toHaveBeenCalledWith({
        userId: 'USER001',
        password: 'password123',
      });
      expect(store.user).toEqual(mockUser);
      expect(store.isAuthenticated).toBe(true);
      expect(store.fullName).toBe('John Doe');
      expect(store.loading).toBe(false);
      expect(store.error).toBeNull();
    });

    it('should set admin flag for admin users', async () => {
      const store = useAuthStore();
      const mockUser: User = {
        userId: 'ADMIN001',
        firstName: 'Admin',
        lastName: 'User',
        userType: 'A',
      };

      const mockResponse: ApiResponse<SigninResponse> = {
        success: true,
        data: {
          user: mockUser,
          message: 'Login successful',
        },
      };

      vi.mocked(authApi.signin).mockResolvedValue(mockResponse);

      await store.login({ userId: 'ADMIN001', password: 'password123' });

      expect(store.isAdmin).toBe(true);
    });

    it('should handle login failure', async () => {
      const store = useAuthStore();
      const mockResponse: ApiResponse<SigninResponse> = {
        success: false,
        message: 'Invalid credentials',
      };

      vi.mocked(authApi.signin).mockResolvedValue(mockResponse);

      await expect(
        store.login({ userId: 'USER001', password: 'wrong' })
      ).rejects.toThrow('Invalid credentials');

      expect(store.user).toBeNull();
      expect(store.isAuthenticated).toBe(false);
      expect(store.error).toBe('Invalid credentials');
    });

    it('should handle API error', async () => {
      const store = useAuthStore();
      vi.mocked(authApi.signin).mockRejectedValue(new Error('Network error'));

      await expect(
        store.login({ userId: 'USER001', password: 'password123' })
      ).rejects.toThrow('Network error');

      expect(store.user).toBeNull();
      expect(store.error).toBe('Network error');
    });
  });

  describe('logout', () => {
    it('should clear user on logout', async () => {
      const store = useAuthStore();
      
      // Set up authenticated state
      store.user = {
        userId: 'USER001',
        firstName: 'John',
        lastName: 'Doe',
        userType: 'U',
      };

      const mockResponse: ApiResponse<void> = {
        success: true,
        message: 'Logout successful',
      };

      vi.mocked(authApi.signout).mockResolvedValue(mockResponse);

      await store.logout();

      expect(authApi.signout).toHaveBeenCalled();
      expect(store.user).toBeNull();
      expect(store.isAuthenticated).toBe(false);
    });

    it('should clear user even if API call fails', async () => {
      const store = useAuthStore();
      
      store.user = {
        userId: 'USER001',
        firstName: 'John',
        lastName: 'Doe',
        userType: 'U',
      };

      vi.mocked(authApi.signout).mockRejectedValue(new Error('Network error'));

      await expect(store.logout()).rejects.toThrow('Network error');

      expect(store.user).toBeNull();
      expect(store.isAuthenticated).toBe(false);
    });
  });

  describe('fetchCurrentUser', () => {
    it('should fetch current user successfully', async () => {
      const store = useAuthStore();
      const mockUser: User = {
        userId: 'USER001',
        firstName: 'John',
        lastName: 'Doe',
        userType: 'U',
      };

      const mockResponse: ApiResponse<User> = {
        success: true,
        data: mockUser,
      };

      vi.mocked(authApi.getCurrentUser).mockResolvedValue(mockResponse);

      await store.fetchCurrentUser();

      expect(authApi.getCurrentUser).toHaveBeenCalled();
      expect(store.user).toEqual(mockUser);
      expect(store.isAuthenticated).toBe(true);
    });

    it('should handle fetch failure', async () => {
      const store = useAuthStore();
      const mockResponse: ApiResponse<User> = {
        success: false,
        message: 'Unauthorized',
      };

      vi.mocked(authApi.getCurrentUser).mockResolvedValue(mockResponse);

      await expect(store.fetchCurrentUser()).rejects.toThrow('Unauthorized');

      expect(store.user).toBeNull();
      expect(store.isAuthenticated).toBe(false);
    });
  });

  describe('utility methods', () => {
    it('should clear error', () => {
      const store = useAuthStore();
      store.error = 'Some error';

      store.clearError();

      expect(store.error).toBeNull();
    });

    it('should reset store', () => {
      const store = useAuthStore();
      store.user = {
        userId: 'USER001',
        firstName: 'John',
        lastName: 'Doe',
        userType: 'U',
      };
      store.error = 'Some error';
      store.loading = true;

      store.$reset();

      expect(store.user).toBeNull();
      expect(store.error).toBeNull();
      expect(store.loading).toBe(false);
      expect(store.isAuthenticated).toBe(false);
    });
  });
});

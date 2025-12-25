import { describe, it, expect, vi, beforeEach } from 'vitest';
import { authApi } from '../auth';
import apiClient from '../axios';
import type { ApiResponse, SigninResponse, User } from '@/types/api';

// Mock the apiClient
vi.mock('../axios', () => ({
  default: {
    post: vi.fn(),
    get: vi.fn(),
  },
}));

describe('Auth API', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('signin', () => {
    it('should call POST /v1/auth/signin with credentials', async () => {
      const mockResponse: ApiResponse<SigninResponse> = {
        success: true,
        data: {
          user: {
            userId: 'USER001',
            firstName: 'John',
            lastName: 'Doe',
            userType: 'U',
          },
          message: 'Login successful',
        },
      };

      vi.mocked(apiClient.post).mockResolvedValue({ data: mockResponse });

      const credentials = { userId: 'USER001', password: 'password123' };
      const result = await authApi.signin(credentials);

      expect(apiClient.post).toHaveBeenCalledWith('/v1/auth/signin', credentials);
      expect(result).toEqual(mockResponse);
      expect(result.success).toBe(true);
      expect(result.data?.user.userId).toBe('USER001');
    });
  });

  describe('signout', () => {
    it('should call POST /v1/auth/signout', async () => {
      const mockResponse: ApiResponse<void> = {
        success: true,
        message: 'Logout successful',
      };

      vi.mocked(apiClient.post).mockResolvedValue({ data: mockResponse });

      const result = await authApi.signout();

      expect(apiClient.post).toHaveBeenCalledWith('/v1/auth/signout');
      expect(result).toEqual(mockResponse);
      expect(result.success).toBe(true);
    });
  });

  describe('getCurrentUser', () => {
    it('should call GET /v1/auth/me', async () => {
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

      vi.mocked(apiClient.get).mockResolvedValue({ data: mockResponse });

      const result = await authApi.getCurrentUser();

      expect(apiClient.get).toHaveBeenCalledWith('/v1/auth/me');
      expect(result).toEqual(mockResponse);
      expect(result.data?.userId).toBe('USER001');
    });
  });
});

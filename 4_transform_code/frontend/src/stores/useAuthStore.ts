import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { authApi } from '@/api/auth';
import type { User, SigninRequest } from '@/types/api';

/**
 * Authentication Store
 * Manages user authentication state and operations
 * Requirements: 1.1, 1.2
 */
export const useAuthStore = defineStore('auth', () => {
  // State
  const user = ref<User | null>(null);
  const loading = ref(false);
  const error = ref<string | null>(null);

  // Computed
  const isAuthenticated = computed(() => user.value !== null);
  const isAdmin = computed(() => user.value?.userType === 'A');
  const fullName = computed(() => {
    if (!user.value) return '';
    return `${user.value.firstName} ${user.value.lastName}`;
  });

  // Actions
  /**
   * Login user with credentials
   * @param credentials - User ID and password
   */
  async function login(credentials: SigninRequest): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await authApi.signin(credentials);
      
      if (response.success && response.data) {
        // Transform backend response to match frontend User interface
        const backendData = response.data as any;
        user.value = {
          userId: backendData.userId,
          firstName: backendData.userName || 'User',
          lastName: '',
          userType: backendData.userType
        };
      } else {
        throw new Error(response.message || 'Login failed');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Login failed';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Logout current user
   */
  async function logout(): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      await authApi.signout();
      user.value = null;
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Logout failed';
      // Clear user even if API call fails
      user.value = null;
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Fetch current authenticated user information
   */
  async function fetchCurrentUser(): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await authApi.getCurrentUser();
      
      if (response.success && response.data) {
        user.value = response.data;
      } else {
        throw new Error(response.message || 'Failed to fetch user');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to fetch user';
      user.value = null;
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Clear error state
   */
  function clearError(): void {
    error.value = null;
  }

  /**
   * Reset store to initial state
   */
  function $reset(): void {
    user.value = null;
    loading.value = false;
    error.value = null;
  }

  return {
    // State
    user,
    loading,
    error,
    // Computed
    isAuthenticated,
    isAdmin,
    fullName,
    // Actions
    login,
    logout,
    fetchCurrentUser,
    clearError,
    $reset,
  };
});

/**
 * Menu Service
 * 
 * This module provides menu-related API calls:
 * - Fetch menu options based on user permissions
 * 
 * Corresponds to backend MenuController endpoints:
 * - GET /api/menu/options (CM00 transaction)
 * 
 * Requirements: 4.2
 */

import apiClient from './apiClient';
import type { ApiResponse } from '@/types/auth';
import type { MenuOption } from '@/types/menu';

/**
 * Menu Service
 * 
 * Provides methods for fetching and managing menu options
 */
export const menuService = {
  /**
   * Get menu options for the current authenticated user
   * 
   * Fetches the list of menu options from the backend, which are
   * automatically filtered based on the user's type (Admin vs Regular User).
   * 
   * The backend determines which options to return based on the JWT token
   * in the Authorization header (automatically added by apiClient interceptor).
   * 
   * Property 13: 選單權限過濾
   * Validates: Requirements 4.2, 4.3, 4.4
   * 
   * @returns Promise resolving to array of menu options
   * @throws AxiosError if request fails or user is not authenticated
   */
  getMenuOptions: async (): Promise<MenuOption[]> => {
    // Send GET request to /api/menu/options endpoint
    // JWT token is automatically added by request interceptor
    const response = await apiClient.get<ApiResponse<MenuOption[]>>(
      '/api/menu/options'
    );

    // Extract response data
    const { success, data, message } = response.data;

    // Validate response format
    if (!success || !data) {
      throw new Error(message || '取得選單失敗');
    }

    return data;
  },

  /**
   * Check if a specific menu option is available
   * 
   * This is a client-side helper method to check if a menu option
   * exists in the user's available options.
   * 
   * @param options - Array of menu options
   * @param optionNumber - Menu option number to check
   * @returns true if the option is available
   */
  isOptionAvailable: (options: MenuOption[], optionNumber: number): boolean => {
    return options.some(option => option.number === optionNumber);
  },

  /**
   * Get a specific menu option by number
   * 
   * @param options - Array of menu options
   * @param optionNumber - Menu option number to find
   * @returns MenuOption if found, undefined otherwise
   */
  getOptionByNumber: (
    options: MenuOption[],
    optionNumber: number
  ): MenuOption | undefined => {
    return options.find(option => option.number === optionNumber);
  },

  /**
   * Filter menu options by availability
   * 
   * @param options - Array of menu options
   * @param availableOnly - If true, return only available options
   * @returns Filtered array of menu options
   */
  filterByAvailability: (
    options: MenuOption[],
    availableOnly: boolean = true
  ): MenuOption[] => {
    if (!availableOnly) {
      return options;
    }
    return options.filter(option => option.isAvailable);
  },
};

/**
 * Services Barrel Export
 * 
 * Centralized export point for all service modules.
 * This allows cleaner imports throughout the application.
 * 
 * Example usage:
 * import { authService, menuService } from '@/services';
 */

export { default as apiClient } from './apiClient';
export { authService } from './authService';
export { menuService } from './menuService';

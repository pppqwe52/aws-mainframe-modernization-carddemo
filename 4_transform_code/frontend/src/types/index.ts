/**
 * Central export point for all TypeScript type definitions
 * 
 * This barrel file simplifies imports throughout the application.
 * Instead of importing from individual files, you can import from '@/types'
 */

// Authentication types
export type { User, SigninRequest, SigninResponse, ApiResponse } from './auth';

// Menu types
export type { MenuOption } from './menu';

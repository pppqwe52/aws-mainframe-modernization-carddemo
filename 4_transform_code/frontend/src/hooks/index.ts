/**
 * Hooks Module Exports
 * 
 * Central export point for all custom React hooks.
 * This allows for cleaner imports throughout the application.
 * 
 * @example
 * ```typescript
 * // Instead of:
 * import { useSignin } from '@/hooks/useAuth';
 * import { useMenuOptions } from '@/hooks/useMenu';
 * 
 * // You can use:
 * import { useSignin, useMenuOptions } from '@/hooks';
 * ```
 */

// Authentication hooks
export { useSignin, useSignout, useAuth } from './useAuth';

// Menu hooks
export {
  useMenuOptions,
  useMenuOptionAvailable,
  useFilteredMenuOptions,
  useMenuOption,
} from './useMenu';

/**
 * Menu-related TypeScript type definitions
 * 
 * This file defines the core types for menu options and navigation,
 * corresponding to the backend MenuService and COMEN02Y.cpy copybook.
 * 
 * Requirements: 4.2
 */

/**
 * Menu option representing a navigation item in the main menu
 * Corresponds to backend MenuOptionDto and COBOL menu structure
 */
export interface MenuOption {
  /** Menu option number (1-11) */
  number: number;
  
  /** Display name of the menu option (e.g., "Account View") */
  name: string;
  
  /** COBOL program name this option corresponds to (e.g., "COACTVWC") */
  programName: string;
  
  /** Required user type to access this option: 'A' for Admin, 'U' for regular User */
  requiredUserType: 'A' | 'U';
  
  /** Frontend route path for this menu option */
  route: string;
  
  /** Whether this functionality is currently available/implemented */
  isAvailable: boolean;
}

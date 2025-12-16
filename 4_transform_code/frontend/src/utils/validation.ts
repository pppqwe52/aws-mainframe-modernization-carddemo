/**
 * Form validation schemas using Zod
 * 
 * This file defines validation schemas for form inputs throughout the application.
 * Uses Zod for runtime type validation and integration with React Hook Form.
 * 
 * Requirements: 1.2, 1.3, 1.9, 1.10, 3.2
 */

import { z } from 'zod';

/**
 * Sign-in form validation schema
 * 
 * Validates user credentials according to COBOL USRSEC file constraints:
 * - User ID: Required, max 8 characters, uppercase alphanumeric only
 * - Password: Required, max 8 characters
 * 
 * Corresponds to COSGN00C validation logic from the original COBOL program.
 * 
 * Requirements:
 * - 1.2: Empty user ID validation
 * - 1.3: Empty password validation
 * - 1.9: User ID length limit (8 characters)
 * - 1.10: Password length limit (8 characters)
 * - 3.2: Real-time form validation
 */
export const signonSchema = z.object({
  /**
   * User ID validation
   * - Must not be empty (trimmed)
   * - Maximum 8 characters
   * - Only uppercase letters (A-Z) and numbers (0-9) allowed
   */
  userId: z
    .string()
    .transform((val) => val.trim())
    .pipe(
      z
        .string()
        .min(1, '請輸入使用者ID')
        .max(8, '使用者ID不可超過8字元')
        .regex(
          /^[A-Z0-9]+$/,
          '使用者ID只能包含大寫字母和數字'
        )
    ),

  /**
   * Password validation
   * - Must not be empty (trimmed)
   * - Maximum 8 characters
   */
  password: z
    .string()
    .transform((val) => val.trim())
    .pipe(
      z
        .string()
        .min(1, '請輸入密碼')
        .max(8, '密碼不可超過8字元')
    ),
});

/**
 * Inferred TypeScript type from the signon schema
 * Can be used for type-safe form handling
 */
export type SignonFormData = z.infer<typeof signonSchema>;

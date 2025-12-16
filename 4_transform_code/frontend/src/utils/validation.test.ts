/**
 * Tests for form validation schemas
 * 
 * Validates that the Zod schemas correctly enforce business rules
 * for form inputs, particularly the sign-on form.
 * 
 * Requirements: 1.2, 1.3, 1.9, 1.10, 3.2
 */

import { describe, it, expect } from 'vitest';
import { signonSchema } from './validation';

describe('signonSchema', () => {
  describe('userId validation', () => {
    it('should accept valid user IDs', () => {
      const validIds = ['USER0001', 'ADMIN001', 'TEST123', 'A1B2C3D4'];
      
      validIds.forEach((userId) => {
        const result = signonSchema.safeParse({ userId, password: 'PASSWORD' });
        expect(result.success).toBe(true);
      });
    });

    it('should reject empty user ID', () => {
      const result = signonSchema.safeParse({ userId: '', password: 'PASSWORD' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('請輸入使用者ID');
      }
    });

    it('should reject user ID with only whitespace', () => {
      const result = signonSchema.safeParse({ userId: '   ', password: 'PASSWORD' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('請輸入使用者ID');
      }
    });

    it('should reject user ID longer than 8 characters', () => {
      const result = signonSchema.safeParse({ userId: 'TOOLONGID', password: 'PASSWORD' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('使用者ID不可超過8字元');
      }
    });

    it('should reject user ID with lowercase letters', () => {
      const result = signonSchema.safeParse({ userId: 'user0001', password: 'PASSWORD' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('使用者ID只能包含大寫字母和數字');
      }
    });

    it('should reject user ID with special characters', () => {
      const invalidIds = ['USER@001', 'USER-001', 'USER_001', 'USER.001'];
      
      invalidIds.forEach((userId) => {
        const result = signonSchema.safeParse({ userId, password: 'PASSWORD' });
        expect(result.success).toBe(false);
        if (!result.success) {
          expect(result.error.issues[0].message).toBe('使用者ID只能包含大寫字母和數字');
        }
      });
    });

    it('should trim whitespace from user ID', () => {
      const result = signonSchema.safeParse({ userId: '  USER0001  ', password: 'PASSWORD' });
      expect(result.success).toBe(true);
      if (result.success) {
        expect(result.data.userId).toBe('USER0001');
      }
    });
  });

  describe('password validation', () => {
    it('should accept valid passwords', () => {
      const validPasswords = ['PASSWORD', 'Pass123', 'ABC12345', '12345678'];
      
      validPasswords.forEach((password) => {
        const result = signonSchema.safeParse({ userId: 'USER0001', password });
        expect(result.success).toBe(true);
      });
    });

    it('should reject empty password', () => {
      const result = signonSchema.safeParse({ userId: 'USER0001', password: '' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('請輸入密碼');
      }
    });

    it('should reject password with only whitespace', () => {
      const result = signonSchema.safeParse({ userId: 'USER0001', password: '   ' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('請輸入密碼');
      }
    });

    it('should reject password longer than 8 characters', () => {
      const result = signonSchema.safeParse({ userId: 'USER0001', password: 'TOOLONGPASSWORD' });
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('密碼不可超過8字元');
      }
    });

    it('should trim whitespace from password', () => {
      const result = signonSchema.safeParse({ userId: 'USER0001', password: '  PASSWORD  ' });
      expect(result.success).toBe(true);
      if (result.success) {
        expect(result.data.password).toBe('PASSWORD');
      }
    });
  });

  describe('complete form validation', () => {
    it('should validate complete valid form', () => {
      const result = signonSchema.safeParse({
        userId: 'USER0001',
        password: 'PASSWORD'
      });
      
      expect(result.success).toBe(true);
      if (result.success) {
        expect(result.data.userId).toBe('USER0001');
        expect(result.data.password).toBe('PASSWORD');
      }
    });

    it('should report multiple validation errors', () => {
      const result = signonSchema.safeParse({
        userId: '',
        password: ''
      });
      
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues.length).toBeGreaterThanOrEqual(2);
      }
    });
  });
});

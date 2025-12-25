import { describe, it, expect } from 'vitest';
import {
  signinSchema,
  accountSchema,
  updateAccountSchema,
  transactionSchema,
  transactionFilterSchema
} from '../validation';

describe('Validation Schemas', () => {
  describe('signinSchema', () => {
    it('should validate correct signin data', () => {
      const validData = {
        userId: 'USER001',
        password: 'password123'
      };

      const result = signinSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject empty userId', () => {
      const invalidData = {
        userId: '',
        password: 'password123'
      };

      const result = signinSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject userId longer than 8 characters', () => {
      const invalidData = {
        userId: 'TOOLONGID',
        password: 'password123'
      };

      const result = signinSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject userId with lowercase letters', () => {
      const invalidData = {
        userId: 'user001',
        password: 'password123'
      };

      const result = signinSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject password shorter than 6 characters', () => {
      const invalidData = {
        userId: 'USER001',
        password: '12345'
      };

      const result = signinSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject empty password', () => {
      const invalidData = {
        userId: 'USER001',
        password: ''
      };

      const result = signinSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });
  });

  describe('accountSchema', () => {
    it('should validate correct account data', () => {
      const validData = {
        acctId: '12345678901',
        custId: '123456789',
        acctCreditLimit: 5000.00,
        acctCashCreditLimit: 1000.00,
        acctOpenDate: '2024-01-01',
        acctExpirationDate: '2025-01-01',
        acctGroupId: 'GROUP001'
      };

      const result = accountSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject acctId with wrong length', () => {
      const invalidData = {
        acctId: '123',
        custId: '123456789',
        acctCreditLimit: 5000.00,
        acctCashCreditLimit: 1000.00,
        acctOpenDate: '2024-01-01',
        acctExpirationDate: '2025-01-01'
      };

      const result = accountSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject negative credit limit', () => {
      const invalidData = {
        acctId: '12345678901',
        custId: '123456789',
        acctCreditLimit: -100.00,
        acctCashCreditLimit: 1000.00,
        acctOpenDate: '2024-01-01',
        acctExpirationDate: '2025-01-01'
      };

      const result = accountSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject expiration date before open date', () => {
      const invalidData = {
        acctId: '12345678901',
        custId: '123456789',
        acctCreditLimit: 5000.00,
        acctCashCreditLimit: 1000.00,
        acctOpenDate: '2025-01-01',
        acctExpirationDate: '2024-01-01'
      };

      const result = accountSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.errors[0].message).toContain('到期日期必須晚於開戶日期');
      }
    });

    it('should reject cash credit limit exceeding total credit limit', () => {
      const invalidData = {
        acctId: '12345678901',
        custId: '123456789',
        acctCreditLimit: 5000.00,
        acctCashCreditLimit: 6000.00,
        acctOpenDate: '2024-01-01',
        acctExpirationDate: '2025-01-01'
      };

      const result = accountSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.errors[0].message).toContain('現金信用額度不能超過總信用額度');
      }
    });

    it('should accept optional acctGroupId', () => {
      const validData = {
        acctId: '12345678901',
        custId: '123456789',
        acctCreditLimit: 5000.00,
        acctCashCreditLimit: 1000.00,
        acctOpenDate: '2024-01-01',
        acctExpirationDate: '2025-01-01'
      };

      const result = accountSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });
  });

  describe('updateAccountSchema', () => {
    it('should validate partial account updates', () => {
      const validData = {
        acctActiveStatus: 'Y' as const,
        acctCreditLimit: 6000.00
      };

      const result = updateAccountSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should accept empty update object', () => {
      const validData = {};

      const result = updateAccountSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject invalid status value', () => {
      const invalidData = {
        acctActiveStatus: 'X'
      };

      const result = updateAccountSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should validate cash credit limit constraint when both limits provided', () => {
      const invalidData = {
        acctCreditLimit: 5000.00,
        acctCashCreditLimit: 6000.00
      };

      const result = updateAccountSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });
  });

  describe('transactionSchema', () => {
    it('should validate correct transaction data', () => {
      const validData = {
        tranTypeCd: 'PU',
        tranCatCd: 'FOOD',
        tranSource: 'ONLINE',
        tranDesc: 'Restaurant purchase',
        tranAmt: 45.99,
        tranCardNum: '1234567890123456',
        tranMerchantId: 'MERCH0001',
        tranMerchantName: 'Test Restaurant',
        tranMerchantCity: 'New York',
        tranMerchantZip: '10001'
      };

      const result = transactionSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject transaction with zero amount', () => {
      const invalidData = {
        tranTypeCd: 'PU',
        tranAmt: 0,
        tranCardNum: '1234567890123456'
      };

      const result = transactionSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject transaction with negative amount', () => {
      const invalidData = {
        tranTypeCd: 'PU',
        tranAmt: -10.00,
        tranCardNum: '1234567890123456'
      };

      const result = transactionSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject invalid card number length', () => {
      const invalidData = {
        tranTypeCd: 'PU',
        tranAmt: 45.99,
        tranCardNum: '123456'
      };

      const result = transactionSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should accept transaction with only required fields', () => {
      const validData = {
        tranTypeCd: 'PU',
        tranAmt: 45.99,
        tranCardNum: '1234567890123456'
      };

      const result = transactionSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject transaction type with wrong length', () => {
      const invalidData = {
        tranTypeCd: 'PURCHASE',
        tranAmt: 45.99,
        tranCardNum: '1234567890123456'
      };

      const result = transactionSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });
  });

  describe('transactionFilterSchema', () => {
    it('should validate correct filter data', () => {
      const validData = {
        startDate: '2024-01-01',
        endDate: '2024-12-31',
        accountId: '12345678901',
        minAmount: 10.00,
        maxAmount: 1000.00
      };

      const result = transactionFilterSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should accept empty filters', () => {
      const validData = {};

      const result = transactionFilterSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject end date before start date', () => {
      const invalidData = {
        startDate: '2024-12-31',
        endDate: '2024-01-01'
      };

      const result = transactionFilterSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.errors[0].message).toContain('結束日期必須晚於或等於開始日期');
      }
    });

    it('should reject max amount less than min amount', () => {
      const invalidData = {
        minAmount: 1000.00,
        maxAmount: 10.00
      };

      const result = transactionFilterSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.errors[0].message).toContain('最大金額必須大於或等於最小金額');
      }
    });

    it('should accept equal start and end dates', () => {
      const validData = {
        startDate: '2024-01-01',
        endDate: '2024-01-01'
      };

      const result = transactionFilterSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should accept equal min and max amounts', () => {
      const validData = {
        minAmount: 100.00,
        maxAmount: 100.00
      };

      const result = transactionFilterSchema.safeParse(validData);
      expect(result.success).toBe(true);
    });

    it('should reject invalid date format', () => {
      const invalidData = {
        startDate: '01/01/2024'
      };

      const result = transactionFilterSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });

    it('should reject negative amounts', () => {
      const invalidData = {
        minAmount: -10.00
      };

      const result = transactionFilterSchema.safeParse(invalidData);
      expect(result.success).toBe(false);
    });
  });
});

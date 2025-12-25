import { z } from 'zod';

/**
 * Validation schemas for forms using Zod
 * Requirements: 4.5, 10.3
 */

/**
 * Signin form validation schema
 * Validates user credentials for authentication
 */
export const signinSchema = z.object({
  userId: z
    .string()
    .min(1, '請輸入使用者 ID')
    .max(8, '使用者 ID 不能超過 8 個字元')
    .regex(/^[A-Z0-9]+$/, '使用者 ID 只能包含大寫字母和數字'),
  password: z
    .string()
    .min(1, '請輸入密碼')
    .min(6, '密碼至少需要 6 個字元')
    .max(100, '密碼不能超過 100 個字元')
});

export type SigninFormData = z.infer<typeof signinSchema>;

/**
 * Account form validation schema
 * Validates account creation and update operations
 */
export const accountSchema = z.object({
  acctId: z
    .string()
    .min(1, '請輸入帳戶 ID')
    .length(11, '帳戶 ID 必須為 11 個字元')
    .regex(/^[0-9]+$/, '帳戶 ID 只能包含數字'),
  custId: z
    .string()
    .min(1, '請輸入客戶 ID')
    .length(9, '客戶 ID 必須為 9 個字元')
    .regex(/^[0-9]+$/, '客戶 ID 只能包含數字'),
  acctCreditLimit: z
    .number()
    .min(0, '信用額度不能為負數')
    .max(999999.99, '信用額度不能超過 999,999.99'),
  acctCashCreditLimit: z
    .number()
    .min(0, '現金信用額度不能為負數')
    .max(999999.99, '現金信用額度不能超過 999,999.99'),
  acctOpenDate: z
    .string()
    .min(1, '請選擇開戶日期')
    .regex(/^\d{4}-\d{2}-\d{2}$/, '日期格式必須為 YYYY-MM-DD'),
  acctExpirationDate: z
    .string()
    .min(1, '請選擇到期日期')
    .regex(/^\d{4}-\d{2}-\d{2}$/, '日期格式必須為 YYYY-MM-DD'),
  acctGroupId: z
    .string()
    .max(10, '群組 ID 不能超過 10 個字元')
    .optional()
}).refine(
  (data) => {
    const openDate = new Date(data.acctOpenDate);
    const expirationDate = new Date(data.acctExpirationDate);
    return expirationDate > openDate;
  },
  {
    message: '到期日期必須晚於開戶日期',
    path: ['acctExpirationDate']
  }
).refine(
  (data) => data.acctCashCreditLimit <= data.acctCreditLimit,
  {
    message: '現金信用額度不能超過總信用額度',
    path: ['acctCashCreditLimit']
  }
);

export type AccountFormData = z.infer<typeof accountSchema>;

/**
 * Account update validation schema
 * Validates account update operations (partial updates allowed)
 */
export const updateAccountSchema = z.object({
  acctActiveStatus: z
    .enum(['Y', 'N'], { errorMap: () => ({ message: '狀態必須為 Y 或 N' }) })
    .optional(),
  acctCreditLimit: z
    .number()
    .min(0, '信用額度不能為負數')
    .max(999999.99, '信用額度不能超過 999,999.99')
    .optional(),
  acctCashCreditLimit: z
    .number()
    .min(0, '現金信用額度不能為負數')
    .max(999999.99, '現金信用額度不能超過 999,999.99')
    .optional(),
  acctExpirationDate: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, '日期格式必須為 YYYY-MM-DD')
    .optional(),
  acctGroupId: z
    .string()
    .max(10, '群組 ID 不能超過 10 個字元')
    .optional()
}).refine(
  (data) => {
    if (data.acctCashCreditLimit !== undefined && data.acctCreditLimit !== undefined) {
      return data.acctCashCreditLimit <= data.acctCreditLimit;
    }
    return true;
  },
  {
    message: '現金信用額度不能超過總信用額度',
    path: ['acctCashCreditLimit']
  }
);

export type UpdateAccountFormData = z.infer<typeof updateAccountSchema>;

/**
 * Transaction form validation schema
 * Validates transaction creation operations
 */
export const transactionSchema = z.object({
  tranTypeCd: z
    .string()
    .min(1, '請選擇交易類型')
    .length(2, '交易類型代碼必須為 2 個字元')
    .regex(/^[A-Z0-9]+$/, '交易類型代碼只能包含大寫字母和數字'),
  tranCatCd: z
    .string()
    .length(4, '交易類別代碼必須為 4 個字元')
    .regex(/^[A-Z0-9]+$/, '交易類別代碼只能包含大寫字母和數字')
    .optional(),
  tranSource: z
    .string()
    .max(10, '交易來源不能超過 10 個字元')
    .optional(),
  tranDesc: z
    .string()
    .max(100, '交易描述不能超過 100 個字元')
    .optional(),
  tranAmt: z
    .number()
    .min(0.01, '交易金額必須大於 0')
    .max(999999.99, '交易金額不能超過 999,999.99'),
  tranCardNum: z
    .string()
    .min(1, '請輸入卡號')
    .length(16, '卡號必須為 16 位數字')
    .regex(/^[0-9]+$/, '卡號只能包含數字'),
  tranMerchantId: z
    .string()
    .length(9, '商家 ID 必須為 9 個字元')
    .regex(/^[A-Z0-9]+$/, '商家 ID 只能包含大寫字母和數字')
    .optional(),
  tranMerchantName: z
    .string()
    .max(50, '商家名稱不能超過 50 個字元')
    .optional(),
  tranMerchantCity: z
    .string()
    .max(50, '商家城市不能超過 50 個字元')
    .optional(),
  tranMerchantZip: z
    .string()
    .max(10, '商家郵遞區號不能超過 10 個字元')
    .optional()
});

export type TransactionFormData = z.infer<typeof transactionSchema>;

/**
 * Transaction filter validation schema
 * Validates transaction query filters
 */
export const transactionFilterSchema = z.object({
  startDate: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, '日期格式必須為 YYYY-MM-DD')
    .optional(),
  endDate: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, '日期格式必須為 YYYY-MM-DD')
    .optional(),
  accountId: z
    .string()
    .length(11, '帳戶 ID 必須為 11 個字元')
    .optional(),
  cardNum: z
    .string()
    .length(16, '卡號必須為 16 位數字')
    .optional(),
  transactionType: z
    .string()
    .length(2, '交易類型代碼必須為 2 個字元')
    .optional(),
  minAmount: z
    .number()
    .min(0, '最小金額不能為負數')
    .optional(),
  maxAmount: z
    .number()
    .min(0, '最大金額不能為負數')
    .optional()
}).refine(
  (data) => {
    if (data.startDate && data.endDate) {
      const start = new Date(data.startDate);
      const end = new Date(data.endDate);
      return end >= start;
    }
    return true;
  },
  {
    message: '結束日期必須晚於或等於開始日期',
    path: ['endDate']
  }
).refine(
  (data) => {
    if (data.minAmount !== undefined && data.maxAmount !== undefined) {
      return data.maxAmount >= data.minAmount;
    }
    return true;
  },
  {
    message: '最大金額必須大於或等於最小金額',
    path: ['maxAmount']
  }
);

export type TransactionFilterFormData = z.infer<typeof transactionFilterSchema>;

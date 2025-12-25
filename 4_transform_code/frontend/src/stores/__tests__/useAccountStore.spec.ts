import { describe, it, expect, vi, beforeEach } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useAccountStore } from '../useAccountStore';
import { accountApi } from '@/api/account';
import type { ApiResponse, Account, Card } from '@/types/api';

// Mock the account API
vi.mock('@/api/account', () => ({
  accountApi: {
    getAccounts: vi.fn(),
    getAccountById: vi.fn(),
    getAccountCards: vi.fn(),
    createAccount: vi.fn(),
    updateAccount: vi.fn(),
    deleteAccount: vi.fn(),
  },
}));

describe('useAccountStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia());
    vi.clearAllMocks();
  });

  const mockAccount: Account = {
    acctId: 'ACC001',
    acctActiveStatus: 'Y',
    acctCurrBal: 1000.0,
    acctCreditLimit: 5000.0,
    acctCashCreditLimit: 1000.0,
    acctOpenDate: '2024-01-01',
    acctExpirationDate: '2026-01-01',
    acctCurrCycCredit: 0,
    acctCurrCycDebit: 0,
  };

  describe('initial state', () => {
    it('should have empty accounts initially', () => {
      const store = useAccountStore();
      expect(store.accounts).toEqual([]);
      expect(store.currentAccount).toBeNull();
      expect(store.total).toBe(0);
      expect(store.loading).toBe(false);
      expect(store.error).toBeNull();
    });
  });

  describe('fetchAccounts', () => {
    it('should fetch accounts successfully', async () => {
      const store = useAccountStore();
      const mockResponse: ApiResponse<any> = {
        success: true,
        data: {
          data: [mockAccount],
          total: 1,
          page: 0,
          pageSize: 10,
          totalPages: 1,
        },
      };

      vi.mocked(accountApi.getAccounts).mockResolvedValue(mockResponse);

      await store.fetchAccounts({ page: 0, pageSize: 10 });

      expect(accountApi.getAccounts).toHaveBeenCalledWith({ page: 0, pageSize: 10 });
      expect(store.accounts).toEqual([mockAccount]);
      expect(store.total).toBe(1);
      expect(store.page).toBe(0);
      expect(store.pageSize).toBe(10);
      expect(store.totalPages).toBe(1);
    });

    it('should handle fetch failure', async () => {
      const store = useAccountStore();
      const mockResponse: ApiResponse<any> = {
        success: false,
        message: 'Failed to fetch accounts',
      };

      vi.mocked(accountApi.getAccounts).mockResolvedValue(mockResponse);

      await expect(store.fetchAccounts()).rejects.toThrow('Failed to fetch accounts');
      expect(store.error).toBe('Failed to fetch accounts');
    });
  });

  describe('fetchAccountById', () => {
    it('should fetch account by ID successfully', async () => {
      const store = useAccountStore();
      const mockResponse: ApiResponse<Account> = {
        success: true,
        data: mockAccount,
      };

      vi.mocked(accountApi.getAccountById).mockResolvedValue(mockResponse);

      await store.fetchAccountById('ACC001');

      expect(accountApi.getAccountById).toHaveBeenCalledWith('ACC001');
      expect(store.currentAccount).toEqual(mockAccount);
    });

    it('should handle fetch failure', async () => {
      const store = useAccountStore();
      const mockResponse: ApiResponse<Account> = {
        success: false,
        message: 'Account not found',
      };

      vi.mocked(accountApi.getAccountById).mockResolvedValue(mockResponse);

      await expect(store.fetchAccountById('ACC999')).rejects.toThrow('Account not found');
      expect(store.currentAccount).toBeNull();
    });
  });

  describe('fetchAccountCards', () => {
    it('should fetch account cards successfully', async () => {
      const store = useAccountStore();
      const mockCards: Card[] = [
        {
          cardNum: '1234567890123456',
          cardAcctId: 'ACC001',
          cardActiveStatus: 'Y',
        },
      ];

      const mockResponse: ApiResponse<Card[]> = {
        success: true,
        data: mockCards,
      };

      vi.mocked(accountApi.getAccountCards).mockResolvedValue(mockResponse);

      await store.fetchAccountCards('ACC001');

      expect(accountApi.getAccountCards).toHaveBeenCalledWith('ACC001');
      expect(store.currentAccountCards).toEqual(mockCards);
    });
  });

  describe('createAccount', () => {
    it('should create account successfully', async () => {
      const store = useAccountStore();
      const createRequest = {
        acctId: 'ACC002',
        custId: 'CUST001',
        acctCreditLimit: 5000,
        acctCashCreditLimit: 1000,
        acctOpenDate: '2024-01-01',
        acctExpirationDate: '2026-01-01',
      };

      const mockResponse: ApiResponse<Account> = {
        success: true,
        data: { ...mockAccount, acctId: 'ACC002' },
      };

      vi.mocked(accountApi.createAccount).mockResolvedValue(mockResponse);

      const result = await store.createAccount(createRequest);

      expect(accountApi.createAccount).toHaveBeenCalledWith(createRequest);
      expect(result.acctId).toBe('ACC002');
      expect(store.accounts).toHaveLength(1);
      expect(store.accounts[0].acctId).toBe('ACC002');
      expect(store.total).toBe(1);
    });
  });

  describe('updateAccount', () => {
    it('should update account successfully', async () => {
      const store = useAccountStore();
      store.accounts = [mockAccount];
      store.currentAccount = mockAccount;

      const updateRequest = {
        acctCreditLimit: 6000,
      };

      const updatedAccount = { ...mockAccount, acctCreditLimit: 6000 };
      const mockResponse: ApiResponse<Account> = {
        success: true,
        data: updatedAccount,
      };

      vi.mocked(accountApi.updateAccount).mockResolvedValue(mockResponse);

      const result = await store.updateAccount('ACC001', updateRequest);

      expect(accountApi.updateAccount).toHaveBeenCalledWith('ACC001', updateRequest);
      expect(result.acctCreditLimit).toBe(6000);
      expect(store.accounts[0].acctCreditLimit).toBe(6000);
      expect(store.currentAccount?.acctCreditLimit).toBe(6000);
    });
  });

  describe('deleteAccount', () => {
    it('should delete account successfully', async () => {
      const store = useAccountStore();
      store.accounts = [mockAccount];
      store.currentAccount = mockAccount;
      store.total = 1;

      const mockResponse: ApiResponse<void> = {
        success: true,
        message: 'Account deleted',
      };

      vi.mocked(accountApi.deleteAccount).mockResolvedValue(mockResponse);

      await store.deleteAccount('ACC001');

      expect(accountApi.deleteAccount).toHaveBeenCalledWith('ACC001');
      expect(store.accounts).toHaveLength(0);
      expect(store.currentAccount).toBeNull();
      expect(store.total).toBe(0);
    });
  });

  describe('utility methods', () => {
    it('should clear current account', () => {
      const store = useAccountStore();
      store.currentAccount = mockAccount;
      store.currentAccountCards = [
        {
          cardNum: '1234567890123456',
          cardAcctId: 'ACC001',
          cardActiveStatus: 'Y',
        },
      ];

      store.clearCurrentAccount();

      expect(store.currentAccount).toBeNull();
      expect(store.currentAccountCards).toEqual([]);
    });

    it('should clear error', () => {
      const store = useAccountStore();
      store.error = 'Some error';

      store.clearError();

      expect(store.error).toBeNull();
    });

    it('should reset store', () => {
      const store = useAccountStore();
      store.accounts = [mockAccount];
      store.currentAccount = mockAccount;
      store.total = 1;
      store.error = 'Some error';

      store.$reset();

      expect(store.accounts).toEqual([]);
      expect(store.currentAccount).toBeNull();
      expect(store.total).toBe(0);
      expect(store.error).toBeNull();
    });
  });
});

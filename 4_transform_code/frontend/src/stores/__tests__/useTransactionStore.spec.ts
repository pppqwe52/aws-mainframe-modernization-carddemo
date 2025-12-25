import { describe, it, expect, vi, beforeEach } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useTransactionStore } from '../useTransactionStore';
import { transactionApi } from '@/api/transaction';
import type { ApiResponse, Transaction, TransactionReport } from '@/types/api';

// Mock the transaction API
vi.mock('@/api/transaction', () => ({
  transactionApi: {
    getTransactions: vi.fn(),
    getTransactionById: vi.fn(),
    createTransaction: vi.fn(),
    generateReport: vi.fn(),
  },
}));

describe('useTransactionStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia());
    vi.clearAllMocks();
  });

  const mockTransaction: Transaction = {
    tranId: 'TRAN001',
    tranTypeCd: '01',
    tranAmt: 100.0,
    tranCardNum: '1234567890123456',
    tranDate: '2024-12-25T10:00:00Z',
  };

  describe('initial state', () => {
    it('should have empty transactions initially', () => {
      const store = useTransactionStore();
      expect(store.transactions).toEqual([]);
      expect(store.currentTransaction).toBeNull();
      expect(store.total).toBe(0);
      expect(store.loading).toBe(false);
      expect(store.error).toBeNull();
      expect(store.filters).toEqual({
        page: 0,
        pageSize: 10,
        sortBy: 'tranDate',
        sortDirection: 'DESC',
      });
    });
  });

  describe('fetchTransactions', () => {
    it('should fetch transactions successfully', async () => {
      const store = useTransactionStore();
      const mockResponse: ApiResponse<any> = {
        success: true,
        data: {
          data: [mockTransaction],
          total: 1,
          page: 0,
          pageSize: 10,
          totalPages: 1,
        },
      };

      vi.mocked(transactionApi.getTransactions).mockResolvedValue(mockResponse);

      await store.fetchTransactions({ page: 0, pageSize: 10 });

      expect(transactionApi.getTransactions).toHaveBeenCalled();
      expect(store.transactions).toEqual([mockTransaction]);
      expect(store.total).toBe(1);
      expect(store.totalPages).toBe(1);
    });

    it('should merge filters correctly', async () => {
      const store = useTransactionStore();
      const mockResponse: ApiResponse<any> = {
        success: true,
        data: {
          data: [mockTransaction],
          total: 1,
          page: 0,
          pageSize: 10,
          totalPages: 1,
        },
      };

      vi.mocked(transactionApi.getTransactions).mockResolvedValue(mockResponse);

      await store.fetchTransactions({ startDate: '2024-01-01', endDate: '2024-12-31' });

      expect(store.filters.startDate).toBe('2024-01-01');
      expect(store.filters.endDate).toBe('2024-12-31');
      expect(store.filters.sortBy).toBe('tranDate'); // Should keep existing values
    });

    it('should handle fetch failure', async () => {
      const store = useTransactionStore();
      const mockResponse: ApiResponse<any> = {
        success: false,
        message: 'Failed to fetch transactions',
      };

      vi.mocked(transactionApi.getTransactions).mockResolvedValue(mockResponse);

      await expect(store.fetchTransactions()).rejects.toThrow('Failed to fetch transactions');
      expect(store.error).toBe('Failed to fetch transactions');
    });
  });

  describe('fetchTransactionById', () => {
    it('should fetch transaction by ID successfully', async () => {
      const store = useTransactionStore();
      const mockResponse: ApiResponse<Transaction> = {
        success: true,
        data: mockTransaction,
      };

      vi.mocked(transactionApi.getTransactionById).mockResolvedValue(mockResponse);

      await store.fetchTransactionById('TRAN001');

      expect(transactionApi.getTransactionById).toHaveBeenCalledWith('TRAN001');
      expect(store.currentTransaction).toEqual(mockTransaction);
    });

    it('should handle fetch failure', async () => {
      const store = useTransactionStore();
      const mockResponse: ApiResponse<Transaction> = {
        success: false,
        message: 'Transaction not found',
      };

      vi.mocked(transactionApi.getTransactionById).mockResolvedValue(mockResponse);

      await expect(store.fetchTransactionById('TRAN999')).rejects.toThrow(
        'Transaction not found'
      );
      expect(store.currentTransaction).toBeNull();
    });
  });

  describe('createTransaction', () => {
    it('should create transaction successfully', async () => {
      const store = useTransactionStore();
      const createRequest = {
        tranTypeCd: '01',
        tranAmt: 100.0,
        tranCardNum: '1234567890123456',
      };

      const mockResponse: ApiResponse<Transaction> = {
        success: true,
        data: mockTransaction,
      };

      vi.mocked(transactionApi.createTransaction).mockResolvedValue(mockResponse);

      const result = await store.createTransaction(createRequest);

      expect(transactionApi.createTransaction).toHaveBeenCalledWith(createRequest);
      expect(result).toEqual(mockTransaction);
      expect(store.transactions).toHaveLength(1);
      expect(store.transactions[0]).toEqual(mockTransaction);
      expect(store.total).toBe(1);
    });

    it('should handle create failure', async () => {
      const store = useTransactionStore();
      const createRequest = {
        tranTypeCd: '01',
        tranAmt: 100.0,
        tranCardNum: '1234567890123456',
      };

      const mockResponse: ApiResponse<Transaction> = {
        success: false,
        message: 'Failed to create transaction',
      };

      vi.mocked(transactionApi.createTransaction).mockResolvedValue(mockResponse);

      await expect(store.createTransaction(createRequest)).rejects.toThrow(
        'Failed to create transaction'
      );
      expect(store.error).toBe('Failed to create transaction');
    });
  });

  describe('generateReport', () => {
    it('should generate report successfully', async () => {
      const store = useTransactionStore();
      const mockReport: TransactionReport = {
        totalTransactions: 10,
        totalAmount: 1000.0,
        averageAmount: 100.0,
        transactionsByType: { '01': 5, '02': 5 },
        transactionsByDate: { '2024-12-25': 10 },
      };

      const mockResponse: ApiResponse<TransactionReport> = {
        success: true,
        data: mockReport,
      };

      vi.mocked(transactionApi.generateReport).mockResolvedValue(mockResponse);

      await store.generateReport({ startDate: '2024-01-01', endDate: '2024-12-31' });

      expect(transactionApi.generateReport).toHaveBeenCalledWith({
        startDate: '2024-01-01',
        endDate: '2024-12-31',
      });
      expect(store.report).toEqual(mockReport);
    });
  });

  describe('filter management', () => {
    it('should update filters', () => {
      const store = useTransactionStore();

      store.updateFilters({ startDate: '2024-01-01', minAmount: 100 });

      expect(store.filters.startDate).toBe('2024-01-01');
      expect(store.filters.minAmount).toBe(100);
      expect(store.filters.sortBy).toBe('tranDate'); // Should keep existing values
    });

    it('should reset filters to default', () => {
      const store = useTransactionStore();
      store.filters = {
        startDate: '2024-01-01',
        endDate: '2024-12-31',
        page: 5,
        pageSize: 20,
        sortBy: 'tranAmt',
        sortDirection: 'ASC',
      };

      store.resetFilters();

      expect(store.filters).toEqual({
        page: 0,
        pageSize: 10,
        sortBy: 'tranDate',
        sortDirection: 'DESC',
      });
    });
  });

  describe('utility methods', () => {
    it('should clear current transaction', () => {
      const store = useTransactionStore();
      store.currentTransaction = mockTransaction;

      store.clearCurrentTransaction();

      expect(store.currentTransaction).toBeNull();
    });

    it('should clear report', () => {
      const store = useTransactionStore();
      store.report = {
        totalTransactions: 10,
        totalAmount: 1000.0,
        averageAmount: 100.0,
        transactionsByType: {},
        transactionsByDate: {},
      };

      store.clearReport();

      expect(store.report).toBeNull();
    });

    it('should clear error', () => {
      const store = useTransactionStore();
      store.error = 'Some error';

      store.clearError();

      expect(store.error).toBeNull();
    });

    it('should reset store', () => {
      const store = useTransactionStore();
      store.transactions = [mockTransaction];
      store.currentTransaction = mockTransaction;
      store.total = 1;
      store.error = 'Some error';
      store.filters = {
        startDate: '2024-01-01',
        page: 5,
        pageSize: 20,
        sortBy: 'tranAmt',
        sortDirection: 'ASC',
      };

      store.$reset();

      expect(store.transactions).toEqual([]);
      expect(store.currentTransaction).toBeNull();
      expect(store.total).toBe(0);
      expect(store.error).toBeNull();
      expect(store.filters).toEqual({
        page: 0,
        pageSize: 10,
        sortBy: 'tranDate',
        sortDirection: 'DESC',
      });
    });
  });
});

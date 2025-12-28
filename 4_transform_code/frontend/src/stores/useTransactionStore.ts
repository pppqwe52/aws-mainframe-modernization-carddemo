import { defineStore } from 'pinia';
import { ref } from 'vue';
import { transactionApi } from '@/api/transaction';
import type {
  Transaction,
  TransactionFilters,
  CreateTransactionRequest,
  TransactionReport,
} from '@/types/api';

/**
 * Transaction Store
 * Manages transaction data and operations
 * Requirements: 3.1, 3.2
 */
export const useTransactionStore = defineStore('transaction', () => {
  // State
  const transactions = ref<Transaction[]>([]);
  const currentTransaction = ref<Transaction | null>(null);
  const filters = ref<TransactionFilters>({
    page: 0,
    pageSize: 10,
    sortBy: 'tranProcTs',
    sortDirection: 'DESC',
  });
  const report = ref<TransactionReport | null>(null);
  const total = ref(0);
  const totalPages = ref(0);
  const loading = ref(false);
  const error = ref<string | null>(null);

  // Actions
  /**
   * Fetch paginated list of transactions with filters
   * @param newFilters - Query parameters for filtering, pagination, and sorting
   */
  async function fetchTransactions(newFilters?: TransactionFilters): Promise<void> {
    loading.value = true;
    error.value = null;

    // Merge new filters with existing filters
    if (newFilters) {
      filters.value = { ...filters.value, ...newFilters };
    }

    try {
      const response = await transactionApi.getTransactions(filters.value);

      if (response.success && response.data) {
        transactions.value = response.data.transactions || [];
        total.value = response.data.totalItems || 0;
        totalPages.value = response.data.totalPages || 0;
        
        // Update filter state with response values
        filters.value.page = response.data.currentPage || 0;
        filters.value.pageSize = newFilters?.pageSize || filters.value.pageSize;
      } else {
        throw new Error(response.message || 'Failed to fetch transactions');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to fetch transactions';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Fetch transaction by ID
   * @param transactionId - Transaction ID
   */
  async function fetchTransactionById(transactionId: string): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await transactionApi.getTransactionById(transactionId);

      if (response.success && response.data) {
        currentTransaction.value = response.data;
      } else {
        throw new Error(response.message || 'Failed to fetch transaction');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to fetch transaction';
      currentTransaction.value = null;
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Create a new transaction
   * @param transactionData - Transaction creation data
   */
  async function createTransaction(
    transactionData: CreateTransactionRequest
  ): Promise<Transaction> {
    loading.value = true;
    error.value = null;

    try {
      const response = await transactionApi.createTransaction(transactionData);

      if (response.success && response.data) {
        // Add new transaction to the beginning of the list and re-sort by date
        transactions.value.unshift(response.data);
        transactions.value.sort((a, b) => new Date(b.tranDate).getTime() - new Date(a.tranDate).getTime());
        total.value += 1;
        return response.data;
      } else {
        throw new Error(response.message || 'Failed to create transaction');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to create transaction';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Generate transaction report
   * @param reportFilters - Query parameters for report filtering
   */
  async function generateReport(reportFilters?: {
    startDate?: string;
    endDate?: string;
    accountId?: string;
    transactionType?: string;
  }): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await transactionApi.generateReport(reportFilters);

      if (response.success && response.data) {
        report.value = response.data;
      } else {
        throw new Error(response.message || 'Failed to generate report');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to generate report';
      report.value = null;
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Update filters
   * @param newFilters - New filter values
   */
  function updateFilters(newFilters: Partial<TransactionFilters>): void {
    filters.value = { ...filters.value, ...newFilters };
  }

  /**
   * Reset filters to default values
   */
  function resetFilters(): void {
    filters.value = {
      page: 0,
      pageSize: 10,
      sortBy: 'tranProcTs',
      sortDirection: 'DESC',
    };
  }

  /**
   * Clear current transaction
   */
  function clearCurrentTransaction(): void {
    currentTransaction.value = null;
  }

  /**
   * Clear report
   */
  function clearReport(): void {
    report.value = null;
  }

  /**
   * Clear error state
   */
  function clearError(): void {
    error.value = null;
  }

  /**
   * Reset store to initial state
   */
  function $reset(): void {
    transactions.value = [];
    currentTransaction.value = null;
    filters.value = {
      page: 0,
      pageSize: 10,
      sortBy: 'tranProcTs',
      sortDirection: 'DESC',
    };
    report.value = null;
    total.value = 0;
    totalPages.value = 0;
    loading.value = false;
    error.value = null;
  }

  return {
    // State
    transactions,
    currentTransaction,
    filters,
    report,
    total,
    totalPages,
    loading,
    error,
    // Actions
    fetchTransactions,
    fetchTransactionById,
    createTransaction,
    generateReport,
    updateFilters,
    resetFilters,
    clearCurrentTransaction,
    clearReport,
    clearError,
    $reset,
  };
});

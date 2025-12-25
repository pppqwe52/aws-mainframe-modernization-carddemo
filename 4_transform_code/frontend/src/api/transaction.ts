import apiClient from './axios';
import type {
  ApiResponse,
  Transaction,
  TransactionListResponse,
  TransactionFilters,
  CreateTransactionRequest,
  TransactionReport,
} from '@/types/api';

/**
 * Transaction API module
 * Handles transaction management operations
 */
export const transactionApi = {
  /**
   * Get paginated list of transactions with filters
   * @param filters - Query parameters for filtering, pagination, and sorting
   * @returns Promise with paginated transaction list
   */
  async getTransactions(
    filters?: TransactionFilters
  ): Promise<ApiResponse<TransactionListResponse>> {
    const response = await apiClient.get<ApiResponse<TransactionListResponse>>(
      '/v1/transactions',
      { params: filters }
    );
    return response.data;
  },

  /**
   * Get transaction by ID
   * @param transactionId - Transaction ID
   * @returns Promise with transaction details
   */
  async getTransactionById(transactionId: string): Promise<ApiResponse<Transaction>> {
    const response = await apiClient.get<ApiResponse<Transaction>>(
      `/v1/transactions/${transactionId}`
    );
    return response.data;
  },

  /**
   * Create a new transaction
   * @param transactionData - Transaction creation data
   * @returns Promise with created transaction
   */
  async createTransaction(
    transactionData: CreateTransactionRequest
  ): Promise<ApiResponse<Transaction>> {
    const response = await apiClient.post<ApiResponse<Transaction>>(
      '/v1/transactions',
      transactionData
    );
    return response.data;
  },

  /**
   * Generate transaction report
   * @param filters - Query parameters for report filtering
   * @returns Promise with transaction report data
   */
  async generateReport(filters?: {
    startDate?: string;
    endDate?: string;
    accountId?: string;
    transactionType?: string;
  }): Promise<ApiResponse<TransactionReport>> {
    const response = await apiClient.get<ApiResponse<TransactionReport>>(
      '/v1/transactions/report',
      { params: filters }
    );
    return response.data;
  },
};

export default transactionApi;

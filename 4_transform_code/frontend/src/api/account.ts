import apiClient from './axios';
import type {
  ApiResponse,
  Account,
  AccountListResponse,
  CreateAccountRequest,
  UpdateAccountRequest,
  Card,
} from '@/types/api';

/**
 * Account API module
 * Handles account management operations
 */
export const accountApi = {
  /**
   * Get paginated list of accounts
   * @param params - Query parameters for pagination and filtering
   * @returns Promise with paginated account list
   */
  async getAccounts(params?: {
    page?: number;
    pageSize?: number;
    customerId?: string;
    status?: 'Y' | 'N';
    sortBy?: string;
    sortDirection?: 'ASC' | 'DESC';
  }): Promise<ApiResponse<AccountListResponse>> {
    const response = await apiClient.get<ApiResponse<AccountListResponse>>(
      '/v1/accounts',
      { params }
    );
    return response.data;
  },

  /**
   * Get account by ID
   * @param accountId - Account ID
   * @returns Promise with account details
   */
  async getAccountById(accountId: string): Promise<ApiResponse<Account>> {
    const response = await apiClient.get<ApiResponse<Account>>(
      `/v1/accounts/${accountId}`
    );
    return response.data;
  },

  /**
   * Create a new account
   * @param accountData - Account creation data
   * @returns Promise with created account
   */
  async createAccount(accountData: CreateAccountRequest): Promise<ApiResponse<Account>> {
    const response = await apiClient.post<ApiResponse<Account>>(
      '/v1/accounts',
      accountData
    );
    return response.data;
  },

  /**
   * Update an existing account
   * @param accountId - Account ID
   * @param accountData - Account update data
   * @returns Promise with updated account
   */
  async updateAccount(
    accountId: string,
    accountData: UpdateAccountRequest
  ): Promise<ApiResponse<Account>> {
    const response = await apiClient.put<ApiResponse<Account>>(
      `/v1/accounts/${accountId}`,
      accountData
    );
    return response.data;
  },

  /**
   * Delete an account (soft delete)
   * @param accountId - Account ID
   * @returns Promise with success message
   */
  async deleteAccount(accountId: string): Promise<ApiResponse<void>> {
    const response = await apiClient.delete<ApiResponse<void>>(
      `/v1/accounts/${accountId}`
    );
    return response.data;
  },

  /**
   * Get cards associated with an account
   * @param accountId - Account ID
   * @returns Promise with list of cards
   */
  async getAccountCards(accountId: string): Promise<ApiResponse<Card[]>> {
    const response = await apiClient.get<ApiResponse<Card[]>>(
      `/v1/accounts/${accountId}/cards`
    );
    return response.data;
  },
};

export default accountApi;

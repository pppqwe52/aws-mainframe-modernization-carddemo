import { defineStore } from 'pinia';
import { ref } from 'vue';
import { accountApi } from '@/api/account';
import type {
  Account,
  CreateAccountRequest,
  UpdateAccountRequest,
  Card,
} from '@/types/api';

/**
 * Account Store
 * Manages account data and operations
 * Requirements: 2.1, 2.4
 */
export const useAccountStore = defineStore('account', () => {
  // State
  const accounts = ref<Account[]>([]);
  const currentAccount = ref<Account | null>(null);
  const currentAccountCards = ref<Card[]>([]);
  const total = ref(0);
  const page = ref(0);
  const pageSize = ref(10);
  const totalPages = ref(0);
  const loading = ref(false);
  const error = ref<string | null>(null);

  // Actions
  /**
   * Fetch paginated list of accounts
   * @param params - Query parameters for pagination and filtering
   */
  async function fetchAccounts(params?: {
    page?: number;
    pageSize?: number;
    customerId?: string;
    status?: 'Y' | 'N';
    sortBy?: string;
    sortDirection?: 'ASC' | 'DESC';
  }): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await accountApi.getAccounts(params);

      if (response.success && response.data) {
        accounts.value = response.data.accounts || [];
        total.value = response.data.totalItems || 0;
        page.value = response.data.currentPage || 0;
        pageSize.value = params?.pageSize || 10;
        totalPages.value = response.data.totalPages || 0;
      } else {
        throw new Error(response.message || 'Failed to fetch accounts');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to fetch accounts';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Fetch account by ID
   * @param accountId - Account ID
   */
  async function fetchAccountById(accountId: string): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await accountApi.getAccountById(accountId);

      if (response.success && response.data) {
        currentAccount.value = response.data;
      } else {
        throw new Error(response.message || 'Failed to fetch account');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to fetch account';
      currentAccount.value = null;
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Fetch cards for a specific account
   * @param accountId - Account ID
   */
  async function fetchAccountCards(accountId: string): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await accountApi.getAccountCards(accountId);

      if (response.success && response.data) {
        currentAccountCards.value = response.data;
      } else {
        throw new Error(response.message || 'Failed to fetch account cards');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to fetch account cards';
      currentAccountCards.value = [];
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Create a new account
   * @param accountData - Account creation data
   */
  async function createAccount(accountData: CreateAccountRequest): Promise<Account> {
    loading.value = true;
    error.value = null;

    try {
      const response = await accountApi.createAccount(accountData);

      if (response.success && response.data) {
        // Add new account to the list
        accounts.value.unshift(response.data);
        total.value += 1;
        return response.data;
      } else {
        throw new Error(response.message || 'Failed to create account');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to create account';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Update an existing account
   * @param accountId - Account ID
   * @param accountData - Account update data
   */
  async function updateAccount(
    accountId: string,
    accountData: UpdateAccountRequest
  ): Promise<Account> {
    loading.value = true;
    error.value = null;

    try {
      const response = await accountApi.updateAccount(accountId, accountData);

      if (response.success && response.data) {
        // Update account in the list
        const index = accounts.value.findIndex((acc) => acc.acctId === accountId);
        if (index !== -1) {
          accounts.value[index] = response.data;
        }

        // Update current account if it's the same
        if (currentAccount.value?.acctId === accountId) {
          currentAccount.value = response.data;
        }

        return response.data;
      } else {
        throw new Error(response.message || 'Failed to update account');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to update account';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Delete an account (soft delete)
   * @param accountId - Account ID
   */
  async function deleteAccount(accountId: string): Promise<void> {
    loading.value = true;
    error.value = null;

    try {
      const response = await accountApi.deleteAccount(accountId);

      if (response.success) {
        // Remove account from the list
        accounts.value = accounts.value.filter((acc) => acc.acctId !== accountId);
        total.value -= 1;

        // Clear current account if it's the same
        if (currentAccount.value?.acctId === accountId) {
          currentAccount.value = null;
        }
      } else {
        throw new Error(response.message || 'Failed to delete account');
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Failed to delete account';
      throw err;
    } finally {
      loading.value = false;
    }
  }

  /**
   * Clear current account
   */
  function clearCurrentAccount(): void {
    currentAccount.value = null;
    currentAccountCards.value = [];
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
    accounts.value = [];
    currentAccount.value = null;
    currentAccountCards.value = [];
    total.value = 0;
    page.value = 0;
    pageSize.value = 10;
    totalPages.value = 0;
    loading.value = false;
    error.value = null;
  }

  return {
    // State
    accounts,
    currentAccount,
    currentAccountCards,
    total,
    page,
    pageSize,
    totalPages,
    loading,
    error,
    // Actions
    fetchAccounts,
    fetchAccountById,
    fetchAccountCards,
    createAccount,
    updateAccount,
    deleteAccount,
    clearCurrentAccount,
    clearError,
    $reset,
  };
});

/**
 * Generic API Response wrapper
 */
export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  message?: string;
  errors?: Record<string, string[]>;
  timestamp?: string;
}

/**
 * Paginated response wrapper
 */
export interface PaginatedResponse<T> {
  data: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

/**
 * User related types
 */
export interface User {
  userId: string;
  firstName: string;
  lastName: string;
  userType: 'A' | 'U'; // A = Admin, U = User
}

export interface SigninRequest {
  userId: string;
  password: string;
}

export interface SigninResponse {
  user: User;
  message: string;
}

/**
 * Customer related types
 */
export interface Customer {
  custId: string;
  custFirstName: string;
  custMiddleName?: string;
  custLastName: string;
  custAddrLine1?: string;
  custAddrLine2?: string;
  custAddrLine3?: string;
  custAddrStateCd?: string;
  custAddrCountryCd?: string;
  custAddrZip?: string;
  custPhoneNum1?: string;
  custPhoneNum2?: string;
  custSsn?: string;
  custGovtIssuedId?: string;
  custDobYyyyMmDd?: string;
  custFicoCreditScore?: number;
}

/**
 * Card related types
 */
export interface Card {
  cardNum: string;
  cardAcctId: string;
  cardCvvCd?: string;
  cardEmbossedName?: string;
  cardExpiryDate?: string;
  cardActiveStatus: 'Y' | 'N';
}

/**
 * Account related types
 */
export interface Account {
  acctId: string;
  acctActiveStatus: 'Y' | 'N';
  acctCurrBal: number;
  acctCreditLimit: number;
  acctCashCreditLimit: number;
  acctOpenDate: string;
  acctExpirationDate: string;
  acctReissueDate?: string;
  acctCurrCycCredit: number;
  acctCurrCycDebit: number;
  acctGroupId?: string;
  customer?: Customer;
  cards?: Card[];
}

export interface CreateAccountRequest {
  acctId: string;
  custId: string;
  acctCreditLimit: number;
  acctCashCreditLimit: number;
  acctOpenDate: string;
  acctExpirationDate: string;
  acctGroupId?: string;
}

export interface UpdateAccountRequest {
  acctActiveStatus?: 'Y' | 'N';
  acctCreditLimit?: number;
  acctCashCreditLimit?: number;
  acctExpirationDate?: string;
  acctGroupId?: string;
}

export interface AccountListResponse {
  data: Account[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

/**
 * Transaction related types
 */
export interface Transaction {
  tranId: string;
  tranTypeCd: string;
  tranCatCd?: string;
  tranSource?: string;
  tranDesc?: string;
  tranAmt: number;
  tranCardNum: string;
  tranMerchantId?: string;
  tranMerchantName?: string;
  tranMerchantCity?: string;
  tranMerchantZip?: string;
  tranDate: string;
  tranOrigTs?: string;
  tranProcTs?: string;
}

export interface TransactionFilters {
  startDate?: string;
  endDate?: string;
  accountId?: string;
  cardNum?: string;
  transactionType?: string;
  minAmount?: number;
  maxAmount?: number;
  page?: number;
  pageSize?: number;
  sortBy?: string;
  sortDirection?: 'ASC' | 'DESC';
}

export interface CreateTransactionRequest {
  tranTypeCd: string;
  tranCatCd?: string;
  tranSource?: string;
  tranDesc?: string;
  tranAmt: number;
  tranCardNum: string;
  tranMerchantId?: string;
  tranMerchantName?: string;
  tranMerchantCity?: string;
  tranMerchantZip?: string;
}

export interface TransactionListResponse {
  data: Transaction[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

export interface TransactionReport {
  totalTransactions: number;
  totalAmount: number;
  averageAmount: number;
  transactionsByType: Record<string, number>;
  transactionsByDate: Record<string, number>;
}

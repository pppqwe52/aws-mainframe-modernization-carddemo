# API Directory

This directory contains API client modules for communicating with the backend services.

## Structure

```
api/
├── README.md           # This file
├── axios.ts           # Axios instance with interceptors
├── index.ts           # Central exports
├── auth.ts            # Authentication API
├── account.ts         # Account management API
└── transaction.ts     # Transaction management API
```

## Purpose

API modules handle:
- HTTP requests to backend services
- Request/response transformation
- Error handling with user-friendly messages
- Authentication token management via httpOnly cookies
- Automatic retry and error recovery

## Modules

### axios.ts
Configures the base Axios instance with:
- Base URL from environment variables
- 30-second timeout
- Credentials enabled for cookie-based auth
- Request interceptor for trace IDs
- Response interceptor for error handling and 401 redirects

### auth.ts
Authentication operations:
- `signin(credentials)` - User login
- `signout()` - User logout
- `getCurrentUser()` - Get current user info

### account.ts
Account management operations:
- `getAccounts(params)` - List accounts with pagination
- `getAccountById(id)` - Get account details
- `createAccount(data)` - Create new account
- `updateAccount(id, data)` - Update account
- `deleteAccount(id)` - Delete account (soft delete)
- `getAccountCards(id)` - Get cards for account

### transaction.ts
Transaction operations:
- `getTransactions(filters)` - List transactions with filters
- `getTransactionById(id)` - Get transaction details
- `createTransaction(data)` - Create new transaction
- `generateReport(filters)` - Generate transaction report

## Usage

```typescript
import { authApi, accountApi, transactionApi } from '@/api';

// Authentication
const response = await authApi.signin({ userId: 'USER001', password: 'pass' });

// Get accounts
const accounts = await accountApi.getAccounts({ page: 0, pageSize: 20 });

// Get transactions
const transactions = await transactionApi.getTransactions({
  startDate: '2024-01-01',
  endDate: '2024-12-31',
  page: 0,
  pageSize: 50
});
```

## Error Handling

The API client automatically handles common errors:
- **401 Unauthorized**: Redirects to login page
- **403 Forbidden**: Shows permission error
- **404 Not Found**: Shows resource not found error
- **422 Validation Error**: Shows validation error message
- **429 Rate Limit**: Shows rate limit error
- **5xx Server Errors**: Shows generic server error

All errors display user-friendly messages in Chinese using Element Plus notifications.

## Type Safety

All API methods use TypeScript interfaces defined in `@/types/api.ts`:
- Request/response types
- Generic `ApiResponse<T>` wrapper
- Paginated response types
- Domain models (User, Account, Transaction, etc.)

## Best Practices

1. **Always use the API modules**: Don't create axios instances elsewhere
2. **Handle errors in components**: API client shows notifications, but components should handle business logic
3. **Use TypeScript types**: Import types from `@/types/api` for type safety
4. **Leverage interceptors**: Common functionality is handled automatically
5. **Environment configuration**: API base URL comes from `VITE_API_BASE_URL` env variable

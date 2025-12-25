# TypeScript Types

Type definitions and interfaces for the CardDemo application.

## Purpose

This directory contains TypeScript type definitions for:
- API request and response types
- Domain model interfaces
- Form data types
- Utility types
- Type guards and validators

## Structure

```
types/
├── api.ts           # API-related types (ApiResponse, PaginatedResponse)
├── models.ts        # Domain models (User, Account, Transaction, etc.)
├── forms.ts         # Form-related types
├── enums.ts         # Enumerations and constants
└── common.ts        # Common utility types
```

## Usage Examples

### API Types

```typescript
// types/api.ts
export interface ApiResponse<T> {
  success: boolean
  data?: T
  message?: string
  errors?: Record<string, string[]>
  timestamp?: string
}

export interface PaginatedResponse<T> {
  data: T[]
  total: number
  page: number
  pageSize: number
  totalPages: number
}

export interface ApiError {
  message: string
  errorCode: string
  errors?: Record<string, string[]>
}
```

### Domain Models

```typescript
// types/models.ts
export interface User {
  userId: string
  firstName: string
  lastName: string
  userType: 'A' | 'U'
}

export interface Account {
  acctId: string
  acctActiveStatus: 'Y' | 'N'
  acctCurrBal: number
  acctCreditLimit: number
  acctCashCreditLimit: number
  acctOpenDate: string
  acctExpirationDate: string
  acctReissueDate: string
  acctCurrCycCredit: number
  acctCurrCycDebit: number
  acctGroupId: string
  customer?: Customer
  cards?: Card[]
}

export interface Transaction {
  tranId: string
  tranTypeCd: string
  tranCatCd: string
  tranSource: string
  tranDesc: string
  tranAmt: number
  tranCardNum: string
  tranMerchantId: string
  tranMerchantName: string
  tranMerchantCity: string
  tranMerchantZip: string
  tranDate: string
  tranOrigTs: string
  tranProcTs: string
}

export interface Card {
  cardNum: string
  cardAcctId: string
  cardCvvCd: string
  cardEmbossedName: string
  cardExpiryDate: string
  cardActiveStatus: 'Y' | 'N'
}

export interface Customer {
  custId: string
  custFirstName: string
  custMiddleName?: string
  custLastName: string
  custAddrLine1?: string
  custAddrLine2?: string
  custAddrLine3?: string
  custAddrStateCd?: string
  custAddrCountryCd?: string
  custAddrZip?: string
  custPhoneNum1?: string
  custPhoneNum2?: string
  custSsn?: string
  custGovtIssuedId?: string
  custDobYyyyMmDd?: string
  custFicoCreditScore?: number
}
```

### Form Types

```typescript
// types/forms.ts
export interface SigninFormData {
  userId: string
  password: string
}

export interface AccountFormData {
  acctActiveStatus: 'Y' | 'N'
  acctCreditLimit: number
  acctCashCreditLimit: number
  acctGroupId: string
  customerId: string
}

export interface TransactionFormData {
  tranTypeCd: string
  tranCatCd: string
  tranDesc: string
  tranAmt: number
  tranCardNum: string
  tranMerchantName?: string
}

export interface TransactionFilters {
  startDate?: string
  endDate?: string
  accountId?: string
  transactionType?: string
  minAmount?: number
  maxAmount?: number
}
```

### Enums

```typescript
// types/enums.ts
export enum UserType {
  Admin = 'A',
  User = 'U'
}

export enum AccountStatus {
  Active = 'Y',
  Inactive = 'N'
}

export enum TransactionType {
  Purchase = '01',
  Refund = '02',
  Payment = '03',
  Fee = '04'
}

export const TRANSACTION_TYPE_LABELS: Record<TransactionType, string> = {
  [TransactionType.Purchase]: 'Purchase',
  [TransactionType.Refund]: 'Refund',
  [TransactionType.Payment]: 'Payment',
  [TransactionType.Fee]: 'Fee'
}
```

### Common Utility Types

```typescript
// types/common.ts
export type Nullable<T> = T | null

export type Optional<T> = T | undefined

export type ID = string | number

export type DateString = string // ISO 8601 format

export type Timestamp = string // ISO 8601 format with time

export interface SelectOption<T = string> {
  label: string
  value: T
  disabled?: boolean
}

export interface TableColumn {
  prop: string
  label: string
  width?: string | number
  sortable?: boolean
  formatter?: (row: any, column: any, cellValue: any) => string
}

export interface MenuItem {
  id: string
  label: string
  icon?: string
  path?: string
  children?: MenuItem[]
  permission?: string
}

export type DeepPartial<T> = {
  [P in keyof T]?: T[P] extends object ? DeepPartial<T[P]> : T[P]
}

export type RequiredFields<T, K extends keyof T> = T & Required<Pick<T, K>>

export type OmitFields<T, K extends keyof T> = Omit<T, K>
```

## Type Guards

```typescript
// types/guards.ts
export function isApiError(error: any): error is ApiError {
  return (
    typeof error === 'object' &&
    error !== null &&
    'message' in error &&
    'errorCode' in error
  )
}

export function isUser(value: any): value is User {
  return (
    typeof value === 'object' &&
    value !== null &&
    'userId' in value &&
    'firstName' in value &&
    'lastName' in value &&
    'userType' in value
  )
}

export function isAdmin(user: User): boolean {
  return user.userType === 'A'
}

export function isActiveAccount(account: Account): boolean {
  return account.acctActiveStatus === 'Y'
}
```

## DTO Types (Data Transfer Objects)

```typescript
// types/dto.ts
export interface CreateAccountDto {
  acctActiveStatus: 'Y' | 'N'
  acctCreditLimit: number
  acctCashCreditLimit: number
  acctGroupId: string
  customerId: string
}

export interface UpdateAccountDto {
  acctActiveStatus?: 'Y' | 'N'
  acctCreditLimit?: number
  acctCashCreditLimit?: number
}

export interface CreateTransactionDto {
  tranTypeCd: string
  tranCatCd: string
  tranDesc: string
  tranAmt: number
  tranCardNum: string
  tranMerchantName?: string
  tranMerchantCity?: string
  tranMerchantZip?: string
}
```

## Guidelines

1. **Organize by domain**: Group related types together
2. **Use interfaces**: Prefer interfaces over types for object shapes
3. **Export everything**: All types should be exported
4. **Document complex types**: Add JSDoc comments for complex types
5. **Use enums**: Use enums for fixed sets of values
6. **Type guards**: Create type guards for runtime type checking
7. **Avoid any**: Never use `any`, use `unknown` if type is truly unknown
8. **Utility types**: Use TypeScript utility types (Partial, Pick, Omit, etc.)

## Type Definition Template

```typescript
/**
 * Brief description of the type
 * 
 * @example
 * const example: TypeName = {
 *   field: 'value'
 * }
 */
export interface TypeName {
  /** Field description */
  field: string
  
  /** Optional field description */
  optionalField?: number
  
  /** Nested object */
  nested: {
    prop: boolean
  }
}

/**
 * Type guard for TypeName
 */
export function isTypeName(value: any): value is TypeName {
  return (
    typeof value === 'object' &&
    value !== null &&
    'field' in value &&
    typeof value.field === 'string'
  )
}
```

## Best Practices

1. **Single source of truth**: Define types once, import everywhere
2. **Strict typing**: Enable strict TypeScript options
3. **No implicit any**: Always define types explicitly
4. **Readonly when appropriate**: Use `readonly` for immutable properties
5. **Generic types**: Use generics for reusable type definitions
6. **Type inference**: Let TypeScript infer types when obvious
7. **Discriminated unions**: Use discriminated unions for variant types

## Example: Discriminated Union

```typescript
export type ApiState<T> =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'success'; data: T }
  | { status: 'error'; error: string }

// Usage with type narrowing
function handleState<T>(state: ApiState<T>) {
  switch (state.status) {
    case 'idle':
      // state is { status: 'idle' }
      break
    case 'loading':
      // state is { status: 'loading' }
      break
    case 'success':
      // state is { status: 'success'; data: T }
      console.log(state.data)
      break
    case 'error':
      // state is { status: 'error'; error: string }
      console.error(state.error)
      break
  }
}
```

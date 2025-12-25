# Design Document

## Overview

This design document describes the architecture for transforming the CardDemo COBOL/CICS mainframe application into a modern cloud-native system. The transformation follows a three-tier architecture pattern with clear separation between presentation (Vue 3 frontend), business logic (Spring Boot backend), and data persistence (PostgreSQL + Redis).

The system replaces legacy CICS transactions with RESTful APIs, BMS maps with responsive Vue components, and VSAM files with PostgreSQL tables. Security is enhanced through JWT-based authentication, BCrypt password hashing, and comprehensive input validation. The deployment targets AWS infrastructure using ECS for container orchestration, RDS for managed database, and ALB for load balancing.

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Internet                             │
└────────────────────────┬────────────────────────────────────┘
                         │
                    ┌────▼────┐
                    │ Route53 │
                    └────┬────┘
                         │
                    ┌────▼────┐
                    │   ALB   │
                    └────┬────┘
                         │
         ┌───────────────┴───────────────┐
         │                               │
    ┌────▼────┐                    ┌────▼────┐
    │ ECS     │                    │ ECS     │
    │Frontend │                    │Backend  │
    │(Vue 3)  │◄───────────────────┤(Spring) │
    └─────────┘                    └────┬────┘
                                        │
                         ┌──────────────┴──────────────┐
                         │                             │
                    ┌────▼────┐                  ┌────▼────┐
                    │   RDS   │                  │  Redis  │
                    │(Postgres)│                 │(Cache)  │
                    └─────────┘                  └─────────┘
```

### Technology Stack

**Frontend:**
- Vue 3.4 with Composition API and `<script setup>`
- TypeScript 5.x for type safety
- Element Plus for UI components
- Tailwind CSS for styling
- Pinia for state management
- Vue Router for navigation
- Axios for HTTP requests
- Vee-Validate + Zod for form validation
- DOMPurify for XSS protection

**Backend:**
- Java 17 LTS
- Spring Boot 3.2
- Spring Security 6 for authentication/authorization
- Spring Data JPA for database access
- PostgreSQL 15 for data persistence
- Redis 7 for caching
- JWT for stateless authentication
- BCrypt for password hashing
- Flyway for database migrations
- Lombok for reducing boilerplate

**Infrastructure:**
- Docker for containerization
- AWS ECS for container orchestration
- AWS RDS for managed PostgreSQL
- AWS ElastiCache for managed Redis
- AWS ALB for load balancing
- AWS CloudWatch for monitoring
- GitHub Actions for CI/CD

### Layer Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  Vue Components → Composables → Pinia Stores → API      │
└────────────────────────┬────────────────────────────────┘
                         │ HTTP/REST
┌────────────────────────▼────────────────────────────────┐
│                     API Layer                            │
│  Controllers → DTOs → Validation → Security Filters     │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                   Business Layer                         │
│  Services → Business Logic → Transaction Management     │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                  Data Access Layer                       │
│  Repositories → JPA Entities → Cache → Database         │
└─────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Backend Components

#### 1. Security Components

**JwtTokenProvider**
- Purpose: Generate and validate JWT tokens
- Methods:
  - `generateAccessToken(userId: String, userType: String): String` - Creates JWT with 15-minute expiration
  - `validateToken(token: String): boolean` - Validates token signature and expiration
  - `getUserIdFromToken(token: String): String` - Extracts user ID from token
  - `getUserTypeFromToken(token: String): String` - Extracts user type from token

**JwtAuthenticationFilter**
- Purpose: Intercept requests and validate JWT tokens
- Methods:
  - `doFilterInternal(request, response, filterChain)` - Validates token from cookie and sets authentication context

**SecurityConfig**
- Purpose: Configure Spring Security
- Configuration:
  - Disable CSRF for stateless API
  - Configure CORS with allowed origins
  - Set up JWT filter chain
  - Define public and protected endpoints
  - Configure BCrypt password encoder with strength 12

#### 2. Authentication Components

**AuthController**
- Endpoints:
  - `POST /api/v1/auth/signin` - User login
  - `POST /api/v1/auth/signout` - User logout
  - `GET /api/v1/auth/me` - Get current user info
- Request/Response: Uses DTOs for data transfer

**AuthService**
- Methods:
  - `signin(SigninRequestDto): SigninResponseDto` - Authenticate user and generate token
  - `signout(userId: String): void` - Invalidate user session
  - `getCurrentUser(userId: String): UserDto` - Get authenticated user details
  - `validateCredentials(userId: String, password: String): boolean` - Verify password

#### 3. Account Management Components

**AccountController**
- Endpoints:
  - `GET /api/v1/accounts` - List accounts with pagination
  - `GET /api/v1/accounts/{id}` - Get account details
  - `POST /api/v1/accounts` - Create new account
  - `PUT /api/v1/accounts/{id}` - Update account
  - `DELETE /api/v1/accounts/{id}` - Delete account
  - `GET /api/v1/accounts/{id}/cards` - Get cards for account

**AccountService**
- Methods:
  - `getAccounts(page, size, filters): Page<AccountDto>` - Retrieve paginated accounts
  - `getAccountById(accountId: String): AccountDto` - Get single account with caching
  - `createAccount(AccountDto): AccountDto` - Create new account
  - `updateAccount(accountId: String, AccountDto): AccountDto` - Update and invalidate cache
  - `deleteAccount(accountId: String): void` - Soft delete account

**AccountRepository**
- Extends: `JpaRepository<Account, String>`
- Custom queries:
  - `findByCustomerId(customerId: String): List<Account>`
  - `findByAccountStatus(status: String): List<Account>`
  - `findByCustomerIdAndAccountStatus(customerId, status): List<Account>`

#### 4. Transaction Components

**TransactionController**
- Endpoints:
  - `GET /api/v1/transactions` - List transactions with filters
  - `GET /api/v1/transactions/{id}` - Get transaction details
  - `POST /api/v1/transactions` - Create new transaction
  - `GET /api/v1/transactions/report` - Generate transaction report

**TransactionService**
- Methods:
  - `getTransactions(filters, page, size): Page<TransactionDto>` - Query with filters
  - `getTransactionById(transactionId: String): TransactionDto` - Get single transaction
  - `createTransaction(TransactionDto): TransactionDto` - Process new transaction atomically
  - `generateReport(filters): TransactionReportDto` - Generate transaction report

**TransactionRepository**
- Extends: `JpaRepository<Transaction, String>`
- Custom queries:
  - `findByAccountIdAndDateBetween(accountId, startDate, endDate): List<Transaction>`
  - `findByTransactionType(type: String): List<Transaction>`
  - `sumAmountByAccountId(accountId: String): BigDecimal`

#### 5. Cache Components

**CacheConfig**
- Purpose: Configure Redis caching
- Configuration:
  - Define cache names and TTL values
  - Configure Redis connection
  - Set up cache key generators

**Caching Strategy:**
- Account data: 5-minute TTL
- User data: 10-minute TTL
- Transaction summaries: 2-minute TTL
- Cache eviction on updates

### Frontend Components

#### 1. Authentication Components

**LoginView.vue**
- Purpose: User login page
- Features:
  - Form validation with Zod
  - Error handling and display
  - Loading states
  - Redirect after successful login

**useAuthStore (Pinia)**
- State:
  - `user: User | null` - Current authenticated user
  - `isAuthenticated: boolean` - Authentication status
- Actions:
  - `login(credentials): Promise<void>` - Authenticate user
  - `logout(): Promise<void>` - Clear authentication
  - `fetchCurrentUser(): Promise<void>` - Get current user info
  - `checkAuth(): boolean` - Verify authentication status

#### 2. Account Management Components

**AccountListView.vue**
- Purpose: Display paginated account list
- Features:
  - Server-side pagination
  - Sorting and filtering
  - Search functionality
  - Action buttons (view, edit, delete)

**AccountDetailView.vue**
- Purpose: Display and edit account details
- Features:
  - Form validation
  - Associated cards display
  - Transaction history
  - Update and delete actions

**AccountForm.vue**
- Purpose: Reusable account form component
- Props:
  - `account: Account | null` - Account data for editing
  - `mode: 'create' | 'edit'` - Form mode
- Events:
  - `@submit` - Form submission
  - `@cancel` - Form cancellation

#### 3. Transaction Components

**TransactionListView.vue**
- Purpose: Display transaction list with filters
- Features:
  - Date range picker
  - Transaction type filter
  - Account filter
  - Export functionality

**TransactionDetailView.vue**
- Purpose: Display transaction details
- Features:
  - Transaction information
  - Related account details
  - Status indicators

#### 4. Composables

**useApi.ts**
- Purpose: Centralized API client
- Methods:
  - `get<T>(url, config): Promise<T>`
  - `post<T>(url, data, config): Promise<T>`
  - `put<T>(url, data, config): Promise<T>`
  - `delete<T>(url, config): Promise<T>`
- Features:
  - Automatic token handling
  - Error interceptors
  - Request/response transformation

**usePagination.ts**
- Purpose: Reusable pagination logic
- Returns:
  - `currentPage: Ref<number>`
  - `pageSize: Ref<number>`
  - `total: Ref<number>`
  - `goToPage(page: number): void`
  - `changePageSize(size: number): void`

**useForm.ts**
- Purpose: Form handling with validation
- Parameters:
  - `schema: ZodSchema` - Validation schema
  - `initialValues: object` - Initial form values
- Returns:
  - `values: Ref<object>` - Form values
  - `errors: Ref<object>` - Validation errors
  - `handleSubmit(callback): Function` - Submit handler
  - `resetForm(): void` - Reset form

## Data Models

### Backend Entities

#### UserSecurity Entity
```java
@Entity
@Table(name = "user_security")
public class UserSecurity {
    @Id
    @Column(name = "sec_usr_id", length = 8)
    private String secUsrId;
    
    @Column(name = "sec_usr_fname", length = 20, nullable = false)
    private String secUsrFname;
    
    @Column(name = "sec_usr_lname", length = 20, nullable = false)
    private String secUsrLname;
    
    @Column(name = "sec_usr_pwd", length = 60, nullable = false)
    private String secUsrPwd; // BCrypt hashed
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sec_usr_type", length = 1, nullable = false)
    private UserType secUsrType; // A (Admin) or U (User)
    
    @Column(name = "sec_usr_filler", length = 23)
    private String secUsrFiller;
}
```

#### Account Entity
```java
@Entity
@Table(name = "account")
public class Account {
    @Id
    @Column(name = "acct_id", length = 11)
    private String acctId;
    
    @Column(name = "acct_active_status", length = 1)
    private String acctActiveStatus; // Y/N
    
    @Column(name = "acct_curr_bal", precision = 10, scale = 2)
    private BigDecimal acctCurrBal;
    
    @Column(name = "acct_credit_limit", precision = 10, scale = 2)
    private BigDecimal acctCreditLimit;
    
    @Column(name = "acct_cash_credit_limit", precision = 10, scale = 2)
    private BigDecimal acctCashCreditLimit;
    
    @Column(name = "acct_open_date")
    private LocalDate acctOpenDate;
    
    @Column(name = "acct_expiration_date")
    private LocalDate acctExpirationDate;
    
    @Column(name = "acct_reissue_date")
    private LocalDate acctReissueDate;
    
    @Column(name = "acct_curr_cyc_credit", precision = 10, scale = 2)
    private BigDecimal acctCurrCycCredit;
    
    @Column(name = "acct_curr_cyc_debit", precision = 10, scale = 2)
    private BigDecimal acctCurrCycDebit;
    
    @Column(name = "acct_group_id", length = 10)
    private String acctGroupId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cust_id")
    private Customer customer;
    
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<Card> cards;
}
```

#### Card Entity
```java
@Entity
@Table(name = "card")
public class Card {
    @Id
    @Column(name = "card_num", length = 16)
    private String cardNum;
    
    @Column(name = "card_acct_id", length = 11, nullable = false)
    private String cardAcctId;
    
    @Column(name = "card_cvv_cd", length = 3)
    private String cardCvvCd;
    
    @Column(name = "card_embossed_name", length = 50)
    private String cardEmbossedName;
    
    @Column(name = "card_expiry_date")
    private LocalDate cardExpiryDate;
    
    @Column(name = "card_active_status", length = 1)
    private String cardActiveStatus; // Y/N
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_acct_id", insertable = false, updatable = false)
    private Account account;
}
```

#### Transaction Entity
```java
@Entity
@Table(name = "transaction", indexes = {
    @Index(name = "idx_trans_acct_date", columnList = "tran_card_num,tran_date"),
    @Index(name = "idx_trans_type", columnList = "tran_type_cd")
})
public class Transaction {
    @Id
    @Column(name = "tran_id", length = 16)
    private String tranId;
    
    @Column(name = "tran_type_cd", length = 2, nullable = false)
    private String tranTypeCd;
    
    @Column(name = "tran_cat_cd", length = 4)
    private String tranCatCd;
    
    @Column(name = "tran_source", length = 10)
    private String tranSource;
    
    @Column(name = "tran_desc", length = 100)
    private String tranDesc;
    
    @Column(name = "tran_amt", precision = 10, scale = 2, nullable = false)
    private BigDecimal tranAmt;
    
    @Column(name = "tran_card_num", length = 16, nullable = false)
    private String tranCardNum;
    
    @Column(name = "tran_merchant_id", length = 9)
    private String tranMerchantId;
    
    @Column(name = "tran_merchant_name", length = 50)
    private String tranMerchantName;
    
    @Column(name = "tran_merchant_city", length = 50)
    private String tranMerchantCity;
    
    @Column(name = "tran_merchant_zip", length = 10)
    private String tranMerchantZip;
    
    @Column(name = "tran_date", nullable = false)
    private LocalDateTime tranDate;
    
    @Column(name = "tran_orig_ts")
    private LocalDateTime tranOrigTs;
    
    @Column(name = "tran_proc_ts")
    private LocalDateTime tranProcTs;
}
```

#### Customer Entity
```java
@Entity
@Table(name = "customer")
public class Customer {
    @Id
    @Column(name = "cust_id", length = 9)
    private String custId;
    
    @Column(name = "cust_first_name", length = 25, nullable = false)
    private String custFirstName;
    
    @Column(name = "cust_middle_name", length = 25)
    private String custMiddleName;
    
    @Column(name = "cust_last_name", length = 25, nullable = false)
    private String custLastName;
    
    @Column(name = "cust_addr_line_1", length = 50)
    private String custAddrLine1;
    
    @Column(name = "cust_addr_line_2", length = 50)
    private String custAddrLine2;
    
    @Column(name = "cust_addr_line_3", length = 50)
    private String custAddrLine3;
    
    @Column(name = "cust_addr_state_cd", length = 2)
    private String custAddrStateCd;
    
    @Column(name = "cust_addr_country_cd", length = 3)
    private String custAddrCountryCd;
    
    @Column(name = "cust_addr_zip", length = 10)
    private String custAddrZip;
    
    @Column(name = "cust_phone_num_1", length = 15)
    private String custPhoneNum1;
    
    @Column(name = "cust_phone_num_2", length = 15)
    private String custPhoneNum2;
    
    @Column(name = "cust_ssn", length = 9)
    private String custSsn;
    
    @Column(name = "cust_govt_issued_id", length = 20)
    private String custGovtIssuedId;
    
    @Column(name = "cust_dob_yyyy_mm_dd")
    private LocalDate custDobYyyyMmDd;
    
    @Column(name = "cust_fico_credit_score")
    private Integer custFicoCreditScore;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Account> accounts;
}
```

### Frontend TypeScript Interfaces

#### User Interface
```typescript
export interface User {
  userId: string;
  firstName: string;
  lastName: string;
  userType: 'A' | 'U';
}

export interface SigninRequest {
  userId: string;
  password: string;
}

export interface SigninResponse {
  user: User;
  message: string;
}
```

#### Account Interface
```typescript
export interface Account {
  acctId: string;
  acctActiveStatus: 'Y' | 'N';
  acctCurrBal: number;
  acctCreditLimit: number;
  acctCashCreditLimit: number;
  acctOpenDate: string;
  acctExpirationDate: string;
  acctReissueDate: string;
  acctCurrCycCredit: number;
  acctCurrCycDebit: number;
  acctGroupId: string;
  customer?: Customer;
  cards?: Card[];
}

export interface AccountListResponse {
  data: Account[];
  total: number;
  page: number;
  pageSize: number;
}
```

#### Transaction Interface
```typescript
export interface Transaction {
  tranId: string;
  tranTypeCd: string;
  tranCatCd: string;
  tranSource: string;
  tranDesc: string;
  tranAmt: number;
  tranCardNum: string;
  tranMerchantId: string;
  tranMerchantName: string;
  tranMerchantCity: string;
  tranMerchantZip: string;
  tranDate: string;
  tranOrigTs: string;
  tranProcTs: string;
}

export interface TransactionFilters {
  startDate?: string;
  endDate?: string;
  accountId?: string;
  transactionType?: string;
  minAmount?: number;
  maxAmount?: number;
}
```

#### API Response Interface
```typescript
export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  message?: string;
  errors?: Record<string, string[]>;
}

export interface PaginatedResponse<T> {
  data: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property Reflection

After analyzing all acceptance criteria, the following redundancies were identified and consolidated:
- Requirements 2.3 and 2.5 both address cache invalidation on updates - consolidated into Property 3
- Requirements 1.4 and 4.3 both address password hashing - consolidated into Property 2
- Requirements 2.2 and 6.2 both address caching behavior - consolidated into Property 3

### Authentication and Security Properties

**Property 1: Valid credentials authenticate successfully**
*For any* valid user credentials in the database, when authentication is attempted, the Backend Service should successfully authenticate the user and return user information.
**Validates: Requirements 1.1**

**Property 2: Passwords are always hashed with BCrypt**
*For any* password being stored in the database, it must be hashed using BCrypt with strength factor 12, and the stored value must never be plaintext.
**Validates: Requirements 1.4, 4.3**

**Property 3: JWT tokens have correct expiration**
*For any* successful authentication, the generated JWT token should have an expiration time of exactly 15 minutes from creation and be returned in an httpOnly cookie.
**Validates: Requirements 1.2**

**Property 4: Protected endpoints validate tokens**
*For any* request to a protected endpoint, the Backend Service should validate the JWT token and reject requests with invalid or expired tokens.
**Validates: Requirements 1.3**

**Property 5: Admin users have admin access**
*For any* user with administrator role (type 'A'), the Backend Service should grant access to all administrative endpoints.
**Validates: Requirements 1.5**

**Property 6: Authentication cookies are secure**
*For any* authentication cookie set by the Backend Service, it must have both httpOnly and secure flags enabled.
**Validates: Requirements 4.4**

### Data Management Properties

**Property 7: Account retrieval includes cards**
*For any* account retrieval request, the response should include the account data and all associated card records.
**Validates: Requirements 2.1**

**Property 8: Cache invalidation on updates**
*For any* account update operation, the Backend Service should invalidate the corresponding Redis cache entry before returning success.
**Validates: Requirements 2.3, 2.5**

**Property 9: Pagination returns correct subset**
*For any* paginated request with page number N and page size S, the response should contain exactly S items (or fewer for the last page) starting at offset N*S.
**Validates: Requirements 2.4**

**Property 10: Transaction filtering works correctly**
*For any* transaction query with filters, all returned transactions should match all specified filter criteria (date range, account, type).
**Validates: Requirements 3.1**

**Property 11: Transaction sorting is correct**
*For any* transaction query with sort parameter, the returned transactions should be ordered according to the specified field and direction.
**Validates: Requirements 3.2**

**Property 12: Transaction creation is atomic**
*For any* transaction creation, either both the transaction record and the account balance update succeed, or both fail with no partial state.
**Validates: Requirements 3.3**

**Property 13: Currency formatting is locale-aware**
*For any* transaction displayed in the frontend, currency values should be formatted according to the user's locale settings.
**Validates: Requirements 3.5**

### Security Properties

**Property 14: User content is sanitized**
*For any* user-generated content rendered in the Frontend Application, it should be sanitized using DOMPurify to remove dangerous HTML.
**Validates: Requirements 4.1**

**Property 15: Rate limiting prevents abuse**
*For any* API endpoint, when request rate exceeds the configured threshold, subsequent requests should be rejected with HTTP 429 status.
**Validates: Requirements 4.2**

**Property 16: Input validation prevents injection**
*For any* user input submitted to the Backend Service, it should be validated against the defined schema and reject invalid input.
**Validates: Requirements 4.5**

### API Design Properties

**Property 17: API responses have consistent format**
*For any* API response from the Backend Service, it should have a consistent structure with success, data, and message fields.
**Validates: Requirements 5.2**

**Property 18: Error responses have correct status codes**
*For any* error condition in the Backend Service, the HTTP response should have an appropriate status code (4xx for client errors, 5xx for server errors).
**Validates: Requirements 5.3**

**Property 19: CORS headers are present**
*For any* cross-origin API request, the Backend Service should include appropriate CORS headers in the response.
**Validates: Requirements 5.5**

### Performance Properties

**Property 20: Static assets have cache headers**
*For any* static asset served by the Frontend Application, the response should include appropriate cache-control headers.
**Validates: Requirements 6.5**

### Observability Properties

**Property 21: Requests are logged with required fields**
*For any* API request processed by the Backend Service, a log entry should be created containing timestamp, user ID, endpoint, and response time in JSON format.
**Validates: Requirements 7.2**

**Property 22: Errors are logged with context**
*For any* error that occurs in the Backend Service, it should be logged with stack trace and relevant context information.
**Validates: Requirements 7.4**

### Deployment Properties

**Property 23: Database migrations run on startup**
*For any* Backend Service startup, Flyway migrations should execute automatically before the application accepts requests.
**Validates: Requirements 8.4**

### Data Migration Properties

**Property 24: VSAM data transforms correctly**
*For any* VSAM record processed by migration scripts, it should be correctly transformed to the equivalent PostgreSQL table structure.
**Validates: Requirements 9.1**

**Property 25: COMP-3 conversion is accurate**
*For any* COMP-3 packed decimal value in COBOL data, the migration should convert it to the mathematically equivalent PostgreSQL numeric value.
**Validates: Requirements 9.2**

**Property 26: Migration preserves record counts**
*For any* completed migration, the total record count in PostgreSQL should equal the total record count in the source VSAM files.
**Validates: Requirements 9.3**

**Property 27: Legacy passwords are re-hashed**
*For any* user with a legacy password format, the first successful login should re-hash the password using BCrypt.
**Validates: Requirements 9.4**

**Property 28: Legacy IDs remain valid**
*For any* legacy transaction ID format, it should be accepted and stored correctly in the PostgreSQL schema.
**Validates: Requirements 9.5**

### UI Properties

**Property 29: UI is responsive across screen sizes**
*For any* screen size (mobile, tablet, desktop), the Frontend Application should render correctly without horizontal scrolling or layout breaks.
**Validates: Requirements 10.2**

**Property 30: Forms validate before submission**
*For any* form in the Frontend Application, Zod schema validation should execute before the API request is sent.
**Validates: Requirements 10.3**

**Property 31: Tables support required features**
*For any* data table in the Frontend Application, it should support sorting, filtering, and pagination functionality.
**Validates: Requirements 10.4**

### Configuration Properties

**Property 32: Configuration loads from environment**
*For any* Backend Service startup, configuration values should be loaded from environment variables and application.yml files.
**Validates: Requirements 12.1**

**Property 33: Profiles load correct settings**
*For any* active Spring profile (dev, staging, production), the Backend Service should load the profile-specific configuration.
**Validates: Requirements 12.2**

**Property 34: Secrets are not in plaintext**
*For any* sensitive configuration value (passwords, API keys), it should be loaded from AWS Secrets Manager or Parameter Store, not from plaintext files.
**Validates: Requirements 12.3**

**Property 35: Build injects environment config**
*For any* Frontend Application build, environment-specific API endpoints and feature flags should be injected at build time.
**Validates: Requirements 12.4**

**Property 36: Non-critical config supports hot reload**
*For any* non-critical configuration change, the Backend Service should reload the value without requiring a restart.
**Validates: Requirements 12.5**

## Error Handling

### Backend Error Handling Strategy

**Exception Hierarchy:**
```java
// Base exception
public class CardDemoException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;
}

// Specific exceptions
public class AuthenticationException extends CardDemoException {
    // 401 Unauthorized
}

public class AuthorizationException extends CardDemoException {
    // 403 Forbidden
}

public class ResourceNotFoundException extends CardDemoException {
    // 404 Not Found
}

public class ValidationException extends CardDemoException {
    // 400 Bad Request
}

public class BusinessRuleException extends CardDemoException {
    // 422 Unprocessable Entity
}
```

**Global Exception Handler:**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(
            AuthenticationException ex) {
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.error(ex.getMessage(), "AUTH_ERROR"));
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(
            ValidationException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage(), "VALIDATION_ERROR"));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("An unexpected error occurred", "INTERNAL_ERROR"));
    }
}
```

**Error Response Format:**
```json
{
  "success": false,
  "message": "Authentication failed",
  "errorCode": "AUTH_ERROR",
  "errors": {
    "userId": ["User not found"],
    "password": ["Invalid password"]
  },
  "timestamp": "2024-12-25T10:30:00Z"
}
```

### Frontend Error Handling Strategy

**API Error Interceptor:**
```typescript
// api/axios.ts
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Redirect to login
      authStore.logout();
      router.push('/login');
    } else if (error.response?.status === 403) {
      ElMessage.error('您沒有權限執行此操作');
    } else if (error.response?.status >= 500) {
      ElMessage.error('伺服器錯誤，請稍後再試');
    }
    return Promise.reject(error);
  }
);
```

**Form Validation Errors:**
```typescript
// composables/useForm.ts
const handleSubmit = async () => {
  try {
    const validatedData = schema.parse(formData);
    await apiCall(validatedData);
    ElMessage.success('操作成功');
  } catch (error) {
    if (error instanceof ZodError) {
      // Display validation errors
      error.errors.forEach(err => {
        ElMessage.error(`${err.path}: ${err.message}`);
      });
    } else {
      ElMessage.error('操作失敗');
    }
  }
};
```

**Error Boundaries:**
```vue
<!-- components/ErrorBoundary.vue -->
<template>
  <div v-if="error" class="error-container">
    <el-alert type="error" :title="error.message" show-icon />
    <el-button @click="retry">重試</el-button>
  </div>
  <slot v-else />
</template>

<script setup lang="ts">
import { ref, onErrorCaptured } from 'vue';

const error = ref<Error | null>(null);

onErrorCaptured((err) => {
  error.value = err;
  return false; // Prevent error propagation
});

const retry = () => {
  error.value = null;
};
</script>
```

## Testing Strategy

### Backend Testing

**Unit Testing with JUnit 5:**
- Test individual service methods with mocked dependencies
- Test repository queries with H2 in-memory database
- Test utility functions and validators
- Target: 80% code coverage minimum

**Example Unit Test:**
```java
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private UserSecurityRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtTokenProvider tokenProvider;
    
    @InjectMocks
    private AuthService authService;
    
    @Test
    void signin_WithValidCredentials_ReturnsToken() {
        // Given
        UserSecurity user = new UserSecurity();
        user.setSecUsrId("USER001");
        user.setSecUsrPwd("$2a$12$hashedPassword");
        
        when(userRepository.findById("USER001"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", user.getSecUsrPwd()))
            .thenReturn(true);
        when(tokenProvider.generateAccessToken("USER001", "U"))
            .thenReturn("jwt.token.here");
        
        // When
        SigninResponseDto response = authService.signin(
            new SigninRequestDto("USER001", "password")
        );
        
        // Then
        assertNotNull(response);
        assertEquals("USER001", response.getUser().getUserId());
    }
}
```

**Integration Testing with Spring Boot Test:**
- Test complete API endpoints with TestRestTemplate
- Test database interactions with Testcontainers
- Test security configurations
- Test caching behavior with embedded Redis

**Example Integration Test:**
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
class AuthControllerIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void signin_WithValidCredentials_Returns200() {
        // Given
        SigninRequestDto request = new SigninRequestDto("USER001", "password");
        
        // When
        ResponseEntity<ApiResponse<SigninResponseDto>> response = 
            restTemplate.postForEntity(
                "/api/v1/auth/signin",
                request,
                new ParameterizedTypeReference<>() {}
            );
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }
}
```

**Property-Based Testing with jqwik:**
- Test universal properties across many generated inputs
- Each property test runs minimum 100 iterations
- Tag each test with the design document property number

**Example Property Test:**
```java
class AccountServicePropertyTest {
    
    @Property
    @Label("Feature: cobol-to-modern-transformation, Property 9: Pagination returns correct subset")
    void pagination_ReturnsCorrectSubset(
            @ForAll @IntRange(min = 0, max = 10) int page,
            @ForAll @IntRange(min = 1, max = 50) int pageSize) {
        
        // Given: A list of accounts
        List<Account> allAccounts = generateAccounts(100);
        
        // When: Requesting a specific page
        Page<AccountDto> result = accountService.getAccounts(page, pageSize);
        
        // Then: Should return correct subset
        int expectedSize = Math.min(pageSize, 
            Math.max(0, allAccounts.size() - page * pageSize));
        assertEquals(expectedSize, result.getContent().size());
        
        // And: Items should be from correct offset
        int offset = page * pageSize;
        for (int i = 0; i < result.getContent().size(); i++) {
            assertEquals(
                allAccounts.get(offset + i).getAcctId(),
                result.getContent().get(i).getAcctId()
            );
        }
    }
}
```

### Frontend Testing

**Unit Testing with Vitest:**
- Test composables and utility functions
- Test Pinia store actions and getters
- Test component business logic
- Target: 80% code coverage minimum

**Example Unit Test:**
```typescript
// stores/useAuthStore.spec.ts
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useAuthStore } from './useAuthStore';

describe('useAuthStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia());
  });

  it('should authenticate user successfully', async () => {
    const store = useAuthStore();
    const mockUser = { userId: 'USER001', firstName: 'John' };
    
    vi.spyOn(api.auth, 'login').mockResolvedValue({
      success: true,
      data: { user: mockUser }
    });

    await store.login({ userId: 'USER001', password: 'password' });

    expect(store.user).toEqual(mockUser);
    expect(store.isAuthenticated).toBe(true);
  });
});
```

**Component Testing with Vue Test Utils:**
- Test component rendering and interactions
- Test form validation
- Test event emissions

**Example Component Test:**
```typescript
// components/AccountForm.spec.ts
import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import AccountForm from './AccountForm.vue';

describe('AccountForm', () => {
  it('should validate required fields', async () => {
    const wrapper = mount(AccountForm, {
      props: { mode: 'create' }
    });

    await wrapper.find('form').trigger('submit');

    expect(wrapper.text()).toContain('請輸入帳戶 ID');
  });

  it('should emit submit event with form data', async () => {
    const wrapper = mount(AccountForm, {
      props: { mode: 'create' }
    });

    await wrapper.find('input[name="acctId"]').setValue('ACC001');
    await wrapper.find('form').trigger('submit');

    expect(wrapper.emitted('submit')).toBeTruthy();
    expect(wrapper.emitted('submit')[0][0]).toEqual(
      expect.objectContaining({ acctId: 'ACC001' })
    );
  });
});
```

**E2E Testing with Playwright:**
- Test critical user flows
- Test authentication flow
- Test account management operations
- Test transaction processing

**Example E2E Test:**
```typescript
// e2e/auth.spec.ts
import { test, expect } from '@playwright/test';

test('user can login and access dashboard', async ({ page }) => {
  // Navigate to login page
  await page.goto('/login');

  // Fill in credentials
  await page.fill('input[name="userId"]', 'USER001');
  await page.fill('input[name="password"]', 'password');

  // Submit form
  await page.click('button[type="submit"]');

  // Should redirect to dashboard
  await expect(page).toHaveURL('/dashboard');
  await expect(page.locator('h1')).toContainText('儀表板');
});
```

### Test Execution Strategy

**Local Development:**
```bash
# Backend tests
cd backend
./mvnw test                    # Unit tests
./mvnw verify                  # Integration tests
./mvnw test -Djqwik.tries=100  # Property tests

# Frontend tests
cd frontend
npm run test:unit              # Unit tests
npm run test:e2e               # E2E tests
npm run test:coverage          # Coverage report
```

**CI/CD Pipeline:**
```yaml
# .github/workflows/test.yml
name: Test
on: [push, pull_request]

jobs:
  backend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
      - name: Run tests
        run: |
          cd backend
          ./mvnw verify
      - name: Upload coverage
        uses: codecov/codecov-action@v3

  frontend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '18'
      - name: Run tests
        run: |
          cd frontend
          npm ci
          npm run test:unit
          npm run test:e2e
      - name: Upload coverage
        uses: codecov/codecov-action@v3
```

## Deployment Architecture

### AWS Infrastructure

**Network Architecture:**
```
VPC (10.0.0.0/16)
├── Public Subnets (10.0.1.0/24, 10.0.2.0/24)
│   └── ALB
├── Private Subnets (10.0.10.0/24, 10.0.11.0/24)
│   ├── ECS Tasks (Frontend + Backend)
│   └── NAT Gateway
└── Database Subnets (10.0.20.0/24, 10.0.21.0/24)
    ├── RDS PostgreSQL (Multi-AZ)
    └── ElastiCache Redis
```

**ECS Service Configuration:**
```yaml
# Task Definition
Family: carddemo-backend
CPU: 512
Memory: 1024
Containers:
  - Name: backend
    Image: carddemo-backend:latest
    PortMappings:
      - ContainerPort: 8080
        Protocol: tcp
    Environment:
      - Name: SPRING_PROFILES_ACTIVE
        Value: production
      - Name: RDS_ENDPOINT
        ValueFrom: /carddemo/rds/endpoint
    HealthCheck:
      Command: ["CMD-SHELL", "curl -f http://localhost:8080/health || exit 1"]
      Interval: 30
      Timeout: 5
      Retries: 3
```

**Auto Scaling Configuration:**
```yaml
# ECS Service Auto Scaling
MinCapacity: 2
MaxCapacity: 10
TargetTrackingScaling:
  - MetricType: ECSServiceAverageCPUUtilization
    TargetValue: 70
  - MetricType: ECSServiceAverageMemoryUtilization
    TargetValue: 80
```

### Monitoring and Alerting

**CloudWatch Metrics:**
- CPU Utilization
- Memory Utilization
- Request Count
- Response Time (p50, p95, p99)
- Error Rate
- Database Connections
- Cache Hit Rate

**CloudWatch Alarms:**
```yaml
# High CPU Alarm
AlarmName: carddemo-high-cpu
MetricName: CPUUtilization
Threshold: 70
EvaluationPeriods: 2
AlarmActions:
  - SNS Topic ARN

# High Error Rate Alarm
AlarmName: carddemo-high-errors
MetricName: 5XXError
Threshold: 10
EvaluationPeriods: 1
AlarmActions:
  - SNS Topic ARN
```

**Application Logs:**
```json
{
  "timestamp": "2024-12-25T10:30:00.123Z",
  "level": "INFO",
  "logger": "com.carddemo.controller.AuthController",
  "message": "User login successful",
  "traceId": "abc123",
  "userId": "USER001",
  "endpoint": "/api/v1/auth/signin",
  "method": "POST",
  "statusCode": 200,
  "responseTime": 45
}
```

### Security Considerations

**Network Security:**
- ALB accepts HTTPS only (port 443)
- ECS tasks in private subnets
- Security groups restrict traffic
- RDS accessible only from ECS security group

**Application Security:**
- JWT tokens with short expiration
- BCrypt password hashing (strength 12)
- Rate limiting on all endpoints
- Input validation on all requests
- XSS protection with DOMPurify
- CSRF protection disabled (stateless API)
- CORS with whitelist origins
- httpOnly and secure cookies

**Data Security:**
- RDS encryption at rest
- SSL/TLS for data in transit
- Secrets in AWS Secrets Manager
- No sensitive data in logs
- Regular security updates

### Backup and Disaster Recovery

**Database Backups:**
- Automated daily backups (7-day retention)
- Backup window: 03:00-04:00 UTC
- Multi-AZ deployment for high availability
- Point-in-time recovery enabled

**Disaster Recovery Plan:**
1. RTO (Recovery Time Objective): 1 hour
2. RPO (Recovery Point Objective): 5 minutes
3. Backup restoration procedure documented
4. Regular DR drills scheduled quarterly

### Performance Optimization

**Backend Optimizations:**
- Connection pooling (HikariCP)
- Redis caching for frequently accessed data
- Database query optimization with indexes
- Lazy loading for entity relationships
- Async processing for long-running tasks

**Frontend Optimizations:**
- Code splitting and lazy loading
- Tree shaking to remove unused code
- Image optimization and lazy loading
- CDN for static assets
- Gzip compression
- Browser caching with appropriate headers

**Database Optimizations:**
```sql
-- Indexes for common queries
CREATE INDEX idx_account_customer ON account(cust_id);
CREATE INDEX idx_transaction_card_date ON transaction(tran_card_num, tran_date);
CREATE INDEX idx_transaction_type ON transaction(tran_type_cd);
CREATE INDEX idx_card_account ON card(card_acct_id);

-- Partitioning for large tables
CREATE TABLE transaction_2024 PARTITION OF transaction
FOR VALUES FROM ('2024-01-01') TO ('2025-01-01');
```

This design provides a comprehensive blueprint for transforming the COBOL CardDemo application into a modern, cloud-native system with strong emphasis on security, performance, and maintainability.

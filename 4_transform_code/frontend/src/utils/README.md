# Utility Functions

Pure utility functions and helper modules for the CardDemo application.

## Purpose

This directory contains utility functions that:
- Are pure functions (no side effects)
- Can be used across the application
- Provide common functionality
- Are easily testable

## Structure

```
utils/
├── formatters.ts     # Date, currency, and text formatters
├── validators.ts     # Custom validation functions
├── constants.ts      # Application constants
├── helpers.ts        # General helper functions
├── sanitize.ts       # XSS protection utilities
└── date.ts          # Date manipulation utilities
```

## Usage Examples

### Formatters

```typescript
// utils/formatters.ts

/**
 * Format a number as currency
 */
export function formatCurrency(
  amount: number,
  currency: string = 'USD',
  locale: string = 'en-US'
): string {
  return new Intl.NumberFormat(locale, {
    style: 'currency',
    currency
  }).format(amount)
}

/**
 * Format a date string
 */
export function formatDate(
  date: string | Date,
  format: 'short' | 'long' | 'full' = 'short',
  locale: string = 'en-US'
): string {
  const dateObj = typeof date === 'string' ? new Date(date) : date
  
  const options: Intl.DateTimeFormatOptions = {
    short: { year: 'numeric', month: '2-digit', day: '2-digit' },
    long: { year: 'numeric', month: 'long', day: 'numeric' },
    full: { 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }
  }[format]
  
  return new Intl.DateTimeFormat(locale, options).format(dateObj)
}

/**
 * Format a phone number
 */
export function formatPhoneNumber(phone: string): string {
  const cleaned = phone.replace(/\D/g, '')
  const match = cleaned.match(/^(\d{3})(\d{3})(\d{4})$/)
  
  if (match) {
    return `(${match[1]}) ${match[2]}-${match[3]}`
  }
  
  return phone
}

/**
 * Format account number with masking
 */
export function formatAccountNumber(
  accountNumber: string,
  maskLength: number = 4
): string {
  if (accountNumber.length <= maskLength) {
    return accountNumber
  }
  
  const visible = accountNumber.slice(-maskLength)
  const masked = '*'.repeat(accountNumber.length - maskLength)
  
  return masked + visible
}

/**
 * Truncate text with ellipsis
 */
export function truncate(text: string, maxLength: number): string {
  if (text.length <= maxLength) {
    return text
  }
  
  return text.slice(0, maxLength - 3) + '...'
}
```

### Validators

```typescript
// utils/validators.ts

/**
 * Validate email format
 */
export function isValidEmail(email: string): boolean {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

/**
 * Validate phone number format
 */
export function isValidPhoneNumber(phone: string): boolean {
  const phoneRegex = /^\(?(\d{3})\)?[- ]?(\d{3})[- ]?(\d{4})$/
  return phoneRegex.test(phone)
}

/**
 * Validate credit card number using Luhn algorithm
 */
export function isValidCardNumber(cardNumber: string): boolean {
  const cleaned = cardNumber.replace(/\D/g, '')
  
  if (cleaned.length < 13 || cleaned.length > 19) {
    return false
  }
  
  let sum = 0
  let isEven = false
  
  for (let i = cleaned.length - 1; i >= 0; i--) {
    let digit = parseInt(cleaned[i], 10)
    
    if (isEven) {
      digit *= 2
      if (digit > 9) {
        digit -= 9
      }
    }
    
    sum += digit
    isEven = !isEven
  }
  
  return sum % 10 === 0
}

/**
 * Validate password strength
 */
export function validatePasswordStrength(password: string): {
  isValid: boolean
  errors: string[]
} {
  const errors: string[] = []
  
  if (password.length < 8) {
    errors.push('Password must be at least 8 characters')
  }
  
  if (!/[A-Z]/.test(password)) {
    errors.push('Password must contain at least one uppercase letter')
  }
  
  if (!/[a-z]/.test(password)) {
    errors.push('Password must contain at least one lowercase letter')
  }
  
  if (!/[0-9]/.test(password)) {
    errors.push('Password must contain at least one number')
  }
  
  if (!/[!@#$%^&*]/.test(password)) {
    errors.push('Password must contain at least one special character')
  }
  
  return {
    isValid: errors.length === 0,
    errors
  }
}

/**
 * Validate date range
 */
export function isValidDateRange(startDate: Date, endDate: Date): boolean {
  return startDate <= endDate
}
```

### Constants

```typescript
// utils/constants.ts

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

export const API_TIMEOUT = 30000 // 30 seconds

export const PAGE_SIZES = [10, 20, 50, 100] as const

export const DEFAULT_PAGE_SIZE = 20

export const DATE_FORMAT = 'YYYY-MM-DD'

export const DATETIME_FORMAT = 'YYYY-MM-DD HH:mm:ss'

export const CURRENCY = 'USD'

export const LOCALE = 'en-US'

export const TRANSACTION_TYPES = {
  PURCHASE: '01',
  REFUND: '02',
  PAYMENT: '03',
  FEE: '04'
} as const

export const ACCOUNT_STATUS = {
  ACTIVE: 'Y',
  INACTIVE: 'N'
} as const

export const USER_TYPES = {
  ADMIN: 'A',
  USER: 'U'
} as const

export const ROUTES = {
  HOME: '/',
  LOGIN: '/login',
  ACCOUNTS: '/accounts',
  ACCOUNT_DETAIL: '/accounts/:id',
  TRANSACTIONS: '/transactions',
  TRANSACTION_DETAIL: '/transactions/:id',
  PROFILE: '/profile',
  SETTINGS: '/settings'
} as const

export const STORAGE_KEYS = {
  AUTH_TOKEN: 'auth_token',
  USER_PREFERENCES: 'user_preferences',
  THEME: 'theme'
} as const
```

### Helpers

```typescript
// utils/helpers.ts

/**
 * Debounce function execution
 */
export function debounce<T extends (...args: any[]) => any>(
  func: T,
  wait: number
): (...args: Parameters<T>) => void {
  let timeout: ReturnType<typeof setTimeout> | null = null
  
  return function executedFunction(...args: Parameters<T>) {
    const later = () => {
      timeout = null
      func(...args)
    }
    
    if (timeout) {
      clearTimeout(timeout)
    }
    
    timeout = setTimeout(later, wait)
  }
}

/**
 * Throttle function execution
 */
export function throttle<T extends (...args: any[]) => any>(
  func: T,
  limit: number
): (...args: Parameters<T>) => void {
  let inThrottle: boolean = false
  
  return function executedFunction(...args: Parameters<T>) {
    if (!inThrottle) {
      func(...args)
      inThrottle = true
      setTimeout(() => (inThrottle = false), limit)
    }
  }
}

/**
 * Deep clone an object
 */
export function deepClone<T>(obj: T): T {
  return JSON.parse(JSON.stringify(obj))
}

/**
 * Check if object is empty
 */
export function isEmpty(obj: any): boolean {
  if (obj == null) return true
  if (Array.isArray(obj) || typeof obj === 'string') return obj.length === 0
  if (typeof obj === 'object') return Object.keys(obj).length === 0
  return false
}

/**
 * Generate random ID
 */
export function generateId(prefix: string = ''): string {
  const timestamp = Date.now().toString(36)
  const random = Math.random().toString(36).substring(2, 9)
  return prefix ? `${prefix}_${timestamp}_${random}` : `${timestamp}_${random}`
}

/**
 * Sleep for specified milliseconds
 */
export function sleep(ms: number): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms))
}

/**
 * Retry async function with exponential backoff
 */
export async function retry<T>(
  fn: () => Promise<T>,
  maxAttempts: number = 3,
  delay: number = 1000
): Promise<T> {
  let lastError: Error
  
  for (let attempt = 1; attempt <= maxAttempts; attempt++) {
    try {
      return await fn()
    } catch (error) {
      lastError = error as Error
      
      if (attempt < maxAttempts) {
        await sleep(delay * Math.pow(2, attempt - 1))
      }
    }
  }
  
  throw lastError!
}
```

### Sanitization

```typescript
// utils/sanitize.ts
import DOMPurify from 'dompurify'

/**
 * Sanitize HTML to prevent XSS attacks
 */
export function sanitizeHtml(html: string): string {
  return DOMPurify.sanitize(html, {
    ALLOWED_TAGS: ['b', 'i', 'em', 'strong', 'a', 'p', 'br'],
    ALLOWED_ATTR: ['href', 'target']
  })
}

/**
 * Sanitize user input for display
 */
export function sanitizeInput(input: string): string {
  return input
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#x27;')
    .replace(/\//g, '&#x2F;')
}

/**
 * Strip all HTML tags
 */
export function stripHtml(html: string): string {
  return DOMPurify.sanitize(html, { ALLOWED_TAGS: [] })
}
```

### Date Utilities

```typescript
// utils/date.ts

/**
 * Check if date is today
 */
export function isToday(date: Date): boolean {
  const today = new Date()
  return (
    date.getDate() === today.getDate() &&
    date.getMonth() === today.getMonth() &&
    date.getFullYear() === today.getFullYear()
  )
}

/**
 * Get date range for common periods
 */
export function getDateRange(period: 'today' | 'week' | 'month' | 'year'): {
  startDate: Date
  endDate: Date
} {
  const now = new Date()
  const endDate = new Date(now)
  let startDate = new Date(now)
  
  switch (period) {
    case 'today':
      startDate.setHours(0, 0, 0, 0)
      endDate.setHours(23, 59, 59, 999)
      break
    case 'week':
      startDate.setDate(now.getDate() - 7)
      break
    case 'month':
      startDate.setMonth(now.getMonth() - 1)
      break
    case 'year':
      startDate.setFullYear(now.getFullYear() - 1)
      break
  }
  
  return { startDate, endDate }
}

/**
 * Calculate days between dates
 */
export function daysBetween(date1: Date, date2: Date): number {
  const oneDay = 24 * 60 * 60 * 1000
  return Math.round(Math.abs((date1.getTime() - date2.getTime()) / oneDay))
}
```

## Guidelines

1. **Pure functions**: Utilities should be pure functions without side effects
2. **Single responsibility**: Each function should do one thing well
3. **Type safety**: Use TypeScript for all utilities
4. **Documentation**: Add JSDoc comments for all functions
5. **Testing**: Write unit tests for all utilities
6. **No dependencies**: Minimize external dependencies
7. **Export named**: Use named exports, not default exports

## Testing Utilities

```typescript
import { describe, it, expect } from 'vitest'
import { formatCurrency, formatDate } from './formatters'

describe('formatters', () => {
  describe('formatCurrency', () => {
    it('should format USD currency', () => {
      expect(formatCurrency(1234.56)).toBe('$1,234.56')
    })
    
    it('should handle zero', () => {
      expect(formatCurrency(0)).toBe('$0.00')
    })
    
    it('should handle negative numbers', () => {
      expect(formatCurrency(-100)).toBe('-$100.00')
    })
  })
  
  describe('formatDate', () => {
    it('should format date in short format', () => {
      const date = new Date('2024-12-25')
      expect(formatDate(date, 'short')).toBe('12/25/2024')
    })
  })
})
```

## Best Practices

1. **Keep it simple**: Utilities should be simple and focused
2. **Avoid state**: Don't maintain state in utility functions
3. **Error handling**: Handle edge cases and invalid inputs
4. **Performance**: Optimize for performance when needed
5. **Reusability**: Design for reuse across the application
6. **Documentation**: Provide clear examples in comments
7. **Testing**: Achieve high test coverage for utilities

# Frontend Project Structure

This document describes the organization of the Vue 3 frontend application for the CardDemo modernization project.

## Directory Overview

```
src/
├── api/              # API client modules and HTTP request handlers
├── assets/           # Static assets (images, fonts, global CSS)
├── components/       # Vue components
│   ├── base/        # Reusable base components (buttons, inputs, cards)
│   ├── business/    # Business-specific components (account forms, transaction tables)
│   └── examples/    # Example components for design system reference
├── composables/      # Vue composition functions (reusable logic)
├── router/           # Vue Router configuration and route definitions
├── stores/           # Pinia state management stores
├── styles/           # Global styles, design tokens, and theme configuration
├── types/            # TypeScript type definitions and interfaces
├── utils/            # Utility functions and helpers
└── views/            # Page-level components (route views)
```

## Folder Descriptions

### `/api`
Contains API client modules for communicating with the backend REST API.

**Purpose:**
- Centralized HTTP request handling
- API endpoint definitions
- Request/response type definitions
- Axios instance configuration

**Example files:**
- `axios.ts` - Configured Axios instance with interceptors
- `auth.ts` - Authentication API calls (login, logout, me)
- `accounts.ts` - Account management API calls
- `transactions.ts` - Transaction API calls

### `/assets`
Static assets that are processed by Vite during build.

**Purpose:**
- Images and icons
- Fonts
- Global CSS files
- Other static resources

**Example files:**
- `main.css` - Global CSS imports and base styles
- `logo.png` - Application logo
- `icons/` - SVG icons

### `/components`
Vue components organized by type and purpose.

#### `/components/base`
Reusable, generic UI components that are not tied to specific business logic.

**Purpose:**
- Design system components
- Wrapper components for Element Plus
- Generic form controls
- Layout components

**Example components:**
- `BaseButton.vue` - Styled button component
- `BaseInput.vue` - Styled input component
- `BaseCard.vue` - Card container component
- `BaseTable.vue` - Table wrapper component
- `BaseModal.vue` - Modal dialog component

#### `/components/business`
Business-specific components that implement domain logic.

**Purpose:**
- Feature-specific components
- Complex form components
- Data display components
- Business workflow components

**Example components:**
- `AccountCard.vue` - Account information card
- `TransactionTable.vue` - Transaction list table
- `AccountForm.vue` - Account creation/edit form
- `TransactionFilters.vue` - Transaction filter controls
- `UserProfile.vue` - User profile display

#### `/components/examples`
Example components demonstrating design system usage.

**Purpose:**
- Design system documentation
- Component usage examples
- Development reference

### `/composables`
Vue composition functions that encapsulate reusable logic.

**Purpose:**
- Shared reactive logic
- API integration logic
- Form handling
- Pagination logic
- Data fetching patterns

**Example files:**
- `useApi.ts` - API client composable
- `usePagination.ts` - Pagination state and logic
- `useForm.ts` - Form validation and submission
- `useAuth.ts` - Authentication state and methods
- `useDebounce.ts` - Debounce utility

**Naming convention:** All composables should start with `use` prefix.

### `/router`
Vue Router configuration and route definitions.

**Purpose:**
- Route definitions
- Navigation guards
- Route meta information
- Lazy loading configuration

**Example files:**
- `index.ts` - Main router configuration
- `guards.ts` - Navigation guards (auth, permissions)
- `routes.ts` - Route definitions

### `/stores`
Pinia stores for global state management.

**Purpose:**
- Application state management
- Shared data between components
- API data caching
- User session management

**Example files:**
- `auth.ts` - Authentication state (user, token, permissions)
- `accounts.ts` - Account data and operations
- `transactions.ts` - Transaction data and filters
- `ui.ts` - UI state (sidebar, modals, notifications)

**Naming convention:** Store files should be named after the domain they manage.

### `/styles`
Global styles, design tokens, and theme configuration.

**Purpose:**
- Design system tokens
- Element Plus theme customization
- Global CSS utilities
- SCSS variables and mixins

**Example files:**
- `design-tokens.ts` - Design system tokens (colors, spacing, typography)
- `element-plus-theme.scss` - Element Plus theme overrides
- `main.css` - Global CSS imports

### `/types`
TypeScript type definitions and interfaces.

**Purpose:**
- API request/response types
- Domain model interfaces
- Utility types
- Type guards and validators

**Example files:**
- `api.ts` - API-related types (ApiResponse, PaginatedResponse)
- `models.ts` - Domain model interfaces (User, Account, Transaction)
- `forms.ts` - Form-related types
- `common.ts` - Common utility types

**Naming convention:** Use descriptive names and organize by domain.

### `/utils`
Utility functions and helper modules.

**Purpose:**
- Pure utility functions
- Data formatters
- Validators
- Constants
- Helper functions

**Example files:**
- `formatters.ts` - Date, currency, and text formatters
- `validators.ts` - Custom validation functions
- `constants.ts` - Application constants
- `helpers.ts` - General helper functions
- `sanitize.ts` - XSS protection utilities (DOMPurify)

### `/views`
Page-level components that correspond to routes.

**Purpose:**
- Route components
- Page layouts
- Feature pages
- Dashboard views

**Example files:**
- `HomeView.vue` - Home/dashboard page
- `LoginView.vue` - Login page
- `AccountListView.vue` - Account list page
- `AccountDetailView.vue` - Account detail page
- `TransactionListView.vue` - Transaction list page
- `NotFoundView.vue` - 404 error page

**Naming convention:** All view components should end with `View.vue` suffix.

## File Naming Conventions

### Components
- **PascalCase** for component files: `AccountCard.vue`, `BaseButton.vue`
- **Base components** should start with `Base` prefix
- **View components** should end with `View` suffix

### TypeScript/JavaScript
- **camelCase** for regular files: `formatters.ts`, `validators.ts`
- **PascalCase** for class files: `ApiClient.ts`
- **kebab-case** for multi-word utilities: `date-helpers.ts`

### Composables
- **camelCase** starting with `use`: `useAuth.ts`, `usePagination.ts`

### Stores
- **camelCase** domain names: `auth.ts`, `accounts.ts`, `transactions.ts`

## Import Conventions

### Absolute Imports
Use `@/` alias for absolute imports from `src/`:

```typescript
import { useAuthStore } from '@/stores/auth'
import { AccountCard } from '@/components/business/AccountCard.vue'
import { formatCurrency } from '@/utils/formatters'
```

### Relative Imports
Use relative imports for files in the same directory:

```typescript
import { validateEmail } from './validators'
import type { User } from './types'
```

## Best Practices

1. **Single Responsibility**: Each file should have a single, well-defined purpose
2. **Composition over Inheritance**: Use composables for shared logic
3. **Type Safety**: Always define TypeScript types for props, emits, and data
4. **Component Size**: Keep components small and focused (< 300 lines)
5. **Reusability**: Extract common patterns into base components or composables
6. **Documentation**: Add JSDoc comments for complex functions and components
7. **Testing**: Co-locate test files with source files using `.test.ts` or `.spec.ts` suffix

## Code Organization Example

```typescript
// Good: Organized imports
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { useAuthStore } from '@/stores/auth'
import { useAccountsStore } from '@/stores/accounts'
import type { Account } from '@/types/models'
import { formatCurrency } from '@/utils/formatters'

import AccountCard from '@/components/business/AccountCard.vue'
import BaseButton from '@/components/base/BaseButton.vue'
```

## References

- [Vue 3 Style Guide](https://vuejs.org/style-guide/)
- [TypeScript Best Practices](https://www.typescriptlang.org/docs/handbook/declaration-files/do-s-and-don-ts.html)
- [Element Plus Documentation](https://element-plus.org/)
- [Pinia Documentation](https://pinia.vuejs.org/)

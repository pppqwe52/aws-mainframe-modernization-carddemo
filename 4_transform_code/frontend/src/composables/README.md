# Composables

Vue composition functions that encapsulate reusable reactive logic.

## Purpose

Composables provide a way to extract and reuse stateful logic across components. They:
- Encapsulate reactive state and logic
- Provide reusable functionality
- Follow the Composition API pattern
- Can be composed together
- Are testable in isolation

## Common Composables

### API Integration
- `useApi.ts` - HTTP client wrapper with error handling
- `useFetch.ts` - Data fetching with loading and error states
- `useInfiniteScroll.ts` - Infinite scroll pagination

### Form Handling
- `useForm.ts` - Form state and validation
- `useFormValidation.ts` - Zod schema validation
- `useFormSubmit.ts` - Form submission with loading states

### UI State
- `usePagination.ts` - Pagination state and controls
- `useModal.ts` - Modal open/close state
- `useDrawer.ts` - Drawer open/close state
- `useTable.ts` - Table sorting and filtering

### Utilities
- `useDebounce.ts` - Debounced values
- `useThrottle.ts` - Throttled functions
- `useLocalStorage.ts` - Local storage sync
- `useClipboard.ts` - Copy to clipboard

### Authentication
- `useAuth.ts` - Authentication state and methods
- `usePermissions.ts` - Permission checking

## Usage Example

```typescript
// composables/usePagination.ts
import { ref, computed } from 'vue'

export interface UsePaginationOptions {
  initialPage?: number
  initialPageSize?: number
}

export function usePagination(options: UsePaginationOptions = {}) {
  const currentPage = ref(options.initialPage ?? 1)
  const pageSize = ref(options.initialPageSize ?? 10)
  const total = ref(0)

  const totalPages = computed(() => 
    Math.ceil(total.value / pageSize.value)
  )

  const offset = computed(() => 
    (currentPage.value - 1) * pageSize.value
  )

  const goToPage = (page: number) => {
    if (page >= 1 && page <= totalPages.value) {
      currentPage.value = page
    }
  }

  const nextPage = () => {
    goToPage(currentPage.value + 1)
  }

  const prevPage = () => {
    goToPage(currentPage.value - 1)
  }

  const changePageSize = (size: number) => {
    pageSize.value = size
    currentPage.value = 1
  }

  const reset = () => {
    currentPage.value = 1
    total.value = 0
  }

  return {
    currentPage,
    pageSize,
    total,
    totalPages,
    offset,
    goToPage,
    nextPage,
    prevPage,
    changePageSize,
    reset
  }
}
```

```vue
<!-- Using the composable in a component -->
<script setup lang="ts">
import { usePagination } from '@/composables/usePagination'
import { useAccountsStore } from '@/stores/accounts'

const accountsStore = useAccountsStore()
const pagination = usePagination({ initialPageSize: 20 })

const loadAccounts = async () => {
  const result = await accountsStore.fetchAccounts(
    pagination.currentPage.value,
    pagination.pageSize.value
  )
  pagination.total.value = result.total
}

// Load accounts when page changes
watch(() => pagination.currentPage.value, loadAccounts)
</script>

<template>
  <div>
    <!-- Account list -->
    
    <el-pagination
      v-model:current-page="pagination.currentPage.value"
      v-model:page-size="pagination.pageSize.value"
      :total="pagination.total.value"
      @current-change="loadAccounts"
    />
  </div>
</template>
```

## Guidelines

1. **Naming**: Always prefix with `use` (e.g., `useAuth`, `usePagination`)
2. **Return object**: Return an object with reactive refs and methods
3. **Type safety**: Use TypeScript for all composables
4. **Options pattern**: Accept options object for configuration
5. **Cleanup**: Clean up side effects in `onUnmounted` if needed
6. **Composition**: Composables can use other composables
7. **Documentation**: Add JSDoc comments explaining usage

## Composable Template

```typescript
import { ref, computed, onUnmounted } from 'vue'

/**
 * useFeatureName - Brief description of what this composable does
 * 
 * @param options - Configuration options
 * @returns Object with reactive state and methods
 * 
 * @example
 * const { state, method } = useFeatureName({ option: 'value' })
 */
export interface UseFeatureNameOptions {
  /** Option description */
  option?: string
}

export function useFeatureName(options: UseFeatureNameOptions = {}) {
  // Reactive state
  const state = ref<string>(options.option ?? 'default')
  const loading = ref(false)
  
  // Computed properties
  const computedValue = computed(() => {
    return state.value.toUpperCase()
  })
  
  // Methods
  const method = async () => {
    loading.value = true
    try {
      // Logic here
    } finally {
      loading.value = false
    }
  }
  
  // Cleanup
  onUnmounted(() => {
    // Clean up side effects
  })
  
  // Return public API
  return {
    state,
    loading,
    computedValue,
    method
  }
}
```

## Best Practices

1. **Single responsibility**: Each composable should do one thing well
2. **Reactive by default**: Return refs and computed values
3. **Avoid side effects**: Make side effects explicit and controllable
4. **Testable**: Write unit tests for composables
5. **Reusable**: Design for reuse across multiple components
6. **Type-safe**: Use TypeScript interfaces for options and return types
7. **Document**: Provide clear documentation and examples

## Testing Composables

```typescript
import { describe, it, expect } from 'vitest'
import { usePagination } from './usePagination'

describe('usePagination', () => {
  it('should initialize with default values', () => {
    const { currentPage, pageSize } = usePagination()
    
    expect(currentPage.value).toBe(1)
    expect(pageSize.value).toBe(10)
  })
  
  it('should calculate total pages correctly', () => {
    const { total, totalPages } = usePagination()
    
    total.value = 100
    expect(totalPages.value).toBe(10)
  })
  
  it('should navigate to next page', () => {
    const { currentPage, nextPage } = usePagination()
    
    nextPage()
    expect(currentPage.value).toBe(2)
  })
})
```

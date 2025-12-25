# Pinia Stores

Global state management using Pinia for the CardDemo application.

## Purpose

Pinia stores manage application-wide state and provide:
- Centralized state management
- Reactive data across components
- API data caching
- Business logic encapsulation
- DevTools integration

## Store Structure

```
stores/
├── auth.ts           # Authentication state and user session
├── accounts.ts       # Account data and operations
├── transactions.ts   # Transaction data and filters
├── ui.ts            # UI state (sidebar, modals, notifications)
└── index.ts         # Store exports
```

## Usage Example

```typescript
// stores/auth.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import type { User, SigninRequest } from '@/types/models'

export const useAuthStore = defineStore('auth', () => {
  // State
  const user = ref<User | null>(null)
  const loading = ref(false)
  const error = ref<string | null>(null)

  // Getters
  const isAuthenticated = computed(() => user.value !== null)
  const isAdmin = computed(() => user.value?.userType === 'A')
  const userName = computed(() => 
    user.value ? `${user.value.firstName} ${user.value.lastName}` : ''
  )

  // Actions
  const login = async (credentials: SigninRequest) => {
    loading.value = true
    error.value = null
    
    try {
      const response = await authApi.signin(credentials)
      user.value = response.data.user
      return response.data
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Login failed'
      throw err
    } finally {
      loading.value = false
    }
  }

  const logout = async () => {
    try {
      await authApi.signout()
    } finally {
      user.value = null
    }
  }

  const fetchCurrentUser = async () => {
    try {
      const response = await authApi.me()
      user.value = response.data
    } catch (err) {
      user.value = null
      throw err
    }
  }

  const checkAuth = () => {
    return isAuthenticated.value
  }

  return {
    // State
    user,
    loading,
    error,
    
    // Getters
    isAuthenticated,
    isAdmin,
    userName,
    
    // Actions
    login,
    logout,
    fetchCurrentUser,
    checkAuth
  }
})
```

```vue
<!-- Using the store in a component -->
<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

const handleLogin = async () => {
  await authStore.login({
    userId: 'user123',
    password: 'password'
  })
}
</script>

<template>
  <div>
    <div v-if="authStore.isAuthenticated">
      Welcome, {{ authStore.userName }}!
    </div>
    
    <button 
      v-else 
      @click="handleLogin"
      :disabled="authStore.loading"
    >
      Login
    </button>
  </div>
</template>
```

## Store Patterns

### Setup Stores (Recommended)

Use the Composition API style for better TypeScript support:

```typescript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useMyStore = defineStore('myStore', () => {
  // State (refs)
  const count = ref(0)
  
  // Getters (computed)
  const doubleCount = computed(() => count.value * 2)
  
  // Actions (functions)
  const increment = () => {
    count.value++
  }
  
  return { count, doubleCount, increment }
})
```

### Options Stores

Alternative syntax using options API:

```typescript
import { defineStore } from 'pinia'

export const useMyStore = defineStore('myStore', {
  state: () => ({
    count: 0
  }),
  
  getters: {
    doubleCount: (state) => state.count * 2
  },
  
  actions: {
    increment() {
      this.count++
    }
  }
})
```

## Common Store Patterns

### Loading States

```typescript
const loading = ref(false)
const error = ref<string | null>(null)

const fetchData = async () => {
  loading.value = true
  error.value = null
  
  try {
    const data = await api.getData()
    // Update state
  } catch (err: any) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
```

### Pagination

```typescript
const items = ref<Item[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchItems = async () => {
  const response = await api.getItems(currentPage.value, pageSize.value)
  items.value = response.data
  total.value = response.total
}
```

### Filtering

```typescript
const filters = ref({
  search: '',
  status: '',
  dateRange: []
})

const filteredItems = computed(() => {
  return items.value.filter(item => {
    // Apply filters
    return true
  })
})

const updateFilters = (newFilters: Partial<typeof filters.value>) => {
  filters.value = { ...filters.value, ...newFilters }
}
```

### Caching

```typescript
const cache = ref<Map<string, Item>>(new Map())

const getItemById = async (id: string) => {
  // Check cache first
  if (cache.value.has(id)) {
    return cache.value.get(id)
  }
  
  // Fetch from API
  const item = await api.getItem(id)
  cache.value.set(id, item)
  return item
}

const invalidateCache = (id?: string) => {
  if (id) {
    cache.value.delete(id)
  } else {
    cache.value.clear()
  }
}
```

## Guidelines

1. **One store per domain**: Create separate stores for different features
2. **Setup stores**: Use setup syntax for better TypeScript support
3. **Async actions**: Handle loading and error states in async actions
4. **Computed getters**: Use computed for derived state
5. **Immutability**: Don't mutate state directly outside actions
6. **Error handling**: Always handle errors in actions
7. **Type safety**: Use TypeScript for all stores

## Store Organization

```typescript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useFeatureStore = defineStore('feature', () => {
  // ============================================
  // STATE
  // ============================================
  const items = ref<Item[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)
  
  // ============================================
  // GETTERS
  // ============================================
  const itemCount = computed(() => items.value.length)
  const hasItems = computed(() => items.value.length > 0)
  
  // ============================================
  // ACTIONS - CRUD Operations
  // ============================================
  const fetchItems = async () => {
    // Implementation
  }
  
  const createItem = async (data: CreateItemDto) => {
    // Implementation
  }
  
  const updateItem = async (id: string, data: UpdateItemDto) => {
    // Implementation
  }
  
  const deleteItem = async (id: string) => {
    // Implementation
  }
  
  // ============================================
  // ACTIONS - Utility
  // ============================================
  const reset = () => {
    items.value = []
    error.value = null
  }
  
  // ============================================
  // RETURN PUBLIC API
  // ============================================
  return {
    // State
    items,
    loading,
    error,
    
    // Getters
    itemCount,
    hasItems,
    
    // Actions
    fetchItems,
    createItem,
    updateItem,
    deleteItem,
    reset
  }
})
```

## Testing Stores

```typescript
import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from './auth'

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })
  
  it('should initialize with null user', () => {
    const store = useAuthStore()
    expect(store.user).toBeNull()
    expect(store.isAuthenticated).toBe(false)
  })
  
  it('should set user on successful login', async () => {
    const store = useAuthStore()
    
    await store.login({
      userId: 'test',
      password: 'password'
    })
    
    expect(store.user).not.toBeNull()
    expect(store.isAuthenticated).toBe(true)
  })
})
```

## Best Practices

1. **Keep stores focused**: Each store should manage a specific domain
2. **Use actions for mutations**: Don't modify state directly in components
3. **Handle errors**: Always catch and handle errors in actions
4. **Loading states**: Track loading state for async operations
5. **Cache wisely**: Implement caching for frequently accessed data
6. **Reset state**: Provide reset methods for cleanup
7. **Type everything**: Use TypeScript for type safety
8. **Test stores**: Write unit tests for store logic

# Views

Page-level components that correspond to routes in the application.

## Purpose

Views are top-level components that:
- Correspond to application routes
- Compose multiple components together
- Handle page-level logic and state
- Implement page layouts
- Manage data fetching for the page

## Structure

```
views/
├── HomeView.vue              # Dashboard/home page
├── LoginView.vue             # Login page
├── AccountListView.vue       # Account list page
├── AccountDetailView.vue     # Account detail page
├── AccountCreateView.vue     # Create account page
├── TransactionListView.vue   # Transaction list page
├── TransactionDetailView.vue # Transaction detail page
├── ProfileView.vue           # User profile page
├── SettingsView.vue          # Settings page
└── NotFoundView.vue          # 404 error page
```

## Naming Convention

All view components should:
- End with `View.vue` suffix
- Use PascalCase naming
- Be descriptive of the page content

Examples:
- ✅ `AccountListView.vue`
- ✅ `TransactionDetailView.vue`
- ❌ `Accounts.vue`
- ❌ `account-list.vue`

## Usage Example

```vue
<!-- views/AccountListView.vue -->
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { useAccountsStore } from '@/stores/accounts'
import { usePagination } from '@/composables/usePagination'

import AccountList from '@/components/business/AccountList.vue'
import BaseButton from '@/components/base/BaseButton.vue'

// Stores
const accountsStore = useAccountsStore()
const router = useRouter()

// Composables
const pagination = usePagination({ initialPageSize: 20 })

// State
const loading = ref(false)
const searchQuery = ref('')

// Computed
const filteredAccounts = computed(() => {
  if (!searchQuery.value) {
    return accountsStore.accounts
  }
  
  return accountsStore.accounts.filter(account =>
    account.acctId.includes(searchQuery.value)
  )
})

// Methods
const loadAccounts = async () => {
  loading.value = true
  try {
    await accountsStore.fetchAccounts(
      pagination.currentPage.value,
      pagination.pageSize.value
    )
    pagination.total.value = accountsStore.total
  } catch (error) {
    ElMessage.error('Failed to load accounts')
  } finally {
    loading.value = false
  }
}

const handleCreateAccount = () => {
  router.push('/accounts/create')
}

const handleViewAccount = (accountId: string) => {
  router.push(`/accounts/${accountId}`)
}

// Lifecycle
onMounted(() => {
  loadAccounts()
})
</script>

<template>
  <div class="account-list-view">
    <!-- Page Header -->
    <div class="page-header">
      <h1>Accounts</h1>
      <BaseButton type="primary" @click="handleCreateAccount">
        Create Account
      </BaseButton>
    </div>
    
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="Search accounts..."
        clearable
      />
    </div>
    
    <!-- Account List -->
    <AccountList
      :accounts="filteredAccounts"
      :loading="loading"
      @view="handleViewAccount"
    />
    
    <!-- Pagination -->
    <el-pagination
      v-model:current-page="pagination.currentPage.value"
      v-model:page-size="pagination.pageSize.value"
      :total="pagination.total.value"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @current-change="loadAccounts"
      @size-change="loadAccounts"
    />
  </div>
</template>

<style scoped>
.account-list-view {
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.search-bar {
  margin-bottom: 16px;
}
</style>
```

## View Structure

A typical view component should follow this structure:

```vue
<script setup lang="ts">
// 1. Imports
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

// 2. Stores
import { useAuthStore } from '@/stores/auth'

// 3. Composables
import { usePagination } from '@/composables/usePagination'

// 4. Components
import BusinessComponent from '@/components/business/BusinessComponent.vue'
import BaseButton from '@/components/base/BaseButton.vue'

// 5. Types
import type { DataType } from '@/types/models'

// 6. Router
const router = useRouter()
const route = useRoute()

// 7. Stores
const authStore = useAuthStore()

// 8. State
const loading = ref(false)
const data = ref<DataType[]>([])

// 9. Computed
const hasData = computed(() => data.value.length > 0)

// 10. Methods
const loadData = async () => {
  loading.value = true
  try {
    // Load data
  } catch (error) {
    ElMessage.error('Failed to load data')
  } finally {
    loading.value = false
  }
}

// 11. Watchers
watch(() => route.params.id, loadData)

// 12. Lifecycle
onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="view-name">
    <!-- Page content -->
  </div>
</template>

<style scoped>
/* View-specific styles */
</style>
```

## Common View Patterns

### List View Pattern

```vue
<script setup lang="ts">
// Pagination, filtering, sorting
const pagination = usePagination()
const filters = ref({})
const sortBy = ref('createdAt')
const sortOrder = ref<'asc' | 'desc'>('desc')

const loadItems = async () => {
  await store.fetchItems({
    page: pagination.currentPage.value,
    pageSize: pagination.pageSize.value,
    filters: filters.value,
    sortBy: sortBy.value,
    sortOrder: sortOrder.value
  })
}
</script>

<template>
  <div>
    <!-- Filters -->
    <!-- Table/List -->
    <!-- Pagination -->
  </div>
</template>
```

### Detail View Pattern

```vue
<script setup lang="ts">
const route = useRoute()
const itemId = computed(() => route.params.id as string)

const loadItem = async () => {
  await store.fetchItemById(itemId.value)
}

onMounted(() => {
  loadItem()
})

watch(() => route.params.id, loadItem)
</script>

<template>
  <div>
    <!-- Item details -->
    <!-- Related data -->
    <!-- Actions -->
  </div>
</template>
```

### Form View Pattern

```vue
<script setup lang="ts">
const router = useRouter()
const route = useRoute()
const mode = computed(() => route.params.id ? 'edit' : 'create')

const formData = ref({})
const loading = ref(false)

const handleSubmit = async () => {
  loading.value = true
  try {
    if (mode.value === 'create') {
      await store.createItem(formData.value)
    } else {
      await store.updateItem(route.params.id, formData.value)
    }
    ElMessage.success('Saved successfully')
    router.push('/items')
  } catch (error) {
    ElMessage.error('Failed to save')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <ItemForm
      v-model="formData"
      :mode="mode"
      :loading="loading"
      @submit="handleSubmit"
      @cancel="router.back()"
    />
  </div>
</template>
```

## Guidelines

1. **Page-level logic**: Views should contain page-level logic and orchestration
2. **Compose components**: Build views by composing business and base components
3. **Use stores**: Connect to Pinia stores for data management
4. **Route params**: Access route parameters using `useRoute()`
5. **Navigation**: Use `useRouter()` for programmatic navigation
6. **Loading states**: Show loading indicators during data fetching
7. **Error handling**: Handle and display errors appropriately
8. **SEO**: Set page title and meta tags using route meta
9. **Responsive**: Ensure views work on all screen sizes
10. **Accessibility**: Ensure proper heading hierarchy and ARIA labels

## Page Layout

```vue
<template>
  <div class="view-container">
    <!-- Breadcrumbs -->
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Current Page</el-breadcrumb-item>
    </el-breadcrumb>
    
    <!-- Page Header -->
    <div class="page-header">
      <h1>Page Title</h1>
      <div class="actions">
        <!-- Action buttons -->
      </div>
    </div>
    
    <!-- Page Content -->
    <div class="page-content">
      <!-- Main content -->
    </div>
    
    <!-- Page Footer (if needed) -->
    <div class="page-footer">
      <!-- Footer content -->
    </div>
  </div>
</template>

<style scoped>
.view-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-content {
  background: white;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>
```

## Best Practices

1. **Keep views thin**: Move complex logic to stores or composables
2. **Single responsibility**: Each view should represent one page/route
3. **Lazy loading**: Use route-level code splitting for better performance
4. **Error boundaries**: Handle errors gracefully with user-friendly messages
5. **Loading states**: Always show loading indicators for async operations
6. **Empty states**: Show appropriate empty states when no data
7. **Responsive design**: Test views on different screen sizes
8. **Accessibility**: Ensure keyboard navigation and screen reader support
9. **Performance**: Optimize data fetching and rendering
10. **Testing**: Write integration tests for critical user flows

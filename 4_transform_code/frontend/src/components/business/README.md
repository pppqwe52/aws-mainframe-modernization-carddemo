# Business Components

Business-specific components that implement domain logic for the CardDemo application.

## Purpose

Business components are feature-specific and contain domain logic. They:
- Implement specific business features
- Use base components for UI elements
- Connect to stores and API services
- Handle complex user interactions
- Contain business validation rules

## Component Categories

### Account Management
- `AccountCard.vue` - Display account summary information
- `AccountForm.vue` - Create/edit account form
- `AccountList.vue` - List of accounts with actions
- `AccountDetails.vue` - Detailed account view

### Transaction Management
- `TransactionTable.vue` - Transaction list with filters
- `TransactionForm.vue` - Create transaction form
- `TransactionFilters.vue` - Transaction filter controls
- `TransactionDetails.vue` - Transaction detail view

### User Management
- `UserProfile.vue` - User profile display and edit
- `UserMenu.vue` - User dropdown menu
- `UserSettings.vue` - User settings form

### Cards
- `CardList.vue` - List of credit cards
- `CardDetails.vue` - Card information display

## Usage Example

```vue
<script setup lang="ts">
import { ref } from 'vue'
import AccountForm from '@/components/business/AccountForm.vue'
import { useAccountsStore } from '@/stores/accounts'
import type { Account } from '@/types/models'

const accountsStore = useAccountsStore()
const showForm = ref(false)

const handleSubmit = async (account: Account) => {
  await accountsStore.createAccount(account)
  showForm.value = false
}
</script>

<template>
  <div>
    <AccountForm 
      v-if="showForm"
      mode="create"
      @submit="handleSubmit"
      @cancel="showForm = false"
    />
  </div>
</template>
```

## Guidelines

1. **Domain-specific**: Components should be tied to specific business features
2. **Use stores**: Connect to Pinia stores for state management
3. **Compose base components**: Build on top of base components
4. **Handle errors**: Display user-friendly error messages
5. **Validation**: Implement business validation rules
6. **Loading states**: Show loading indicators during async operations
7. **Accessibility**: Ensure forms and interactions are accessible

## Component Structure

```vue
<script setup lang="ts">
// 1. Imports
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

// 2. Stores
import { useAccountsStore } from '@/stores/accounts'

// 3. Types
import type { Account } from '@/types/models'

// 4. Components
import BaseButton from '@/components/base/BaseButton.vue'
import BaseCard from '@/components/base/BaseCard.vue'

// 5. Props and Emits
interface Props {
  accountId?: string
}

interface Emits {
  (e: 'submit', account: Account): void
  (e: 'cancel'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

// 6. Composables and Stores
const router = useRouter()
const accountsStore = useAccountsStore()

// 7. Reactive State
const loading = ref(false)
const formData = ref<Partial<Account>>({})

// 8. Computed Properties
const isValid = computed(() => {
  // Validation logic
  return true
})

// 9. Methods
const handleSubmit = async () => {
  loading.value = true
  try {
    // Business logic
    emit('submit', formData.value as Account)
  } catch (error) {
    ElMessage.error('Failed to submit')
  } finally {
    loading.value = false
  }
}

// 10. Lifecycle Hooks
onMounted(() => {
  // Initialization
})
</script>

<template>
  <BaseCard title="Account Form">
    <!-- Component template -->
    <BaseButton 
      :loading="loading"
      :disabled="!isValid"
      @click="handleSubmit"
    >
      Submit
    </BaseButton>
  </BaseCard>
</template>

<style scoped>
/* Component-specific styles */
</style>
```

## Best Practices

1. **Single responsibility**: Each component should handle one business feature
2. **Error handling**: Always handle API errors gracefully
3. **Loading states**: Show loading indicators for async operations
4. **Validation**: Validate data before submission
5. **User feedback**: Provide clear feedback for user actions
6. **Responsive**: Ensure components work on all screen sizes
7. **Testing**: Write unit tests for business logic

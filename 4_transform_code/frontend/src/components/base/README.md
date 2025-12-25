# Base Components

Reusable, generic UI components that are not tied to specific business logic.

## Purpose

Base components serve as the foundation of the design system. They:
- Wrap Element Plus components with custom styling
- Provide consistent UI patterns across the application
- Encapsulate common component logic
- Are domain-agnostic and highly reusable

## Component Categories

### Form Controls
- `BaseButton.vue` - Styled button with variants
- `BaseInput.vue` - Text input with validation display
- `BaseSelect.vue` - Dropdown select component
- `BaseCheckbox.vue` - Checkbox with label
- `BaseRadio.vue` - Radio button with label
- `BaseDatePicker.vue` - Date picker component

### Layout
- `BaseCard.vue` - Card container with header/footer
- `BaseModal.vue` - Modal dialog wrapper
- `BaseDrawer.vue` - Side drawer component
- `BaseContainer.vue` - Content container with padding

### Data Display
- `BaseTable.vue` - Table with sorting and pagination
- `BaseBadge.vue` - Status badge component
- `BaseTag.vue` - Tag component
- `BaseAvatar.vue` - User avatar component

### Feedback
- `BaseAlert.vue` - Alert message component
- `BaseLoading.vue` - Loading spinner
- `BaseEmpty.vue` - Empty state component

## Usage Example

```vue
<script setup lang="ts">
import BaseButton from '@/components/base/BaseButton.vue'
import BaseCard from '@/components/base/BaseCard.vue'

const handleClick = () => {
  console.log('Button clicked')
}
</script>

<template>
  <BaseCard title="Account Details">
    <p>Account information goes here</p>
    
    <template #footer>
      <BaseButton type="primary" @click="handleClick">
        Save Changes
      </BaseButton>
    </template>
  </BaseCard>
</template>
```

## Guidelines

1. **Keep them generic**: Base components should not contain business logic
2. **Use Element Plus**: Wrap Element Plus components for consistency
3. **Props over slots**: Prefer props for simple customization, slots for complex content
4. **Type everything**: Define prop types and emits with TypeScript
5. **Document props**: Add JSDoc comments for all props
6. **Accessibility**: Ensure all components are keyboard and screen reader accessible
7. **Naming**: Always prefix with `Base`

## Component Template

```vue
<script setup lang="ts">
/**
 * BaseComponentName - Brief description
 * 
 * @example
 * <BaseComponentName prop="value" />
 */

interface Props {
  /** Prop description */
  propName?: string
}

interface Emits {
  (e: 'eventName', value: string): void
}

const props = withDefaults(defineProps<Props>(), {
  propName: 'default'
})

const emit = defineEmits<Emits>()
</script>

<template>
  <div class="base-component-name">
    <!-- Component content -->
  </div>
</template>

<style scoped>
.base-component-name {
  /* Component styles */
}
</style>
```

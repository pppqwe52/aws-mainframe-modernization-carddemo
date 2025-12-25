# Design System Quick Reference

## Color Classes

### Background Colors
```html
bg-primary-500    bg-success-500    bg-warning-500
bg-danger-500     bg-info-500       bg-gray-500
```

### Text Colors
```html
text-primary-600  text-success-600  text-warning-600
text-danger-600   text-info-600     text-gray-600
```

### Border Colors
```html
border-primary-500  border-success-500  border-warning-500
border-danger-500   border-info-500     border-gray-300
```

## Spacing

### Padding
```html
p-1  p-2  p-3  p-4  p-5  p-6  p-8  p-10  p-12
px-4 py-2  pt-4  pb-4  pl-4  pr-4
```

### Margin
```html
m-1  m-2  m-3  m-4  m-5  m-6  m-8  m-10  m-12
mx-4 my-2  mt-4  mb-4  ml-4  mr-4
```

### Gap (for flex/grid)
```html
gap-1  gap-2  gap-3  gap-4  gap-6  gap-8
```

## Typography

### Font Size
```html
text-xs   (12px)
text-sm   (14px)
text-base (16px)
text-lg   (18px)
text-xl   (20px)
text-2xl  (24px)
text-3xl  (30px)
text-4xl  (36px)
```

### Font Weight
```html
font-light     (300)
font-normal    (400)
font-medium    (500)
font-semibold  (600)
font-bold      (700)
```

## Layout

### Display
```html
block  inline-block  inline  flex  inline-flex  grid  hidden
```

### Flexbox
```html
flex flex-row flex-col
justify-start justify-center justify-end justify-between
items-start items-center items-end items-stretch
```

### Grid
```html
grid grid-cols-1 grid-cols-2 grid-cols-3 grid-cols-4
gap-4
```

## Component Classes

### Cards
```html
<div class="card">
  <div class="card-header">
    <h3 class="card-title">Title</h3>
  </div>
  <div class="card-body">Content</div>
</div>
```

### Buttons
```html
<button class="btn btn-primary">Primary</button>
<button class="btn btn-secondary">Secondary</button>
<button class="btn btn-success">Success</button>
<button class="btn btn-danger">Danger</button>
<button class="btn btn-outline">Outline</button>
```

### Badges
```html
<span class="badge badge-primary">Primary</span>
<span class="badge badge-success">Success</span>
<span class="badge badge-warning">Warning</span>
<span class="badge badge-danger">Danger</span>
<span class="badge badge-info">Info</span>
<span class="badge badge-gray">Gray</span>
```

### Alerts
```html
<div class="alert alert-success">Success message</div>
<div class="alert alert-warning">Warning message</div>
<div class="alert alert-danger">Error message</div>
<div class="alert alert-info">Info message</div>
```

### Forms
```html
<div class="form-group">
  <label class="form-label">Label</label>
  <input class="form-input" type="text" />
  <p class="form-help">Help text</p>
  <p class="form-error">Error message</p>
</div>
```

### Status Indicators
```html
<span class="status-dot status-active"></span> Active
<span class="status-dot status-inactive"></span> Inactive
<span class="status-dot status-pending"></span> Pending
<span class="status-dot status-error"></span> Error
```

## Element Plus Components

### Buttons
```html
<el-button type="primary">Primary</el-button>
<el-button type="success">Success</el-button>
<el-button type="warning">Warning</el-button>
<el-button type="danger">Danger</el-button>
<el-button type="info">Info</el-button>
<el-button plain>Plain</el-button>
<el-button round>Round</el-button>
```

### Form
```html
<el-form :model="form" label-width="120px">
  <el-form-item label="Field">
    <el-input v-model="form.field" />
  </el-form-item>
</el-form>
```

### Table
```html
<el-table :data="tableData">
  <el-table-column prop="name" label="Name" />
  <el-table-column prop="value" label="Value" />
</el-table>
```

### Card
```html
<el-card>
  <template #header>Header</template>
  Content
</el-card>
```

### Dialog
```html
<el-dialog v-model="visible" title="Title">
  Content
</el-dialog>
```

### Message
```typescript
import { ElMessage } from 'element-plus';

ElMessage.success('Success message');
ElMessage.warning('Warning message');
ElMessage.error('Error message');
ElMessage.info('Info message');
```

## Responsive Breakpoints

```html
<!-- Mobile first approach -->
<div class="w-full md:w-1/2 lg:w-1/3">
  Responsive width
</div>

<!-- Hide on mobile, show on desktop -->
<div class="hidden md:block">
  Desktop only
</div>

<!-- Show on mobile, hide on desktop -->
<div class="block md:hidden">
  Mobile only
</div>
```

### Breakpoint Values
- `sm`: 640px
- `md`: 768px
- `lg`: 1024px
- `xl`: 1280px
- `2xl`: 1536px

## Common Patterns

### Container
```html
<div class="container-custom">
  <!-- Max-width container with padding -->
</div>
```

### Page Header
```html
<div class="page-header">
  <h1 class="page-title">Page Title</h1>
  <p class="page-subtitle">Subtitle</p>
</div>
```

### Loading Spinner
```html
<span class="spinner"></span>
```

### Centered Content
```html
<div class="flex items-center justify-center min-h-screen">
  Centered content
</div>
```

### Card Grid
```html
<div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
  <div class="card">Card 1</div>
  <div class="card">Card 2</div>
  <div class="card">Card 3</div>
</div>
```

### Form Layout
```html
<div class="max-w-md mx-auto">
  <form class="space-y-4">
    <div class="form-group">...</div>
    <div class="form-group">...</div>
  </form>
</div>
```

## Animations

```html
<div class="animate-fade-in">Fade in</div>
<div class="animate-slide-in">Slide in</div>
<div class="animate-slide-up">Slide up</div>
<div class="animate-pulse-slow">Pulse</div>
```

## Utilities

### Shadows
```html
shadow-sm  shadow  shadow-md  shadow-lg  shadow-xl  shadow-2xl
```

### Rounded Corners
```html
rounded-none  rounded-sm  rounded  rounded-md  rounded-lg  rounded-xl  rounded-full
```

### Transitions
```html
transition  transition-all  transition-colors  transition-smooth
duration-150  duration-200  duration-300
```

### Hover Effects
```html
hover:bg-primary-700  hover:text-white  hover:shadow-lg
```

## Design Tokens in JavaScript

```typescript
import { colors, spacing, typography } from '@/styles/design-tokens';

// Use in component
const style = {
  color: colors.primary[600],
  padding: spacing[4],
  fontSize: typography.fontSize.base[0],
};
```

## Tips

1. **Mobile First**: Start with mobile styles, add breakpoints for larger screens
2. **Consistent Spacing**: Use the spacing scale (4, 8, 12, 16, 24, 32, etc.)
3. **Semantic Colors**: Use color names that match their purpose
4. **Component Classes**: Prefer component classes over utility classes for complex components
5. **Accessibility**: Always include focus states and proper contrast

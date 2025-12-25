# Design System Documentation

This directory contains the design system configuration for the CardDemo frontend application.

## Files Overview

### `design-tokens.ts`
Centralized design tokens that define the visual language of the application:
- **Colors**: Primary, success, warning, danger, info, and gray palettes
- **Spacing**: Consistent spacing scale from 0 to 32rem
- **Typography**: Font families, sizes, and weights
- **Border Radius**: Rounded corner values
- **Shadows**: Box shadow definitions
- **Transitions**: Animation timing and easing functions
- **Z-index**: Layering scale for overlays and modals
- **Breakpoints**: Responsive design breakpoints

### `element-plus-theme.scss`
Element Plus component theme customization:
- Overrides Element Plus CSS variables to match design tokens
- Custom component styling for buttons, cards, tables, forms, etc.
- Ensures consistent look and feel across all Element Plus components

### `main.css` (in assets/)
Global styles and utility classes:
- Base styles for HTML elements
- Reusable component classes (cards, buttons, badges, alerts)
- Utility classes for common patterns
- Animation definitions
- Responsive utilities

## Usage

### Using Design Tokens in Components

```typescript
import { colors, spacing, typography } from '@/styles/design-tokens';

// In your component
const buttonStyle = {
  backgroundColor: colors.primary[600],
  padding: spacing[4],
  fontSize: typography.fontSize.base[0],
};
```

### Using Tailwind Classes

```vue
<template>
  <div class="card">
    <div class="card-header">
      <h2 class="card-title">Account Details</h2>
    </div>
    <div class="card-body">
      <p class="text-gray-600">Account information goes here</p>
    </div>
  </div>
</template>
```

### Using Element Plus with Custom Theme

Element Plus components automatically use the custom theme:

```vue
<template>
  <el-button type="primary">Primary Button</el-button>
  <el-card>
    <template #header>Card Header</template>
    Card content
  </el-card>
</template>
```

## Color Palette

### Primary (Blue)
Used for primary actions, links, and brand elements.
- `primary-500`: Main brand color (#0ea5e9)
- `primary-600`: Hover state (#0284c7)
- `primary-700`: Active state (#0369a1)

### Success (Green)
Used for success messages and positive actions.
- `success-500`: Main success color (#22c55e)

### Warning (Amber)
Used for warning messages and caution states.
- `warning-500`: Main warning color (#f59e0b)

### Danger (Red)
Used for error messages and destructive actions.
- `danger-500`: Main danger color (#ef4444)

### Info (Cyan)
Used for informational messages.
- `info-500`: Main info color (#06b6d4)

### Gray (Neutral)
Used for text, borders, and backgrounds.
- `gray-50` to `gray-950`: Full grayscale palette

## Typography

### Font Families
- **Sans**: System font stack for body text
- **Mono**: Monospace font for code

### Font Sizes
- `xs`: 12px - Small labels
- `sm`: 14px - Secondary text
- `base`: 16px - Body text
- `lg`: 18px - Emphasized text
- `xl`: 20px - Small headings
- `2xl`: 24px - Medium headings
- `3xl`: 30px - Large headings
- `4xl`: 36px - Extra large headings

### Font Weights
- `light`: 300
- `normal`: 400
- `medium`: 500
- `semibold`: 600
- `bold`: 700

## Spacing Scale

Consistent spacing using rem units:
- `1`: 0.25rem (4px)
- `2`: 0.5rem (8px)
- `3`: 0.75rem (12px)
- `4`: 1rem (16px)
- `5`: 1.25rem (20px)
- `6`: 1.5rem (24px)
- `8`: 2rem (32px)
- `10`: 2.5rem (40px)
- `12`: 3rem (48px)
- `16`: 4rem (64px)

## Responsive Breakpoints

- `sm`: 640px - Small devices
- `md`: 768px - Medium devices (tablets)
- `lg`: 1024px - Large devices (desktops)
- `xl`: 1280px - Extra large devices
- `2xl`: 1536px - Ultra wide screens

## Component Classes

### Cards
```html
<div class="card">
  <div class="card-header">
    <h3 class="card-title">Title</h3>
  </div>
  <div class="card-body">
    Content
  </div>
</div>
```

### Buttons
```html
<button class="btn btn-primary">Primary</button>
<button class="btn btn-secondary">Secondary</button>
<button class="btn btn-outline">Outline</button>
```

### Badges
```html
<span class="badge badge-primary">Primary</span>
<span class="badge badge-success">Success</span>
<span class="badge badge-warning">Warning</span>
```

### Alerts
```html
<div class="alert alert-success">Success message</div>
<div class="alert alert-warning">Warning message</div>
<div class="alert alert-danger">Error message</div>
```

## Best Practices

1. **Use Design Tokens**: Always reference design tokens instead of hardcoding values
2. **Consistent Spacing**: Use the spacing scale for margins and padding
3. **Color Semantics**: Use colors according to their semantic meaning
4. **Responsive Design**: Use breakpoints for responsive layouts
5. **Accessibility**: Ensure sufficient color contrast and focus states
6. **Component Reuse**: Use predefined component classes when possible

## Customization

To customize the theme:

1. Update `design-tokens.ts` with new values
2. Update `element-plus-theme.scss` CSS variables
3. Update `tailwind.config.js` to match
4. Test across all components to ensure consistency

## Resources

- [Tailwind CSS Documentation](https://tailwindcss.com/docs)
- [Element Plus Documentation](https://element-plus.org/)
- [Vue 3 Style Guide](https://vuejs.org/style-guide/)

# CardDemo Design System Configuration

This document provides an overview of the design system configuration for the CardDemo frontend application.

## Overview

The CardDemo design system integrates Tailwind CSS and Element Plus to provide a consistent, modern, and accessible user interface. The system is built on a foundation of design tokens that ensure visual consistency across all components.

## Architecture

```
Design System
├── Design Tokens (design-tokens.ts)
│   └── Colors, Spacing, Typography, etc.
├── Tailwind CSS (tailwind.config.js)
│   └── Utility classes and custom configuration
├── Element Plus Theme (element-plus-theme.scss)
│   └── Component customization
└── Global Styles (main.css)
    └── Base styles and custom components
```

## Key Features

### 1. Design Tokens
Centralized design values in `src/styles/design-tokens.ts`:
- **Colors**: 5 semantic color palettes (primary, success, warning, danger, info) + neutral grays
- **Spacing**: Consistent scale from 4px to 128px
- **Typography**: Font families, sizes, and weights
- **Border Radius**: Rounded corner values
- **Shadows**: Box shadow definitions
- **Transitions**: Animation timing functions
- **Z-index**: Layering scale
- **Breakpoints**: Responsive design breakpoints

### 2. Tailwind CSS Configuration
Enhanced Tailwind configuration in `tailwind.config.js`:
- Extended color palette matching design tokens
- Custom spacing values
- Additional border radius options
- Custom animations (fade-in, slide-in)
- Responsive breakpoints

### 3. Element Plus Theme
Custom theme in `src/styles/element-plus-theme.scss`:
- CSS variable overrides for all Element Plus components
- Consistent color scheme across components
- Enhanced hover and focus states
- Improved transitions and animations

### 4. Global Styles
Comprehensive global styles in `src/assets/main.css`:
- Base HTML element styling
- Reusable component classes (cards, buttons, badges, alerts)
- Utility classes for common patterns
- Animation definitions
- Accessibility enhancements

## Color System

### Primary (Blue) - Financial Trust
- **Use**: Primary actions, links, brand elements
- **Main**: `#0ea5e9` (primary-500)
- **Hover**: `#0284c7` (primary-600)
- **Active**: `#0369a1` (primary-700)

### Success (Green) - Positive Actions
- **Use**: Success messages, confirmations
- **Main**: `#22c55e` (success-500)

### Warning (Amber) - Caution
- **Use**: Warning messages, important notices
- **Main**: `#f59e0b` (warning-500)

### Danger (Red) - Errors & Destructive Actions
- **Use**: Error messages, delete actions
- **Main**: `#ef4444` (danger-500)

### Info (Cyan) - Information
- **Use**: Informational messages, tips
- **Main**: `#06b6d4` (info-500)

### Gray (Neutral) - Text & Backgrounds
- **Use**: Text, borders, backgrounds
- **Range**: gray-50 to gray-950

## Typography Scale

| Size | Pixels | Usage |
|------|--------|-------|
| xs   | 12px   | Small labels, captions |
| sm   | 14px   | Secondary text |
| base | 16px   | Body text (default) |
| lg   | 18px   | Emphasized text |
| xl   | 20px   | Small headings |
| 2xl  | 24px   | Medium headings |
| 3xl  | 30px   | Large headings |
| 4xl  | 36px   | Page titles |

## Spacing Scale

Based on 4px increments:
- `1` = 4px
- `2` = 8px
- `3` = 12px
- `4` = 16px (base unit)
- `5` = 20px
- `6` = 24px
- `8` = 32px
- `10` = 40px
- `12` = 48px
- `16` = 64px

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
```

### Alerts
```html
<div class="alert alert-success">Success message</div>
<div class="alert alert-danger">Error message</div>
```

## Responsive Breakpoints

| Breakpoint | Width | Device |
|------------|-------|--------|
| sm         | 640px | Small devices |
| md         | 768px | Tablets |
| lg         | 1024px | Desktops |
| xl         | 1280px | Large desktops |
| 2xl        | 1536px | Ultra-wide screens |

## Usage Examples

### Using Tailwind Utilities
```vue
<template>
  <div class="container-custom py-8">
    <h1 class="text-3xl font-bold text-gray-900 mb-4">
      Account Dashboard
    </h1>
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <div class="card">
        <p class="text-gray-600">Card content</p>
      </div>
    </div>
  </div>
</template>
```

### Using Element Plus Components
```vue
<template>
  <el-form :model="form" label-width="120px">
    <el-form-item label="Username">
      <el-input v-model="form.username" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary">Submit</el-button>
    </el-form-item>
  </el-form>
</template>
```

### Using Design Tokens in JavaScript
```typescript
import { colors, spacing } from '@/styles/design-tokens';

const buttonStyle = {
  backgroundColor: colors.primary[600],
  padding: spacing[4],
};
```

## Accessibility

The design system includes accessibility features:
- **Focus States**: Visible focus indicators on all interactive elements
- **Color Contrast**: WCAG AA compliant color combinations
- **Keyboard Navigation**: Full keyboard support for all components
- **Screen Reader Support**: Semantic HTML and ARIA labels

## Best Practices

1. **Use Design Tokens**: Always reference design tokens instead of hardcoding values
2. **Consistent Spacing**: Use the spacing scale for all margins and padding
3. **Semantic Colors**: Use colors according to their semantic meaning
4. **Responsive First**: Design for mobile first, then enhance for larger screens
5. **Component Reuse**: Use predefined component classes when possible
6. **Accessibility**: Ensure all interactive elements are keyboard accessible

## File Structure

```
src/
├── assets/
│   └── main.css                    # Global styles
├── styles/
│   ├── design-tokens.ts            # Design token definitions
│   ├── element-plus-theme.scss     # Element Plus customization
│   └── README.md                   # Design system documentation
└── components/
    └── examples/
        └── DesignSystemExample.vue # Design system showcase
```

## Development Workflow

1. **Define Tokens**: Add new design tokens to `design-tokens.ts`
2. **Update Tailwind**: Extend Tailwind config if needed
3. **Customize Element Plus**: Override CSS variables in theme file
4. **Create Components**: Use tokens and utility classes
5. **Test Responsiveness**: Verify across all breakpoints
6. **Check Accessibility**: Ensure WCAG compliance

## Resources

- [Tailwind CSS Documentation](https://tailwindcss.com/docs)
- [Element Plus Documentation](https://element-plus.org/)
- [Vue 3 Style Guide](https://vuejs.org/style-guide/)
- [WCAG Guidelines](https://www.w3.org/WAI/WCAG21/quickref/)

## Maintenance

To maintain consistency:
1. Review design token usage regularly
2. Update documentation when adding new patterns
3. Conduct accessibility audits
4. Keep dependencies up to date
5. Gather user feedback on UI/UX

## Support

For questions or issues with the design system:
1. Check the documentation in `src/styles/README.md`
2. Review the example component in `components/examples/DesignSystemExample.vue`
3. Consult the team's design guidelines
4. Reach out to the frontend team lead

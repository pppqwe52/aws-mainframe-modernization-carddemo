# CardDemo Component Library Documentation

## Overview

This document provides comprehensive documentation for all reusable components in the CardDemo modernization project. The component library is built on Material-UI v5 and integrated with the CardDemo design system.

**Requirements**: 6.8

**Last Updated**: 2025-12-15

---

## Table of Contents

1. [Design System Integration](#design-system-integration)
2. [Component Categories](#component-categories)
3. [UI Components](#ui-components)
   - [Button](#button)
   - [TextField](#textfield)
   - [Alert](#alert)
4. [Form Components](#form-components)
   - [SigninForm](#signinform)
5. [Layout Components](#layout-components)
   - [AppLayout](#applayout)
6. [Page Components](#page-components)
   - [SignonPage](#signonpage)
   - [DashboardPage](#dashboardpage)
7. [Utility Components](#utility-components)
   - [ErrorBoundary](#errorboundary)
   - [ToastProvider](#toastprovider)
8. [Accessibility Guidelines](#accessibility-guidelines)
9. [Testing Components](#testing-components)
10. [Storybook Usage](#storybook-usage)

---

## Design System Integration

All components in this library are integrated with the CardDemo design system, which is based on Figma design tokens. The design system ensures visual consistency across the application.

### Design Tokens

Design tokens are defined in `src/theme/designTokens.ts` and include:

- **Colors**: Primary, secondary, semantic colors (success, error, warning, info)
- **Typography**: Font families, sizes, weights, line heights
- **Spacing**: 8px base unit system
- **Shadows**: Elevation levels
- **Border Radius**: Consistent corner rounding
- **Breakpoints**: Responsive design breakpoints

### Material-UI Theme

The Material-UI theme (`src/theme/muiTheme.ts`) applies design tokens to all MUI components, ensuring consistency without manual styling.

---

## Component Categories

Components are organized into the following categories:

1. **UI Components**: Basic building blocks (buttons, inputs, alerts)
2. **Form Components**: Composite form elements
3. **Layout Components**: Page structure and navigation
4. **Page Components**: Complete page implementations
5. **Utility Components**: Error handling and providers

---

## UI Components

### Button

**Location**: Material-UI `Button` component  
**Storybook**: `Components/Button`  
**Design Tokens**: Primary colors, spacing, typography

#### Description

Material-UI Button component styled with CardDemo design tokens. Used throughout the application for user actions.

#### Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `variant` | `'contained' \| 'outlined' \| 'text'` | `'text'` | Button style variant |
| `color` | `'primary' \| 'secondary' \| 'success' \| 'error' \| 'info' \| 'warning'` | `'primary'` | Button color theme |
| `size` | `'small' \| 'medium' \| 'large'` | `'medium'` | Button size |
| `disabled` | `boolean` | `false` | Disable button interaction |
| `fullWidth` | `boolean` | `false` | Make button full width |
| `startIcon` | `ReactNode` | - | Icon element before text |
| `endIcon` | `ReactNode` | - | Icon element after text |
| `onClick` | `() => void` | - | Click handler |

#### Usage Examples

```tsx
import { Button } from '@mui/material';
import { Login as LoginIcon } from '@mui/icons-material';

// Primary action button
<Button variant="contained" color="primary">
  登入
</Button>

// Button with icon
<Button 
  variant="contained" 
  color="primary"
  startIcon={<LoginIcon />}
>
  登入
</Button>

// Full width button (for forms)
<Button 
  variant="contained" 
  color="primary"
  fullWidth
  size="large"
>
  提交表單
</Button>

// Disabled button
<Button 
  variant="contained" 
  color="primary"
  disabled
>
  已禁用
</Button>
```

#### Accessibility

- Keyboard accessible (Tab, Enter, Space)
- ARIA labels supported via `aria-label` prop
- Focus indicators visible (3px outline)
- Screen reader compatible

#### Best Practices

- Use `contained` variant for primary actions
- Use `outlined` variant for secondary actions
- Use `text` variant for tertiary actions or links
- Always provide meaningful button text
- Use icons to provide visual context
- Disable buttons during loading states

---

### TextField

**Location**: Material-UI `TextField` component  
**Storybook**: `Components/TextField`  
**Design Tokens**: Primary colors, spacing, typography, border radius

#### Description

Material-UI TextField component styled with CardDemo design tokens. Used for all text input fields in the application.

#### Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `label` | `string` | - | Field label text |
| `variant` | `'outlined' \| 'filled' \| 'standard'` | `'outlined'` | TextField style variant |
| `type` | `string` | `'text'` | Input type (text, password, email, etc.) |
| `value` | `string` | - | Controlled input value |
| `onChange` | `(event) => void` | - | Change handler |
| `error` | `boolean` | `false` | Show error state |
| `helperText` | `string` | - | Helper or error text below field |
| `required` | `boolean` | `false` | Mark field as required |
| `disabled` | `boolean` | `false` | Disable input |
| `fullWidth` | `boolean` | `false` | Make field full width |
| `size` | `'small' \| 'medium'` | `'medium'` | Field size |
| `InputProps` | `object` | - | Props for Input component (icons, etc.) |
| `inputProps` | `object` | - | Props for native input element |

#### Usage Examples

```tsx
import { TextField } from '@mui/material';
import { Person as PersonIcon } from '@mui/icons-material';
import { InputAdornment } from '@mui/material';

// Basic text field
<TextField
  label="使用者ID"
  variant="outlined"
  fullWidth
/>

// Required field with helper text
<TextField
  label="使用者ID"
  variant="outlined"
  required
  helperText="最多8個字元"
  fullWidth
/>

// Error state
<TextField
  label="使用者ID"
  variant="outlined"
  error
  helperText="請輸入使用者ID"
  fullWidth
/>

// Password field
<TextField
  label="密碼"
  type="password"
  variant="outlined"
  fullWidth
/>

// With start icon
<TextField
  label="使用者ID"
  variant="outlined"
  InputProps={{
    startAdornment: (
      <InputAdornment position="start">
        <PersonIcon />
      </InputAdornment>
    ),
  }}
/>

// Controlled input with uppercase conversion
<TextField
  label="使用者ID"
  variant="outlined"
  value={value}
  onChange={(e) => setValue(e.target.value.toUpperCase())}
  inputProps={{
    maxLength: 8,
    style: { textTransform: 'uppercase' },
  }}
/>
```

#### Accessibility

- Keyboard accessible
- ARIA labels and descriptions via `aria-label`, `aria-describedby`
- Error announcements for screen readers via `role="alert"`
- Focus indicators visible
- Helper text associated with input

#### Best Practices

- Always provide a label
- Use helper text for format instructions
- Show error messages clearly
- Limit input length with `maxLength`
- Use appropriate input types (password, email, etc.)
- Provide visual feedback for validation states

---

### Alert

**Location**: Material-UI `Alert` component  
**Storybook**: `Components/Alert`  
**Design Tokens**: Semantic colors, spacing, typography, border radius

#### Description

Material-UI Alert component styled with CardDemo design tokens. Used for displaying feedback messages to users.

#### Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `severity` | `'success' \| 'error' \| 'warning' \| 'info'` | `'info'` | Alert severity level |
| `variant` | `'standard' \| 'filled' \| 'outlined'` | `'standard'` | Alert style variant |
| `onClose` | `() => void` | - | Close button handler |
| `icon` | `ReactNode \| false` | - | Custom icon or false to hide |
| `children` | `ReactNode` | - | Alert content |

#### Usage Examples

```tsx
import { Alert, AlertTitle } from '@mui/material';

// Success alert
<Alert severity="success">
  登入成功
</Alert>

// Error alert
<Alert severity="error">
  使用者ID或密碼錯誤
</Alert>

// Alert with title
<Alert severity="error">
  <AlertTitle>登入失敗</AlertTitle>
  使用者ID或密碼錯誤，請重新輸入
</Alert>

// Dismissible alert
<Alert 
  severity="success"
  onClose={() => setShowAlert(false)}
>
  操作成功完成
</Alert>

// Filled variant
<Alert severity="success" variant="filled">
  資料已成功儲存
</Alert>

// Outlined variant
<Alert severity="info" variant="outlined">
  系統將於今晚進行維護
</Alert>
```

#### Accessibility

- ARIA `role="alert"` for screen readers
- `aria-live="assertive"` for important messages
- Keyboard accessible close button
- Color contrast meets WCAG 2.1 AA standards
- Icon provides visual context

#### Best Practices

- Use appropriate severity levels
- Keep messages concise and actionable
- Use titles for complex messages
- Provide close button for dismissible alerts
- Position alerts prominently
- Announce errors immediately

---

## Form Components

### SigninForm

**Location**: `src/pages/SignonPage.tsx`  
**Storybook**: `Components/SigninForm`  
**COBOL Equivalent**: COSGN00C program (CC00 transaction)

#### Description

Complete sign-in form with validation, error handling, and accessibility features. Corresponds to the COBOL COSGN00C program.

#### Features

- Real-time validation with Zod schema
- Error message display with Alert component
- Loading state management
- Keyboard navigation support
- Screen reader compatibility
- WCAG 2.1 AA compliant
- Automatic uppercase conversion for User ID
- Character limit enforcement

#### Validation Rules

**User ID:**
- Required (cannot be empty)
- Maximum 8 characters
- Format: Uppercase letters (A-Z) and numbers (0-9) only
- Auto-converted to uppercase

**Password:**
- Required (cannot be empty)
- Maximum 8 characters
- Masked input (password type)

#### Usage Example

```tsx
import { SignonPage } from './pages/SignonPage';
import { Route } from 'react-router-dom';

<Route path="/signin" element={<SignonPage />} />
```

#### Error Messages

| Condition | Error Message |
|-----------|---------------|
| Empty User ID | "請輸入使用者ID" |
| Invalid User ID format | "使用者ID只能包含大寫字母和數字" |
| User ID too long | "使用者ID不可超過8字元" |
| Empty Password | "請輸入密碼" |
| Password too long | "密碼不可超過8字元" |
| Authentication failed | "使用者ID或密碼錯誤" |
| User not found | "使用者不存在" |
| Incorrect password | "密碼錯誤" |

#### Accessibility Features

- All form fields have proper labels
- Error messages announced to screen readers
- Keyboard navigation fully supported
- Focus management on errors
- Skip to content link for keyboard users
- ARIA labels and descriptions
- Loading states announced

#### COBOL Mapping

| React Component | COBOL Field | Description |
|----------------|-------------|-------------|
| User ID TextField | USERIDI | User ID input |
| Password TextField | PASSWDI | Password input |
| Submit Button | ENTER key | Form submission |
| Error Alert | ERRMSGO | Error display |

---

## Layout Components

### AppLayout

**Location**: `src/components/layout/AppLayout.tsx`  
**Requirements**: 4.6, 4.9

#### Description

Main application layout component that wraps authenticated pages. Provides consistent header with user information, date/time, and logout functionality.

#### Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `children` | `ReactNode` | - | Page content to render |
| `title` | `string` | `'CardDemo 系統'` | Header title |

#### Features

- Displays current date and time (updates every second)
- Shows authenticated user information (name and type)
- Provides logout button
- Responsive layout
- User menu with account details
- Footer with copyright information

#### Usage Example

```tsx
import { AppLayout } from '@/components/layout/AppLayout';

<AppLayout title="主選單">
  <DashboardPage />
</AppLayout>
```

#### Header Elements

- **Application Title**: Configurable via `title` prop
- **Date Display**: Format YYYY-MM-DD, updates in real-time
- **Time Display**: Format HH:MM:SS, updates every second
- **User Menu**: Shows user ID, name, and type
- **Logout Button**: Clears auth state and navigates to signin

#### Accessibility

- Semantic HTML structure
- ARIA labels for interactive elements
- Keyboard accessible navigation
- Focus management

---

## Page Components

### SignonPage

**Location**: `src/pages/SignonPage.tsx`  
**Requirements**: 1.1, 1.2, 1.3, 3.2, 3.3, 3.4, 3.7, 3.9, 3.10  
**COBOL Equivalent**: COSGN00C (CC00 transaction)

#### Description

User sign-in page with authentication interface. Provides form validation, error handling, and accessibility features.

#### Features

- React Hook Form integration with Zod validation
- Real-time input validation
- Loading state management
- Error message display with Alert component
- Automatic navigation to dashboard on success
- Full accessibility support (WCAG 2.1 AA compliant)
- Keyboard navigation
- Screen reader support

#### Usage Example

```tsx
import { SignonPage } from './pages/SignonPage';
import { Route } from 'react-router-dom';

<Route path="/signin" element={<SignonPage />} />
```

#### User Flow

1. User enters User ID and Password
2. Form validates input on blur
3. User submits form
4. Loading state displayed
5. API call to authenticate
6. On success: Navigate to dashboard
7. On error: Display error message

---

### DashboardPage

**Location**: `src/pages/DashboardPage.tsx`  
**Requirements**: 4.1, 4.2, 4.5, 4.7, 4.9  
**COBOL Equivalent**: COMEN01C (CM00 transaction)

#### Description

Main menu/dashboard page that displays menu options filtered by user permissions.

#### Features

- Displays user information (name and type)
- Shows menu options filtered by permissions
- Handles menu option clicks and navigation
- Shows "Coming Soon" message for unavailable options
- Responsive layout
- Loading and error states

#### Menu Option Properties

| Property | Type | Description |
|----------|------|-------------|
| `number` | `number` | Menu option number |
| `name` | `string` | Option display name |
| `programName` | `string` | COBOL program name |
| `requiredUserType` | `'A' \| 'U'` | Required user type |
| `route` | `string` | Navigation route |
| `isAvailable` | `boolean` | Whether option is implemented |

#### Permission Filtering

- **Admin users (type 'A')**: See all menu options
- **Regular users (type 'U')**: See only options with `requiredUserType: 'U'`

#### Usage Example

```tsx
import { DashboardPage } from './pages/DashboardPage';
import { Route } from 'react-router-dom';

<Route path="/dashboard" element={<DashboardPage />} />
```

---

## Utility Components

### ErrorBoundary

**Location**: `src/components/ErrorBoundary.tsx`  
**Requirements**: 7.4

#### Description

React Error Boundary component that catches JavaScript errors in child components and displays a fallback UI.

#### Features

- Catches React component errors
- Displays friendly error message
- Provides reload button
- Logs errors to console
- Can integrate with error tracking services (Sentry)

#### Usage Example

```tsx
import { ErrorBoundary } from './components/ErrorBoundary';

<ErrorBoundary>
  <App />
</ErrorBoundary>
```

---

### ToastProvider

**Location**: `src/components/ToastProvider.tsx`

#### Description

Provider component for toast notifications using Material-UI Snackbar.

#### Usage Example

```tsx
import { ToastProvider } from './components/ToastProvider';

<ToastProvider>
  <App />
</ToastProvider>
```

---

## Accessibility Guidelines

All components in this library follow WCAG 2.1 AA accessibility standards.

### General Guidelines

1. **Keyboard Navigation**
   - All interactive elements accessible via keyboard
   - Visible focus indicators (3px outline)
   - Logical tab order

2. **Screen Readers**
   - Proper ARIA labels and roles
   - Error announcements with `aria-live`
   - Descriptive button and link text

3. **Color Contrast**
   - Minimum 4.5:1 for normal text
   - Minimum 3:1 for large text
   - All color combinations tested

4. **Form Accessibility**
   - Labels associated with inputs
   - Error messages linked to fields
   - Required fields marked
   - Helper text provided

5. **Focus Management**
   - Focus moved to errors
   - Focus trapped in modals
   - Skip to content links

### Testing Accessibility

Use the Storybook a11y addon to test components:

```bash
npm run storybook
```

Navigate to any component story and check the "Accessibility" tab for violations.

---

## Testing Components

### Unit Testing

Components are tested using Vitest and React Testing Library.

```tsx
import { render, screen } from '@testing-library/react';
import { Button } from '@mui/material';

test('renders button with text', () => {
  render(<Button>Click Me</Button>);
  expect(screen.getByText('Click Me')).toBeInTheDocument();
});
```

### E2E Testing

Page components are tested using Playwright.

```typescript
import { test, expect } from '@playwright/test';

test('user can sign in', async ({ page }) => {
  await page.goto('/signin');
  await page.fill('[data-testid="userId"]', 'USER0001');
  await page.fill('[data-testid="password"]', 'PASSWORD');
  await page.click('[data-testid="signin-button"]');
  await expect(page).toHaveURL('/dashboard');
});
```

---

## Storybook Usage

### Running Storybook

Start the Storybook development server:

```bash
npm run storybook
```

This will open Storybook at `http://localhost:6006`.

### Building Storybook

Build a static version of Storybook:

```bash
npm run build-storybook
```

### Viewing Stories

1. Navigate to `http://localhost:6006`
2. Browse components in the sidebar
3. View different component states
4. Test accessibility with the a11y addon
5. Read component documentation in the Docs tab

### Creating New Stories

Create a new `.stories.tsx` file next to your component:

```tsx
import type { Meta, StoryObj } from '@storybook/react';
import { MyComponent } from './MyComponent';

const meta = {
  title: 'Components/MyComponent',
  component: MyComponent,
  parameters: {
    layout: 'centered',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof MyComponent>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Default: Story = {
  args: {
    // component props
  },
};
```

---

## Additional Resources

- [Material-UI Documentation](https://mui.com/)
- [React Hook Form Documentation](https://react-hook-form.com/)
- [Zod Documentation](https://zod.dev/)
- [WCAG 2.1 Guidelines](https://www.w3.org/WAI/WCAG21/quickref/)
- [Storybook Documentation](https://storybook.js.org/)

---

## Changelog

### 2025-12-15
- Initial component library documentation
- Added Button, TextField, Alert components
- Added SigninForm, AppLayout components
- Added SignonPage, DashboardPage components
- Added accessibility guidelines
- Added Storybook usage instructions

---

## Contributing

When adding new components to the library:

1. Follow the CardDemo design system
2. Ensure WCAG 2.1 AA compliance
3. Create Storybook stories
4. Write unit tests
5. Document props and usage
6. Update this documentation

---

**Document Version**: 1.0.0  
**Last Updated**: 2025-12-15  
**Maintained By**: CardDemo Modernization Team

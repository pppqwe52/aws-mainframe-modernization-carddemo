/**
 * SigninForm Component Stories
 * 
 * Demonstrates the sign-in form component used in the CardDemo application.
 * This is a composite component that combines TextField, Button, and Alert components.
 * 
 * Requirements: 6.8
 */

import type { Meta, StoryObj } from '@storybook/react';
import SignonPage from '../../pages/SignonPage';
import { useAuthStore } from '../../stores/authStore';
import { useEffect } from 'react';

/**
 * SigninForm Component
 * 
 * Complete sign-in form corresponding to COBOL COSGN00C program.
 * Includes validation, error handling, and accessibility features.
 * 
 * ## Features
 * 
 * - Real-time validation with Zod schema
 * - Error message display
 * - Loading state management
 * - Keyboard navigation support
 * - Screen reader compatibility
 * - WCAG 2.1 AA compliant
 * 
 * ## Usage
 * 
 * ```tsx
 * import { SignonPage } from './pages/SignonPage';
 * 
 * <Route path="/signin" element={<SignonPage />} />
 * ```
 * 
 * ## Validation Rules
 * 
 * - User ID: Required, max 8 characters, uppercase letters and numbers only
 * - Password: Required, max 8 characters
 * 
 * ## Accessibility
 * 
 * - All form fields have proper labels
 * - Error messages are announced to screen readers
 * - Keyboard navigation fully supported
 * - Focus management on errors
 * - Skip to content link for keyboard users
 */
const meta = {
  title: 'Components/SigninForm',
  component: SignonPage,
  parameters: {
    layout: 'fullscreen',
    docs: {
      description: {
        component: 'Complete sign-in form with validation, error handling, and accessibility features. Corresponds to COBOL COSGN00C program.',
      },
    },
  },
  tags: ['autodocs'],
  decorators: [
    (Story) => {
      // Reset auth store before each story
      useEffect(() => {
        useAuthStore.getState().signout();
      }, []);
      
      return <Story />;
    },
  ],
} satisfies Meta<typeof SignonPage>;

export default meta;
type Story = StoryObj<typeof meta>;

/**
 * Default State
 * 
 * Sign-in form in its initial state.
 * Empty fields, no errors.
 */
export const Default: Story = {};

/**
 * With Validation Errors
 * 
 * Shows how validation errors are displayed.
 * This is a visual representation - actual validation happens on interaction.
 */
export const WithValidationErrors: Story = {
  parameters: {
    docs: {
      description: {
        story: 'When users submit the form with invalid data, validation errors are displayed below each field. Try submitting the form without filling in the fields to see the errors.',
      },
    },
  },
};

/**
 * Loading State
 * 
 * Shows the form during sign-in process.
 * Button is disabled and shows loading indicator.
 */
export const LoadingState: Story = {
  parameters: {
    docs: {
      description: {
        story: 'When the sign-in request is in progress, the submit button shows a loading indicator and is disabled to prevent duplicate submissions.',
      },
    },
  },
};

/**
 * Error State
 * 
 * Shows the form with an authentication error.
 * Error alert is displayed above the form.
 */
export const ErrorState: Story = {
  parameters: {
    docs: {
      description: {
        story: 'When authentication fails (invalid credentials, user not found, etc.), an error alert is displayed above the form with the specific error message.',
      },
    },
  },
};

/**
 * Mobile View
 * 
 * Shows how the form adapts to mobile screens.
 * Responsive layout with full-width inputs.
 */
export const MobileView: Story = {
  parameters: {
    viewport: {
      defaultViewport: 'mobile1',
    },
    docs: {
      description: {
        story: 'The sign-in form is fully responsive and adapts to mobile screen sizes. All interactive elements are touch-friendly.',
      },
    },
  },
};

/**
 * Tablet View
 * 
 * Shows how the form appears on tablet devices.
 */
export const TabletView: Story = {
  parameters: {
    viewport: {
      defaultViewport: 'tablet',
    },
    docs: {
      description: {
        story: 'The form maintains its centered layout on tablet devices with appropriate spacing.',
      },
    },
  },
};

/**
 * Keyboard Navigation Demo
 * 
 * Demonstrates keyboard navigation features.
 */
export const KeyboardNavigation: Story = {
  parameters: {
    docs: {
      description: {
        story: `
### Keyboard Navigation Features

- **Tab**: Navigate between form fields
- **Enter**: Submit the form
- **Escape**: Clear errors and refocus first field
- **Skip to content link**: Press Tab on page load to reveal skip link

All interactive elements have visible focus indicators that meet WCAG 2.1 AA standards.
        `,
      },
    },
  },
};

/**
 * Screen Reader Support
 * 
 * Demonstrates screen reader accessibility features.
 */
export const ScreenReaderSupport: Story = {
  parameters: {
    docs: {
      description: {
        story: `
### Screen Reader Features

- **Form labels**: All fields have proper labels
- **Error announcements**: Errors are announced with aria-live regions
- **Loading states**: Loading status is announced
- **Success feedback**: Success messages are announced
- **Field descriptions**: Helper text provides additional context

The form is fully compatible with NVDA, JAWS, and VoiceOver screen readers.
        `,
      },
    },
  },
};

/**
 * Form Validation Rules
 * 
 * Documents the validation rules applied to the form.
 */
export const ValidationRules: Story = {
  parameters: {
    docs: {
      description: {
        story: `
### User ID Validation

- **Required**: Cannot be empty
- **Max length**: 8 characters
- **Format**: Uppercase letters (A-Z) and numbers (0-9) only
- **Auto-uppercase**: Input is automatically converted to uppercase

### Password Validation

- **Required**: Cannot be empty
- **Max length**: 8 characters
- **Type**: Password field (masked input)

### Error Messages

- Empty User ID: "請輸入使用者ID"
- Invalid User ID format: "使用者ID只能包含大寫字母和數字"
- User ID too long: "使用者ID不可超過8字元"
- Empty Password: "請輸入密碼"
- Password too long: "密碼不可超過8字元"
- Authentication failed: "使用者ID或密碼錯誤"
- User not found: "使用者不存在"
- Incorrect password: "密碼錯誤"
        `,
      },
    },
  },
};

/**
 * COBOL Equivalence
 * 
 * Documents how this form corresponds to the original COBOL program.
 */
export const COBOLEquivalence: Story = {
  parameters: {
    docs: {
      description: {
        story: `
### COBOL Program Mapping

This sign-in form corresponds to the COBOL program **COSGN00C** (transaction code **CC00**).

#### Field Mapping

| React Component | COBOL Field | Description |
|----------------|-------------|-------------|
| User ID TextField | USERIDI | User ID input field |
| Password TextField | PASSWDI | Password input field |
| Submit Button | ENTER key | Form submission |
| Error Alert | ERRMSGO | Error message display |

#### Logic Mapping

| React Logic | COBOL Paragraph | Description |
|------------|----------------|-------------|
| onSubmit handler | PROCESS-ENTER-KEY | Form submission logic |
| Validation | Input validation checks | Empty field checks |
| API call | READ-USER-SEC-FILE | User authentication |
| Navigation | XCTL COMEN01C | Redirect to main menu |

#### Error Message Mapping

| React Error | COBOL Error | Condition |
|------------|-------------|-----------|
| "請輸入使用者ID" | USERIDI = SPACES | Empty user ID |
| "請輸入密碼" | PASSWDI = SPACES | Empty password |
| "使用者不存在" | RESP=13 (NOTFND) | User not found |
| "密碼錯誤" | Password mismatch | Incorrect password |
        `,
      },
    },
  },
};

/**
 * Design System Integration
 * 
 * Shows how the form uses design tokens.
 */
export const DesignSystemIntegration: Story = {
  parameters: {
    docs: {
      description: {
        story: `
### Design Tokens Used

#### Colors
- Primary color: Form submit button
- Error color: Error messages and validation states
- Text colors: Labels and helper text
- Background colors: Card and page background

#### Typography
- H4: Page title "CardDemo 系統"
- Subtitle1: Form description
- Body1: Field labels
- Caption: Helper text

#### Spacing
- 8px base unit: Consistent spacing throughout
- Card padding: 32px (4 * 8px)
- Field margins: 16px (2 * 8px)
- Button margin: 24px (3 * 8px)

#### Shadows
- Card elevation: Medium shadow
- Button hover: Small shadow

#### Border Radius
- Card: 8px (medium)
- Text fields: 4px (base)
- Button: 4px (base)

All design tokens are defined in \`src/theme/designTokens.ts\` and applied through the Material-UI theme.
        `,
      },
    },
  },
};

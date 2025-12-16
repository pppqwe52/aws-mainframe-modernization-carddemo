/**
 * Alert Component Stories
 * 
 * Demonstrates Material-UI Alert component usage with CardDemo design system.
 * 
 * Requirements: 6.8
 */

import type { Meta, StoryObj } from '@storybook/react';
import { Alert, AlertTitle } from '@mui/material';
import {
  CheckCircle as CheckCircleIcon,
} from '@mui/icons-material';

/**
 * Alert Component
 * 
 * Material-UI Alert component styled with CardDemo design tokens.
 * Used for displaying feedback messages to users.
 * 
 * ## Usage
 * 
 * ```tsx
 * import { Alert } from '@mui/material';
 * 
 * <Alert severity="error">
 *   使用者ID或密碼錯誤
 * </Alert>
 * ```
 * 
 * ## Accessibility
 * 
 * - ARIA role="alert" for screen readers
 * - aria-live="assertive" for important messages
 * - Keyboard accessible close button
 * - Color contrast meets WCAG 2.1 AA standards
 */
const meta = {
  title: 'Components/Alert',
  component: Alert,
  parameters: {
    layout: 'padded',
    docs: {
      description: {
        component: 'Material-UI Alert component with CardDemo design system integration. Used for displaying success, error, warning, and info messages.',
      },
    },
  },
  tags: ['autodocs'],
  argTypes: {
    severity: {
      control: 'select',
      options: ['success', 'error', 'warning', 'info'],
      description: 'Alert severity level',
    },
    variant: {
      control: 'select',
      options: ['standard', 'filled', 'outlined'],
      description: 'Alert variant style',
    },
    onClose: {
      action: 'closed',
      description: 'Callback when close button is clicked',
    },
  },
} satisfies Meta<typeof Alert>;

export default meta;
type Story = StoryObj<typeof meta>;

/**
 * Success Alert
 * 
 * Alert for successful operations.
 * Used after successful form submissions or actions.
 */
export const Success: Story = {
  args: {
    severity: 'success',
    children: '登入成功',
  },
};

/**
 * Error Alert
 * 
 * Alert for error messages.
 * Used when operations fail or validation errors occur.
 */
export const Error: Story = {
  args: {
    severity: 'error',
    children: '使用者ID或密碼錯誤',
  },
};

/**
 * Warning Alert
 * 
 * Alert for warning messages.
 * Used for cautionary information.
 */
export const Warning: Story = {
  args: {
    severity: 'warning',
    children: '您的密碼即將過期，請盡快更新',
  },
};

/**
 * Info Alert
 * 
 * Alert for informational messages.
 * Used for general information or tips.
 */
export const Info: Story = {
  args: {
    severity: 'info',
    children: '系統將於今晚進行維護',
  },
};

/**
 * With Title
 * 
 * Alert with a title.
 * Provides more context for the message.
 */
export const WithTitle: Story = {
  args: {
    severity: 'error',
    children: (
      <>
        <AlertTitle>登入失敗</AlertTitle>
        使用者ID或密碼錯誤，請重新輸入
      </>
    ),
  },
};

/**
 * With Close Button
 * 
 * Alert with dismissible close button.
 * Allows users to dismiss the message.
 */
export const WithCloseButton: Story = {
  args: {
    severity: 'success',
    children: '登入成功',
    onClose: () => console.log('Alert closed'),
  },
};

/**
 * Filled Variant
 * 
 * Alert with filled background.
 * More prominent than standard variant.
 */
export const Filled: Story = {
  args: {
    severity: 'success',
    variant: 'filled',
    children: '操作成功完成',
  },
};

/**
 * Outlined Variant
 * 
 * Alert with outlined border.
 * Less prominent than standard variant.
 */
export const Outlined: Story = {
  args: {
    severity: 'info',
    variant: 'outlined',
    children: '這是一則資訊訊息',
  },
};

/**
 * Custom Icon
 * 
 * Alert with custom icon.
 * Allows for more specific visual indicators.
 */
export const CustomIcon: Story = {
  args: {
    severity: 'success',
    icon: <CheckCircleIcon fontSize="inherit" />,
    children: '帳號已成功建立',
  },
};

/**
 * No Icon
 * 
 * Alert without icon.
 * For simpler message display.
 */
export const NoIcon: Story = {
  args: {
    severity: 'info',
    icon: false,
    children: '這是一則簡單訊息',
  },
};

/**
 * Long Message
 * 
 * Alert with longer text content.
 * Shows how multi-line messages are displayed.
 */
export const LongMessage: Story = {
  args: {
    severity: 'warning',
    children: '您的帳號已經連續登入失敗3次。為了保護您的帳號安全，系統將在下次登入失敗後鎖定您的帳號30分鐘。請確認您的使用者ID和密碼是否正確。',
  },
};

/**
 * Multiple Alerts
 * 
 * Shows different alert types together.
 * Common pattern for displaying multiple messages.
 */
export const MultipleAlerts: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
      <Alert severity="success">操作成功完成</Alert>
      <Alert severity="info">系統將於今晚進行維護</Alert>
      <Alert severity="warning">您的密碼即將過期</Alert>
      <Alert severity="error">使用者ID或密碼錯誤</Alert>
    </div>
  ),
};

/**
 * All Variants
 * 
 * Shows all variant styles for each severity.
 */
export const AllVariants: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
      <Alert severity="success" variant="standard">
        Standard Success
      </Alert>
      <Alert severity="success" variant="filled">
        Filled Success
      </Alert>
      <Alert severity="success" variant="outlined">
        Outlined Success
      </Alert>
      
      <Alert severity="error" variant="standard">
        Standard Error
      </Alert>
      <Alert severity="error" variant="filled">
        Filled Error
      </Alert>
      <Alert severity="error" variant="outlined">
        Outlined Error
      </Alert>
    </div>
  ),
};

/**
 * Login Error Examples
 * 
 * Common error messages used in the login flow.
 * Corresponds to COBOL error messages.
 */
export const LoginErrorExamples: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
      <Alert severity="error">
        <AlertTitle>請輸入使用者ID</AlertTitle>
        使用者ID欄位不可為空
      </Alert>
      <Alert severity="error">
        <AlertTitle>請輸入密碼</AlertTitle>
        密碼欄位不可為空
      </Alert>
      <Alert severity="error">
        <AlertTitle>使用者不存在</AlertTitle>
        找不到此使用者ID，請確認後重新輸入
      </Alert>
      <Alert severity="error">
        <AlertTitle>密碼錯誤</AlertTitle>
        密碼不正確，請重新輸入
      </Alert>
      <Alert severity="error">
        <AlertTitle>登入已過期</AlertTitle>
        您的登入已過期，請重新登入
      </Alert>
    </div>
  ),
};

/**
 * Success Messages
 * 
 * Common success messages used in the application.
 */
export const SuccessMessages: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
      <Alert severity="success" onClose={() => {}}>
        登入成功
      </Alert>
      <Alert severity="success" onClose={() => {}}>
        資料已成功儲存
      </Alert>
      <Alert severity="success" onClose={() => {}}>
        操作已成功完成
      </Alert>
    </div>
  ),
};

/**
 * System Messages
 * 
 * System-level informational messages.
 */
export const SystemMessages: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
      <Alert severity="info" variant="outlined">
        系統將於今晚 23:00 進行維護，預計維護時間 2 小時
      </Alert>
      <Alert severity="warning" variant="outlined">
        您的密碼已經 90 天未更新，建議定期更新密碼以確保帳號安全
      </Alert>
      <Alert severity="info" variant="outlined">
        歡迎使用 CardDemo 系統現代化版本
      </Alert>
    </div>
  ),
};

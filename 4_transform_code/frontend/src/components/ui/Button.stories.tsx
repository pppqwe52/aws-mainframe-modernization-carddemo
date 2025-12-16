/**
 * Button Component Stories
 * 
 * Demonstrates Material-UI Button component usage with CardDemo design system.
 * 
 * Requirements: 6.8
 */

import type { Meta, StoryObj } from '@storybook/react';
import { Button } from '@mui/material';
import {
  Login as LoginIcon,
  Logout as LogoutIcon,
  Add as AddIcon,
  Delete as DeleteIcon,
} from '@mui/icons-material';

/**
 * Button Component
 * 
 * Material-UI Button component styled with CardDemo design tokens.
 * Used throughout the application for user actions.
 * 
 * ## Usage
 * 
 * ```tsx
 * import { Button } from '@mui/material';
 * 
 * <Button variant="contained" color="primary">
 *   Click Me
 * </Button>
 * ```
 * 
 * ## Accessibility
 * 
 * - Keyboard accessible (Tab, Enter, Space)
 * - ARIA labels supported
 * - Focus indicators visible
 * - Screen reader compatible
 */
const meta = {
  title: 'Components/Button',
  component: Button,
  parameters: {
    layout: 'centered',
    docs: {
      description: {
        component: 'Material-UI Button component with CardDemo design system integration. Supports multiple variants, sizes, and colors.',
      },
    },
  },
  tags: ['autodocs'],
  argTypes: {
    variant: {
      control: 'select',
      options: ['contained', 'outlined', 'text'],
      description: 'Button variant style',
    },
    color: {
      control: 'select',
      options: ['primary', 'secondary', 'success', 'error', 'info', 'warning'],
      description: 'Button color theme',
    },
    size: {
      control: 'select',
      options: ['small', 'medium', 'large'],
      description: 'Button size',
    },
    disabled: {
      control: 'boolean',
      description: 'Disable button interaction',
    },
    fullWidth: {
      control: 'boolean',
      description: 'Make button full width',
    },
  },
} satisfies Meta<typeof Button>;

export default meta;
type Story = StoryObj<typeof meta>;

/**
 * Primary Button
 * 
 * Default contained button with primary color.
 * Used for primary actions like "Submit", "Login", "Save".
 */
export const Primary: Story = {
  args: {
    children: '登入',
    variant: 'contained',
    color: 'primary',
  },
};

/**
 * Secondary Button
 * 
 * Contained button with secondary color.
 * Used for secondary actions.
 */
export const Secondary: Story = {
  args: {
    children: '取消',
    variant: 'contained',
    color: 'secondary',
  },
};

/**
 * Outlined Button
 * 
 * Button with outline style.
 * Used for less prominent actions.
 */
export const Outlined: Story = {
  args: {
    children: '編輯',
    variant: 'outlined',
    color: 'primary',
  },
};

/**
 * Text Button
 * 
 * Button with text-only style.
 * Used for tertiary actions or links.
 */
export const Text: Story = {
  args: {
    children: '了解更多',
    variant: 'text',
    color: 'primary',
  },
};

/**
 * Large Button
 * 
 * Large size button for prominent actions.
 * Used in forms and important CTAs.
 */
export const Large: Story = {
  args: {
    children: '提交表單',
    variant: 'contained',
    color: 'primary',
    size: 'large',
  },
};

/**
 * Small Button
 * 
 * Small size button for compact layouts.
 */
export const Small: Story = {
  args: {
    children: '刪除',
    variant: 'contained',
    color: 'error',
    size: 'small',
  },
};

/**
 * Disabled Button
 * 
 * Button in disabled state.
 * Used when action is not available.
 */
export const Disabled: Story = {
  args: {
    children: '已禁用',
    variant: 'contained',
    color: 'primary',
    disabled: true,
  },
};

/**
 * Full Width Button
 * 
 * Button that spans full container width.
 * Used in forms and mobile layouts.
 */
export const FullWidth: Story = {
  args: {
    children: '登入',
    variant: 'contained',
    color: 'primary',
    fullWidth: true,
  },
  parameters: {
    layout: 'padded',
  },
};

/**
 * Button with Start Icon
 * 
 * Button with icon on the left side.
 * Provides visual context for the action.
 */
export const WithStartIcon: Story = {
  args: {
    children: '登入',
    variant: 'contained',
    color: 'primary',
    startIcon: <LoginIcon />,
  },
};

/**
 * Button with End Icon
 * 
 * Button with icon on the right side.
 */
export const WithEndIcon: Story = {
  args: {
    children: '登出',
    variant: 'contained',
    color: 'primary',
    endIcon: <LogoutIcon />,
  },
};

/**
 * Success Button
 * 
 * Button with success color.
 * Used for positive actions like "Confirm", "Approve".
 */
export const Success: Story = {
  args: {
    children: '確認',
    variant: 'contained',
    color: 'success',
    startIcon: <AddIcon />,
  },
};

/**
 * Error Button
 * 
 * Button with error color.
 * Used for destructive actions like "Delete", "Remove".
 */
export const Error: Story = {
  args: {
    children: '刪除',
    variant: 'contained',
    color: 'error',
    startIcon: <DeleteIcon />,
  },
};

/**
 * Warning Button
 * 
 * Button with warning color.
 * Used for cautionary actions.
 */
export const Warning: Story = {
  args: {
    children: '警告',
    variant: 'contained',
    color: 'warning',
  },
};

/**
 * Info Button
 * 
 * Button with info color.
 * Used for informational actions.
 */
export const Info: Story = {
  args: {
    children: '資訊',
    variant: 'contained',
    color: 'info',
  },
};

/**
 * Button Group Example
 * 
 * Multiple buttons in a group layout.
 * Shows common button combinations.
 */
export const ButtonGroup: Story = {
  render: () => (
    <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
      <Button variant="contained" color="primary">
        儲存
      </Button>
      <Button variant="outlined" color="primary">
        取消
      </Button>
      <Button variant="text" color="primary">
        重設
      </Button>
    </div>
  ),
  parameters: {
    layout: 'padded',
  },
};

/**
 * Loading Button Example
 * 
 * Button with loading state.
 * Shows how to implement loading indicators.
 */
export const Loading: Story = {
  render: () => (
    <Button variant="contained" color="primary" disabled>
      <span style={{ marginRight: '8px' }}>登入中...</span>
      <span className="loading-spinner">⏳</span>
    </Button>
  ),
};

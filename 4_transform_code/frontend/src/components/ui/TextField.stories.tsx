/**
 * TextField Component Stories
 * 
 * Demonstrates Material-UI TextField component usage with CardDemo design system.
 * 
 * Requirements: 6.8
 */

import type { Meta, StoryObj } from '@storybook/react';
import { TextField } from '@mui/material';
import { useState } from 'react';
import {
  Visibility,
  VisibilityOff,
  Person as PersonIcon,
  Email as EmailIcon,
} from '@mui/icons-material';
import { IconButton, InputAdornment } from '@mui/material';

/**
 * TextField Component
 * 
 * Material-UI TextField component styled with CardDemo design tokens.
 * Used for all text input fields in the application.
 * 
 * ## Usage
 * 
 * ```tsx
 * import { TextField } from '@mui/material';
 * 
 * <TextField
 *   label="使用者ID"
 *   variant="outlined"
 *   fullWidth
 * />
 * ```
 * 
 * ## Accessibility
 * 
 * - Keyboard accessible
 * - ARIA labels and descriptions
 * - Error announcements for screen readers
 * - Focus indicators visible
 */
const meta = {
  title: 'Components/TextField',
  component: TextField,
  parameters: {
    layout: 'centered',
    docs: {
      description: {
        component: 'Material-UI TextField component with CardDemo design system integration. Supports validation, error states, and various input types.',
      },
    },
  },
  tags: ['autodocs'],
  argTypes: {
    variant: {
      control: 'select',
      options: ['outlined', 'filled', 'standard'],
      description: 'TextField variant style',
    },
    size: {
      control: 'select',
      options: ['small', 'medium'],
      description: 'TextField size',
    },
    error: {
      control: 'boolean',
      description: 'Show error state',
    },
    disabled: {
      control: 'boolean',
      description: 'Disable input',
    },
    required: {
      control: 'boolean',
      description: 'Mark field as required',
    },
    fullWidth: {
      control: 'boolean',
      description: 'Make field full width',
    },
  },
} satisfies Meta<typeof TextField>;

export default meta;
type Story = StoryObj<typeof meta>;

/**
 * Default TextField
 * 
 * Standard outlined text field.
 * Used for most text inputs in the application.
 */
export const Default: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    placeholder: '請輸入使用者ID',
  },
};

/**
 * With Helper Text
 * 
 * TextField with helper text below.
 * Provides additional context or instructions.
 */
export const WithHelperText: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    helperText: '最多8個字元',
    placeholder: '請輸入使用者ID',
  },
};

/**
 * Required Field
 * 
 * TextField marked as required.
 * Shows asterisk indicator.
 */
export const Required: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    required: true,
    helperText: '此欄位為必填',
  },
};

/**
 * Error State
 * 
 * TextField in error state.
 * Used when validation fails.
 */
export const Error: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    error: true,
    helperText: '請輸入使用者ID',
    value: '',
  },
};

/**
 * Disabled State
 * 
 * TextField in disabled state.
 * Used when input is not editable.
 */
export const Disabled: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    disabled: true,
    value: 'USER0001',
  },
};

/**
 * Password Field
 * 
 * TextField for password input.
 * Masks input characters.
 */
export const Password: Story = {
  args: {
    label: '密碼',
    type: 'password',
    variant: 'outlined',
    placeholder: '請輸入密碼',
  },
};

/**
 * Password with Toggle
 * 
 * Password field with show/hide toggle.
 * Allows users to view their password.
 */
export const PasswordWithToggle: Story = {
  render: () => {
    const [showPassword, setShowPassword] = useState(false);
    
    return (
      <TextField
        label="密碼"
        type={showPassword ? 'text' : 'password'}
        variant="outlined"
        placeholder="請輸入密碼"
        InputProps={{
          endAdornment: (
            <InputAdornment position="end">
              <IconButton
                aria-label="切換密碼顯示"
                onClick={() => setShowPassword(!showPassword)}
                edge="end"
              >
                {showPassword ? <VisibilityOff /> : <Visibility />}
              </IconButton>
            </InputAdornment>
          ),
        }}
      />
    );
  },
};

/**
 * With Start Icon
 * 
 * TextField with icon at the start.
 * Provides visual context for the input.
 */
export const WithStartIcon: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    InputProps: {
      startAdornment: (
        <InputAdornment position="start">
          <PersonIcon />
        </InputAdornment>
      ),
    },
  },
};

/**
 * With End Icon
 * 
 * TextField with icon at the end.
 */
export const WithEndIcon: Story = {
  args: {
    label: '電子郵件',
    variant: 'outlined',
    type: 'email',
    InputProps: {
      endAdornment: (
        <InputAdornment position="end">
          <EmailIcon />
        </InputAdornment>
      ),
    },
  },
};

/**
 * Small Size
 * 
 * Compact text field for dense layouts.
 */
export const Small: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    size: 'small',
  },
};

/**
 * Full Width
 * 
 * TextField that spans full container width.
 * Used in forms and mobile layouts.
 */
export const FullWidth: Story = {
  args: {
    label: '使用者ID',
    variant: 'outlined',
    fullWidth: true,
    helperText: '最多8個字元',
  },
  parameters: {
    layout: 'padded',
  },
};

/**
 * Multiline
 * 
 * TextField for multi-line text input.
 * Used for comments or descriptions.
 */
export const Multiline: Story = {
  args: {
    label: '備註',
    variant: 'outlined',
    multiline: true,
    rows: 4,
    placeholder: '請輸入備註',
  },
};

/**
 * With Character Limit
 * 
 * TextField with character count.
 * Shows remaining characters.
 */
export const WithCharacterLimit: Story = {
  render: () => {
    const [value, setValue] = useState('');
    const maxLength = 8;
    
    return (
      <TextField
        label="使用者ID"
        variant="outlined"
        value={value}
        onChange={(e) => {
          if (e.target.value.length <= maxLength) {
            setValue(e.target.value);
          }
        }}
        helperText={`${value.length}/${maxLength} 字元`}
        inputProps={{
          maxLength,
        }}
      />
    );
  },
};

/**
 * Uppercase Input
 * 
 * TextField that converts input to uppercase.
 * Used for user IDs and codes.
 */
export const UppercaseInput: Story = {
  render: () => {
    const [value, setValue] = useState('');
    
    return (
      <TextField
        label="使用者ID"
        variant="outlined"
        value={value}
        onChange={(e) => setValue(e.target.value.toUpperCase())}
        helperText="自動轉換為大寫"
        inputProps={{
          style: { textTransform: 'uppercase' },
        }}
      />
    );
  },
};

/**
 * Form Example
 * 
 * Multiple text fields in a form layout.
 * Shows common form patterns.
 */
export const FormExample: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', width: '400px' }}>
      <TextField
        label="使用者ID"
        variant="outlined"
        required
        fullWidth
        helperText="最多8個字元"
      />
      <TextField
        label="密碼"
        type="password"
        variant="outlined"
        required
        fullWidth
        helperText="最多8個字元"
      />
      <TextField
        label="電子郵件"
        type="email"
        variant="outlined"
        fullWidth
        helperText="選填"
      />
    </div>
  ),
  parameters: {
    layout: 'padded',
  },
};

/**
 * Validation States
 * 
 * Shows different validation states.
 */
export const ValidationStates: Story = {
  render: () => (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', width: '400px' }}>
      <TextField
        label="有效輸入"
        variant="outlined"
        value="USER0001"
        fullWidth
        helperText="輸入格式正確"
      />
      <TextField
        label="錯誤輸入"
        variant="outlined"
        value=""
        error
        fullWidth
        helperText="請輸入使用者ID"
      />
      <TextField
        label="警告輸入"
        variant="outlined"
        value="user"
        fullWidth
        helperText="建議使用大寫字母"
        color="warning"
      />
    </div>
  ),
  parameters: {
    layout: 'padded',
  },
};

/**
 * SignonPage Component
 * 
 * User sign-in page corresponding to COBOL COSGN00C program and CC00 transaction.
 * Provides authentication interface with Material-UI components and form validation.
 * 
 * Requirements: 1.1, 1.2, 1.3, 3.2, 3.3, 3.4, 3.7, 3.9, 3.10
 * 
 * Features:
 * - React Hook Form integration with Zod validation
 * - Real-time input validation
 * - Loading state management
 * - Error message display with Alert component
 * - Automatic navigation to dashboard on success
 * - Full accessibility support (WCAG 2.1 AA compliant):
 *   - Proper ARIA labels and roles
 *   - Keyboard navigation support
 *   - Focus management
 *   - Screen reader announcements
 *   - Semantic HTML structure
 */

import React, { useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Alert,
  Container,
  CircularProgress,
} from '@mui/material';
import { useSignin } from '../hooks/useAuth';
import { signonSchema, type SignonFormData } from '../utils/validation';

/**
 * SignonPage Component
 * 
 * Renders the sign-in form with validation and error handling.
 * Corresponds to COSGN00C COBOL program functionality.
 */
const SignonPage: React.FC = () => {
  const navigate = useNavigate();
  const signinMutation = useSignin();
  
  // Refs for focus management (Requirement 3.10)
  const userIdFieldRef = useRef<HTMLInputElement>(null);
  const errorAlertRef = useRef<HTMLDivElement>(null);

  // Initialize React Hook Form with Zod validation
  const {
    control,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<SignonFormData>({
    resolver: zodResolver(signonSchema),
    mode: 'onBlur', // Validate on blur for better UX
    defaultValues: {
      userId: '',
      password: '',
    },
  });

  /**
   * Focus management for accessibility (Requirement 3.10)
   * - Focus error alert when sign-in fails
   * - Announce errors to screen readers
   */
  useEffect(() => {
    if (signinMutation.isError && errorAlertRef.current) {
      // Focus the error alert for screen reader announcement
      errorAlertRef.current.focus();
    }
  }, [signinMutation.isError]);

  /**
   * Handle keyboard shortcuts for accessibility (Requirement 3.9)
   * - Escape key: Clear form errors
   * - Enter key: Submit form (handled by form onSubmit)
   */
  useEffect(() => {
    const handleKeyDown = (event: KeyboardEvent) => {
      // Escape key clears errors and refocuses first field
      if (event.key === 'Escape' && signinMutation.isError) {
        signinMutation.reset();
        userIdFieldRef.current?.focus();
      }
    };

    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [signinMutation]);

  /**
   * Handle form submission
   * Corresponds to COBOL PROCESS-ENTER-KEY paragraph
   * 
   * Requirements:
   * - 1.4: Invalid user handling
   * - 1.5: Incorrect password handling
   * - 1.6: JWT token generation
   * - 1.7, 1.8: Navigation based on user type
   */
  const onSubmit = async (data: SignonFormData) => {
    try {
      // Call signin mutation (corresponds to COBOL READ-USER-SEC-FILE)
      await signinMutation.mutateAsync(data);
      
      // On success, navigate to dashboard (corresponds to COBOL XCTL COMEN01C)
      // The useSignin hook already handles storing the token and updating auth state
      navigate('/dashboard');
    } catch (error) {
      // Error is already handled by the mutation's onError callback
      // and displayed in the Alert component below
      console.error('Sign-in failed:', error);
    }
  };

  return (
    <>
      {/* Skip to main content link for keyboard navigation (Requirement 3.9) */}
      <Box
        component="a"
        href="#signin-form"
        sx={{
          position: 'absolute',
          left: '-10000px',
          top: 'auto',
          width: '1px',
          height: '1px',
          overflow: 'hidden',
          '&:focus': {
            position: 'fixed',
            top: 0,
            left: 0,
            width: 'auto',
            height: 'auto',
            padding: 2,
            backgroundColor: 'primary.main',
            color: 'primary.contrastText',
            zIndex: 9999,
            textDecoration: 'none',
            borderRadius: 1,
            margin: 1,
            outline: '3px solid',
            outlineColor: 'primary.dark',
            outlineOffset: '2px',
          },
        }}
      >
        跳至主要內容
      </Box>

      <Container maxWidth="sm">
        <Box
          display="flex"
          justifyContent="center"
          alignItems="center"
          minHeight="100vh"
          sx={{ py: 4 }}
          role="main"
          aria-label="登入頁面"
        >
        <Card
          sx={{
            width: '100%',
            maxWidth: 400,
            // Enhanced focus indicator for keyboard navigation (Requirement 3.9)
            '& .MuiTextField-root': {
              '& .MuiOutlinedInput-root': {
                '&.Mui-focused': {
                  '& .MuiOutlinedInput-notchedOutline': {
                    borderWidth: '3px',
                    borderColor: 'primary.main',
                  },
                },
                '&:focus-within': {
                  boxShadow: '0 0 0 3px rgba(25, 118, 210, 0.25)',
                },
              },
            },
            // Enhanced button focus indicator (Requirement 3.9)
            '& .MuiButton-root': {
              '&:focus-visible': {
                outline: '3px solid',
                outlineColor: 'primary.main',
                outlineOffset: '2px',
                boxShadow: '0 0 0 4px rgba(25, 118, 210, 0.25)',
              },
            },
          }}
          elevation={3}
          component="section"
          aria-labelledby="signin-title"
        >
          <CardContent sx={{ p: 4 }}>
            {/* Application Title - Requirement 3.9 */}
            <Typography
              id="signin-title"
              variant="h4"
              component="h1"
              gutterBottom
              align="center"
              color="primary"
              sx={{ mb: 3, fontWeight: 'bold' }}
            >
              CardDemo 系統
            </Typography>

            <Typography
              variant="subtitle1"
              align="center"
              color="text.secondary"
              sx={{ mb: 4 }}
              id="signin-description"
            >
              請輸入您的登入資訊
            </Typography>

            {/* Error Alert - Requirements 3.7, 3.9, 3.10 */}
            {signinMutation.isError && (
              <Alert
                ref={errorAlertRef}
                severity="error"
                sx={{
                  mb: 3,
                  // Enhanced focus indicator for error alert (Requirement 3.9)
                  '&:focus': {
                    outline: '3px solid',
                    outlineColor: 'error.main',
                    outlineOffset: '2px',
                  },
                }}
                role="alert"
                aria-live="assertive"
                aria-atomic="true"
                tabIndex={-1}
                onKeyDown={(e) => {
                  // Allow Escape key to dismiss error and refocus form
                  if (e.key === 'Escape') {
                    signinMutation.reset();
                    userIdFieldRef.current?.focus();
                  }
                }}
              >
                {signinMutation.error?.message || '登入失敗，請重試'}
                <Box
                  component="span"
                  sx={{
                    position: 'absolute',
                    left: '-10000px',
                    width: '1px',
                    height: '1px',
                    overflow: 'hidden',
                  }}
                >
                  。按 Escape 鍵關閉此訊息並返回表單
                </Box>
              </Alert>
            )}

            {/* Sign-in Form - Requirements 3.9, 3.10 */}
            <Box
              id="signin-form"
              component="form"
              onSubmit={handleSubmit(onSubmit)}
              noValidate
              aria-labelledby="signin-title"
              aria-describedby="signin-description"
            >
              {/* User ID Field - Requirements 1.2, 1.9, 3.2, 3.9, 3.10 */}
              <Controller
                name="userId"
                control={control}
                render={({ field }) => (
                  <TextField
                    {...field}
                    inputRef={userIdFieldRef}
                    fullWidth
                    label="使用者ID"
                    error={!!errors.userId}
                    helperText={errors.userId?.message}
                    margin="normal"
                    autoFocus
                    required
                    inputProps={{
                      maxLength: 8,
                      style: { textTransform: 'uppercase' },
                      'aria-label': '使用者ID輸入欄位',
                      'aria-required': 'true',
                      'aria-invalid': !!errors.userId,
                      'aria-describedby': errors.userId ? 'userId-helper-text' : 'userId-hint',
                      autoComplete: 'username',
                    }}
                    FormHelperTextProps={{
                      id: errors.userId ? 'userId-helper-text' : 'userId-hint',
                      role: errors.userId ? 'alert' : undefined,
                    }}
                    onChange={(e) => {
                      // Convert to uppercase automatically
                      const upperValue = e.target.value.toUpperCase();
                      field.onChange(upperValue);
                    }}
                    disabled={isSubmitting || signinMutation.isPending}
                  />
                )}
              />

              {/* Password Field - Requirements 1.3, 1.10, 3.2, 3.9, 3.10 */}
              <Controller
                name="password"
                control={control}
                render={({ field }) => (
                  <TextField
                    {...field}
                    fullWidth
                    label="密碼"
                    type="password"
                    error={!!errors.password}
                    helperText={errors.password?.message}
                    margin="normal"
                    required
                    inputProps={{
                      maxLength: 8,
                      'aria-label': '密碼輸入欄位',
                      'aria-required': 'true',
                      'aria-invalid': !!errors.password,
                      'aria-describedby': errors.password ? 'password-helper-text' : 'password-hint',
                      autoComplete: 'current-password',
                    }}
                    FormHelperTextProps={{
                      id: errors.password ? 'password-helper-text' : 'password-hint',
                      role: errors.password ? 'alert' : undefined,
                    }}
                    disabled={isSubmitting || signinMutation.isPending}
                  />
                )}
              />

              {/* Submit Button - Requirements 3.3, 3.4, 3.9, 3.10 */}
              <Button
                type="submit"
                fullWidth
                variant="contained"
                size="large"
                disabled={isSubmitting || signinMutation.isPending}
                sx={{
                  mt: 3,
                  mb: 2,
                  height: 48,
                }}
                aria-label={signinMutation.isPending ? '登入處理中' : '提交登入表單'}
                aria-busy={signinMutation.isPending}
              >
                {signinMutation.isPending ? (
                  <Box display="flex" alignItems="center" gap={1}>
                    <CircularProgress 
                      size={20} 
                      color="inherit"
                      aria-label="載入中"
                    />
                    <span>登入中...</span>
                  </Box>
                ) : (
                  '登入'
                )}
              </Button>
            </Box>

            {/* Additional Information - Requirement 3.9 */}
            <Typography
              variant="caption"
              align="center"
              color="text.secondary"
              display="block"
              sx={{ mt: 2 }}
              id="form-instructions"
              role="note"
            >
              使用者ID和密碼最多8個字元
            </Typography>

            {/* Screen reader only instructions - Requirement 3.9 */}
            <Box
              component="div"
              sx={{
                position: 'absolute',
                left: '-10000px',
                width: '1px',
                height: '1px',
                overflow: 'hidden',
              }}
              aria-live="polite"
              aria-atomic="true"
            >
              {signinMutation.isPending && '正在處理登入請求，請稍候'}
              {signinMutation.isSuccess && '登入成功，正在導向主控台'}
            </Box>
          </CardContent>
        </Card>
      </Box>
    </Container>
    </>
  );
};

export default SignonPage;

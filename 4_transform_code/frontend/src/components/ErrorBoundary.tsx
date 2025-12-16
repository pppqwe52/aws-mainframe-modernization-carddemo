/**
 * ErrorBoundary Component
 * 
 * A React error boundary component that catches JavaScript errors anywhere in the
 * child component tree, logs those errors, and displays a fallback UI instead of
 * the component tree that crashed.
 * 
 * Requirements: 7.4
 * 
 * Features:
 * - Catches React component errors during rendering, lifecycle methods, and constructors
 * - Displays a user-friendly error message
 * - Provides a reload button to recover from errors
 * - Logs error details to console for debugging
 * 
 * Note: Error boundaries do NOT catch errors for:
 * - Event handlers (use try-catch instead)
 * - Asynchronous code (e.g., setTimeout or requestAnimationFrame callbacks)
 * - Server-side rendering
 * - Errors thrown in the error boundary itself
 */

import { Component, ErrorInfo, ReactNode } from 'react';
import { Box, Button, Container, Paper, Typography } from '@mui/material';
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline';
import RefreshIcon from '@mui/icons-material/Refresh';

interface ErrorBoundaryProps {
  children: ReactNode;
}

interface ErrorBoundaryState {
  hasError: boolean;
  error: Error | null;
  errorInfo: ErrorInfo | null;
}

/**
 * ErrorBoundary Class Component
 * 
 * Implements React's error boundary lifecycle methods to catch and handle
 * errors in the component tree.
 * 
 * Validates: Requirements 7.4
 */
class ErrorBoundary extends Component<ErrorBoundaryProps, ErrorBoundaryState> {
  constructor(props: ErrorBoundaryProps) {
    super(props);
    this.state = {
      hasError: false,
      error: null,
      errorInfo: null,
    };
  }

  /**
   * Static lifecycle method called when an error is thrown in a descendant component
   * 
   * @param error - The error that was thrown
   * @returns New state to trigger a re-render with error UI
   */
  static getDerivedStateFromError(error: Error): Partial<ErrorBoundaryState> {
    // Update state so the next render will show the fallback UI
    return {
      hasError: true,
      error,
    };
  }

  /**
   * Lifecycle method called after an error has been thrown by a descendant component
   * 
   * Used for logging error information and performing side effects.
   * 
   * @param error - The error that was thrown
   * @param errorInfo - Object containing componentStack information
   */
  componentDidCatch(error: Error, errorInfo: ErrorInfo): void {
    // Log error details to console for debugging
    console.error('ErrorBoundary caught an error:', error);
    console.error('Error Info:', errorInfo);
    
    // Store error info in state for display (optional, for debugging)
    this.setState({
      errorInfo,
    });

    // In production, you might want to send error to an error reporting service
    // Example: Sentry.captureException(error, { extra: errorInfo });
  }

  /**
   * Handle reload button click
   * 
   * Reloads the entire page to recover from the error state.
   */
  handleReload = (): void => {
    window.location.reload();
  };

  /**
   * Handle reset button click
   * 
   * Resets the error boundary state to try rendering the children again
   * without a full page reload.
   */
  handleReset = (): void => {
    this.setState({
      hasError: false,
      error: null,
      errorInfo: null,
    });
  };

  render(): ReactNode {
    if (this.state.hasError) {
      // Render fallback UI when an error has been caught
      return (
        <Container maxWidth="md">
          <Box
            display="flex"
            justifyContent="center"
            alignItems="center"
            minHeight="100vh"
            py={4}
          >
            <Paper
              elevation={3}
              sx={{
                p: 4,
                textAlign: 'center',
                width: '100%',
                maxWidth: 600,
              }}
            >
              {/* Error Icon */}
              <ErrorOutlineIcon
                color="error"
                sx={{
                  fontSize: 80,
                  mb: 2,
                }}
              />

              {/* Error Title */}
              <Typography
                variant="h4"
                component="h1"
                gutterBottom
                color="error"
              >
                發生錯誤
              </Typography>

              {/* Error Description */}
              <Typography
                variant="body1"
                color="text.secondary"
                paragraph
                sx={{ mb: 3 }}
              >
                很抱歉，應用程式遇到了一個錯誤。請嘗試重新載入頁面。
                如果問題持續發生，請聯繫系統管理員。
              </Typography>

              {/* Error Details (only in development) */}
              {import.meta.env.DEV && this.state.error && (
                <Paper
                  variant="outlined"
                  sx={{
                    p: 2,
                    mb: 3,
                    textAlign: 'left',
                    backgroundColor: 'grey.50',
                    maxHeight: 200,
                    overflow: 'auto',
                  }}
                >
                  <Typography
                    variant="caption"
                    component="pre"
                    sx={{
                      fontFamily: 'monospace',
                      fontSize: '0.75rem',
                      whiteSpace: 'pre-wrap',
                      wordBreak: 'break-word',
                      margin: 0,
                    }}
                  >
                    {this.state.error.toString()}
                    {this.state.errorInfo && (
                      <>
                        {'\n\n'}
                        {this.state.errorInfo.componentStack}
                      </>
                    )}
                  </Typography>
                </Paper>
              )}

              {/* Action Buttons */}
              <Box
                display="flex"
                gap={2}
                justifyContent="center"
                flexWrap="wrap"
              >
                <Button
                  variant="contained"
                  color="primary"
                  size="large"
                  startIcon={<RefreshIcon />}
                  onClick={this.handleReload}
                >
                  重新載入頁面
                </Button>

                {import.meta.env.DEV && (
                  <Button
                    variant="outlined"
                    color="primary"
                    size="large"
                    onClick={this.handleReset}
                  >
                    重試
                  </Button>
                )}
              </Box>
            </Paper>
          </Box>
        </Container>
      );
    }

    // When there's no error, render children normally
    return this.props.children;
  }
}

export default ErrorBoundary;

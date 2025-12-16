/**
 * ErrorTestPage Component (Development Only)
 * 
 * This page is for testing error handling mechanisms.
 * It should NOT be included in production builds.
 * 
 * Features:
 * - Test ErrorBoundary by throwing React errors
 * - Test API error handling (401, 403, 500, timeout)
 * - Test Toast notifications
 */

import React, { useState } from 'react';
import {
  Box,
  Button,
  Container,
  Paper,
  Typography,
  Stack,
  Divider,
} from '@mui/material';
import { toast } from '../utils/toast';
import apiClient from '../services/apiClient';

/**
 * Component that throws an error when rendered
 */
const ErrorComponent: React.FC = () => {
  throw new Error('測試 ErrorBoundary：這是一個故意拋出的錯誤');
};

/**
 * ErrorTestPage Component
 * 
 * Provides buttons to test various error scenarios.
 * Only available in development mode.
 */
const ErrorTestPage: React.FC = () => {
  const [showErrorComponent, setShowErrorComponent] = useState(false);

  /**
   * Test throwing a React error
   */
  const testReactError = () => {
    setShowErrorComponent(true);
  };

  /**
   * Test 401 Unauthorized error
   */
  const test401Error = async () => {
    try {
      // Set an invalid token to trigger 401
      localStorage.setItem('auth-token', 'invalid-token');
      await apiClient.get('/menu/options');
    } catch (error) {
      console.log('401 error caught:', error);
    }
  };

  /**
   * Test 403 Forbidden error
   */
  const test403Error = async () => {
    try {
      await apiClient.get('/admin/restricted');
    } catch (error) {
      console.log('403 error caught:', error);
    }
  };

  /**
   * Test 500 Server error
   */
  const test500Error = async () => {
    try {
      await apiClient.get('/test/server-error');
    } catch (error) {
      console.log('500 error caught:', error);
    }
  };

  /**
   * Test timeout error
   */
  const testTimeoutError = async () => {
    try {
      // Create a request with very short timeout
      await apiClient.get('/test/slow-endpoint', { timeout: 1 });
    } catch (error) {
      console.log('Timeout error caught:', error);
    }
  };

  /**
   * Test toast notifications
   */
  const testToastSuccess = () => {
    toast.success('這是成功訊息');
  };

  const testToastError = () => {
    toast.error('這是錯誤訊息');
  };

  const testToastWarning = () => {
    toast.warning('這是警告訊息');
  };

  const testToastInfo = () => {
    toast.info('這是資訊訊息');
  };

  // If error component should be shown, render it (will trigger ErrorBoundary)
  if (showErrorComponent) {
    return <ErrorComponent />;
  }

  return (
    <Container maxWidth="md">
      <Box py={4}>
        <Paper elevation={3} sx={{ p: 4 }}>
          <Typography variant="h4" gutterBottom color="error">
            ⚠️ 錯誤處理測試頁面（僅開發環境）
          </Typography>

          <Typography variant="body2" color="text.secondary" paragraph>
            此頁面用於測試應用程式的錯誤處理機制。請勿在生產環境中使用。
          </Typography>

          <Divider sx={{ my: 3 }} />

          {/* React Error Tests */}
          <Typography variant="h6" gutterBottom>
            1. React 錯誤邊界測試
          </Typography>
          <Typography variant="body2" color="text.secondary" paragraph>
            測試 ErrorBoundary 是否能捕獲 React 元件錯誤
          </Typography>
          <Stack spacing={2} sx={{ mb: 4 }}>
            <Button
              variant="contained"
              color="error"
              onClick={testReactError}
              fullWidth
            >
              拋出 React 錯誤
            </Button>
          </Stack>

          <Divider sx={{ my: 3 }} />

          {/* API Error Tests */}
          <Typography variant="h6" gutterBottom>
            2. API 錯誤處理測試
          </Typography>
          <Typography variant="body2" color="text.secondary" paragraph>
            測試 API 攔截器是否能正確處理各種 HTTP 錯誤
          </Typography>
          <Stack spacing={2} sx={{ mb: 4 }}>
            <Button
              variant="outlined"
              color="warning"
              onClick={test401Error}
              fullWidth
            >
              測試 401 未授權錯誤
            </Button>
            <Button
              variant="outlined"
              color="warning"
              onClick={test403Error}
              fullWidth
            >
              測試 403 禁止存取錯誤
            </Button>
            <Button
              variant="outlined"
              color="warning"
              onClick={test500Error}
              fullWidth
            >
              測試 500 伺服器錯誤
            </Button>
            <Button
              variant="outlined"
              color="warning"
              onClick={testTimeoutError}
              fullWidth
            >
              測試網路逾時錯誤
            </Button>
          </Stack>

          <Divider sx={{ my: 3 }} />

          {/* Toast Tests */}
          <Typography variant="h6" gutterBottom>
            3. Toast 通知測試
          </Typography>
          <Typography variant="body2" color="text.secondary" paragraph>
            測試 Toast 通知系統的各種訊息類型
          </Typography>
          <Stack spacing={2}>
            <Button
              variant="outlined"
              color="success"
              onClick={testToastSuccess}
              fullWidth
            >
              顯示成功訊息
            </Button>
            <Button
              variant="outlined"
              color="error"
              onClick={testToastError}
              fullWidth
            >
              顯示錯誤訊息
            </Button>
            <Button
              variant="outlined"
              color="warning"
              onClick={testToastWarning}
              fullWidth
            >
              顯示警告訊息
            </Button>
            <Button
              variant="outlined"
              color="info"
              onClick={testToastInfo}
              fullWidth
            >
              顯示資訊訊息
            </Button>
          </Stack>
        </Paper>
      </Box>
    </Container>
  );
};

export default ErrorTestPage;

/**
 * Axios API Client Configuration
 * 
 * This module configures the Axios HTTP client with:
 * - Base URL configuration from environment variables
 * - Request timeout settings
 * - Request interceptor for automatic JWT token injection
 * - Response interceptor for handling HTTP errors (401, 403, 500, timeout)
 * 
 * Requirements: 7.1, 7.2, 7.3, 7.4, 7.5
 */

import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import { toast } from '../utils/toast';

/**
 * Create Axios instance with base configuration
 * 
 * Note: baseURL is empty because Vite proxy handles the /api prefix
 * and the backend already has context-path: /api configured.
 * So requests to /api/auth/signin go through Vite proxy to http://localhost:8080/api/auth/signin
 */
const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 10000, // 10 seconds timeout
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * Request Interceptor
 * 
 * Automatically injects JWT token from localStorage into Authorization header
 * for all outgoing requests.
 * 
 * Property 18: HTTP 攔截器 Token 注入
 * Validates: Requirements 7.1
 */
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Retrieve JWT token from localStorage
    const token = localStorage.getItem('auth-token');
    
    // If token exists, add it to Authorization header
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    
    return config;
  },
  (error: AxiosError) => {
    // Handle request errors
    return Promise.reject(error);
  }
);

/**
 * Response Interceptor
 * 
 * Handles various HTTP error responses:
 * - 401 Unauthorized: Clear auth and redirect to signin
 * - 403 Forbidden: Show permission denied message
 * - 500 Server Error: Show server error message
 * - Network Timeout: Show timeout message
 * 
 * Property 19: 401 錯誤處理
 * Property 20: HTTP 錯誤狀態處理
 * Validates: Requirements 7.2, 7.3, 7.4, 7.5
 */
apiClient.interceptors.response.use(
  (response) => {
    // Pass through successful responses
    return response;
  },
  (error: AxiosError) => {
    // Handle different types of errors
    
    // Check if error has a response (HTTP error)
    if (error.response) {
      const status = error.response.status;
      const errorMessage = (error.response.data as any)?.message;

      switch (status) {
        case 401:
          // Handle 401 Unauthorized errors
          // Property 19: 401 錯誤處理
          // Validates: Requirements 7.2
          
          // Clear authentication token
          localStorage.removeItem('auth-token');
          
          // Show error message
          toast.error('登入已過期，請重新登入');
          
          // Redirect to sign-in page
          // Only redirect if not already on sign-in page to avoid infinite loops
          if (window.location.pathname !== '/signin') {
            window.location.href = '/signin';
          }
          break;

        case 403:
          // Handle 403 Forbidden errors
          // Property 20: HTTP 錯誤狀態處理
          // Validates: Requirements 7.3
          toast.error(errorMessage || '權限不足，無法存取此資源');
          break;

        case 500:
        case 502:
        case 503:
        case 504:
          // Handle 5xx Server errors
          // Property 20: HTTP 錯誤狀態處理
          // Validates: Requirements 7.4
          toast.error(errorMessage || '伺服器錯誤，請稍後再試');
          break;

        default:
          // Handle other HTTP errors
          if (errorMessage) {
            toast.error(errorMessage);
          }
          break;
      }
    } else if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
      // Handle timeout errors
      // Validates: Requirements 7.5
      toast.error('請求逾時，請檢查網路連線後重試');
    } else if (error.message === 'Network Error') {
      // Handle network errors
      // Validates: Requirements 7.5
      toast.error('網路連線失敗，請檢查您的網路連線');
    } else {
      // Handle other errors
      toast.error('發生未預期的錯誤，請稍後再試');
    }
    
    // Reject the promise with the error for further handling
    return Promise.reject(error);
  }
);

export default apiClient;

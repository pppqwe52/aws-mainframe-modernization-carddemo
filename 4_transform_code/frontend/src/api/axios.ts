import axios, { AxiosError, AxiosInstance, InternalAxiosRequestConfig, AxiosResponse } from 'axios';
import { ElMessage } from 'element-plus';

// Create axios instance with base configuration
const apiClient: AxiosInstance = axios.create({
  baseURL: '/api', // Hardcoded to ensure correct path through Nginx proxy
  timeout: 30000, // 30 seconds
  withCredentials: true, // Enable sending cookies for JWT authentication
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Add any custom headers here if needed
    // For example, you could add a trace ID for logging
    const traceId = `trace-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
    config.headers['X-Trace-Id'] = traceId;

    return config;
  },
  (error: AxiosError) => {
    // Handle request errors
    console.error('Request error:', error);
    return Promise.reject(error);
  }
);

// Response interceptor
apiClient.interceptors.response.use(
  (response: AxiosResponse) => {
    // Return successful responses as-is
    return response;
  },
  (error: AxiosError) => {
    // Handle response errors
    if (error.response) {
      const status = error.response.status;
      const data = error.response.data as any;

      switch (status) {
        case 401:
          // Unauthorized - redirect to login
          ElMessage.error('您的登入已過期，請重新登入');
          // Clear any stored auth state
          localStorage.removeItem('user');
          // Redirect to login page
          window.location.href = '/login';
          break;

        case 403:
          // Forbidden - user doesn't have permission
          ElMessage.error('您沒有權限執行此操作');
          break;

        case 404:
          // Not found
          ElMessage.error('請求的資源不存在');
          break;

        case 422:
          // Validation error
          if (data?.message) {
            ElMessage.error(data.message);
          } else {
            ElMessage.error('資料驗證失敗');
          }
          break;

        case 429:
          // Rate limit exceeded
          ElMessage.error('請求過於頻繁，請稍後再試');
          break;

        case 500:
        case 502:
        case 503:
        case 504:
          // Server errors
          ElMessage.error('伺服器錯誤，請稍後再試');
          break;

        default:
          // Other errors
          if (data?.message) {
            ElMessage.error(data.message);
          } else {
            ElMessage.error('發生未知錯誤');
          }
      }
    } else if (error.request) {
      // Request was made but no response received
      ElMessage.error('無法連接到伺服器，請檢查網路連線');
    } else {
      // Something else happened
      ElMessage.error('請求失敗：' + error.message);
    }

    return Promise.reject(error);
  }
);

export default apiClient;

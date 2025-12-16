/**
 * Toast Notification Utility
 * 
 * Provides a simple interface for displaying toast notifications throughout the application.
 * Uses a custom event system to trigger Material-UI Snackbar notifications.
 * 
 * This utility allows any part of the application (including non-React code like
 * Axios interceptors) to display toast notifications.
 * 
 * Requirements: 7.3, 7.4, 7.5
 */

export type ToastSeverity = 'success' | 'info' | 'warning' | 'error';

export interface ToastMessage {
  message: string;
  severity: ToastSeverity;
  duration?: number;
}

/**
 * Custom event name for toast notifications
 */
const TOAST_EVENT = 'app:toast';

/**
 * Display a toast notification
 * 
 * @param message - The message to display
 * @param severity - The severity level (success, info, warning, error)
 * @param duration - Optional duration in milliseconds (default: 6000)
 * 
 * @example
 * ```typescript
 * toast.error('登入失敗');
 * toast.success('操作成功', 3000);
 * toast.warning('請注意');
 * toast.info('提示訊息');
 * ```
 */
const showToast = (
  message: string,
  severity: ToastSeverity = 'info',
  duration: number = 6000
): void => {
  const event = new CustomEvent<ToastMessage>(TOAST_EVENT, {
    detail: {
      message,
      severity,
      duration,
    },
  });
  window.dispatchEvent(event);
};

/**
 * Toast utility object with convenience methods
 */
export const toast = {
  /**
   * Display a success toast
   */
  success: (message: string, duration?: number) => {
    showToast(message, 'success', duration);
  },

  /**
   * Display an error toast
   */
  error: (message: string, duration?: number) => {
    showToast(message, 'error', duration);
  },

  /**
   * Display a warning toast
   */
  warning: (message: string, duration?: number) => {
    showToast(message, 'warning', duration);
  },

  /**
   * Display an info toast
   */
  info: (message: string, duration?: number) => {
    showToast(message, 'info', duration);
  },
};

/**
 * Hook for listening to toast events
 * 
 * @param callback - Function to call when a toast event is triggered
 * @returns Cleanup function to remove the event listener
 * 
 * @example
 * ```typescript
 * useEffect(() => {
 *   return onToast((toastMessage) => {
 *     setToastState(toastMessage);
 *   });
 * }, []);
 * ```
 */
export const onToast = (callback: (toast: ToastMessage) => void): (() => void) => {
  const handler = (event: Event) => {
    const customEvent = event as CustomEvent<ToastMessage>;
    callback(customEvent.detail);
  };

  window.addEventListener(TOAST_EVENT, handler);

  // Return cleanup function
  return () => {
    window.removeEventListener(TOAST_EVENT, handler);
  };
};

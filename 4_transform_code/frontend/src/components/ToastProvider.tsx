/**
 * ToastProvider Component
 * 
 * A global toast notification provider that listens for toast events
 * and displays them using Material-UI Snackbar.
 * 
 * This component should be placed at the root of the application to
 * enable toast notifications from anywhere in the app.
 * 
 * Requirements: 7.3, 7.4, 7.5
 */

import React, { useState, useEffect } from 'react';
import { Snackbar, Alert, AlertColor } from '@mui/material';
import { onToast, ToastMessage } from '../utils/toast';

/**
 * ToastProvider Component
 * 
 * Provides a global toast notification system for the application.
 * Listens for toast events and displays them using Material-UI Snackbar.
 * 
 * Validates: Requirements 7.3, 7.4, 7.5
 * 
 * @param children - Child components to render
 * @returns ToastProvider component with children
 */
const ToastProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [open, setOpen] = useState(false);
  const [message, setMessage] = useState('');
  const [severity, setSeverity] = useState<AlertColor>('info');
  const [duration, setDuration] = useState(6000);

  useEffect(() => {
    // Listen for toast events
    const unsubscribe = onToast((toast: ToastMessage) => {
      setMessage(toast.message);
      setSeverity(toast.severity as AlertColor);
      setDuration(toast.duration || 6000);
      setOpen(true);
    });

    // Cleanup listener on unmount
    return unsubscribe;
  }, []);

  /**
   * Handle closing the snackbar
   */
  const handleClose = (_event?: React.SyntheticEvent | Event, reason?: string) => {
    // Don't close if user clicked away
    if (reason === 'clickaway') {
      return;
    }
    setOpen(false);
  };

  return (
    <>
      {children}
      <Snackbar
        open={open}
        autoHideDuration={duration}
        onClose={handleClose}
        anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
      >
        <Alert
          onClose={handleClose}
          severity={severity}
          variant="filled"
          sx={{ width: '100%' }}
          elevation={6}
        >
          {message}
        </Alert>
      </Snackbar>
    </>
  );
};

export default ToastProvider;

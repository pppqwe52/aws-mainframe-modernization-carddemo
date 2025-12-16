/**
 * DashboardPage Component
 * 
 * Main menu/dashboard page corresponding to COBOL program COMEN01C (CM00 transaction).
 * Displays menu options filtered by user permissions and handles navigation.
 * 
 * Requirements: 4.1, 4.2, 4.5, 4.7, 4.9
 * 
 * Features:
 * - Displays user information (name and type)
 * - Shows menu options filtered by user permissions
 * - Handles menu option clicks and navigation
 * - Shows "Coming Soon" message for unavailable options
 * - Responsive layout with Material-UI
 * 
 * Properties validated:
 * - Property 13: 選單權限過濾 (Menu permission filtering)
 * - Property 14: 選單導航正確性 (Menu navigation correctness)
 */

import React, { useState } from 'react';
import {
  Box,
  Typography,
  List,
  ListItem,
  ListItemButton,
  ListItemText,
  Paper,
  Alert,
  CircularProgress,
  Chip,
  Snackbar,
  Divider,
} from '@mui/material';
import {
  ChevronRight as ChevronRightIcon,
  Lock as LockIcon,
  Schedule as ScheduleIcon,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/stores/authStore';
import { useMenuOptions } from '@/hooks/useMenu';
import { AppLayout } from '@/components/layout/AppLayout';
import type { MenuOption } from '@/types/menu';

/**
 * DashboardPage Component
 * 
 * Main dashboard/menu page that displays available menu options
 * based on the authenticated user's permissions.
 * 
 * Corresponds to COBOL program COMEN01C (CM00 transaction).
 * 
 * Property 13: 選單權限過濾
 * - Admin users see all menu options
 * - Regular users only see options marked with 'U' permission
 * 
 * Property 14: 選單導航正確性
 * - Available options navigate to their routes
 * - Unavailable options show "Coming Soon" message
 * 
 * @example
 * ```tsx
 * <Route path="/dashboard" element={<DashboardPage />} />
 * ```
 */
export const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const { data: menuOptions, isLoading, error } = useMenuOptions();
  
  // State for "Coming Soon" snackbar
  const [snackbarOpen, setSnackbarOpen] = useState(false);
  const [snackbarMessage, setSnackbarMessage] = useState('');

  /**
   * Handle menu option click
   * 
   * Property 14: 選單導航正確性
   * Validates: Requirements 4.5, 4.7
   * 
   * @param option - Menu option that was clicked
   */
  const handleMenuClick = (option: MenuOption) => {
    if (!option.isAvailable) {
      // Show "Coming Soon" message for unavailable options
      setSnackbarMessage(`「${option.name}」功能即將推出`);
      setSnackbarOpen(true);
      return;
    }

    // Navigate to the option's route
    navigate(option.route);
  };

  /**
   * Close snackbar
   */
  const handleSnackbarClose = () => {
    setSnackbarOpen(false);
  };

  /**
   * Get user type display text
   */
  const getUserTypeText = (userType: 'A' | 'U'): string => {
    return userType === 'A' ? '管理員' : '一般使用者';
  };

  /**
   * Get user type color
   */
  const getUserTypeColor = (userType: 'A' | 'U'): 'error' | 'primary' => {
    return userType === 'A' ? 'error' : 'primary';
  };

  return (
    <AppLayout title="CardDemo 系統">
      <Box>
        {/* Page Header */}
        <Box sx={{ mb: 4 }}>
          <Typography variant="h4" component="h1" gutterBottom fontWeight={600}>
            主選單
          </Typography>
          
          {/* User Information */}
          {user && (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mt: 2 }}>
              <Typography variant="subtitle1" color="text.secondary">
                歡迎,
              </Typography>
              <Typography variant="subtitle1" fontWeight={600}>
                {user.userName}
              </Typography>
              <Chip
                label={getUserTypeText(user.userType)}
                color={getUserTypeColor(user.userType)}
                size="small"
                sx={{ fontWeight: 600 }}
              />
            </Box>
          )}
        </Box>

        {/* Loading State */}
        {isLoading && (
          <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
            <CircularProgress />
          </Box>
        )}

        {/* Error State */}
        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            載入選單失敗，請稍後再試
          </Alert>
        )}

        {/* Menu Options List */}
        {!isLoading && !error && menuOptions && (
          <Paper elevation={2}>
            <List sx={{ py: 0 }}>
              {menuOptions.map((option, index) => (
                <React.Fragment key={option.number}>
                  {index > 0 && <Divider />}
                  <ListItem disablePadding>
                    <ListItemButton
                      onClick={() => handleMenuClick(option)}
                      disabled={!option.isAvailable}
                      sx={{
                        py: 2,
                        px: 3,
                        '&:hover': {
                          backgroundColor: 'action.hover',
                        },
                        '&.Mui-disabled': {
                          opacity: 0.6,
                        },
                      }}
                      aria-label={`${option.name}${!option.isAvailable ? ' (即將推出)' : ''}`}
                    >
                      {/* Option Number */}
                      <Box
                        sx={{
                          minWidth: 40,
                          height: 40,
                          borderRadius: '50%',
                          backgroundColor: option.isAvailable 
                            ? 'primary.main' 
                            : 'action.disabledBackground',
                          color: option.isAvailable 
                            ? 'primary.contrastText' 
                            : 'text.disabled',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          fontWeight: 600,
                          mr: 2,
                        }}
                      >
                        {option.number}
                      </Box>

                      {/* Option Details */}
                      <ListItemText
                        primary={
                          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                            <Typography variant="body1" fontWeight={500}>
                              {option.name}
                            </Typography>
                            {!option.isAvailable && (
                              <Chip
                                icon={<ScheduleIcon />}
                                label="即將推出"
                                size="small"
                                color="default"
                                variant="outlined"
                              />
                            )}
                            {option.requiredUserType === 'A' && (
                              <Chip
                                icon={<LockIcon />}
                                label="管理員"
                                size="small"
                                color="error"
                                variant="outlined"
                              />
                            )}
                          </Box>
                        }
                        secondary={
                          <Typography variant="caption" color="text.secondary">
                            程式: {option.programName}
                          </Typography>
                        }
                      />

                      {/* Navigation Arrow */}
                      {option.isAvailable && (
                        <ChevronRightIcon color="action" />
                      )}
                    </ListItemButton>
                  </ListItem>
                </React.Fragment>
              ))}
            </List>
          </Paper>
        )}

        {/* Empty State */}
        {!isLoading && !error && menuOptions && menuOptions.length === 0 && (
          <Paper elevation={2} sx={{ p: 4, textAlign: 'center' }}>
            <Typography variant="body1" color="text.secondary">
              目前沒有可用的選單選項
            </Typography>
          </Paper>
        )}

        {/* Help Text */}
        <Box sx={{ mt: 4 }}>
          <Alert severity="info" variant="outlined">
            <Typography variant="body2">
              <strong>提示：</strong>
              {user?.userType === 'A' 
                ? '您是管理員，可以存取所有功能選項。'
                : '您是一般使用者，只能存取標準功能選項。'}
            </Typography>
          </Alert>
        </Box>
      </Box>

      {/* Coming Soon Snackbar */}
      <Snackbar
        open={snackbarOpen}
        autoHideDuration={3000}
        onClose={handleSnackbarClose}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert 
          onClose={handleSnackbarClose} 
          severity="info" 
          sx={{ width: '100%' }}
          variant="filled"
        >
          {snackbarMessage}
        </Alert>
      </Snackbar>
    </AppLayout>
  );
};

export default DashboardPage;

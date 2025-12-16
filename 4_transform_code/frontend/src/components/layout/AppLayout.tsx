/**
 * AppLayout Component
 * 
 * Main application layout component that wraps authenticated pages.
 * Provides consistent header with user information, date/time, and logout functionality.
 * 
 * Requirements: 4.6, 4.9
 * 
 * Features:
 * - Displays current date and time
 * - Shows authenticated user information (name and type)
 * - Provides logout button
 * - Responsive layout with Material-UI
 * 
 * Properties validated:
 * - Property 8: 認證狀態清除 (Authentication state clearing on logout)
 */

import React, { useState, useEffect } from 'react';
import {
  AppBar,
  Box,
  Button,
  Container,
  Toolbar,
  Typography,
  IconButton,
  Menu,
  MenuItem,
  Divider,
} from '@mui/material';
import {
  Logout as LogoutIcon,
  AccountCircle as AccountCircleIcon,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/stores/authStore';

interface AppLayoutProps {
  /** Child components to render in the main content area */
  children: React.ReactNode;
  
  /** Optional title to display in the header (defaults to "CardDemo 系統") */
  title?: string;
}

/**
 * AppLayout Component
 * 
 * Provides the main application layout with header and content area.
 * The header displays:
 * - Application title
 * - Current date and time (updates every second)
 * - User information (name and type)
 * - Logout button
 * 
 * @example
 * ```tsx
 * <AppLayout title="主選單">
 *   <DashboardPage />
 * </AppLayout>
 * ```
 */
export const AppLayout: React.FC<AppLayoutProps> = ({ 
  children, 
  title = 'CardDemo 系統' 
}) => {
  const navigate = useNavigate();
  const { user, signout } = useAuthStore();
  
  // State for current date/time
  const [currentDateTime, setCurrentDateTime] = useState(new Date());
  
  // State for user menu
  const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
  const isMenuOpen = Boolean(anchorEl);

  // Update date/time every second
  useEffect(() => {
    const timer = setInterval(() => {
      setCurrentDateTime(new Date());
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  /**
   * Format date as YYYY-MM-DD
   */
  const formatDate = (date: Date): string => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  };

  /**
   * Format time as HH:MM:SS
   */
  const formatTime = (date: Date): string => {
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${hours}:${minutes}:${seconds}`;
  };

  /**
   * Get user type display text
   */
  const getUserTypeText = (userType: 'A' | 'U'): string => {
    return userType === 'A' ? '管理員' : '一般使用者';
  };

  /**
   * Handle user menu open
   */
  const handleMenuOpen = (event: React.MouseEvent<HTMLElement>) => {
    setAnchorEl(event.currentTarget);
  };

  /**
   * Handle user menu close
   */
  const handleMenuClose = () => {
    setAnchorEl(null);
  };

  /**
   * Handle logout
   * 
   * Property 8: 認證狀態清除
   * Validates: Requirements 2.8, 4.6
   */
  const handleLogout = () => {
    handleMenuClose();
    
    // Clear authentication state
    signout();
    
    // Navigate to signin page
    navigate('/signin');
  };

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      {/* Application Header */}
      <AppBar position="static" elevation={2}>
        <Toolbar>
          {/* Application Title */}
          <Typography
            variant="h6"
            component="div"
            sx={{ flexGrow: 0, mr: 4, fontWeight: 600 }}
          >
            {title}
          </Typography>

          {/* Date and Time Display */}
          <Box sx={{ flexGrow: 1, display: 'flex', gap: 3 }}>
            <Typography variant="body1" sx={{ display: 'flex', alignItems: 'center' }}>
              📅 {formatDate(currentDateTime)}
            </Typography>
            <Typography variant="body1" sx={{ display: 'flex', alignItems: 'center' }}>
              🕐 {formatTime(currentDateTime)}
            </Typography>
          </Box>

          {/* User Information and Logout */}
          {user && (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
              {/* User Info Button */}
              <IconButton
                size="large"
                edge="end"
                aria-label="使用者帳號"
                aria-controls={isMenuOpen ? 'user-menu' : undefined}
                aria-haspopup="true"
                aria-expanded={isMenuOpen ? 'true' : undefined}
                onClick={handleMenuOpen}
                color="inherit"
              >
                <AccountCircleIcon />
              </IconButton>

              {/* User Menu */}
              <Menu
                id="user-menu"
                anchorEl={anchorEl}
                open={isMenuOpen}
                onClose={handleMenuClose}
                MenuListProps={{
                  'aria-labelledby': 'user-button',
                }}
                transformOrigin={{ horizontal: 'right', vertical: 'top' }}
                anchorOrigin={{ horizontal: 'right', vertical: 'bottom' }}
              >
                <MenuItem disabled>
                  <Box>
                    <Typography variant="body2" color="text.secondary">
                      使用者ID
                    </Typography>
                    <Typography variant="body1" fontWeight={600}>
                      {user.userId}
                    </Typography>
                  </Box>
                </MenuItem>
                <MenuItem disabled>
                  <Box>
                    <Typography variant="body2" color="text.secondary">
                      使用者名稱
                    </Typography>
                    <Typography variant="body1" fontWeight={600}>
                      {user.userName}
                    </Typography>
                  </Box>
                </MenuItem>
                <MenuItem disabled>
                  <Box>
                    <Typography variant="body2" color="text.secondary">
                      使用者類型
                    </Typography>
                    <Typography variant="body1" fontWeight={600}>
                      {getUserTypeText(user.userType)}
                    </Typography>
                  </Box>
                </MenuItem>
                <Divider />
                <MenuItem onClick={handleLogout}>
                  <LogoutIcon sx={{ mr: 1 }} fontSize="small" />
                  登出
                </MenuItem>
              </Menu>

              {/* Quick Logout Button (Desktop) */}
              <Button
                color="inherit"
                startIcon={<LogoutIcon />}
                onClick={handleLogout}
                sx={{ 
                  display: { xs: 'none', sm: 'flex' },
                  ml: 1 
                }}
                aria-label="登出"
              >
                登出
              </Button>
            </Box>
          )}
        </Toolbar>
      </AppBar>

      {/* Main Content Area */}
      <Container
        component="main"
        maxWidth="lg"
        sx={{
          flexGrow: 1,
          py: 4,
          display: 'flex',
          flexDirection: 'column',
        }}
      >
        {children}
      </Container>

      {/* Footer (Optional) */}
      <Box
        component="footer"
        sx={{
          py: 2,
          px: 2,
          mt: 'auto',
          backgroundColor: (theme) =>
            theme.palette.mode === 'light'
              ? theme.palette.grey[200]
              : theme.palette.grey[800],
        }}
      >
        <Container maxWidth="lg">
          <Typography variant="body2" color="text.secondary" align="center">
            © 2025 CardDemo 系統 - 現代化版本
          </Typography>
        </Container>
      </Box>
    </Box>
  );
};

export default AppLayout;

import { createTheme } from '@mui/material/styles';
import { designTokens } from './designTokens';

/**
 * Material-UI Theme Configuration
 * 整合 Figma Design Tokens 到 MUI 主題
 * 對應 Requirements 6.5, 6.6
 * 
 * WCAG 2.1 AA Compliance:
 * - Minimum contrast ratio 4.5:1 for normal text
 * - Minimum contrast ratio 3:1 for large text
 * - All color combinations tested for accessibility
 */
export const muiTheme = createTheme({
  // Palette Configuration - 色彩系統
  palette: {
    mode: 'light',
    primary: {
      main: designTokens.colors.primary.main,
      light: designTokens.colors.primary.light,
      dark: designTokens.colors.primary.dark,
      contrastText: designTokens.colors.primary.contrastText,
      // Extended palette for more granular control
      50: designTokens.colors.primary[50],
      100: designTokens.colors.primary[100],
      200: designTokens.colors.primary[200],
      300: designTokens.colors.primary[300],
      400: designTokens.colors.primary[400],
      500: designTokens.colors.primary[500],
      600: designTokens.colors.primary[600],
      700: designTokens.colors.primary[700],
      800: designTokens.colors.primary[800],
      900: designTokens.colors.primary[900],
    },
    secondary: {
      main: designTokens.colors.secondary.main,
      light: designTokens.colors.secondary.light,
      dark: designTokens.colors.secondary.dark,
      contrastText: designTokens.colors.secondary.contrastText,
    },
    success: {
      main: designTokens.colors.semantic.success.main,
      light: designTokens.colors.semantic.success.light,
      dark: designTokens.colors.semantic.success.dark,
      contrastText: designTokens.colors.semantic.success.contrastText,
    },
    warning: {
      main: designTokens.colors.semantic.warning.main,
      light: designTokens.colors.semantic.warning.light,
      dark: designTokens.colors.semantic.warning.dark,
      contrastText: designTokens.colors.semantic.warning.contrastText,
    },
    error: {
      main: designTokens.colors.semantic.error.main,
      light: designTokens.colors.semantic.error.light,
      dark: designTokens.colors.semantic.error.dark,
      contrastText: designTokens.colors.semantic.error.contrastText,
    },
    info: {
      main: designTokens.colors.semantic.info.main,
      light: designTokens.colors.semantic.info.light,
      dark: designTokens.colors.semantic.info.dark,
      contrastText: designTokens.colors.semantic.info.contrastText,
    },
    text: {
      primary: designTokens.colors.text.primary,
      secondary: designTokens.colors.text.secondary,
      disabled: designTokens.colors.text.disabled,
    },
    background: {
      default: designTokens.colors.background.default,
      paper: designTokens.colors.background.paper,
    },
    divider: designTokens.colors.divider,
    grey: designTokens.colors.neutral,
  },

  // Typography Configuration - 字體系統
  typography: {
    fontFamily: designTokens.typography.fontFamily.base,
    fontSize: 16,
    fontWeightLight: designTokens.typography.fontWeight.light,
    fontWeightRegular: designTokens.typography.fontWeight.regular,
    fontWeightMedium: designTokens.typography.fontWeight.medium,
    fontWeightBold: designTokens.typography.fontWeight.bold,
    h1: {
      fontSize: designTokens.typography.fontSize['5xl'],
      fontWeight: designTokens.typography.fontWeight.bold,
      lineHeight: designTokens.typography.lineHeight.tight,
      letterSpacing: designTokens.typography.letterSpacing.tight,
    },
    h2: {
      fontSize: designTokens.typography.fontSize['4xl'],
      fontWeight: designTokens.typography.fontWeight.bold,
      lineHeight: designTokens.typography.lineHeight.tight,
      letterSpacing: designTokens.typography.letterSpacing.tight,
    },
    h3: {
      fontSize: designTokens.typography.fontSize['3xl'],
      fontWeight: designTokens.typography.fontWeight.semibold,
      lineHeight: designTokens.typography.lineHeight.tight,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    h4: {
      fontSize: designTokens.typography.fontSize['2xl'],
      fontWeight: designTokens.typography.fontWeight.semibold,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    h5: {
      fontSize: designTokens.typography.fontSize.xl,
      fontWeight: designTokens.typography.fontWeight.medium,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    h6: {
      fontSize: designTokens.typography.fontSize.lg,
      fontWeight: designTokens.typography.fontWeight.medium,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    subtitle1: {
      fontSize: designTokens.typography.fontSize.base,
      fontWeight: designTokens.typography.fontWeight.medium,
      lineHeight: designTokens.typography.lineHeight.relaxed,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    subtitle2: {
      fontSize: designTokens.typography.fontSize.sm,
      fontWeight: designTokens.typography.fontWeight.medium,
      lineHeight: designTokens.typography.lineHeight.relaxed,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    body1: {
      fontSize: designTokens.typography.fontSize.base,
      fontWeight: designTokens.typography.fontWeight.regular,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    body2: {
      fontSize: designTokens.typography.fontSize.sm,
      fontWeight: designTokens.typography.fontWeight.regular,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    button: {
      fontSize: designTokens.typography.fontSize.sm,
      fontWeight: designTokens.typography.fontWeight.medium,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.wide,
      textTransform: 'none', // 不自動轉換大寫
    },
    caption: {
      fontSize: designTokens.typography.fontSize.xs,
      fontWeight: designTokens.typography.fontWeight.regular,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.normal,
    },
    overline: {
      fontSize: designTokens.typography.fontSize.xs,
      fontWeight: designTokens.typography.fontWeight.medium,
      lineHeight: designTokens.typography.lineHeight.normal,
      letterSpacing: designTokens.typography.letterSpacing.wide,
      textTransform: 'uppercase',
    },
  },

  // Spacing Configuration - 間距系統 (8px base unit)
  spacing: 8,

  // Shape Configuration - 形狀系統
  shape: {
    borderRadius: parseInt(designTokens.borderRadius.base),
  },

  // Breakpoints Configuration - 響應式斷點
  breakpoints: {
    values: {
      xs: designTokens.breakpoints.xs,
      sm: designTokens.breakpoints.sm,
      md: designTokens.breakpoints.md,
      lg: designTokens.breakpoints.lg,
      xl: designTokens.breakpoints.xl,
    },
  },

  // Z-Index Configuration
  zIndex: {
    mobileStepper: designTokens.zIndex.mobileStepper,
    speedDial: designTokens.zIndex.speedDial,
    appBar: designTokens.zIndex.appBar,
    drawer: designTokens.zIndex.drawer,
    modal: designTokens.zIndex.modal,
    snackbar: designTokens.zIndex.snackbar,
    tooltip: designTokens.zIndex.tooltip,
  },

  // Component Overrides - 元件樣式客製化
  components: {
    // Button Component
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: designTokens.borderRadius.base,
          padding: `${designTokens.spacing[1]} ${designTokens.spacing[2]}`,
          fontSize: designTokens.typography.fontSize.sm,
          fontWeight: designTokens.typography.fontWeight.medium,
          textTransform: 'none',
          boxShadow: 'none',
          '&:hover': {
            boxShadow: designTokens.shadows.sm,
          },
        },
        sizeLarge: {
          padding: `${designTokens.spacing[2]} ${designTokens.spacing[3]}`,
          fontSize: designTokens.typography.fontSize.base,
        },
        sizeSmall: {
          padding: `${designTokens.spacing[1]} ${designTokens.spacing[2]}`,
          fontSize: designTokens.typography.fontSize.xs,
        },
      },
    },

    // TextField Component
    MuiTextField: {
      defaultProps: {
        variant: 'outlined',
      },
      styleOverrides: {
        root: {
          '& .MuiOutlinedInput-root': {
            borderRadius: designTokens.borderRadius.base,
            '&:hover .MuiOutlinedInput-notchedOutline': {
              borderColor: designTokens.colors.primary.main,
            },
          },
        },
      },
    },

    // Card Component
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: designTokens.borderRadius.md,
          boxShadow: designTokens.shadows.md,
          '&:hover': {
            boxShadow: designTokens.shadows.lg,
          },
        },
      },
    },

    // Paper Component
    MuiPaper: {
      styleOverrides: {
        root: {
          borderRadius: designTokens.borderRadius.base,
        },
        elevation1: {
          boxShadow: designTokens.shadows.sm,
        },
        elevation2: {
          boxShadow: designTokens.shadows.base,
        },
        elevation3: {
          boxShadow: designTokens.shadows.md,
        },
        elevation4: {
          boxShadow: designTokens.shadows.lg,
        },
      },
    },

    // Alert Component
    MuiAlert: {
      styleOverrides: {
        root: {
          borderRadius: designTokens.borderRadius.base,
          padding: `${designTokens.spacing[2]} ${designTokens.spacing[2]}`,
        },
        standardSuccess: {
          backgroundColor: designTokens.colors.semantic.success.light,
          color: designTokens.colors.semantic.success.dark,
        },
        standardError: {
          backgroundColor: designTokens.colors.semantic.error.light,
          color: designTokens.colors.semantic.error.dark,
        },
        standardWarning: {
          backgroundColor: designTokens.colors.semantic.warning.light,
          color: designTokens.colors.semantic.warning.dark,
        },
        standardInfo: {
          backgroundColor: designTokens.colors.semantic.info.light,
          color: designTokens.colors.semantic.info.dark,
        },
      },
    },

    // Dialog Component
    MuiDialog: {
      styleOverrides: {
        paper: {
          borderRadius: designTokens.borderRadius.lg,
          padding: designTokens.spacing[2],
        },
      },
    },

    // AppBar Component
    MuiAppBar: {
      styleOverrides: {
        root: {
          boxShadow: designTokens.shadows.md,
        },
      },
    },

    // List Component
    MuiListItem: {
      styleOverrides: {
        root: {
          borderRadius: designTokens.borderRadius.base,
          marginBottom: designTokens.spacing[1],
          '&:hover': {
            backgroundColor: designTokens.colors.neutral[100],
          },
        },
      },
    },

    // Chip Component
    MuiChip: {
      styleOverrides: {
        root: {
          borderRadius: designTokens.borderRadius.full,
          fontWeight: designTokens.typography.fontWeight.medium,
        },
      },
    },

    // Tooltip Component
    MuiTooltip: {
      styleOverrides: {
        tooltip: {
          backgroundColor: designTokens.colors.neutral[800],
          fontSize: designTokens.typography.fontSize.xs,
          borderRadius: designTokens.borderRadius.sm,
          padding: `${designTokens.spacing[1]} ${designTokens.spacing[2]}`,
        },
      },
    },
  },
});

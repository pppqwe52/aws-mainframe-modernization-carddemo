# CardDemo Design System

## Overview

This design system provides a comprehensive set of design tokens and guidelines for the CardDemo modernization project. It ensures visual consistency across all frontend components and pages.

## Structure

```
design-system/
├── figma-tokens.json       # Complete design token definitions
├── assets/                 # Design assets (logos, icons, images)
├── components/             # Component specifications and examples
├── tokens/                 # Additional token files if needed
└── README.md              # This file
```

## Design Tokens

The design tokens are defined in `figma-tokens.json` and include:

### Color System

- **Primary Colors**: Blue palette (#1976d2 main)
- **Secondary Colors**: Pink palette (#dc004e main)
- **Semantic Colors**: Success, Error, Warning, Info
- **Neutral Colors**: Grayscale from 50 to 900
- **Text Colors**: Primary, Secondary, Disabled
- **Background Colors**: Default, Paper
- **Divider**: Border and divider colors

### Typography System

- **Font Family**: Roboto (primary), Roboto Mono (monospace)
- **Font Sizes**: xs (12px) to 6xl (60px)
- **Font Weights**: Light (300) to Bold (700)
- **Line Heights**: Tight (1.25) to Loose (2)
- **Letter Spacing**: Tight (-0.05em) to Wide (0.05em)

### Spacing System

Based on 8px base unit:
- 0: 0px
- 1: 8px (base unit)
- 2: 16px
- 3: 24px
- 4: 32px
- ... up to 24: 192px

### Border Radius

- none: 0px
- sm: 4px
- base: 8px
- md: 12px
- lg: 16px
- xl: 24px
- full: 9999px (circular)

### Shadows

From none to 2xl, providing depth hierarchy for UI elements.

### Breakpoints

- xs: 0px (Extra small devices)
- sm: 600px (Small devices - phones)
- md: 960px (Medium devices - tablets)
- lg: 1280px (Large devices - desktops)
- xl: 1920px (Extra large devices)

### Z-Index

Layering system for overlapping elements:
- mobileStepper: 1000
- speedDial: 1050
- appBar: 1100
- drawer: 1200
- modal: 1300
- snackbar: 1400
- tooltip: 1500

## Integration with Frontend

The design tokens are integrated into the frontend application through:

1. **designTokens.ts**: TypeScript representation of design tokens
2. **muiTheme.ts**: Material-UI theme configuration using design tokens

### Usage Example

```typescript
import { muiTheme } from '@/theme/muiTheme';
import { ThemeProvider } from '@mui/material/styles';

function App() {
  return (
    <ThemeProvider theme={muiTheme}>
      {/* Your app components */}
    </ThemeProvider>
  );
}
```

## Accessibility

All color combinations meet WCAG 2.1 AA standards:
- Minimum contrast ratio 4.5:1 for normal text
- Minimum contrast ratio 3:1 for large text

## Requirements Mapping

This design system addresses the following requirements:

- **Requirement 6.1**: Color system definition (primary, secondary, semantic, neutral)
- **Requirement 6.2**: Typography system definition (font family, sizes, weights)
- **Requirement 6.3**: Spacing system definition (8px base unit)
- **Requirement 6.4**: Responsive breakpoints definition
- **Requirement 6.5**: Material-UI theme integration
- **Requirement 6.6**: Component style configuration
- **Requirement 6.7**: WCAG 2.1 AA compliance

## Maintenance

When updating design tokens:

1. Update `figma-tokens.json` with new values
2. Update `designTokens.ts` to reflect changes
3. Verify `muiTheme.ts` properly uses updated tokens
4. Test all components for visual consistency
5. Verify accessibility compliance

## References

- [Material-UI Theme Documentation](https://mui.com/material-ui/customization/theming/)
- [Design Tokens Specification](https://design-tokens.github.io/community-group/format/)
- [WCAG 2.1 Guidelines](https://www.w3.org/WAI/WCAG21/quickref/)

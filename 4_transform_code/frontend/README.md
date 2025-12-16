# CardDemo Frontend

Modern React-based frontend for the CardDemo credit card management system.

## Tech Stack

- **React 18** - UI framework
- **TypeScript 5** - Type safety
- **Vite 5** - Build tool and dev server
- **Material-UI v5** - Component library
- **Zustand** - State management
- **React Query** - Server state management
- **React Router v6** - Routing
- **React Hook Form + Zod** - Form validation
- **Axios** - HTTP client

## Prerequisites

- Node.js >= 18.0.0
- npm >= 9.0.0

## Getting Started

### Install Dependencies

```bash
npm install
```

### Development

Start the development server:

```bash
npm run dev
```

The application will be available at `http://localhost:3000`

### Build

Build for production:

```bash
npm run build
```

Preview production build:

```bash
npm run preview
```

## Testing

### Unit Tests

Run unit tests:

```bash
npm run test
```

Run tests in watch mode:

```bash
npm run test:watch
```

Generate coverage report:

```bash
npm run test:coverage
```

### E2E Tests

Run end-to-end tests:

```bash
npm run test:e2e
```

## Code Quality

### Linting

```bash
npm run lint
```

### Formatting

```bash
npm run format
```

## Project Structure

```
src/
├── components/         # Reusable UI components
│   ├── ui/            # Basic UI components
│   ├── forms/         # Form components
│   └── layout/        # Layout components
├── pages/             # Page components
├── services/          # API services
├── stores/            # Zustand stores
├── hooks/             # Custom React hooks
├── types/             # TypeScript type definitions
├── theme/             # Design system and MUI theme
├── utils/             # Utility functions
└── test/              # Test utilities and setup
```

## Environment Variables

### Development (.env.development)
- `VITE_API_BASE_URL` - Backend API URL (default: http://localhost:8080)
- `VITE_APP_TITLE` - Application title
- `VITE_APP_VERSION` - Application version
- `VITE_ENABLE_MOCK` - Enable mock API (default: false)
- `VITE_LOG_LEVEL` - Logging level (default: debug)

### Production (.env.production)
- `VITE_API_BASE_URL` - Backend API URL (default: /api)
- `VITE_LOG_LEVEL` - Logging level (default: error)

## Design System

The application uses a custom design system based on Figma design tokens, integrated with Material-UI. See `src/theme/` for configuration.

## API Integration

The frontend communicates with the Spring Boot backend via REST APIs. API client configuration is in `src/services/apiClient.ts`.

## Requirements Mapping

This frontend implementation addresses the following requirements:
- **3.1** - Modern web interface with React
- **7.7** - Development environment with Vite proxy
- **7.8** - Production environment with Nginx reverse proxy

## License

Copyright © 2025 CardDemo Modernization Team

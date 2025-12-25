# CardDemo Frontend

Modern Vue 3 + TypeScript frontend for the CardDemo credit card management system.

## Technology Stack

- **Vue 3.4** - Progressive JavaScript framework with Composition API
- **TypeScript 5.x** - Type-safe JavaScript
- **Vite 5** - Fast build tool and dev server
- **Element Plus** - Vue 3 UI component library
- **Tailwind CSS** - Utility-first CSS framework
- **Pinia** - State management
- **Vue Router** - Client-side routing
- **Axios** - HTTP client
- **Vee-Validate + Zod** - Form validation
- **DOMPurify** - XSS protection

## Project Structure

```
src/
├── api/              # API client modules
├── assets/           # Static assets (CSS, images)
├── components/       # Vue components
│   ├── base/        # Reusable base components
│   └── business/    # Business-specific components
├── composables/      # Vue composition functions
├── router/           # Vue Router configuration
├── stores/           # Pinia stores
├── types/            # TypeScript type definitions
├── utils/            # Utility functions
├── views/            # Page components
├── App.vue          # Root component
└── main.ts          # Application entry point
```

## Development

### Prerequisites

- Node.js >= 18.0.0
- npm >= 9.0.0

### Setup

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# The app will be available at http://localhost:3000
```

### Available Scripts

```bash
# Development
npm run dev              # Start dev server with hot reload

# Building
npm run build            # Build for production
npm run preview          # Preview production build

# Code Quality
npm run type-check       # Run TypeScript type checking
npm run lint             # Lint and fix code
npm run format           # Format code with Prettier

# Testing
npm run test             # Run tests once
npm run test:watch       # Run tests in watch mode
npm run test:coverage    # Generate coverage report
```

## Environment Variables

Create a `.env` file based on `.env.example`:

```env
VITE_API_BASE_URL=http://localhost:8080
VITE_APP_TITLE=CardDemo
VITE_APP_VERSION=1.0.0
VITE_ENABLE_DEBUG=false
```

## Building for Production

```bash
npm run build
```

The built files will be in the `dist/` directory.

## Docker

Build and run with Docker:

```bash
# Build image
docker build -t carddemo-frontend .

# Run container
docker run -p 80:80 carddemo-frontend
```

## API Integration

The frontend communicates with the backend API at `/api/*`. In development, Vite proxies these requests to the backend server (default: http://localhost:8080).

## Browser Support

- Chrome >= 90
- Firefox >= 88
- Safari >= 14
- Edge >= 90

## License

Copyright (c) 2024 CardDemo Project

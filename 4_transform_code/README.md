# CardDemo Modernization Project

This project transforms the legacy COBOL/CICS CardDemo mainframe application into a modern cloud-native architecture using Java Spring Boot backend and Vue 3 frontend, deployed on AWS infrastructure.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                         Internet                             │
└────────────────────────┬────────────────────────────────────┘
                         │
                    ┌────▼────┐
                    │   ALB   │
                    └────┬────┘
                         │
         ┌───────────────┴───────────────┐
         │                               │
    ┌────▼────┐                    ┌────▼────┐
    │Frontend │                    │Backend  │
    │(Vue 3)  │◄───────────────────┤(Spring) │
    └─────────┘                    └────┬────┘
                                        │
                         ┌──────────────┴──────────────┐
                         │                             │
                    ┌────▼────┐                  ┌────▼────┐
                    │Postgres │                  │  Redis  │
                    └─────────┘                  └─────────┘
```

## Technology Stack

### Backend
- Java 17 LTS
- Spring Boot 3.2
- Spring Security 6
- Spring Data JPA
- PostgreSQL 15
- Redis 7
- JWT Authentication
- Flyway Migrations
- Maven

### Frontend
- Vue 3.4 with Composition API
- TypeScript 5.x
- Element Plus UI
- Tailwind CSS
- Pinia State Management
- Vue Router
- Axios
- Vite

### Infrastructure
- Docker & Docker Compose
- AWS ECS
- AWS RDS (PostgreSQL)
- AWS ElastiCache (Redis)
- AWS ALB
- GitHub Actions CI/CD

## Project Structure

```
4_transform_code/
├── backend/              # Spring Boot backend service
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/             # Vue 3 frontend application
│   ├── src/
│   │   ├── api/         # API clients
│   │   ├── components/  # Vue components
│   │   ├── composables/ # Composition functions
│   │   ├── router/      # Routing
│   │   ├── stores/      # State management
│   │   ├── types/       # TypeScript types
│   │   ├── utils/       # Utilities
│   │   └── views/       # Page components
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docs/                 # Documentation
├── aws/                  # AWS CloudFormation templates
├── docker-compose.yml    # Production compose
├── docker-compose.dev.yml # Development compose
└── README.md
```

## Quick Start

### Prerequisites

- Docker Desktop or Docker Engine + Docker Compose
- Node.js >= 18 (for local frontend development)
- Java 17 (for local backend development)
- Maven 3.9+ (for local backend development)

### Running with Docker Compose

#### Development Mode

```bash
# Start all services in development mode
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up

# Services will be available at:
# - Frontend: http://localhost:5173
# - Backend API: http://localhost:8080/api
# - PostgreSQL: localhost:5432
# - Redis: localhost:6379
# - pgAdmin: http://localhost:5050
```

#### Production Mode

```bash
# Start all services in production mode
docker-compose up -d

# Services will be available at:
# - Application: http://localhost
# - Backend API: http://localhost:8080/api
```

### Local Development

#### Backend

```bash
cd backend

# Install dependencies and build
mvn clean install

# Run tests
mvn test

# Start application (requires PostgreSQL and Redis running)
mvn spring-boot:run
```

#### Frontend

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Run tests
npm run test

# Build for production
npm run build
```

## Environment Variables

Create a `.env` file in the root directory:

```env
# Database
POSTGRES_DB=carddemo
POSTGRES_USER=carddemo
POSTGRES_PASSWORD=your_secure_password

# Redis
REDIS_PASSWORD=your_redis_password

# Backend
JWT_SECRET=your_jwt_secret_key
SPRING_PROFILES_ACTIVE=prod

# Frontend
VITE_API_BASE_URL=/api
```

## API Documentation

Once the backend is running, API documentation is available at:
- Swagger UI: http://localhost:8080/api/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api/v3/api-docs

## Testing

### Backend Tests

```bash
cd backend
mvn test                    # Run all tests
mvn test -Dtest=ClassName   # Run specific test
mvn verify                  # Run tests with coverage
```

### Frontend Tests

```bash
cd frontend
npm run test                # Run tests once
npm run test:watch          # Run tests in watch mode
npm run test:coverage       # Generate coverage report
```

## Database Migrations

Database migrations are managed by Flyway and run automatically on application startup.

Migration files are located in: `backend/src/main/resources/db/migration/`

## Deployment

### AWS Deployment

See [AWS Deployment Guide](./docs/aws-deployment-guide.md) for detailed instructions.

### Docker Registry

```bash
# Build and tag images
docker build -t carddemo-backend:latest ./backend
docker build -t carddemo-frontend:latest ./frontend

# Push to registry
docker tag carddemo-backend:latest your-registry/carddemo-backend:latest
docker push your-registry/carddemo-backend:latest

docker tag carddemo-frontend:latest your-registry/carddemo-frontend:latest
docker push your-registry/carddemo-frontend:latest
```

## Monitoring

### Health Checks

- Backend: http://localhost:8080/api/actuator/health
- Frontend: http://localhost/health

### Metrics

- Prometheus metrics: http://localhost:8080/api/actuator/prometheus

### Logs

```bash
# View logs
docker-compose logs -f backend
docker-compose logs -f frontend

# View specific service logs
docker logs carddemo-backend
docker logs carddemo-frontend
```

## Security

- JWT-based authentication with httpOnly cookies
- BCrypt password hashing (strength 12)
- CORS configuration
- Rate limiting
- Input validation
- XSS protection with DOMPurify
- Security headers (X-Frame-Options, X-XSS-Protection, etc.)

## Performance

- Redis caching for frequently accessed data
- Database connection pooling
- Frontend code splitting and lazy loading
- Static asset caching
- Gzip compression

## Troubleshooting

### Backend won't start

1. Check PostgreSQL is running: `docker-compose ps postgres`
2. Check Redis is running: `docker-compose ps redis`
3. Verify database credentials in environment variables
4. Check logs: `docker-compose logs backend`

### Frontend won't build

1. Clear node_modules: `rm -rf node_modules && npm install`
2. Clear Vite cache: `rm -rf node_modules/.vite`
3. Check Node version: `node --version` (should be >= 18)

### Database connection issues

1. Verify PostgreSQL is healthy: `docker-compose ps`
2. Check connection string in backend configuration
3. Ensure database is initialized: `docker-compose logs postgres`

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests
5. Submit a pull request

## License

Copyright (c) 2024 CardDemo Modernization Project

## Support

For issues and questions, please open an issue on GitHub.

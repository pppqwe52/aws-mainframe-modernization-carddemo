# CardDemo Modernization Project

## Overview

This project modernizes the CardDemo mainframe application from COBOL/CICS to a modern web architecture using Java Spring Boot (backend) and React (frontend).

## Architecture

```
┌─────────────────┐
│  React Frontend │ (Port 80)
│  + Material-UI  │
└────────┬────────┘
         │ HTTP/REST
         ▼
┌─────────────────┐
│ Spring Boot API │ (Port 8080)
│  + JWT Auth     │
└────────┬────────┘
         │ JDBC
         ▼
┌─────────────────┐
│   PostgreSQL    │ (Port 5432)
│    Database     │
└─────────────────┘
```

## Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.2.x** - Application framework
- **Spring Security** - Authentication & authorization
- **Spring Data JPA** - Database access
- **PostgreSQL 15** - Relational database
- **JWT** - Token-based authentication
- **Flyway** - Database migrations
- **Maven** - Build tool

### Frontend
- **React 18** - UI framework
- **TypeScript 5** - Type-safe JavaScript
- **Material-UI v5** - Component library
- **Zustand** - State management
- **React Query** - Server state management
- **React Router v6** - Routing
- **Vite** - Build tool

### DevOps
- **Docker** - Containerization
- **Docker Compose** - Local orchestration
- **Nginx** - Web server & reverse proxy
- **GitHub Actions** - CI/CD

## Quick Start

### Prerequisites

- Docker 20.10+
- Docker Compose 2.0+
- 4GB RAM minimum
- 10GB disk space

### Start the Application

1. **Clone the repository:**
   ```bash
   git clone <repository-url>
   cd aws-mainframe-modernization-carddemo/4_transform_code
   ```

2. **Start all services:**
   ```bash
   docker-compose up -d
   ```

3. **Verify deployment:**
   ```bash
   ./verify-deployment.sh
   ```

4. **Access the application:**
   - Frontend: http://localhost
   - Backend API: http://localhost:8080/api
   - API Docs: http://localhost:8080/api/swagger-ui.html

### Test Credentials

- **Admin User:** `ADMIN001` / `PASSWORD`
- **Regular User:** `USER0001` / `PASSWORD`

## Project Structure

```
4_transform_code/
├── backend/                 # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/       # Java source code
│   │   │   └── resources/  # Configuration & migrations
│   │   └── test/           # Unit & integration tests
│   ├── Dockerfile          # Backend container image
│   └── pom.xml            # Maven dependencies
│
├── frontend/               # React frontend
│   ├── src/
│   │   ├── components/    # React components
│   │   ├── pages/         # Page components
│   │   ├── services/      # API services
│   │   ├── stores/        # State management
│   │   ├── hooks/         # Custom hooks
│   │   ├── types/         # TypeScript types
│   │   └── theme/         # Design system
│   ├── Dockerfile         # Frontend container image
│   ├── nginx.conf         # Nginx configuration
│   └── package.json       # NPM dependencies
│
├── design-system/         # Figma design tokens
├── docs/                  # Documentation
│   └── deployment-guide.md
├── docker-compose.yml     # Service orchestration
└── verify-deployment.sh   # Deployment verification
```

## Development

### Backend Development

```bash
cd backend

# Run tests
./mvnw test

# Run with hot reload
./mvnw spring-boot:run

# Build JAR
./mvnw clean package
```

### Frontend Development

```bash
cd frontend

# Install dependencies
npm install

# Run dev server
npm run dev

# Run tests
npm run test

# Build for production
npm run build
```

## Features Implemented

### Phase 1: Core Authentication & Menu (Current)

- ✅ User login (CC00 transaction)
- ✅ Main menu (CM00 transaction)
- ✅ JWT authentication
- ✅ Role-based access control
- ✅ PostgreSQL database
- ✅ Docker deployment

### Future Phases

- Account management
- Card management
- Transaction processing
- Bill payment
- Reporting

## API Endpoints

### Authentication
- `POST /api/auth/signin` - User login
- `POST /api/auth/signout` - User logout

### Menu
- `GET /api/menu/options` - Get menu options (requires auth)

### Health & Monitoring
- `GET /api/actuator/health` - Health check
- `GET /api/actuator/metrics` - Metrics
- `GET /api/actuator/prometheus` - Prometheus metrics

## Database Schema

### user_security Table
```sql
CREATE TABLE user_security (
    sec_usr_id VARCHAR(8) PRIMARY KEY,
    sec_usr_pwd VARCHAR(8) NOT NULL,
    sec_usr_fname VARCHAR(20),
    sec_usr_lname VARCHAR(20),
    sec_usr_type CHAR(1) CHECK (sec_usr_type IN ('A', 'U')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Testing

### Backend Tests
```bash
cd backend

# Unit tests
./mvnw test

# Integration tests
./mvnw verify

# Test coverage
./mvnw jacoco:report
```

### Frontend Tests
```bash
cd frontend

# Unit tests
npm run test

# E2E tests
npm run test:e2e

# Test coverage
npm run test:coverage
```

## Deployment

### Local (Docker Compose)
```bash
docker-compose up -d
./verify-deployment.sh
```

### Production (AWS ECS)
See [Deployment Guide](docs/deployment-guide.md) for detailed instructions.

## Monitoring

### Health Checks
- Backend: http://localhost:8080/api/actuator/health
- Frontend: http://localhost/health
- Database: `docker-compose exec postgres pg_isready`

### Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres
```

### Metrics
```bash
# Prometheus metrics
curl http://localhost:8080/api/actuator/prometheus

# Container stats
docker stats
```

## Troubleshooting

### Services won't start
```bash
# Check service status
docker-compose ps

# View logs
docker-compose logs

# Restart services
docker-compose restart
```

### Database connection issues
```bash
# Check PostgreSQL
docker-compose logs postgres

# Test connection
docker-compose exec postgres psql -U carddemo -d carddemo
```

### Port conflicts
Edit `docker-compose.yml` to change port mappings if 80, 8080, or 5432 are already in use.

## Security

### Production Checklist
- [ ] Change JWT_SECRET
- [ ] Change database password
- [ ] Enable HTTPS
- [ ] Configure firewall
- [ ] Enable audit logging
- [ ] Set up automated backups
- [ ] Use secrets management
- [ ] Enable container scanning

## Documentation

- [Deployment Guide](docs/deployment-guide.md) - Detailed deployment instructions
- [API Documentation](http://localhost:8080/api/swagger-ui.html) - Interactive API docs
- [Requirements](../.kiro/specs/carddemo-modernization/requirements.md) - Functional requirements
- [Design](../.kiro/specs/carddemo-modernization/design.md) - Technical design
- [Tasks](../.kiro/specs/carddemo-modernization/tasks.md) - Implementation plan

## Contributing

1. Create a feature branch
2. Make your changes
3. Write tests
4. Run all tests
5. Submit a pull request

## Support

For issues or questions:
- Check logs: `docker-compose logs`
- Review [Deployment Guide](docs/deployment-guide.md)
- Check [Troubleshooting](#troubleshooting) section

## License

Copyright © 2025 CardDemo Modernization Team

## Version History

- **v1.0.0** (2025-12-14) - Initial release
  - User authentication (CC00)
  - Main menu (CM00)
  - Docker deployment
  - PostgreSQL database
  - JWT authentication

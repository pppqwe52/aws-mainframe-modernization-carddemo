# CardDemo Backend Service

Spring Boot REST API service for the modernized CardDemo application.

## Overview

This backend service replaces the legacy COBOL/CICS mainframe application with a modern Java Spring Boot REST API. It provides:

- RESTful API endpoints for account and transaction management
- JWT-based authentication and authorization
- Redis caching for improved performance
- PostgreSQL database with Flyway migrations
- Comprehensive security features (rate limiting, input validation, XSS protection)
- Observability with structured logging and Prometheus metrics
- AWS Secrets Manager integration for secure credential management

## Technology Stack

- **Java 17** - LTS version
- **Spring Boot 3.2** - Application framework
- **Spring Security 6** - Authentication and authorization
- **Spring Data JPA** - Database access
- **PostgreSQL 15** - Relational database
- **Redis 7** - Caching layer
- **Flyway** - Database migrations
- **JWT** - Stateless authentication
- **BCrypt** - Password hashing
- **AWS SDK** - Secrets Manager integration
- **Logback** - Structured logging
- **Prometheus** - Metrics export
- **JUnit 5** - Testing framework

## Prerequisites

- Java 17 or higher
- Maven 3.8 or higher
- PostgreSQL 15 or higher
- Redis 7 or higher
- Docker (optional, for containerized deployment)
- AWS CLI (optional, for Secrets Manager setup)

## Quick Start

### 1. Database Setup

```bash
# Create PostgreSQL database
createdb carddemo

# Or using Docker
docker run -d \
  --name carddemo-postgres \
  -e POSTGRES_DB=carddemo \
  -e POSTGRES_USER=carddemo \
  -e POSTGRES_PASSWORD=carddemo123 \
  -p 5432:5432 \
  postgres:15
```

### 2. Redis Setup

```bash
# Using Docker
docker run -d \
  --name carddemo-redis \
  -p 6379:6379 \
  redis:7
```

### 3. Build and Run

```bash
# Build the application
mvn clean package

# Run the application
mvn spring-boot:run

# Or run the JAR
java -jar target/carddemo-backend-1.0.0.jar
```

The application will start on `http://localhost:8080/api`

### 4. Verify Installation

```bash
# Check health endpoint
curl http://localhost:8080/api/actuator/health

# View API documentation
open http://localhost:8080/api/swagger-ui.html
```

## Configuration

### Application Profiles

The application supports multiple profiles:

- **dev** (default) - Development environment with verbose logging
- **test** - Test environment with H2 in-memory database
- **prod** - Production environment with optimized settings

Activate a profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Environment Variables

Key environment variables:

```bash
# Database Configuration
DATABASE_URL=jdbc:postgresql://localhost:5432/carddemo
DATABASE_USERNAME=carddemo
DATABASE_PASSWORD=carddemo123

# Redis Configuration
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=redis123

# JWT Configuration
JWT_SECRET=your-secret-key-minimum-256-bits

# AWS Secrets Manager (Production)
AWS_SECRETS_ENABLED=true
AWS_REGION=us-east-1
AWS_SECRET_DATABASE_NAME=carddemo/database
AWS_SECRET_JWT_NAME=carddemo/jwt

# Server Configuration
SERVER_PORT=8080
```

## AWS Secrets Manager Integration

For production deployments, the application integrates with AWS Secrets Manager to securely store and retrieve sensitive configuration.

### Setup

1. **Create Secrets in AWS:**

```bash
# Run the setup script
./scripts/create-aws-secrets.sh
```

Or manually:

```bash
# Database credentials
aws secretsmanager create-secret \
    --name carddemo/database \
    --secret-string '{
        "username": "carddemo",
        "password": "your-secure-password",
        "host": "your-rds-instance.region.rds.amazonaws.com",
        "port": "5432",
        "database": "carddemo"
    }' \
    --region us-east-1

# JWT secret
aws secretsmanager create-secret \
    --name carddemo/jwt \
    --secret-string '{
        "secret": "your-jwt-secret-key"
    }' \
    --region us-east-1
```

2. **Configure IAM Permissions:**

Attach the IAM policy to your ECS task role or EC2 instance role:

```bash
aws iam put-role-policy \
    --role-name your-ecs-task-role \
    --policy-name SecretsManagerAccess \
    --policy-document file://scripts/iam-policy-secrets-manager.json
```

3. **Enable in Application:**

```bash
export AWS_SECRETS_ENABLED=true
export AWS_REGION=us-east-1
```

For detailed setup instructions, see [AWS Secrets Manager Setup Guide](docs/AWS_SECRETS_MANAGER_SETUP.md).

## API Documentation

### Authentication Endpoints

- `POST /api/v1/auth/signin` - User login
- `POST /api/v1/auth/signout` - User logout
- `GET /api/v1/auth/me` - Get current user

### Account Endpoints

- `GET /api/v1/accounts` - List accounts (paginated)
- `GET /api/v1/accounts/{id}` - Get account details
- `POST /api/v1/accounts` - Create account
- `PUT /api/v1/accounts/{id}` - Update account
- `DELETE /api/v1/accounts/{id}` - Delete account
- `GET /api/v1/accounts/{id}/cards` - Get account cards

### Transaction Endpoints

- `GET /api/v1/transactions` - List transactions (with filters)
- `GET /api/v1/transactions/{id}` - Get transaction details
- `POST /api/v1/transactions` - Create transaction
- `GET /api/v1/transactions/report` - Generate report

### Monitoring Endpoints

- `GET /api/actuator/health` - Health check
- `GET /api/actuator/info` - Application info
- `GET /api/actuator/metrics` - Metrics
- `GET /api/actuator/prometheus` - Prometheus metrics

For complete API documentation, visit `/api/swagger-ui.html` when the application is running.

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test

```bash
mvn test -Dtest=AuthServiceTest
```

### Generate Coverage Report

```bash
mvn test jacoco:report
```

View coverage report at `target/site/jacoco/index.html`

## Security Features

### Authentication & Authorization

- JWT-based stateless authentication
- BCrypt password hashing (strength 12)
- Role-based access control (Admin/User)
- httpOnly and secure cookies

### Input Validation

- Bean Validation (JSR-380)
- Custom validators for business rules
- SQL injection prevention via JPA
- XSS protection via input sanitization

### Rate Limiting

- Bucket4j-based rate limiting
- Configurable limits per endpoint
- Redis-backed distributed rate limiting

### Security Headers

- X-Frame-Options: DENY
- X-Content-Type-Options: nosniff
- X-XSS-Protection: 1; mode=block
- Strict-Transport-Security (HTTPS only)

## Monitoring & Observability

### Structured Logging

- JSON-formatted logs via Logstash encoder
- Request/response logging with trace IDs
- Error logging with stack traces
- Log rotation and retention policies

### Metrics

- Prometheus metrics export
- JVM metrics (memory, threads, GC)
- HTTP request metrics
- Database connection pool metrics
- Cache hit/miss rates

### Health Checks

- Database connectivity
- Redis connectivity
- Custom application health indicators
- Kubernetes-ready liveness/readiness probes

## Database Migrations

Flyway manages database schema migrations automatically on startup.

### Migration Files

Located in `src/main/resources/db/migration/`:

- `V1__Create_User_Security_Table.sql`
- `V2__Insert_Initial_Users.sql`
- `V3__Create_Customer_Table.sql`
- `V4__Create_Account_Table.sql`
- `V5__Create_Card_Table.sql`
- `V6__Create_Transaction_Table.sql`
- `V7__Hash_User_Passwords.sql`

### Manual Migration

```bash
mvn flyway:migrate
```

## Docker Deployment

### Build Image

```bash
docker build -t carddemo-backend:latest .
```

### Run Container

```bash
docker run -d \
  --name carddemo-backend \
  -p 8080:8080 \
  -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5432/carddemo \
  -e DATABASE_USERNAME=carddemo \
  -e DATABASE_PASSWORD=carddemo123 \
  -e SPRING_DATA_REDIS_HOST=host.docker.internal \
  -e JWT_SECRET=your-secret-key \
  carddemo-backend:latest
```

### Docker Compose

```bash
docker-compose up -d
```

## Troubleshooting

### Database Connection Issues

```bash
# Check PostgreSQL is running
pg_isready -h localhost -p 5432

# Test connection
psql -h localhost -U carddemo -d carddemo
```

### Redis Connection Issues

```bash
# Check Redis is running
redis-cli ping

# Test connection
redis-cli -h localhost -p 6379
```

### AWS Secrets Manager Issues

```bash
# Verify AWS credentials
aws sts get-caller-identity

# Test secret retrieval
aws secretsmanager get-secret-value \
    --secret-id carddemo/database \
    --region us-east-1
```

### Application Logs

```bash
# View logs
tail -f logs/carddemo-backend.log

# View JSON logs
tail -f logs/carddemo-backend.log | jq
```

## Development

### Code Style

The project follows standard Java coding conventions:

- Use Lombok to reduce boilerplate
- Follow Spring Boot best practices
- Write comprehensive JavaDoc comments
- Maintain test coverage above 80%

### Adding New Endpoints

1. Create DTO classes in `com.carddemo.dto`
2. Create service methods in `com.carddemo.service`
3. Create controller endpoints in `com.carddemo.controller`
4. Add validation annotations
5. Write unit and integration tests
6. Update API documentation

## Contributing

1. Create a feature branch
2. Make your changes
3. Write/update tests
4. Ensure all tests pass
5. Update documentation
6. Submit a pull request

## License

Copyright © 2024 CardDemo Project

## Support

For issues and questions:
- Check the [documentation](docs/)
- Review [troubleshooting guide](#troubleshooting)
- Open an issue on GitHub

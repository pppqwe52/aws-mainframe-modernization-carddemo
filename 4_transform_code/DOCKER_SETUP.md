# Docker Setup Guide

This guide explains how to build and run the CardDemo application using Docker and Docker Compose.

## Prerequisites

- Docker Engine 20.10 or later
- Docker Compose 2.0 or later
- At least 4GB of available RAM
- At least 10GB of available disk space

## Quick Start

### 1. Environment Configuration

Copy the example environment file and update with your values:

```bash
cp .env.example .env
```

Edit `.env` and update the following critical values:
- `POSTGRES_PASSWORD` - Strong password for PostgreSQL
- `REDIS_PASSWORD` - Strong password for Redis
- `JWT_SECRET` - Strong secret key (minimum 256 bits)

### 2. Build and Start Services

For production:

```bash
docker-compose up -d
```

For development:

```bash
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d
```

### 3. Verify Services

Check that all services are running:

```bash
docker-compose ps
```

Check service health:

```bash
docker-compose ps | grep healthy
```

### 4. Access the Application

- **Frontend**: http://localhost:80
- **Backend API**: http://localhost:8080/api
- **API Documentation**: http://localhost:8080/api/swagger-ui.html
- **Health Check**: http://localhost:8080/api/actuator/health

For development:
- **Frontend Dev Server**: http://localhost:5173
- **Backend Debug Port**: localhost:5005
- **pgAdmin**: http://localhost:5050 (admin@carddemo.local / admin)
- **Mailhog**: http://localhost:8025

## Service Details

### PostgreSQL Database

- **Image**: postgres:15-alpine
- **Port**: 5432
- **Database**: carddemo
- **User**: carddemo
- **Volume**: postgres_data

Health check runs every 10 seconds using `pg_isready`.

### Redis Cache

- **Image**: redis:7-alpine
- **Port**: 6379
- **Volume**: redis_data
- **Persistence**: AOF enabled

Health check runs every 10 seconds.

### Backend Service (Spring Boot)

- **Base Image**: eclipse-temurin:17-jre-alpine
- **Port**: 8080
- **Build**: Multi-stage Maven build
- **Health Check**: /api/actuator/health endpoint

The backend service:
- Waits for PostgreSQL and Redis to be healthy before starting
- Runs Flyway migrations automatically on startup
- Exposes Prometheus metrics at /api/actuator/metrics
- Logs in JSON format for structured logging

### Frontend Service (Vue 3 + Nginx)

- **Base Image**: nginx:1.25-alpine
- **Port**: 80 (HTTP), 443 (HTTPS)
- **Build**: Multi-stage Node.js build

The frontend service:
- Serves static files with aggressive caching
- Proxies API requests to backend
- Includes security headers
- Supports SPA routing

## Docker Commands

### Build Services

Build all services:

```bash
docker-compose build
```

Build specific service:

```bash
docker-compose build backend
docker-compose build frontend
```

Force rebuild without cache:

```bash
docker-compose build --no-cache
```

### Start/Stop Services

Start all services:

```bash
docker-compose up -d
```

Start specific service:

```bash
docker-compose up -d backend
```

Stop all services:

```bash
docker-compose down
```

Stop and remove volumes:

```bash
docker-compose down -v
```

### View Logs

View all logs:

```bash
docker-compose logs -f
```

View specific service logs:

```bash
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres
```

View last 100 lines:

```bash
docker-compose logs --tail=100 backend
```

### Execute Commands

Execute command in running container:

```bash
docker-compose exec backend bash
docker-compose exec postgres psql -U carddemo -d carddemo
docker-compose exec redis redis-cli -a redis123
```

### Restart Services

Restart all services:

```bash
docker-compose restart
```

Restart specific service:

```bash
docker-compose restart backend
```

## Database Management

### Access PostgreSQL

```bash
docker-compose exec postgres psql -U carddemo -d carddemo
```

### Run SQL Script

```bash
docker-compose exec -T postgres psql -U carddemo -d carddemo < script.sql
```

### Backup Database

```bash
docker-compose exec postgres pg_dump -U carddemo carddemo > backup.sql
```

### Restore Database

```bash
docker-compose exec -T postgres psql -U carddemo -d carddemo < backup.sql
```

## Redis Management

### Access Redis CLI

```bash
docker-compose exec redis redis-cli -a redis123
```

### Clear Cache

```bash
docker-compose exec redis redis-cli -a redis123 FLUSHALL
```

### Monitor Redis

```bash
docker-compose exec redis redis-cli -a redis123 MONITOR
```

## Troubleshooting

### Service Won't Start

Check logs:

```bash
docker-compose logs backend
```

Check service status:

```bash
docker-compose ps
```

### Database Connection Issues

Verify PostgreSQL is healthy:

```bash
docker-compose exec postgres pg_isready -U carddemo
```

Check database logs:

```bash
docker-compose logs postgres
```

### Redis Connection Issues

Test Redis connection:

```bash
docker-compose exec redis redis-cli -a redis123 PING
```

### Backend Health Check Failing

Check backend logs:

```bash
docker-compose logs backend
```

Manually test health endpoint:

```bash
curl http://localhost:8080/api/actuator/health
```

### Frontend Not Loading

Check nginx logs:

```bash
docker-compose logs frontend
```

Verify nginx configuration:

```bash
docker-compose exec frontend nginx -t
```

### Out of Memory

Increase Docker memory limit in Docker Desktop settings or adjust service resource limits in docker-compose.yml.

### Port Already in Use

Change port mappings in .env file:

```bash
BACKEND_PORT=8081
FRONTEND_PORT=8080
POSTGRES_PORT=5433
```

## Production Deployment

### Security Checklist

- [ ] Change all default passwords
- [ ] Use AWS Secrets Manager for sensitive values
- [ ] Enable SSL/TLS in nginx configuration
- [ ] Set strong JWT_SECRET (minimum 256 bits)
- [ ] Configure firewall rules
- [ ] Enable audit logging
- [ ] Set up monitoring and alerting
- [ ] Configure automated backups
- [ ] Review and harden security headers
- [ ] Disable debug endpoints

### SSL/TLS Configuration

1. Obtain SSL certificates (Let's Encrypt, AWS Certificate Manager, etc.)

2. Mount certificates in docker-compose.yml:

```yaml
frontend:
  volumes:
    - ./ssl/cert.pem:/etc/nginx/ssl/cert.pem:ro
    - ./ssl/key.pem:/etc/nginx/ssl/key.pem:ro
```

3. Uncomment HTTPS server block in nginx.conf

4. Update certificate paths in nginx.conf

### Environment-Specific Configurations

Use different compose files for different environments:

```bash
# Development
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d

# Staging
docker-compose -f docker-compose.yml -f docker-compose.staging.yml up -d

# Production
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## Monitoring

### Health Checks

All services include health checks:

```bash
docker-compose ps
```

### Metrics

Backend exposes Prometheus metrics:

```bash
curl http://localhost:8080/api/actuator/metrics
```

### Resource Usage

Monitor resource usage:

```bash
docker stats
```

## Cleanup

### Remove Stopped Containers

```bash
docker-compose rm
```

### Remove Unused Images

```bash
docker image prune -a
```

### Remove Unused Volumes

```bash
docker volume prune
```

### Complete Cleanup

```bash
docker-compose down -v --rmi all
docker system prune -a --volumes
```

## Additional Resources

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot Docker Guide](https://spring.io/guides/gs/spring-boot-docker/)
- [Vue.js Docker Guide](https://vuejs.org/guide/best-practices/production-deployment.html)
- [Nginx Docker Guide](https://hub.docker.com/_/nginx)

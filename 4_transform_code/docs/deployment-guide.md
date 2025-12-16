# CardDemo Deployment Guide

## Overview

This guide provides instructions for deploying the CardDemo modernized application using Docker and Docker Compose.

## Prerequisites

- Docker Engine 20.10+ installed
- Docker Compose 2.0+ installed
- At least 4GB of available RAM
- At least 10GB of available disk space

## Local Development Deployment

### Quick Start

1. **Navigate to the project directory:**
   ```bash
   cd 4_transform_code
   ```

2. **Build and start all services:**
   ```bash
   docker-compose up --build
   ```

3. **Access the application:**
   - Frontend: http://localhost
   - Backend API: http://localhost:8080/api
   - API Documentation: http://localhost:8080/api/swagger-ui.html
   - Health Check: http://localhost:8080/api/actuator/health

### Step-by-Step Deployment

#### 1. Environment Configuration

Create a `.env` file in the `4_transform_code` directory (optional):

```bash
# JWT Secret (IMPORTANT: Change in production!)
JWT_SECRET=your-secure-secret-key-here

# Database Configuration
POSTGRES_DB=carddemo
POSTGRES_USER=carddemo
POSTGRES_PASSWORD=carddemo123
```

#### 2. Build Docker Images

Build all services:
```bash
docker-compose build
```

Or build individual services:
```bash
# Backend only
docker-compose build backend

# Frontend only
docker-compose build frontend
```

#### 3. Start Services

Start all services in detached mode:
```bash
docker-compose up -d
```

Start with logs visible:
```bash
docker-compose up
```

#### 4. Verify Deployment

Check service status:
```bash
docker-compose ps
```

Expected output:
```
NAME                   STATUS              PORTS
carddemo-postgres      Up (healthy)        0.0.0.0:5432->5432/tcp
carddemo-backend       Up (healthy)        0.0.0.0:8080->8080/tcp
carddemo-frontend      Up (healthy)        0.0.0.0:80->80/tcp
```

Check service logs:
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres
```

#### 5. Test the Application

**Test Backend Health:**
```bash
curl http://localhost:8080/api/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

**Test Frontend:**
```bash
curl http://localhost/health
```

Expected response:
```
healthy
```

**Test Login API:**
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER0001",
    "password": "PASSWORD"
  }'
```

**Access Frontend UI:**
Open browser and navigate to: http://localhost

Test credentials:
- Admin User: `ADMIN001` / `PASSWORD`
- Regular User: `USER0001` / `PASSWORD`

### Managing Services

**Stop services:**
```bash
docker-compose stop
```

**Start stopped services:**
```bash
docker-compose start
```

**Restart services:**
```bash
docker-compose restart
```

**Stop and remove containers:**
```bash
docker-compose down
```

**Stop and remove containers with volumes (WARNING: deletes data):**
```bash
docker-compose down -v
```

### Troubleshooting

#### Backend fails to start

1. Check if PostgreSQL is healthy:
   ```bash
   docker-compose logs postgres
   ```

2. Check backend logs:
   ```bash
   docker-compose logs backend
   ```

3. Verify database connection:
   ```bash
   docker-compose exec postgres psql -U carddemo -d carddemo -c "SELECT 1;"
   ```

#### Frontend cannot connect to backend

1. Check if backend is healthy:
   ```bash
   curl http://localhost:8080/api/actuator/health
   ```

2. Check nginx configuration:
   ```bash
   docker-compose exec frontend cat /etc/nginx/conf.d/default.conf
   ```

3. Check frontend logs:
   ```bash
   docker-compose logs frontend
   ```

#### Database connection issues

1. Verify PostgreSQL is running:
   ```bash
   docker-compose ps postgres
   ```

2. Check PostgreSQL logs:
   ```bash
   docker-compose logs postgres
   ```

3. Test database connection:
   ```bash
   docker-compose exec postgres psql -U carddemo -d carddemo
   ```

#### Port conflicts

If ports 80, 8080, or 5432 are already in use, modify `docker-compose.yml`:

```yaml
services:
  postgres:
    ports:
      - "15432:5432"  # Change host port
  
  backend:
    ports:
      - "18080:8080"  # Change host port
  
  frontend:
    ports:
      - "8000:80"     # Change host port
```

### Data Persistence

Data is persisted in Docker volumes:

- `carddemo-postgres-data`: Database data
- `carddemo-backend-logs`: Backend application logs

**View volumes:**
```bash
docker volume ls | grep carddemo
```

**Backup database:**
```bash
docker-compose exec postgres pg_dump -U carddemo carddemo > backup.sql
```

**Restore database:**
```bash
docker-compose exec -T postgres psql -U carddemo carddemo < backup.sql
```

### Performance Tuning

#### Backend JVM Options

Modify `docker-compose.yml`:
```yaml
backend:
  environment:
    JAVA_OPTS: -Xms1024m -Xmx2048m -XX:+UseG1GC
```

#### PostgreSQL Configuration

Modify `docker-compose.yml`:
```yaml
postgres:
  command:
    - "postgres"
    - "-c"
    - "max_connections=200"
    - "-c"
    - "shared_buffers=256MB"
```

#### Nginx Worker Processes

Create custom nginx.conf and mount it:
```yaml
frontend:
  volumes:
    - ./frontend/nginx-custom.conf:/etc/nginx/nginx.conf:ro
```

## Production Deployment (AWS ECS)

### Prerequisites

- AWS CLI configured
- AWS account with appropriate permissions
- ECR repositories created
- ECS cluster created
- RDS PostgreSQL instance created
- Application Load Balancer configured

### 1. Build and Push Images to ECR

```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com

# Build and tag backend
docker build -t carddemo-backend:latest ./backend
docker tag carddemo-backend:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest

# Build and tag frontend
docker build -t carddemo-frontend:latest ./frontend
docker tag carddemo-frontend:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest
```

### 2. Configure Environment Variables

Create AWS Systems Manager Parameter Store entries:
```bash
aws ssm put-parameter --name /carddemo/prod/jwt-secret \
  --value "your-production-secret" --type SecureString

aws ssm put-parameter --name /carddemo/prod/db-password \
  --value "your-db-password" --type SecureString
```

### 3. Deploy to ECS

Use AWS Console or CLI to create ECS task definitions and services referencing the ECR images.

### 4. Configure CloudFront

1. Create S3 bucket for frontend static assets
2. Upload built frontend files to S3
3. Create CloudFront distribution pointing to S3
4. Configure ALB as origin for `/api/*` paths

## Monitoring

### Health Checks

- Backend: http://localhost:8080/api/actuator/health
- Frontend: http://localhost/health
- Database: `docker-compose exec postgres pg_isready`

### Metrics

Access Prometheus metrics:
```bash
curl http://localhost:8080/api/actuator/prometheus
```

### Logs

View aggregated logs:
```bash
docker-compose logs -f --tail=100
```

Export logs:
```bash
docker-compose logs > carddemo-logs.txt
```

## Security Considerations

### Production Checklist

- [ ] Change default JWT_SECRET
- [ ] Change default database password
- [ ] Enable HTTPS/TLS
- [ ] Configure firewall rules
- [ ] Enable audit logging
- [ ] Set up automated backups
- [ ] Configure secrets management (AWS Secrets Manager)
- [ ] Enable container scanning
- [ ] Implement rate limiting
- [ ] Configure CORS properly

### Secrets Management

Never commit secrets to version control. Use:
- Environment variables
- Docker secrets
- AWS Secrets Manager
- HashiCorp Vault

## Backup and Recovery

### Automated Backups

Create a backup script:
```bash
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
docker-compose exec -T postgres pg_dump -U carddemo carddemo | \
  gzip > backups/carddemo_${DATE}.sql.gz
```

Schedule with cron:
```bash
0 2 * * * /path/to/backup-script.sh
```

### Disaster Recovery

1. Stop services
2. Restore database from backup
3. Restart services
4. Verify application functionality

## Scaling

### Horizontal Scaling

Modify `docker-compose.yml` to run multiple backend instances:
```yaml
backend:
  deploy:
    replicas: 3
```

Add load balancer (nginx or HAProxy) in front of backend services.

### Vertical Scaling

Increase resource limits:
```yaml
backend:
  deploy:
    resources:
      limits:
        cpus: '2'
        memory: 4G
      reservations:
        cpus: '1'
        memory: 2G
```

## Support

For issues or questions:
- Check logs: `docker-compose logs`
- Review troubleshooting section
- Contact DevOps team

## Version History

- v1.0.0 (2025-12-14): Initial deployment guide

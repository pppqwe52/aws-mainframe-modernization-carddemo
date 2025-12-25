# CI/CD Pipeline Documentation

## Overview

This document describes the GitHub Actions CI/CD pipeline for the CardDemo modernization project. The pipeline automates testing, code quality checks, Docker image building, and deployment to staging and production environments.

## 🆕 Updated Pipeline (Task 25)

The CI/CD pipeline has been updated with separate workflows for testing and deployment:

- **Testing Pipeline** (`.github/workflows/test.yml`) - Runs on all pushes and PRs
- **Deployment Pipeline** (`.github/workflows/deploy.yml`) - Runs on main/develop branches

For detailed information about the new implementation, see:
- **[IMPLEMENTATION_GUIDE.md](./IMPLEMENTATION_GUIDE.md)** - Comprehensive guide
- **[TASK_25_COMPLETION_SUMMARY.md](./TASK_25_COMPLETION_SUMMARY.md)** - Implementation summary

The original comprehensive workflow (`ci-cd.yml`) is still available but the new split workflows are recommended for better separation of concerns.

---

## Legacy Documentation

This document describes the original comprehensive CI/CD pipeline. The pipeline automates testing, code quality checks, Docker image building, and deployment to staging and production environments.

## Pipeline Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    GitHub Push/PR Event                     │
└────────────────────────┬────────────────────────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
        ▼                ▼                ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│   Backend    │  │   Frontend   │  │  Frontend    │
│    Tests     │  │    Tests     │  │   E2E Tests  │
└──────┬───────┘  └──────┬───────┘  └──────┬───────┘
       │                 │                 │
       └────────┬────────┴────────┬────────┘
                │                 │
                ▼                 ▼
        ┌──────────────┐  ┌──────────────┐
        │     Code     │  │    Build     │
        │   Quality    │  │   Docker     │
        │   Analysis   │  │   Images     │
        └──────┬───────┘  └──────┬───────┘
               │                 │
               └────────┬────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
        ▼                               ▼
┌──────────────────┐          ┌──────────────────┐
│  Deploy Staging  │          │ Deploy Production│
│  (develop branch)│          │   (main branch)  │
└──────────────────┘          └──────────────────┘
```

## Jobs Description

### 1. Backend Tests (`backend-test`)

**Purpose**: Run all backend unit and integration tests with PostgreSQL

**Steps**:
- Set up Java 17 and Maven
- Start PostgreSQL service container
- Run Maven tests with JaCoCo coverage
- Upload coverage reports to Codecov
- Archive test results

**Triggers**: All pushes and pull requests

**Requirements**: 
- Java 17
- PostgreSQL 15
- Maven 3.9+

### 2. Frontend Tests (`frontend-test`)

**Purpose**: Run frontend unit tests and code quality checks

**Steps**:
- Set up Node.js 18
- Install dependencies
- Run ESLint for code linting
- Run Prettier for code formatting check
- Run Vitest unit tests with coverage
- Upload coverage reports to Codecov
- Archive test results

**Triggers**: All pushes and pull requests

**Requirements**:
- Node.js 18+
- npm 9+

### 3. Frontend E2E Tests (`frontend-e2e`)

**Purpose**: Run end-to-end tests using Playwright

**Steps**:
- Set up Node.js 18
- Install dependencies and Playwright browsers
- Build frontend application
- Run Playwright E2E tests
- Upload test reports and screenshots

**Triggers**: All pushes and pull requests

**Requirements**:
- Node.js 18+
- Playwright with Chromium

### 4. Code Quality Analysis (`code-quality`)

**Purpose**: Perform static code analysis and quality checks

**Steps**:
- Run SonarQube analysis for backend (if configured)
- Run ESLint with detailed reporting for frontend
- Upload quality reports

**Triggers**: After backend and frontend tests pass

**Requirements**:
- SonarQube token (optional)
- Java 17 for backend analysis

### 5. Build Docker Images (`build-images`)

**Purpose**: Build and push Docker images to GitHub Container Registry

**Steps**:
- Set up Docker Buildx
- Log in to GitHub Container Registry
- Build backend Docker image
- Build frontend Docker image
- Push images with appropriate tags

**Triggers**: Only on push events (not PRs)

**Image Tags**:
- `branch-name` - Branch-based tag
- `branch-sha` - Branch + commit SHA
- `latest` - Only for default branch (main)

### 6. Deploy to Staging (`deploy-staging`)

**Purpose**: Deploy to staging environment on AWS ECS

**Steps**:
- Configure AWS credentials
- Update ECS services (backend and frontend)
- Wait for services to stabilize
- Run smoke tests
- Send Slack notification

**Triggers**: Only on push to `develop` branch

**Environment**: `staging`

**Requirements**:
- AWS credentials for staging
- ECS cluster: `carddemo-staging-cluster`
- Services: `carddemo-backend-service`, `carddemo-frontend-service`

### 7. Deploy to Production (`deploy-production`)

**Purpose**: Deploy to production environment on AWS ECS with blue-green deployment

**Steps**:
- Configure AWS credentials
- Create deployment backup
- Update ECS services with blue-green strategy
- Wait for services to stabilize
- Run production smoke tests
- Invalidate CloudFront cache
- Create GitHub release
- Send Slack notification

**Triggers**: Only on push to `main` branch

**Environment**: `production`

**Requirements**:
- AWS credentials for production
- ECS cluster: `carddemo-prod-cluster`
- Services: `carddemo-backend-service`, `carddemo-frontend-service`
- CloudFront distribution ID

## Required Secrets

### GitHub Secrets

Configure the following secrets in your GitHub repository settings:

#### Code Quality
- `SONAR_TOKEN` - SonarQube authentication token (optional)
- `SONAR_HOST_URL` - SonarQube server URL (optional)

#### AWS Staging Environment
- `AWS_ACCESS_KEY_ID_STAGING` - AWS access key for staging
- `AWS_SECRET_ACCESS_KEY_STAGING` - AWS secret key for staging
- `AWS_REGION_STAGING` - AWS region for staging (e.g., `us-east-1`)

#### AWS Production Environment
- `AWS_ACCESS_KEY_ID_PROD` - AWS access key for production
- `AWS_SECRET_ACCESS_KEY_PROD` - AWS secret key for production
- `AWS_REGION_PROD` - AWS region for production (e.g., `us-east-1`)
- `CLOUDFRONT_DISTRIBUTION_ID` - CloudFront distribution ID for cache invalidation

#### Notifications
- `SLACK_WEBHOOK_URL` - Slack webhook URL for deployment notifications (optional)

### GitHub Environments

Configure the following environments in your repository:

1. **staging**
   - URL: `https://staging.carddemo.example.com`
   - Protection rules: Optional reviewers

2. **production**
   - URL: `https://carddemo.example.com`
   - Protection rules: Required reviewers (recommended)

## Workflow Triggers

### Push Events
- **develop branch**: Runs all tests, builds images, deploys to staging
- **main branch**: Runs all tests, builds images, deploys to production
- **Other branches**: Runs all tests only

### Pull Request Events
- Runs all tests and code quality checks
- Does not build images or deploy

## Test Coverage Requirements

The pipeline enforces the following test coverage requirements:

- **Backend**: Minimum 80% line coverage (configured in pom.xml)
- **Frontend**: Minimum 80% line coverage (configured in vitest.config.ts)

Coverage reports are uploaded to Codecov for tracking over time.

## Deployment Strategy

### Staging Deployment
- **Strategy**: Rolling update
- **Trigger**: Automatic on push to `develop`
- **Rollback**: Manual via AWS ECS console

### Production Deployment
- **Strategy**: Blue-green deployment
- **Configuration**: 
  - `maximumPercent: 200` - Allows double capacity during deployment
  - `minimumHealthyPercent: 100` - Ensures zero downtime
- **Trigger**: Automatic on push to `main`
- **Rollback**: Manual via AWS ECS console or revert Git commit

## Smoke Tests

Both staging and production deployments include smoke tests:

1. **Backend Health Check**: `GET /actuator/health`
2. **Frontend Availability**: `GET /`

If smoke tests fail, the deployment is marked as failed, but services remain running.

## Notifications

Deployment status notifications are sent to Slack (if configured):

- Deployment started
- Deployment succeeded
- Deployment failed

## Monitoring and Logs

### GitHub Actions Logs
- View workflow runs in the "Actions" tab
- Download artifacts for test results and reports

### AWS CloudWatch Logs
- Backend logs: `/ecs/carddemo-backend`
- Frontend logs: `/ecs/carddemo-frontend`

### Application Monitoring
- Backend metrics: Prometheus endpoint at `/actuator/prometheus`
- Frontend errors: Browser console and Sentry (if configured)

## Troubleshooting

### Tests Failing
1. Check the test logs in GitHub Actions
2. Run tests locally: `mvn test` (backend) or `npm test` (frontend)
3. Fix failing tests and push again

### Build Failing
1. Check Docker build logs
2. Verify Dockerfile syntax
3. Test build locally: `docker build -t test .`

### Deployment Failing
1. Check AWS ECS service events
2. Verify AWS credentials and permissions
3. Check CloudWatch logs for application errors
4. Verify ECS task definitions and service configurations

### Smoke Tests Failing
1. Check application health endpoints
2. Verify network connectivity
3. Check application logs in CloudWatch
4. Verify environment variables and configuration

## Local Testing

### Test Backend Locally
```bash
cd 4_transform_code/backend
mvn clean test
```

### Test Frontend Locally
```bash
cd 4_transform_code/frontend
npm install
npm run lint
npm run test
npm run test:e2e
```

### Build Docker Images Locally
```bash
# Backend
cd 4_transform_code/backend
docker build -t carddemo-backend:local .

# Frontend
cd 4_transform_code/frontend
docker build -t carddemo-frontend:local .
```

## Best Practices

1. **Always create pull requests** for code changes
2. **Wait for CI checks to pass** before merging
3. **Review test coverage reports** to maintain quality
4. **Monitor deployment notifications** in Slack
5. **Test in staging** before deploying to production
6. **Keep secrets secure** and rotate regularly
7. **Document breaking changes** in commit messages

## Maintenance

### Updating Dependencies
- Backend: Update `pom.xml` and test
- Frontend: Update `package.json` and test
- GitHub Actions: Update action versions in workflow file

### Scaling
- Adjust ECS service desired count in AWS console
- Update deployment configuration for larger deployments

### Adding New Environments
1. Create new GitHub environment
2. Add AWS credentials as secrets
3. Add new deployment job in workflow file
4. Configure ECS cluster and services in AWS

## Support

For issues or questions:
1. Check GitHub Actions logs
2. Review this documentation
3. Contact DevOps team
4. Create an issue in the repository

---

**Last Updated**: 2025-12-15
**Version**: 1.0.0
**Maintained By**: DevOps Team

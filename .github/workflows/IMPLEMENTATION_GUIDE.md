# CI/CD Pipeline Implementation Guide

## Overview

This guide documents the implementation of the CI/CD pipeline for the CardDemo modernization project, fulfilling requirements 8.3, 8.5, and 11.5 from the design specification.

## Architecture

The CI/CD pipeline is split into two separate workflows:

1. **Testing Pipeline** (`test.yml`) - Runs on all pushes and pull requests
2. **Deployment Pipeline** (`deploy.yml`) - Runs on pushes to main/develop branches

This separation provides:
- Faster feedback for pull requests (tests only)
- Clear separation of concerns
- Independent execution and monitoring
- Better resource utilization

## Testing Pipeline (`test.yml`)

### Purpose
Validates code quality and functionality through automated testing.

### Jobs

#### 1. Backend Tests (`backend-test`)
**Requirements Validated:** 8.3, 11.5

**Features:**
- Runs unit tests with JUnit 5
- Runs integration tests with Spring Boot Test
- Uses PostgreSQL 15 and Redis 7 service containers
- Generates JaCoCo coverage reports
- Enforces 80% minimum coverage threshold
- Uploads coverage to Codecov
- Publishes test results with test-reporter
- Archives test artifacts for 30 days

**Environment:**
- Java 17 (Temurin distribution)
- Maven with caching
- PostgreSQL 15 Alpine
- Redis 7 Alpine

**Coverage Enforcement:**
```xml
<!-- pom.xml -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <configuration>
        <rules>
            <rule>
                <element>BUNDLE</element>
                <limits>
                    <limit>
                        <counter>LINE</counter>
                        <value>COVEREDRATIO</value>
                        <minimum>0.80</minimum>
                    </limit>
                </limits>
            </rule>
        </rules>
    </configuration>
</plugin>
```

#### 2. Frontend Tests (`frontend-test`)
**Requirements Validated:** 8.3, 11.5

**Features:**
- Runs ESLint for code quality
- Runs Prettier for code formatting
- Runs TypeScript type checking
- Runs Vitest unit tests with coverage
- Enforces 80% minimum coverage threshold
- Uploads coverage to Codecov
- Comments coverage on pull requests
- Archives test artifacts for 30 days

**Environment:**
- Node.js 18
- npm with caching

**Coverage Enforcement:**
```typescript
// vitest.config.ts
export default defineConfig({
  test: {
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html', 'lcov'],
      lines: 80,
      functions: 80,
      branches: 80,
      statements: 80,
      exclude: [
        'node_modules/',
        'dist/',
        '**/*.spec.ts',
        '**/*.test.ts'
      ]
    }
  }
})
```

#### 3. Frontend E2E Tests (`frontend-e2e`)
**Requirements Validated:** 8.3, 11.5

**Features:**
- Runs Playwright E2E tests
- Tests critical user flows
- Captures screenshots on failure
- Uploads test reports and screenshots
- Uses Chromium browser only (for speed)

**Environment:**
- Node.js 18
- Playwright with Chromium

#### 4. Test Summary (`test-summary`)
**Requirements Validated:** 8.3

**Features:**
- Aggregates results from all test jobs
- Fails if any test job fails
- Creates GitHub step summary with results table
- Provides clear pass/fail status

### Triggers

```yaml
on:
  push:
    branches:
      - main
      - develop
      - 'feature/**'
  pull_request:
    branches:
      - main
      - develop
```

### Failure Handling

- **Test Failures:** Build fails immediately, preventing deployment
- **Coverage Below Threshold:** Build fails, preventing deployment
- **Linting Errors:** Build fails, preventing deployment
- **Type Errors:** Build fails, preventing deployment

## Deployment Pipeline (`deploy.yml`)

### Purpose
Builds Docker images, pushes to ECR, and deploys to AWS ECS environments.

### Jobs

#### 1. Build and Push (`build-and-push`)
**Requirements Validated:** 8.3, 8.5

**Features:**
- Builds Docker images for backend and frontend
- Uses Docker Buildx for multi-platform builds
- Pushes images to Amazon ECR
- Tags images with branch name and commit SHA
- Scans images for vulnerabilities with Trivy
- Uploads security scan results to GitHub Security
- Uses layer caching for faster builds
- Outputs image URIs for deployment jobs

**Image Tagging Strategy:**
```
{branch}-{short-sha}  # e.g., main-a1b2c3d
latest                # Only for main branch
```

**Security Scanning:**
- Uses Aqua Security Trivy
- Scans for OS vulnerabilities
- Scans for application dependencies
- Uploads SARIF results to GitHub Security tab

#### 2. Deploy to Staging (`deploy-staging`)
**Requirements Validated:** 8.3, 8.5

**Triggers:**
- Automatic on push to `develop` branch
- Manual via workflow_dispatch

**Features:**
- Downloads current task definitions from ECS
- Updates task definitions with new images
- Deploys to ECS with rolling update strategy
- Waits for service stability (10 minutes timeout)
- Runs comprehensive smoke tests
- Creates deployment summary
- Sends Slack notification

**Smoke Tests:**
1. Backend health check (`/actuator/health`)
2. Frontend availability check
3. API authentication endpoint check

**Environment:**
- Name: `staging`
- URL: `https://staging.carddemo.example.com`
- Cluster: `carddemo-staging-cluster`
- Services: `carddemo-backend-service`, `carddemo-frontend-service`

#### 3. Deploy to Production (`deploy-production`)
**Requirements Validated:** 8.3, 8.5

**Triggers:**
- Automatic on push to `main` branch
- Manual via workflow_dispatch

**Features:**
- Creates backup of current deployment
- Downloads current task definitions from ECS
- Updates task definitions with new images
- Deploys to ECS with blue-green deployment strategy
- Waits for service stability (15 minutes timeout)
- Runs comprehensive smoke tests (including DB and Redis)
- Invalidates CloudFront cache
- Creates GitHub release with version tag
- Creates deployment summary with rollback instructions
- Sends Slack notification

**Smoke Tests:**
1. Backend health check (`/actuator/health`)
2. Frontend availability check
3. API authentication endpoint check
4. Database connectivity check
5. Redis connectivity check

**Blue-Green Deployment:**
```yaml
codedeploy-appspec: appspec-backend.json
codedeploy-application: carddemo-backend
codedeploy-deployment-group: carddemo-backend-dg
```

**Environment:**
- Name: `production`
- URL: `https://carddemo.example.com`
- Cluster: `carddemo-prod-cluster`
- Services: `carddemo-backend-service`, `carddemo-frontend-service`
- Requires manual approval (configured in GitHub environment settings)

### Deployment Strategy Comparison

| Aspect | Staging | Production |
|--------|---------|------------|
| Strategy | Rolling Update | Blue-Green |
| Downtime | Minimal | Zero |
| Rollback | Manual | Automatic |
| Approval | None | Required |
| Timeout | 10 minutes | 15 minutes |
| Smoke Tests | Basic | Comprehensive |

## Required Secrets

### AWS Credentials
- `AWS_DEPLOY_ROLE_ARN` - IAM role ARN for deployment (uses OIDC)
- `AWS_ACCOUNT_ID` - AWS account ID for ECR registry
- `CLOUDFRONT_DISTRIBUTION_ID` - CloudFront distribution ID (production only)

### Code Coverage
- `CODECOV_TOKEN` - Codecov upload token

### Notifications
- `SLACK_WEBHOOK_URL` - Slack webhook for deployment notifications (optional)

### GitHub Environments

Configure in repository settings → Environments:

**Staging:**
- Protection rules: None (auto-deploy)
- Environment secrets: None (uses repository secrets)

**Production:**
- Protection rules: Required reviewers (recommended)
- Wait timer: 5 minutes (recommended)
- Environment secrets: None (uses repository secrets)

## AWS IAM Permissions

The deployment role needs the following permissions:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ecr:GetAuthorizationToken",
        "ecr:BatchCheckLayerAvailability",
        "ecr:GetDownloadUrlForLayer",
        "ecr:BatchGetImage",
        "ecr:PutImage",
        "ecr:InitiateLayerUpload",
        "ecr:UploadLayerPart",
        "ecr:CompleteLayerUpload"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "ecs:DescribeTaskDefinition",
        "ecs:RegisterTaskDefinition",
        "ecs:DescribeServices",
        "ecs:UpdateService",
        "ecs:DescribeTasks"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "iam:PassRole"
      ],
      "Resource": "arn:aws:iam::*:role/ecsTaskExecutionRole"
    },
    {
      "Effect": "Allow",
      "Action": [
        "cloudfront:CreateInvalidation"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "codedeploy:CreateDeployment",
        "codedeploy:GetDeployment",
        "codedeploy:GetDeploymentConfig",
        "codedeploy:GetApplicationRevision",
        "codedeploy:RegisterApplicationRevision"
      ],
      "Resource": "*"
    }
  ]
}
```

## Monitoring and Observability

### GitHub Actions Logs
- View workflow runs in Actions tab
- Download artifacts for detailed analysis
- Review step summaries for quick overview

### Codecov Integration
- Track coverage trends over time
- View coverage reports per commit
- Get coverage comments on pull requests

### GitHub Security
- View Trivy scan results in Security tab
- Track vulnerabilities over time
- Get alerts for critical vulnerabilities

### Slack Notifications
- Deployment started/completed/failed
- Includes deployment details and images
- Links to workflow run

## Troubleshooting

### Tests Failing

**Symptom:** Test job fails

**Solutions:**
1. Check test logs in GitHub Actions
2. Run tests locally: `mvn test` or `npm test`
3. Check for environment-specific issues
4. Verify service containers are healthy

### Coverage Below Threshold

**Symptom:** JaCoCo or Vitest fails with coverage error

**Solutions:**
1. Add more unit tests
2. Remove unnecessary exclusions
3. Test edge cases and error paths
4. Review coverage report to identify gaps

### Build Failing

**Symptom:** Docker build fails

**Solutions:**
1. Check Dockerfile syntax
2. Verify base images are accessible
3. Test build locally: `docker build -t test .`
4. Check for missing dependencies

### Deployment Failing

**Symptom:** ECS deployment fails or times out

**Solutions:**
1. Check ECS service events in AWS console
2. Review CloudWatch logs for application errors
3. Verify task definition is valid
4. Check security groups and network configuration
5. Verify IAM role permissions

### Smoke Tests Failing

**Symptom:** Smoke tests fail after deployment

**Solutions:**
1. Check application health endpoints
2. Review CloudWatch logs
3. Verify environment variables
4. Check database and Redis connectivity
5. Verify ALB target group health

### Image Scan Failures

**Symptom:** Trivy finds critical vulnerabilities

**Solutions:**
1. Update base images to latest versions
2. Update application dependencies
3. Apply security patches
4. Review and accept known false positives

## Best Practices

### Development Workflow

1. **Create feature branch** from `develop`
2. **Make changes** and commit frequently
3. **Push to GitHub** - triggers test pipeline
4. **Fix any test failures** before creating PR
5. **Create pull request** to `develop`
6. **Wait for CI checks** to pass
7. **Get code review** and approval
8. **Merge to develop** - triggers staging deployment
9. **Test in staging** environment
10. **Create PR to main** for production
11. **Get approval** and merge - triggers production deployment

### Testing Strategy

- Write tests before or alongside code (TDD)
- Aim for >80% coverage on new code
- Test edge cases and error conditions
- Use property-based testing for complex logic
- Run tests locally before pushing

### Deployment Strategy

- Always deploy to staging first
- Test thoroughly in staging
- Monitor staging for at least 24 hours
- Deploy to production during business hours
- Have rollback plan ready
- Monitor production closely after deployment

### Security

- Rotate AWS credentials regularly
- Use OIDC for AWS authentication (no long-lived keys)
- Review security scan results
- Keep dependencies up to date
- Use secrets for sensitive data
- Enable branch protection rules

## Maintenance

### Updating Dependencies

**Backend:**
```bash
cd 4_transform_code/backend
mvn versions:display-dependency-updates
mvn versions:use-latest-versions
mvn test
```

**Frontend:**
```bash
cd 4_transform_code/frontend
npm outdated
npm update
npm test
```

### Updating GitHub Actions

Check for action updates:
```yaml
# Update from v3 to v4
- uses: actions/checkout@v3  # Old
- uses: actions/checkout@v4  # New
```

### Scaling

**Increase test parallelization:**
```yaml
strategy:
  matrix:
    test-group: [unit, integration, e2e]
```

**Increase deployment capacity:**
- Adjust ECS service desired count
- Update auto-scaling policies
- Increase deployment timeout

## Metrics and KPIs

Track these metrics to measure pipeline effectiveness:

- **Build Time:** Target < 10 minutes
- **Test Success Rate:** Target > 95%
- **Deployment Frequency:** Track per week
- **Deployment Success Rate:** Target > 98%
- **Mean Time to Recovery (MTTR):** Target < 30 minutes
- **Code Coverage:** Target > 80%

## Support

For issues or questions:
1. Check this documentation
2. Review GitHub Actions logs
3. Check AWS CloudWatch logs
4. Contact DevOps team
5. Create issue in repository

---

**Last Updated:** 2025-12-25
**Version:** 2.0.0
**Maintained By:** DevOps Team

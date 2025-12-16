# Deployment Automation Guide

## Overview

This document describes the automated deployment process for the CardDemo modernization project using GitHub Actions and AWS ECS. The deployment pipeline is fully automated with separate configurations for staging and production environments.

## Deployment Environments

### Staging Environment

- **Branch**: `develop`
- **URL**: https://staging.carddemo.example.com
- **API URL**: https://staging-api.carddemo.example.com
- **Deployment Strategy**: Rolling update
- **Auto-deploy**: Yes (on push to develop)
- **Approval Required**: No
- **AWS Cluster**: carddemo-staging-cluster
- **Services**: 
  - carddemo-backend-service
  - carddemo-frontend-service

### Production Environment

- **Branch**: `main`
- **URL**: https://carddemo.example.com
- **API URL**: https://api.carddemo.example.com
- **Deployment Strategy**: Blue-green deployment
- **Auto-deploy**: Yes (on push to main)
- **Approval Required**: Yes (configured in GitHub)
- **AWS Cluster**: carddemo-prod-cluster
- **Services**: 
  - carddemo-backend-service
  - carddemo-frontend-service

## Deployment Workflow

### Staging Deployment Process

```
1. Developer pushes to develop branch
   ↓
2. CI/CD pipeline runs all tests
   - Backend unit tests
   - Frontend unit tests
   - Frontend E2E tests
   - Code quality checks
   ↓
3. Tests pass → Build Docker images
   - Backend image: ghcr.io/{repo}/backend:develop-{sha}
   - Frontend image: ghcr.io/{repo}/frontend:develop-{sha}
   ↓
4. Push images to GitHub Container Registry
   ↓
5. Deploy to AWS ECS (staging cluster)
   - Update backend service
   - Update frontend service
   ↓
6. Wait for services to stabilize
   - AWS ECS wait command
   - Timeout: 10 minutes
   ↓
7. Run smoke tests
   - Health check: https://staging-api.carddemo.example.com/actuator/health
   - Frontend check: https://staging.carddemo.example.com
   ↓
8. Send Slack notification
   - Success or failure status
```

### Production Deployment Process

```
1. Developer creates PR from develop to main
   ↓
2. CI/CD pipeline runs all tests
   - Backend unit tests
   - Frontend unit tests
   - Frontend E2E tests
   - Code quality checks
   ↓
3. Code review and approval
   - At least 1 reviewer required
   - All checks must pass
   ↓
4. Merge to main branch
   ↓
5. CI/CD pipeline runs all tests again
   ↓
6. Tests pass → Build Docker images
   - Backend image: ghcr.io/{repo}/backend:main-{sha}
   - Frontend image: ghcr.io/{repo}/frontend:main-{sha}
   - Also tagged as :latest
   ↓
7. Push images to GitHub Container Registry
   ↓
8. Create deployment backup
   - Save current ECS service configuration
   ↓
9. Deploy to AWS ECS (production cluster)
   - Blue-green deployment strategy
   - maximumPercent: 200
   - minimumHealthyPercent: 100
   - Zero downtime deployment
   ↓
10. Wait for backend to stabilize
    - AWS ECS wait command
    - Timeout: 15 minutes
    ↓
11. Deploy frontend service
    - Same blue-green strategy
    ↓
12. Wait for frontend to stabilize
    ↓
13. Run production smoke tests
    - Health check: https://api.carddemo.example.com/actuator/health
    - Frontend check: https://carddemo.example.com
    ↓
14. Invalidate CloudFront cache
    - Clear all cached content
    ↓
15. Create GitHub release
    - Tag: v{run_number}
    - Include image references
    ↓
16. Send Slack notification
    - Success or failure status
```

## Deployment Configuration

### GitHub Actions Workflow

The deployment is configured in `.github/workflows/ci-cd.yml` with the following jobs:

1. **backend-test**: Run backend unit tests with PostgreSQL
2. **frontend-test**: Run frontend unit tests and linting
3. **frontend-e2e**: Run Playwright E2E tests
4. **code-quality**: Run SonarQube and ESLint analysis
5. **build-images**: Build and push Docker images
6. **deploy-staging**: Deploy to staging environment (develop branch only)
7. **deploy-production**: Deploy to production environment (main branch only)

### ECS Service Configuration

#### Staging Environment

```yaml
Cluster: carddemo-staging-cluster
Region: us-east-1 (configurable)

Backend Service:
  Name: carddemo-backend-service
  Task Definition: carddemo-backend-task
  Desired Count: 2
  Deployment Configuration:
    maximumPercent: 200
    minimumHealthyPercent: 50
  
Frontend Service:
  Name: carddemo-frontend-service
  Task Definition: carddemo-frontend-task
  Desired Count: 2
  Deployment Configuration:
    maximumPercent: 200
    minimumHealthyPercent: 50
```

#### Production Environment

```yaml
Cluster: carddemo-prod-cluster
Region: us-east-1 (configurable)

Backend Service:
  Name: carddemo-backend-service
  Task Definition: carddemo-backend-task
  Desired Count: 4
  Deployment Configuration:
    maximumPercent: 200
    minimumHealthyPercent: 100
  
Frontend Service:
  Name: carddemo-frontend-service
  Task Definition: carddemo-frontend-task
  Desired Count: 4
  Deployment Configuration:
    maximumPercent: 200
    minimumHealthyPercent: 100
```

## Required GitHub Secrets

### Staging Environment Secrets

```
AWS_ACCESS_KEY_ID_STAGING       # AWS access key for staging
AWS_SECRET_ACCESS_KEY_STAGING   # AWS secret key for staging
AWS_REGION_STAGING              # AWS region (e.g., us-east-1)
```

### Production Environment Secrets

```
AWS_ACCESS_KEY_ID_PROD          # AWS access key for production
AWS_SECRET_ACCESS_KEY_PROD      # AWS secret key for production
AWS_REGION_PROD                 # AWS region (e.g., us-east-1)
CLOUDFRONT_DISTRIBUTION_ID      # CloudFront distribution ID
```

### Optional Secrets

```
SONAR_TOKEN                     # SonarQube authentication token
SONAR_HOST_URL                  # SonarQube server URL
SLACK_WEBHOOK_URL               # Slack webhook for notifications
```

## Setting Up GitHub Secrets

1. Navigate to your GitHub repository
2. Go to Settings → Secrets and variables → Actions
3. Click "New repository secret"
4. Add each secret with its corresponding value

### AWS Credentials Setup

```bash
# Create IAM user for staging deployment
aws iam create-user --user-name github-actions-staging

# Attach necessary policies
aws iam attach-user-policy \
  --user-name github-actions-staging \
  --policy-arn arn:aws:iam::aws:policy/AmazonECS_FullAccess

aws iam attach-user-policy \
  --user-name github-actions-staging \
  --policy-arn arn:aws:iam::aws:policy/AmazonEC2ContainerRegistryPowerUser

# Create access key
aws iam create-access-key --user-name github-actions-staging

# Repeat for production user
aws iam create-user --user-name github-actions-production
# ... attach policies and create access key
```

## GitHub Environment Configuration

### Setting Up Environments

1. Navigate to Settings → Environments
2. Create "staging" environment:
   - No protection rules
   - Add staging URL: https://staging.carddemo.example.com
3. Create "production" environment:
   - Enable "Required reviewers" (at least 1)
   - Add production URL: https://carddemo.example.com
   - Optional: Add deployment branch rule (main only)

## Deployment Strategies

### Rolling Update (Staging)

- Gradually replaces old tasks with new tasks
- Faster deployment
- Acceptable for staging environment
- May have brief service interruption

### Blue-Green Deployment (Production)

- Runs new version alongside old version
- Switches traffic only when new version is healthy
- Zero downtime
- Easy rollback capability
- Requires double the resources temporarily

## Smoke Tests

### Staging Smoke Tests

```bash
# Backend health check
curl -f https://staging-api.carddemo.example.com/actuator/health

# Frontend availability check
curl -f https://staging.carddemo.example.com
```

### Production Smoke Tests

```bash
# Backend health check
curl -f https://api.carddemo.example.com/actuator/health

# Frontend availability check
curl -f https://carddemo.example.com

# Additional checks can be added:
# - Database connectivity
# - External service integration
# - Critical API endpoints
```

## Rollback Procedures

### Automatic Rollback

ECS automatically rolls back if:
- New tasks fail health checks
- Deployment circuit breaker is triggered
- Service becomes unstable

### Manual Rollback

#### Option 1: Revert Git Commit

```bash
# Revert the problematic commit
git revert <commit-hash>
git push origin main

# This triggers a new deployment with the previous code
```

#### Option 2: Redeploy Previous Task Definition

```bash
# List task definitions
aws ecs list-task-definitions \
  --family-prefix carddemo-backend \
  --sort DESC

# Update service to use previous task definition
aws ecs update-service \
  --cluster carddemo-prod-cluster \
  --service carddemo-backend-service \
  --task-definition carddemo-backend-task:PREVIOUS_REVISION
```

#### Option 3: Use Deployment Backup

```bash
# The deployment backup is created before each production deployment
# Restore from backup if needed (manual process)
```

## Monitoring Deployment

### GitHub Actions UI

1. Go to Actions tab in GitHub repository
2. Click on the running workflow
3. Monitor each job's progress
4. View logs for detailed information

### AWS ECS Console

1. Navigate to ECS → Clusters
2. Select the appropriate cluster
3. Click on the service
4. View "Deployments" tab
5. Monitor task status and events

### AWS CloudWatch

```bash
# View ECS service logs
aws logs tail /ecs/carddemo-backend --follow

# View deployment events
aws ecs describe-services \
  --cluster carddemo-prod-cluster \
  --services carddemo-backend-service \
  --query 'services[0].events[0:10]'
```

## Troubleshooting

### Deployment Fails at Build Stage

**Symptoms**: Docker image build fails

**Solutions**:
1. Check build logs in GitHub Actions
2. Verify Dockerfile syntax
3. Ensure all dependencies are available
4. Check for disk space issues

### Deployment Fails at ECS Update

**Symptoms**: ECS service update fails

**Solutions**:
1. Verify AWS credentials are correct
2. Check IAM permissions
3. Verify cluster and service names
4. Check ECS service logs in CloudWatch

### Smoke Tests Fail

**Symptoms**: Health checks return errors

**Solutions**:
1. Check application logs in CloudWatch
2. Verify environment variables are set correctly
3. Check database connectivity
4. Verify security group rules
5. Check ALB target group health

### Services Don't Stabilize

**Symptoms**: Deployment times out waiting for stability

**Solutions**:
1. Check task health check configuration
2. Verify container startup time
3. Check resource allocation (CPU/memory)
4. Review application startup logs
5. Increase deployment timeout if needed

## Best Practices

### Before Deployment

1. ✅ Run all tests locally
2. ✅ Test in staging environment first
3. ✅ Review all changes in PR
4. ✅ Ensure database migrations are backward compatible
5. ✅ Verify environment variables are configured

### During Deployment

1. ✅ Monitor deployment progress
2. ✅ Watch application logs
3. ✅ Check metrics and alarms
4. ✅ Be ready to rollback if issues arise
5. ✅ Communicate with team about deployment

### After Deployment

1. ✅ Verify smoke tests passed
2. ✅ Check application functionality
3. ✅ Monitor error rates and performance
4. ✅ Review deployment logs
5. ✅ Update documentation if needed

## Deployment Schedule

### Recommended Schedule

- **Staging**: Deploy anytime (automated on push to develop)
- **Production**: 
  - Preferred: Tuesday-Thursday, 10 AM - 2 PM EST
  - Avoid: Fridays, weekends, holidays
  - Avoid: During peak business hours

### Emergency Deployments

For critical bug fixes or security patches:
1. Follow expedited review process
2. Deploy to staging first
3. Run smoke tests
4. Deploy to production with monitoring
5. Document the emergency deployment

## Notifications

### Slack Notifications

Deployment status is sent to Slack (if configured):
- ✅ Deployment started
- ✅ Deployment succeeded
- ❌ Deployment failed
- ⚠️ Smoke tests failed

### Email Notifications

GitHub can send email notifications for:
- Workflow failures
- Deployment status
- Required reviews

Configure in: Settings → Notifications

## Metrics and Monitoring

### Key Metrics to Monitor

1. **Deployment Frequency**: How often we deploy
2. **Deployment Duration**: Time from commit to production
3. **Deployment Success Rate**: Percentage of successful deployments
4. **Mean Time to Recovery (MTTR)**: Time to recover from failures
5. **Change Failure Rate**: Percentage of deployments causing issues

### Monitoring Tools

- **GitHub Actions**: Workflow execution and logs
- **AWS CloudWatch**: Application logs and metrics
- **AWS ECS**: Service health and task status
- **Application Performance Monitoring (APM)**: Optional (e.g., New Relic, Datadog)

## Security Considerations

### Secrets Management

- ✅ Never commit secrets to repository
- ✅ Use GitHub Secrets for sensitive data
- ✅ Rotate AWS credentials regularly
- ✅ Use least privilege IAM policies
- ✅ Enable MFA for AWS accounts

### Image Security

- ✅ Scan Docker images for vulnerabilities
- ✅ Use official base images
- ✅ Keep dependencies up to date
- ✅ Sign and verify images
- ✅ Use private container registry

### Network Security

- ✅ Use VPC with private subnets
- ✅ Configure security groups properly
- ✅ Enable AWS WAF for ALB
- ✅ Use HTTPS/TLS for all traffic
- ✅ Implement rate limiting

## Compliance and Audit

### Audit Trail

All deployments are tracked:
- Git commit history
- GitHub Actions workflow runs
- AWS CloudTrail logs
- ECS deployment history

### Compliance Requirements

- ✅ All changes require code review
- ✅ All tests must pass before deployment
- ✅ Production deployments require approval
- ✅ Deployment logs are retained
- ✅ Rollback procedures are documented

## Cost Optimization

### Staging Environment

- Use smaller instance types
- Reduce task count (2 tasks per service)
- Consider spot instances for non-critical workloads
- Schedule shutdown during off-hours (optional)

### Production Environment

- Right-size instances based on metrics
- Use reserved instances for predictable workloads
- Enable auto-scaling based on demand
- Optimize Docker images for size
- Use CloudFront caching effectively

## Future Enhancements

### Planned Improvements

1. **Canary Deployments**: Gradual rollout to subset of users
2. **Feature Flags**: Enable/disable features without deployment
3. **Automated Performance Testing**: Load testing in staging
4. **Automated Security Scanning**: SAST/DAST in pipeline
5. **Multi-Region Deployment**: Deploy to multiple AWS regions
6. **Database Migration Automation**: Automated schema updates
7. **Chaos Engineering**: Automated resilience testing

## Support and Contact

For deployment issues or questions:
- **DevOps Team**: devops@example.com
- **On-Call Engineer**: Use PagerDuty
- **Documentation**: This guide and AWS documentation
- **Slack Channel**: #carddemo-deployments

## References

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [AWS ECS Documentation](https://docs.aws.amazon.com/ecs/)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [Blue-Green Deployment](https://docs.aws.amazon.com/whitepapers/latest/blue-green-deployments/welcome.html)
- [Project README](../README.md)
- [Deployment Guide](./deployment-guide.md)
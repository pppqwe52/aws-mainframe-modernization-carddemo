# CI/CD Pipeline Setup Checklist

Use this checklist to ensure your CI/CD pipeline is properly configured and ready for use.

## ✅ Pre-Deployment Checklist

### 1. GitHub Repository Configuration

- [ ] Repository has Actions enabled
- [ ] Branch protection rules configured for `main` and `develop`
- [ ] Required status checks enabled for pull requests
- [ ] Merge requirements configured (e.g., require reviews)

### 2. GitHub Secrets Configuration

Run `./github/workflows/setup-secrets.sh` or manually configure:

**Required Secrets:**
- [ ] `AWS_DEPLOY_ROLE_ARN` - IAM role ARN for deployment
- [ ] `AWS_ACCOUNT_ID` - AWS account ID (12 digits)
- [ ] `CLOUDFRONT_DISTRIBUTION_ID` - CloudFront distribution ID

**Optional Secrets:**
- [ ] `CODECOV_TOKEN` - For coverage tracking
- [ ] `SLACK_WEBHOOK_URL` - For deployment notifications

**Verify secrets:**
```bash
gh secret list
```

### 3. GitHub Environments Configuration

**Staging Environment:**
- [ ] Environment name: `staging`
- [ ] Environment URL: `https://staging.carddemo.example.com`
- [ ] Protection rules: None (or optional reviewers)
- [ ] No deployment branches restriction

**Production Environment:**
- [ ] Environment name: `production`
- [ ] Environment URL: `https://carddemo.example.com`
- [ ] Protection rules: Required reviewers (at least 1)
- [ ] Wait timer: 5 minutes (recommended)
- [ ] Deployment branches: Only `main` branch

**Verify environments:**
```bash
gh api repos/:owner/:repo/environments | jq '.environments[].name'
```

### 4. AWS Infrastructure - Staging

**ECS Resources:**
- [ ] Cluster: `carddemo-staging-cluster` exists
- [ ] Service: `carddemo-backend-service` exists
- [ ] Service: `carddemo-frontend-service` exists
- [ ] Task Definition: `carddemo-backend-staging` exists
- [ ] Task Definition: `carddemo-frontend-staging` exists

**Network Resources:**
- [ ] VPC with private subnets configured
- [ ] Security groups allow traffic from ALB
- [ ] NAT Gateway for outbound internet access
- [ ] ALB with target groups configured

**Database Resources:**
- [ ] RDS PostgreSQL instance running
- [ ] ElastiCache Redis cluster running
- [ ] Security groups allow ECS access
- [ ] Connection strings in AWS Secrets Manager

**ECR Repositories:**
- [ ] Repository: `carddemo-backend` exists
- [ ] Repository: `carddemo-frontend` exists
- [ ] Repositories have lifecycle policies

**Verify staging:**
```bash
aws ecs describe-clusters --clusters carddemo-staging-cluster
aws ecs describe-services --cluster carddemo-staging-cluster --services carddemo-backend-service carddemo-frontend-service
```

### 5. AWS Infrastructure - Production

**ECS Resources:**
- [ ] Cluster: `carddemo-prod-cluster` exists
- [ ] Service: `carddemo-backend-service` exists
- [ ] Service: `carddemo-frontend-service` exists
- [ ] Task Definition: `carddemo-backend-production` exists
- [ ] Task Definition: `carddemo-frontend-production` exists

**CodeDeploy Resources:**
- [ ] Application: `carddemo-backend` exists
- [ ] Application: `carddemo-frontend` exists
- [ ] Deployment Group: `carddemo-backend-dg` exists
- [ ] Deployment Group: `carddemo-frontend-dg` exists
- [ ] Blue-green deployment configuration set

**Network Resources:**
- [ ] VPC with private subnets configured
- [ ] Security groups allow traffic from ALB
- [ ] NAT Gateway for outbound internet access
- [ ] ALB with target groups configured
- [ ] CloudFront distribution configured

**Database Resources:**
- [ ] RDS PostgreSQL Multi-AZ instance running
- [ ] ElastiCache Redis cluster running
- [ ] Automated backups enabled
- [ ] Security groups allow ECS access

**Verify production:**
```bash
aws ecs describe-clusters --clusters carddemo-prod-cluster
aws ecs describe-services --cluster carddemo-prod-cluster --services carddemo-backend-service carddemo-frontend-service
aws deploy list-applications
```

### 6. AWS IAM Permissions

**Deployment Role:**
- [ ] IAM role for GitHub Actions OIDC exists
- [ ] Trust policy allows GitHub Actions
- [ ] ECR permissions (push, pull images)
- [ ] ECS permissions (update services, register task definitions)
- [ ] IAM PassRole permission for task execution role
- [ ] CloudFront invalidation permission
- [ ] CodeDeploy permissions (for production)

**Verify IAM role:**
```bash
aws iam get-role --role-name GitHubActionsDeployRole
aws iam list-attached-role-policies --role-name GitHubActionsDeployRole
```

### 7. AppSpec Files Configuration

- [ ] `.github/workflows/appspec-backend.json` updated with:
  - [ ] Correct subnet IDs
  - [ ] Correct security group IDs
  - [ ] Lambda function ARNs (if using hooks)

- [ ] `.github/workflows/appspec-frontend.json` updated with:
  - [ ] Correct subnet IDs
  - [ ] Correct security group IDs
  - [ ] Lambda function ARNs (if using hooks)

### 8. Application Configuration

**Backend:**
- [ ] `application.yml` configured for all profiles
- [ ] Database connection strings in Secrets Manager
- [ ] Redis connection strings in Secrets Manager
- [ ] JWT secret in Secrets Manager
- [ ] Flyway migrations ready

**Frontend:**
- [ ] Environment variables configured in Dockerfile
- [ ] API base URL configured
- [ ] Build process tested locally

**Verify locally:**
```bash
cd 4_transform_code/backend && mvn clean package
cd 4_transform_code/frontend && npm run build
```

### 9. Testing Configuration

**Backend Tests:**
- [ ] JUnit tests pass locally
- [ ] Integration tests pass locally
- [ ] JaCoCo coverage ≥ 80%
- [ ] Test database configuration correct

**Frontend Tests:**
- [ ] Vitest tests pass locally
- [ ] ESLint passes
- [ ] Prettier check passes
- [ ] Type checking passes
- [ ] Coverage ≥ 80%
- [ ] Playwright E2E tests configured

**Verify tests:**
```bash
cd 4_transform_code/backend && mvn test
cd 4_transform_code/frontend && npm test
```

### 10. Monitoring and Observability

**CloudWatch:**
- [ ] Log groups created for ECS tasks
- [ ] Alarms configured for high CPU
- [ ] Alarms configured for high memory
- [ ] Alarms configured for high error rate
- [ ] SNS topics for alarm notifications

**Application Monitoring:**
- [ ] Health endpoints accessible
- [ ] Metrics endpoints accessible
- [ ] Structured logging configured

**Verify monitoring:**
```bash
curl https://staging-api.carddemo.example.com/actuator/health
curl https://staging-api.carddemo.example.com/actuator/metrics
```

## ✅ First Deployment Checklist

### Before First Test Run

- [ ] All above items completed
- [ ] Team notified about pipeline setup
- [ ] Rollback plan documented
- [ ] On-call engineer available

### Test Pipeline Run

1. **Create Test Branch:**
   ```bash
   git checkout -b test/ci-cd-pipeline
   echo "# CI/CD Test" >> README.md
   git add .
   git commit -m "test: trigger CI/CD pipeline"
   git push origin test/ci-cd-pipeline
   ```

2. **Verify Test Pipeline:**
   - [ ] Backend tests pass
   - [ ] Frontend tests pass
   - [ ] Frontend E2E tests pass
   - [ ] Coverage reports uploaded
   - [ ] Test summary generated
   - [ ] No errors in logs

3. **Create Pull Request:**
   - [ ] PR created to `develop`
   - [ ] CI checks pass
   - [ ] Coverage comment appears
   - [ ] No security vulnerabilities found

### First Staging Deployment

1. **Merge to Develop:**
   ```bash
   git checkout develop
   git merge test/ci-cd-pipeline
   git push origin develop
   ```

2. **Monitor Deployment:**
   - [ ] Build and push job completes
   - [ ] Images pushed to ECR
   - [ ] Security scans complete
   - [ ] Staging deployment starts
   - [ ] ECS services update
   - [ ] Services reach stable state
   - [ ] Smoke tests pass
   - [ ] Slack notification received (if configured)

3. **Verify Staging:**
   - [ ] Backend health check: `https://staging-api.carddemo.example.com/actuator/health`
   - [ ] Frontend accessible: `https://staging.carddemo.example.com`
   - [ ] Can login to application
   - [ ] Can perform basic operations
   - [ ] Logs appear in CloudWatch

### First Production Deployment

1. **Create Production PR:**
   ```bash
   git checkout main
   git merge develop
   git push origin main
   ```

2. **Approve Deployment:**
   - [ ] PR reviewed and approved
   - [ ] Required reviewers approve deployment
   - [ ] Wait timer completes (if configured)

3. **Monitor Deployment:**
   - [ ] Build and push job completes
   - [ ] Production deployment starts
   - [ ] Backup created
   - [ ] Blue-green deployment executes
   - [ ] Services reach stable state
   - [ ] Smoke tests pass
   - [ ] CloudFront cache invalidated
   - [ ] GitHub release created
   - [ ] Slack notification received (if configured)

4. **Verify Production:**
   - [ ] Backend health check: `https://api.carddemo.example.com/actuator/health`
   - [ ] Frontend accessible: `https://carddemo.example.com`
   - [ ] Can login to application
   - [ ] Can perform basic operations
   - [ ] Database connectivity confirmed
   - [ ] Redis connectivity confirmed
   - [ ] Logs appear in CloudWatch
   - [ ] No errors in logs

5. **Post-Deployment:**
   - [ ] Monitor for 30 minutes
   - [ ] Check error rates
   - [ ] Check response times
   - [ ] Verify all features working
   - [ ] Team notified of successful deployment

## ✅ Ongoing Maintenance Checklist

### Weekly

- [ ] Review failed workflow runs
- [ ] Check coverage trends in Codecov
- [ ] Review security scan results
- [ ] Check CloudWatch alarms

### Monthly

- [ ] Update dependencies (backend and frontend)
- [ ] Review and update GitHub Actions versions
- [ ] Rotate AWS credentials
- [ ] Review and optimize workflow performance
- [ ] Update documentation if needed

### Quarterly

- [ ] Review and update IAM policies
- [ ] Test disaster recovery procedures
- [ ] Review and update monitoring alerts
- [ ] Conduct security audit
- [ ] Review and optimize costs

## 🆘 Troubleshooting Checklist

### Tests Failing

- [ ] Check GitHub Actions logs
- [ ] Run tests locally
- [ ] Check for environment differences
- [ ] Verify service containers are healthy
- [ ] Check test database configuration

### Deployment Failing

- [ ] Check ECS service events
- [ ] Review CloudWatch logs
- [ ] Verify task definition is valid
- [ ] Check security groups
- [ ] Verify IAM permissions
- [ ] Check network connectivity

### Smoke Tests Failing

- [ ] Check application health endpoints
- [ ] Review application logs
- [ ] Verify environment variables
- [ ] Check database connectivity
- [ ] Check Redis connectivity
- [ ] Verify ALB target group health

## 📚 Documentation References

- [ ] Read [QUICK_START.md](./QUICK_START.md)
- [ ] Read [IMPLEMENTATION_GUIDE.md](./IMPLEMENTATION_GUIDE.md)
- [ ] Review [PIPELINE_DIAGRAM.md](./PIPELINE_DIAGRAM.md)
- [ ] Bookmark [README.md](./README.md)

## ✅ Sign-Off

**Setup Completed By:** ___________________

**Date:** ___________________

**Verified By:** ___________________

**Date:** ___________________

**Notes:**
```
[Add any notes about the setup process, issues encountered, or deviations from standard configuration]
```

---

**Next Steps After Completion:**
1. Train team on CI/CD workflow
2. Document any custom configurations
3. Schedule regular maintenance reviews
4. Set up monitoring dashboards
5. Create runbooks for common issues

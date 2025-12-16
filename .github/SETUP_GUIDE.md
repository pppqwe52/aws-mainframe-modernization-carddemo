# GitHub Actions Setup Guide

This guide walks you through setting up the CI/CD pipeline for the CardDemo modernization project.

## Prerequisites

Before setting up the CI/CD pipeline, ensure you have:

1. **GitHub Repository**: Admin access to the repository
2. **AWS Account**: Access to AWS with permissions to create ECS resources
3. **SonarQube** (Optional): SonarQube server for code quality analysis
4. **Slack** (Optional): Slack workspace for deployment notifications

## Step 1: Configure GitHub Secrets

Navigate to your repository settings: `Settings > Secrets and variables > Actions`

### Required Secrets

#### AWS Staging Environment
```
AWS_ACCESS_KEY_ID_STAGING=AKIA...
AWS_SECRET_ACCESS_KEY_STAGING=...
AWS_REGION_STAGING=us-east-1
```

#### AWS Production Environment
```
AWS_ACCESS_KEY_ID_PROD=AKIA...
AWS_SECRET_ACCESS_KEY_PROD=...
AWS_REGION_PROD=us-east-1
CLOUDFRONT_DISTRIBUTION_ID=E1234567890ABC
```

### Optional Secrets

#### SonarQube (Code Quality)
```
SONAR_TOKEN=squ_...
SONAR_HOST_URL=https://sonarqube.example.com
```

#### Slack Notifications
```
SLACK_WEBHOOK_URL=https://hooks.slack.com/services/...
```

## Step 2: Configure GitHub Environments

Navigate to: `Settings > Environments`

### Create Staging Environment

1. Click "New environment"
2. Name: `staging`
3. Configure:
   - **Deployment branches**: `develop` only
   - **Environment secrets**: (optional) staging-specific secrets
   - **Reviewers**: (optional) require approval before deployment
   - **Wait timer**: (optional) delay before deployment
4. Add environment URL: `https://staging.carddemo.example.com`

### Create Production Environment

1. Click "New environment"
2. Name: `production`
3. Configure:
   - **Deployment branches**: `main` only
   - **Environment secrets**: (optional) production-specific secrets
   - **Reviewers**: ✅ **REQUIRED** - Add at least 1 reviewer
   - **Wait timer**: (optional) 5-10 minutes delay recommended
4. Add environment URL: `https://carddemo.example.com`

## Step 3: Set Up AWS Infrastructure

### Create ECS Clusters

#### Staging Cluster
```bash
aws ecs create-cluster \
  --cluster-name carddemo-staging-cluster \
  --region us-east-1
```

#### Production Cluster
```bash
aws ecs create-cluster \
  --cluster-name carddemo-prod-cluster \
  --region us-east-1
```

### Create ECR Repositories

```bash
# Backend repository
aws ecr create-repository \
  --repository-name carddemo/backend \
  --region us-east-1

# Frontend repository
aws ecr create-repository \
  --repository-name carddemo/frontend \
  --region us-east-1
```

### Create RDS Database

#### Staging Database
```bash
aws rds create-db-instance \
  --db-instance-identifier carddemo-staging-db \
  --db-instance-class db.t3.micro \
  --engine postgres \
  --engine-version 15.4 \
  --master-username carddemo \
  --master-user-password <secure-password> \
  --allocated-storage 20 \
  --vpc-security-group-ids sg-xxxxx \
  --db-subnet-group-name carddemo-staging-subnet \
  --region us-east-1
```

#### Production Database
```bash
aws rds create-db-instance \
  --db-instance-identifier carddemo-prod-db \
  --db-instance-class db.t3.small \
  --engine postgres \
  --engine-version 15.4 \
  --master-username carddemo \
  --master-user-password <secure-password> \
  --allocated-storage 50 \
  --multi-az \
  --vpc-security-group-ids sg-xxxxx \
  --db-subnet-group-name carddemo-prod-subnet \
  --region us-east-1
```

### Create ECS Task Definitions

See `4_transform_code/aws/` directory for CloudFormation templates.

### Create ECS Services

#### Backend Service (Staging)
```bash
aws ecs create-service \
  --cluster carddemo-staging-cluster \
  --service-name carddemo-backend-service \
  --task-definition carddemo-backend:1 \
  --desired-count 1 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=ENABLED}" \
  --region us-east-1
```

#### Frontend Service (Staging)
```bash
aws ecs create-service \
  --cluster carddemo-staging-cluster \
  --service-name carddemo-frontend-service \
  --task-definition carddemo-frontend:1 \
  --desired-count 1 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=ENABLED}" \
  --region us-east-1
```

Repeat for production with appropriate cluster and service names.

### Create CloudFront Distribution (Production)

```bash
aws cloudfront create-distribution \
  --origin-domain-name carddemo-frontend-alb.us-east-1.elb.amazonaws.com \
  --default-root-object index.html \
  --region us-east-1
```

Note the Distribution ID for the `CLOUDFRONT_DISTRIBUTION_ID` secret.

## Step 4: Configure IAM Permissions

Create an IAM user or role for GitHub Actions with the following permissions:

### Required Policies

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ecs:UpdateService",
        "ecs:DescribeServices",
        "ecs:DescribeTaskDefinition",
        "ecs:RegisterTaskDefinition"
      ],
      "Resource": "*"
    },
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
        "cloudfront:CreateInvalidation"
      ],
      "Resource": "*"
    }
  ]
}
```

## Step 5: Configure SonarQube (Optional)

### SonarQube Server Setup

1. Install SonarQube server or use SonarCloud
2. Create a new project: `carddemo-backend`
3. Generate authentication token
4. Add token to GitHub secrets as `SONAR_TOKEN`
5. Add server URL to GitHub secrets as `SONAR_HOST_URL`

### Backend Configuration

The `pom.xml` already includes the SonarQube Maven plugin. No additional configuration needed.

### Frontend Configuration

For frontend analysis, you can add SonarQube scanner:

```bash
npm install --save-dev sonarqube-scanner
```

## Step 6: Configure Slack Notifications (Optional)

### Create Slack Webhook

1. Go to your Slack workspace
2. Navigate to: `Apps > Incoming Webhooks`
3. Click "Add to Slack"
4. Choose a channel (e.g., `#deployments`)
5. Copy the webhook URL
6. Add to GitHub secrets as `SLACK_WEBHOOK_URL`

## Step 7: Test the Pipeline

### Test with Pull Request

1. Create a new branch:
   ```bash
   git checkout -b test-ci-pipeline
   ```

2. Make a small change (e.g., update README)

3. Push and create a pull request:
   ```bash
   git push origin test-ci-pipeline
   ```

4. Verify that all CI checks run:
   - ✅ Backend tests
   - ✅ Frontend tests
   - ✅ Frontend E2E tests
   - ✅ Code quality analysis

### Test Staging Deployment

1. Merge PR to `develop` branch

2. Verify deployment workflow runs:
   - ✅ All tests pass
   - ✅ Docker images built
   - ✅ Deployed to staging
   - ✅ Smoke tests pass

3. Check staging environment:
   ```bash
   curl https://staging.carddemo.example.com
   curl https://staging-api.carddemo.example.com/actuator/health
   ```

### Test Production Deployment

1. Create a pull request from `develop` to `main`

2. Get approval from reviewers

3. Merge to `main`

4. Verify production deployment:
   - ✅ All tests pass
   - ✅ Docker images built
   - ✅ Deployed to production
   - ✅ Smoke tests pass
   - ✅ GitHub release created

5. Check production environment:
   ```bash
   curl https://carddemo.example.com
   curl https://api.carddemo.example.com/actuator/health
   ```

## Step 8: Configure Branch Protection Rules

Navigate to: `Settings > Branches`

### Protect `main` Branch

1. Click "Add rule"
2. Branch name pattern: `main`
3. Enable:
   - ✅ Require a pull request before merging
   - ✅ Require approvals (at least 1)
   - ✅ Require status checks to pass before merging
     - Select: `backend-test`, `frontend-test`, `frontend-e2e`, `code-quality`
   - ✅ Require branches to be up to date before merging
   - ✅ Do not allow bypassing the above settings

### Protect `develop` Branch

1. Click "Add rule"
2. Branch name pattern: `develop`
3. Enable:
   - ✅ Require a pull request before merging
   - ✅ Require status checks to pass before merging
     - Select: `backend-test`, `frontend-test`, `frontend-e2e`
   - ✅ Require branches to be up to date before merging

## Step 9: Configure Codecov (Optional)

### Sign Up for Codecov

1. Go to [codecov.io](https://codecov.io)
2. Sign in with GitHub
3. Add your repository
4. Copy the upload token (if private repository)
5. Add to GitHub secrets as `CODECOV_TOKEN`

### Update Workflow (if using private repository)

Add token to upload steps:

```yaml
- name: Upload backend test coverage
  uses: codecov/codecov-action@v3
  with:
    token: ${{ secrets.CODECOV_TOKEN }}
    files: ./4_transform_code/backend/target/site/jacoco/jacoco.xml
    flags: backend
```

## Troubleshooting

### Pipeline Not Triggering

**Problem**: Workflow doesn't run on push/PR

**Solution**:
1. Check workflow file syntax: `.github/workflows/ci-cd.yml`
2. Verify branch names match trigger configuration
3. Check GitHub Actions is enabled: `Settings > Actions > General`

### AWS Deployment Failing

**Problem**: Deployment job fails with AWS errors

**Solution**:
1. Verify AWS credentials are correct
2. Check IAM permissions
3. Verify ECS cluster and service names
4. Check CloudWatch logs for application errors

### Tests Failing

**Problem**: Tests fail in CI but pass locally

**Solution**:
1. Check environment variables
2. Verify database connection (for integration tests)
3. Check Node.js/Java versions match
4. Review test logs in GitHub Actions

### Docker Build Failing

**Problem**: Docker image build fails

**Solution**:
1. Test build locally: `docker build -t test .`
2. Check Dockerfile syntax
3. Verify all required files are present
4. Check `.dockerignore` isn't excluding needed files

## Maintenance

### Updating Workflow

1. Edit `.github/workflows/ci-cd.yml`
2. Test changes in a feature branch
3. Create PR and verify workflow runs correctly
4. Merge after approval

### Rotating Secrets

1. Generate new credentials in AWS/SonarQube/Slack
2. Update secrets in GitHub: `Settings > Secrets and variables > Actions`
3. Test deployment to verify new credentials work

### Monitoring

- **GitHub Actions**: Check workflow runs in "Actions" tab
- **AWS CloudWatch**: Monitor ECS services and application logs
- **Codecov**: Track test coverage trends
- **SonarQube**: Monitor code quality metrics

## Additional Resources

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [AWS ECS Documentation](https://docs.aws.amazon.com/ecs/)
- [Docker Documentation](https://docs.docker.com/)
- [SonarQube Documentation](https://docs.sonarqube.org/)

---

**Need Help?**
- Create an issue in the repository
- Contact the DevOps team
- Review workflow logs in GitHub Actions

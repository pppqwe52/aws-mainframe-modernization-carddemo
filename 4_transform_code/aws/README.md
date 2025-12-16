# AWS Deployment for CardDemo

## Overview

This directory contains AWS deployment configurations and scripts for the CardDemo application using:
- **Amazon ECS (Fargate)** - Container orchestration
- **Amazon RDS (PostgreSQL)** - Managed database
- **Application Load Balancer** - Load balancing and routing
- **Amazon ECR** - Container registry
- **CloudFormation** - Infrastructure as Code

## Architecture

```
Internet → CloudFront (optional) → ALB → ECS Fargate → RDS PostgreSQL
```

## Prerequisites

### Required Tools
- AWS CLI v2 installed and configured
- Docker installed
- jq (JSON processor)
- Bash shell

### AWS Account Requirements
- AWS account with appropriate permissions
- IAM user/role with permissions for:
  - ECS, ECR, RDS, VPC, CloudFormation
  - IAM role creation
  - CloudWatch Logs

### Cost Estimate
- **RDS db.t3.micro**: ~$15/month
- **ECS Fargate (2 tasks)**: ~$30/month
- **ALB**: ~$20/month
- **Data transfer**: Variable
- **Total**: ~$65-100/month

## Quick Start

### 1. Configure AWS CLI
```bash
aws configure
# Enter your AWS Access Key ID, Secret Access Key, and region
```

### 2. Deploy to AWS
```bash
cd aws
./deploy-to-aws.sh
```

The script will prompt for:
- RDS database password
- JWT secret key

### 3. Verify Deployment
```bash
./verify-aws-deployment.sh
```

## Manual Deployment Steps

### Step 1: Create ECR Repositories
```bash
aws ecr create-repository --repository-name carddemo-backend --region us-east-1
aws ecr create-repository --repository-name carddemo-frontend --region us-east-1
```

### Step 2: Build and Push Images
```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com

# Build and push backend
cd ../backend
docker build -t carddemo-backend:latest .
docker tag carddemo-backend:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest

# Build and push frontend
cd ../frontend
docker build -t carddemo-frontend:latest .
docker tag carddemo-frontend:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:latest
```

### Step 3: Deploy Infrastructure Stack
```bash
aws cloudformation deploy \
  --template-file cloudformation-infrastructure.yml \
  --stack-name carddemo-infrastructure \
  --parameter-overrides \
    EnvironmentName=carddemo \
    DatabasePassword=<your-password> \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

### Step 4: Deploy ECS Stack
```bash
aws cloudformation deploy \
  --template-file cloudformation-ecs.yml \
  --stack-name carddemo-ecs \
  --parameter-overrides \
    EnvironmentName=carddemo \
    BackendImageUri=<account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest \
    JWTSecret=<your-jwt-secret> \
    DatabasePassword=<your-password> \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

## Files Description

- `cloudformation-infrastructure.yml` - VPC, subnets, security groups, RDS
- `cloudformation-ecs.yml` - ECS cluster, services, ALB, task definitions
- `deploy-to-aws.sh` - Automated deployment script
- `verify-aws-deployment.sh` - Deployment verification script
- `README.md` - This file

## Monitoring

### CloudWatch Logs
```bash
aws logs tail /ecs/carddemo-backend --follow --region us-east-1
```

### ECS Service Status
```bash
aws ecs describe-services \
  --cluster carddemo-cluster \
  --services carddemo-backend-service \
  --region us-east-1
```

### RDS Status
```bash
aws rds describe-db-instances \
  --db-instance-identifier carddemo-postgres \
  --region us-east-1
```

## Scaling

### Scale ECS Service
```bash
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --desired-count 4 \
  --region us-east-1
```

### Scale RDS Instance
```bash
aws rds modify-db-instance \
  --db-instance-identifier carddemo-postgres \
  --db-instance-class db.t3.small \
  --apply-immediately \
  --region us-east-1
```

## Updating the Application

### Update Backend
```bash
# Build and push new image
cd ../backend
docker build -t carddemo-backend:latest .
docker tag carddemo-backend:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest

# Force new deployment
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --force-new-deployment \
  --region us-east-1
```

## Cleanup

### Delete All Resources
```bash
# Delete ECS stack
aws cloudformation delete-stack --stack-name carddemo-ecs --region us-east-1

# Wait for deletion
aws cloudformation wait stack-delete-complete --stack-name carddemo-ecs --region us-east-1

# Delete infrastructure stack
aws cloudformation delete-stack --stack-name carddemo-infrastructure --region us-east-1

# Wait for deletion
aws cloudformation wait stack-delete-complete --stack-name carddemo-infrastructure --region us-east-1

# Delete ECR repositories
aws ecr delete-repository --repository-name carddemo-backend --force --region us-east-1
aws ecr delete-repository --repository-name carddemo-frontend --force --region us-east-1
```

## Troubleshooting

### ECS Tasks Not Starting
1. Check CloudWatch Logs
2. Verify security group rules
3. Check task definition environment variables
4. Verify RDS is accessible

### ALB Health Checks Failing
1. Verify backend health endpoint: `/api/actuator/health`
2. Check security group allows traffic from ALB
3. Verify backend is listening on port 8080

### Database Connection Issues
1. Verify RDS security group allows traffic from ECS
2. Check database credentials in task definition
3. Verify RDS endpoint is correct

## Security Best Practices

- [ ] Use AWS Secrets Manager for sensitive data
- [ ] Enable RDS encryption at rest
- [ ] Enable CloudWatch Logs encryption
- [ ] Use VPC endpoints for AWS services
- [ ] Enable AWS WAF on ALB
- [ ] Configure ALB access logs
- [ ] Enable RDS automated backups
- [ ] Use IAM roles instead of access keys
- [ ] Enable MFA for AWS account
- [ ] Regular security audits with AWS Security Hub

## Cost Optimization

- Use Fargate Spot for non-production
- Enable RDS auto-scaling
- Use CloudWatch alarms for cost monitoring
- Consider Reserved Instances for predictable workloads
- Enable S3 lifecycle policies
- Use AWS Cost Explorer

## Support

For issues:
1. Check CloudWatch Logs
2. Review CloudFormation events
3. Run verification script
4. Check AWS Service Health Dashboard

## Version History

- v1.0.0 (2025-12-14) - Initial AWS deployment configuration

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
- **RDS db.t3.micro (Multi-AZ)**: ~$30/month
- **ElastiCache Redis (2 nodes)**: ~$25/month
- **ECS Fargate (4 tasks)**: ~$60/month
- **ALB**: ~$20/month
- **NAT Gateway**: ~$35/month
- **Data transfer**: Variable
- **Total**: ~$170-200/month

## Quick Start

### 1. Configure AWS CLI
```bash
aws configure
# Enter your AWS Access Key ID, Secret Access Key, and region
```

### 2. Deploy All Stacks
```bash
cd aws
./deploy-all-stacks.sh
```

The script will:
1. Create ECR repositories
2. Build and push Docker images
3. Deploy infrastructure stack (VPC, RDS, Redis)
4. Deploy ECS stack (cluster, services, ALB)
5. Deploy auto scaling policies
6. Deploy CloudWatch monitoring and alarms

The script will prompt for:
- RDS database password
- JWT secret key
- Email address for alarm notifications

### 3. Verify Deployment
Check the CloudWatch dashboard and verify services are running:
```bash
aws ecs describe-services \
  --cluster carddemo-cluster \
  --services carddemo-backend-service carddemo-frontend-service \
  --region us-east-1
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

- `cloudformation-infrastructure.yml` - VPC, subnets, NAT gateway, security groups, RDS PostgreSQL (Multi-AZ), ElastiCache Redis
- `cloudformation-ecs.yml` - ECS cluster, backend/frontend services, ALB with path-based routing, task definitions
- `cloudformation-autoscaling.yml` - Auto scaling policies for ECS services (CPU, memory, scheduled scaling)
- `cloudformation-monitoring.yml` - CloudWatch alarms, SNS topics, monitoring dashboard
- `deploy-all-stacks.sh` - Automated deployment script for all stacks
- `cleanup-all-stacks.sh` - Automated cleanup script to delete all resources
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

### Auto Scaling Configuration

The application automatically scales based on:
- **CPU Utilization**: Target 70%
- **Memory Utilization**: Target 80%
- **Scheduled Scaling**: Scale up during business hours (8 AM), scale down after hours (6 PM)

Backend service scales between 2-10 tasks
Frontend service scales between 2-10 tasks

### Manual Scaling

Scale ECS Service manually:
```bash
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --desired-count 4 \
  --region us-east-1
```

Scale RDS Instance:
```bash
aws rds modify-db-instance \
  --db-instance-identifier carddemo-postgres \
  --db-instance-class db.t3.small \
  --apply-immediately \
  --region us-east-1
```

## Monitoring and Alarms

### CloudWatch Alarms

The monitoring stack creates alarms for:

**ECS Services:**
- High CPU utilization (>80%)
- High memory utilization (>85%)
- Unhealthy tasks

**Application Load Balancer:**
- High 5XX error rate (>10/min)
- High 4XX error rate (>100/5min)

**RDS Database:**
- High CPU utilization (>80%)
- Low storage space (<2GB)
- High database connections (>80)

**ElastiCache Redis:**
- High CPU utilization (>75%)
- High memory usage (>90%)
- High eviction rate (>1000/5min)

All alarms send notifications to the configured SNS topic.

### CloudWatch Dashboard

Access the dashboard at:
```
https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#dashboards:name=carddemo-dashboard
```

The dashboard shows:
- ECS service metrics (CPU, memory)
- ALB metrics (requests, response time)
- RDS metrics (CPU, connections, storage)
- Redis metrics (CPU, memory, cache hits/misses)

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
cd aws
./cleanup-all-stacks.sh
```

This will delete all stacks in the correct order:
1. Monitoring stack
2. Auto scaling stack
3. ECS stack
4. Infrastructure stack
5. ECR repositories

**Warning:** This operation is irreversible and will delete all data!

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

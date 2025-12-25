# CardDemo AWS Deployment Guide

## Table of Contents
1. [Overview](#overview)
2. [Prerequisites](#prerequisites)
3. [Architecture](#architecture)
4. [Deployment Steps](#deployment-steps)
5. [Post-Deployment Configuration](#post-deployment-configuration)
6. [Monitoring and Maintenance](#monitoring-and-maintenance)
7. [Troubleshooting](#troubleshooting)
8. [Rollback Procedures](#rollback-procedures)

## Overview

This guide provides detailed instructions for deploying the CardDemo application to AWS using CloudFormation Infrastructure as Code (IaC).

### Deployment Components

The deployment consists of four CloudFormation stacks:

1. **Infrastructure Stack** - Networking, database, and cache
2. **ECS Stack** - Container orchestration and load balancing
3. **Auto Scaling Stack** - Dynamic scaling policies
4. **Monitoring Stack** - CloudWatch alarms and dashboard

### Deployment Time

- Initial deployment: ~30-40 minutes
- Updates: ~10-15 minutes

## Prerequisites

### Required Tools

- AWS CLI v2.x or later
- Docker 20.x or later
- Bash shell (Linux/macOS) or WSL (Windows)
- jq (JSON processor)

### AWS Account Requirements

- AWS account with appropriate permissions
- IAM user/role with permissions for:
  - CloudFormation (full access)
  - ECS, ECR (full access)
  - RDS, ElastiCache (full access)
  - VPC, EC2 (full access)
  - IAM (role creation)
  - CloudWatch (full access)
  - SNS (full access)

### AWS CLI Configuration

```bash
aws configure
# AWS Access Key ID: <your-access-key>
# AWS Secret Access Key: <your-secret-key>
# Default region name: us-east-1
# Default output format: json
```

Verify configuration:
```bash
aws sts get-caller-identity
```

## Architecture

### Network Architecture

```
VPC (10.0.0.0/16)
├── Public Subnets (10.0.1.0/24, 10.0.2.0/24) - 2 AZs
│   ├── Application Load Balancer
│   └── NAT Gateway
├── Private Subnets (10.0.10.0/24, 10.0.11.0/24) - 2 AZs
│   └── ECS Tasks (Frontend + Backend)
└── Database Subnets (10.0.20.0/24, 10.0.21.0/24) - 2 AZs
    ├── RDS PostgreSQL (Multi-AZ)
    └── ElastiCache Redis (Multi-AZ)
```

### Service Architecture

```
Internet → Route53 (optional) → ALB → ECS Fargate
                                  ├── Frontend Service (2-10 tasks)
                                  └── Backend Service (2-10 tasks)
                                       ├── RDS PostgreSQL
                                       └── ElastiCache Redis
```

## Deployment Steps

### Step 1: Prepare Environment Variables

Create a `.env` file (do not commit to git):

```bash
export ENVIRONMENT_NAME=carddemo
export AWS_REGION=us-east-1
export DB_PASSWORD=<strong-password-min-8-chars>
export JWT_SECRET=<random-secret-key>
export ALARM_EMAIL=<your-email@example.com>
```

Load environment variables:
```bash
source .env
```

### Step 2: Validate CloudFormation Templates

```bash
cd aws

# Validate infrastructure template
aws cloudformation validate-template \
  --template-body file://cloudformation-infrastructure.yml

# Validate ECS template
aws cloudformation validate-template \
  --template-body file://cloudformation-ecs.yml

# Validate auto scaling template
aws cloudformation validate-template \
  --template-body file://cloudformation-autoscaling.yml

# Validate monitoring template
aws cloudformation validate-template \
  --template-body file://cloudformation-monitoring.yml
```

### Step 3: Run Automated Deployment

```bash
./deploy-all-stacks.sh
```

The script will:
1. Create ECR repositories
2. Build and push Docker images
3. Deploy all CloudFormation stacks
4. Configure auto scaling
5. Set up monitoring and alarms

### Step 4: Monitor Deployment Progress

Watch stack creation in AWS Console:
```
https://console.aws.amazon.com/cloudformation/home?region=us-east-1
```

Or use CLI:
```bash
# Watch infrastructure stack
aws cloudformation describe-stack-events \
  --stack-name carddemo-infrastructure \
  --region us-east-1 \
  --max-items 10

# Watch ECS stack
aws cloudformation describe-stack-events \
  --stack-name carddemo-ecs \
  --region us-east-1 \
  --max-items 10
```

### Step 5: Verify Deployment

Check ECS services:
```bash
aws ecs describe-services \
  --cluster carddemo-cluster \
  --services carddemo-backend-service carddemo-frontend-service \
  --region us-east-1
```

Check RDS instance:
```bash
aws rds describe-db-instances \
  --db-instance-identifier carddemo-postgres \
  --region us-east-1
```

Check Redis cluster:
```bash
aws elasticache describe-replication-groups \
  --replication-group-id carddemo-redis \
  --region us-east-1
```

Get application URL:
```bash
aws cloudformation describe-stacks \
  --stack-name carddemo-ecs \
  --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerURL`].OutputValue' \
  --output text \
  --region us-east-1
```

## Post-Deployment Configuration

### 1. Confirm SNS Subscription

Check your email for SNS subscription confirmation and click the confirmation link.

### 2. Configure Custom Domain (Optional)

If using Route53:

```bash
# Get ALB DNS name
ALB_DNS=$(aws cloudformation describe-stacks \
  --stack-name carddemo-ecs \
  --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerDNS`].OutputValue' \
  --output text \
  --region us-east-1)

# Create Route53 record
aws route53 change-resource-record-sets \
  --hosted-zone-id <your-zone-id> \
  --change-batch '{
    "Changes": [{
      "Action": "CREATE",
      "ResourceRecordSet": {
        "Name": "carddemo.example.com",
        "Type": "CNAME",
        "TTL": 300,
        "ResourceRecords": [{"Value": "'$ALB_DNS'"}]
      }
    }]
  }'
```

### 3. Configure SSL/TLS (Optional)

Request ACM certificate:
```bash
aws acm request-certificate \
  --domain-name carddemo.example.com \
  --validation-method DNS \
  --region us-east-1
```

Update ALB listener to use HTTPS (modify cloudformation-ecs.yml).

### 4. Initialize Database

The database migrations run automatically on backend startup via Flyway.

Verify migrations:
```bash
# Check backend logs
aws logs tail /ecs/carddemo-backend --follow --region us-east-1 | grep Flyway
```

## Monitoring and Maintenance

### CloudWatch Dashboard

Access dashboard:
```
https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#dashboards:name=carddemo-dashboard
```

### View Logs

Backend logs:
```bash
aws logs tail /ecs/carddemo-backend --follow --region us-east-1
```

Frontend logs:
```bash
aws logs tail /ecs/carddemo-frontend --follow --region us-east-1
```

### Check Alarms

List active alarms:
```bash
aws cloudwatch describe-alarms \
  --alarm-name-prefix carddemo \
  --state-value ALARM \
  --region us-east-1
```

### Database Backups

RDS automated backups are configured with 7-day retention.

Create manual snapshot:
```bash
aws rds create-db-snapshot \
  --db-instance-identifier carddemo-postgres \
  --db-snapshot-identifier carddemo-manual-$(date +%Y%m%d-%H%M%S) \
  --region us-east-1
```

### Redis Backups

ElastiCache automated backups are configured with 5-day retention.

## Troubleshooting

### ECS Tasks Not Starting

1. Check CloudWatch Logs:
```bash
aws logs tail /ecs/carddemo-backend --region us-east-1
```

2. Check task definition:
```bash
aws ecs describe-task-definition \
  --task-definition carddemo-backend \
  --region us-east-1
```

3. Verify security groups allow traffic

### ALB Health Checks Failing

1. Verify backend health endpoint:
```bash
# Get task private IP
TASK_ARN=$(aws ecs list-tasks \
  --cluster carddemo-cluster \
  --service-name carddemo-backend-service \
  --query 'taskArns[0]' \
  --output text \
  --region us-east-1)

aws ecs describe-tasks \
  --cluster carddemo-cluster \
  --tasks $TASK_ARN \
  --region us-east-1
```

2. Check security group rules
3. Verify backend is listening on port 8080

### Database Connection Issues

1. Verify RDS security group allows traffic from ECS
2. Check database credentials
3. Verify RDS endpoint is correct
4. Check connection pool settings

### High CPU/Memory Usage

1. Check CloudWatch metrics
2. Review auto scaling policies
3. Consider increasing task resources
4. Optimize application code

## Rollback Procedures

### Rollback ECS Service

```bash
# List task definition revisions
aws ecs list-task-definitions \
  --family-prefix carddemo-backend \
  --region us-east-1

# Update service to previous revision
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --task-definition carddemo-backend:1 \
  --region us-east-1
```

### Rollback CloudFormation Stack

```bash
# Cancel update in progress
aws cloudformation cancel-update-stack \
  --stack-name carddemo-ecs \
  --region us-east-1

# Or rollback to previous version
aws cloudformation continue-update-rollback \
  --stack-name carddemo-ecs \
  --region us-east-1
```

### Restore Database from Snapshot

```bash
# List snapshots
aws rds describe-db-snapshots \
  --db-instance-identifier carddemo-postgres \
  --region us-east-1

# Restore from snapshot
aws rds restore-db-instance-from-db-snapshot \
  --db-instance-identifier carddemo-postgres-restored \
  --db-snapshot-identifier <snapshot-id> \
  --region us-east-1
```

## Cost Optimization

### Development Environment

For development, reduce costs by:
- Using single-AZ RDS (not Multi-AZ)
- Using smaller instance types (db.t3.micro, cache.t3.micro)
- Reducing ECS task count to 1
- Stopping resources when not in use

### Production Environment

For production:
- Use Multi-AZ for high availability
- Enable RDS Performance Insights
- Use Reserved Instances for predictable workloads
- Enable AWS Cost Explorer
- Set up billing alarms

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
- [ ] Implement least privilege IAM policies
- [ ] Enable CloudTrail for audit logging

## Support and Resources

- AWS Documentation: https://docs.aws.amazon.com/
- CloudFormation User Guide: https://docs.aws.amazon.com/cloudformation/
- ECS User Guide: https://docs.aws.amazon.com/ecs/
- RDS User Guide: https://docs.aws.amazon.com/rds/

## Version History

- v1.0.0 (2025-12-25) - Initial comprehensive deployment guide with auto scaling and monitoring

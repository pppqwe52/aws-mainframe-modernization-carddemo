# CardDemo AWS Quick Reference

## Common Commands

### Deployment

```bash
# Deploy all stacks
cd aws && ./deploy-all-stacks.sh

# Deploy individual stack
aws cloudformation deploy \
  --template-file cloudformation-infrastructure.yml \
  --stack-name carddemo-infrastructure \
  --parameter-overrides EnvironmentName=carddemo DatabasePassword=<password> \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

### Monitoring

```bash
# View backend logs
aws logs tail /ecs/carddemo-backend --follow --region us-east-1

# View frontend logs
aws logs tail /ecs/carddemo-frontend --follow --region us-east-1

# List active alarms
aws cloudwatch describe-alarms \
  --alarm-name-prefix carddemo \
  --state-value ALARM \
  --region us-east-1

# View dashboard
open "https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#dashboards:name=carddemo-dashboard"
```

### Service Management

```bash
# Check service status
aws ecs describe-services \
  --cluster carddemo-cluster \
  --services carddemo-backend-service carddemo-frontend-service \
  --region us-east-1

# Scale service manually
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --desired-count 4 \
  --region us-east-1

# Force new deployment
aws ecs update-service \
  --cluster carddemo-cluster \
  --service carddemo-backend-service \
  --force-new-deployment \
  --region us-east-1

# List running tasks
aws ecs list-tasks \
  --cluster carddemo-cluster \
  --service-name carddemo-backend-service \
  --region us-east-1
```

### Database Operations

```bash
# Check RDS status
aws rds describe-db-instances \
  --db-instance-identifier carddemo-postgres \
  --region us-east-1

# Create manual snapshot
aws rds create-db-snapshot \
  --db-instance-identifier carddemo-postgres \
  --db-snapshot-identifier carddemo-manual-$(date +%Y%m%d-%H%M%S) \
  --region us-east-1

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

### Redis Operations

```bash
# Check Redis status
aws elasticache describe-replication-groups \
  --replication-group-id carddemo-redis \
  --region us-east-1

# View Redis metrics
aws cloudwatch get-metric-statistics \
  --namespace AWS/ElastiCache \
  --metric-name CPUUtilization \
  --dimensions Name=ReplicationGroupId,Value=carddemo-redis \
  --start-time $(date -u -d '1 hour ago' +%Y-%m-%dT%H:%M:%S) \
  --end-time $(date -u +%Y-%m-%dT%H:%M:%S) \
  --period 300 \
  --statistics Average \
  --region us-east-1
```

### Auto Scaling

```bash
# View scaling policies
aws application-autoscaling describe-scaling-policies \
  --service-namespace ecs \
  --region us-east-1

# View scaling activities
aws application-autoscaling describe-scaling-activities \
  --service-namespace ecs \
  --resource-id service/carddemo-cluster/carddemo-backend-service \
  --region us-east-1

# Update scaling policy
aws application-autoscaling put-scaling-policy \
  --service-namespace ecs \
  --resource-id service/carddemo-cluster/carddemo-backend-service \
  --scalable-dimension ecs:service:DesiredCount \
  --policy-name carddemo-backend-cpu-scaling \
  --policy-type TargetTrackingScaling \
  --target-tracking-scaling-policy-configuration file://scaling-policy.json \
  --region us-east-1
```

### Image Management

```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin $(aws sts get-caller-identity --query Account --output text).dkr.ecr.us-east-1.amazonaws.com

# Build and push backend
cd ../backend
docker build -t carddemo-backend:latest .
docker tag carddemo-backend:latest $(aws sts get-caller-identity --query Account --output text).dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
docker push $(aws sts get-caller-identity --query Account --output text).dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest

# List images
aws ecr list-images \
  --repository-name carddemo-backend \
  --region us-east-1
```

### Stack Management

```bash
# List all stacks
aws cloudformation list-stacks \
  --stack-status-filter CREATE_COMPLETE UPDATE_COMPLETE \
  --region us-east-1

# Get stack outputs
aws cloudformation describe-stacks \
  --stack-name carddemo-ecs \
  --query 'Stacks[0].Outputs' \
  --region us-east-1

# View stack events
aws cloudformation describe-stack-events \
  --stack-name carddemo-ecs \
  --max-items 20 \
  --region us-east-1

# Delete stack
aws cloudformation delete-stack \
  --stack-name carddemo-ecs \
  --region us-east-1
```

### Troubleshooting

```bash
# Check task failures
aws ecs describe-tasks \
  --cluster carddemo-cluster \
  --tasks $(aws ecs list-tasks --cluster carddemo-cluster --service-name carddemo-backend-service --query 'taskArns[0]' --output text --region us-east-1) \
  --region us-east-1

# Check ALB target health
aws elbv2 describe-target-health \
  --target-group-arn $(aws elbv2 describe-target-groups --names carddemo-backend-tg --query 'TargetGroups[0].TargetGroupArn' --output text --region us-east-1) \
  --region us-east-1

# Check security group rules
aws ec2 describe-security-groups \
  --filters "Name=tag:Name,Values=carddemo-ecs-sg" \
  --region us-east-1

# Test database connectivity (from ECS task)
aws ecs execute-command \
  --cluster carddemo-cluster \
  --task <task-id> \
  --container backend \
  --interactive \
  --command "/bin/bash" \
  --region us-east-1
```

### Cleanup

```bash
# Delete all resources
cd aws && ./cleanup-all-stacks.sh

# Or manually delete in order
aws cloudformation delete-stack --stack-name carddemo-monitoring --region us-east-1
aws cloudformation delete-stack --stack-name carddemo-autoscaling --region us-east-1
aws cloudformation delete-stack --stack-name carddemo-ecs --region us-east-1
aws cloudformation delete-stack --stack-name carddemo-infrastructure --region us-east-1
```

## Useful Queries

### Get Application URL
```bash
aws cloudformation describe-stacks \
  --stack-name carddemo-ecs \
  --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerURL`].OutputValue' \
  --output text \
  --region us-east-1
```

### Get RDS Endpoint
```bash
aws cloudformation describe-stacks \
  --stack-name carddemo-infrastructure \
  --query 'Stacks[0].Outputs[?OutputKey==`RDSEndpoint`].OutputValue' \
  --output text \
  --region us-east-1
```

### Get Redis Endpoint
```bash
aws cloudformation describe-stacks \
  --stack-name carddemo-infrastructure \
  --query 'Stacks[0].Outputs[?OutputKey==`RedisEndpoint`].OutputValue' \
  --output text \
  --region us-east-1
```

### Count Running Tasks
```bash
aws ecs describe-services \
  --cluster carddemo-cluster \
  --services carddemo-backend-service \
  --query 'services[0].runningCount' \
  --region us-east-1
```

### Get Current CPU/Memory Usage
```bash
# CPU
aws cloudwatch get-metric-statistics \
  --namespace AWS/ECS \
  --metric-name CPUUtilization \
  --dimensions Name=ServiceName,Value=carddemo-backend-service Name=ClusterName,Value=carddemo-cluster \
  --start-time $(date -u -d '5 minutes ago' +%Y-%m-%dT%H:%M:%S) \
  --end-time $(date -u +%Y-%m-%dT%H:%M:%S) \
  --period 300 \
  --statistics Average \
  --region us-east-1

# Memory
aws cloudwatch get-metric-statistics \
  --namespace AWS/ECS \
  --metric-name MemoryUtilization \
  --dimensions Name=ServiceName,Value=carddemo-backend-service Name=ClusterName,Value=carddemo-cluster \
  --start-time $(date -u -d '5 minutes ago' +%Y-%m-%dT%H:%M:%S) \
  --end-time $(date -u +%Y-%m-%dT%H:%M:%S) \
  --period 300 \
  --statistics Average \
  --region us-east-1
```

## Environment Variables

```bash
# Set these before running commands
export AWS_REGION=us-east-1
export ENVIRONMENT_NAME=carddemo
export AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
```

## Important URLs

- CloudFormation Console: https://console.aws.amazon.com/cloudformation/home?region=us-east-1
- ECS Console: https://console.aws.amazon.com/ecs/home?region=us-east-1
- RDS Console: https://console.aws.amazon.com/rds/home?region=us-east-1
- ElastiCache Console: https://console.aws.amazon.com/elasticache/home?region=us-east-1
- CloudWatch Console: https://console.aws.amazon.com/cloudwatch/home?region=us-east-1
- ECR Console: https://console.aws.amazon.com/ecr/home?region=us-east-1

## Support

For issues or questions:
1. Check CloudWatch Logs
2. Review CloudFormation events
3. Check AWS Service Health Dashboard
4. Review DEPLOYMENT_GUIDE.md for troubleshooting

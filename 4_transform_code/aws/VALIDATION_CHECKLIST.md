# AWS Infrastructure Validation Checklist

Use this checklist to validate the AWS infrastructure deployment.

## Pre-Deployment Validation

### Prerequisites
- [ ] AWS CLI v2.x installed and configured
- [ ] Docker installed and running
- [ ] AWS credentials configured with appropriate permissions
- [ ] Environment variables set (ENVIRONMENT_NAME, AWS_REGION)
- [ ] Database password prepared (min 8 characters)
- [ ] JWT secret key prepared
- [ ] Email address for alarm notifications ready

### Template Validation
- [ ] Infrastructure template validates successfully
  ```bash
  aws cloudformation validate-template --template-body file://cloudformation-infrastructure.yml
  ```
- [ ] ECS template validates successfully
  ```bash
  aws cloudformation validate-template --template-body file://cloudformation-ecs.yml
  ```
- [ ] Auto scaling template validates successfully
  ```bash
  aws cloudformation validate-template --template-body file://cloudformation-autoscaling.yml
  ```
- [ ] Monitoring template validates successfully
  ```bash
  aws cloudformation validate-template --template-body file://cloudformation-monitoring.yml
  ```

## Deployment Validation

### Infrastructure Stack
- [ ] VPC created with correct CIDR (10.0.0.0/16)
- [ ] 2 public subnets created in different AZs
- [ ] 2 private subnets created in different AZs
- [ ] 2 database subnets created in different AZs
- [ ] Internet Gateway attached to VPC
- [ ] NAT Gateway created in public subnet
- [ ] Route tables configured correctly
- [ ] Security groups created (ALB, ECS, RDS, Redis)
- [ ] RDS PostgreSQL instance created (Multi-AZ)
- [ ] ElastiCache Redis cluster created (Multi-AZ)
- [ ] All stack outputs exported correctly

### ECS Stack
- [ ] ECS cluster created
- [ ] Backend task definition created
- [ ] Frontend task definition created
- [ ] Application Load Balancer created
- [ ] Backend target group created
- [ ] Frontend target group created
- [ ] ALB listener configured with path-based routing
- [ ] Backend service running with desired count
- [ ] Frontend service running with desired count
- [ ] CloudWatch log groups created
- [ ] IAM roles created with correct permissions

### Auto Scaling Stack
- [ ] Backend scalable target created
- [ ] Frontend scalable target created
- [ ] Backend CPU scaling policy created
- [ ] Backend memory scaling policy created
- [ ] Frontend CPU scaling policy created
- [ ] Frontend memory scaling policy created
- [ ] Scheduled scaling actions created

### Monitoring Stack
- [ ] SNS topic created
- [ ] Email subscription confirmed
- [ ] Backend high CPU alarm created
- [ ] Backend high memory alarm created
- [ ] Frontend high CPU alarm created
- [ ] Frontend high memory alarm created
- [ ] ALB 5XX error alarm created
- [ ] ALB 4XX error alarm created
- [ ] RDS high CPU alarm created
- [ ] RDS low storage alarm created
- [ ] RDS high connections alarm created
- [ ] Redis high CPU alarm created
- [ ] Redis high memory alarm created
- [ ] Redis high evictions alarm created
- [ ] Backend unhealthy tasks alarm created
- [ ] Frontend unhealthy tasks alarm created
- [ ] CloudWatch dashboard created

## Post-Deployment Validation

### Connectivity
- [ ] Application URL accessible
  ```bash
  curl -I http://<alb-dns>/
  ```
- [ ] Backend API accessible
  ```bash
  curl http://<alb-dns>/api/actuator/health
  ```
- [ ] Backend returns healthy status
- [ ] Frontend loads in browser

### Service Health
- [ ] Backend service shows RUNNING status
  ```bash
  aws ecs describe-services --cluster carddemo-cluster --services carddemo-backend-service
  ```
- [ ] Frontend service shows RUNNING status
  ```bash
  aws ecs describe-services --cluster carddemo-cluster --services carddemo-frontend-service
  ```
- [ ] All backend tasks are healthy
- [ ] All frontend tasks are healthy
- [ ] ALB target health checks passing

### Database
- [ ] RDS instance status is "available"
  ```bash
  aws rds describe-db-instances --db-instance-identifier carddemo-postgres
  ```
- [ ] Database migrations completed successfully (check backend logs)
- [ ] Can connect to database from backend tasks
- [ ] Multi-AZ status is enabled
- [ ] Automated backups configured

### Redis
- [ ] Redis cluster status is "available"
  ```bash
  aws elasticache describe-replication-groups --replication-group-id carddemo-redis
  ```
- [ ] Can connect to Redis from backend tasks
- [ ] Multi-AZ status is enabled
- [ ] Automatic failover enabled

### Logging
- [ ] Backend logs appearing in CloudWatch
  ```bash
  aws logs tail /ecs/carddemo-backend --region us-east-1
  ```
- [ ] Frontend logs appearing in CloudWatch
  ```bash
  aws logs tail /ecs/carddemo-frontend --region us-east-1
  ```
- [ ] No error messages in logs
- [ ] Log retention set to 30 days

### Monitoring
- [ ] CloudWatch dashboard accessible
- [ ] All metrics showing data
- [ ] No alarms in ALARM state (unless expected)
- [ ] SNS email subscription confirmed
- [ ] Test alarm notification received

### Auto Scaling
- [ ] Scaling policies visible in console
- [ ] Scaling activities logged
- [ ] Min/max capacity configured correctly
- [ ] Target tracking metrics available

### Security
- [ ] ECS tasks in private subnets
- [ ] RDS in database subnets (not public)
- [ ] Redis in database subnets (not public)
- [ ] Security groups follow least privilege
- [ ] RDS encryption at rest enabled
- [ ] Redis encryption at rest enabled
- [ ] Redis encryption in transit enabled
- [ ] IAM roles used (no access keys in tasks)

## Functional Testing

### Application Testing
- [ ] Can access login page
- [ ] Can authenticate with test credentials
- [ ] Can view dashboard
- [ ] Can list accounts
- [ ] Can view account details
- [ ] Can create new account
- [ ] Can update account
- [ ] Can list transactions
- [ ] Can create transaction
- [ ] Can filter transactions

### Performance Testing
- [ ] Response time acceptable (<500ms for API calls)
- [ ] Page load time acceptable (<2s)
- [ ] Database query performance acceptable
- [ ] Redis cache hit rate acceptable (>80%)

### Load Testing
- [ ] Application handles expected load
- [ ] Auto scaling triggers correctly under load
- [ ] Services scale out when CPU/memory high
- [ ] Services scale in when load decreases
- [ ] No errors during scaling events

### Failover Testing
- [ ] RDS failover works correctly
- [ ] Redis failover works correctly
- [ ] Application recovers from task failures
- [ ] ALB routes around unhealthy targets

## Cost Validation

- [ ] Review estimated monthly costs
- [ ] Verify instance types match requirements
- [ ] Check for unused resources
- [ ] Enable cost allocation tags
- [ ] Set up billing alarms

## Documentation Validation

- [ ] README.md updated with deployment info
- [ ] DEPLOYMENT_GUIDE.md reviewed
- [ ] QUICK_REFERENCE.md available
- [ ] All scripts executable
- [ ] Environment variables documented

## Cleanup Validation (Test Environment Only)

- [ ] Cleanup script runs successfully
- [ ] All stacks deleted
- [ ] ECR repositories deleted
- [ ] No orphaned resources
- [ ] No unexpected charges

## Sign-Off

- [ ] All validation checks passed
- [ ] Application functioning correctly
- [ ] Monitoring and alerting working
- [ ] Documentation complete
- [ ] Team trained on operations

**Validated By:** ___________________  
**Date:** ___________________  
**Environment:** [ ] Development [ ] Staging [ ] Production  
**Notes:** ___________________

---

## Troubleshooting Common Issues

### Issue: Stack creation fails
**Solution:** Check CloudFormation events for error details
```bash
aws cloudformation describe-stack-events --stack-name <stack-name>
```

### Issue: ECS tasks not starting
**Solution:** Check CloudWatch logs and task definition
```bash
aws logs tail /ecs/carddemo-backend --region us-east-1
```

### Issue: Health checks failing
**Solution:** Verify security groups and health check path
```bash
aws elbv2 describe-target-health --target-group-arn <arn>
```

### Issue: Database connection errors
**Solution:** Verify RDS security group and credentials
```bash
aws rds describe-db-instances --db-instance-identifier carddemo-postgres
```

### Issue: Redis connection errors
**Solution:** Verify ElastiCache security group and endpoint
```bash
aws elasticache describe-replication-groups --replication-group-id carddemo-redis
```

### Issue: Auto scaling not working
**Solution:** Check scaling policies and CloudWatch metrics
```bash
aws application-autoscaling describe-scaling-policies --service-namespace ecs
```

### Issue: Alarms not triggering
**Solution:** Verify SNS subscription and alarm configuration
```bash
aws cloudwatch describe-alarms --alarm-name-prefix carddemo
```

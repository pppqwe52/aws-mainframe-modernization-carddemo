# AWS Secrets Manager Setup Guide

This guide explains how to configure AWS Secrets Manager for the CardDemo backend application.

## Overview

The application uses AWS Secrets Manager to securely store and retrieve sensitive configuration data:
- Database credentials (username, password, host, port, database name)
- JWT secret key for token signing

This ensures that sensitive data is not stored in plaintext in configuration files or environment variables.

## Requirements

- AWS Account with appropriate permissions
- AWS CLI configured with credentials
- IAM role or user with `secretsmanager:GetSecretValue` permission

## Secret Structure

### Database Credentials Secret

**Secret Name:** `carddemo/database` (configurable via `AWS_SECRET_DATABASE_NAME`)

**Secret Value (JSON format):**
```json
{
  "username": "carddemo",
  "password": "your-secure-database-password",
  "host": "your-rds-instance.region.rds.amazonaws.com",
  "port": "5432",
  "database": "carddemo"
}
```

### JWT Secret

**Secret Name:** `carddemo/jwt` (configurable via `AWS_SECRET_JWT_NAME`)

**Secret Value (JSON format):**
```json
{
  "secret": "your-jwt-secret-key-minimum-256-bits"
}
```

## Creating Secrets via AWS CLI

### 1. Create Database Credentials Secret

```bash
aws secretsmanager create-secret \
    --name carddemo/database \
    --description "CardDemo database credentials" \
    --secret-string '{
        "username": "carddemo",
        "password": "your-secure-password",
        "host": "your-rds-instance.region.rds.amazonaws.com",
        "port": "5432",
        "database": "carddemo"
    }' \
    --region us-east-1
```

### 2. Create JWT Secret

```bash
aws secretsmanager create-secret \
    --name carddemo/jwt \
    --description "CardDemo JWT signing secret" \
    --secret-string '{
        "secret": "your-jwt-secret-key-minimum-256-bits"
    }' \
    --region us-east-1
```

## Creating Secrets via AWS Console

### Database Credentials

1. Navigate to AWS Secrets Manager in the AWS Console
2. Click "Store a new secret"
3. Select "Other type of secret"
4. Choose "Plaintext" and paste the JSON structure:
   ```json
   {
     "username": "carddemo",
     "password": "your-secure-password",
     "host": "your-rds-instance.region.rds.amazonaws.com",
     "port": "5432",
     "database": "carddemo"
   }
   ```
5. Click "Next"
6. Enter secret name: `carddemo/database`
7. Add description: "CardDemo database credentials"
8. Click "Next" through remaining steps and "Store"

### JWT Secret

1. Navigate to AWS Secrets Manager in the AWS Console
2. Click "Store a new secret"
3. Select "Other type of secret"
4. Choose "Plaintext" and paste:
   ```json
   {
     "secret": "your-jwt-secret-key-minimum-256-bits"
   }
   ```
5. Click "Next"
6. Enter secret name: `carddemo/jwt`
7. Add description: "CardDemo JWT signing secret"
8. Click "Next" through remaining steps and "Store"

## IAM Permissions

The application requires the following IAM permissions:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "secretsmanager:GetSecretValue",
        "secretsmanager:DescribeSecret"
      ],
      "Resource": [
        "arn:aws:secretsmanager:us-east-1:ACCOUNT_ID:secret:carddemo/database-*",
        "arn:aws:secretsmanager:us-east-1:ACCOUNT_ID:secret:carddemo/jwt-*"
      ]
    }
  ]
}
```

Replace `ACCOUNT_ID` with your AWS account ID and `us-east-1` with your region.

## Configuration

### Environment Variables

Set the following environment variables to enable AWS Secrets Manager:

```bash
# Enable AWS Secrets Manager
export AWS_SECRETS_ENABLED=true

# AWS Region (default: us-east-1)
export AWS_REGION=us-east-1

# Secret names (optional, defaults shown)
export AWS_SECRET_DATABASE_NAME=carddemo/database
export AWS_SECRET_JWT_NAME=carddemo/jwt
```

### Application Profiles

**Development (application-dev.yml):**
- AWS Secrets Manager is **disabled** by default
- Uses local configuration values

**Production (application-prod.yml):**
- AWS Secrets Manager is **enabled** by default
- Retrieves secrets on application startup

## Testing Locally

To test AWS Secrets Manager integration locally:

1. Configure AWS CLI with credentials:
   ```bash
   aws configure
   ```

2. Create test secrets in AWS:
   ```bash
   # Follow the "Creating Secrets via AWS CLI" section above
   ```

3. Enable AWS Secrets Manager in your local environment:
   ```bash
   export AWS_SECRETS_ENABLED=true
   export AWS_REGION=us-east-1
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=prod
   ```

## Troubleshooting

### Secret Not Found

**Error:** `ResourceNotFoundException: Secrets Manager can't find the specified secret`

**Solution:**
- Verify the secret name matches the configuration
- Check that the secret exists in the correct AWS region
- Ensure AWS credentials have access to the secret

### Access Denied

**Error:** `AccessDeniedException: User is not authorized to perform: secretsmanager:GetSecretValue`

**Solution:**
- Verify IAM permissions include `secretsmanager:GetSecretValue`
- Check the resource ARN in the IAM policy matches your secrets
- Ensure the IAM role/user is attached to the EC2 instance or ECS task

### Invalid Secret Format

**Error:** `Failed to parse secret value`

**Solution:**
- Verify the secret value is valid JSON
- Check that all required fields are present
- Ensure field names match exactly (case-sensitive)

### AWS Credentials Not Found

**Error:** `Unable to load credentials from any of the providers in the chain`

**Solution:**
- Configure AWS CLI: `aws configure`
- Set environment variables: `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`
- For ECS/EC2, ensure IAM role is attached

## Security Best Practices

1. **Rotate Secrets Regularly:** Enable automatic rotation for database credentials
2. **Use IAM Roles:** Prefer IAM roles over access keys for EC2/ECS
3. **Least Privilege:** Grant only necessary permissions to access secrets
4. **Audit Access:** Enable CloudTrail logging for Secrets Manager API calls
5. **Encryption:** Secrets Manager encrypts secrets at rest using AWS KMS
6. **Secret Versioning:** Use secret versions for safe updates

## Deployment Considerations

### ECS Deployment

When deploying to ECS, ensure:
1. ECS task execution role has Secrets Manager permissions
2. Environment variables are set in task definition
3. Secrets are in the same region as ECS cluster

### EC2 Deployment

When deploying to EC2, ensure:
1. EC2 instance has IAM role with Secrets Manager permissions
2. Environment variables are set in systemd service or startup script
3. AWS CLI is configured or IAM role is attached

## Cost Considerations

AWS Secrets Manager pricing (as of 2024):
- $0.40 per secret per month
- $0.05 per 10,000 API calls

For this application:
- 2 secrets = $0.80/month
- API calls on startup only (minimal cost)

## References

- [AWS Secrets Manager Documentation](https://docs.aws.amazon.com/secretsmanager/)
- [AWS SDK for Java v2](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/)
- [Spring Boot Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)

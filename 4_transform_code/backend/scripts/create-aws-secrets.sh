#!/bin/bash

# Script to create AWS Secrets Manager secrets for CardDemo application
# Requirements: 12.3

set -e

# Configuration
AWS_REGION="${AWS_REGION:-us-east-1}"
DATABASE_SECRET_NAME="${DATABASE_SECRET_NAME:-carddemo/database}"
JWT_SECRET_NAME="${JWT_SECRET_NAME:-carddemo/jwt}"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if AWS CLI is installed
if ! command -v aws &> /dev/null; then
    print_error "AWS CLI is not installed. Please install it first."
    exit 1
fi

# Check if AWS credentials are configured
if ! aws sts get-caller-identity &> /dev/null; then
    print_error "AWS credentials are not configured. Please run 'aws configure' first."
    exit 1
fi

print_info "Creating AWS Secrets Manager secrets in region: $AWS_REGION"

# Create database credentials secret
print_info "Creating database credentials secret: $DATABASE_SECRET_NAME"

# Prompt for database credentials
read -p "Enter database host (e.g., your-rds-instance.region.rds.amazonaws.com): " DB_HOST
read -p "Enter database port [5432]: " DB_PORT
DB_PORT=${DB_PORT:-5432}
read -p "Enter database name [carddemo]: " DB_NAME
DB_NAME=${DB_NAME:-carddemo}
read -p "Enter database username [carddemo]: " DB_USERNAME
DB_USERNAME=${DB_USERNAME:-carddemo}
read -sp "Enter database password: " DB_PASSWORD
echo

# Create database secret JSON
DATABASE_SECRET_JSON=$(cat <<EOF
{
  "username": "$DB_USERNAME",
  "password": "$DB_PASSWORD",
  "host": "$DB_HOST",
  "port": "$DB_PORT",
  "database": "$DB_NAME"
}
EOF
)

# Create or update database secret
if aws secretsmanager describe-secret --secret-id "$DATABASE_SECRET_NAME" --region "$AWS_REGION" &> /dev/null; then
    print_warning "Secret $DATABASE_SECRET_NAME already exists. Updating..."
    aws secretsmanager update-secret \
        --secret-id "$DATABASE_SECRET_NAME" \
        --secret-string "$DATABASE_SECRET_JSON" \
        --region "$AWS_REGION" > /dev/null
    print_info "Database secret updated successfully"
else
    aws secretsmanager create-secret \
        --name "$DATABASE_SECRET_NAME" \
        --description "CardDemo database credentials" \
        --secret-string "$DATABASE_SECRET_JSON" \
        --region "$AWS_REGION" > /dev/null
    print_info "Database secret created successfully"
fi

# Create JWT secret
print_info "Creating JWT secret: $JWT_SECRET_NAME"

# Generate a secure random JWT secret (256 bits = 32 bytes = 64 hex characters)
JWT_SECRET=$(openssl rand -hex 32)

# Create JWT secret JSON
JWT_SECRET_JSON=$(cat <<EOF
{
  "secret": "$JWT_SECRET"
}
EOF
)

# Create or update JWT secret
if aws secretsmanager describe-secret --secret-id "$JWT_SECRET_NAME" --region "$AWS_REGION" &> /dev/null; then
    print_warning "Secret $JWT_SECRET_NAME already exists. Updating..."
    aws secretsmanager update-secret \
        --secret-id "$JWT_SECRET_NAME" \
        --secret-string "$JWT_SECRET_JSON" \
        --region "$AWS_REGION" > /dev/null
    print_info "JWT secret updated successfully"
else
    aws secretsmanager create-secret \
        --name "$JWT_SECRET_NAME" \
        --description "CardDemo JWT signing secret" \
        --secret-string "$JWT_SECRET_JSON" \
        --region "$AWS_REGION" > /dev/null
    print_info "JWT secret created successfully"
fi

print_info "All secrets created successfully!"
print_info ""
print_info "To use these secrets, set the following environment variables:"
print_info "  export AWS_SECRETS_ENABLED=true"
print_info "  export AWS_REGION=$AWS_REGION"
print_info "  export AWS_SECRET_DATABASE_NAME=$DATABASE_SECRET_NAME"
print_info "  export AWS_SECRET_JWT_NAME=$JWT_SECRET_NAME"
print_info ""
print_info "For ECS deployment, ensure your task execution role has the following permissions:"
print_info "  - secretsmanager:GetSecretValue"
print_info "  - secretsmanager:DescribeSecret"
print_info ""
print_info "Secret ARNs:"
aws secretsmanager describe-secret --secret-id "$DATABASE_SECRET_NAME" --region "$AWS_REGION" --query 'ARN' --output text
aws secretsmanager describe-secret --secret-id "$JWT_SECRET_NAME" --region "$AWS_REGION" --query 'ARN' --output text

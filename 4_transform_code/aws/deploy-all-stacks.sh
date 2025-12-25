#!/bin/bash

# CardDemo AWS CloudFormation Deployment Script
# This script deploys all CloudFormation stacks in the correct order

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
ENVIRONMENT_NAME="${ENVIRONMENT_NAME:-carddemo}"
AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}CardDemo AWS Deployment${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "Environment: $ENVIRONMENT_NAME"
echo "Region: $AWS_REGION"
echo "Account ID: $AWS_ACCOUNT_ID"
echo ""

# Function to wait for stack completion
wait_for_stack() {
    local stack_name=$1
    local operation=$2
    
    echo -e "${YELLOW}Waiting for stack $stack_name to complete $operation...${NC}"
    
    if [ "$operation" == "create" ] || [ "$operation" == "update" ]; then
        aws cloudformation wait stack-${operation}-complete \
            --stack-name "$stack_name" \
            --region "$AWS_REGION"
    elif [ "$operation" == "delete" ]; then
        aws cloudformation wait stack-delete-complete \
            --stack-name "$stack_name" \
            --region "$AWS_REGION"
    fi
    
    echo -e "${GREEN}Stack $stack_name $operation completed successfully!${NC}"
}

# Function to check if stack exists
stack_exists() {
    local stack_name=$1
    aws cloudformation describe-stacks \
        --stack-name "$stack_name" \
        --region "$AWS_REGION" \
        >/dev/null 2>&1
}

# Prompt for sensitive parameters
read -sp "Enter RDS Database Password: " DB_PASSWORD
echo ""
read -sp "Enter JWT Secret Key: " JWT_SECRET
echo ""
read -p "Enter Email for Alarm Notifications: " ALARM_EMAIL
echo ""

# Validate inputs
if [ -z "$DB_PASSWORD" ] || [ ${#DB_PASSWORD} -lt 8 ]; then
    echo -e "${RED}Error: Database password must be at least 8 characters${NC}"
    exit 1
fi

if [ -z "$JWT_SECRET" ]; then
    echo -e "${RED}Error: JWT secret key is required${NC}"
    exit 1
fi

if [ -z "$ALARM_EMAIL" ]; then
    echo -e "${RED}Error: Alarm email is required${NC}"
    exit 1
fi

# Step 1: Create ECR repositories
echo -e "${GREEN}Step 1: Creating ECR repositories...${NC}"
aws ecr describe-repositories --repository-names ${ENVIRONMENT_NAME}-backend --region "$AWS_REGION" >/dev/null 2>&1 || \
    aws ecr create-repository --repository-name ${ENVIRONMENT_NAME}-backend --region "$AWS_REGION"

aws ecr describe-repositories --repository-names ${ENVIRONMENT_NAME}-frontend --region "$AWS_REGION" >/dev/null 2>&1 || \
    aws ecr create-repository --repository-name ${ENVIRONMENT_NAME}-frontend --region "$AWS_REGION"

echo -e "${GREEN}ECR repositories created/verified${NC}"

# Step 2: Build and push Docker images
echo -e "${GREEN}Step 2: Building and pushing Docker images...${NC}"

# Login to ECR
aws ecr get-login-password --region "$AWS_REGION" | \
    docker login --username AWS --password-stdin ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com

# Build and push backend
echo "Building backend image..."
cd ../backend
docker build -t ${ENVIRONMENT_NAME}-backend:latest .
docker tag ${ENVIRONMENT_NAME}-backend:latest ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest

# Build and push frontend
echo "Building frontend image..."
cd ../frontend
docker build -t ${ENVIRONMENT_NAME}-frontend:latest .
docker tag ${ENVIRONMENT_NAME}-frontend:latest ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest

cd ../aws

echo -e "${GREEN}Docker images built and pushed${NC}"

# Step 3: Deploy Infrastructure Stack
echo -e "${GREEN}Step 3: Deploying Infrastructure Stack (VPC, RDS, Redis)...${NC}"

INFRA_STACK_NAME="${ENVIRONMENT_NAME}-infrastructure"

if stack_exists "$INFRA_STACK_NAME"; then
    echo "Stack exists, updating..."
    aws cloudformation deploy \
        --template-file cloudformation-infrastructure.yml \
        --stack-name "$INFRA_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            DatabasePassword="$DB_PASSWORD" \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION" \
        --no-fail-on-empty-changeset
else
    echo "Creating new stack..."
    aws cloudformation deploy \
        --template-file cloudformation-infrastructure.yml \
        --stack-name "$INFRA_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            DatabasePassword="$DB_PASSWORD" \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION"
fi

wait_for_stack "$INFRA_STACK_NAME" "create"

# Step 4: Deploy ECS Stack
echo -e "${GREEN}Step 4: Deploying ECS Stack (Cluster, Services, ALB)...${NC}"

ECS_STACK_NAME="${ENVIRONMENT_NAME}-ecs"
BACKEND_IMAGE_URI="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ENVIRONMENT_NAME}-backend:latest"
FRONTEND_IMAGE_URI="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ENVIRONMENT_NAME}-frontend:latest"

if stack_exists "$ECS_STACK_NAME"; then
    echo "Stack exists, updating..."
    aws cloudformation deploy \
        --template-file cloudformation-ecs.yml \
        --stack-name "$ECS_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            BackendImageUri="$BACKEND_IMAGE_URI" \
            FrontendImageUri="$FRONTEND_IMAGE_URI" \
            JWTSecret="$JWT_SECRET" \
            DatabasePassword="$DB_PASSWORD" \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION" \
        --no-fail-on-empty-changeset
else
    echo "Creating new stack..."
    aws cloudformation deploy \
        --template-file cloudformation-ecs.yml \
        --stack-name "$ECS_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            BackendImageUri="$BACKEND_IMAGE_URI" \
            FrontendImageUri="$FRONTEND_IMAGE_URI" \
            JWTSecret="$JWT_SECRET" \
            DatabasePassword="$DB_PASSWORD" \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION"
fi

wait_for_stack "$ECS_STACK_NAME" "create"

# Step 5: Deploy Auto Scaling Stack
echo -e "${GREEN}Step 5: Deploying Auto Scaling Stack...${NC}"

AUTOSCALING_STACK_NAME="${ENVIRONMENT_NAME}-autoscaling"

if stack_exists "$AUTOSCALING_STACK_NAME"; then
    echo "Stack exists, updating..."
    aws cloudformation deploy \
        --template-file cloudformation-autoscaling.yml \
        --stack-name "$AUTOSCALING_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            BackendMinCapacity=2 \
            BackendMaxCapacity=10 \
            FrontendMinCapacity=2 \
            FrontendMaxCapacity=10 \
            TargetCPUUtilization=70 \
            TargetMemoryUtilization=80 \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION" \
        --no-fail-on-empty-changeset
else
    echo "Creating new stack..."
    aws cloudformation deploy \
        --template-file cloudformation-autoscaling.yml \
        --stack-name "$AUTOSCALING_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            BackendMinCapacity=2 \
            BackendMaxCapacity=10 \
            FrontendMinCapacity=2 \
            FrontendMaxCapacity=10 \
            TargetCPUUtilization=70 \
            TargetMemoryUtilization=80 \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION"
fi

wait_for_stack "$AUTOSCALING_STACK_NAME" "create"

# Step 6: Deploy Monitoring Stack
echo -e "${GREEN}Step 6: Deploying Monitoring Stack (CloudWatch Alarms)...${NC}"

MONITORING_STACK_NAME="${ENVIRONMENT_NAME}-monitoring"

if stack_exists "$MONITORING_STACK_NAME"; then
    echo "Stack exists, updating..."
    aws cloudformation deploy \
        --template-file cloudformation-monitoring.yml \
        --stack-name "$MONITORING_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            AlarmEmail="$ALARM_EMAIL" \
            HighCPUThreshold=80 \
            HighMemoryThreshold=85 \
            HighErrorRateThreshold=10 \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION" \
        --no-fail-on-empty-changeset
else
    echo "Creating new stack..."
    aws cloudformation deploy \
        --template-file cloudformation-monitoring.yml \
        --stack-name "$MONITORING_STACK_NAME" \
        --parameter-overrides \
            EnvironmentName="$ENVIRONMENT_NAME" \
            AlarmEmail="$ALARM_EMAIL" \
            HighCPUThreshold=80 \
            HighMemoryThreshold=85 \
            HighErrorRateThreshold=10 \
        --capabilities CAPABILITY_IAM \
        --region "$AWS_REGION"
fi

wait_for_stack "$MONITORING_STACK_NAME" "create"

# Get outputs
echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Deployment Complete!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""

ALB_DNS=$(aws cloudformation describe-stacks \
    --stack-name "$ECS_STACK_NAME" \
    --query 'Stacks[0].Outputs[?OutputKey==`LoadBalancerDNS`].OutputValue' \
    --output text \
    --region "$AWS_REGION")

echo "Application URL: http://$ALB_DNS"
echo "Backend API URL: http://$ALB_DNS/api"
echo ""
echo "CloudWatch Dashboard: https://console.aws.amazon.com/cloudwatch/home?region=${AWS_REGION}#dashboards:name=${ENVIRONMENT_NAME}-dashboard"
echo ""
echo -e "${YELLOW}Note: Please confirm the SNS subscription email sent to $ALARM_EMAIL${NC}"
echo ""
echo "To view logs:"
echo "  Backend: aws logs tail /ecs/${ENVIRONMENT_NAME}-backend --follow --region $AWS_REGION"
echo "  Frontend: aws logs tail /ecs/${ENVIRONMENT_NAME}-frontend --follow --region $AWS_REGION"
echo ""

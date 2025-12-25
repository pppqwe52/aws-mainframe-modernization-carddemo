#!/bin/bash

# CardDemo AWS CloudFormation Cleanup Script
# This script deletes all CloudFormation stacks in the correct order

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
ENVIRONMENT_NAME="${ENVIRONMENT_NAME:-carddemo}"
AWS_REGION="${AWS_REGION:-us-east-1}"

echo -e "${RED}========================================${NC}"
echo -e "${RED}CardDemo AWS Cleanup${NC}"
echo -e "${RED}========================================${NC}"
echo ""
echo "Environment: $ENVIRONMENT_NAME"
echo "Region: $AWS_REGION"
echo ""
echo -e "${YELLOW}WARNING: This will delete all resources!${NC}"
read -p "Are you sure you want to continue? (yes/no): " CONFIRM

if [ "$CONFIRM" != "yes" ]; then
    echo "Cleanup cancelled"
    exit 0
fi

# Function to wait for stack deletion
wait_for_stack_deletion() {
    local stack_name=$1
    
    echo -e "${YELLOW}Waiting for stack $stack_name to be deleted...${NC}"
    aws cloudformation wait stack-delete-complete \
        --stack-name "$stack_name" \
        --region "$AWS_REGION" || true
    
    echo -e "${GREEN}Stack $stack_name deleted successfully!${NC}"
}

# Function to check if stack exists
stack_exists() {
    local stack_name=$1
    aws cloudformation describe-stacks \
        --stack-name "$stack_name" \
        --region "$AWS_REGION" \
        >/dev/null 2>&1
}

# Function to delete stack
delete_stack() {
    local stack_name=$1
    
    if stack_exists "$stack_name"; then
        echo -e "${YELLOW}Deleting stack: $stack_name${NC}"
        aws cloudformation delete-stack \
            --stack-name "$stack_name" \
            --region "$AWS_REGION"
        wait_for_stack_deletion "$stack_name"
    else
        echo -e "${YELLOW}Stack $stack_name does not exist, skipping${NC}"
    fi
}

# Delete stacks in reverse order
echo -e "${GREEN}Step 1: Deleting Monitoring Stack...${NC}"
delete_stack "${ENVIRONMENT_NAME}-monitoring"

echo -e "${GREEN}Step 2: Deleting Auto Scaling Stack...${NC}"
delete_stack "${ENVIRONMENT_NAME}-autoscaling"

echo -e "${GREEN}Step 3: Deleting ECS Stack...${NC}"
delete_stack "${ENVIRONMENT_NAME}-ecs"

echo -e "${GREEN}Step 4: Deleting Infrastructure Stack...${NC}"
delete_stack "${ENVIRONMENT_NAME}-infrastructure"

# Delete ECR repositories
echo -e "${GREEN}Step 5: Deleting ECR repositories...${NC}"
aws ecr delete-repository \
    --repository-name ${ENVIRONMENT_NAME}-backend \
    --force \
    --region "$AWS_REGION" 2>/dev/null || echo "Backend repository already deleted"

aws ecr delete-repository \
    --repository-name ${ENVIRONMENT_NAME}-frontend \
    --force \
    --region "$AWS_REGION" 2>/dev/null || echo "Frontend repository already deleted"

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Cleanup Complete!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "All resources have been deleted."
echo ""

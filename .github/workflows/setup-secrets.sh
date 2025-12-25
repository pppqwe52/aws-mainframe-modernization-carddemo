#!/bin/bash

# CI/CD Pipeline Secrets Setup Script
# This script helps configure required GitHub secrets for the CI/CD pipeline

set -e

echo "=========================================="
echo "CI/CD Pipeline Secrets Setup"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if GitHub CLI is installed
if ! command -v gh &> /dev/null; then
    echo -e "${RED}Error: GitHub CLI (gh) is not installed${NC}"
    echo "Please install it from: https://cli.github.com/"
    exit 1
fi

# Check if user is authenticated
if ! gh auth status &> /dev/null; then
    echo -e "${RED}Error: Not authenticated with GitHub CLI${NC}"
    echo "Please run: gh auth login"
    exit 1
fi

echo -e "${GREEN}✓ GitHub CLI is installed and authenticated${NC}"
echo ""

# Get repository information
REPO=$(gh repo view --json nameWithOwner -q .nameWithOwner)
echo "Repository: $REPO"
echo ""

# Function to set secret
set_secret() {
    local secret_name=$1
    local secret_description=$2
    local is_optional=$3
    
    echo -e "${YELLOW}Setting up: $secret_name${NC}"
    echo "Description: $secret_description"
    
    if [ "$is_optional" = "true" ]; then
        echo -e "${YELLOW}(Optional - press Enter to skip)${NC}"
    fi
    
    read -sp "Enter value: " secret_value
    echo ""
    
    if [ -z "$secret_value" ] && [ "$is_optional" = "true" ]; then
        echo -e "${YELLOW}Skipped${NC}"
        echo ""
        return
    fi
    
    if [ -z "$secret_value" ]; then
        echo -e "${RED}Error: Value cannot be empty${NC}"
        echo ""
        return 1
    fi
    
    echo "$secret_value" | gh secret set "$secret_name" --repo "$REPO"
    echo -e "${GREEN}✓ Secret set successfully${NC}"
    echo ""
}

echo "=========================================="
echo "AWS Credentials"
echo "=========================================="
echo ""

set_secret "AWS_DEPLOY_ROLE_ARN" \
    "IAM role ARN for deployment (e.g., arn:aws:iam::123456789012:role/GitHubActionsDeployRole)" \
    "false"

set_secret "AWS_ACCOUNT_ID" \
    "AWS account ID (e.g., 123456789012)" \
    "false"

set_secret "CLOUDFRONT_DISTRIBUTION_ID" \
    "CloudFront distribution ID for production (e.g., E1234567890ABC)" \
    "false"

echo "=========================================="
echo "Code Coverage"
echo "=========================================="
echo ""

set_secret "CODECOV_TOKEN" \
    "Codecov upload token from https://codecov.io/" \
    "true"

echo "=========================================="
echo "Notifications"
echo "=========================================="
echo ""

set_secret "SLACK_WEBHOOK_URL" \
    "Slack webhook URL for deployment notifications" \
    "true"

echo ""
echo "=========================================="
echo "Environment Configuration"
echo "=========================================="
echo ""

echo "Now you need to configure GitHub Environments:"
echo ""
echo "1. Go to: https://github.com/$REPO/settings/environments"
echo ""
echo "2. Create 'staging' environment:"
echo "   - Name: staging"
echo "   - URL: https://staging.carddemo.example.com"
echo "   - Protection rules: None (optional)"
echo ""
echo "3. Create 'production' environment:"
echo "   - Name: production"
echo "   - URL: https://carddemo.example.com"
echo "   - Protection rules: Required reviewers (recommended)"
echo "   - Wait timer: 5 minutes (recommended)"
echo ""

read -p "Press Enter when you've configured the environments..."

echo ""
echo "=========================================="
echo "AWS Infrastructure Setup"
echo "=========================================="
echo ""

echo "Make sure you have the following AWS resources configured:"
echo ""
echo "Staging Environment:"
echo "  - ECS Cluster: carddemo-staging-cluster"
echo "  - Backend Service: carddemo-backend-service"
echo "  - Frontend Service: carddemo-frontend-service"
echo "  - Task Definitions: carddemo-backend-staging, carddemo-frontend-staging"
echo ""
echo "Production Environment:"
echo "  - ECS Cluster: carddemo-prod-cluster"
echo "  - Backend Service: carddemo-backend-service"
echo "  - Frontend Service: carddemo-frontend-service"
echo "  - Task Definitions: carddemo-backend-production, carddemo-frontend-production"
echo "  - CodeDeploy Applications: carddemo-backend, carddemo-frontend"
echo "  - CodeDeploy Deployment Groups: carddemo-backend-dg, carddemo-frontend-dg"
echo ""

read -p "Press Enter when AWS infrastructure is ready..."

echo ""
echo "=========================================="
echo "Verification"
echo "=========================================="
echo ""

echo "Verifying secrets..."
gh secret list --repo "$REPO"

echo ""
echo -e "${GREEN}=========================================="
echo "Setup Complete!"
echo "==========================================${NC}"
echo ""
echo "Next steps:"
echo "1. Review the workflows in .github/workflows/"
echo "2. Update AppSpec files with your subnet and security group IDs"
echo "3. Push code to trigger the pipeline"
echo "4. Monitor the Actions tab for workflow runs"
echo ""
echo "For more information, see:"
echo "  - .github/workflows/IMPLEMENTATION_GUIDE.md"
echo "  - .github/workflows/README.md"
echo ""

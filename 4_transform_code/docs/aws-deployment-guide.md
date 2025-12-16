# AWS Deployment Guide for CardDemo

## Overview

This guide provides step-by-step instructions for deploying the CardDemo application to AWS using ECS (Elastic Container Service), RDS (Relational Database Service), and CloudFront.

## Architecture

```
Internet
   │
   ▼
CloudFront (CDN)
   │
   ├─────────────────┐
   │                 │
   ▼                 ▼
S3 Bucket        Application Load Balancer
(Static)              │
                      ▼
                 ECS Fargate Cluster
                      │
                 ┌────┴────┐
                 │         │
                 ▼         ▼
            Backend    Backend
            Task 1     Task 2
                 │
                 ▼
            RDS PostgreSQL
```

## Prerequisites

### AWS Account Setup
- AWS account with appropriate permissions
- AWS CLI installed and configured
- IAM user with following permissions:
  - ECS full access
  - ECR full access
  - RDS full access
  - VPC full access
  - CloudFormation full access
  - S3 full access
  - CloudFront full access
  - IAM role creation

### Local Tools
- Docker installed
- AWS CLI v2
- jq (JSON processor)
- Git

## Step 1: Prepare AWS Infrastructure

### 1.1 Create VPC and Subnets


```bash
# Create VPC
aws ec2 create-vpc \
  --cidr-block 10.0.0.0/16 \
  --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=carddemo-vpc}]'

# Create public subnets (for ALB)
aws ec2 create-subnet \
  --vpc-id <vpc-id> \
  --cidr-block 10.0.1.0/24 \
  --availability-zone us-east-1a \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=carddemo-public-1a}]'

aws ec2 create-subnet \
  --vpc-id <vpc-id> \
  --cidr-block 10.0.2.0/24 \
  --availability-zone us-east-1b \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=carddemo-public-1b}]'

# Create private subnets (for ECS and RDS)
aws ec2 create-subnet \
  --vpc-id <vpc-id> \
  --cidr-block 10.0.11.0/24 \
  --availability-zone us-east-1a \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=carddemo-private-1a}]'

aws ec2 create-subnet \
  --vpc-id <vpc-id> \
  --cidr-block 10.0.12.0/24 \
  --availability-zone us-east-1b \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=carddemo-private-1b}]'
```

### 1.2 Create Internet Gateway and NAT Gateway

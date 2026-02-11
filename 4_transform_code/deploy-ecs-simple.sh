#!/bin/bash

# 簡化版 ECS 部署腳本 - 禁用 Circuit Breaker
set -e

ENVIRONMENT_NAME="carddemo"
REGION="us-east-1"
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

BACKEND_IMAGE_URI="${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/carddemo-backend:amd64"
FRONTEND_IMAGE_URI="${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/carddemo-frontend:amd64"

JWT_SECRET=$(openssl rand -base64 32)
DB_PASSWORD="CardDemo2024!"

echo "🚀 開始部署 CardDemo ECS 服務 (簡化版)..."
echo "📍 Region: ${REGION}"
echo "🏗️  Backend Image: ${BACKEND_IMAGE_URI}"
echo "🎨 Frontend Image: ${FRONTEND_IMAGE_URI}"

# 先刪除失敗的堆疊
echo "🗑️  刪除失敗的堆疊..."
aws cloudformation delete-stack --stack-name ${ENVIRONMENT_NAME}-ecs --region ${REGION} 2>/dev/null || true
aws cloudformation wait stack-delete-complete --stack-name ${ENVIRONMENT_NAME}-ecs --region ${REGION} 2>/dev/null || true

# 建立簡化的 CloudFormation 模板
cat > /tmp/ecs-simple.yml << 'EOF'
AWSTemplateFormatVersion: '2010-09-09'
Description: 'CardDemo ECS - Simplified Version'

Parameters:
  EnvironmentName:
    Type: String
    Default: carddemo
  BackendImageUri:
    Type: String
  FrontendImageUri:
    Type: String
  JWTSecret:
    Type: String
    NoEcho: true
  DatabasePassword:
    Type: String
    NoEcho: true

Resources:
  ECSCluster:
    Type: AWS::ECS::Cluster
    Properties:
      ClusterName: !Sub ${EnvironmentName}-cluster

  ECSTaskExecutionRole:
    Type: AWS::IAM::Role
    Properties:
      AssumeRolePolicyDocument:
        Version: '2012-10-17'
        Statement:
          - Effect: Allow
            Principal:
              Service: ecs-tasks.amazonaws.com
            Action: 'sts:AssumeRole'
      ManagedPolicyArns:
        - 'arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy'

  BackendLogGroup:
    Type: AWS::Logs::LogGroup
    Properties:
      LogGroupName: !Sub /ecs/${EnvironmentName}-backend
      RetentionInDays: 7

  FrontendLogGroup:
    Type: AWS::Logs::LogGroup
    Properties:
      LogGroupName: !Sub /ecs/${EnvironmentName}-frontend
      RetentionInDays: 7

  BackendTaskDefinition:
    Type: AWS::ECS::TaskDefinition
    Properties:
      Family: !Sub ${EnvironmentName}-backend
      NetworkMode: awsvpc
      RequiresCompatibilities:
        - FARGATE
      Cpu: '512'
      Memory: '1024'
      ExecutionRoleArn: !GetAtt ECSTaskExecutionRole.Arn
      ContainerDefinitions:
        - Name: backend
          Image: !Ref BackendImageUri
          Essential: true
          Memory: 1024
          PortMappings:
            - ContainerPort: 8080
              Protocol: tcp
          Environment:
            - Name: SPRING_PROFILES_ACTIVE
              Value: prod
            - Name: SPRING_DATASOURCE_URL
              Value: !Sub
                - 'jdbc:postgresql://${RDSEndpoint}:${RDSPort}/carddemo'
                - RDSEndpoint:
                    Fn::ImportValue: !Sub ${EnvironmentName}-RDSEndpoint
                  RDSPort:
                    Fn::ImportValue: !Sub ${EnvironmentName}-RDSPort
            - Name: SPRING_DATASOURCE_USERNAME
              Value: carddemo
            - Name: SPRING_DATASOURCE_PASSWORD
              Value: !Ref DatabasePassword
            - Name: JWT_SECRET
              Value: !Ref JWTSecret
          LogConfiguration:
            LogDriver: awslogs
            Options:
              awslogs-group: !Ref BackendLogGroup
              awslogs-region: !Ref AWS::Region
              awslogs-stream-prefix: ecs

  FrontendTaskDefinition:
    Type: AWS::ECS::TaskDefinition
    Properties:
      Family: !Sub ${EnvironmentName}-frontend
      NetworkMode: awsvpc
      RequiresCompatibilities:
        - FARGATE
      Cpu: '256'
      Memory: '512'
      ExecutionRoleArn: !GetAtt ECSTaskExecutionRole.Arn
      ContainerDefinitions:
        - Name: frontend
          Image: !Ref FrontendImageUri
          Essential: true
          Memory: 512
          PortMappings:
            - ContainerPort: 80
              Protocol: tcp
          Environment:
            - Name: VITE_API_BASE_URL
              Value: '/api'
          LogConfiguration:
            LogDriver: awslogs
            Options:
              awslogs-group: !Ref FrontendLogGroup
              awslogs-region: !Ref AWS::Region
              awslogs-stream-prefix: ecs

  BackendECSService:
    Type: AWS::ECS::Service
    Properties:
      ServiceName: !Sub ${EnvironmentName}-backend-service
      Cluster: !Ref ECSCluster
      TaskDefinition: !Ref BackendTaskDefinition
      DesiredCount: 1
      LaunchType: FARGATE
      NetworkConfiguration:
        AwsvpcConfiguration:
          AssignPublicIp: ENABLED
          Subnets:
            - Fn::ImportValue: !Sub ${EnvironmentName}-PublicSubnet1
            - Fn::ImportValue: !Sub ${EnvironmentName}-PublicSubnet2
          SecurityGroups:
            - Fn::ImportValue: !Sub ${EnvironmentName}-ECSSecurityGroup

  FrontendECSService:
    Type: AWS::ECS::Service
    Properties:
      ServiceName: !Sub ${EnvironmentName}-frontend-service
      Cluster: !Ref ECSCluster
      TaskDefinition: !Ref FrontendTaskDefinition
      DesiredCount: 1
      LaunchType: FARGATE
      NetworkConfiguration:
        AwsvpcConfiguration:
          AssignPublicIp: ENABLED
          Subnets:
            - Fn::ImportValue: !Sub ${EnvironmentName}-PublicSubnet1
            - Fn::ImportValue: !Sub ${EnvironmentName}-PublicSubnet2
          SecurityGroups:
            - Fn::ImportValue: !Sub ${EnvironmentName}-ECSSecurityGroup

Outputs:
  ClusterName:
    Description: ECS Cluster Name
    Value: !Ref ECSCluster
  BackendServiceName:
    Description: Backend ECS Service Name
    Value: !GetAtt BackendECSService.Name
  FrontendServiceName:
    Description: Frontend ECS Service Name
    Value: !GetAtt FrontendECSService.Name
EOF

# 部署簡化版本
aws cloudformation deploy \
  --template-file /tmp/ecs-simple.yml \
  --stack-name ${ENVIRONMENT_NAME}-ecs-simple \
  --parameter-overrides \
    EnvironmentName=${ENVIRONMENT_NAME} \
    BackendImageUri=${BACKEND_IMAGE_URI} \
    FrontendImageUri=${FRONTEND_IMAGE_URI} \
    JWTSecret=${JWT_SECRET} \
    DatabasePassword=${DB_PASSWORD} \
  --capabilities CAPABILITY_IAM \
  --region ${REGION}

if [ $? -eq 0 ]; then
    echo "✅ 簡化版 ECS 堆疊部署成功！"
    echo ""
    echo "📋 檢查服務狀態:"
    echo "   aws ecs describe-services --cluster ${ENVIRONMENT_NAME}-cluster --services ${ENVIRONMENT_NAME}-backend-service ${ENVIRONMENT_NAME}-frontend-service --region ${REGION}"
    echo ""
    echo "📋 檢查任務狀態:"
    echo "   aws ecs list-tasks --cluster ${ENVIRONMENT_NAME}-cluster --region ${REGION}"
else
    echo "❌ 簡化版 ECS 堆疊部署失敗！"
    exit 1
fi

# CardDemo AWS 雲端架構文件

## 🏗️ 架構概覽

```mermaid
graph TB
    %% Internet and Load Balancers
    Internet[🌐 Internet] --> FrontendALB[🔄 Frontend ALB<br/>carddemo-frontend-alb]
    Internet --> BackendALB[🔄 Backend ALB<br/>carddemo-alb]
    
    %% VPC Container
    subgraph VPC["🏢 VPC: vpc-0853fe5ace9ed330b"]
        %% Public Subnets
        subgraph PublicAZ1["📍 Public Subnet (us-east-1a)<br/>subnet-01eb50bec3422ebd5"]
            FrontendTask1[🖥️ Frontend Task<br/>CPU: 256m<br/>Memory: 512MB<br/>Port: 80]
            BackendTask1[⚙️ Backend Task<br/>CPU: 512m<br/>Memory: 1GB<br/>Port: 8080]
        end
        
        subgraph PublicAZ2["📍 Public Subnet (us-east-1b)<br/>subnet-0300cc4f97dd2579f"]
            FrontendTask2[🖥️ Frontend Task<br/>(Standby)]
            BackendTask2[⚙️ Backend Task<br/>(Standby)]
        end
        
        %% Private Subnets
        subgraph PrivateAZ1["🔒 Private Subnet (us-east-1a)<br/>subnet-0add834d9d8cab659"]
            RDSPrimary[🗄️ RDS PostgreSQL<br/>carddemo-postgres<br/>db.t3.micro<br/>Storage: 20GB<br/>Port: 5432]
        end
        
        subgraph PrivateAZ2["🔒 Private Subnet (us-east-1b)<br/>subnet-092cdee3f4e3fa1c4"]
            RDSStandby[🗄️ RDS Standby<br/>Multi-AZ Replica]
        end
    end
    
    %% ECS Cluster
    subgraph ECSCluster["🐳 ECS Cluster: carddemo-cluster"]
        subgraph FrontendService["🖥️ Frontend Service<br/>carddemo-frontend-service"]
            FrontendConfig["📋 Configuration<br/>• Desired: 1 task<br/>• Launch Type: Fargate<br/>• Image: carddemo-frontend:final"]
        end
        
        subgraph BackendService["⚙️ Backend Service<br/>carddemo-backend-service"]
            BackendConfig["📋 Configuration<br/>• Desired: 1 task<br/>• Auto Scaling: 2-10 tasks<br/>• CPU Threshold: 70%<br/>• Launch Type: Fargate<br/>• Image: carddemo-backend:latest"]
        end
    end
    
    %% ECR Repositories
    subgraph ECR["📦 ECR Repositories"]
        FrontendECR[🖥️ carddemo-frontend<br/>Image: final<br/>Encryption: AES256]
        BackendECR[⚙️ carddemo-backend<br/>Image: latest<br/>Encryption: AES256]
    end
    
    %% CloudWatch
    subgraph CloudWatch["📊 CloudWatch"]
        Dashboard[📈 Dashboard<br/>CardDemo-LoadTest-Dashboard]
        Alarms[🚨 Alarms<br/>• CPU > 80%<br/>• Memory > 80%<br/>• Auto Scaling Alarms]
        Logs[📝 Logs<br/>• /ecs/carddemo-frontend<br/>• /ecs/carddemo-backend]
    end
    
    %% Auto Scaling
    subgraph AutoScaling["🔄 Auto Scaling"]
        ScalingPolicy[📏 Scaling Policy<br/>• Target: CPU 70%<br/>• Min: 2 tasks<br/>• Max: 10 tasks<br/>• Cooldown: 5 min]
    end
    
    %% Load Testing
    subgraph LoadTest["🔥 Load Testing"]
        JMeter[🧪 JMeter<br/>• 50 concurrent users<br/>• 5 min duration<br/>• Endpoints: /health, /login]
    end
    
    %% Connections
    FrontendALB --> FrontendTask1
    FrontendALB --> FrontendTask2
    BackendALB --> BackendTask1
    BackendALB --> BackendTask2
    
    BackendTask1 --> RDSPrimary
    BackendTask2 --> RDSPrimary
    RDSPrimary -.-> RDSStandby
    
    FrontendTask1 --> BackendALB
    FrontendTask2 --> BackendALB
    
    %% ECR to Tasks
    FrontendECR -.-> FrontendTask1
    BackendECR -.-> BackendTask1
    
    %% Monitoring
    BackendTask1 --> CloudWatch
    FrontendTask1 --> CloudWatch
    BackendALB --> CloudWatch
    FrontendALB --> CloudWatch
    
    %% Auto Scaling
    CloudWatch --> AutoScaling
    AutoScaling --> BackendService
    
    %% Load Testing
    JMeter --> BackendALB
    
    %% Styling
    classDef vpc fill:#e1f5fe
    classDef public fill:#f3e5f5
    classDef private fill:#fff3e0
    classDef ecs fill:#e8f5e8
    classDef rds fill:#fce4ec
    classDef ecr fill:#f1f8e9
    classDef monitoring fill:#fff8e1
    classDef loadtest fill:#ffebee
    
    class VPC vpc
    class PublicAZ1,PublicAZ2 public
    class PrivateAZ1,PrivateAZ2 private
    class ECSCluster,FrontendService,BackendService ecs
    class RDSPrimary,RDSStandby rds
    class ECR,FrontendECR,BackendECR ecr
    class CloudWatch,AutoScaling monitoring
    class LoadTest,JMeter loadtest
```

## 📊 架構規格詳細說明

### 🖥️ Frontend Service (前端服務)
| 項目 | 規格 |
|------|------|
| **平台** | ECS Fargate |
| **CPU** | 256 vCPU (0.25 核心) |
| **Memory** | 512 MB |
| **Port** | 80 |
| **Image** | carddemo-frontend:final |
| **Desired Count** | 1 |
| **Load Balancer** | carddemo-frontend-alb |

### ⚙️ Backend Service (後端服務)
| 項目 | 規格 |
|------|------|
| **平台** | ECS Fargate |
| **CPU** | 512 vCPU (0.5 核心) |
| **Memory** | 1024 MB (1 GB) |
| **Port** | 8080 |
| **Image** | carddemo-backend:latest |
| **Desired Count** | 1 |
| **Auto Scaling** | 2-10 tasks |
| **Scaling Trigger** | CPU > 70% |
| **Load Balancer** | carddemo-alb |
| **Health Check** | /api/actuator/health |

### 🗄️ Database (資料庫)
| 項目 | 規格 |
|------|------|
| **Engine** | PostgreSQL 15.7 |
| **Instance Type** | db.t3.micro |
| **Storage** | 20 GB (GP3) |
| **IOPS** | 3000 |
| **Throughput** | 125 MB/s |
| **Multi-AZ** | Enabled |
| **Backup Retention** | 7 days |
| **Encryption** | Enabled (KMS) |
| **Port** | 5432 |

### 🌐 Network Architecture (網路架構)
| 項目 | 規格 |
|------|------|
| **VPC** | vpc-0853fe5ace9ed330b |
| **Region** | us-east-1 |
| **Availability Zones** | us-east-1a, us-east-1b |
| **Public Subnets** | 2 個 (ALB + ECS Tasks) |
| **Private Subnets** | 2 個 (RDS Multi-AZ) |
| **Internet Gateway** | Enabled |
| **NAT Gateway** | Not configured |

### 📦 Container Registry (容器註冊表)
| 項目 | 規格 |
|------|------|
| **Frontend ECR** | carddemo-frontend |
| **Backend ECR** | carddemo-backend |
| **Encryption** | AES256 |
| **Image Scanning** | Disabled |
| **Tag Mutability** | Mutable |

### 🔄 Auto Scaling Configuration (自動擴展配置)
| 項目 | 規格 |
|------|------|
| **Service** | carddemo-backend-service |
| **Min Capacity** | 2 tasks |
| **Max Capacity** | 10 tasks |
| **Target Metric** | CPU Utilization |
| **Target Value** | 70% |
| **Scale Out Cooldown** | 300 seconds |
| **Scale In Cooldown** | 300 seconds |

### 📊 Monitoring & Alerting (監控與告警)
| 項目 | 規格 |
|------|------|
| **Dashboard** | CardDemo-LoadTest-Dashboard |
| **CPU Alarm** | > 80% (2 evaluation periods) |
| **Memory Alarm** | > 80% (2 evaluation periods) |
| **Log Groups** | /ecs/carddemo-frontend, /ecs/carddemo-backend |
| **Metrics** | ECS, ALB, Auto Scaling |

### 🔥 Load Testing Configuration (壓測配置)
| 項目 | 規格 |
|------|------|
| **Tool** | Apache JMeter |
| **Concurrent Users** | 50 |
| **Ramp-up Time** | 60 seconds |
| **Test Duration** | 5 minutes |
| **Loop Count** | 10 |
| **Test Endpoints** | /api/actuator/health, /api/auth/login |

## 🔗 重要資源 ARN

### ECS Resources
- **Cluster**: `arn:aws:ecs:us-east-1:670326883776:cluster/carddemo-cluster`
- **Frontend Service**: `arn:aws:ecs:us-east-1:670326883776:service/carddemo-cluster/carddemo-frontend-service`
- **Backend Service**: `arn:aws:ecs:us-east-1:670326883776:service/carddemo-cluster/carddemo-backend-service`

### Load Balancers
- **Frontend ALB**: `arn:aws:elasticloadbalancing:us-east-1:670326883776:loadbalancer/app/carddemo-frontend-alb/9256c02fd8267c02`
- **Backend ALB**: `arn:aws:elasticloadbalancing:us-east-1:670326883776:loadbalancer/app/carddemo-alb/2ba134d3d784bc1b`

### Database
- **RDS Instance**: `arn:aws:rds:us-east-1:670326883776:db:carddemo-postgres`

### ECR Repositories
- **Frontend**: `arn:aws:ecr:us-east-1:670326883776:repository/carddemo-frontend`
- **Backend**: `arn:aws:ecr:us-east-1:670326883776:repository/carddemo-backend`

## 🚀 部署流程

### 1. 容器映像建置
```bash
# Frontend
docker build -t carddemo-frontend ./frontend
docker tag carddemo-frontend:latest 670326883776.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:final

# Backend  
docker build -t carddemo-backend ./backend
docker tag carddemo-backend:latest 670326883776.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
```

### 2. 推送到 ECR
```bash
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin 670326883776.dkr.ecr.us-east-1.amazonaws.com
docker push 670326883776.dkr.ecr.us-east-1.amazonaws.com/carddemo-frontend:final
docker push 670326883776.dkr.ecr.us-east-1.amazonaws.com/carddemo-backend:latest
```

### 3. 更新 ECS 服務
```bash
aws ecs update-service --cluster carddemo-cluster --service carddemo-frontend-service --force-new-deployment
aws ecs update-service --cluster carddemo-cluster --service carddemo-backend-service --force-new-deployment
```

## 📈 性能基準

### 正常負載
- **CPU 使用率**: 30-50%
- **Memory 使用率**: 40-60%
- **響應時間**: < 200ms
- **吞吐量**: ~100 RPS
- **任務數**: 2 個

### 高負載 (壓測期間)
- **CPU 使用率**: 70-80%
- **Memory 使用率**: 60-80%
- **響應時間**: 200-500ms
- **吞吐量**: ~500 RPS
- **任務數**: 3-10 個 (自動擴展)

## 🔧 維護與故障排除

### 常見問題
1. **任務無法啟動**: 檢查 ECR 映像、IAM 角色權限
2. **自動擴展不生效**: 確認 CloudWatch 指標、Auto Scaling 政策
3. **資料庫連接失敗**: 檢查安全群組、網路配置
4. **高延遲**: 檢查資料庫性能、任務資源配置

### 監控連結
- [CloudWatch Dashboard](https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#dashboards:name=CardDemo-LoadTest-Dashboard)
- [ECS Cluster](https://console.aws.amazon.com/ecs/home?region=us-east-1#/clusters/carddemo-cluster)
- [RDS Instance](https://console.aws.amazon.com/rds/home?region=us-east-1#database:id=carddemo-postgres)

---

**文件版本**: 1.0  
**最後更新**: 2025-12-29  
**維護者**: AWS CardDemo Team

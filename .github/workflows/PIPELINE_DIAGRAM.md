# CI/CD Pipeline Architecture Diagram

## Complete Pipeline Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Developer Workflow                           │
└─────────────────────────────────────────────────────────────────────┘
                                   │
                    ┌──────────────┼──────────────┐
                    │              │              │
                    ▼              ▼              ▼
            ┌──────────────┐ ┌──────────┐ ┌──────────────┐
            │ Push to      │ │ Push to  │ │ Push to      │
            │ feature/*    │ │ develop  │ │ main         │
            └──────┬───────┘ └────┬─────┘ └──────┬───────┘
                   │              │              │
                   └──────┬───────┴──────┬───────┘
                          │              │
                          ▼              │
┌─────────────────────────────────────────────────────────────────────┐
│                      TESTING PIPELINE (test.yml)                     │
├─────────────────────────────────────────────────────────────────────┤
│                                                                       │
│  ┌────────────────────────────────────────────────────────────┐    │
│  │              Parallel Test Execution                        │    │
│  ├────────────────────────────────────────────────────────────┤    │
│  │                                                              │    │
│  │  ┌──────────────────┐  ┌──────────────────┐               │    │
│  │  │  Backend Tests   │  │  Frontend Tests  │               │    │
│  │  ├──────────────────┤  ├──────────────────┤               │    │
│  │  │ • JUnit Tests    │  │ • Vitest Tests   │               │    │
│  │  │ • Integration    │  │ • ESLint         │               │    │
│  │  │ • PostgreSQL     │  │ • Prettier       │               │    │
│  │  │ • Redis          │  │ • Type Check     │               │    │
│  │  │ • JaCoCo 80%     │  │ • Coverage 80%   │               │    │
│  │  │ • Upload to      │  │ • Upload to      │               │    │
│  │  │   Codecov        │  │   Codecov        │               │    │
│  │  └────────┬─────────┘  └────────┬─────────┘               │    │
│  │           │                     │                          │    │
│  │           └──────────┬──────────┘                          │    │
│  │                      ▼                                     │    │
│  │           ┌──────────────────┐                            │    │
│  │           │  Frontend E2E    │                            │    │
│  │           ├──────────────────┤                            │    │
│  │           │ • Playwright     │                            │    │
│  │           │ • Chromium       │                            │    │
│  │           │ • Screenshots    │                            │    │
│  │           └────────┬─────────┘                            │    │
│  └──────────────────────┼────────────────────────────────────┘    │
│                         ▼                                          │
│              ┌──────────────────┐                                 │
│              │  Test Summary    │                                 │
│              ├──────────────────┤                                 │
│              │ • Aggregate      │                                 │
│              │ • Pass/Fail      │                                 │
│              │ • GitHub Summary │                                 │
│              └────────┬─────────┘                                 │
└─────────────────────────┼─────────────────────────────────────────┘
                          │
                          ▼
                    ┌──────────┐
                    │ All Pass?│
                    └─────┬────┘
                          │
                ┌─────────┴─────────┐
                │                   │
                ▼ NO                ▼ YES
          ┌──────────┐      ┌──────────────┐
          │  STOP    │      │  Continue to │
          │  Failed  │      │  Deployment  │
          └──────────┘      └──────┬───────┘
                                   │
                                   ▼
┌─────────────────────────────────────────────────────────────────────┐
│                   DEPLOYMENT PIPELINE (deploy.yml)                   │
├─────────────────────────────────────────────────────────────────────┤
│                                                                       │
│  ┌────────────────────────────────────────────────────────────┐    │
│  │              Build and Push Images                          │    │
│  ├────────────────────────────────────────────────────────────┤    │
│  │                                                              │    │
│  │  ┌──────────────────┐  ┌──────────────────┐               │    │
│  │  │  Backend Image   │  │  Frontend Image  │               │    │
│  │  ├──────────────────┤  ├──────────────────┤               │    │
│  │  │ • Docker Build   │  │ • Docker Build   │               │    │
│  │  │ • Multi-stage    │  │ • Multi-stage    │               │    │
│  │  │ • Push to ECR    │  │ • Push to ECR    │               │    │
│  │  │ • Tag: branch-sha│  │ • Tag: branch-sha│               │    │
│  │  │ • Trivy Scan     │  │ • Trivy Scan     │               │    │
│  │  │ • Security Report│  │ • Security Report│               │    │
│  │  └────────┬─────────┘  └────────┬─────────┘               │    │
│  │           └──────────┬───────────┘                         │    │
│  └──────────────────────┼─────────────────────────────────────┘    │
│                         ▼                                           │
│              ┌──────────────────┐                                  │
│              │  Branch Check    │                                  │
│              └─────┬────────┬───┘                                  │
│                    │        │                                      │
│         ┌──────────┘        └──────────┐                          │
│         ▼                               ▼                          │
│  ┌──────────────────┐          ┌──────────────────┐              │
│  │ Deploy Staging   │          │ Deploy Production│              │
│  │ (develop branch) │          │ (main branch)    │              │
│  ├──────────────────┤          ├──────────────────┤              │
│  │                  │          │                  │              │
│  │ 1. Download      │          │ 1. Create Backup │              │
│  │    Task Defs     │          │ 2. Download      │              │
│  │ 2. Update Images │          │    Task Defs     │              │
│  │ 3. Deploy ECS    │          │ 3. Update Images │              │
│  │    (Rolling)     │          │ 4. Deploy ECS    │              │
│  │ 4. Wait 10min    │          │    (Blue-Green)  │              │
│  │ 5. Smoke Tests:  │          │ 5. Wait 15min    │              │
│  │    • Health      │          │ 6. Smoke Tests:  │              │
│  │    • Frontend    │          │    • Health      │              │
│  │    • API         │          │    • Frontend    │              │
│  │ 6. Slack Notify  │          │    • API         │              │
│  │                  │          │    • Database    │              │
│  │                  │          │    • Redis       │              │
│  │                  │          │ 7. CloudFront    │              │
│  │                  │          │    Invalidation  │              │
│  │                  │          │ 8. GitHub Release│              │
│  │                  │          │ 9. Slack Notify  │              │
│  │                  │          │                  │              │
│  └──────────────────┘          └──────────────────┘              │
│                                                                    │
└────────────────────────────────────────────────────────────────────┘
```

## Deployment Strategy Comparison

### Staging (Rolling Update)
```
┌─────────────────────────────────────────┐
│  Current Tasks: [A] [A] [A] [A]         │
│                                          │
│  Step 1: Stop [A], Start [B]            │
│  Tasks: [B] [A] [A] [A]                 │
│                                          │
│  Step 2: Stop [A], Start [B]            │
│  Tasks: [B] [B] [A] [A]                 │
│                                          │
│  Step 3: Stop [A], Start [B]            │
│  Tasks: [B] [B] [B] [A]                 │
│                                          │
│  Step 4: Stop [A], Start [B]            │
│  Tasks: [B] [B] [B] [B]                 │
│                                          │
│  ✓ Deployment Complete                  │
└─────────────────────────────────────────┘
```

### Production (Blue-Green)
```
┌─────────────────────────────────────────┐
│  Blue Environment (Current)              │
│  Tasks: [A] [A] [A] [A]                 │
│  ALB → 100% traffic                     │
│                                          │
│  Step 1: Create Green Environment       │
│  Green Tasks: [B] [B] [B] [B]           │
│  ALB → 100% Blue, 0% Green              │
│                                          │
│  Step 2: Health Checks Pass             │
│  ALB → 100% Blue, 0% Green              │
│                                          │
│  Step 3: Shift Traffic                  │
│  ALB → 0% Blue, 100% Green              │
│                                          │
│  Step 4: Monitor (Bake Time)            │
│  ALB → 0% Blue, 100% Green              │
│                                          │
│  Step 5: Terminate Blue                 │
│  Green Tasks: [B] [B] [B] [B]           │
│  ALB → 100% Green                       │
│                                          │
│  ✓ Zero Downtime Deployment             │
└─────────────────────────────────────────┘
```

## Test Coverage Flow

```
┌─────────────────────────────────────────┐
│         Code Changes                     │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│         Run Tests                        │
│  • Unit Tests                            │
│  • Integration Tests                     │
│  • E2E Tests                             │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│      Generate Coverage                   │
│  • JaCoCo (Backend)                      │
│  • Vitest (Frontend)                     │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│      Check Thresholds                    │
│  • Line Coverage ≥ 80%                   │
│  • Branch Coverage ≥ 80%                 │
│  • Function Coverage ≥ 80%               │
└──────────────┬──────────────────────────┘
               │
        ┌──────┴──────┐
        │             │
        ▼ PASS        ▼ FAIL
┌──────────────┐  ┌──────────────┐
│ Upload to    │  │ Fail Build   │
│ Codecov      │  │ Block Deploy │
└──────┬───────┘  └──────────────┘
       │
       ▼
┌──────────────┐
│ Continue to  │
│ Deployment   │
└──────────────┘
```

## Security Scanning Flow

```
┌─────────────────────────────────────────┐
│      Docker Image Built                  │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│      Trivy Security Scan                 │
│  • OS Vulnerabilities                    │
│  • Application Dependencies              │
│  • Configuration Issues                  │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│      Generate SARIF Report               │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│   Upload to GitHub Security              │
│  • View in Security Tab                  │
│  • Track Over Time                       │
│  • Get Alerts                            │
└──────────────┬──────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────┐
│      Continue Deployment                 │
│  (Scan doesn't block deployment)         │
└─────────────────────────────────────────┘
```

## Notification Flow

```
┌─────────────────────────────────────────┐
│      Deployment Event                    │
└──────────────┬──────────────────────────┘
               │
        ┌──────┴──────┐
        │             │
        ▼             ▼
┌──────────────┐  ┌──────────────┐
│ GitHub       │  │ Slack        │
│ Step Summary │  │ Notification │
└──────┬───────┘  └──────┬───────┘
       │                 │
       ▼                 ▼
┌──────────────┐  ┌──────────────┐
│ • Deployment │  │ • Status     │
│   Details    │  │ • Images     │
│ • Images     │  │ • Environment│
│ • Timestamp  │  │ • Deployer   │
│ • Deployer   │  │              │
│ • Rollback   │  │              │
│   Commands   │  │              │
└──────────────┘  └──────────────┘
```

## Monitoring and Observability

```
┌─────────────────────────────────────────────────────────┐
│                   Monitoring Stack                       │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │   GitHub     │  │   Codecov    │  │   GitHub     │ │
│  │   Actions    │  │   Dashboard  │  │   Security   │ │
│  │   Logs       │  │              │  │   Tab        │ │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘ │
│         │                 │                 │          │
│         └────────┬────────┴────────┬────────┘          │
│                  │                 │                   │
│                  ▼                 ▼                   │
│         ┌──────────────┐  ┌──────────────┐           │
│         │   Slack      │  │   AWS        │           │
│         │   Alerts     │  │   CloudWatch │           │
│         └──────────────┘  └──────────────┘           │
│                                                        │
└────────────────────────────────────────────────────────┘
```

## Key Metrics Tracked

| Metric | Target | Tracked By |
|--------|--------|------------|
| Build Time | < 10 min | GitHub Actions |
| Test Success Rate | > 95% | GitHub Actions |
| Code Coverage | ≥ 80% | Codecov |
| Deployment Frequency | Track | GitHub Actions |
| Deployment Success | > 98% | GitHub Actions |
| MTTR | < 30 min | Manual |
| Security Vulnerabilities | 0 Critical | GitHub Security |

---

**Legend:**
- `[A]` = Old version task
- `[B]` = New version task
- `→` = Traffic flow
- `▼` = Process flow
- `✓` = Success state

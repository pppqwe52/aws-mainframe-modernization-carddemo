# CI/CD Pipeline Quick Start Guide

## 🚀 Getting Started in 5 Minutes

### Prerequisites
- GitHub repository access
- AWS account with ECS infrastructure
- GitHub CLI installed (optional, for secret setup)

### Step 1: Configure Secrets (5 minutes)

Run the setup script:
```bash
chmod +x .github/workflows/setup-secrets.sh
./.github/workflows/setup-secrets.sh
```

Or manually add secrets in GitHub:
1. Go to Settings → Secrets and variables → Actions
2. Add these secrets:
   - `AWS_DEPLOY_ROLE_ARN`
   - `AWS_ACCOUNT_ID`
   - `CLOUDFRONT_DISTRIBUTION_ID`
   - `CODECOV_TOKEN` (optional)
   - `SLACK_WEBHOOK_URL` (optional)

### Step 2: Configure Environments (2 minutes)

1. Go to Settings → Environments
2. Create `staging` environment
3. Create `production` environment with required reviewers

### Step 3: Update AppSpec Files (3 minutes)

Edit these files with your AWS resource IDs:
- `.github/workflows/appspec-backend.json`
- `.github/workflows/appspec-frontend.json`

Replace:
- `subnet-xxxxx` with your subnet IDs
- `sg-xxxxx` with your security group IDs

### Step 4: Test the Pipeline (1 minute)

```bash
# Create a test branch
git checkout -b test/ci-cd-pipeline

# Make a small change
echo "# CI/CD Test" >> README.md

# Push to trigger tests
git add .
git commit -m "test: trigger CI/CD pipeline"
git push origin test/ci-cd-pipeline
```

### Step 5: Monitor Results

1. Go to Actions tab in GitHub
2. Watch the "Testing Pipeline" workflow run
3. Check for green checkmarks ✅

## 📋 Daily Workflow

### For Feature Development

```bash
# 1. Create feature branch from develop
git checkout develop
git pull
git checkout -b feature/my-feature

# 2. Make changes and commit
git add .
git commit -m "feat: add new feature"

# 3. Push and create PR
git push origin feature/my-feature
# Create PR to develop branch

# 4. Wait for CI checks to pass
# 5. Get code review
# 6. Merge to develop → auto-deploys to staging
```

### For Production Release

```bash
# 1. Create PR from develop to main
# 2. Get approval
# 3. Merge to main → auto-deploys to production
```

## 🔍 Quick Checks

### Check Test Status
```bash
# View latest workflow runs
gh run list --workflow=test.yml --limit 5

# View specific run
gh run view <run-id>
```

### Check Deployment Status
```bash
# View latest deployments
gh run list --workflow=deploy.yml --limit 5

# View specific deployment
gh run view <run-id>
```

### Check Coverage
Visit: `https://codecov.io/gh/{org}/{repo}`

## 🐛 Quick Troubleshooting

### Tests Failing?
```bash
# Run tests locally
cd 4_transform_code/backend && mvn test
cd 4_transform_code/frontend && npm test
```

### Deployment Failing?
1. Check AWS ECS console for service events
2. Check CloudWatch logs
3. Verify secrets are configured correctly

### Coverage Too Low?
```bash
# Generate coverage report locally
cd 4_transform_code/backend && mvn jacoco:report
cd 4_transform_code/frontend && npm run test:coverage
```

## 📚 More Information

- **Detailed Guide:** [IMPLEMENTATION_GUIDE.md](./IMPLEMENTATION_GUIDE.md)
- **Full Documentation:** [README.md](./README.md)
- **Task Summary:** [TASK_25_COMPLETION_SUMMARY.md](./TASK_25_COMPLETION_SUMMARY.md)

## 🆘 Need Help?

1. Check the [IMPLEMENTATION_GUIDE.md](./IMPLEMENTATION_GUIDE.md) troubleshooting section
2. Review GitHub Actions logs
3. Check AWS CloudWatch logs
4. Contact DevOps team

## ✅ Checklist

Before your first deployment:

- [ ] Secrets configured in GitHub
- [ ] Environments created (staging, production)
- [ ] AppSpec files updated with AWS resource IDs
- [ ] AWS infrastructure deployed (ECS, RDS, Redis, etc.)
- [ ] IAM roles configured with correct permissions
- [ ] Test pipeline runs successfully
- [ ] Staging deployment works
- [ ] Production environment has required reviewers

---

**Quick Links:**
- [Actions Tab](../../actions)
- [Secrets Settings](../../settings/secrets/actions)
- [Environments Settings](../../settings/environments)

# CardDemo Docker Compose Makefile
# Simplifies common Docker operations

.PHONY: help build up down restart logs clean test backup restore

# Default target
.DEFAULT_GOAL := help

# Colors for output
BLUE := \033[0;34m
GREEN := \033[0;32m
YELLOW := \033[0;33m
RED := \033[0;31m
NC := \033[0m # No Color

help: ## Show this help message
	@echo "$(BLUE)CardDemo Docker Compose Commands$(NC)"
	@echo ""
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "  $(GREEN)%-20s$(NC) %s\n", $$1, $$2}'
	@echo ""

# =============================================================================
# Build Commands
# =============================================================================

build: ## Build all Docker images
	@echo "$(BLUE)Building all services...$(NC)"
	docker-compose build

build-backend: ## Build backend service only
	@echo "$(BLUE)Building backend service...$(NC)"
	docker-compose build backend

build-frontend: ## Build frontend service only
	@echo "$(BLUE)Building frontend service...$(NC)"
	docker-compose build frontend

build-no-cache: ## Build all images without cache
	@echo "$(BLUE)Building all services without cache...$(NC)"
	docker-compose build --no-cache

# =============================================================================
# Start/Stop Commands
# =============================================================================

up: ## Start all services
	@echo "$(BLUE)Starting all services...$(NC)"
	docker-compose up -d
	@echo "$(GREEN)Services started successfully!$(NC)"
	@echo "Frontend: http://localhost"
	@echo "Backend: http://localhost:8080/api"
	@echo "API Docs: http://localhost:8080/api/swagger-ui.html"

up-dev: ## Start all services in development mode
	@echo "$(BLUE)Starting services in development mode...$(NC)"
	docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d
	@echo "$(GREEN)Development services started!$(NC)"
	@echo "Frontend Dev: http://localhost:5173"
	@echo "Backend: http://localhost:8080/api"
	@echo "pgAdmin: http://localhost:5050"

down: ## Stop and remove all containers
	@echo "$(BLUE)Stopping all services...$(NC)"
	docker-compose down
	@echo "$(GREEN)Services stopped$(NC)"

down-volumes: ## Stop and remove all containers and volumes (WARNING: Data loss!)
	@echo "$(RED)WARNING: This will delete all data!$(NC)"
	@read -p "Are you sure? [y/N] " -n 1 -r; \
	echo; \
	if [[ $$REPLY =~ ^[Yy]$$ ]]; then \
		docker-compose down -v; \
		echo "$(GREEN)Services and volumes removed$(NC)"; \
	fi

restart: ## Restart all services
	@echo "$(BLUE)Restarting all services...$(NC)"
	docker-compose restart
	@echo "$(GREEN)Services restarted$(NC)"

restart-backend: ## Restart backend service only
	@echo "$(BLUE)Restarting backend service...$(NC)"
	docker-compose restart backend
	@echo "$(GREEN)Backend restarted$(NC)"

restart-frontend: ## Restart frontend service only
	@echo "$(BLUE)Restarting frontend service...$(NC)"
	docker-compose restart frontend
	@echo "$(GREEN)Frontend restarted$(NC)"

# =============================================================================
# Logs Commands
# =============================================================================

logs: ## View logs from all services
	docker-compose logs -f

logs-backend: ## View backend logs
	docker-compose logs -f backend

logs-frontend: ## View frontend logs
	docker-compose logs -f frontend

logs-postgres: ## View PostgreSQL logs
	docker-compose logs -f postgres

logs-redis: ## View Redis logs
	docker-compose logs -f redis

# =============================================================================
# Status Commands
# =============================================================================

ps: ## Show running containers
	docker-compose ps

status: ## Show detailed service status
	@echo "$(BLUE)Service Status:$(NC)"
	@docker-compose ps
	@echo ""
	@echo "$(BLUE)Resource Usage:$(NC)"
	@docker stats --no-stream carddemo-backend carddemo-frontend carddemo-postgres 2>/dev/null || echo "Services not running"

health: ## Check health of all services
	@echo "$(BLUE)Checking service health...$(NC)"
	@echo ""
	@echo "$(YELLOW)PostgreSQL:$(NC)"
	@docker-compose exec -T postgres pg_isready -U carddemo || echo "$(RED)Not healthy$(NC)"
	@echo ""
	@echo "$(YELLOW)Backend:$(NC)"
	@curl -s http://localhost:8080/api/actuator/health | grep -q "UP" && echo "$(GREEN)Healthy$(NC)" || echo "$(RED)Not healthy$(NC)"
	@echo ""
	@echo "$(YELLOW)Frontend:$(NC)"
	@curl -s http://localhost/health | grep -q "healthy" && echo "$(GREEN)Healthy$(NC)" || echo "$(RED)Not healthy$(NC)"

# =============================================================================
# Database Commands
# =============================================================================

db-shell: ## Access PostgreSQL shell
	docker-compose exec postgres psql -U carddemo -d carddemo

db-backup: ## Backup database to backup.sql
	@echo "$(BLUE)Creating database backup...$(NC)"
	docker-compose exec -T postgres pg_dump -U carddemo carddemo > backup_$$(date +%Y%m%d_%H%M%S).sql
	@echo "$(GREEN)Backup created: backup_$$(date +%Y%m%d_%H%M%S).sql$(NC)"

db-restore: ## Restore database from backup.sql
	@echo "$(RED)WARNING: This will overwrite the current database!$(NC)"
	@read -p "Enter backup file name: " backup_file; \
	if [ -f "$$backup_file" ]; then \
		docker-compose exec -T postgres psql -U carddemo carddemo < $$backup_file; \
		echo "$(GREEN)Database restored from $$backup_file$(NC)"; \
	else \
		echo "$(RED)File not found: $$backup_file$(NC)"; \
	fi

db-reset: ## Reset database (drop and recreate)
	@echo "$(RED)WARNING: This will delete all data!$(NC)"
	@read -p "Are you sure? [y/N] " -n 1 -r; \
	echo; \
	if [[ $$REPLY =~ ^[Yy]$$ ]]; then \
		docker-compose exec postgres psql -U carddemo -c "DROP DATABASE IF EXISTS carddemo;"; \
		docker-compose exec postgres psql -U carddemo -c "CREATE DATABASE carddemo;"; \
		docker-compose restart backend; \
		echo "$(GREEN)Database reset complete$(NC)"; \
	fi

# =============================================================================
# Testing Commands
# =============================================================================

test-backend: ## Run backend tests
	@echo "$(BLUE)Running backend tests...$(NC)"
	docker-compose exec backend ./mvnw test

test-frontend: ## Run frontend tests
	@echo "$(BLUE)Running frontend tests...$(NC)"
	docker-compose exec frontend npm test

test-e2e: ## Run E2E tests
	@echo "$(BLUE)Running E2E tests...$(NC)"
	cd frontend && npm run test:e2e

# =============================================================================
# Cleanup Commands
# =============================================================================

clean: ## Remove stopped containers and unused images
	@echo "$(BLUE)Cleaning up Docker resources...$(NC)"
	docker-compose down
	docker system prune -f
	@echo "$(GREEN)Cleanup complete$(NC)"

clean-all: ## Remove all containers, images, and volumes (WARNING: Complete reset!)
	@echo "$(RED)WARNING: This will remove ALL Docker resources for this project!$(NC)"
	@read -p "Are you sure? [y/N] " -n 1 -r; \
	echo; \
	if [[ $$REPLY =~ ^[Yy]$$ ]]; then \
		docker-compose down -v --rmi all; \
		docker system prune -af; \
		echo "$(GREEN)Complete cleanup done$(NC)"; \
	fi

# =============================================================================
# Development Commands
# =============================================================================

shell-backend: ## Access backend container shell
	docker-compose exec backend sh

shell-frontend: ## Access frontend container shell
	docker-compose exec frontend sh

shell-postgres: ## Access PostgreSQL container shell
	docker-compose exec postgres sh

rebuild: ## Rebuild and restart all services
	@echo "$(BLUE)Rebuilding and restarting services...$(NC)"
	docker-compose down
	docker-compose build
	docker-compose up -d
	@echo "$(GREEN)Services rebuilt and restarted$(NC)"

rebuild-backend: ## Rebuild and restart backend only
	@echo "$(BLUE)Rebuilding backend...$(NC)"
	docker-compose build backend
	docker-compose up -d backend
	@echo "$(GREEN)Backend rebuilt and restarted$(NC)"

rebuild-frontend: ## Rebuild and restart frontend only
	@echo "$(BLUE)Rebuilding frontend...$(NC)"
	docker-compose build frontend
	docker-compose up -d frontend
	@echo "$(GREEN)Frontend rebuilt and restarted$(NC)"

# =============================================================================
# Utility Commands
# =============================================================================

env-check: ## Check if .env file exists
	@if [ -f .env ]; then \
		echo "$(GREEN).env file exists$(NC)"; \
	else \
		echo "$(RED).env file not found!$(NC)"; \
		echo "$(YELLOW)Creating .env from .env.example...$(NC)"; \
		cp .env.example .env; \
		echo "$(GREEN).env file created. Please review and update values.$(NC)"; \
	fi

install: env-check build up ## Complete installation (check env, build, start)
	@echo "$(GREEN)Installation complete!$(NC)"
	@echo ""
	@echo "$(BLUE)Access the application:$(NC)"
	@echo "  Frontend: http://localhost"
	@echo "  Backend: http://localhost:8080/api"
	@echo "  API Docs: http://localhost:8080/api/swagger-ui.html"
	@echo ""
	@echo "$(BLUE)Test accounts:$(NC)"
	@echo "  Admin: ADMIN001 / PASSWORD"
	@echo "  User: USER0001 / PASSWORD"

update: ## Pull latest images and restart
	@echo "$(BLUE)Updating services...$(NC)"
	docker-compose pull
	docker-compose up -d
	@echo "$(GREEN)Services updated$(NC)"


# =============================================================================
# Redis Commands
# =============================================================================

redis-shell: ## Access Redis CLI
	docker-compose exec redis redis-cli -a redis123

redis-flush: ## Flush all Redis cache (WARNING: Clears all cache!)
	@echo "$(RED)WARNING: This will clear all cached data!$(NC)"
	@read -p "Are you sure? [y/N] " -n 1 -r; \
	echo; \
	if [[ $$REPLY =~ ^[Yy]$$ ]]; then \
		docker-compose exec redis redis-cli -a redis123 FLUSHALL; \
		echo "$(GREEN)Redis cache cleared$(NC)"; \
	fi

redis-info: ## Show Redis information
	docker-compose exec redis redis-cli -a redis123 INFO

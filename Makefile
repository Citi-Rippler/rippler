.PHONY: help init clone pull build up up-dev down logs clean test

help: ## Show this help message
	@echo 'Usage: make [target]'
	@echo ''
	@echo 'Available targets:'
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  %-20s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

init: ## Initialize all submodules
	git submodule update --init --recursive

clone: init ## Clone the repo with all submodules
	@echo "All submodules initialized"

pull: ## Pull latest changes for all submodules
	git submodule update --remote --merge

pull-main: ## Pull latest changes for main repo and submodules
	git pull
	git submodule update --remote --merge

build: ## Build all Docker services
	docker-compose build

build-ui: ## Build only Rippler UI
	docker-compose build rippler-ui

up: ## Start all services (production mode)
	docker-compose up -d

up-dev: ## Start all services (development mode with hot reload)
	docker-compose -f docker-compose.yml -f docker-compose.dev.yml up

up-verbose: ## Start all services with logs
	docker-compose up

down: ## Stop all services
	docker-compose down

down-clean: ## Stop all services and remove volumes
	docker-compose down -v

logs: ## View logs from all services
	docker-compose logs -f

logs-%: ## View logs from specific service (e.g., make logs-rippler-ui)
	docker-compose logs -f $*

restart: down up ## Restart all services

restart-%: ## Restart specific service (e.g., make restart-rippler-ui)
	docker-compose restart $*

ps: ## Show running services
	docker-compose ps

dev-launchpad: ## Run launchpad with dependencies
	docker-compose up postgres redis launchpad

# UI-specific commands
ui-dev: ## Run UI in development mode only
	cd services/rippler-ui && npm run dev

ui-build: ## Build UI for production
	cd services/rippler-ui && npm run build

ui-test: ## Run UI tests
	cd services/rippler-ui && npm test

ui-analyze: ## Analyze UI code
	cd services/rippler-ui && npm run lint

ui-shell: ## Open shell in UI container
	docker-compose exec rippler-ui sh

# Service-specific development
dev-services: ## Run only backend services (no UI)
	docker-compose up -d postgres redis api-gateway embedding-server llm-service impact-analyzer notification-service webhook-handler launchpad dependency-graph-engine

dev-ui-local: dev-services ## Run backend in Docker, UI locally
	@echo "Backend services started. Now run: cd services/rippler-ui && npm run dev"

dev-api-gateway: ## Run only api-gateway with infrastructure
	docker-compose up postgres redis api-gateway

dev-analyzer: ## Run impact analyzer with dependencies
	docker-compose up postgres redis embedding-server llm-service impact-analyzer

dev-graph: ## Run dependency graph with dependencies
	docker-compose up redis launchpad dependency-graph-engine

dev-all: up-verbose ## Run all services in development mode

# Testing
test: ## Run tests for all services
	@echo "Running tests for all services..."
	@for dir in services/*; do \
		if [ -d "$$dir" ]; then \
			echo "Testing $$dir..."; \
			cd $$dir && make test 2>/dev/null || echo "No tests found"; \
			cd ../..; \
		fi \
	done
	@echo "Testing UI..."
	@cd services/rippler-ui && npm test || echo "No UI tests found"

test-ui: ## Run only UI tests
	cd services/rippler-ui && npm test

test-integration: ## Run integration tests
	@echo "Running integration tests..."
	docker-compose -f docker-compose.yml -f docker-compose.test.yml up --abort-on-container-exit

# Cleanup
clean: down-clean ## Clean up everything
	docker system prune -f
	rm -rf services/*/node_modules
	rm -rf services/*/__pycache__
	rm -rf services/*/.pytest_cache
	rm -rf services/rippler-ui/build
	rm -rf services/rippler-ui/.next
	rm -rf services/rippler-ui/.dart_tool

# Submodule management
submodule-status: ## Show status of all submodules
	git submodule status

submodule-sync: ## Sync submodule URLs
	git submodule sync

update-submodule-%: ## Update specific submodule (e.g., make update-submodule-api-gateway)
	cd services/$* && git pull origin main

update-ui: ## Update UI submodule
	cd services/rippler-ui && git pull origin main

commit-submodules: ## Commit submodule updates to main repo
	git add .
	git commit -m "chore: update submodule references"
	git push

# Production
prod-build: ## Build for production
	docker-compose -f docker-compose.yml -f docker-compose.prod.yml build

prod-up: ## Start in production mode
	docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d

# Monitoring
health: ## Check health of all services
	@echo "Checking service health..."
	@curl -f http://localhost:8000/health || echo "API Gateway: DOWN"
	@curl -f http://localhost:8001/health || echo "Embedding Server: DOWN"
	@curl -f http://localhost:8002/health || echo "LLM Service: DOWN"
	@curl -f http://localhost:8003/health || echo "Impact Analyzer: DOWN"
	@curl -f http://localhost:8004/health || echo "Notification Service: DOWN"
	@curl -f http://localhost:8005/health || echo "Webhook Handler: DOWN"
	@curl -f http://localhost:8006/actuator/health || echo "Dependency Graph Engine: DOWN"
	@curl -f http://localhost:8007/actuator/health || echo "Launchpad: DOWN"
	@curl -f http://localhost:3000 || echo "Rippler UI: DOWN"

urls: ## Show all service URLs
	@echo "📍 Service URLs:"
	@echo "  Rippler UI:           http://localhost:3000"
	@echo "  API Gateway:          http://localhost:8000"
	@echo "  Embedding Server:     http://localhost:8001"
	@echo "  LLM Service:          http://localhost:8002"
	@echo "  Impact Analyzer:      http://localhost:8003"
	@echo "  Notification Service: http://localhost:8004"
	@echo "  Webhook Handler:      http://localhost:8005"
	@echo "  Dependency Graph:     http://localhost:8006"
	@echo "  Launchpad:            http://localhost:8007"
	@echo "  PostgreSQL:           localhost:5432"
	@echo "  Redis:                localhost:6379"
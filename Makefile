.PHONY: help init clone pull build up up-dev down logs clean test \
	build-discovery-server build-api-gateway build-launchpad build-dependency-graph \
	build-auth-service build-audit-service build-llm-service build-rippler-ui \
	build-all-services discovery-server api-gateway launchpad dependency-graph \
	auth-service audit-service llm-service rippler-ui

# Source file tracking for incremental builds
DISCOVERY_SERVER_SOURCES = $(shell find services/discovery-server/src -type f 2>/dev/null) services/discovery-server/pom.xml
API_GATEWAY_SOURCES = $(shell find services/api-gateway/src -type f 2>/dev/null) services/api-gateway/pom.xml
LAUNCHPAD_SOURCES = $(shell find services/launchpad/src -type f 2>/dev/null) services/launchpad/pom.xml
DEPENDENCY_GRAPH_SOURCES = $(shell find services/dependency-graph-engine/src -type f 2>/dev/null) services/dependency-graph-engine/pom.xml
AUTH_SERVICE_SOURCES = $(shell find services/auth-service/src -type f 2>/dev/null) services/auth-service/pom.xml
AUDIT_SERVICE_SOURCES = $(shell find services/audit-service/src -type f 2>/dev/null) services/audit-service/pom.xml
LLM_SERVICE_SOURCES = $(shell find services/llm-service/app services/llm-service/tests -type f 2>/dev/null) services/llm-service/requirements.txt
RIPPLER_UI_SOURCES = $(shell find services/rippler-ui/src services/rippler-ui/public -type f 2>/dev/null) services/rippler-ui/package.json

# Hash file locations
DISCOVERY_SERVER_HASH = $(CURDIR)/services/discovery-server/.build-hash
API_GATEWAY_HASH = $(CURDIR)/services/api-gateway/.build-hash
LAUNCHPAD_HASH = $(CURDIR)/services/launchpad/.build-hash
DEPENDENCY_GRAPH_HASH = $(CURDIR)/services/dependency-graph-engine/.build-hash
AUTH_SERVICE_HASH = $(CURDIR)/services/auth-service/.build-hash
AUDIT_SERVICE_HASH = $(CURDIR)/services/audit-service/.build-hash
LLM_SERVICE_HASH = $(CURDIR)/services/llm-service/.build-hash
RIPPLER_UI_HASH = $(CURDIR)/services/rippler-ui/.build-hash

help: ## Show this help message
	@echo 'Usage: make [target]'
	@echo ''
	@echo 'Available targets:'
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  %-20s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

# ==============================================================================
# Build Targets with SHA-based Caching
# ==============================================================================

build-discovery-server: $(DISCOVERY_SERVER_HASH) ## Build Discovery Server (Eureka)

$(DISCOVERY_SERVER_HASH): $(DISCOVERY_SERVER_SOURCES)
	@echo "🔍 Checking discovery-server changes..."
	@mkdir -p services/discovery-server
	@mkdir -p $(dir $(DISCOVERY_SERVER_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(DISCOVERY_SERVER_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(DISCOVERY_SERVER_HASH) ] || ! cmp -s $$TMP_HASH $(DISCOVERY_SERVER_HASH); then \
		echo "🔧 Building discovery-server..."; \
		cd services/discovery-server && (test -f mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests) || mvn clean package -DskipTests; \
		mv $$TMP_HASH $(DISCOVERY_SERVER_HASH); \
	else \
		echo "✅ discovery-server is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-api-gateway: $(API_GATEWAY_HASH) ## Build API Gateway

$(API_GATEWAY_HASH): $(API_GATEWAY_SOURCES)
	@echo "🔍 Checking api-gateway changes..."
	@mkdir -p services/api-gateway
	@mkdir -p $(dir $(API_GATEWAY_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(API_GATEWAY_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(API_GATEWAY_HASH) ] || ! cmp -s $$TMP_HASH $(API_GATEWAY_HASH); then \
		echo "🔧 Building api-gateway..."; \
		cd services/api-gateway && (test -f mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests) || mvn clean package -DskipTests; \
		mv $$TMP_HASH $(API_GATEWAY_HASH); \
	else \
		echo "✅ api-gateway is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-launchpad: $(LAUNCHPAD_HASH) ## Build Launchpad Service

$(LAUNCHPAD_HASH): $(LAUNCHPAD_SOURCES)
	@echo "🔍 Checking launchpad changes..."
	@mkdir -p services/launchpad
	@mkdir -p $(dir $(LAUNCHPAD_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(LAUNCHPAD_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(LAUNCHPAD_HASH) ] || ! cmp -s $$TMP_HASH $(LAUNCHPAD_HASH); then \
		echo "🔧 Building launchpad..."; \
		cd services/launchpad && (test -f mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests) || mvn clean package -DskipTests; \
		mv $$TMP_HASH $(LAUNCHPAD_HASH); \
	else \
		echo "✅ launchpad is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-dependency-graph: $(DEPENDENCY_GRAPH_HASH) ## Build Dependency Graph Engine

$(DEPENDENCY_GRAPH_HASH): $(DEPENDENCY_GRAPH_SOURCES)
	@echo "🔍 Checking dependency-graph-engine changes..."
	@mkdir -p services/dependency-graph-engine
	@mkdir -p $(dir $(DEPENDENCY_GRAPH_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(DEPENDENCY_GRAPH_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(DEPENDENCY_GRAPH_HASH) ] || ! cmp -s $$TMP_HASH $(DEPENDENCY_GRAPH_HASH); then \
		echo "🔧 Building dependency-graph-engine..."; \
		cd services/dependency-graph-engine && (test -f mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests) || mvn clean package -DskipTests; \
		mv $$TMP_HASH $(DEPENDENCY_GRAPH_HASH); \
	else \
		echo "✅ dependency-graph-engine is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-auth-service: $(AUTH_SERVICE_HASH) ## Build Auth Service

$(AUTH_SERVICE_HASH): $(AUTH_SERVICE_SOURCES)
	@echo "🔍 Checking auth-service changes..."
	@mkdir -p services/auth-service
	@mkdir -p $(dir $(AUTH_SERVICE_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(AUTH_SERVICE_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(AUTH_SERVICE_HASH) ] || ! cmp -s $$TMP_HASH $(AUTH_SERVICE_HASH); then \
		echo "🔧 Building auth-service..."; \
		cd services/auth-service && (test -f mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests) || mvn clean package -DskipTests; \
		mv $$TMP_HASH $(AUTH_SERVICE_HASH); \
	else \
		echo "✅ auth-service is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-audit-service: $(AUDIT_SERVICE_HASH) ## Build Audit Service

$(AUDIT_SERVICE_HASH): $(AUDIT_SERVICE_SOURCES)
	@echo "🔍 Checking audit-service changes..."
	@mkdir -p services/audit-service
	@mkdir -p $(dir $(AUDIT_SERVICE_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(AUDIT_SERVICE_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(AUDIT_SERVICE_HASH) ] || ! cmp -s $$TMP_HASH $(AUDIT_SERVICE_HASH); then \
		echo "🔧 Building audit-service..."; \
		cd services/audit-service && (test -f mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests) || mvn clean package -DskipTests; \
		mv $$TMP_HASH $(AUDIT_SERVICE_HASH); \
	else \
		echo "✅ audit-service is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-llm-service: $(LLM_SERVICE_HASH) ## Build LLM Service (Python)

$(LLM_SERVICE_HASH): $(LLM_SERVICE_SOURCES)
	@echo "🔍 Checking llm-service changes..."
	@mkdir -p services/llm-service
	@mkdir -p $(dir $(LLM_SERVICE_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(LLM_SERVICE_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(LLM_SERVICE_HASH) ] || ! cmp -s $$TMP_HASH $(LLM_SERVICE_HASH); then \
		echo "🐍 Building llm-service (Python dependencies will be installed in Docker)..."; \
		echo "Note: Python service build happens in Docker. Marking as built."; \
		mv $$TMP_HASH $(LLM_SERVICE_HASH); \
	else \
		echo "✅ llm-service is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-rippler-ui: $(RIPPLER_UI_HASH) ## Build Rippler UI (Next.js)

$(RIPPLER_UI_HASH): $(RIPPLER_UI_SOURCES)
	@echo "🔍 Checking rippler-ui changes..."
	@mkdir -p services/rippler-ui
	@mkdir -p $(dir $(RIPPLER_UI_HASH))
	@TMP_HASH=$$(mktemp); \
	sha256sum $(RIPPLER_UI_SOURCES) 2>/dev/null > $$TMP_HASH || echo "no-sources" > $$TMP_HASH; \
	if [ ! -f $(RIPPLER_UI_HASH) ] || ! cmp -s $$TMP_HASH $(RIPPLER_UI_HASH); then \
		echo "📦 Building rippler-ui (build happens in Docker)..."; \
		echo "Note: Next.js build happens in Docker. Marking as built."; \
		mv $$TMP_HASH $(RIPPLER_UI_HASH); \
	else \
		echo "✅ rippler-ui is up-to-date. Skipping build."; \
		rm $$TMP_HASH; \
	fi

build-all-services: build-discovery-server build-api-gateway build-launchpad build-dependency-graph build-auth-service build-audit-service build-llm-service build-rippler-ui ## Build all services with incremental caching

build: build-all-services ## Build all services (alias for build-all-services)

# ==============================================================================
# Docker Compose Commands
# ==============================================================================

init: ## Initialize all submodules
	git submodule update --init --recursive

clone: init ## Clone the repo with all submodules
	@echo "All submodules initialized"

pull: ## Pull latest changes for all submodules
	git submodule update --remote --merge

pull-main: ## Pull latest changes for main repo and submodules
	git pull
	git submodule update --remote --merge

up: build-all-services ## Start all services (production mode with incremental builds)
	docker-compose up -d --build

up-clean: ## Start all services with clean build (no cache)
	docker-compose up -d --build --force-recreate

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

# ==============================================================================
# Individual Service Commands
# ==============================================================================

discovery-server: build-discovery-server ## Start Discovery Server only
	docker-compose up -d discovery-server

api-gateway: build-api-gateway ## Start API Gateway only
	docker-compose up -d api-gateway

launchpad: build-launchpad ## Start Launchpad only
	docker-compose up -d launchpad

dependency-graph: build-dependency-graph ## Start Dependency Graph Engine only
	docker-compose up -d dependency-graph-engine

auth-service: build-auth-service ## Start Auth Service only
	docker-compose up -d auth-service

audit-service: build-audit-service ## Start Audit Service only
	docker-compose up -d audit-service

llm-service: build-llm-service ## Start LLM Service only
	docker-compose up -d llm-service

rippler-ui: build-rippler-ui ## Start Rippler UI only
	docker-compose up -d rippler-ui

# ==============================================================================
# UI-specific commands
# ==============================================================================
ui-dev: ## Run UI in development mode only
	cd rippler-ui && flutter run -d web-server --web-port 3000

ui-build: ## Build UI for production
	cd rippler-ui && flutter build web --release

ui-test: ## Run UI tests
	cd rippler-ui && flutter test

ui-analyze: ## Analyze UI code
	cd rippler-ui && flutter analyze

ui-shell: ## Open shell in UI container
	docker-compose exec rippler-ui sh

# ==============================================================================
# Service-specific development
# ==============================================================================

db: ## Start only database services
	docker-compose up -d postgres redis

dev-services: ## Run only backend services (no UI)
	docker-compose up -d postgres redis discovery-server api-gateway llm-service dependency-graph-engine launchpad auth-service audit-service

dev-ui-local: dev-services ## Run backend in Docker, UI locally
	@echo "Backend services started. Now run: cd services/rippler-ui && npm run dev"

dev-api-gateway: db ## Run only api-gateway with infrastructure
	docker-compose up discovery-server api-gateway

dev-launchpad: db ## Run launchpad with dependencies
	docker-compose up postgres redis discovery-server launchpad

dev-graph: db ## Run dependency graph with dependencies
	docker-compose up redis discovery-server dependency-graph-engine

dev-all: up-verbose ## Run all services in development mode

# ==============================================================================
# Testing
# ==============================================================================

test-discovery-server: ## Test Discovery Server
	cd services/discovery-server && (test -f mvnw && ./mvnw test) || mvn test

test-api-gateway: ## Test API Gateway
	cd services/api-gateway && (test -f mvnw && ./mvnw test) || mvn test

test-launchpad: ## Test Launchpad
	cd services/launchpad && (test -f mvnw && ./mvnw test) || mvn test

test-dependency-graph: ## Test Dependency Graph Engine
	cd services/dependency-graph-engine && (test -f mvnw && ./mvnw test) || mvn test

test-auth-service: ## Test Auth Service
	cd services/auth-service && (test -f mvnw && ./mvnw test) || mvn test

test-audit-service: ## Test Audit Service
	cd services/audit-service && (test -f mvnw && ./mvnw test) || mvn test

test-llm-service: ## Test LLM Service
	cd services/llm-service && python -m pytest

test: ## Run tests for all services
	@echo "🧪 Running tests for all services..."
	@$(MAKE) test-discovery-server || true
	@$(MAKE) test-api-gateway || true
	@$(MAKE) test-launchpad || true
	@$(MAKE) test-dependency-graph || true
	@$(MAKE) test-auth-service || true
	@$(MAKE) test-audit-service || true
	@$(MAKE) test-llm-service || true
	@$(MAKE) test-ui || true

test-ui: ## Run only UI tests
	cd services/rippler-ui && npm test

test-integration: ## Run integration tests
	@echo "Running integration tests..."
	docker-compose -f docker-compose.yml -f docker-compose.test.yml up --abort-on-container-exit

# ==============================================================================
# Cleanup
# ==============================================================================

clean: down-clean ## Clean up everything
	@echo "🧹 Cleaning build artifacts and caches..."
	docker system prune -f
	rm -rf services/discovery-server/target
	rm -rf services/api-gateway/target
	rm -rf services/launchpad/target
	rm -rf services/dependency-graph-engine/target
	rm -rf services/auth-service/target
	rm -rf services/audit-service/target
	rm -rf services/llm-service/__pycache__
	rm -rf services/llm-service/.pytest_cache
	rm -rf services/rippler-ui/.next
	rm -rf services/rippler-ui/node_modules
	rm -f $(DISCOVERY_SERVER_HASH)
	rm -f $(API_GATEWAY_HASH)
	rm -f $(LAUNCHPAD_HASH)
	rm -f $(DEPENDENCY_GRAPH_HASH)
	rm -f $(AUTH_SERVICE_HASH)
	rm -f $(AUDIT_SERVICE_HASH)
	rm -f $(LLM_SERVICE_HASH)
	rm -f $(RIPPLER_UI_HASH)
	@echo "✅ Cleanup complete!"

clean-builds: ## Remove only build artifacts (keep hash files)
	@echo "🧹 Cleaning build artifacts..."
	rm -rf services/discovery-server/target
	rm -rf services/api-gateway/target
	rm -rf services/launchpad/target
	rm -rf services/dependency-graph-engine/target
	rm -rf services/auth-service/target
	rm -rf services/audit-service/target
	rm -rf services/llm-service/__pycache__
	rm -rf services/llm-service/.pytest_cache
	rm -rf services/rippler-ui/.next
	@echo "✅ Build artifacts cleaned!"

clean-cache: ## Remove only hash cache files (forces rebuild)
	@echo "🧹 Cleaning build cache..."
	rm -f $(DISCOVERY_SERVER_HASH)
	rm -f $(API_GATEWAY_HASH)
	rm -f $(LAUNCHPAD_HASH)
	rm -f $(DEPENDENCY_GRAPH_HASH)
	rm -f $(AUTH_SERVICE_HASH)
	rm -f $(AUDIT_SERVICE_HASH)
	rm -f $(LLM_SERVICE_HASH)
	rm -f $(RIPPLER_UI_HASH)
	@echo "✅ Build cache cleaned! Next build will be from scratch."

# ==============================================================================
# Submodule management
# ==============================================================================
submodule-status: ## Show status of all submodules
	git submodule status

submodule-sync: ## Sync submodule URLs
	git submodule sync

update-submodule-%: ## Update specific submodule (e.g., make update-submodule-api-gateway)
	cd services/$* && git pull origin main

update-ui: ## Update UI submodule
	cd rippler-ui && git pull origin main

commit-submodules: ## Commit submodule updates to main repo
	git add .
	git commit -m "chore: update submodule references"
	git push

# ==============================================================================
# Production
# ==============================================================================

prod-build: build-all-services ## Build for production with incremental builds
	docker-compose -f docker-compose.yml build

prod-up: ## Start in production mode
	docker-compose -f docker-compose.yml up -d

# ==============================================================================
# Monitoring & Health Checks
# ==============================================================================

health: ## Check health of all services
	@echo "🏥 Checking service health..."
	@echo "Discovery Server:      $$(curl -sf http://localhost:18761/actuator/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "API Gateway:           $$(curl -sf http://localhost:18005/actuator/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Launchpad:             $$(curl -sf http://localhost:18007/actuator/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Dependency Graph:      $$(curl -sf http://localhost:18006/actuator/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Auth Service:          $$(curl -sf http://localhost:18001/actuator/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Audit Service:         $$(curl -sf http://localhost:18003/actuator/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "LLM Service:           $$(curl -sf http://localhost:18002/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Rippler UI:            $$(curl -sf http://localhost:18000 > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Keycloak:              $$(curl -sf http://localhost:18004/health > /dev/null && echo '✅ UP' || echo '❌ DOWN')"
	@echo "Documentation:         $$(curl -sf http://localhost:18009 > /dev/null && echo '✅ UP' || echo '❌ DOWN')"

urls: ## Show all service URLs
	@echo "📍 Service URLs:"
	@echo ""
	@echo "  🔍 Discovery Server:    http://localhost:18761"
	@echo "  🚪 API Gateway:         http://localhost:18005"
	@echo "  🚀 Launchpad:           http://localhost:18007"
	@echo "  📊 Dependency Graph:    http://localhost:18006"
	@echo "  🔐 Auth Service:        http://localhost:18001"
	@echo "  📝 Audit Service:       http://localhost:18003"
	@echo "  🤖 LLM Service:         http://localhost:18002"
	@echo "  🎨 Rippler UI:          http://localhost:18000"
	@echo "  🔑 Keycloak:            http://localhost:18004"
	@echo "  📚 Documentation:       http://localhost:18009"
	@echo ""
	@echo "  🐘 PostgreSQL:          localhost:5432"
	@echo "  📦 Redis:               localhost:6379"
	@echo "  🔧 PgAdmin:             http://localhost:18010"

eureka: ## Open Eureka Dashboard
	@echo "Opening Eureka Dashboard..."
	@command -v xdg-open > /dev/null && xdg-open http://localhost:18761 || open http://localhost:18761 || echo "Please visit: http://localhost:18761"

keycloak: ## Open Keycloak Admin Console
	@echo "Opening Keycloak Admin Console..."
	@command -v xdg-open > /dev/null && xdg-open http://localhost:18004 || open http://localhost:18004 || echo "Please visit: http://localhost:18004"

# ==============================================================================
# Documentation
# ==============================================================================
docs-start: ## Start documentation site (port 18009)
	cd website && npm start

docs-build: ## Build documentation site
	cd website && npm run build

docs-serve: ## Serve built documentation site
	cd website && npm run serve

docs-clear: ## Clear documentation cache
	cd website && npm run clear

# ==============================================================================
# Utility Commands
# ==============================================================================

status: ## Show build status of all services
	@echo "📦 Build Status:"
	@echo ""
	@test -f $(DISCOVERY_SERVER_HASH) && echo "  ✅ discovery-server" || echo "  ❌ discovery-server (not built)"
	@test -f $(API_GATEWAY_HASH) && echo "  ✅ api-gateway" || echo "  ❌ api-gateway (not built)"
	@test -f $(LAUNCHPAD_HASH) && echo "  ✅ launchpad" || echo "  ❌ launchpad (not built)"
	@test -f $(DEPENDENCY_GRAPH_HASH) && echo "  ✅ dependency-graph-engine" || echo "  ❌ dependency-graph-engine (not built)"
	@test -f $(AUTH_SERVICE_HASH) && echo "  ✅ auth-service" || echo "  ❌ auth-service (not built)"
	@test -f $(AUDIT_SERVICE_HASH) && echo "  ✅ audit-service" || echo "  ❌ audit-service (not built)"
	@test -f $(LLM_SERVICE_HASH) && echo "  ✅ llm-service" || echo "  ❌ llm-service (not built)"
	@test -f $(RIPPLER_UI_HASH) && echo "  ✅ rippler-ui" || echo "  ❌ rippler-ui (not built)"

fmt: ## Format code for all Java services
	@echo "🎨 Formatting code..."
	@cd services/discovery-server && (test -f mvnw && ./mvnw fmt:format) || mvn fmt:format || true
	@cd services/api-gateway && (test -f mvnw && ./mvnw fmt:format) || mvn fmt:format || true
	@cd services/launchpad && (test -f mvnw && ./mvnw fmt:format) || mvn fmt:format || true
	@cd services/dependency-graph-engine && (test -f mvnw && ./mvnw fmt:format) || mvn fmt:format || true
	@cd services/auth-service && (test -f mvnw && ./mvnw fmt:format) || mvn fmt:format || true
	@cd services/audit-service && (test -f mvnw && ./mvnw fmt:format) || mvn fmt:format || true
	@echo "✅ Code formatting complete!"

rebuild: clean-cache build-all-services ## Force rebuild all services from scratch

rebuild-%: ## Force rebuild specific service (e.g., make rebuild-launchpad)
	@echo "🔄 Force rebuilding $*..."
	@rm -f $(CURDIR)/services/$*/.build-hash
	@$(MAKE) build-$*

watch-%: ## Watch logs for specific service (e.g., make watch-launchpad)
	docker-compose logs -f $*

shell-%: ## Open shell in specific service container (e.g., make shell-launchpad)
	docker-compose exec $* /bin/bash || docker-compose exec $* /bin/sh

# ==============================================================================
# Quick Start Commands
# ==============================================================================

quick-start: ## Quick start guide
	@echo "🚀 Rippler Quick Start"
	@echo ""
	@echo "1️⃣  Initialize:    make init"
	@echo "2️⃣  Build:         make build"
	@echo "3️⃣  Start:         make up"
	@echo "4️⃣  Check Health:  make health"
	@echo "5️⃣  View URLs:     make urls"
	@echo ""
	@echo "💡 Tip: Run 'make help' to see all available commands"

first-run: init build up ## Complete first-time setup and start
	@echo "✅ Rippler is starting up!"
	@echo "⏳ Waiting 30 seconds for services to initialize..."
	@sleep 30
	@$(MAKE) health
	@echo ""
	@$(MAKE) urls
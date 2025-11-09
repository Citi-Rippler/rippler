.PHONY: help install install-dev test test-cov lint format clean run docker-build docker-run

help: ## Show this help message
	@echo 'Usage: make [target]'
	@echo ''
	@echo 'Available targets:'
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  %-20s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

install: ## Install production dependencies
	pip install -r requirements.txt

install-dev: ## Install development dependencies
	pip install -r requirements.txt
	pip install -r requirements-dev.txt

test: ## Run tests
	pytest tests/ -v

test-cov: ## Run tests with coverage
	pytest tests/ -v --cov=app --cov-report=html --cov-report=term

lint: ## Lint code
	flake8 app/ tests/ --max-line-length=100 --ignore=E501,W503

format: ## Format code
	black app/ tests/

clean: ## Clean up cache and build files
	find . -type d -name "__pycache__" -exec rm -rf {} +
	find . -type d -name ".pytest_cache" -exec rm -rf {} +
	find . -type d -name "htmlcov" -exec rm -rf {} +
	find . -type f -name "*.pyc" -delete
	find . -type f -name ".coverage" -delete

run: ## Run the service locally
	uvicorn app.main:app --host 0.0.0.0 --port 8002 --reload

docker-build: ## Build Docker image
	docker build -t llm-service:latest .

docker-run: ## Run Docker container
	docker run -p 8002:8002 \
		-e OPENAI_API_KEY=${OPENAI_API_KEY} \
		-e ANTHROPIC_API_KEY=${ANTHROPIC_API_KEY} \
		-e LLM_PROVIDER=${LLM_PROVIDER:-local} \
		-e REDIS_URL=${REDIS_URL:-redis://localhost:6379} \
		llm-service:latest

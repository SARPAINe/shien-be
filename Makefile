.PHONY: help clean build dev start

# Load environment variables from .env file
-include .env
export

# Variables
GRADLE=./gradlew

# Colors for output
GREEN=\033[0;32m
YELLOW=\033[1;33m
NC=\033[0m # No Color

# Default target
help: ## Show this help message
	@echo "$(GREEN)Available commands:$(NC)"
	@echo "  $(YELLOW)make clean$(NC)  - Clean build artifacts"
	@echo "  $(YELLOW)make build$(NC)  - Build the application"
	@echo "  $(YELLOW)make dev$(NC)    - Run in development mode (with hot reload)"
	@echo "  $(YELLOW)make start$(NC)  - Clean build and run in dev mode"

clean: ## Clean build artifacts
	@echo "$(GREEN)Cleaning build artifacts...$(NC)"
	$(GRADLE) clean

build: ## Build the application
	@echo "$(GREEN)Building application...$(NC)"
	$(GRADLE) build -x test

dev: ## Run application in development mode
	@echo "$(GREEN)Starting development server...$(NC)"
	$(GRADLE) quarkusDev

start: clean build dev ## Clean, build and run the application


#!/bin/bash

# Script to set up Git hooks for the project
# Run this script after cloning the repository

set -e

echo "🔧 Setting up Git hooks..."

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Get the Git hooks directory
GIT_HOOKS_DIR=".git/hooks"
PROJECT_HOOKS_DIR=".githooks"

# Check if .git directory exists
if [ ! -d ".git" ]; then
    echo -e "${YELLOW}⚠️  Not a Git repository. Please run this script from the project root.${NC}"
    exit 1
fi

# Create hooks directory if it doesn't exist
mkdir -p "$GIT_HOOKS_DIR"

# Copy pre-commit hook
if [ -f "$PROJECT_HOOKS_DIR/pre-commit" ]; then
    cp "$PROJECT_HOOKS_DIR/pre-commit" "$GIT_HOOKS_DIR/pre-commit"
    chmod +x "$GIT_HOOKS_DIR/pre-commit"
    echo -e "${GREEN}✅ Pre-commit hook installed${NC}"
else
    echo -e "${YELLOW}⚠️  Pre-commit hook not found in $PROJECT_HOOKS_DIR${NC}"
fi

# Configure Git to use the hooks directory
git config core.hooksPath .githooks 2>/dev/null || true

echo ""
echo -e "${GREEN}✅ Git hooks setup completed!${NC}"
echo ""
echo "The following hooks are now active:"
echo "  - pre-commit: Checks code coverage before allowing commits"
echo ""
echo "To bypass hooks (not recommended), use: git commit --no-verify"

# Made with Bob
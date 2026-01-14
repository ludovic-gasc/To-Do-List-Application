#!/bin/bash

# Quick reference script for running tests
# Usage: ./run-tests.sh [option]

set -e

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_header() {
    echo -e "${BLUE}================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}================================${NC}"
    echo ""
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ️  $1${NC}"
}

show_help() {
    echo "Test Runner Script"
    echo ""
    echo "Usage: ./run-tests.sh [option]"
    echo ""
    echo "Options:"
    echo "  all              Run all tests (unit + integration) with coverage"
    echo "  unit             Run only unit tests"
    echo "  integration      Run only integration tests"
    echo "  coverage         Generate and open coverage report"
    echo "  watch            Run tests in continuous mode"
    echo "  clean            Clean and run all tests"
    echo "  quick            Run tests without coverage (faster)"
    echo "  help             Show this help message"
    echo ""
    echo "Examples:"
    echo "  ./run-tests.sh all"
    echo "  ./run-tests.sh unit"
    echo "  ./run-tests.sh coverage"
}

run_all_tests() {
    print_header "Running All Tests with Coverage"
    mvn clean verify
    print_success "All tests completed!"
    print_info "Coverage report: target/site/jacoco-merged/index.html"
}

run_unit_tests() {
    print_header "Running Unit Tests"
    mvn clean test
    print_success "Unit tests completed!"
}

run_integration_tests() {
    print_header "Running Integration Tests"
    mvn clean verify -DskipUTs=true
    print_success "Integration tests completed!"
}

generate_coverage() {
    print_header "Generating Coverage Report"
    mvn clean verify jacoco:report jacoco:report-integration
    
    # Open coverage report in browser
    if command -v xdg-open &> /dev/null; then
        xdg-open target/site/jacoco-merged/index.html
    elif command -v open &> /dev/null; then
        open target/site/jacoco-merged/index.html
    elif command -v start &> /dev/null; then
        start target/site/jacoco-merged/index.html
    else
        print_info "Coverage report generated at: target/site/jacoco-merged/index.html"
    fi
    
    print_success "Coverage report generated!"
}

run_watch_mode() {
    print_header "Starting Continuous Testing Mode"
    print_info "Tests will run automatically when code changes"
    print_info "Press 'r' to run tests manually"
    print_info "Press 'Ctrl+C' to exit"
    mvn quarkus:dev
}

run_clean_tests() {
    print_header "Clean Build and Test"
    mvn clean install
    print_success "Clean build completed!"
}

run_quick_tests() {
    print_header "Running Quick Tests (No Coverage)"
    mvn test -DskipITs=true -Djacoco.skip=true
    print_success "Quick tests completed!"
}

# Main script logic
case "${1:-all}" in
    all)
        run_all_tests
        ;;
    unit)
        run_unit_tests
        ;;
    integration)
        run_integration_tests
        ;;
    coverage)
        generate_coverage
        ;;
    watch)
        run_watch_mode
        ;;
    clean)
        run_clean_tests
        ;;
    quick)
        run_quick_tests
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        echo "Unknown option: $1"
        echo ""
        show_help
        exit 1
        ;;
esac

# Made with Bob
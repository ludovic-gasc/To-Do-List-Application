#!/bin/bash

###############################################################################
# OpenShift Deployment Script for To-Do List Application
# This script deploys the complete application stack to OpenShift
###############################################################################

set -e  # Exit on error

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
OC_SERVER="https://api.p1322.cecc.ihost.com:6443"
OC_TOKEN="sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k"
PROJECT_NAME="todo-app"
GIT_REPO_URL="https://github.com/YOUR_USERNAME/To-Do-List-Application.git"
GIT_BRANCH="main"

# Functions
print_header() {
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

check_oc_cli() {
    if ! command -v oc &> /dev/null; then
        print_error "oc CLI not found. Please install OpenShift CLI."
        exit 1
    fi
    print_success "OpenShift CLI found"
}

login_to_openshift() {
    print_header "Logging into OpenShift"
    
    if oc login --token="${OC_TOKEN}" --server="${OC_SERVER}" --insecure-skip-tls-verify=true; then
        print_success "Successfully logged into OpenShift"
    else
        print_error "Failed to login to OpenShift"
        exit 1
    fi
}

create_project() {
    print_header "Creating OpenShift Project"
    
    if oc get project ${PROJECT_NAME} &> /dev/null; then
        print_warning "Project ${PROJECT_NAME} already exists"
        oc project ${PROJECT_NAME}
    else
        oc new-project ${PROJECT_NAME} \
            --display-name="To-Do List Application" \
            --description="A Simple To-Do list application built with Spring Boot"
        print_success "Project ${PROJECT_NAME} created"
    fi
}

apply_manifests() {
    print_header "Applying Kubernetes Manifests"
    
    local manifests=(
        "01-namespace.yaml"
        "02-resource-quota.yaml"
        "03-limit-range.yaml"
        "04-configmap.yaml"
        "05-secret-template.yaml"
        "07-imagestream.yaml"
        "09-service.yaml"
        "10-route.yaml"
        "11-hpa.yaml"
        "12-pdb.yaml"
        "13-network-policy.yaml"
        "14-servicemonitor.yaml"
    )
    
    for manifest in "${manifests[@]}"; do
        if [ -f "openshift/${manifest}" ]; then
            print_info "Applying ${manifest}..."
            if oc apply -f "openshift/${manifest}"; then
                print_success "${manifest} applied"
            else
                print_error "Failed to apply ${manifest}"
            fi
        else
            print_warning "${manifest} not found, skipping..."
        fi
    done
}

update_secrets() {
    print_header "Updating Secrets"
    
    print_warning "Please update the secrets manually:"
    echo "  oc create secret generic todo-app-secrets \\"
    echo "    --from-literal=APP_SECRET='YOUR_SECRET_HERE' \\"
    echo "    -n ${PROJECT_NAME} --dry-run=client -o yaml | oc apply -f -"
}

create_build_config() {
    print_header "Creating Build Configuration"
    
    print_info "Updating BuildConfig with Git repository..."
    
    # Update the BuildConfig with the actual Git repository
    sed "s|uri: .*|uri: ${GIT_REPO_URL}|g" openshift/06-buildconfig.yaml | \
    sed "s|ref: .*|ref: ${GIT_BRANCH}|g" > /tmp/buildconfig-updated.yaml
    
    if oc apply -f /tmp/buildconfig-updated.yaml; then
        print_success "BuildConfig created"
    else
        print_error "Failed to create BuildConfig"
    fi
    
    rm -f /tmp/buildconfig-updated.yaml
}

start_build() {
    print_header "Starting Application Build"
    
    print_info "Starting build from source..."
    if oc start-build todo-app -n ${PROJECT_NAME} --follow; then
        print_success "Build completed successfully"
    else
        print_error "Build failed"
        exit 1
    fi
}

deploy_application() {
    print_header "Deploying Application"
    
    if oc apply -f openshift/08-deployment.yaml; then
        print_success "Deployment created"
    else
        print_error "Failed to create deployment"
        exit 1
    fi
    
    print_info "Waiting for deployment to be ready..."
    if oc rollout status deployment/todo-app -n ${PROJECT_NAME} --timeout=5m; then
        print_success "Deployment is ready"
    else
        print_error "Deployment failed to become ready"
        exit 1
    fi
}

verify_deployment() {
    print_header "Verifying Deployment"
    
    print_info "Checking pods..."
    oc get pods -n ${PROJECT_NAME}
    
    print_info "Checking services..."
    oc get svc -n ${PROJECT_NAME}
    
    print_info "Checking routes..."
    oc get routes -n ${PROJECT_NAME}
    
    local route_url=$(oc get route todo-app -n ${PROJECT_NAME} -o jsonpath='{.spec.host}')
    if [ -n "${route_url}" ]; then
        print_success "Application is accessible at: https://${route_url}"
        print_info "API Endpoints:"
        echo "  - GET  https://${route_url}/todos"
        echo "  - GET  https://${route_url}/Todo/done"
        echo "  - GET  https://${route_url}/Todo/pending"
        echo "  - POST https://${route_url}/Todo"
        echo "  - PUT  https://${route_url}/todo/status/{id}/{status}"
        echo "  - DELETE https://${route_url}/todo/delete?id={id}"
    fi
}

show_logs() {
    print_header "Recent Application Logs"
    
    local pod=$(oc get pods -n ${PROJECT_NAME} -l app=todo-app -o jsonpath='{.items[0].metadata.name}')
    if [ -n "${pod}" ]; then
        print_info "Showing logs from pod: ${pod}"
        oc logs ${pod} -n ${PROJECT_NAME} --tail=50
    else
        print_warning "No pods found"
    fi
}

cleanup() {
    print_header "Cleanup (Optional)"
    
    read -p "Do you want to delete the project? (yes/no): " confirm
    if [ "$confirm" = "yes" ]; then
        print_warning "Deleting project ${PROJECT_NAME}..."
        oc delete project ${PROJECT_NAME}
        print_success "Project deleted"
    else
        print_info "Cleanup skipped"
    fi
}

main() {
    print_header "To-Do List Application - OpenShift Deployment"
    
    check_oc_cli
    login_to_openshift
    create_project
    apply_manifests
    update_secrets
    create_build_config
    
    read -p "Do you want to start the build now? (yes/no): " build_confirm
    if [ "$build_confirm" = "yes" ]; then
        start_build
        deploy_application
        verify_deployment
        show_logs
    else
        print_info "Build skipped. You can start it manually with:"
        echo "  oc start-build todo-app -n ${PROJECT_NAME} --follow"
        echo "  oc apply -f openshift/08-deployment.yaml"
    fi
    
    print_success "Deployment script completed!"
}

# Run main function
main "$@"

# Made with Bob

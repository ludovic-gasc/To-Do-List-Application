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
OC_SERVER="https://api.rm2.thpm.p1.openshiftapps.com:6443"
# Remplacez ce token par le vôtre (oc login --token=... depuis la console Dev Sandbox)
OC_TOKEN="${OC_TOKEN:-REPLACE_WITH_YOUR_TOKEN}"
PROJECT_NAME="ludovic-gasc-dev"
GIT_REPO_URL="https://github.com/ludovic-gasc/To-Do-List-Application.git"
GIT_BRANCH="feature/search-todos-by-name"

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

select_project() {
    print_header "Selecting OpenShift Project"
    # Sur Dev Sandbox, le namespace est pré-provisionné — on ne peut pas en créer un nouveau.
    if oc project ${PROJECT_NAME} &> /dev/null; then
        print_success "Switched to project ${PROJECT_NAME}"
    else
        print_error "Project ${PROJECT_NAME} not found. Vérifiez votre accès Dev Sandbox."
        exit 1
    fi
}

apply_manifests() {
    print_header "Applying Kubernetes Manifests"
    
    # 01/02/03 intentionnellement exclus : namespace/quota/limitrange gérés par Dev Sandbox Toolchain
    local manifests=(
        "04-configmap.yaml"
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

create_sa_and_secrets() {
    print_header "Création du ServiceAccount et du Secret"
    
    # ServiceAccount dédié (requis par 08-deployment.yaml)
    if oc get sa todo-app -n ${PROJECT_NAME} &> /dev/null; then
        print_warning "ServiceAccount todo-app existe déjà"
    else
        oc create sa todo-app -n ${PROJECT_NAME}
        print_success "ServiceAccount todo-app créé"
    fi
    
    # Secret applicatif (requis par 08-deployment.yaml)
    print_warning "Créez le secret todo-app-secrets si ce n'est pas fait :"
    echo "  oc create secret generic todo-app-secrets \\"
    echo "    --from-literal=APP_SECRET='VOTRE_SECRET_ICI' \\"
    echo "    -n ${PROJECT_NAME}"
}

create_build_config() {
    print_header "Applying BuildConfig"
    # Le BuildConfig est déjà configuré pour le bon repo et la bonne branche
    if oc apply -f openshift/06-buildconfig.yaml; then
        print_success "BuildConfig appliqué"
    else
        print_error "Échec du BuildConfig"
        exit 1
    fi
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
    select_project
    create_sa_and_secrets
    apply_manifests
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

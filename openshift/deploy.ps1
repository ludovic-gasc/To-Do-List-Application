###############################################################################
# OpenShift Deployment Script for To-Do List Application (PowerShell)
# This script deploys the complete application stack to OpenShift
###############################################################################

# Configuration
$OC_SERVER = "https://api.rm2.thpm.p1.openshiftapps.com:6443"
# Passez votre token via variable d'env ou remplacez directement (ne pas commiter)
$OC_TOKEN = if ($env:OC_TOKEN) { $env:OC_TOKEN } else { "REPLACE_WITH_YOUR_TOKEN" }
$PROJECT_NAME = "ludovic-gasc-dev"
$GIT_REPO_URL = "https://github.com/ludovic-gasc/To-Do-List-Application.git"
$GIT_BRANCH = "feature/search-todos-by-name"

# Functions
function Write-Header {
    param([string]$Message)
    Write-Host "========================================" -ForegroundColor Blue
    Write-Host $Message -ForegroundColor Blue
    Write-Host "========================================" -ForegroundColor Blue
}

function Write-Success {
    param([string]$Message)
    Write-Host "✓ $Message" -ForegroundColor Green
}

function Write-Error {
    param([string]$Message)
    Write-Host "✗ $Message" -ForegroundColor Red
}

function Write-Warning {
    param([string]$Message)
    Write-Host "⚠ $Message" -ForegroundColor Yellow
}

function Write-Info {
    param([string]$Message)
    Write-Host "ℹ $Message" -ForegroundColor Cyan
}

function Test-OcCli {
    Write-Header "Checking OpenShift CLI"
    
    if (Get-Command oc -ErrorAction SilentlyContinue) {
        Write-Success "OpenShift CLI found"
        return $true
    } else {
        Write-Error "oc CLI not found. Please install OpenShift CLI."
        Write-Info "Download from: https://mirror.openshift.com/pub/openshift-v4/clients/ocp/latest/"
        return $false
    }
}

function Connect-OpenShift {
    Write-Header "Logging into OpenShift"
    
    $result = oc login --token=$OC_TOKEN --server=$OC_SERVER --insecure-skip-tls-verify=true 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Successfully logged into OpenShift"
        return $true
    } else {
        Write-Error "Failed to login to OpenShift"
        Write-Host $result
        return $false
    }
}

function Select-Project {
    Write-Header "Selecting OpenShift Project"
    # Sur Dev Sandbox, le namespace est pré-provisionné — on ne peut pas en créer un nouveau.
    oc project $PROJECT_NAME 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Switched to project $PROJECT_NAME"
        return $true
    } else {
        Write-Error "Project $PROJECT_NAME introuvable. Vérifiez votre accès Dev Sandbox."
        return $false
    }
}

function Deploy-Manifests {
    Write-Header "Applying Kubernetes Manifests"
    
    # 01/02/03 intentionnellement exclus : namespace/quota/limitrange gérés par Dev Sandbox Toolchain
    $manifests = @(
        "04-configmap.yaml",
        "07-imagestream.yaml",
        "09-service.yaml",
        "10-route.yaml",
        "11-hpa.yaml",
        "12-pdb.yaml",
        "13-network-policy.yaml",
        "14-servicemonitor.yaml"
    )
    
    foreach ($manifest in $manifests) {
        $path = Join-Path "openshift" $manifest
        
        if (Test-Path $path) {
            Write-Info "Applying $manifest..."
            oc apply -f $path
            
            if ($LASTEXITCODE -eq 0) {
                Write-Success "$manifest applied"
            } else {
                Write-Error "Failed to apply $manifest"
            }
        } else {
            Write-Warning "$manifest not found, skipping..."
        }
    }
}

function Update-Secrets {
    Write-Header "Updating Secrets"
    
    Write-Warning "Please update the secrets manually:"
    Write-Host "  oc create secret generic todo-app-secrets \"
    Write-Host "    --from-literal=APP_SECRET='YOUR_SECRET_HERE' \"
    Write-Host "    -n $PROJECT_NAME --dry-run=client -o yaml | oc apply -f -"
}

function New-SaAndSecrets {
    Write-Header "Création du ServiceAccount et du Secret"
    
    # ServiceAccount dédié (requis par 08-deployment.yaml)
    oc get sa todo-app -n $PROJECT_NAME 2>$null | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Warning "ServiceAccount todo-app existe déjà"
    } else {
        oc create sa todo-app -n $PROJECT_NAME
        if ($LASTEXITCODE -eq 0) { Write-Success "ServiceAccount todo-app créé" }
    }
    
    Write-Warning "Créez le secret todo-app-secrets si ce n'est pas fait :"
    Write-Host "  oc create secret generic todo-app-secrets ``"
    Write-Host "    --from-literal=APP_SECRET='VOTRE_SECRET_ICI' ``"
    Write-Host "    -n $PROJECT_NAME"
}

function New-BuildConfig {
    Write-Header "Applying BuildConfig"
    # Le BuildConfig est déjà configuré pour le bon repo et la bonne branche
    oc apply -f "openshift\06-buildconfig.yaml"
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "BuildConfig appliqué"
        return $true
    } else {
        Write-Error "Échec du BuildConfig"
        return $false
    }
}

function Start-Build {
    Write-Header "Starting Application Build"
    
    Write-Info "Starting build from source..."
    oc start-build todo-app -n $PROJECT_NAME --follow
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Build completed successfully"
        return $true
    } else {
        Write-Error "Build failed"
        return $false
    }
}

function Deploy-Application {
    Write-Header "Deploying Application"
    
    oc apply -f openshift\08-deployment.yaml
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Deployment created"
    } else {
        Write-Error "Failed to create deployment"
        return $false
    }
    
    Write-Info "Waiting for deployment to be ready..."
    oc rollout status deployment/todo-app -n $PROJECT_NAME --timeout=5m
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Deployment is ready"
        return $true
    } else {
        Write-Error "Deployment failed to become ready"
        return $false
    }
}

function Test-Deployment {
    Write-Header "Verifying Deployment"
    
    Write-Info "Checking pods..."
    oc get pods -n $PROJECT_NAME
    
    Write-Info "Checking services..."
    oc get svc -n $PROJECT_NAME
    
    Write-Info "Checking routes..."
    oc get routes -n $PROJECT_NAME
    
    $routeUrl = oc get route todo-app -n $PROJECT_NAME -o jsonpath='{.spec.host}' 2>$null
    
    if ($routeUrl) {
        Write-Success "Application is accessible at: https://$routeUrl"
        Write-Info "API Endpoints:"
        Write-Host "  - GET  https://$routeUrl/todos"
        Write-Host "  - GET  https://$routeUrl/Todo/done"
        Write-Host "  - GET  https://$routeUrl/Todo/pending"
        Write-Host "  - POST https://$routeUrl/Todo"
        Write-Host "  - PUT  https://$routeUrl/todo/status/{id}/{status}"
        Write-Host "  - DELETE https://$routeUrl/todo/delete?id={id}"
    }
}

function Show-Logs {
    Write-Header "Recent Application Logs"
    
    $pod = oc get pods -n $PROJECT_NAME -l app=todo-app -o jsonpath='{.items[0].metadata.name}' 2>$null
    
    if ($pod) {
        Write-Info "Showing logs from pod: $pod"
        oc logs $pod -n $PROJECT_NAME --tail=50
    } else {
        Write-Warning "No pods found"
    }
}

function Remove-Deployment {
    Write-Header "Cleanup (Optional)"
    
    $confirm = Read-Host "Do you want to delete the project? (yes/no)"
    
    if ($confirm -eq "yes") {
        Write-Warning "Deleting project $PROJECT_NAME..."
        oc delete project $PROJECT_NAME
        Write-Success "Project deleted"
    } else {
        Write-Info "Cleanup skipped"
    }
}

# Main execution
function Main {
    Write-Header "To-Do List Application - OpenShift Deployment"
    
    if (-not (Test-OcCli)) {
        exit 1
    }
    
    if (-not (Connect-OpenShift)) {
        exit 1
    }
    
    if (-not (Select-Project)) {
        exit 1
    }
    
    New-SaAndSecrets
    Deploy-Manifests
    
    if (-not (New-BuildConfig)) {
        exit 1
    }
    
    $buildConfirm = Read-Host "Do you want to start the build now? (yes/no)"
    
    if ($buildConfirm -eq "yes") {
        if (Start-Build) {
            if (Deploy-Application) {
                Test-Deployment
                Show-Logs
            }
        }
    } else {
        Write-Info "Build skipped. You can start it manually with:"
        Write-Host "  oc start-build todo-app -n $PROJECT_NAME --follow"
        Write-Host "  oc apply -f openshift\08-deployment.yaml"
    }
    
    Write-Success "Deployment script completed!"
}

# Run main function
Main

# Made with Bob

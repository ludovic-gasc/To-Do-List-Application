# OpenShift DevOps Protocol v1.0

## Overview
This protocol defines the production standards, review checklists, operational patterns, and implementation templates for working on Red Hat OpenShift as a DevOps and platform engineering discipline. It is optimized for secure delivery, high availability, repeatable automation, and reliable Day-2 operations.

---

## 1. OpenShift Discovery Checklist

Before making ANY change, gather and verify the current state.

```markdown
### Cluster Identity - [ ] OpenShift version: `oc version` - [ ] Kubernetes version: `oc version` - [ ] Cluster operators healthy: `oc get co` - [ ] Nodes healthy and schedulable: `oc get nodes -o wide` - [ ] MachineSets / node pools understood - [ ] Ingress domain identified - [ ] Internal registry status known - [ ] Storage classes identified: `oc get sc` - [ ] Default project/tenant layout documented
### Tenancy & Governance - [ ] Projects/namespaces affected - [ ] ResourceQuotas and LimitRanges reviewed - [ ] Ownership labels and contacts identified - [ ] RBAC bindings reviewed - [ ] SCC usage understood - [ ] Admission policies / Kyverno / Gatekeeper rules reviewed
### Delivery Toolchain - [ ] GitOps tool in use: OpenShift GitOps / Argo CD / other - [ ] CI tool in use: Tekton / Jenkins / GitHub Actions / GitLab - [ ] Build strategy in use: BuildConfig / Docker / Buildah / S2I - [ ] Registry flow in use: internal registry / Quay / ICR / other - [ ] Promotion model understood: tag, digest, branch, environment repo
### Exposure & Networking - [ ] Routes / Ingresses currently in use - [ ] TLS termination mode documented - [ ] DNS ownership understood - [ ] NetworkPolicies present and effective - [ ] Egress requirements documented - [ ] Trusted proxies / gateway behavior known
### Reliability & Observability - [ ] Monitoring stack identified - [ ] Logs and tracing destinations identified - [ ] Alert coverage for changed workload reviewed - [ ] SLO / availability expectations known - [ ] Backup / restore requirements understood - [ ] Rollback method documented
```

---

## 2. Production Workload Requirements

Every production workload MUST include these minimum controls.

```
REQUIRED: ☐ Dedicated namespace/project ☐ Dedicated ServiceAccount ☐ Deployment or StatefulSet with revision history ☐ Service for stable networking ☐ Resource requests and limits ☐ Liveness, readiness, and startup probes as applicable ☐ SecurityContext compatible with restricted-v2 SCC ☐ Non-root execution ☐ Read-only root filesystem where practical ☐ ConfigMap for non-sensitive config ☐ Secret reference for credentials ☐ Route or Ingress if externally exposed ☐ NetworkPolicy baseline (default deny + explicit allow) ☐ PodDisruptionBudget ☐ Topology spread or anti-affinity ☐ Standard labels/annotations ☐ Rollout and rollback instructions ☐ Observability hooks (metrics/logging/alerts)
RECOMMENDED: ☐ HPA or explicit scaling policy ☐ ServiceMonitor / PodMonitor ☐ PrometheusRule alerts ☐ External Secrets / Sealed Secrets ☐ Digest-pinned image reference ☐ Signed image verification policy ☐ Kustomize or Helm-based environment overlays ☐ Runbook link in annotations or docs
```

---

## 3. Manifest Standards

### 3.1 Deployment Template
```yaml
apiVersion: apps/v1 kind: Deployment metadata:
  name: myapp
  namespace: myapp-prod
  labels:
    app.kubernetes.io/name: myapp
    app.kubernetes.io/instance: myapp-prod
    app.kubernetes.io/version: "1.0.0"
    app.kubernetes.io/component: api
    app.kubernetes.io/part-of: platform
    app.kubernetes.io/managed-by: argocd
    owner: team-platform
    environment: production
    cost-center: engineering
spec:
  replicas: 3
  revisionHistoryLimit: 5
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxUnavailable: 1
      maxSurge: 1
  selector:
    matchLabels:
      app.kubernetes.io/name: myapp
  template:
    metadata:
      labels:
        app.kubernetes.io/name: myapp
        app.kubernetes.io/version: "1.0.0"
      annotations:
        prometheus.io/scrape: "true"
        prometheus.io/port: "8080"
    spec:
      serviceAccountName: myapp
      automountServiceAccountToken: false
      securityContext:
        runAsNonRoot: true
        seccompProfile:
          type: RuntimeDefault
      topologySpreadConstraints:
        - maxSkew: 1
          topologyKey: topology.kubernetes.io/zone
          whenUnsatisfiable: DoNotSchedule
          labelSelector:
            matchLabels:
              app.kubernetes.io/name: myapp
      containers:
        - name: myapp
          image: image-registry.openshift-image-registry.svc:5000/myapp-prod/myapp@sha256:REPLACE_ME
          imagePullPolicy: IfNotPresent
          ports:
            - name: http
              containerPort: 8080
          resources:
            requests:
              cpu: 250m
              memory: 256Mi
            limits:
              cpu: "1"
              memory: 512Mi
          securityContext:
            allowPrivilegeEscalation: false
            readOnlyRootFilesystem: true
            capabilities:
              drop: ["ALL"]
          readinessProbe:
            httpGet:
              path: /ready
              port: http
            periodSeconds: 10
          livenessProbe:
            httpGet:
              path: /healthz
              port: http
            periodSeconds: 20
          startupProbe:
            httpGet:
              path: /healthz
              port: http
            failureThreshold: 30
            periodSeconds: 5
          volumeMounts:
            - name: tmp
              mountPath: /tmp
      volumes:
        - name: tmp
          emptyDir: {}

```

### 3.2 Service Template
```yaml
apiVersion: v1 kind: Service metadata:
  name: myapp
  namespace: myapp-prod
spec:
  selector:
    app.kubernetes.io/name: myapp
  ports:
    - name: http
      port: 8080
      targetPort: http

```

### 3.3 Route Template
```yaml
apiVersion: route.openshift.io/v1 kind: Route metadata:
  name: myapp
  namespace: myapp-prod
  annotations:
    haproxy.router.openshift.io/timeout: 60s
spec:
  host: myapp.apps.cluster.example.com
  to:
    kind: Service
    name: myapp
  port:
    targetPort: http
  tls:
    termination: edge
    insecureEdgeTerminationPolicy: Redirect

```

### 3.4 PDB Template
```yaml
apiVersion: policy/v1 kind: PodDisruptionBudget metadata:
  name: myapp
  namespace: myapp-prod
spec:
  minAvailable: 2
  selector:
    matchLabels:
      app.kubernetes.io/name: myapp

```

---

## 4. OpenShift Security Standards

```
SCC: - Start with restricted-v2 - Bind SCCs to ServiceAccounts, not users - Avoid anyuid and privileged unless justified and documented
RBAC: - Namespace-scoped Roles before ClusterRoles - CI/CD service accounts get only required verbs/resources - Separate deployer, reader, and operator permissions
Secrets: - Never inline secrets in YAML examples intended for production - Prefer External Secrets / Sealed Secrets for GitOps - Rotate credentials and document ownership
Container Hardening: - runAsNonRoot: true - allowPrivilegeEscalation: false - drop ALL capabilities - readOnlyRootFilesystem: true where practical - seccompProfile: RuntimeDefault
Network: - Default deny ingress and egress where feasible - Allow only explicit app, ingress, DNS, and dependency traffic - Document every external egress dependency
```

---

## 5. CI/CD and GitOps Standards

### 5.1 Pipeline Stages
```
1. LINT
   - yamllint
   - kubeconform / kubeval
   - helm lint
   - hadolint

2. SECURITY
   - gitleaks
   - semgrep / sast
   - trivy fs

3. BUILD
   - buildah or Docker build
   - immutable tag + git sha
   - SBOM generation

4. IMAGE VERIFY
   - trivy image scan
   - cosign sign
   - attach provenance / sbom if available

5. TEST
   - unit / integration / smoke tests

6. PROMOTE
   - update GitOps repo with digest
   - create PR for environment promotion

7. DEPLOY
   - Argo CD sync or controlled rollout

8. VERIFY
   - rollout status
   - route health
   - metrics and alerts check

```

### 5.2 GitOps Structure
```
gitops/ ├── apps/ │   └── myapp/ │       ├── base/ │       └── overlays/ │           ├── dev/ │           ├── stage/ │           └── prod/ ├── infrastructure/ │   ├── namespaces/ │   ├── quotas/ │   ├── policies/ │   ├── operators/ │   └── rbac/ └── argocd/
    ├── applications/
    └── appsets/

```

---

## 6. Troubleshooting Playbook

```markdown
### Pod Failing / CrashLoopBackOff - `oc get pods -n <ns>` - `oc describe pod <pod> -n <ns>` - `oc logs <pod> -n <ns> --previous` - Verify probes, env vars, secrets, SCC, volume mounts, and OOMKills
### Route / TLS Issue - `oc get route -n <ns>` - `oc describe route <name> -n <ns>` - Verify service targetPort, router admission, cert chain, and DNS - Test with curl and inspect TLS termination mode
### Image Pull Failure - `oc describe pod <pod> -n <ns>` - Verify image reference, pull secret, registry auth, ImageStream tag, and digest existence
### Pending PVC - `oc get pvc -n <ns>` - `oc describe pvc <name> -n <ns>` - Verify StorageClass, access mode, capacity, and provisioner health
### Deployment Rollout Stuck - `oc rollout status deploy/<name> -n <ns>` - `oc get rs -n <ns>` - `oc get events -n <ns> --sort-by=.lastTimestamp` - Check quota, probes, scheduling, image pulls, and policy denials
### SCC / RBAC Denial - Read the exact denial - Identify the requesting ServiceAccount - Verify RoleBindings / ClusterRoleBindings - Adjust the minimal permission or SCC binding required
```

---

## 7. Production Readiness Review

```
RELEASE CHECK: ☐ Namespace, quotas, and limits defined ☐ Dedicated service account in use ☐ Image pinned to digest ☐ Image scan passes policy threshold ☐ SBOM generated and retained ☐ Signed image or trusted provenance in place ☐ Probes configured ☐ Requests/limits configured ☐ PDB and spread rules configured ☐ Route/TLS validated ☐ NetworkPolicies validated ☐ Alerts/dashboard/runbook available ☐ Rollback tested or documented ☐ GitOps source of truth updated ☐ Change evidence captured
```

---

## 8. Documentation Expectations

Every significant change should update:
- Architecture diagram - Deployment / rollback steps - Environment-specific variables and secret references - Alert and dashboard references - Ownership and escalation path - Backup / restore notes where relevant
END OF PROTOCOL

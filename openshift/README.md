# Déploiement OpenShift - To-Do List Application

Ce guide décrit le déploiement complet de l'application To-Do List sur OpenShift.

## 📋 Table des Matières

1. [Prérequis](#prérequis)
2. [Architecture](#architecture)
3. [Déploiement Automatique](#déploiement-automatique)
4. [Déploiement Manuel](#déploiement-manuel)
5. [Configuration](#configuration)
6. [Vérification](#vérification)
7. [Maintenance](#maintenance)
8. [Dépannage](#dépannage)

## 🔧 Prérequis

### Outils Requis
- OpenShift CLI (`oc`) version 4.x ou supérieure
- Accès à un cluster OpenShift
- Git (pour le build depuis les sources)

### Informations de Connexion
```bash
Serveur: https://api.p1322.cecc.ihost.com:6443
Token: sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k
```

### Installation du CLI OpenShift
```bash
# Linux/Mac
curl -LO https://mirror.openshift.com/pub/openshift-v4/clients/ocp/latest/openshift-client-linux.tar.gz
tar -xvf openshift-client-linux.tar.gz
sudo mv oc /usr/local/bin/

# Windows (PowerShell)
# Télécharger depuis: https://mirror.openshift.com/pub/openshift-v4/clients/ocp/latest/openshift-client-windows.zip
```

## 🏗️ Architecture

### Composants Déployés

1. **Namespace**: `todo-app`
2. **Deployment**: Application Spring Boot (2 réplicas)
3. **Service**: Exposition interne (ClusterIP)
4. **Route**: Exposition externe avec TLS
5. **ConfigMap**: Configuration de l'application
6. **Secret**: Données sensibles
7. **HPA**: Auto-scaling (2-5 pods)
8. **PDB**: Protection contre les interruptions
9. **NetworkPolicy**: Sécurité réseau
10. **ServiceMonitor**: Monitoring Prometheus

### Ressources Allouées

**Par Pod:**
- CPU Request: 200m
- CPU Limit: 1000m
- Memory Request: 256Mi
- Memory Limit: 1Gi

**Quota du Namespace:**
- CPU Total: 4 cores (request) / 8 cores (limit)
- Memory Total: 8Gi (request) / 16Gi (limit)
- Pods Maximum: 10

## 🚀 Déploiement Automatique

### Méthode 1: Script de Déploiement Complet

```bash
# 1. Se connecter au cluster
oc login --token=sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k \
  --server=https://api.p1322.cecc.ihost.com:6443

# 2. Naviguer vers le répertoire openshift
cd openshift

# 3. Rendre le script exécutable (Linux/Mac)
chmod +x deploy.sh

# 4. Exécuter le script
./deploy.sh

# Windows (PowerShell)
# Utiliser le déploiement manuel ci-dessous
```

Le script effectue automatiquement:
- ✅ Connexion au cluster
- ✅ Création du projet
- ✅ Application de tous les manifests
- ✅ Configuration du build
- ✅ Démarrage du build
- ✅ Déploiement de l'application
- ✅ Vérification du déploiement

## 📝 Déploiement Manuel

### Étape 1: Connexion au Cluster

```bash
oc login --token=sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k \
  --server=https://api.p1322.cecc.ihost.com:6443 \
  --insecure-skip-tls-verify=true
```

### Étape 2: Création du Projet

```bash
# Créer le projet
oc new-project todo-app \
  --display-name="To-Do List Application" \
  --description="A Simple To-Do list application built with Spring Boot"

# Ou utiliser le manifest
oc apply -f 01-namespace.yaml
oc project todo-app
```

### Étape 3: Application des Quotas et Limites

```bash
# Resource Quota
oc apply -f 02-resource-quota.yaml

# Limit Range
oc apply -f 03-limit-range.yaml

# Vérifier
oc describe quota todo-app-quota -n todo-app
oc describe limitrange todo-app-limits -n todo-app
```

### Étape 4: Configuration de l'Application

```bash
# ConfigMap
oc apply -f 04-configmap.yaml

# Secrets (IMPORTANT: Modifier les valeurs avant d'appliquer)
# Éditer 05-secret-template.yaml et remplacer les valeurs CHANGE_ME
oc apply -f 05-secret-template.yaml

# Ou créer directement
oc create secret generic todo-app-secrets \
  --from-literal=APP_SECRET='VotreSecretIci' \
  -n todo-app
```

### Étape 5: Configuration du Build

```bash
# ImageStream
oc apply -f 07-imagestream.yaml

# BuildConfig (Modifier l'URL Git si nécessaire)
# Éditer 06-buildconfig.yaml et mettre à jour l'URL du repository
oc apply -f 06-buildconfig.yaml

# Démarrer le build
oc start-build todo-app -n todo-app --follow

# Vérifier le build
oc get builds -n todo-app
oc logs -f bc/todo-app -n todo-app
```

### Étape 6: Déploiement de l'Application

```bash
# Service
oc apply -f 09-service.yaml

# Deployment
oc apply -f 08-deployment.yaml

# Attendre que le déploiement soit prêt
oc rollout status deployment/todo-app -n todo-app

# Vérifier les pods
oc get pods -n todo-app
```

### Étape 7: Exposition de l'Application

```bash
# Route
oc apply -f 10-route.yaml

# Obtenir l'URL
oc get route todo-app -n todo-app
```

### Étape 8: Configuration Avancée

```bash
# Horizontal Pod Autoscaler
oc apply -f 11-hpa.yaml

# Pod Disruption Budget
oc apply -f 12-pdb.yaml

# Network Policy
oc apply -f 13-network-policy.yaml

# Service Monitor (si Prometheus est installé)
oc apply -f 14-servicemonitor.yaml
```

## ⚙️ Configuration

### Variables d'Environnement

Modifiez le ConfigMap (`04-configmap.yaml`) pour ajuster:

```yaml
# Port du serveur
server.port=8080

# Niveau de logging
logging.level.root=INFO
logging.level.com.geekster.project.ToDo=DEBUG

# Actuator endpoints
management.endpoints.web.exposure.include=health,info,metrics,prometheus
```

### Mise à Jour de la Configuration

```bash
# Éditer le ConfigMap
oc edit configmap todo-app-config -n todo-app

# Ou appliquer les modifications
oc apply -f 04-configmap.yaml

# Redémarrer les pods pour appliquer les changements
oc rollout restart deployment/todo-app -n todo-app
```

### Scaling Manuel

```bash
# Augmenter le nombre de réplicas
oc scale deployment/todo-app --replicas=3 -n todo-app

# Vérifier
oc get pods -n todo-app
```

## ✅ Vérification

### Vérifier le Déploiement

```bash
# Status général
oc status -n todo-app

# Pods
oc get pods -n todo-app
oc describe pod <pod-name> -n todo-app

# Services
oc get svc -n todo-app

# Routes
oc get routes -n todo-app

# Logs
oc logs -f deployment/todo-app -n todo-app
```

### Tester l'Application

```bash
# Obtenir l'URL
export TODO_APP_URL=$(oc get route todo-app -n todo-app -o jsonpath='{.spec.host}')

# Health check
curl https://${TODO_APP_URL}/actuator/health

# Lister tous les todos
curl https://${TODO_APP_URL}/todos

# Créer un todo
curl -X POST https://${TODO_APP_URL}/Todo \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Todo","todoDoneStatus":false}'

# Obtenir les todos en attente
curl https://${TODO_APP_URL}/Todo/pending

# Obtenir les todos terminés
curl https://${TODO_APP_URL}/Todo/done
```

### Endpoints de l'API

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/todos` | Liste tous les todos |
| GET | `/Todo/done` | Liste les todos terminés |
| GET | `/Todo/pending` | Liste les todos en attente |
| POST | `/Todo` | Créer un nouveau todo |
| PUT | `/todo/status/{id}/{status}` | Mettre à jour le statut |
| DELETE | `/todo/delete?id={id}` | Supprimer un todo |

### Monitoring

```bash
# Métriques Prometheus
curl https://${TODO_APP_URL}/actuator/prometheus

# Informations de l'application
curl https://${TODO_APP_URL}/actuator/info

# Métriques détaillées
curl https://${TODO_APP_URL}/actuator/metrics
```

## 🔧 Maintenance

### Mise à Jour de l'Application

```bash
# Méthode 1: Nouveau build depuis Git
oc start-build todo-app -n todo-app --follow

# Méthode 2: Build depuis le code local
oc start-build todo-app --from-dir=. --follow -n todo-app

# Méthode 3: Mise à jour de l'image
oc set image deployment/todo-app todo-app=<nouvelle-image> -n todo-app
```

### Rollback

```bash
# Voir l'historique des déploiements
oc rollout history deployment/todo-app -n todo-app

# Rollback vers la version précédente
oc rollout undo deployment/todo-app -n todo-app

# Rollback vers une version spécifique
oc rollout undo deployment/todo-app --to-revision=2 -n todo-app
```

### Backup et Restore

```bash
# Exporter toutes les ressources
oc get all -n todo-app -o yaml > backup-todo-app.yaml

# Exporter les ConfigMaps et Secrets
oc get configmap,secret -n todo-app -o yaml > backup-config.yaml

# Restore
oc apply -f backup-todo-app.yaml
oc apply -f backup-config.yaml
```

### Nettoyage

```bash
# Supprimer l'application (garder le projet)
oc delete all -l app=todo-app -n todo-app

# Supprimer le projet complet
oc delete project todo-app
```

## 🐛 Dépannage

### Problèmes Courants

#### 1. Pods en CrashLoopBackOff

```bash
# Vérifier les logs
oc logs <pod-name> -n todo-app

# Vérifier les événements
oc get events -n todo-app --sort-by='.lastTimestamp'

# Décrire le pod
oc describe pod <pod-name> -n todo-app
```

#### 2. Build Échoué

```bash
# Vérifier les logs du build
oc logs -f bc/todo-app -n todo-app

# Vérifier le BuildConfig
oc describe bc/todo-app -n todo-app

# Relancer le build
oc start-build todo-app -n todo-app --follow
```

#### 3. Application Inaccessible

```bash
# Vérifier la route
oc get route todo-app -n todo-app
oc describe route todo-app -n todo-app

# Vérifier le service
oc get svc todo-app -n todo-app
oc describe svc todo-app -n todo-app

# Tester depuis un pod
oc run test-pod --image=curlimages/curl -it --rm -- sh
curl http://todo-app:8080/actuator/health
```

#### 4. Problèmes de Ressources

```bash
# Vérifier les quotas
oc describe quota -n todo-app

# Vérifier les limites
oc describe limitrange -n todo-app

# Vérifier l'utilisation des ressources
oc adm top pods -n todo-app
oc adm top nodes
```

### Commandes de Debug Utiles

```bash
# Shell dans un pod
oc rsh <pod-name> -n todo-app

# Exécuter une commande dans un pod
oc exec <pod-name> -n todo-app -- env

# Port-forward pour accès local
oc port-forward svc/todo-app 8080:8080 -n todo-app

# Copier des fichiers depuis/vers un pod
oc cp <pod-name>:/path/to/file ./local-file -n todo-app
oc cp ./local-file <pod-name>:/path/to/file -n todo-app
```

## 📊 Monitoring et Observabilité

### Logs Centralisés

```bash
# Logs en temps réel
oc logs -f deployment/todo-app -n todo-app

# Logs de tous les pods
oc logs -l app=todo-app -n todo-app --tail=100

# Logs avec timestamps
oc logs deployment/todo-app -n todo-app --timestamps=true
```

### Métriques

```bash
# Utilisation CPU/Mémoire
oc adm top pods -n todo-app

# HPA status
oc get hpa -n todo-app
oc describe hpa todo-app-hpa -n todo-app
```

## 🔐 Sécurité

### Bonnes Pratiques Appliquées

- ✅ Pods s'exécutent en tant qu'utilisateur non-root
- ✅ SecurityContext configuré
- ✅ NetworkPolicy pour isoler le trafic
- ✅ Secrets pour les données sensibles
- ✅ TLS activé sur les routes
- ✅ Resource limits définis
- ✅ ReadOnlyRootFilesystem (où possible)

### Audit de Sécurité

```bash
# Vérifier les SecurityContextConstraints
oc get scc

# Vérifier les permissions
oc auth can-i --list -n todo-app

# Vérifier les NetworkPolicies
oc get networkpolicy -n todo-app
oc describe networkpolicy todo-app-network-policy -n todo-app
```

## 📚 Ressources Additionnelles

- [Documentation OpenShift](https://docs.openshift.com/)
- [Spring Boot on OpenShift](https://spring.io/guides/gs/spring-boot-kubernetes/)
- [OpenShift CLI Reference](https://docs.openshift.com/container-platform/latest/cli_reference/openshift_cli/getting-started-cli.html)

## 📞 Support

Pour toute question ou problème:
- Vérifier les logs: `oc logs -f deployment/todo-app -n todo-app`
- Consulter les événements: `oc get events -n todo-app`
- Contacter l'équipe de support OpenShift

---

**Version**: 1.0.0  
**Dernière mise à jour**: 2026-03-04  
**Auteur**: DevOps Team
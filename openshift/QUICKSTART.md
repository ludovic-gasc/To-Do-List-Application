# 🚀 Guide de Démarrage Rapide - OpenShift

Ce guide vous permet de déployer rapidement l'application To-Do List sur OpenShift.

## ⚡ Déploiement en 5 Minutes

### Prérequis
- OpenShift CLI (`oc`) installé
- Accès au cluster OpenShift

### Option 1: Script Automatique (Linux/Mac)

```bash
# 1. Connexion au cluster
oc login --token=sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k \
  --server=https://api.p1322.cecc.ihost.com:6443

# 2. Exécuter le script de déploiement
cd openshift
chmod +x deploy.sh
./deploy.sh
```

### Option 2: Script Automatique (Windows PowerShell)

```powershell
# 1. Connexion au cluster
oc login --token=sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k `
  --server=https://api.p1322.cecc.ihost.com:6443

# 2. Exécuter le script de déploiement
cd openshift
.\deploy.ps1
```

### Option 3: Commandes Manuelles Rapides

```bash
# 1. Connexion
oc login --token=sha256~1RADMpqKikGuOV0vqNma7iHJJG1ROmoi2Q86IiByS6k \
  --server=https://api.p1322.cecc.ihost.com:6443

# 2. Créer le projet
oc new-project todo-app

# 3. Appliquer tous les manifests
cd openshift
oc apply -f 01-namespace.yaml
oc apply -f 02-resource-quota.yaml
oc apply -f 03-limit-range.yaml
oc apply -f 04-configmap.yaml
oc apply -f 05-secret-template.yaml
oc apply -f 07-imagestream.yaml
oc apply -f 06-buildconfig.yaml
oc apply -f 09-service.yaml
oc apply -f 10-route.yaml
oc apply -f 11-hpa.yaml
oc apply -f 12-pdb.yaml
oc apply -f 13-network-policy.yaml
oc apply -f 14-servicemonitor.yaml

# 4. Démarrer le build
oc start-build todo-app --follow

# 5. Déployer l'application
oc apply -f 08-deployment.yaml

# 6. Attendre que le déploiement soit prêt
oc rollout status deployment/todo-app

# 7. Obtenir l'URL de l'application
oc get route todo-app -o jsonpath='{.spec.host}'
```

## 🔍 Vérification Rapide

```bash
# Status du déploiement
oc status

# Pods en cours d'exécution
oc get pods

# URL de l'application
export APP_URL=$(oc get route todo-app -o jsonpath='{.spec.host}')
echo "Application URL: https://$APP_URL"

# Test de l'API
curl https://$APP_URL/actuator/health
curl https://$APP_URL/todos
```

## 📝 Commandes Utiles

### Logs
```bash
# Logs en temps réel
oc logs -f deployment/todo-app

# Logs des 100 dernières lignes
oc logs deployment/todo-app --tail=100
```

### Scaling
```bash
# Augmenter à 3 réplicas
oc scale deployment/todo-app --replicas=3

# Vérifier
oc get pods
```

### Mise à Jour
```bash
# Nouveau build
oc start-build todo-app --follow

# Redémarrer les pods
oc rollout restart deployment/todo-app
```

### Debug
```bash
# Shell dans un pod
oc rsh deployment/todo-app

# Port-forward pour accès local
oc port-forward svc/todo-app 8080:8080
```

## 🧹 Nettoyage

```bash
# Supprimer l'application
oc delete all -l app=todo-app

# Supprimer le projet complet
oc delete project todo-app
```

## 📚 Documentation Complète

Pour plus de détails, consultez [README.md](README.md)

## 🆘 Aide Rapide

### Problème: Build échoue
```bash
# Vérifier les logs du build
oc logs -f bc/todo-app

# Relancer le build
oc start-build todo-app --follow
```

### Problème: Pods ne démarrent pas
```bash
# Vérifier les événements
oc get events --sort-by='.lastTimestamp'

# Décrire le pod
oc describe pod <pod-name>

# Vérifier les logs
oc logs <pod-name>
```

### Problème: Application inaccessible
```bash
# Vérifier la route
oc get route todo-app
oc describe route todo-app

# Vérifier le service
oc get svc todo-app
oc describe svc todo-app
```

## 🎯 Endpoints de l'API

Une fois déployé, l'application expose les endpoints suivants:

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/todos` | Liste tous les todos |
| GET | `/Todo/done` | Todos terminés |
| GET | `/Todo/pending` | Todos en attente |
| POST | `/Todo` | Créer un todo |
| PUT | `/todo/status/{id}/{status}` | Mettre à jour le statut |
| DELETE | `/todo/delete?id={id}` | Supprimer un todo |

## 📊 Monitoring

```bash
# Health check
curl https://$APP_URL/actuator/health

# Métriques Prometheus
curl https://$APP_URL/actuator/prometheus

# Informations de l'application
curl https://$APP_URL/actuator/info
```

---

**Temps de déploiement estimé**: 5-10 minutes  
**Prérequis**: OpenShift CLI + Accès au cluster  
**Support**: Consultez README.md pour plus de détails
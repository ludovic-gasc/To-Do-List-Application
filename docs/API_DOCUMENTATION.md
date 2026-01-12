# 🌐 Documentation API - To-Do List Application

## 📋 Table des Matières

1. [Vue d'Ensemble](#vue-densemble)
2. [Configuration de Base](#configuration-de-base)
3. [Authentification](#authentification)
4. [Endpoints](#endpoints)
5. [Modèles de Données](#modèles-de-données)
6. [Codes de Réponse](#codes-de-réponse)
7. [Exemples d'Utilisation](#exemples-dutilisation)
8. [Gestion des Erreurs](#gestion-des-erreurs)

---

## 🎯 Vue d'Ensemble

API REST pour la gestion de tâches (To-Do List) permettant les opérations CRUD complètes.

### Informations Générales

| Propriété | Valeur |
|-----------|--------|
| **Base URL** | `http://localhost:8080` |
| **Version** | 1.0.0 |
| **Format** | JSON |
| **Authentification** | ❌ Aucune (actuellement) |
| **CORS** | ❌ Non configuré |

---

## ⚙️ Configuration de Base

### Prérequis
- Java 21+
- Maven 3.x
- Port 8080 disponible

### Démarrage de l'Application

```bash
# Cloner le repository
git clone <repository-url>

# Naviguer vers le projet
cd To-Do-List-Application

# Compiler et démarrer
mvn spring-boot:run
```

### Vérification du Démarrage

```bash
curl http://localhost:8080/todos
```

**Réponse attendue**: `[]` (liste vide au démarrage)

---

## 🔐 Authentification

### État Actuel
⚠️ **Aucune authentification n'est actuellement implémentée.**

Tous les endpoints sont publics et accessibles sans authentification.

### Recommandations Futures
- Implémenter Spring Security
- Ajouter JWT pour l'authentification
- Gérer les rôles utilisateurs (USER, ADMIN)

---

## 📡 Endpoints

### Vue d'Ensemble des Endpoints

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| GET | `/todos` | Liste toutes les tâches | ❌ |
| GET | `/Todo/done` | Liste les tâches terminées | ❌ |
| GET | `/Todo/pending` | Liste les tâches en attente | ❌ |
| POST | `/Todo` | Crée une nouvelle tâche | ❌ |
| PUT | `/todo/status/{id}/{status}` | Met à jour le statut | ❌ |
| DELETE | `/todo/delete?id={id}` | Supprime une tâche | ❌ |

---

### 1. Lister Toutes les Tâches

Récupère la liste complète de toutes les tâches.

#### Requête

```http
GET /todos HTTP/1.1
Host: localhost:8080
```

#### Paramètres
Aucun

#### Réponse Succès (200 OK)

```json
[
  {
    "todoId": 1,
    "name": "Acheter du lait",
    "todoDoneStatus": false
  },
  {
    "todoId": 2,
    "name": "Faire les courses",
    "todoDoneStatus": true
  }
]
```

#### Exemple cURL

```bash
curl -X GET http://localhost:8080/todos
```

#### Exemple JavaScript (Fetch)

```javascript
fetch('http://localhost:8080/todos')
  .then(response => response.json())
  .then(data => console.log(data))
  .catch(error => console.error('Error:', error));
```

#### Exemple Python (Requests)

```python
import requests

response = requests.get('http://localhost:8080/todos')
todos = response.json()
print(todos)
```

---

### 2. Lister les Tâches Terminées

Récupère uniquement les tâches dont le statut est "terminé".

#### Requête

```http
GET /Todo/done HTTP/1.1
Host: localhost:8080
```

#### Paramètres
Aucun

#### Réponse Succès (200 OK)

```json
[
  {
    "todoId": 2,
    "name": "Faire les courses",
    "todoDoneStatus": true
  },
  {
    "todoId": 5,
    "name": "Appeler le médecin",
    "todoDoneStatus": true
  }
]
```

#### Exemple cURL

```bash
curl -X GET http://localhost:8080/Todo/done
```

#### Notes
- Filtre côté serveur basé sur `isTodoDoneStatus == true`
- Retourne une liste vide si aucune tâche n'est terminée

---

### 3. Lister les Tâches En Attente

Récupère uniquement les tâches dont le statut est "en attente".

#### Requête

```http
GET /Todo/pending HTTP/1.1
Host: localhost:8080
```

#### Paramètres
Aucun

#### Réponse Succès (200 OK)

```json
[
  {
    "todoId": 1,
    "name": "Acheter du lait",
    "todoDoneStatus": false
  },
  {
    "todoId": 3,
    "name": "Réviser pour l'examen",
    "todoDoneStatus": false
  }
]
```

#### Exemple cURL

```bash
curl -X GET http://localhost:8080/Todo/pending
```

#### Notes
- Filtre côté serveur basé sur `isTodoDoneStatus == false`
- Retourne une liste vide si toutes les tâches sont terminées

---

### 4. Créer une Nouvelle Tâche

Ajoute une nouvelle tâche à la liste.

#### Requête

```http
POST /Todo HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "todoId": 1,
  "name": "Nouvelle tâche",
  "todoDoneStatus": false
}
```

#### Paramètres (Body JSON)

| Champ | Type | Requis | Description |
|-------|------|--------|-------------|
| `todoId` | Integer | ⚠️ Oui* | Identifiant unique |
| `name` | String | ⚠️ Oui* | Nom de la tâche |
| `todoDoneStatus` | boolean | Non | Statut (défaut: false) |

*Note: Actuellement aucune validation, mais recommandé

#### Réponse Succès (200 OK)

```json
"New Todo Added"
```

#### Exemple cURL

```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{
    "todoId": 1,
    "name": "Acheter du pain",
    "todoDoneStatus": false
  }'
```

#### Exemple JavaScript (Fetch)

```javascript
fetch('http://localhost:8080/Todo', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    todoId: 1,
    name: 'Acheter du pain',
    todoDoneStatus: false
  })
})
.then(response => response.text())
.then(data => console.log(data));
```

#### Exemple Python (Requests)

```python
import requests

todo = {
    "todoId": 1,
    "name": "Acheter du pain",
    "todoDoneStatus": False
}

response = requests.post(
    'http://localhost:8080/Todo',
    json=todo
)
print(response.text)
```

#### ⚠️ Limitations Actuelles
- Pas de validation des données
- Pas de vérification d'unicité de l'ID
- Pas de génération automatique d'ID
- Accepte des valeurs null

---

### 5. Mettre à Jour le Statut d'une Tâche

Modifie le statut d'achèvement d'une tâche existante.

#### Requête

```http
PUT /todo/status/{id}/{status} HTTP/1.1
Host: localhost:8080
```

#### Paramètres (Path)

| Paramètre | Type | Description | Exemple |
|-----------|------|-------------|---------|
| `id` | Integer | ID de la tâche | 1 |
| `status` | boolean | Nouveau statut | true ou false |

#### Réponse Succès (200 OK)

```json
"Status updated for id: 1"
```

#### Réponse Échec (200 OK)

```json
"Todo Id not Found"
```

⚠️ **Note**: Retourne toujours 200 même en cas d'échec (à améliorer)

#### Exemples cURL

**Marquer comme terminé:**
```bash
curl -X PUT http://localhost:8080/todo/status/1/true
```

**Marquer comme en attente:**
```bash
curl -X PUT http://localhost:8080/todo/status/1/false
```

#### Exemple JavaScript (Fetch)

```javascript
const todoId = 1;
const newStatus = true;

fetch(`http://localhost:8080/todo/status/${todoId}/${newStatus}`, {
  method: 'PUT'
})
.then(response => response.text())
.then(data => console.log(data));
```

#### Exemple Python (Requests)

```python
import requests

todo_id = 1
new_status = True

response = requests.put(
    f'http://localhost:8080/todo/status/{todo_id}/{new_status}'
)
print(response.text)
```

---

### 6. Supprimer une Tâche

Supprime une tâche de la liste par son ID.

#### Requête

```http
DELETE /todo/delete?id={id} HTTP/1.1
Host: localhost:8080
```

#### Paramètres (Query)

| Paramètre | Type | Requis | Description |
|-----------|------|--------|-------------|
| `id` | Integer | Oui | ID de la tâche à supprimer |

#### Réponse Succès (200 OK)

```json
"Todo deleted"
```

#### Réponse Échec (200 OK)

```json
"The Todo u want to delete does not exist"
```

#### Exemple cURL

```bash
curl -X DELETE "http://localhost:8080/todo/delete?id=1"
```

#### Exemple JavaScript (Fetch)

```javascript
const todoId = 1;

fetch(`http://localhost:8080/todo/delete?id=${todoId}`, {
  method: 'DELETE'
})
.then(response => response.text())
.then(data => console.log(data));
```

#### Exemple Python (Requests)

```python
import requests

todo_id = 1

response = requests.delete(
    f'http://localhost:8080/todo/delete',
    params={'id': todo_id}
)
print(response.text)
```

---

## 📊 Modèles de Données

### Todo

Représente une tâche dans le système.

#### Structure JSON

```json
{
  "todoId": 1,
  "name": "Nom de la tâche",
  "todoDoneStatus": false
}
```

#### Propriétés

| Propriété | Type | Nullable | Description | Valeur par défaut |
|-----------|------|----------|-------------|-------------------|
| `todoId` | Integer | ⚠️ Oui | Identifiant unique | null |
| `name` | String | ⚠️ Oui | Nom/description | null |
| `todoDoneStatus` | boolean | Non | Statut d'achèvement | false |

#### Contraintes (Recommandées mais Non Implémentées)

- `todoId`: Devrait être unique et non null
- `name`: Devrait être non vide, max 255 caractères
- `todoDoneStatus`: Valeurs valides: true ou false

#### Exemples de Données Valides

```json
{
  "todoId": 1,
  "name": "Acheter du lait",
  "todoDoneStatus": false
}
```

```json
{
  "todoId": 42,
  "name": "Réviser pour l'examen de mathématiques",
  "todoDoneStatus": true
}
```

#### ⚠️ Exemples de Données Problématiques (Actuellement Acceptées)

```json
{
  "todoId": null,
  "name": null,
  "todoDoneStatus": false
}
```

```json
{
  "todoId": -1,
  "name": "",
  "todoDoneStatus": false
}
```

---

## 📋 Codes de Réponse

### Codes HTTP Actuels

| Code | Description | Utilisation Actuelle |
|------|-------------|---------------------|
| 200 | OK | ✅ Toutes les réponses (succès ET échecs) |

### ⚠️ Problème Actuel

L'API retourne toujours `200 OK`, même en cas d'erreur. Cela ne respecte pas les standards REST.

### Codes HTTP Recommandés

| Code | Description | Quand l'utiliser |
|------|-------------|------------------|
| 200 | OK | Succès GET, PUT, DELETE |
| 201 | Created | Succès POST (création) |
| 204 | No Content | Succès DELETE (sans body) |
| 400 | Bad Request | Données invalides |
| 404 | Not Found | Ressource inexistante |
| 409 | Conflict | ID déjà existant |
| 500 | Internal Server Error | Erreur serveur |

---

## 💡 Exemples d'Utilisation

### Scénario Complet: Gestion d'une Liste de Courses

#### 1. Créer des tâches

```bash
# Ajouter "Acheter du lait"
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Acheter du lait", "todoDoneStatus": false}'

# Ajouter "Acheter du pain"
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 2, "name": "Acheter du pain", "todoDoneStatus": false}'

# Ajouter "Acheter des œufs"
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 3, "name": "Acheter des œufs", "todoDoneStatus": false}'
```

#### 2. Lister toutes les tâches

```bash
curl -X GET http://localhost:8080/todos
```

**Réponse:**
```json
[
  {"todoId": 1, "name": "Acheter du lait", "todoDoneStatus": false},
  {"todoId": 2, "name": "Acheter du pain", "todoDoneStatus": false},
  {"todoId": 3, "name": "Acheter des œufs", "todoDoneStatus": false}
]
```

#### 3. Marquer une tâche comme terminée

```bash
curl -X PUT http://localhost:8080/todo/status/1/true
```

#### 4. Vérifier les tâches terminées

```bash
curl -X GET http://localhost:8080/Todo/done
```

**Réponse:**
```json
[
  {"todoId": 1, "name": "Acheter du lait", "todoDoneStatus": true}
]
```

#### 5. Vérifier les tâches en attente

```bash
curl -X GET http://localhost:8080/Todo/pending
```

**Réponse:**
```json
[
  {"todoId": 2, "name": "Acheter du pain", "todoDoneStatus": false},
  {"todoId": 3, "name": "Acheter des œufs", "todoDoneStatus": false}
]
```

#### 6. Supprimer une tâche

```bash
curl -X DELETE "http://localhost:8080/todo/delete?id=3"
```

---

### Application Frontend Exemple (HTML + JavaScript)

```html
<!DOCTYPE html>
<html>
<head>
    <title>To-Do List</title>
</head>
<body>
    <h1>Ma Liste de Tâches</h1>
    
    <!-- Formulaire d'ajout -->
    <div>
        <input type="number" id="todoId" placeholder="ID">
        <input type="text" id="todoName" placeholder="Nom de la tâche">
        <button onclick="addTodo()">Ajouter</button>
    </div>
    
    <!-- Liste des tâches -->
    <div id="todoList"></div>
    
    <script>
        const API_URL = 'http://localhost:8080';
        
        // Charger toutes les tâches
        async function loadTodos() {
            const response = await fetch(`${API_URL}/todos`);
            const todos = await response.json();
            
            const listDiv = document.getElementById('todoList');
            listDiv.innerHTML = todos.map(todo => `
                <div>
                    <input type="checkbox" 
                           ${todo.todoDoneStatus ? 'checked' : ''} 
                           onchange="toggleStatus(${todo.todoId}, this.checked)">
                    <span style="${todo.todoDoneStatus ? 'text-decoration: line-through' : ''}">
                        ${todo.name}
                    </span>
                    <button onclick="deleteTodo(${todo.todoId})">Supprimer</button>
                </div>
            `).join('');
        }
        
        // Ajouter une tâche
        async function addTodo() {
            const id = document.getElementById('todoId').value;
            const name = document.getElementById('todoName').value;
            
            await fetch(`${API_URL}/Todo`, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({
                    todoId: parseInt(id),
                    name: name,
                    todoDoneStatus: false
                })
            });
            
            loadTodos();
        }
        
        // Changer le statut
        async function toggleStatus(id, status) {
            await fetch(`${API_URL}/todo/status/${id}/${status}`, {
                method: 'PUT'
            });
            loadTodos();
        }
        
        // Supprimer une tâche
        async function deleteTodo(id) {
            await fetch(`${API_URL}/todo/delete?id=${id}`, {
                method: 'DELETE'
            });
            loadTodos();
        }
        
        // Charger au démarrage
        loadTodos();
    </script>
</body>
</html>
```

---

## ⚠️ Gestion des Erreurs

### État Actuel

L'API ne gère pas correctement les erreurs:
- Pas de codes HTTP appropriés
- Pas de format d'erreur standardisé
- Pas de messages d'erreur détaillés
- Pas de validation des entrées

### Exemples de Comportements Problématiques

#### 1. ID Inexistant

**Requête:**
```bash
curl -X PUT http://localhost:8080/todo/status/999/true
```

**Réponse Actuelle:**
```json
"Todo Id not Found"
```

**Problème**: Code 200 au lieu de 404

---

#### 2. Données Invalides

**Requête:**
```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": null, "name": null}'
```

**Réponse Actuelle:**
```json
"New Todo Added"
```

**Problème**: Accepte des données null sans validation

---

#### 3. ID Dupliqué

**Requête:**
```bash
# Ajouter deux fois le même ID
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Tâche 1"}'

curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Tâche 2"}'
```

**Réponse Actuelle:**
```json
"New Todo Added"
```

**Problème**: Accepte les doublons sans vérification

---

### Format d'Erreur Recommandé

```json
{
  "timestamp": "2025-12-19T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "todoId",
      "message": "ID cannot be null"
    },
    {
      "field": "name",
      "message": "Name cannot be empty"
    }
  ],
  "path": "/Todo"
}
```

---

## 📝 Notes Importantes

### Incohérences à Corriger

1. **Casse des URLs**: Mélange de `/todos`, `/Todo`, `/todo`
   - Recommandation: Tout en minuscules `/todos`

2. **Paramètres**: Mélange de Path et Query parameters
   - DELETE utilise Query: `?id=1`
   - PUT utilise Path: `/{id}/{status}`
   - Recommandation: Standardiser sur Path parameters

3. **Codes HTTP**: Toujours 200
   - Recommandation: Utiliser les codes appropriés

4. **Messages de Réponse**: Texte brut au lieu de JSON
   - Recommandation: Retourner des objets JSON structurés

---

## 🔄 Évolutions Futures Recommandées

### Version 2.0 Proposée

```
GET    /api/v1/todos              → Liste paginée
GET    /api/v1/todos/{id}         → Détail d'une tâche
GET    /api/v1/todos?status=done  → Filtrage par query param
POST   /api/v1/todos              → Création (ID auto-généré)
PUT    /api/v1/todos/{id}         → Mise à jour complète
PATCH  /api/v1/todos/{id}         → Mise à jour partielle
DELETE /api/v1/todos/{id}         → Suppression
```

### Fonctionnalités à Ajouter

- ✅ Validation des données avec Bean Validation
- ✅ Gestion d'erreurs avec @ExceptionHandler
- ✅ Pagination et tri
- ✅ Recherche par nom
- ✅ Filtres multiples
- ✅ Documentation Swagger/OpenAPI
- ✅ Authentification JWT
- ✅ Rate limiting
- ✅ CORS configuré

---

**Version**: 1.0.0  
**Date**: 2025-12-19  
**Auteur**: Documentation API Automatisée
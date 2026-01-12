# 🏗️ Documentation Technique - Architecture To-Do List Application

## 📋 Table des Matières

1. [Vue d'Ensemble du Système](#vue-densemble-du-système)
2. [Architecture Globale](#architecture-globale)
3. [Composants Principaux](#composants-principaux)
4. [Flux de Données](#flux-de-données)
5. [Modèles de Données](#modèles-de-données)
6. [Technologies Utilisées](#technologies-utilisées)
7. [Patterns de Conception](#patterns-de-conception)
8. [Vulnérabilités et Limitations](#vulnérabilités-et-limitations)
9. [Considérations de Performance](#considérations-de-performance)

---

## 📖 Vue d'Ensemble du Système

### Description
Application REST API de gestion de tâches (To-Do List) construite avec Spring Boot. Permet aux utilisateurs de créer, consulter, modifier et supprimer des tâches avec un système de statut (fait/non fait).

### Caractéristiques Principales
- ✅ Gestion CRUD complète des tâches
- ✅ Filtrage par statut (terminé/en attente)
- ✅ API RESTful avec 6 endpoints
- ✅ Stockage in-memory (volatile)
- ✅ Architecture en couches

### Limitations Actuelles
- ❌ Pas de persistance (données perdues au redémarrage)
- ❌ Pas d'authentification/autorisation
- ❌ Pas de validation des entrées
- ❌ Pas de gestion d'erreurs structurée
- ❌ Pas de pagination

---

## 🏛️ Architecture Globale

### Diagramme d'Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        Client[Client HTTP/Browser]
    end
    
    subgraph "Presentation Layer"
        Controller[TodoControl<br/>@RestController]
    end
    
    subgraph "Business Layer"
        Service[TodoService<br/>@Service]
    end
    
    subgraph "Data Access Layer"
        Repository[TodoRepo<br/>@Repository]
    end
    
    subgraph "Configuration Layer"
        BeanConfig[BeanManufacturer<br/>@Configuration]
    end
    
    subgraph "Domain Layer"
        Entity[Todo Entity<br/>@Data @AllArgsConstructor]
    end
    
    subgraph "Storage Layer"
        Storage[(ArrayList Todo<br/>In-Memory)]
    end
    
    Client -->|HTTP Requests| Controller
    Controller -->|Business Logic| Service
    Service -->|Data Operations| Repository
    Repository -->|CRUD| Storage
    BeanConfig -.->|Provides Bean| Storage
    Entity -.->|Used by| Controller
    Entity -.->|Used by| Service
    Entity -.->|Used by| Repository
```

### Pattern Architectural
**Layered Architecture (Architecture en Couches)**

```
┌─────────────────────────────────────┐
│   Presentation Layer (Controller)   │  ← Gestion des requêtes HTTP
├─────────────────────────────────────┤
│   Business Layer (Service)          │  ← Logique métier
├─────────────────────────────────────┤
│   Data Access Layer (Repository)    │  ← Accès aux données
├─────────────────────────────────────┤
│   Storage Layer (ArrayList)         │  ← Stockage in-memory
└─────────────────────────────────────┘
```

---

## 🧩 Composants Principaux

### 1. ToDoAppApplication
**Rôle**: Point d'entrée de l'application Spring Boot

**Responsabilités**:
- Initialisation du contexte Spring
- Démarrage du serveur embarqué Tomcat
- Scan automatique des composants

**Fichier**: `ToDoAppApplication.java`

```java
@SpringBootApplication
public class ToDoAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(ToDoAppApplication.class, args);
    }
}
```

---

### 2. TodoControl (Controller)
**Rôle**: Couche de présentation - Gestion des endpoints REST

**Responsabilités**:
- Réception des requêtes HTTP
- Validation basique des paramètres
- Délégation au service
- Formatage des réponses

**Endpoints Exposés**:

| Méthode | Endpoint | Description | Paramètres |
|---------|----------|-------------|------------|
| GET | `/todos` | Liste toutes les tâches | - |
| GET | `/Todo/done` | Liste les tâches terminées | - |
| GET | `/Todo/pending` | Liste les tâches en attente | - |
| POST | `/Todo` | Crée une nouvelle tâche | Body: Todo JSON |
| PUT | `/todo/status/{id}/{status}` | Met à jour le statut | Path: id, status |
| DELETE | `/todo/delete?id={id}` | Supprime une tâche | Query: id |

**Dépendances**:
- `TodoService` (injection via @Autowired)

**Fichier**: `TodoControl.java`

---

### 3. TodoService (Service)
**Rôle**: Couche métier - Logique applicative

**Responsabilités**:
- Implémentation de la logique métier
- Filtrage et transformation des données
- Orchestration des opérations CRUD
- Validation métier (partielle)

**Méthodes Publiques**:

| Méthode | Signature | Description |
|---------|-----------|-------------|
| `getAllTodos()` | `List<Todo>` | Retourne toutes les tâches |
| `getallDoneTodos()` | `List<Todo>` | Filtre les tâches terminées |
| `getAllNotDoneTodos()` | `List<Todo>` | Filtre les tâches en attente |
| `addTodos(Todo)` | `String` | Ajoute une nouvelle tâche |
| `updateTodoStatus(Integer, boolean)` | `String` | Met à jour le statut |
| `removeTodo(Integer)` | `String` | Supprime une tâche par ID |
| `delTodos(Todo)` | `void` | Supprime une tâche (interne) |

**Dépendances**:
- `TodoRepo` (injection via @Autowired)

**Fichier**: `TodoService.java`

---

### 4. TodoRepo (Repository)
**Rôle**: Couche d'accès aux données

**Responsabilités**:
- Abstraction du stockage
- Opérations CRUD de base
- Gestion de la collection de tâches

**Méthodes Publiques**:

| Méthode | Signature | Description |
|---------|-----------|-------------|
| `getMyTodos()` | `List<Todo>` | Retourne la liste complète |
| `addTodos(Todo)` | `void` | Ajoute une tâche à la liste |
| `deleteTodos(Todo)` | `void` | Supprime une tâche de la liste |

**Dépendances**:
- `List<Todo>` (injection via @Autowired du bean)

**Fichier**: `TodoRepo.java`

---

### 5. Todo (Entity)
**Rôle**: Modèle de domaine - Représentation d'une tâche

**Propriétés**:

| Propriété | Type | Description | Contraintes |
|-----------|------|-------------|-------------|
| `todoId` | `Integer` | Identifiant unique | Nullable (⚠️) |
| `name` | `String` | Nom/description de la tâche | Nullable (⚠️) |
| `isTodoDoneStatus` | `boolean` | Statut d'achèvement | false par défaut |

**Annotations Lombok**:
- `@Data`: Génère getters, setters, toString, equals, hashCode
- `@AllArgsConstructor`: Constructeur avec tous les paramètres
- `@NoArgsConstructor`: Constructeur sans paramètres

**Fichier**: `Todo.java`

---

### 6. BeanManufacturer (Configuration)
**Rôle**: Configuration Spring - Création de beans

**Responsabilités**:
- Définition du bean `List<Todo>`
- Initialisation du stockage in-memory
- Configuration du contexte Spring

**Beans Fournis**:

| Bean | Type | Scope | Description |
|------|------|-------|-------------|
| `getTodos()` | `List<Todo>` | Singleton | ArrayList vide pour stockage |

**Fichier**: `BeanManufacturer.java`

---

## 🔄 Flux de Données

### Flux de Création d'une Tâche (POST /Todo)

```mermaid
sequenceDiagram
    participant Client
    participant Controller as TodoControl
    participant Service as TodoService
    participant Repository as TodoRepo
    participant Storage as List<Todo>

    Client->>Controller: POST /Todo {todoId, name, status}
    Controller->>Service: addTodos(todo)
    Service->>Repository: addTodos(todo)
    Repository->>Storage: add(todo)
    Storage-->>Repository: void
    Repository-->>Service: void
    Service-->>Controller: "New Todo Added"
    Controller-->>Client: 200 OK "New Todo Added"
```

### Flux de Récupération des Tâches Terminées (GET /Todo/done)

```mermaid
sequenceDiagram
    participant Client
    participant Controller as TodoControl
    participant Service as TodoService
    participant Repository as TodoRepo
    participant Storage as List<Todo>

    Client->>Controller: GET /Todo/done
    Controller->>Service: getallDoneTodos()
    Service->>Repository: getMyTodos()
    Repository->>Storage: return list
    Storage-->>Repository: List<Todo>
    Repository-->>Service: List<Todo>
    Service->>Service: filter(isTodoDoneStatus == true)
    Service-->>Controller: List<Todo> (filtered)
    Controller-->>Client: 200 OK [filtered todos]
```

### Flux de Mise à Jour du Statut (PUT /todo/status/{id}/{status})

```mermaid
sequenceDiagram
    participant Client
    participant Controller as TodoControl
    participant Service as TodoService
    participant Repository as TodoRepo
    participant Storage as List<Todo>

    Client->>Controller: PUT /todo/status/1/true
    Controller->>Service: updateTodoStatus(1, true)
    Service->>Service: getAllTodos()
    Service->>Repository: getMyTodos()
    Repository->>Storage: return list
    Storage-->>Repository: List<Todo>
    Repository-->>Service: List<Todo>
    Service->>Service: find todo with id=1
    alt Todo Found
        Service->>Service: setTodoDoneStatus(true)
        Service-->>Controller: "Status updated for id: 1"
        Controller-->>Client: 200 OK "Status updated..."
    else Todo Not Found
        Service-->>Controller: "Todo Id not Found"
        Controller-->>Client: 200 OK "Todo Id not Found"
    end
```

---

## 📊 Modèles de Données

### Schéma de l'Entité Todo

```json
{
  "todoId": "Integer (nullable)",
  "name": "String (nullable)",
  "isTodoDoneStatus": "boolean (default: false)"
}
```

### Exemple de Données

```json
{
  "todoId": 1,
  "name": "Acheter du lait",
  "isTodoDoneStatus": false
}
```

### Structure de Stockage

```
List<Todo> (ArrayList)
├── Todo {id: 1, name: "Task 1", done: false}
├── Todo {id: 2, name: "Task 2", done: true}
└── Todo {id: 3, name: "Task 3", done: false}
```

**Caractéristiques**:
- Type: `ArrayList<Todo>`
- Scope: Singleton (partagé dans toute l'application)
- Thread-safety: ❌ Non (ArrayList n'est pas thread-safe)
- Persistance: ❌ Non (volatile, perdu au redémarrage)
- Capacité: Illimitée (limitée par la mémoire JVM)

---

## 🛠️ Technologies Utilisées

### Framework et Librairies

| Technologie | Version | Rôle |
|-------------|---------|------|
| **Java** | 21 | Langage de programmation |
| **Spring Boot** | 3.2.0 | Framework applicatif |
| **Spring Web** | 3.2.0 | REST API et MVC |
| **Lombok** | Latest | Réduction du boilerplate |
| **Maven** | 3.x | Gestion des dépendances |
| **JUnit 5** | 5.x | Framework de tests |

### Dépendances Maven

```xml
<dependencies>
    <!-- Spring Boot Starter Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Starter Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

### Configuration Serveur

| Paramètre | Valeur | Description |
|-----------|--------|-------------|
| Port | 8080 (défaut) | Port d'écoute HTTP |
| Context Path | / | Chemin racine de l'application |
| Serveur | Tomcat Embedded | Serveur d'application |

---

## 🎨 Patterns de Conception

### 1. Layered Architecture (Architecture en Couches)
**Implémentation**: Séparation claire entre Controller, Service, Repository

**Avantages**:
- ✅ Séparation des responsabilités
- ✅ Testabilité accrue
- ✅ Maintenabilité améliorée

**Inconvénients**:
- ⚠️ Peut être over-engineering pour petites applications

---

### 2. Dependency Injection (Injection de Dépendances)
**Implémentation**: Utilisation de `@Autowired` pour l'injection

**Exemple**:
```java
@RestController
public class TodoControl {
    @Autowired
    TodoService todoService; // Injection automatique
}
```

**Avantages**:
- ✅ Couplage faible
- ✅ Facilite les tests (mocking)
- ✅ Gestion automatique du cycle de vie

---

### 3. Repository Pattern
**Implémentation**: `TodoRepo` abstrait l'accès aux données

**Avantages**:
- ✅ Abstraction du stockage
- ✅ Facilite le changement de source de données
- ✅ Centralisation de la logique d'accès

---

### 4. RESTful API Design
**Implémentation**: Endpoints suivant les conventions REST

**Conventions Respectées**:
- ✅ GET pour lecture
- ✅ POST pour création
- ✅ PUT pour mise à jour
- ✅ DELETE pour suppression

**Conventions Non Respectées**:
- ❌ Incohérence dans les noms (`/todos` vs `/Todo`)
- ❌ Pas de codes HTTP appropriés (toujours 200)
- ❌ Pas de HATEOAS

---

## ⚠️ Vulnérabilités et Limitations

### 🔴 Critiques (Priorité Haute)

#### 1. Absence de Validation des Entrées
**Problème**: Aucune validation sur les données reçues

**Risques**:
- Injection de données malveillantes
- Corruption de données
- Comportements imprévisibles

**Exemple de Vulnérabilité**:
```java
// Aucune validation !
@PostMapping("Todo")
public String addTodo(@RequestBody Todo todo) {
    return todoService.addTodos(todo);
}
```

**Solution Recommandée**:
```java
@PostMapping("Todo")
public ResponseEntity<String> addTodo(@Valid @RequestBody Todo todo) {
    // Validation automatique avec @Valid
}

// Dans Todo.java
@NotNull(message = "ID cannot be null")
private Integer todoId;

@NotBlank(message = "Name cannot be empty")
@Size(min = 1, max = 255)
private String name;
```

---

#### 2. ArrayList Non Thread-Safe
**Problème**: `ArrayList` n'est pas thread-safe en environnement concurrent

**Risques**:
- Race conditions
- ConcurrentModificationException
- Perte de données
- Corruption de l'état

**Scénario Problématique**:
```
Thread 1: addTodos(todo1)  ─┐
                             ├─> COLLISION !
Thread 2: removeTodo(id)   ─┘
```

**Solution Recommandée**:
```java
@Bean
public List<Todo> getTodos() {
    return Collections.synchronizedList(new ArrayList<>());
    // OU
    return new CopyOnWriteArrayList<>();
}
```

---

#### 3. Absence de Gestion d'Erreurs
**Problème**: Pas de try-catch, pas de @ExceptionHandler

**Risques**:
- Exposition de stack traces
- Messages d'erreur non informatifs
- Difficultés de debugging

**Solution Recommandée**:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(TodoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(TodoNotFoundException ex) {
        return ResponseEntity.status(404).body(new ErrorResponse(ex.getMessage()));
    }
}
```

---

#### 4. Pas d'Authentification/Autorisation
**Problème**: API publique sans contrôle d'accès

**Risques**:
- Accès non autorisé
- Manipulation de données par n'importe qui
- Pas de traçabilité

**Solution Recommandée**:
```java
// Ajouter Spring Security
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Configuration JWT ou Basic Auth
}
```

---

#### 5. Données Volatiles (Perte au Redémarrage)
**Problème**: Stockage in-memory uniquement

**Risques**:
- Perte totale des données au redémarrage
- Pas de backup
- Pas de scalabilité horizontale

**Solution Recommandée**:
```java
// Ajouter JPA et une base de données
@Entity
public class Todo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer todoId;
    // ...
}
```

---

### 🟡 Moyennes (Priorité Moyenne)

#### 6. Absence de Logging
**Impact**: Difficile à déboguer en production

**Solution**:
```java
@Slf4j
@Service
public class TodoService {
    public String addTodos(Todo t) {
        log.info("Adding new todo: {}", t);
        todoRepo.addTodos(t);
        return "New Todo Added";
    }
}
```

---

#### 7. Pas de Pagination
**Impact**: Performance dégradée avec beaucoup de données

**Solution**:
```java
@GetMapping("todos")
public Page<Todo> getAllTodos(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size
) {
    return todoService.getAllTodos(PageRequest.of(page, size));
}
```

---

#### 8. Incohérence des Endpoints
**Problème**: Mélange de conventions (`/todos` vs `/Todo`)

**Solution**: Standardiser tous les endpoints en minuscules

---

#### 9. Pas de DTO (Data Transfer Object)
**Impact**: Exposition directe de l'entité

**Solution**:
```java
public class TodoDTO {
    private Integer id;
    private String name;
    private boolean done;
    // Pas d'exposition de champs internes
}
```

---

#### 10. Pas de Documentation API
**Impact**: Difficile pour les développeurs d'utiliser l'API

**Solution**: Ajouter Swagger/OpenAPI
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
</dependency>
```

---

### 🟢 Mineures (Priorité Basse)

#### 11. Pas de Versioning API
**Impact**: Difficile de faire évoluer l'API

**Solution**: `/api/v1/todos`

---

#### 12. Pas de CORS Configuré
**Impact**: Problèmes avec frontend séparé

**Solution**:
```java
@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**").allowedOrigins("*");
            }
        };
    }
}
```

---

#### 13. Pas de Health Check
**Impact**: Difficile de monitorer l'application

**Solution**: Ajouter Spring Boot Actuator

---

## ⚡ Considérations de Performance

### Analyse de Performance Actuelle

#### Points Forts
✅ **Rapidité**: Stockage in-memory très rapide (O(1) pour add)
✅ **Simplicité**: Pas de latence réseau vers une DB
✅ **Légèreté**: Faible empreinte mémoire pour peu de données

#### Points Faibles
❌ **Scalabilité**: Limité à une seule instance JVM
❌ **Mémoire**: Croissance linéaire avec le nombre de todos
❌ **Recherche**: O(n) pour trouver un todo par ID
❌ **Filtrage**: O(n) pour filtrer par statut

---

### Complexité Algorithmique

| Opération | Complexité Actuelle | Optimisation Possible |
|-----------|---------------------|----------------------|
| `getAllTodos()` | O(1) | - |
| `getallDoneTodos()` | O(n) | Index ou cache |
| `getAllNotDoneTodos()` | O(n) | Index ou cache |
| `addTodos()` | O(1) | - |
| `updateTodoStatus()` | O(n) | HashMap O(1) |
| `removeTodo()` | O(n) | HashMap O(1) |

---

### Recommandations d'Optimisation

#### 1. Utiliser une HashMap pour l'Accès par ID
```java
@Bean
public Map<Integer, Todo> getTodoMap() {
    return new ConcurrentHashMap<>();
}
```

**Gain**: O(n) → O(1) pour recherche par ID

---

#### 2. Implémenter un Cache pour les Filtres
```java
@Cacheable("doneTodos")
public List<Todo> getallDoneTodos() {
    // ...
}
```

---

#### 3. Ajouter des Index
Si migration vers DB:
```sql
CREATE INDEX idx_todo_status ON todos(is_todo_done_status);
```

---

#### 4. Pagination Obligatoire
```java
@GetMapping("todos")
public Page<Todo> getAllTodos(Pageable pageable) {
    return todoService.getAllTodos(pageable);
}
```

---

### Métriques de Performance Estimées

| Scénario | Temps de Réponse | Mémoire |
|----------|------------------|---------|
| 100 todos | < 10ms | ~10KB |
| 1,000 todos | < 50ms | ~100KB |
| 10,000 todos | < 200ms | ~1MB |
| 100,000 todos | < 2s | ~10MB |

**Note**: Ces estimations sont pour le stockage in-memory actuel.

---

## 📝 Conclusion

Cette application To-Do List est une excellente base pour un projet de démonstration ou d'apprentissage. L'architecture en couches est bien structurée et suit les bonnes pratiques Spring Boot.

### Points Forts
✅ Architecture claire et maintenable
✅ Séparation des responsabilités
✅ Code simple et lisible
✅ Utilisation appropriée de Spring Boot

### Axes d'Amélioration Prioritaires
1. Ajouter validation des entrées
2. Implémenter gestion d'erreurs
3. Sécuriser avec thread-safe collections
4. Ajouter persistance (H2/PostgreSQL)
5. Implémenter logging
6. Ajouter tests unitaires et d'intégration

---

**Version**: 1.0.0  
**Date**: 2025-12-19  
**Auteur**: Documentation Technique Automatisée
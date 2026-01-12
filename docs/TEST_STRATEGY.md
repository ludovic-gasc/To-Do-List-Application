# 🧪 Stratégie de Tests - To-Do List Application

## 📋 Table des Matières

1. [Vue d'Ensemble](#vue-densemble)
2. [Objectifs de Couverture](#objectifs-de-couverture)
3. [Stratégie de Tests Unitaires](#stratégie-de-tests-unitaires)
4. [Stratégie de Tests d'Intégration](#stratégie-de-tests-dintégration)
5. [Cas de Tests Edge Cases](#cas-de-tests-edge-cases)
6. [Scénarios de Tests Innovants](#scénarios-de-tests-innovants)
7. [Configuration des Outils](#configuration-des-outils)
8. [Plan d'Exécution](#plan-dexécution)

---

## 🎯 Vue d'Ensemble

### Philosophie de Test

Cette stratégie vise à garantir la **qualité**, la **fiabilité** et la **robustesse** de l'application To-Do List à travers une couverture de tests exhaustive de **80% minimum**.

### Pyramide de Tests

```
        /\
       /  \
      / E2E\          ← 10% (Tests End-to-End)
     /______\
    /        \
   /Integration\      ← 30% (Tests d'Intégration)
  /____________\
 /              \
/  Unit Tests    \    ← 60% (Tests Unitaires)
/__________________\
```

### Types de Tests Implémentés

| Type | Pourcentage | Nombre de Tests | Outils |
|------|-------------|-----------------|--------|
| **Tests Unitaires** | 60% | ~40 tests | JUnit 5, Mockito |
| **Tests d'Intégration** | 30% | ~20 tests | Spring Boot Test, MockMvc |
| **Tests Edge Cases** | 10% | ~15 tests | JUnit 5, AssertJ |
| **Total** | 100% | **~75 tests** | - |

---

## 📊 Objectifs de Couverture

### Objectifs Globaux

| Composant | Couverture Cible | Priorité |
|-----------|------------------|----------|
| **Entity (Todo)** | 100% | 🔴 Haute |
| **Repository (TodoRepo)** | 90% | 🔴 Haute |
| **Service (TodoService)** | 85% | 🔴 Haute |
| **Controller (TodoControl)** | 75% | 🟡 Moyenne |
| **Configuration (BeanManufacturer)** | 80% | 🟢 Basse |
| **Application (ToDoAppApplication)** | 50% | 🟢 Basse |
| **GLOBAL** | **≥ 80%** | 🔴 Haute |

### Métriques de Qualité

- **Line Coverage**: ≥ 80%
- **Branch Coverage**: ≥ 75%
- **Method Coverage**: ≥ 85%
- **Class Coverage**: 100%

---

## 🔬 Stratégie de Tests Unitaires

### 1. Tests de l'Entité Todo

#### Objectif: 100% de couverture

#### Tests à Implémenter

| Test | Description | Assertion |
|------|-------------|-----------|
| `testTodoCreationWithAllArgs` | Création avec constructeur complet | Tous les champs sont corrects |
| `testTodoCreationNoArgs` | Création avec constructeur vide | Objet non null |
| `testGettersAndSetters` | Validation des getters/setters | Valeurs correctement assignées |
| `testEqualsAndHashCode` | Égalité entre objets | equals() et hashCode() cohérents |
| `testToString` | Représentation textuelle | Contient tous les champs |
| `testTodoWithNullId` | ID null accepté | Pas d'exception |
| `testTodoWithNullName` | Name null accepté | Pas d'exception |
| `testTodoWithEmptyName` | Name vide accepté | Pas d'exception |
| `testTodoStatusDefaultValue` | Statut par défaut | false |
| `testTodoImmutabilityAfterCreation` | Modification après création | Valeurs modifiables |

#### Exemple de Test

```java
@Test
void testTodoCreationWithAllArgs() {
    // Given
    Integer id = 1;
    String name = "Test Task";
    boolean status = false;
    
    // When
    Todo todo = new Todo(id, name, status);
    
    // Then
    assertThat(todo.getTodoId()).isEqualTo(id);
    assertThat(todo.getName()).isEqualTo(name);
    assertThat(todo.isTodoDoneStatus()).isEqualTo(status);
}
```

---

### 2. Tests du Repository TodoRepo

#### Objectif: 90% de couverture

#### Tests à Implémenter

| Test | Description | Assertion |
|------|-------------|-----------|
| `testGetMyTodosInitiallyEmpty` | Liste vide au départ | size() == 0 |
| `testAddTodos` | Ajout d'une tâche | size() == 1 |
| `testAddMultipleTodos` | Ajout de plusieurs tâches | size() == n |
| `testDeleteTodos` | Suppression d'une tâche | size() diminue |
| `testDeleteNonExistentTodo` | Suppression inexistante | Pas d'exception |
| `testGetMyTodosReturnsCorrectList` | Liste retournée correcte | Contient les bons éléments |
| `testAddNullTodo` | Ajout de null | Comportement défini |
| `testDeleteNullTodo` | Suppression de null | Pas d'exception |
| `testRepositoryInjection` | Bean injecté correctement | Non null |
| `testListModificationReflectsInRepo` | Modification de la liste | Changements persistés |

#### Exemple de Test avec Mock

```java
@ExtendWith(MockitoExtension.class)
class TodoRepoTest {
    
    @Mock
    private List<Todo> mockTodoList;
    
    @InjectMocks
    private TodoRepo todoRepo;
    
    @Test
    void testAddTodos() {
        // Given
        Todo todo = new Todo(1, "Test", false);
        
        // When
        todoRepo.addTodos(todo);
        
        // Then
        verify(mockTodoList, times(1)).add(todo);
    }
}
```

---

### 3. Tests du Service TodoService

#### Objectif: 85% de couverture

#### Tests à Implémenter

| Test | Description | Assertion |
|------|-------------|-----------|
| `testGetAllTodos` | Récupération de toutes les tâches | Liste complète retournée |
| `testGetAllTodosEmpty` | Liste vide | Retourne liste vide |
| `testGetAllDoneTodos` | Filtrage des tâches terminées | Seulement status=true |
| `testGetAllDoneTodosEmpty` | Aucune tâche terminée | Liste vide |
| `testGetAllNotDoneTodos` | Filtrage des tâches en attente | Seulement status=false |
| `testGetAllNotDoneTodosEmpty` | Toutes terminées | Liste vide |
| `testAddTodos` | Ajout d'une tâche | Message de succès |
| `testAddTodosCallsRepo` | Délégation au repo | repo.addTodos() appelé |
| `testUpdateTodoStatusSuccess` | Mise à jour réussie | Message de succès |
| `testUpdateTodoStatusNotFound` | ID inexistant | Message d'erreur |
| `testUpdateTodoStatusToTrue` | Changement à true | Statut modifié |
| `testUpdateTodoStatusToFalse` | Changement à false | Statut modifié |
| `testRemoveTodoSuccess` | Suppression réussie | Message de succès |
| `testRemoveTodoNotFound` | ID inexistant | Message d'erreur |
| `testRemoveTodoCallsDelTodos` | Délégation correcte | delTodos() appelé |
| `testFilteringLogicDone` | Logique de filtrage done | Correct |
| `testFilteringLogicPending` | Logique de filtrage pending | Correct |

#### Exemple de Test avec Mockito

```java
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    
    @Mock
    private TodoRepo todoRepo;
    
    @InjectMocks
    private TodoService todoService;
    
    @Test
    void testGetAllDoneTodos() {
        // Given
        List<Todo> allTodos = Arrays.asList(
            new Todo(1, "Task 1", true),
            new Todo(2, "Task 2", false),
            new Todo(3, "Task 3", true)
        );
        when(todoRepo.getMyTodos()).thenReturn(allTodos);
        
        // When
        List<Todo> doneTodos = todoService.getallDoneTodos();
        
        // Then
        assertThat(doneTodos).hasSize(2);
        assertThat(doneTodos).allMatch(Todo::isTodoDoneStatus);
    }
}
```

---

### 4. Tests du Controller TodoControl

#### Objectif: 75% de couverture

#### Tests à Implémenter

| Test | Description | Assertion |
|------|-------------|-----------|
| `testGetAllTodos` | GET /todos | Status 200, liste retournée |
| `testGetDoneTodos` | GET /Todo/done | Status 200, filtrées |
| `testGetPendingTodos` | GET /Todo/pending | Status 200, filtrées |
| `testAddTodo` | POST /Todo | Status 200, message succès |
| `testUpdateTodoStatus` | PUT /todo/status/{id}/{status} | Status 200, message succès |
| `testDeleteTodo` | DELETE /todo/delete?id={id} | Status 200, message succès |
| `testGetAllTodosReturnsJson` | Format de réponse | Content-Type JSON |
| `testAddTodoWithValidData` | Données valides | Accepté |
| `testUpdateNonExistentTodo` | ID inexistant | Message d'erreur |
| `testDeleteNonExistentTodo` | ID inexistant | Message d'erreur |

#### Exemple de Test avec MockMvc

```java
@WebMvcTest(TodoControl.class)
class TodoControlTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TodoService todoService;
    
    @Test
    void testGetAllTodos() throws Exception {
        // Given
        List<Todo> todos = Arrays.asList(
            new Todo(1, "Task 1", false)
        );
        when(todoService.getAllTodos()).thenReturn(todos);
        
        // When & Then
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].todoId").value(1))
            .andExpect(jsonPath("$[0].name").value("Task 1"));
    }
}
```

---

## 🔗 Stratégie de Tests d'Intégration

### Objectif: Valider l'intégration entre les couches

#### Tests à Implémenter

| Test | Description | Composants Testés |
|------|-------------|-------------------|
| `testFullCrudWorkflow` | Workflow CRUD complet | Controller → Service → Repository |
| `testCreateAndRetrieve` | Création puis récupération | Toutes les couches |
| `testCreateUpdateDelete` | Cycle de vie complet | Toutes les couches |
| `testFilteringIntegration` | Filtrage end-to-end | Service + Repository |
| `testConcurrentAccess` | Accès concurrent | Thread-safety |
| `testApplicationContextLoads` | Contexte Spring | Configuration |
| `testBeanInjection` | Injection de dépendances | Spring IoC |
| `testEndpointAvailability` | Tous les endpoints | Controller |
| `testDataPersistenceInMemory` | Persistance in-memory | Repository |
| `testMultipleOperationsSequence` | Séquence d'opérations | Workflow complet |

#### Exemple de Test d'Intégration

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TodoIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testFullCrudWorkflow() throws Exception {
        // 1. Create
        String todoJson = "{\"todoId\":1,\"name\":\"Test Task\",\"todoDoneStatus\":false}";
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todoJson))
            .andExpect(status().isOk());
        
        // 2. Read
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)));
        
        // 3. Update
        mockMvc.perform(put("/todo/status/1/true"))
            .andExpect(status().isOk());
        
        // 4. Verify Update
        mockMvc.perform(get("/Todo/done"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)));
        
        // 5. Delete
        mockMvc.perform(delete("/todo/delete?id=1"))
            .andExpect(status().isOk());
        
        // 6. Verify Deletion
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }
}
```

---

## 🎭 Cas de Tests Edge Cases

### Catégories de Tests Limites

#### 1. Valeurs Nulles et Vides

| Test | Scénario | Comportement Attendu |
|------|----------|---------------------|
| `testTodoWithNullId` | ID null | Accepté (⚠️ à valider) |
| `testTodoWithNullName` | Name null | Accepté (⚠️ à valider) |
| `testTodoWithEmptyName` | Name = "" | Accepté (⚠️ à valider) |
| `testTodoWithWhitespaceName` | Name = "   " | Accepté (⚠️ à valider) |
| `testAddNullTodo` | Todo entier null | Exception ou rejet |
| `testUpdateWithNullId` | ID null dans update | Message d'erreur |
| `testDeleteWithNullId` | ID null dans delete | Message d'erreur |

#### 2. Valeurs Extrêmes

| Test | Scénario | Comportement Attendu |
|------|----------|---------------------|
| `testTodoWithNegativeId` | ID = -1 | Accepté (⚠️ problématique) |
| `testTodoWithZeroId` | ID = 0 | Accepté |
| `testTodoWithMaxIntegerId` | ID = Integer.MAX_VALUE | Accepté |
| `testTodoWithMinIntegerId` | ID = Integer.MIN_VALUE | Accepté |
| `testTodoWithVeryLongName` | Name = 10000 caractères | Accepté ou tronqué |
| `testTodoWithUnicodeCharacters` | Name avec émojis 🎉 | Accepté |
| `testTodoWithSpecialCharacters` | Name avec <>&"' | Accepté, échappé |
| `testTodoWithSQLInjection` | Name = "'; DROP TABLE--" | Accepté (pas de DB) |

#### 3. Collections Vides et Limites

| Test | Scénario | Comportement Attendu |
|------|----------|---------------------|
| `testGetAllTodosWhenEmpty` | Liste vide | Retourne [] |
| `testGetDoneTodosWhenNone` | Aucune tâche done | Retourne [] |
| `testGetPendingTodosWhenAllDone` | Toutes done | Retourne [] |
| `testDeleteFromEmptyList` | Supprimer de liste vide | Message d'erreur |
| `testUpdateInEmptyList` | Modifier dans liste vide | Message d'erreur |
| `testAddThousandTodos` | Ajouter 1000 tâches | Performance acceptable |
| `testAddMillionTodos` | Ajouter 1M tâches | OutOfMemoryError possible |

#### 4. Doublons et Conflits

| Test | Scénario | Comportement Attendu |
|------|----------|---------------------|
| `testAddTodoWithDuplicateId` | Même ID deux fois | Accepté (⚠️ problème) |
| `testAddIdenticalTodos` | Même objet deux fois | Accepté |
| `testUpdateSameStatusTwice` | Update status identique | Accepté |
| `testDeleteSameTodoTwice` | Delete deux fois | 2ème échoue |
| `testConcurrentAddSameId` | Ajout concurrent même ID | Race condition |

#### 5. Opérations Invalides

| Test | Scénario | Comportement Attendu |
|------|----------|---------------------|
| `testUpdateNonExistentId` | ID inexistant | Message d'erreur |
| `testDeleteNonExistentId` | ID inexistant | Message d'erreur |
| `testUpdateWithInvalidStatus` | Status invalide | Type mismatch |
| `testMalformedJsonInPost` | JSON invalide | 400 Bad Request |
| `testMissingRequiredFields` | Champs manquants | Accepté (⚠️) |

---

## 🚀 Scénarios de Tests Innovants

### 1. Tests de Concurrence

#### Test: Ajouts Simultanés

```java
@Test
void testConcurrentAdds() throws InterruptedException {
    // Given
    int numberOfThreads = 10;
    CountDownLatch latch = new CountDownLatch(numberOfThreads);
    
    // When
    for (int i = 0; i < numberOfThreads; i++) {
        final int id = i;
        new Thread(() -> {
            todoService.addTodos(new Todo(id, "Task " + id, false));
            latch.countDown();
        }).start();
    }
    
    latch.await(5, TimeUnit.SECONDS);
    
    // Then
    assertThat(todoService.getAllTodos()).hasSize(numberOfThreads);
}
```

#### Test: Modifications Concurrentes

```java
@Test
void testConcurrentUpdates() throws InterruptedException {
    // Given
    Todo todo = new Todo(1, "Task", false);
    todoService.addTodos(todo);
    
    // When - 100 threads modifient le statut
    ExecutorService executor = Executors.newFixedThreadPool(100);
    for (int i = 0; i < 100; i++) {
        final boolean status = i % 2 == 0;
        executor.submit(() -> todoService.updateTodoStatus(1, status));
    }
    
    executor.shutdown();
    executor.awaitTermination(10, TimeUnit.SECONDS);
    
    // Then - Vérifier l'intégrité
    List<Todo> todos = todoService.getAllTodos();
    assertThat(todos).hasSize(1);
}
```

---

### 2. Tests de Performance

#### Test: Temps de Réponse

```java
@Test
void testResponseTimeForLargeList() {
    // Given
    for (int i = 0; i < 10000; i++) {
        todoService.addTodos(new Todo(i, "Task " + i, i % 2 == 0));
    }
    
    // When
    long startTime = System.currentTimeMillis();
    List<Todo> todos = todoService.getAllTodos();
    long endTime = System.currentTimeMillis();
    
    // Then
    assertThat(endTime - startTime).isLessThan(100); // < 100ms
    assertThat(todos).hasSize(10000);
}
```

#### Test: Mémoire

```java
@Test
void testMemoryUsageWithManyTodos() {
    // Given
    Runtime runtime = Runtime.getRuntime();
    long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
    
    // When
    for (int i = 0; i < 100000; i++) {
        todoService.addTodos(new Todo(i, "Task " + i, false));
    }
    
    // Then
    long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
    long memoryUsed = memoryAfter - memoryBefore;
    
    assertThat(memoryUsed).isLessThan(50 * 1024 * 1024); // < 50MB
}
```

---

### 3. Tests de Robustesse

#### Test: Caractères Spéciaux Extrêmes

```java
@Test
void testTodoWithExtremeCharacters() {
    // Given - Tous les caractères Unicode problématiques
    String extremeName = "Test\u0000\u0001\u0002\uFFFD\uFFFE\uFFFF" +
                        "🎉🔥💯\n\r\t" +
                        "<script>alert('xss')</script>" +
                        "'; DROP TABLE todos; --" +
                        "../../etc/passwd";
    
    // When
    Todo todo = new Todo(1, extremeName, false);
    String result = todoService.addTodos(todo);
    
    // Then
    assertThat(result).isEqualTo("New Todo Added");
    assertThat(todoService.getAllTodos().get(0).getName()).isEqualTo(extremeName);
}
```

#### Test: Chaînes Très Longues

```java
@Test
void testTodoWithVeryLongName() {
    // Given - 1 million de caractères
    String longName = "A".repeat(1_000_000);
    
    // When
    Todo todo = new Todo(1, longName, false);
    String result = todoService.addTodos(todo);
    
    // Then
    assertThat(result).isEqualTo("New Todo Added");
    assertThat(todoService.getAllTodos().get(0).getName()).hasSize(1_000_000);
}
```

---

### 4. Tests de Scénarios Métier Complexes

#### Test: Workflow Utilisateur Réaliste

```java
@Test
void testRealisticUserWorkflow() {
    // Scénario: Utilisateur gère sa liste de courses
    
    // 1. Ajouter plusieurs tâches
    todoService.addTodos(new Todo(1, "Acheter du lait", false));
    todoService.addTodos(new Todo(2, "Acheter du pain", false));
    todoService.addTodos(new Todo(3, "Acheter des œufs", false));
    
    // 2. Vérifier la liste
    assertThat(todoService.getAllTodos()).hasSize(3);
    assertThat(todoService.getAllNotDoneTodos()).hasSize(3);
    
    // 3. Marquer une tâche comme faite
    todoService.updateTodoStatus(1, true);
    
    // 4. Vérifier le filtrage
    assertThat(todoService.getallDoneTodos()).hasSize(1);
    assertThat(todoService.getAllNotDoneTodos()).hasSize(2);
    
    // 5. Supprimer une tâche
    todoService.removeTodo(2);
    
    // 6. Vérifier l'état final
    assertThat(todoService.getAllTodos()).hasSize(2);
    
    // 7. Marquer toutes comme faites
    todoService.updateTodoStatus(1, true);
    todoService.updateTodoStatus(3, true);
    
    // 8. Vérifier que toutes sont faites
    assertThat(todoService.getallDoneTodos()).hasSize(2);
    assertThat(todoService.getAllNotDoneTodos()).isEmpty();
}
```

---

### 5. Tests de Cas Limites Combinés

#### Test: Combinaison de Plusieurs Cas Limites

```java
@Test
void testMultipleEdgeCasesCombined() {
    // Combinaison de plusieurs cas limites simultanément
    
    // 1. ID négatif + name null
    Todo todo1 = new Todo(-1, null, false);
    todoService.addTodos(todo1);
    
    // 2. ID 0 + name vide
    Todo todo2 = new Todo(0, "", true);
    todoService.addTodos(todo2);
    
    // 3. ID MAX_VALUE + name très long
    Todo todo3 = new Todo(Integer.MAX_VALUE, "A".repeat(10000), false);
    todoService.addTodos(todo3);
    
    // 4. Vérifier que tout est accepté
    assertThat(todoService.getAllTodos()).hasSize(3);
    
    // 5. Tenter de modifier avec ID inexistant
    String result = todoService.updateTodoStatus(999, true);
    assertThat(result).contains("not Found");
    
    // 6. Supprimer avec ID négatif
    String deleteResult = todoService.removeTodo(-1);
    assertThat(deleteResult).isEqualTo("Todo deleted");
}
```

---

## 🛠️ Configuration des Outils

### Configuration JaCoCo (pom.xml)

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.jacoco</groupId>
            <artifactId>jacoco-maven-plugin</artifactId>
            <version>0.8.11</version>
            <executions>
                <execution>
                    <goals>
                        <goal>prepare-agent</goal>
                    </goals>
                </execution>
                <execution>
                    <id>report</id>
                    <phase>test</phase>
                    <goals>
                        <goal>report</goal>
                    </goals>
                </execution>
                <execution>
                    <id>jacoco-check</id>
                    <goals>
                        <goal>check</goal>
                    </goals>
                    <configuration>
                        <rules>
                            <rule>
                                <element>PACKAGE</element>
                                <limits>
                                    <limit>
                                        <counter>LINE</counter>
                                        <value>COVEREDRATIO</value>
                                        <minimum>0.80</minimum>
                                    </limit>
                                </limits>
                            </rule>
                        </rules>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

### Dépendances de Test (pom.xml)

```xml
<dependencies>
    <!-- JUnit 5 -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Mockito -->
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-core</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- AssertJ -->
    <dependency>
        <groupId>org.assertj</groupId>
        <artifactId>assertj-core</artifactId>
        <version>3.24.2</version>
        <scope>test</scope>
    </dependency>
    
    <!-- Spring Boot Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 📅 Plan d'Exécution

### Phase 1: Tests Unitaires (Semaine 1)
- ✅ Jour 1-2: Tests Entity + Repository
- ✅ Jour 3-4: Tests Service
- ✅ Jour 5: Tests Controller

### Phase 2: Tests d'Intégration (Semaine 2)
- ✅ Jour 1-2: Tests d'intégration basiques
- ✅ Jour 3: Tests de workflow complets

### Phase 3: Tests Edge Cases (Semaine 2)
- ✅ Jour 4: Tests de valeurs limites
- ✅ Jour 5: Tests de concurrence

### Phase 4: Analyse et Rapport (Semaine 3)
- ✅ Jour 1: Génération rapport JaCoCo
- ✅ Jour 2: Analyse des gaps de couverture
- ✅ Jour 3: Tests supplémentaires si nécessaire
- ✅ Jour 4-5: Documentation finale

---

## 📈 Commandes d'Exécution

### Exécuter Tous les Tests

```bash
mvn clean test
```

### Générer le Rapport de Couverture

```bash
mvn clean test jacoco:report
```

### Vérifier le Seuil de Couverture

```bash
mvn clean verify
```

### Exécuter une Classe de Test Spécifique

```bash
mvn test -Dtest=TodoServiceTest
```

### Exécuter un Test Spécifique

```bash
mvn test -Dtest=TodoServiceTest#testGetAllTodos
```

### Rapport HTML

Le rapport JaCoCo sera généré dans:
```
target/site/jacoco/index.html
```

---

## 🎯 Critères de Succès

### Critères Obligatoires

- ✅ Couverture globale ≥ 80%
- ✅ Tous les tests passent (0 échecs)
- ✅ Aucun test ignoré sans justification
- ✅ Temps d'exécution total < 2 minutes
- ✅ Aucune dépendance externe (DB, réseau)

### Critères Optionnels

- ⭐ Couverture ≥ 90%
- ⭐ Tests de performance inclus
- ⭐ Tests de concurrence inclus
- ⭐ Documentation des tests complète
- ⭐ Rapport de couverture généré automatiquement

---

**Version**: 1.0.0  
**Date**: 2025-12-19  
**Auteur**: Stratégie de Tests Automatisée
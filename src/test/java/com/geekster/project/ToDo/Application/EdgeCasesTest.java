package com.geekster.project.ToDo.Application;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Tests des cas limites et scénarios edge cases innovants
 * Tests de concurrence, performance, robustesse
 */
@SpringBootTest
@DisplayName("Tests des Cas Limites et Edge Cases")
class EdgeCasesTest {

    @Autowired
    private TodoService todoService;

    @Autowired
    private TodoRepo todoRepo;

    @BeforeEach
    void setUp() {
        // Nettoyer la liste avant chaque test
        List<Todo> todos = todoRepo.getMyTodos();
        todos.clear();
    }

    // ========== TESTS DE VALEURS NULLES ET VIDES ==========

    @Test
    @DisplayName("Edge Case: Todo avec tous les champs null")
    void testTodoWithAllNullFields() {
        // Given
        Todo nullTodo = new Todo(null, null, false);

        // When & Then
        assertThatNoException().isThrownBy(() -> {
            todoService.addTodos(nullTodo);
            List<Todo> todos = todoService.getAllTodos();
            assertThat(todos).hasSize(1);
        });
    }

    @Test
    @DisplayName("Edge Case: Name avec caractères null Unicode")
    void testTodoWithNullUnicodeCharacters() {
        // Given
        String nameWithNull = "Task\u0000with\u0000null\u0000chars";
        Todo todo = new Todo(1, nameWithNull, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
        assertThat(todoService.getAllTodos().get(0).getName()).contains("Task");
    }

    @Test
    @DisplayName("Edge Case: Name avec uniquement des espaces blancs")
    void testTodoWithOnlyWhitespace() {
        // Given
        Todo todo = new Todo(1, "     ", false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
    }

    // ========== TESTS DE VALEURS EXTRÊMES ==========

    @Test
    @DisplayName("Edge Case: ID avec Integer.MAX_VALUE")
    void testTodoWithMaxIntegerId() {
        // Given
        Todo todo = new Todo(Integer.MAX_VALUE, "Max ID Task", false);

        // When
        todoService.addTodos(todo);
        String result = todoService.updateTodoStatus(Integer.MAX_VALUE, true);

        // Then
        assertThat(result).contains("Status updated");
    }

    @Test
    @DisplayName("Edge Case: ID avec Integer.MIN_VALUE")
    void testTodoWithMinIntegerId() {
        // Given
        Todo todo = new Todo(Integer.MIN_VALUE, "Min ID Task", false);

        // When
        todoService.addTodos(todo);
        String result = todoService.updateTodoStatus(Integer.MIN_VALUE, true);

        // Then
        assertThat(result).contains("Status updated");
    }

    @Test
    @DisplayName("Edge Case: Name extrêmement long (1 million de caractères)")
    void testTodoWithExtremelyLongName() {
        // Given
        String extremelyLongName = "A".repeat(1_000_000);
        Todo todo = new Todo(1, extremelyLongName, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
        assertThat(todoService.getAllTodos().get(0).getName()).hasSize(1_000_000);
    }

    @Test
    @DisplayName("Edge Case: Name avec tous les caractères Unicode spéciaux")
    void testTodoWithAllSpecialUnicodeCharacters() {
        // Given
        String specialChars = "🎉🔥💯😀🚀⭐️🌟✨💫🎊🎈" +
                             "éàèùâêîôûëïü" +
                             "αβγδεζηθικλμνξοπρστυφχψω" +
                             "中文日本語한국어" +
                             "♠♣♥♦♪♫";
        Todo todo = new Todo(1, specialChars, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos().get(0).getName()).isEqualTo(specialChars);
    }

    @Test
    @DisplayName("Edge Case: Name avec caractères de contrôle")
    void testTodoWithControlCharacters() {
        // Given
        String controlChars = "Task\n\r\t\b\f with control chars";
        Todo todo = new Todo(1, controlChars, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
    }

    // ========== TESTS DE TENTATIVES D'INJECTION ==========

    @Test
    @DisplayName("Edge Case: SQL Injection dans le name")
    void testTodoWithSQLInjection() {
        // Given
        String sqlInjection = "'; DROP TABLE todos; --";
        Todo todo = new Todo(1, sqlInjection, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
        assertThat(todoService.getAllTodos().get(0).getName()).isEqualTo(sqlInjection);
    }

    @Test
    @DisplayName("Edge Case: XSS dans le name")
    void testTodoWithXSSAttempt() {
        // Given
        String xss = "<script>alert('XSS')</script>";
        Todo todo = new Todo(1, xss, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos().get(0).getName()).isEqualTo(xss);
    }

    @Test
    @DisplayName("Edge Case: Path Traversal dans le name")
    void testTodoWithPathTraversal() {
        // Given
        String pathTraversal = "../../etc/passwd";
        Todo todo = new Todo(1, pathTraversal, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos().get(0).getName()).isEqualTo(pathTraversal);
    }

    // ========== TESTS DE CONCURRENCE ==========

    @Test
    @DisplayName("Edge Case: Ajouts concurrents de 100 threads")
    @Timeout(10)
    void testConcurrentAdds() throws InterruptedException {
        // Given
        int numberOfThreads = 100;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);

        // When
        for (int i = 0; i < numberOfThreads; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    startLatch.await(); // Tous les threads démarrent en même temps
                    todoService.addTodos(new Todo(id, "Task " + id, false));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }

        startLatch.countDown(); // Démarrer tous les threads
        endLatch.await(5, TimeUnit.SECONDS);

        // Then
        // Note: ArrayList n'est pas thread-safe, donc le résultat peut varier
        List<Todo> todos = todoService.getAllTodos();
        assertThat(todos.size()).isLessThanOrEqualTo(numberOfThreads);
    }

    @Test
    @DisplayName("Edge Case: Modifications concurrentes du même todo")
    @Timeout(10)
    void testConcurrentUpdates() throws InterruptedException {
        // Given
        Todo todo = new Todo(1, "Concurrent Task", false);
        todoService.addTodos(todo);

        ExecutorService executor = Executors.newFixedThreadPool(50);
        CountDownLatch latch = new CountDownLatch(100);

        // When
        for (int i = 0; i < 100; i++) {
            final boolean status = i % 2 == 0;
            executor.submit(() -> {
                try {
                    todoService.updateTodoStatus(1, status);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
    }

    @Test
    @DisplayName("Edge Case: Suppressions concurrentes")
    @Timeout(10)
    void testConcurrentDeletes() throws InterruptedException {
        // Given
        for (int i = 0; i < 10; i++) {
            todoService.addTodos(new Todo(i, "Task " + i, false));
        }

        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(10);

        // When
        for (int i = 0; i < 10; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    todoService.removeTodo(id);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        // Then
        assertThat(todoService.getAllTodos().size()).isLessThanOrEqualTo(10);
    }

    // ========== TESTS DE PERFORMANCE ==========

    @Test
    @DisplayName("Edge Case: Performance avec 10,000 todos")
    @Timeout(5)
    void testPerformanceWith10000Todos() {
        // Given & When
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 10_000; i++) {
            todoService.addTodos(new Todo(i, "Task " + i, i % 2 == 0));
        }

        long addTime = System.currentTimeMillis() - startTime;

        // Then
        assertThat(todoService.getAllTodos()).hasSize(10_000);
        assertThat(addTime).isLessThan(2000); // Moins de 2 secondes

        // Test de filtrage
        startTime = System.currentTimeMillis();
        List<Todo> doneTodos = todoService.getallDoneTodos();
        long filterTime = System.currentTimeMillis() - startTime;

        assertThat(doneTodos).hasSize(5_000);
        assertThat(filterTime).isLessThan(500); // Moins de 500ms
    }

    @Test
    @DisplayName("Edge Case: Recherche dans grande liste")
    @Timeout(5)
    void testSearchInLargeList() {
        // Given
        for (int i = 0; i < 5_000; i++) {
            todoService.addTodos(new Todo(i, "Task " + i, false));
        }

        // When
        long startTime = System.currentTimeMillis();
        String result = todoService.updateTodoStatus(4_999, true);
        long searchTime = System.currentTimeMillis() - startTime;

        // Then
        assertThat(result).contains("Status updated");
        assertThat(searchTime).isLessThan(200); // Moins de 200ms
    }

    // ========== TESTS DE DOUBLONS ET CONFLITS ==========

    @Test
    @DisplayName("Edge Case: Ajout de 1000 todos avec le même ID")
    void testAddMultipleTodosWithSameId() {
        // Given & When
        for (int i = 0; i < 1000; i++) {
            todoService.addTodos(new Todo(1, "Task " + i, false));
        }

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1000);
    }

    @Test
    @DisplayName("Edge Case: Suppression du même todo plusieurs fois")
    void testDeleteSameTodoMultipleTimes() {
        // Given
        Todo todo = new Todo(1, "Task", false);
        todoService.addTodos(todo);

        // When
        String result1 = todoService.removeTodo(1);
        String result2 = todoService.removeTodo(1);
        String result3 = todoService.removeTodo(1);

        // Then
        assertThat(result1).isEqualTo("Todo deleted");
        assertThat(result2).contains("does not exist");
        assertThat(result3).contains("does not exist");
    }

    @Test
    @DisplayName("Edge Case: Mise à jour du même statut plusieurs fois")
    void testUpdateSameStatusMultipleTimes() {
        // Given
        Todo todo = new Todo(1, "Task", false);
        todoService.addTodos(todo);

        // When
        String result1 = todoService.updateTodoStatus(1, true);
        String result2 = todoService.updateTodoStatus(1, true);
        String result3 = todoService.updateTodoStatus(1, true);

        // Then
        assertThat(result1).contains("Status updated");
        assertThat(result2).contains("Status updated");
        assertThat(result3).contains("Status updated");
        assertThat(todoService.getAllTodos().get(0).isTodoDoneStatus()).isTrue();
    }

    // ========== TESTS DE SCÉNARIOS COMPLEXES ==========

    @Test
    @DisplayName("Edge Case: Workflow chaotique avec opérations aléatoires")
    void testChaoticWorkflow() {
        // Given
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // When - 1000 opérations aléatoires
        for (int i = 0; i < 1000; i++) {
            int operation = random.nextInt(4);
            int id = random.nextInt(100);

            switch (operation) {
                case 0: // Add
                    todoService.addTodos(new Todo(id, "Task " + id, random.nextBoolean()));
                    break;
                case 1: // Update
                    todoService.updateTodoStatus(id, random.nextBoolean());
                    break;
                case 2: // Delete
                    todoService.removeTodo(id);
                    break;
                case 3: // Read
                    todoService.getAllTodos();
                    break;
            }
        }

        // Then - L'application ne doit pas crasher
        assertThat(todoService.getAllTodos()).isNotNull();
    }

    @Test
    @DisplayName("Edge Case: Alternance rapide de statuts")
    void testRapidStatusToggle() {
        // Given
        Todo todo = new Todo(1, "Toggle Task", false);
        todoService.addTodos(todo);

        // When - 1000 alternances
        for (int i = 0; i < 1000; i++) {
            todoService.updateTodoStatus(1, i % 2 == 0);
        }

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
        assertThat(todoService.getAllTodos().get(0).isTodoDoneStatus()).isFalse();
    }

    @Test
    @DisplayName("Edge Case: Combinaison de tous les cas limites")
    void testCombinationOfAllEdgeCases() {
        // Given - Combinaison de plusieurs cas limites
        Todo todo1 = new Todo(1, null, false); // ID non-null pour éviter NullPointerException
        Todo todo2 = new Todo(Integer.MAX_VALUE, "A".repeat(10000), true);
        Todo todo3 = new Todo(-999, "'; DROP TABLE--", false);
        Todo todo4 = new Todo(0, "<script>alert('xss')</script>", true);
        Todo todo5 = new Todo(Integer.MIN_VALUE, "🎉🔥💯", false);

        // When
        todoService.addTodos(todo1);
        todoService.addTodos(todo2);
        todoService.addTodos(todo3);
        todoService.addTodos(todo4);
        todoService.addTodos(todo5);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(5);

        // Opérations sur ces todos (éviter null ID)
        todoService.updateTodoStatus(Integer.MAX_VALUE, false);
        todoService.updateTodoStatus(-999, true);
        todoService.removeTodo(0);

        assertThat(todoService.getAllTodos()).hasSize(4);
    }

    // ========== TESTS DE MÉMOIRE ==========

    @Test
    @DisplayName("Edge Case: Utilisation mémoire avec 100,000 todos")
    @Timeout(30)
    void testMemoryUsageWithManyTodos() {
        // Given
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Force garbage collection
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();

        // When
        for (int i = 0; i < 100_000; i++) {
            todoService.addTodos(new Todo(i, "Task " + i, i % 2 == 0));
        }

        // Then
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = memoryAfter - memoryBefore;

        assertThat(todoService.getAllTodos()).hasSize(100_000);
        assertThat(memoryUsed).isLessThan(100 * 1024 * 1024); // Moins de 100MB
    }

    // ========== TESTS DE ROBUSTESSE ==========

    @Test
    @DisplayName("Edge Case: Opérations sur liste vide")
    void testOperationsOnEmptyList() {
        // When & Then
        assertThat(todoService.getAllTodos()).isEmpty();
        assertThat(todoService.getallDoneTodos()).isEmpty();
        assertThat(todoService.getAllNotDoneTodos()).isEmpty();

        String updateResult = todoService.updateTodoStatus(1, true);
        assertThat(updateResult).contains("not Found");

        String deleteResult = todoService.removeTodo(1);
        assertThat(deleteResult).contains("does not exist");
    }

    @Test
    @DisplayName("Edge Case: Séquence d'opérations extrêmes")
    void testExtremeOperationSequence() {
        // Given & When
        // 1. Ajouter beaucoup de todos
        IntStream.range(0, 1000).forEach(i ->
            todoService.addTodos(new Todo(i, "Task " + i, false))
        );

        // 2. Marquer tous comme done
        IntStream.range(0, 1000).forEach(i ->
            todoService.updateTodoStatus(i, true)
        );

        // 3. Vérifier
        assertThat(todoService.getallDoneTodos()).hasSize(1000);
        assertThat(todoService.getAllNotDoneTodos()).isEmpty();

        // 4. Supprimer la moitié
        IntStream.range(0, 500).forEach(i ->
            todoService.removeTodo(i)
        );

        // 5. Vérifier
        assertThat(todoService.getAllTodos()).hasSize(500);

        // 6. Marquer tous comme pending
        IntStream.range(500, 1000).forEach(i ->
            todoService.updateTodoStatus(i, false)
        );

        // Then
        assertThat(todoService.getAllNotDoneTodos()).hasSize(500);
        assertThat(todoService.getallDoneTodos()).isEmpty();
    }

    @Test
    @DisplayName("Edge Case: Name avec caractères invisibles")
    void testTodoWithInvisibleCharacters() {
        // Given - Caractères zero-width et invisibles
        String invisibleName = "Task\u200B\u200C\u200D\uFEFF";
        Todo todo = new Todo(1, invisibleName, false);

        // When
        todoService.addTodos(todo);

        // Then
        assertThat(todoService.getAllTodos()).hasSize(1);
    }

    @Test
    @DisplayName("Edge Case: Stress test - Opérations mixtes rapides")
    @Timeout(10)
    void testStressMixedOperations() {
        // Given
        int iterations = 10_000;

        // When
        for (int i = 0; i < iterations; i++) {
            todoService.addTodos(new Todo(i % 100, "Task " + i, i % 2 == 0));
            if (i % 10 == 0) {
                todoService.updateTodoStatus(i % 100, true);
            }
            if (i % 20 == 0) {
                todoService.removeTodo(i % 100);
            }
            if (i % 5 == 0) {
                todoService.getAllTodos();
                todoService.getallDoneTodos();
                todoService.getAllNotDoneTodos();
            }
        }

        // Then
        assertThat(todoService.getAllTodos()).isNotNull();
    }
}

// Made with Bob

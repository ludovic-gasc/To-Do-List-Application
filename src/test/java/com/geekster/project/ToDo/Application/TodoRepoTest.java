package com.geekster.project.ToDo.Application;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le Repository TodoRepo
 * Objectif de couverture: 90%
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du Repository TodoRepo")
class TodoRepoTest {

    @Mock
    private List<Todo> mockTodoList;

    @InjectMocks
    private TodoRepo todoRepo;

    @Test
    @DisplayName("Test d'injection du bean List<Todo>")
    void testTodoListInjection() {
        // Then
        assertThat(mockTodoList).isNotNull();
    }

    @Test
    @DisplayName("Test getMyTodos() retourne la liste")
    void testGetMyTodos() {
        // When
        List<Todo> result = todoRepo.getMyTodos();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isSameAs(mockTodoList);
    }

    @Test
    @DisplayName("Test addTodos() ajoute une tâche")
    void testAddTodos() {
        // Given
        Todo todo = new Todo(1, "Test Task", false);
        when(mockTodoList.add(todo)).thenReturn(true);

        // When
        todoRepo.addTodos(todo);

        // Then
        verify(mockTodoList, times(1)).add(todo);
    }

    @Test
    @DisplayName("Test addTodos() avec plusieurs tâches")
    void testAddMultipleTodos() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", true);
        Todo todo3 = new Todo(3, "Task 3", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        todoRepo.addTodos(todo3);

        // Then
        verify(mockTodoList, times(3)).add(any(Todo.class));
        verify(mockTodoList).add(todo1);
        verify(mockTodoList).add(todo2);
        verify(mockTodoList).add(todo3);
    }

    @Test
    @DisplayName("Test deleteTodos() supprime une tâche")
    void testDeleteTodos() {
        // Given
        Todo todo = new Todo(1, "Test Task", false);
        when(mockTodoList.remove(todo)).thenReturn(true);

        // When
        todoRepo.deleteTodos(todo);

        // Then
        verify(mockTodoList, times(1)).remove(todo);
    }

    @Test
    @DisplayName("Test deleteTodos() avec tâche inexistante")
    void testDeleteNonExistentTodo() {
        // Given
        Todo todo = new Todo(999, "Non-existent", false);
        when(mockTodoList.remove(todo)).thenReturn(false);

        // When
        todoRepo.deleteTodos(todo);

        // Then
        verify(mockTodoList, times(1)).remove(todo);
    }

    @Test
    @DisplayName("Test addTodos() avec null")
    void testAddNullTodo() {
        // When
        todoRepo.addTodos(null);

        // Then
        verify(mockTodoList, times(1)).add(null);
    }

    @Test
    @DisplayName("Test deleteTodos() avec null")
    void testDeleteNullTodo() {
        // When
        todoRepo.deleteTodos(null);

        // Then
        verify(mockTodoList, times(1)).remove(null);
    }

    @Test
    @DisplayName("Test de séquence d'opérations")
    void testOperationSequence() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        todoRepo.deleteTodos(todo1);

        // Then
        verify(mockTodoList, times(2)).add(any(Todo.class));
        verify(mockTodoList, times(1)).remove(todo1);
    }
}

/**
 * Tests d'intégration avec une vraie liste
 */
@DisplayName("Tests d'Intégration du Repository TodoRepo")
class TodoRepoIntegrationTest {

    private TodoRepo todoRepo;
    private List<Todo> realTodoList;

    @BeforeEach
    void setUp() {
        realTodoList = new ArrayList<>();
        todoRepo = new TodoRepo();
        // Injection manuelle pour les tests d'intégration
        try {
            var field = TodoRepo.class.getDeclaredField("myTodos");
            field.setAccessible(true);
            field.set(todoRepo, realTodoList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Test getMyTodos() avec liste vide initialement")
    void testGetMyTodosInitiallyEmpty() {
        // When
        List<Todo> result = todoRepo.getMyTodos();

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Test addTodos() ajoute réellement à la liste")
    void testAddTodosRealList() {
        // Given
        Todo todo = new Todo(1, "Test Task", false);

        // When
        todoRepo.addTodos(todo);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(1);
        assertThat(todoRepo.getMyTodos()).contains(todo);
    }

    @Test
    @DisplayName("Test addTodos() avec plusieurs tâches")
    void testAddMultipleTodosRealList() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", true);
        Todo todo3 = new Todo(3, "Task 3", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        todoRepo.addTodos(todo3);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(3);
        assertThat(todoRepo.getMyTodos()).containsExactly(todo1, todo2, todo3);
    }

    @Test
    @DisplayName("Test deleteTodos() supprime réellement de la liste")
    void testDeleteTodosRealList() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", false);
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);

        // When
        todoRepo.deleteTodos(todo1);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(1);
        assertThat(todoRepo.getMyTodos()).containsOnly(todo2);
        assertThat(todoRepo.getMyTodos()).doesNotContain(todo1);
    }

    @Test
    @DisplayName("Test deleteTodos() avec tâche inexistante ne change rien")
    void testDeleteNonExistentTodoRealList() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", false);
        todoRepo.addTodos(todo1);

        // When
        todoRepo.deleteTodos(todo2); // N'existe pas dans la liste

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(1);
        assertThat(todoRepo.getMyTodos()).containsOnly(todo1);
    }

    @Test
    @DisplayName("Test getMyTodos() retourne la liste correcte")
    void testGetMyTodosReturnsCorrectList() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", true);
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);

        // When
        List<Todo> result = todoRepo.getMyTodos();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isEqualTo(todo1);
        assertThat(result.get(1)).isEqualTo(todo2);
    }

    @Test
    @DisplayName("Test de modification de la liste reflétée dans le repo")
    void testListModificationReflectsInRepo() {
        // Given
        Todo todo = new Todo(1, "Task", false);
        todoRepo.addTodos(todo);

        // When
        List<Todo> list = todoRepo.getMyTodos();
        list.get(0).setName("Modified Task");

        // Then
        assertThat(todoRepo.getMyTodos().get(0).getName()).isEqualTo("Modified Task");
    }

    @Test
    @DisplayName("Test d'ajout de doublons")
    void testAddDuplicateTodos() {
        // Given
        Todo todo1 = new Todo(1, "Task", false);
        Todo todo2 = new Todo(1, "Task", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(2);
    }

    @Test
    @DisplayName("Test de suppression de tous les éléments")
    void testDeleteAllTodos() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", false);
        Todo todo3 = new Todo(3, "Task 3", false);
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        todoRepo.addTodos(todo3);

        // When
        todoRepo.deleteTodos(todo1);
        todoRepo.deleteTodos(todo2);
        todoRepo.deleteTodos(todo3);

        // Then
        assertThat(todoRepo.getMyTodos()).isEmpty();
    }

    @Test
    @DisplayName("Test d'ajout après suppression")
    void testAddAfterDelete() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", false);
        todoRepo.addTodos(todo1);
        todoRepo.deleteTodos(todo1);

        // When
        todoRepo.addTodos(todo2);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(1);
        assertThat(todoRepo.getMyTodos()).containsOnly(todo2);
    }

    @Test
    @DisplayName("Test avec grande quantité de tâches")
    void testWithLargeNumberOfTodos() {
        // Given & When
        for (int i = 0; i < 1000; i++) {
            todoRepo.addTodos(new Todo(i, "Task " + i, i % 2 == 0));
        }

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(1000);
    }

    @Test
    @DisplayName("Test de suppression en boucle")
    void testDeleteInLoop() {
        // Given
        List<Todo> todosToAdd = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Todo todo = new Todo(i, "Task " + i, false);
            todosToAdd.add(todo);
            todoRepo.addTodos(todo);
        }

        // When
        for (Todo todo : todosToAdd) {
            todoRepo.deleteTodos(todo);
        }

        // Then
        assertThat(todoRepo.getMyTodos()).isEmpty();
    }

    @Test
    @DisplayName("Test avec tâches ayant des IDs négatifs")
    void testWithNegativeIds() {
        // Given
        Todo todo1 = new Todo(-1, "Task -1", false);
        Todo todo2 = new Todo(-999, "Task -999", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(2);
        assertThat(todoRepo.getMyTodos()).contains(todo1, todo2);
    }

    @Test
    @DisplayName("Test avec tâches ayant des noms très longs")
    void testWithVeryLongNames() {
        // Given
        String longName = "A".repeat(10000);
        Todo todo = new Todo(1, longName, false);

        // When
        todoRepo.addTodos(todo);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(1);
        assertThat(todoRepo.getMyTodos().get(0).getName()).hasSize(10000);
    }

    @Test
    @DisplayName("Test avec tâches ayant des caractères spéciaux")
    void testWithSpecialCharacters() {
        // Given
        Todo todo1 = new Todo(1, "Task with émojis 🎉🔥", false);
        Todo todo2 = new Todo(2, "Task with <html>", false);
        Todo todo3 = new Todo(3, "Task with 'quotes'", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        todoRepo.addTodos(todo3);

        // Then
        assertThat(todoRepo.getMyTodos()).hasSize(3);
    }

    @Test
    @DisplayName("Test de l'ordre d'insertion")
    void testInsertionOrder() {
        // Given
        Todo todo1 = new Todo(1, "First", false);
        Todo todo2 = new Todo(2, "Second", false);
        Todo todo3 = new Todo(3, "Third", false);

        // When
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        todoRepo.addTodos(todo3);

        // Then
        List<Todo> todos = todoRepo.getMyTodos();
        assertThat(todos.get(0)).isEqualTo(todo1);
        assertThat(todos.get(1)).isEqualTo(todo2);
        assertThat(todos.get(2)).isEqualTo(todo3);
    }
}

// Made with Bob

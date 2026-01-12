package com.geekster.project.ToDo.Application;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le Service TodoService
 * Objectif de couverture: 85%
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du Service TodoService")
class TodoServiceTest {

    @Mock
    private TodoRepo todoRepo;

    @InjectMocks
    private TodoService todoService;

    private List<Todo> sampleTodos;

    @BeforeEach
    void setUp() {
        sampleTodos = new ArrayList<>();
        sampleTodos.add(new Todo(1, "Task 1", false));
        sampleTodos.add(new Todo(2, "Task 2", true));
        sampleTodos.add(new Todo(3, "Task 3", false));
        sampleTodos.add(new Todo(4, "Task 4", true));
    }

    @Test
    @DisplayName("Test getAllTodos() retourne toutes les tâches")
    void testGetAllTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        List<Todo> result = todoService.getAllTodos();

        // Then
        assertThat(result).hasSize(4);
        assertThat(result).isEqualTo(sampleTodos);
        verify(todoRepo, times(1)).getMyTodos();
    }

    @Test
    @DisplayName("Test getAllTodos() avec liste vide")
    void testGetAllTodosEmpty() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(new ArrayList<>());

        // When
        List<Todo> result = todoService.getAllTodos();

        // Then
        assertThat(result).isEmpty();
        verify(todoRepo, times(1)).getMyTodos();
    }

    @Test
    @DisplayName("Test getallDoneTodos() filtre les tâches terminées")
    void testGetAllDoneTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        List<Todo> result = todoService.getallDoneTodos();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(Todo::isTodoDoneStatus);
        assertThat(result).extracting(Todo::getTodoId).containsExactly(2, 4);
        verify(todoRepo, times(1)).getMyTodos();
    }

    @Test
    @DisplayName("Test getallDoneTodos() avec aucune tâche terminée")
    void testGetAllDoneTodosEmpty() {
        // Given
        List<Todo> allPending = Arrays.asList(
            new Todo(1, "Task 1", false),
            new Todo(2, "Task 2", false)
        );
        when(todoRepo.getMyTodos()).thenReturn(allPending);

        // When
        List<Todo> result = todoService.getallDoneTodos();

        // Then
        assertThat(result).isEmpty();
        verify(todoRepo, times(1)).getMyTodos();
    }

    @Test
    @DisplayName("Test getallDoneTodos() avec toutes les tâches terminées")
    void testGetAllDoneTodosAllDone() {
        // Given
        List<Todo> allDone = Arrays.asList(
            new Todo(1, "Task 1", true),
            new Todo(2, "Task 2", true)
        );
        when(todoRepo.getMyTodos()).thenReturn(allDone);

        // When
        List<Todo> result = todoService.getallDoneTodos();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(Todo::isTodoDoneStatus);
    }

    @Test
    @DisplayName("Test getAllNotDoneTodos() filtre les tâches en attente")
    void testGetAllNotDoneTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        List<Todo> result = todoService.getAllNotDoneTodos();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(todo -> !todo.isTodoDoneStatus());
        assertThat(result).extracting(Todo::getTodoId).containsExactly(1, 3);
        verify(todoRepo, times(1)).getMyTodos();
    }

    @Test
    @DisplayName("Test getAllNotDoneTodos() avec toutes les tâches terminées")
    void testGetAllNotDoneTodosEmpty() {
        // Given
        List<Todo> allDone = Arrays.asList(
            new Todo(1, "Task 1", true),
            new Todo(2, "Task 2", true)
        );
        when(todoRepo.getMyTodos()).thenReturn(allDone);

        // When
        List<Todo> result = todoService.getAllNotDoneTodos();

        // Then
        assertThat(result).isEmpty();
        verify(todoRepo, times(1)).getMyTodos();
    }

    @Test
    @DisplayName("Test getAllNotDoneTodos() avec aucune tâche terminée")
    void testGetAllNotDoneTodosAllPending() {
        // Given
        List<Todo> allPending = Arrays.asList(
            new Todo(1, "Task 1", false),
            new Todo(2, "Task 2", false)
        );
        when(todoRepo.getMyTodos()).thenReturn(allPending);

        // When
        List<Todo> result = todoService.getAllNotDoneTodos();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(todo -> !todo.isTodoDoneStatus());
    }

    @Test
    @DisplayName("Test addTodos() ajoute une tâche")
    void testAddTodos() {
        // Given
        Todo newTodo = new Todo(5, "New Task", false);

        // When
        String result = todoService.addTodos(newTodo);

        // Then
        assertThat(result).isEqualTo("New Todo Added");
        verify(todoRepo, times(1)).addTodos(newTodo);
    }

    @Test
    @DisplayName("Test addTodos() délègue au repository")
    void testAddTodosCallsRepo() {
        // Given
        Todo todo = new Todo(1, "Task", false);

        // When
        todoService.addTodos(todo);

        // Then
        verify(todoRepo, times(1)).addTodos(todo);
    }

    @Test
    @DisplayName("Test addTodos() avec null")
    void testAddTodosWithNull() {
        // When
        String result = todoService.addTodos(null);

        // Then
        assertThat(result).isEqualTo("New Todo Added");
        verify(todoRepo, times(1)).addTodos(null);
    }

    @Test
    @DisplayName("Test updateTodoStatus() avec succès")
    void testUpdateTodoStatusSuccess() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        String result = todoService.updateTodoStatus(1, true);

        // Then
        assertThat(result).isEqualTo("Status updated for id: 1");
        assertThat(sampleTodos.get(0).isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test updateTodoStatus() avec ID inexistant")
    void testUpdateTodoStatusNotFound() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        String result = todoService.updateTodoStatus(999, true);

        // Then
        assertThat(result).isEqualTo("Todo Id not Found");
    }

    @Test
    @DisplayName("Test updateTodoStatus() change à true")
    void testUpdateTodoStatusToTrue() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        todoService.updateTodoStatus(1, true);

        // Then
        assertThat(sampleTodos.get(0).isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test updateTodoStatus() change à false")
    void testUpdateTodoStatusToFalse() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        todoService.updateTodoStatus(2, false);

        // Then
        assertThat(sampleTodos.get(1).isTodoDoneStatus()).isFalse();
    }

    @Test
    @DisplayName("Test updateTodoStatus() avec null ID")
    void testUpdateTodoStatusWithNullId() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        String result = todoService.updateTodoStatus(null, true);

        // Then
        assertThat(result).isEqualTo("Todo Id not Found");
    }

    @Test
    @DisplayName("Test updateTodoStatus() multiple fois")
    void testUpdateTodoStatusMultipleTimes() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        todoService.updateTodoStatus(1, true);
        todoService.updateTodoStatus(1, false);
        todoService.updateTodoStatus(1, true);

        // Then
        assertThat(sampleTodos.get(0).isTodoDoneStatus()).isTrue();
    }

    @Test
    @DisplayName("Test removeTodo() avec succès")
    void testRemoveTodoSuccess() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        String result = todoService.removeTodo(1);

        // Then
        assertThat(result).isEqualTo("Todo deleted");
        verify(todoRepo, times(1)).deleteTodos(any(Todo.class));
    }

    @Test
    @DisplayName("Test removeTodo() avec ID inexistant")
    void testRemoveTodoNotFound() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        String result = todoService.removeTodo(999);

        // Then
        assertThat(result).isEqualTo("The Todo u want to delete does not exist");
        verify(todoRepo, never()).deleteTodos(any(Todo.class));
    }

    @Test
    @DisplayName("Test removeTodo() appelle delTodos()")
    void testRemoveTodoCallsDelTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        todoService.removeTodo(1);

        // Then
        verify(todoRepo, times(1)).deleteTodos(sampleTodos.get(0));
    }

    @Test
    @DisplayName("Test removeTodo() avec null ID")
    void testRemoveTodoWithNullId() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);

        // When
        String result = todoService.removeTodo(null);

        // Then
        assertThat(result).isEqualTo("The Todo u want to delete does not exist");
    }

    @Test
    @DisplayName("Test delTodos() méthode interne")
    void testDelTodos() {
        // Given
        Todo todo = new Todo(1, "Task", false);

        // When
        todoService.delTodos(todo);

        // Then
        verify(todoRepo, times(1)).deleteTodos(todo);
    }

    @Test
    @DisplayName("Test de la logique de filtrage done")
    void testFilteringLogicDone() {
        // Given
        List<Todo> mixedTodos = Arrays.asList(
            new Todo(1, "Task 1", true),
            new Todo(2, "Task 2", false),
            new Todo(3, "Task 3", true),
            new Todo(4, "Task 4", false),
            new Todo(5, "Task 5", true)
        );
        when(todoRepo.getMyTodos()).thenReturn(mixedTodos);

        // When
        List<Todo> doneTodos = todoService.getallDoneTodos();

        // Then
        assertThat(doneTodos).hasSize(3);
        assertThat(doneTodos).extracting(Todo::getTodoId).containsExactly(1, 3, 5);
    }

    @Test
    @DisplayName("Test de la logique de filtrage pending")
    void testFilteringLogicPending() {
        // Given
        List<Todo> mixedTodos = Arrays.asList(
            new Todo(1, "Task 1", true),
            new Todo(2, "Task 2", false),
            new Todo(3, "Task 3", true),
            new Todo(4, "Task 4", false),
            new Todo(5, "Task 5", true)
        );
        when(todoRepo.getMyTodos()).thenReturn(mixedTodos);

        // When
        List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

        // Then
        assertThat(pendingTodos).hasSize(2);
        assertThat(pendingTodos).extracting(Todo::getTodoId).containsExactly(2, 4);
    }

    @Test
    @DisplayName("Test avec une seule tâche")
    void testWithSingleTodo() {
        // Given
        List<Todo> singleTodo = Arrays.asList(new Todo(1, "Only Task", false));
        when(todoRepo.getMyTodos()).thenReturn(singleTodo);

        // When
        List<Todo> allTodos = todoService.getAllTodos();
        List<Todo> doneTodos = todoService.getallDoneTodos();
        List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

        // Then
        assertThat(allTodos).hasSize(1);
        assertThat(doneTodos).isEmpty();
        assertThat(pendingTodos).hasSize(1);
    }

    @Test
    @DisplayName("Test avec grande quantité de tâches")
    void testWithLargeNumberOfTodos() {
        // Given
        List<Todo> largeTodoList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            largeTodoList.add(new Todo(i, "Task " + i, i % 2 == 0));
        }
        when(todoRepo.getMyTodos()).thenReturn(largeTodoList);

        // When
        List<Todo> doneTodos = todoService.getallDoneTodos();
        List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

        // Then
        assertThat(doneTodos).hasSize(500);
        assertThat(pendingTodos).hasSize(500);
    }

    @Test
    @DisplayName("Test updateTodoStatus() avec ID négatif")
    void testUpdateTodoStatusWithNegativeId() {
        // Given
        List<Todo> todos = Arrays.asList(new Todo(-1, "Task", false));
        when(todoRepo.getMyTodos()).thenReturn(todos);

        // When
        String result = todoService.updateTodoStatus(-1, true);

        // Then
        assertThat(result).isEqualTo("Status updated for id: -1");
    }

    @Test
    @DisplayName("Test removeTodo() avec ID négatif")
    void testRemoveTodoWithNegativeId() {
        // Given
        List<Todo> todos = Arrays.asList(new Todo(-1, "Task", false));
        when(todoRepo.getMyTodos()).thenReturn(todos);

        // When
        String result = todoService.removeTodo(-1);

        // Then
        assertThat(result).isEqualTo("Todo deleted");
    }

    @Test
    @DisplayName("Test workflow complet: add, update, delete")
    void testCompleteWorkflow() {
        // Given
        Todo newTodo = new Todo(10, "New Task", false);
        List<Todo> todos = new ArrayList<>(sampleTodos);
        todos.add(newTodo);
        when(todoRepo.getMyTodos()).thenReturn(todos);

        // When & Then
        // 1. Add
        String addResult = todoService.addTodos(newTodo);
        assertThat(addResult).isEqualTo("New Todo Added");

        // 2. Update
        String updateResult = todoService.updateTodoStatus(10, true);
        assertThat(updateResult).contains("Status updated");

        // 3. Delete
        String deleteResult = todoService.removeTodo(10);
        assertThat(deleteResult).isEqualTo("Todo deleted");
    }

    @Test
    @DisplayName("Test avec tâches ayant des noms identiques")
    void testWithIdenticalNames() {
        // Given
        List<Todo> identicalNames = Arrays.asList(
            new Todo(1, "Same Name", false),
            new Todo(2, "Same Name", true),
            new Todo(3, "Same Name", false)
        );
        when(todoRepo.getMyTodos()).thenReturn(identicalNames);

        // When
        List<Todo> allTodos = todoService.getAllTodos();

        // Then
        assertThat(allTodos).hasSize(3);
        assertThat(allTodos).extracting(Todo::getName).containsOnly("Same Name");
    }

    @Test
    @DisplayName("Test updateTodoStatus() ne modifie que la tâche ciblée")
    void testUpdateTodoStatusOnlyTargetedTodo() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(sampleTodos);
        boolean originalStatus2 = sampleTodos.get(1).isTodoDoneStatus();
        boolean originalStatus3 = sampleTodos.get(2).isTodoDoneStatus();

        // When
        todoService.updateTodoStatus(1, true);

        // Then
        assertThat(sampleTodos.get(0).isTodoDoneStatus()).isTrue();
        assertThat(sampleTodos.get(1).isTodoDoneStatus()).isEqualTo(originalStatus2);
        assertThat(sampleTodos.get(2).isTodoDoneStatus()).isEqualTo(originalStatus3);
    }

    @Test
    @DisplayName("Test avec liste contenant des nulls")
    void testWithNullsInList() {
        // Given
        List<Todo> todosWithNull = new ArrayList<>();
        todosWithNull.add(new Todo(1, "Task 1", false));
        todosWithNull.add(null);
        todosWithNull.add(new Todo(2, "Task 2", true));
        when(todoRepo.getMyTodos()).thenReturn(todosWithNull);

        // When & Then - Should handle gracefully
        List<Todo> allTodos = todoService.getAllTodos();
        assertThat(allTodos).hasSize(3);
    }

    @Test
    @DisplayName("Test performance de filtrage")
    void testFilteringPerformance() {
        // Given
        List<Todo> largeTodoList = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            largeTodoList.add(new Todo(i, "Task " + i, i % 3 == 0));
        }
        when(todoRepo.getMyTodos()).thenReturn(largeTodoList);

        // When
        long startTime = System.currentTimeMillis();
        List<Todo> doneTodos = todoService.getallDoneTodos();
        long endTime = System.currentTimeMillis();

        // Then
        assertThat(endTime - startTime).isLessThan(100); // Should be fast
        assertThat(doneTodos.size()).isGreaterThan(0);
    }
}

// Made with Bob

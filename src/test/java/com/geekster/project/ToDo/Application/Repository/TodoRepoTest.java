package com.geekster.project.ToDo.Application.Repository;

import com.geekster.project.ToDo.Application.Entity.Todo;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive unit tests for TodoRepo repository.
 * Tests cover CRUD operations, edge cases, and boundary conditions.
 */
@QuarkusTest
@DisplayName("TodoRepo Repository Tests")
class TodoRepoTest {

    @Inject
    TodoRepo todoRepo;

    @BeforeEach
    void setUp() {
        // Clear the list before each test
        List<Todo> todos = todoRepo.getMyTodos();
        todos.clear();
    }

    @Nested
    @DisplayName("Get Todos Tests")
    class GetTodosTests {

        @Test
        @DisplayName("Should return empty list initially")
        void shouldReturnEmptyListInitially() {
            // When
            List<Todo> todos = todoRepo.getMyTodos();

            // Then
            assertThat(todos).isEmpty();
        }

        @Test
        @DisplayName("Should return all todos")
        void shouldReturnAllTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);

            // When
            List<Todo> todos = todoRepo.getMyTodos();

            // Then
            assertThat(todos)
                    .hasSize(2)
                    .containsExactly(todo1, todo2);
        }

        @Test
        @DisplayName("Should return same list reference")
        void shouldReturnSameListReference() {
            // When
            List<Todo> todos1 = todoRepo.getMyTodos();
            List<Todo> todos2 = todoRepo.getMyTodos();

            // Then
            assertThat(todos1).isSameAs(todos2);
        }
    }

    @Nested
    @DisplayName("Add Todos Tests")
    class AddTodosTests {

        @Test
        @DisplayName("Should add single todo")
        void shouldAddSingleTodo() {
            // Given
            Todo todo = new Todo(1, "Test Task", false);

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo);
        }

        @Test
        @DisplayName("Should add multiple todos")
        void shouldAddMultipleTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            Todo todo3 = new Todo(3, "Task 3", false);

            // When
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.addTodos(todo3);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(3)
                    .containsExactly(todo1, todo2, todo3);
        }

        @Test
        @DisplayName("Should maintain insertion order")
        void shouldMaintainInsertionOrder() {
            // Given
            Todo todo1 = new Todo(3, "Task 3", false);
            Todo todo2 = new Todo(1, "Task 1", true);
            Todo todo3 = new Todo(2, "Task 2", false);

            // When
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.addTodos(todo3);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).containsExactly(todo1, todo2, todo3);
        }

        @Test
        @DisplayName("Should add todo with null name")
        void shouldAddTodoWithNullName() {
            // Given
            Todo todo = new Todo(1, null, false);

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo);
        }

        @Test
        @DisplayName("Should add todo with empty name")
        void shouldAddTodoWithEmptyName() {
            // Given
            Todo todo = new Todo(1, "", false);

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo);
        }

        @Test
        @DisplayName("Should add duplicate todos")
        void shouldAddDuplicateTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task", false);
            Todo todo2 = new Todo(1, "Task", false);

            // When
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).hasSize(2);
        }

        @Test
        @DisplayName("Should add todo with special characters")
        void shouldAddTodoWithSpecialCharacters() {
            // Given
            Todo todo = new Todo(1, "Test @#$%^&*() 日本語 🎉", false);

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo);
        }

        @Test
        @DisplayName("Should add todo with very long name")
        void shouldAddTodoWithVeryLongName() {
            // Given
            String longName = "A".repeat(10000);
            Todo todo = new Todo(1, longName, false);

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .first()
                    .extracting(Todo::getName)
                    .asString()
                    .hasSize(10000);
        }
    }

    @Nested
    @DisplayName("Delete Todos Tests")
    class DeleteTodosTests {

        @Test
        @DisplayName("Should delete existing todo")
        void shouldDeleteExistingTodo() {
            // Given
            Todo todo = new Todo(1, "Test Task", false);
            todoRepo.addTodos(todo);

            // When
            todoRepo.deleteTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).isEmpty();
        }

        @Test
        @DisplayName("Should delete specific todo from multiple")
        void shouldDeleteSpecificTodoFromMultiple() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            Todo todo3 = new Todo(3, "Task 3", false);
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.addTodos(todo3);

            // When
            todoRepo.deleteTodos(todo2);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(2)
                    .containsExactly(todo1, todo3)
                    .doesNotContain(todo2);
        }

        @Test
        @DisplayName("Should handle deleting non-existent todo")
        void shouldHandleDeletingNonExistentTodo() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            todoRepo.addTodos(todo1);

            // When
            todoRepo.deleteTodos(todo2);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo1);
        }

        @Test
        @DisplayName("Should delete first occurrence of duplicate todos")
        void shouldDeleteFirstOccurrenceOfDuplicateTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task", false);
            Todo todo2 = new Todo(1, "Task", false);
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);

            // When
            todoRepo.deleteTodos(todo1);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).hasSize(1);
        }

        @Test
        @DisplayName("Should handle deleting from empty list")
        void shouldHandleDeletingFromEmptyList() {
            // Given
            Todo todo = new Todo(1, "Task", false);

            // When
            todoRepo.deleteTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).isEmpty();
        }

        @Test
        @DisplayName("Should delete all todos one by one")
        void shouldDeleteAllTodosOneByOne() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            Todo todo3 = new Todo(3, "Task 3", false);
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.addTodos(todo3);

            // When
            todoRepo.deleteTodos(todo1);
            todoRepo.deleteTodos(todo2);
            todoRepo.deleteTodos(todo3);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).isEmpty();
        }
    }

    @Nested
    @DisplayName("Edge Cases and Boundary Conditions")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle adding and deleting same todo multiple times")
        void shouldHandleAddingAndDeletingSameTodoMultipleTimes() {
            // Given
            Todo todo = new Todo(1, "Task", false);

            // When & Then
            todoRepo.addTodos(todo);
            assertThat(todoRepo.getMyTodos()).hasSize(1);

            todoRepo.deleteTodos(todo);
            assertThat(todoRepo.getMyTodos()).isEmpty();

            todoRepo.addTodos(todo);
            assertThat(todoRepo.getMyTodos()).hasSize(1);

            todoRepo.deleteTodos(todo);
            assertThat(todoRepo.getMyTodos()).isEmpty();
        }

        @Test
        @DisplayName("Should handle large number of todos")
        void shouldHandleLargeNumberOfTodos() {
            // Given
            int count = 1000;

            // When
            for (int i = 0; i < count; i++) {
                todoRepo.addTodos(new Todo(i, "Task " + i, i % 2 == 0));
            }

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).hasSize(count);
        }

        @Test
        @DisplayName("Should handle todos with extreme ID values")
        void shouldHandleTodosWithExtremeIdValues() {
            // Given
            Todo todoMax = new Todo(Integer.MAX_VALUE, "Max ID", false);
            Todo todoMin = new Todo(Integer.MIN_VALUE, "Min ID", true);
            Todo todoZero = new Todo(0, "Zero ID", false);

            // When
            todoRepo.addTodos(todoMax);
            todoRepo.addTodos(todoMin);
            todoRepo.addTodos(todoZero);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(3)
                    .containsExactly(todoMax, todoMin, todoZero);
        }

        @Test
        @DisplayName("Should maintain list state after operations")
        void shouldMaintainListStateAfterOperations() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);

            // When
            todoRepo.addTodos(todo1);
            List<Todo> todosAfterAdd1 = todoRepo.getMyTodos();
            
            todoRepo.addTodos(todo2);
            List<Todo> todosAfterAdd2 = todoRepo.getMyTodos();
            
            todoRepo.deleteTodos(todo1);
            List<Todo> todosAfterDelete = todoRepo.getMyTodos();

            // Then
            assertThat(todosAfterAdd1).hasSize(1);
            assertThat(todosAfterAdd2).hasSize(2);
            assertThat(todosAfterDelete).hasSize(1).containsOnly(todo2);
        }

        @Test
        @DisplayName("Should handle concurrent-like operations")
        void shouldHandleConcurrentLikeOperations() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            Todo todo3 = new Todo(3, "Task 3", false);

            // When - Interleaved operations
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.deleteTodos(todo1);
            todoRepo.addTodos(todo3);
            todoRepo.deleteTodos(todo2);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .containsOnly(todo3);
        }
    }

    @Nested
    @DisplayName("Integration with Todo Entity")
    class IntegrationTests {

        @Test
        @DisplayName("Should preserve todo properties after add and retrieve")
        void shouldPreserveTodoPropertiesAfterAddAndRetrieve() {
            // Given
            Todo original = new Todo(42, "Important Task", true);

            // When
            todoRepo.addTodos(original);
            Todo retrieved = todoRepo.getMyTodos().get(0);

            // Then
            assertThat(retrieved)
                    .isEqualTo(original)
                    .extracting(Todo::getTodoId, Todo::getName, Todo::isTodoDoneStatus)
                    .containsExactly(42, "Important Task", true);
        }

        @Test
        @DisplayName("Should handle todo status changes")
        void shouldHandleTodoStatusChanges() {
            // Given
            Todo todo = new Todo(1, "Task", false);
            todoRepo.addTodos(todo);

            // When
            todo.setTodoDoneStatus(true);

            // Then
            Todo retrieved = todoRepo.getMyTodos().get(0);
            assertThat(retrieved.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should handle todo name changes")
        void shouldHandleTodoNameChanges() {
            // Given
            Todo todo = new Todo(1, "Original Name", false);
            todoRepo.addTodos(todo);

            // When
            todo.setName("Updated Name");

            // Then
            Todo retrieved = todoRepo.getMyTodos().get(0);
            assertThat(retrieved.getName()).isEqualTo("Updated Name");
        }
    }
}

// Made with Bob
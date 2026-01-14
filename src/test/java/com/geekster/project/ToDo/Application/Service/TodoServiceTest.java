package com.geekster.project.ToDo.Application.Service;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for TodoService.
 * Tests cover all business logic, edge cases, and error handling.
 * Uses Mockito for mocking dependencies.
 */
@QuarkusTest
@DisplayName("TodoService Tests")
class TodoServiceTest {

    @Inject
    TodoService todoService;

    @InjectMock
    TodoRepo todoRepo;

    private List<Todo> mockTodoList;

    @BeforeEach
    void setUp() {
        mockTodoList = new ArrayList<>();
        when(todoRepo.getMyTodos()).thenReturn(mockTodoList);
    }

    @Nested
    @DisplayName("Get All Todos Tests")
    class GetAllTodosTests {

        @Test
        @DisplayName("Should return empty list when no todos exist")
        void shouldReturnEmptyListWhenNoTodosExist() {
            // When
            List<Todo> result = todoService.getAllTodos();

            // Then
            assertThat(result).isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return all todos")
        void shouldReturnAllTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);
            mockTodoList.addAll(Arrays.asList(todo1, todo2));

            // When
            List<Todo> result = todoService.getAllTodos();

            // Then
            assertThat(result)
                    .hasSize(2)
                    .containsExactly(todo1, todo2);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return list with mixed status todos")
        void shouldReturnListWithMixedStatusTodos() {
            // Given
            Todo done1 = new Todo(1, "Done 1", true);
            Todo pending1 = new Todo(2, "Pending 1", false);
            Todo done2 = new Todo(3, "Done 2", true);
            Todo pending2 = new Todo(4, "Pending 2", false);
            mockTodoList.addAll(Arrays.asList(done1, pending1, done2, pending2));

            // When
            List<Todo> result = todoService.getAllTodos();

            // Then
            assertThat(result).hasSize(4);
            verify(todoRepo, times(1)).getMyTodos();
        }
    }

    @Nested
    @DisplayName("Get Done Todos Tests")
    class GetDoneTodosTests {

        @Test
        @DisplayName("Should return empty list when no done todos exist")
        void shouldReturnEmptyListWhenNoDoneTodosExist() {
            // Given
            mockTodoList.add(new Todo(1, "Pending", false));

            // When
            List<Todo> result = todoService.getallDoneTodos();

            // Then
            assertThat(result).isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return only done todos")
        void shouldReturnOnlyDoneTodos() {
            // Given
            Todo done1 = new Todo(1, "Done 1", true);
            Todo pending = new Todo(2, "Pending", false);
            Todo done2 = new Todo(3, "Done 2", true);
            mockTodoList.addAll(Arrays.asList(done1, pending, done2));

            // When
            List<Todo> result = todoService.getallDoneTodos();

            // Then
            assertThat(result)
                    .hasSize(2)
                    .containsExactly(done1, done2);
            assertThat(result).allMatch(Todo::isTodoDoneStatus);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return all todos when all are done")
        void shouldReturnAllTodosWhenAllAreDone() {
            // Given
            Todo done1 = new Todo(1, "Done 1", true);
            Todo done2 = new Todo(2, "Done 2", true);
            mockTodoList.addAll(Arrays.asList(done1, done2));

            // When
            List<Todo> result = todoService.getallDoneTodos();

            // Then
            assertThat(result)
                    .hasSize(2)
                    .containsExactly(done1, done2);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should handle large number of done todos")
        void shouldHandleLargeNumberOfDoneTodos() {
            // Given
            for (int i = 0; i < 100; i++) {
                mockTodoList.add(new Todo(i, "Task " + i, i % 2 == 0));
            }

            // When
            List<Todo> result = todoService.getallDoneTodos();

            // Then
            assertThat(result).hasSize(50);
            verify(todoRepo, times(1)).getMyTodos();
        }
    }

    @Nested
    @DisplayName("Get Not Done Todos Tests")
    class GetNotDoneTodosTests {

        @Test
        @DisplayName("Should return empty list when no pending todos exist")
        void shouldReturnEmptyListWhenNoPendingTodosExist() {
            // Given
            mockTodoList.add(new Todo(1, "Done", true));

            // When
            List<Todo> result = todoService.getAllNotDoneTodos();

            // Then
            assertThat(result).isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return only pending todos")
        void shouldReturnOnlyPendingTodos() {
            // Given
            Todo pending1 = new Todo(1, "Pending 1", false);
            Todo done = new Todo(2, "Done", true);
            Todo pending2 = new Todo(3, "Pending 2", false);
            mockTodoList.addAll(Arrays.asList(pending1, done, pending2));

            // When
            List<Todo> result = todoService.getAllNotDoneTodos();

            // Then
            assertThat(result)
                    .hasSize(2)
                    .containsExactly(pending1, pending2);
            assertThat(result).noneMatch(Todo::isTodoDoneStatus);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return all todos when all are pending")
        void shouldReturnAllTodosWhenAllArePending() {
            // Given
            Todo pending1 = new Todo(1, "Pending 1", false);
            Todo pending2 = new Todo(2, "Pending 2", false);
            mockTodoList.addAll(Arrays.asList(pending1, pending2));

            // When
            List<Todo> result = todoService.getAllNotDoneTodos();

            // Then
            assertThat(result)
                    .hasSize(2)
                    .containsExactly(pending1, pending2);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should handle large number of pending todos")
        void shouldHandleLargeNumberOfPendingTodos() {
            // Given
            for (int i = 0; i < 100; i++) {
                mockTodoList.add(new Todo(i, "Task " + i, i % 2 == 1));
            }

            // When
            List<Todo> result = todoService.getAllNotDoneTodos();

            // Then
            assertThat(result).hasSize(50);
            verify(todoRepo, times(1)).getMyTodos();
        }
    }

    @Nested
    @DisplayName("Add Todos Tests")
    class AddTodosTests {

        @Test
        @DisplayName("Should add todo successfully")
        void shouldAddTodoSuccessfully() {
            // Given
            Todo todo = new Todo(1, "New Task", false);

            // When
            String result = todoService.addTodos(todo);

            // Then
            assertThat(result).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(todo);
        }

        @Test
        @DisplayName("Should add todo with null name")
        void shouldAddTodoWithNullName() {
            // Given
            Todo todo = new Todo(1, null, false);

            // When
            String result = todoService.addTodos(todo);

            // Then
            assertThat(result).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(todo);
        }

        @Test
        @DisplayName("Should add todo with empty name")
        void shouldAddTodoWithEmptyName() {
            // Given
            Todo todo = new Todo(1, "", false);

            // When
            String result = todoService.addTodos(todo);

            // Then
            assertThat(result).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(todo);
        }

        @Test
        @DisplayName("Should add multiple todos")
        void shouldAddMultipleTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);

            // When
            String result1 = todoService.addTodos(todo1);
            String result2 = todoService.addTodos(todo2);

            // Then
            assertThat(result1).isEqualTo("New Todo Added");
            assertThat(result2).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(todo1);
            verify(todoRepo, times(1)).addTodos(todo2);
        }

        @Test
        @DisplayName("Should capture added todo")
        void shouldCaptureAddedTodo() {
            // Given
            Todo todo = new Todo(42, "Important Task", true);
            ArgumentCaptor<Todo> todoCaptor = ArgumentCaptor.forClass(Todo.class);

            // When
            todoService.addTodos(todo);

            // Then
            verify(todoRepo).addTodos(todoCaptor.capture());
            Todo capturedTodo = todoCaptor.getValue();
            assertThat(capturedTodo)
                    .isEqualTo(todo)
                    .extracting(Todo::getTodoId, Todo::getName, Todo::isTodoDoneStatus)
                    .containsExactly(42, "Important Task", true);
        }
    }

    @Nested
    @DisplayName("Delete Todos Tests")
    class DeleteTodosTests {

        @Test
        @DisplayName("Should delete todo successfully")
        void shouldDeleteTodoSuccessfully() {
            // Given
            Todo todo = new Todo(1, "Task", false);

            // When
            todoService.delTodos(todo);

            // Then
            verify(todoRepo, times(1)).deleteTodos(todo);
        }

        @Test
        @DisplayName("Should delete multiple todos")
        void shouldDeleteMultipleTodos() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", true);

            // When
            todoService.delTodos(todo1);
            todoService.delTodos(todo2);

            // Then
            verify(todoRepo, times(1)).deleteTodos(todo1);
            verify(todoRepo, times(1)).deleteTodos(todo2);
        }

        @Test
        @DisplayName("Should capture deleted todo")
        void shouldCaptureDeletedTodo() {
            // Given
            Todo todo = new Todo(42, "Task to delete", false);
            ArgumentCaptor<Todo> todoCaptor = ArgumentCaptor.forClass(Todo.class);

            // When
            todoService.delTodos(todo);

            // Then
            verify(todoRepo).deleteTodos(todoCaptor.capture());
            assertThat(todoCaptor.getValue()).isEqualTo(todo);
        }
    }

    @Nested
    @DisplayName("Update Todo Status Tests")
    class UpdateTodoStatusTests {

        @Test
        @DisplayName("Should update status successfully")
        void shouldUpdateStatusSuccessfully() {
            // Given
            Todo todo = new Todo(1, "Task", false);
            mockTodoList.add(todo);

            // When
            String result = todoService.updateTodoStatus(1, true);

            // Then
            assertThat(result).isEqualTo("Status updated for id: 1");
            assertThat(todo.isTodoDoneStatus()).isTrue();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return not found for non-existent id")
        void shouldReturnNotFoundForNonExistentId() {
            // Given
            mockTodoList.add(new Todo(1, "Task", false));

            // When
            String result = todoService.updateTodoStatus(999, true);

            // Then
            assertThat(result).isEqualTo("Todo Id not Found");
            verify(todoRepo, times(1)).getMyTodos();
        }

        @ParameterizedTest
        @CsvSource({
            "1, true, true",
            "1, false, false",
            "2, true, true",
            "2, false, false"
        })
        @DisplayName("Should update status to various values")
        void shouldUpdateStatusToVariousValues(Integer id, boolean newStatus, boolean expectedStatus) {
            // Given
            Todo todo = new Todo(id, "Task", !newStatus);
            mockTodoList.add(todo);

            // When
            String result = todoService.updateTodoStatus(id, newStatus);

            // Then
            assertThat(result).contains("Status updated");
            assertThat(todo.isTodoDoneStatus()).isEqualTo(expectedStatus);
        }

        @Test
        @DisplayName("Should update first matching todo when duplicates exist")
        void shouldUpdateFirstMatchingTodoWhenDuplicatesExist() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(1, "Task 2", false);
            mockTodoList.addAll(Arrays.asList(todo1, todo2));

            // When
            String result = todoService.updateTodoStatus(1, true);

            // Then
            assertThat(result).contains("Status updated");
            assertThat(todo1.isTodoDoneStatus()).isTrue();
            assertThat(todo2.isTodoDoneStatus()).isFalse();
        }

        @Test
        @DisplayName("Should handle empty list")
        void shouldHandleEmptyList() {
            // When
            String result = todoService.updateTodoStatus(1, true);

            // Then
            assertThat(result).isEqualTo("Todo Id not Found");
            verify(todoRepo, times(1)).getMyTodos();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MAX_VALUE, Integer.MIN_VALUE})
        @DisplayName("Should handle edge case IDs")
        void shouldHandleEdgeCaseIds(Integer id) {
            // Given
            Todo todo = new Todo(id, "Task", false);
            mockTodoList.add(todo);

            // When
            String result = todoService.updateTodoStatus(id, true);

            // Then
            assertThat(result).contains("Status updated");
            assertThat(todo.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should handle null ID in list")
        void shouldHandleNullIdInList() {
            // Given
            Todo todo = new Todo(null, "Task", false);
            mockTodoList.add(todo);

            // When
            String result = todoService.updateTodoStatus(1, true);

            // Then
            assertThat(result).isEqualTo("Todo Id not Found");
        }
    }

    @Nested
    @DisplayName("Remove Todo Tests")
    class RemoveTodoTests {

        @Test
        @DisplayName("Should remove todo successfully")
        void shouldRemoveTodoSuccessfully() {
            // Given
            Todo todo = new Todo(1, "Task", false);
            mockTodoList.add(todo);

            // When
            String result = todoService.removeTodo(1);

            // Then
            assertThat(result).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).getMyTodos();
            verify(todoRepo, times(1)).deleteTodos(todo);
        }

        @Test
        @DisplayName("Should return error for non-existent todo")
        void shouldReturnErrorForNonExistentTodo() {
            // Given
            mockTodoList.add(new Todo(1, "Task", false));

            // When
            String result = todoService.removeTodo(999);

            // Then
            assertThat(result).isEqualTo("The Todo u want to delete does not exist");
            verify(todoRepo, times(1)).getMyTodos();
            verify(todoRepo, never()).deleteTodos(any());
        }

        @Test
        @DisplayName("Should remove first matching todo when duplicates exist")
        void shouldRemoveFirstMatchingTodoWhenDuplicatesExist() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(1, "Task 2", false);
            mockTodoList.addAll(Arrays.asList(todo1, todo2));

            // When
            String result = todoService.removeTodo(1);

            // Then
            assertThat(result).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).deleteTodos(todo1);
        }

        @Test
        @DisplayName("Should handle empty list")
        void shouldHandleEmptyList() {
            // When
            String result = todoService.removeTodo(1);

            // Then
            assertThat(result).isEqualTo("The Todo u want to delete does not exist");
            verify(todoRepo, times(1)).getMyTodos();
            verify(todoRepo, never()).deleteTodos(any());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, 100, Integer.MAX_VALUE, Integer.MIN_VALUE})
        @DisplayName("Should handle various ID values")
        void shouldHandleVariousIdValues(Integer id) {
            // Given
            Todo todo = new Todo(id, "Task", false);
            mockTodoList.add(todo);

            // When
            String result = todoService.removeTodo(id);

            // Then
            assertThat(result).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).deleteTodos(todo);
        }

        @Test
        @DisplayName("Should handle null ID in list")
        void shouldHandleNullIdInList() {
            // Given
            Todo todo = new Todo(null, "Task", false);
            mockTodoList.add(todo);

            // When
            String result = todoService.removeTodo(1);

            // Then
            assertThat(result).isEqualTo("The Todo u want to delete does not exist");
            verify(todoRepo, never()).deleteTodos(any());
        }
    }

    @Nested
    @DisplayName("Edge Cases and Integration Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle operations on large dataset")
        void shouldHandleOperationsOnLargeDataset() {
            // Given
            for (int i = 0; i < 1000; i++) {
                mockTodoList.add(new Todo(i, "Task " + i, i % 2 == 0));
            }

            // When
            List<Todo> allTodos = todoService.getAllTodos();
            List<Todo> doneTodos = todoService.getallDoneTodos();
            List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

            // Then
            assertThat(allTodos).hasSize(1000);
            assertThat(doneTodos).hasSize(500);
            assertThat(pendingTodos).hasSize(500);
        }

        @Test
        @DisplayName("Should maintain data consistency across operations")
        void shouldMaintainDataConsistencyAcrossOperations() {
            // Given
            Todo todo = new Todo(1, "Task", false);
            mockTodoList.add(todo);

            // When
            todoService.updateTodoStatus(1, true);
            List<Todo> doneTodos = todoService.getallDoneTodos();
            List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

            // Then
            assertThat(doneTodos).hasSize(1).contains(todo);
            assertThat(pendingTodos).isEmpty();
        }

        @Test
        @DisplayName("Should handle sequential operations correctly")
        void shouldHandleSequentialOperationsCorrectly() {
            // Given
            Todo todo1 = new Todo(1, "Task 1", false);
            Todo todo2 = new Todo(2, "Task 2", false);

            // When
            todoService.addTodos(todo1);
            mockTodoList.add(todo1);
            
            todoService.addTodos(todo2);
            mockTodoList.add(todo2);
            
            todoService.updateTodoStatus(1, true);
            String removeResult = todoService.removeTodo(2);

            // Then
            assertThat(removeResult).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).addTodos(todo1);
            verify(todoRepo, times(1)).addTodos(todo2);
            verify(todoRepo, times(1)).deleteTodos(todo2);
        }
    }
}

// Made with Bob
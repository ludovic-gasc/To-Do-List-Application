package com.geekster.project.ToDo.Application.unit.service;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import com.geekster.project.ToDo.Application.fixtures.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TodoService business logic.
 * Tests service methods in isolation with mocked dependencies.
 * Target Coverage: 90% line coverage
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService Unit Tests")
class TodoServiceTest {

    @Mock
    private TodoRepo todoRepo;

    @InjectMocks
    private TodoService todoService;

    @Nested
    @DisplayName("getAllTodos() Tests")
    class GetAllTodosTests {

        @Test
        @DisplayName("Should return all todos from repository")
        void getAllTodos_WhenTodosExist_ShouldReturnAllTodos() {
            // Given
            List<Todo> expectedTodos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(expectedTodos);

            // When
            List<Todo> actualTodos = todoService.getAllTodos();

            // Then
            assertThat(actualTodos)
                    .isNotNull()
                    .hasSize(3)
                    .isEqualTo(expectedTodos);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return empty list when no todos exist")
        void getAllTodos_WhenNoTodosExist_ShouldReturnEmptyList() {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoRepo.getMyTodos()).thenReturn(emptyList);

            // When
            List<Todo> actualTodos = todoService.getAllTodos();

            // Then
            assertThat(actualTodos)
                    .isNotNull()
                    .isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return same list instance from repository")
        void getAllTodos_ShouldReturnSameListInstance() {
            // Given
            List<Todo> expectedTodos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(expectedTodos);

            // When
            List<Todo> actualTodos = todoService.getAllTodos();

            // Then
            assertThat(actualTodos).isSameAs(expectedTodos);
            verify(todoRepo, times(1)).getMyTodos();
        }
    }

    @Nested
    @DisplayName("getallDoneTodos() Tests")
    class GetAllDoneTodosTests {

        @Test
        @DisplayName("Should return only completed todos")
        void getallDoneTodos_WithMixedStatuses_ShouldReturnOnlyCompletedTodos() {
            // Given
            List<Todo> mixedTodos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(mixedTodos);

            // When
            List<Todo> doneTodos = todoService.getallDoneTodos();

            // Then
            assertThat(doneTodos)
                    .isNotNull()
                    .hasSize(1)
                    .allMatch(Todo::isTodoDoneStatus);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return empty list when no completed todos exist")
        void getallDoneTodos_WhenNoCompletedTodos_ShouldReturnEmptyList() {
            // Given
            List<Todo> pendingTodos = TestFixtures.createPendingTodos();
            when(todoRepo.getMyTodos()).thenReturn(pendingTodos);

            // When
            List<Todo> doneTodos = todoService.getallDoneTodos();

            // Then
            assertThat(doneTodos)
                    .isNotNull()
                    .isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return all todos when all are completed")
        void getallDoneTodos_WhenAllTodosCompleted_ShouldReturnAllTodos() {
            // Given
            List<Todo> completedTodos = TestFixtures.createCompletedTodos();
            when(todoRepo.getMyTodos()).thenReturn(completedTodos);

            // When
            List<Todo> doneTodos = todoService.getallDoneTodos();

            // Then
            assertThat(doneTodos)
                    .isNotNull()
                    .hasSize(3)
                    .allMatch(Todo::isTodoDoneStatus);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return empty list when todo list is empty")
        void getallDoneTodos_WhenTodoListEmpty_ShouldReturnEmptyList() {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoRepo.getMyTodos()).thenReturn(emptyList);

            // When
            List<Todo> doneTodos = todoService.getallDoneTodos();

            // Then
            assertThat(doneTodos)
                    .isNotNull()
                    .isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }
    }

    @Nested
    @DisplayName("getAllNotDoneTodos() Tests")
    class GetAllNotDoneTodosTests {

        @Test
        @DisplayName("Should return only pending todos")
        void getAllNotDoneTodos_WithMixedStatuses_ShouldReturnOnlyPendingTodos() {
            // Given
            List<Todo> mixedTodos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(mixedTodos);

            // When
            List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

            // Then
            assertThat(pendingTodos)
                    .isNotNull()
                    .hasSize(2)
                    .noneMatch(Todo::isTodoDoneStatus);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return empty list when all todos are completed")
        void getAllNotDoneTodos_WhenAllTodosCompleted_ShouldReturnEmptyList() {
            // Given
            List<Todo> completedTodos = TestFixtures.createCompletedTodos();
            when(todoRepo.getMyTodos()).thenReturn(completedTodos);

            // When
            List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

            // Then
            assertThat(pendingTodos)
                    .isNotNull()
                    .isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return all todos when all are pending")
        void getAllNotDoneTodos_WhenAllTodosPending_ShouldReturnAllTodos() {
            // Given
            List<Todo> pendingTodos = TestFixtures.createPendingTodos();
            when(todoRepo.getMyTodos()).thenReturn(pendingTodos);

            // When
            List<Todo> notDoneTodos = todoService.getAllNotDoneTodos();

            // Then
            assertThat(notDoneTodos)
                    .isNotNull()
                    .hasSize(3)
                    .noneMatch(Todo::isTodoDoneStatus);
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return empty list when todo list is empty")
        void getAllNotDoneTodos_WhenTodoListEmpty_ShouldReturnEmptyList() {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoRepo.getMyTodos()).thenReturn(emptyList);

            // When
            List<Todo> pendingTodos = todoService.getAllNotDoneTodos();

            // Then
            assertThat(pendingTodos)
                    .isNotNull()
                    .isEmpty();
            verify(todoRepo, times(1)).getMyTodos();
        }
    }

    @Nested
    @DisplayName("addTodos() Tests")
    class AddTodosTests {

        @Test
        @DisplayName("Should successfully add valid todo and return success message")
        void addTodos_WithValidTodo_ShouldReturnSuccessMessage() {
            // Given
            Todo newTodo = TestFixtures.createSinglePendingTodo();
            doNothing().when(todoRepo).addTodos(newTodo);

            // When
            String result = todoService.addTodos(newTodo);

            // Then
            assertThat(result).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(newTodo);
        }

        @Test
        @DisplayName("Should add completed todo successfully")
        void addTodos_WithCompletedTodo_ShouldAddSuccessfully() {
            // Given
            Todo completedTodo = TestFixtures.createSingleCompletedTodo();
            doNothing().when(todoRepo).addTodos(completedTodo);

            // When
            String result = todoService.addTodos(completedTodo);

            // Then
            assertThat(result).isEqualTo("New Todo Added");
            verify(todoRepo, times(1)).addTodos(completedTodo);
        }

        @Test
        @DisplayName("Should call repository add method exactly once")
        void addTodos_ShouldCallRepositoryOnce() {
            // Given
            Todo newTodo = TestFixtures.createSinglePendingTodo();
            doNothing().when(todoRepo).addTodos(newTodo);

            // When
            todoService.addTodos(newTodo);

            // Then
            verify(todoRepo, times(1)).addTodos(newTodo);
            verifyNoMoreInteractions(todoRepo);
        }
    }

    @Nested
    @DisplayName("updateTodoStatus() Tests")
    class UpdateTodoStatusTests {

        @Test
        @DisplayName("Should update status for existing todo and return success message")
        void updateTodoStatus_WithExistingId_ShouldReturnSuccessMessage() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 1;
            boolean newStatus = true;

            // When
            String result = todoService.updateTodoStatus(todoId, newStatus);

            // Then
            assertThat(result).isEqualTo("Status updated for id: " + todoId);
            assertThat(todos.get(0).isTodoDoneStatus()).isTrue();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should return not found message for non-existent ID")
        void updateTodoStatus_WithNonExistentId_ShouldReturnNotFoundMessage() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer nonExistentId = 999;

            // When
            String result = todoService.updateTodoStatus(nonExistentId, true);

            // Then
            assertThat(result).isEqualTo("Todo Id not Found");
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should update status from true to false")
        void updateTodoStatus_FromTrueToFalse_ShouldUpdateCorrectly() {
            // Given
            List<Todo> todos = TestFixtures.createCompletedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 1;

            // When
            String result = todoService.updateTodoStatus(todoId, false);

            // Then
            assertThat(result).isEqualTo("Status updated for id: " + todoId);
            assertThat(todos.get(0).isTodoDoneStatus()).isFalse();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should update status from false to true")
        void updateTodoStatus_FromFalseToTrue_ShouldUpdateCorrectly() {
            // Given
            List<Todo> todos = TestFixtures.createPendingTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 2;

            // When
            String result = todoService.updateTodoStatus(todoId, true);

            // Then
            assertThat(result).isEqualTo("Status updated for id: " + todoId);
            assertThat(todos.get(1).isTodoDoneStatus()).isTrue();
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should handle empty todo list gracefully")
        void updateTodoStatus_WithEmptyList_ShouldReturnNotFound() {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoRepo.getMyTodos()).thenReturn(emptyList);

            // When
            String result = todoService.updateTodoStatus(1, true);

            // Then
            assertThat(result).isEqualTo("Todo Id not Found");
            verify(todoRepo, times(1)).getMyTodos();
        }

        @Test
        @DisplayName("Should update only the specified todo")
        void updateTodoStatus_ShouldUpdateOnlySpecifiedTodo() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 2;
            boolean originalStatus1 = todos.get(0).isTodoDoneStatus();
            boolean originalStatus3 = todos.get(2).isTodoDoneStatus();

            // When
            todoService.updateTodoStatus(todoId, false);

            // Then
            assertThat(todos.get(0).isTodoDoneStatus()).isEqualTo(originalStatus1);
            assertThat(todos.get(1).isTodoDoneStatus()).isFalse();
            assertThat(todos.get(2).isTodoDoneStatus()).isEqualTo(originalStatus3);
        }
    }

    @Nested
    @DisplayName("removeTodo() Tests")
    class RemoveTodoTests {

        @Test
        @DisplayName("Should delete existing todo and return success message")
        void removeTodo_WithExistingId_ShouldReturnSuccessMessage() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 1;
            Todo todoToDelete = todos.get(0);
            doNothing().when(todoRepo).deleteTodos(todoToDelete);

            // When
            String result = todoService.removeTodo(todoId);

            // Then
            assertThat(result).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).getMyTodos();
            verify(todoRepo, times(1)).deleteTodos(todoToDelete);
        }

        @Test
        @DisplayName("Should return error message for non-existent ID")
        void removeTodo_WithNonExistentId_ShouldReturnErrorMessage() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer nonExistentId = 999;

            // When
            String result = todoService.removeTodo(nonExistentId);

            // Then
            assertThat(result).isEqualTo("The Todo u want to delete does not exist");
            verify(todoRepo, times(1)).getMyTodos();
            verify(todoRepo, never()).deleteTodos(any());
        }

        @Test
        @DisplayName("Should handle empty todo list gracefully")
        void removeTodo_WithEmptyList_ShouldReturnErrorMessage() {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoRepo.getMyTodos()).thenReturn(emptyList);

            // When
            String result = todoService.removeTodo(1);

            // Then
            assertThat(result).isEqualTo("The Todo u want to delete does not exist");
            verify(todoRepo, times(1)).getMyTodos();
            verify(todoRepo, never()).deleteTodos(any());
        }

        @Test
        @DisplayName("Should delete correct todo by ID")
        void removeTodo_ShouldDeleteCorrectTodo() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 2;
            Todo todoToDelete = todos.get(1);
            doNothing().when(todoRepo).deleteTodos(todoToDelete);

            // When
            String result = todoService.removeTodo(todoId);

            // Then
            assertThat(result).isEqualTo("Todo deleted");
            verify(todoRepo, times(1)).deleteTodos(todoToDelete);
            verify(todoRepo, never()).deleteTodos(todos.get(0));
            verify(todoRepo, never()).deleteTodos(todos.get(2));
        }

        @Test
        @DisplayName("Should call delTodos method when todo is found")
        void removeTodo_WhenTodoFound_ShouldCallDelTodos() {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoRepo.getMyTodos()).thenReturn(todos);
            Integer todoId = 3;
            Todo todoToDelete = todos.get(2);
            doNothing().when(todoRepo).deleteTodos(todoToDelete);

            // When
            todoService.removeTodo(todoId);

            // Then
            verify(todoRepo, times(1)).deleteTodos(todoToDelete);
        }
    }

    @Nested
    @DisplayName("delTodos() Tests")
    class DelTodosTests {

        @Test
        @DisplayName("Should call repository deleteTodos method")
        void delTodos_ShouldCallRepositoryDeleteMethod() {
            // Given
            Todo todoToDelete = TestFixtures.createSinglePendingTodo();
            doNothing().when(todoRepo).deleteTodos(todoToDelete);

            // When
            todoService.delTodos(todoToDelete);

            // Then
            verify(todoRepo, times(1)).deleteTodos(todoToDelete);
        }

        @Test
        @DisplayName("Should pass correct todo to repository")
        void delTodos_ShouldPassCorrectTodoToRepository() {
            // Given
            Todo todoToDelete = TestFixtures.createSingleCompletedTodo();
            doNothing().when(todoRepo).deleteTodos(todoToDelete);

            // When
            todoService.delTodos(todoToDelete);

            // Then
            verify(todoRepo, times(1)).deleteTodos(todoToDelete);
            verifyNoMoreInteractions(todoRepo);
        }
    }
}

// Made with Bob

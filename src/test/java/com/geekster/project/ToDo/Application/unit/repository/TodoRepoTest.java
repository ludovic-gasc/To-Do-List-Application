package com.geekster.project.ToDo.Application.unit.repository;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.fixtures.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for TodoRepo data access layer.
 * Tests repository operations with actual ArrayList bean.
 * Target Coverage: 80% line coverage
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("TodoRepo Unit Tests")
class TodoRepoTest {

    @Autowired
    private TodoRepo todoRepo;

    @BeforeEach
    void setUp() {
        // Clear the list before each test to ensure test isolation
        todoRepo.getMyTodos().clear();
    }

    @Nested
    @DisplayName("getMyTodos() Tests")
    class GetMyTodosTests {

        @Test
        @DisplayName("Should return injected list bean")
        void getMyTodos_ShouldReturnInjectedList() {
            // When
            List<Todo> todos = todoRepo.getMyTodos();

            // Then
            assertThat(todos).isNotNull();
        }

        @Test
        @DisplayName("Should return empty list initially")
        void getMyTodos_Initially_ShouldReturnEmptyList() {
            // When
            List<Todo> todos = todoRepo.getMyTodos();

            // Then
            assertThat(todos).isEmpty();
        }

        @Test
        @DisplayName("Should return same list instance on multiple calls")
        void getMyTodos_MultipleCalls_ShouldReturnSameInstance() {
            // When
            List<Todo> todos1 = todoRepo.getMyTodos();
            List<Todo> todos2 = todoRepo.getMyTodos();

            // Then
            assertThat(todos1).isSameAs(todos2);
        }

        @Test
        @DisplayName("Should return list with added todos")
        void getMyTodos_AfterAddingTodos_ShouldReturnListWithTodos() {
            // Given
            Todo todo = TestFixtures.createSinglePendingTodo();
            todoRepo.addTodos(todo);

            // When
            List<Todo> todos = todoRepo.getMyTodos();

            // Then
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo);
        }
    }

    @Nested
    @DisplayName("addTodos() Tests")
    class AddTodosTests {

        @Test
        @DisplayName("Should add todo to empty list")
        void addTodos_ToEmptyList_ShouldAddTodo() {
            // Given
            Todo todo = TestFixtures.createSinglePendingTodo();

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
        void addTodos_MultipleTodos_ShouldAddAll() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "Todo 1", false);
            Todo todo2 = TestFixtures.createTodo(2, "Todo 2", true);
            Todo todo3 = TestFixtures.createTodo(3, "Todo 3", false);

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
        @DisplayName("Should maintain todo properties after adding")
        void addTodos_ShouldMaintainTodoProperties() {
            // Given
            Todo todo = TestFixtures.createTodo(42, "Test Todo", true);

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            Todo addedTodo = todos.get(0);
            assertThat(addedTodo.getTodoId()).isEqualTo(42);
            assertThat(addedTodo.getName()).isEqualTo("Test Todo");
            assertThat(addedTodo.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should add todo with special characters in name")
        void addTodos_WithSpecialCharacters_ShouldAddSuccessfully() {
            // Given
            Todo todo = TestFixtures.createTodoWithSpecialCharacters();

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .first()
                    .extracting(Todo::getName)
                    .isEqualTo("Todo with special chars: @#$%^&*()");
        }

        @Test
        @DisplayName("Should add todo with long name")
        void addTodos_WithLongName_ShouldAddSuccessfully() {
            // Given
            Todo todo = TestFixtures.createTodoWithLongName();

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .first()
                    .extracting(Todo::getName)
                    .asString()
                    .hasSize(500);
        }

        @Test
        @DisplayName("Should add todo with empty name")
        void addTodos_WithEmptyName_ShouldAddSuccessfully() {
            // Given
            Todo todo = TestFixtures.createTodoWithEmptyName();

            // When
            todoRepo.addTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .first()
                    .extracting(Todo::getName)
                    .isEqualTo("");
        }

        @Test
        @DisplayName("Should allow duplicate IDs")
        void addTodos_WithDuplicateIds_ShouldAddBoth() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "First todo", false);
            Todo todo2 = TestFixtures.createTodo(1, "Second todo", true);

            // When
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).hasSize(2);
        }

        @Test
        @DisplayName("Should preserve insertion order")
        void addTodos_ShouldPreserveInsertionOrder() {
            // Given
            Todo todo1 = TestFixtures.createTodo(3, "Third", false);
            Todo todo2 = TestFixtures.createTodo(1, "First", false);
            Todo todo3 = TestFixtures.createTodo(2, "Second", false);

            // When
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.addTodos(todo3);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).containsExactly(todo1, todo2, todo3);
        }
    }

    @Nested
    @DisplayName("deleteTodos() Tests")
    class DeleteTodosTests {

        @Test
        @DisplayName("Should remove todo from list")
        void deleteTodos_ExistingTodo_ShouldRemoveTodo() {
            // Given
            Todo todo = TestFixtures.createSinglePendingTodo();
            todoRepo.addTodos(todo);

            // When
            todoRepo.deleteTodos(todo);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).isEmpty();
        }

        @Test
        @DisplayName("Should decrease list size after deletion")
        void deleteTodos_ShouldDecreaseListSize() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "Todo 1", false);
            Todo todo2 = TestFixtures.createTodo(2, "Todo 2", false);
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);

            // When
            todoRepo.deleteTodos(todo1);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo2)
                    .doesNotContain(todo1);
        }

        @Test
        @DisplayName("Should handle deletion of non-existent todo gracefully")
        void deleteTodos_NonExistentTodo_ShouldNotThrowException() {
            // Given
            Todo existingTodo = TestFixtures.createTodo(1, "Existing", false);
            Todo nonExistentTodo = TestFixtures.createTodo(2, "Non-existent", false);
            todoRepo.addTodos(existingTodo);

            // When & Then - should not throw exception
            todoRepo.deleteTodos(nonExistentTodo);
            
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(existingTodo);
        }

        @Test
        @DisplayName("Should delete correct todo when multiple exist")
        void deleteTodos_WithMultipleTodos_ShouldDeleteCorrectOne() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "Todo 1", false);
            Todo todo2 = TestFixtures.createTodo(2, "Todo 2", true);
            Todo todo3 = TestFixtures.createTodo(3, "Todo 3", false);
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
        @DisplayName("Should handle deletion from empty list")
        void deleteTodos_FromEmptyList_ShouldNotThrowException() {
            // Given
            Todo todo = TestFixtures.createSinglePendingTodo();

            // When & Then - should not throw exception
            todoRepo.deleteTodos(todo);
            
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).isEmpty();
        }

        @Test
        @DisplayName("Should delete all todos when called multiple times")
        void deleteTodos_MultipleDeletions_ShouldRemoveAllTodos() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "Todo 1", false);
            Todo todo2 = TestFixtures.createTodo(2, "Todo 2", false);
            Todo todo3 = TestFixtures.createTodo(3, "Todo 3", false);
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

        @Test
        @DisplayName("Should delete first occurrence when duplicates exist")
        void deleteTodos_WithDuplicates_ShouldDeleteFirstOccurrence() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "Todo", false);
            Todo todo2 = TestFixtures.createTodo(1, "Todo", false);
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);

            // When
            todoRepo.deleteTodos(todo1);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo2);
        }
    }

    @Nested
    @DisplayName("Integration Tests - Add and Delete Operations")
    class IntegrationTests {

        @Test
        @DisplayName("Should support add-delete-add workflow")
        void addDeleteAdd_Workflow_ShouldWorkCorrectly() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "First", false);
            Todo todo2 = TestFixtures.createTodo(2, "Second", false);

            // When - Add first todo
            todoRepo.addTodos(todo1);
            assertThat(todoRepo.getMyTodos()).hasSize(1);

            // When - Delete first todo
            todoRepo.deleteTodos(todo1);
            assertThat(todoRepo.getMyTodos()).isEmpty();

            // When - Add second todo
            todoRepo.addTodos(todo2);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(1)
                    .contains(todo2)
                    .doesNotContain(todo1);
        }

        @Test
        @DisplayName("Should handle large number of todos")
        void largeNumberOfTodos_ShouldHandleCorrectly() {
            // Given
            List<Todo> largeTodoList = TestFixtures.createLargeTodoList(100);

            // When
            largeTodoList.forEach(todoRepo::addTodos);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos).hasSize(100);
        }

        @Test
        @DisplayName("Should maintain data integrity across operations")
        void multipleOperations_ShouldMaintainDataIntegrity() {
            // Given
            Todo todo1 = TestFixtures.createTodo(1, "Todo 1", false);
            Todo todo2 = TestFixtures.createTodo(2, "Todo 2", true);
            Todo todo3 = TestFixtures.createTodo(3, "Todo 3", false);

            // When - Add all
            todoRepo.addTodos(todo1);
            todoRepo.addTodos(todo2);
            todoRepo.addTodos(todo3);

            // When - Delete middle one
            todoRepo.deleteTodos(todo2);

            // When - Add another
            Todo todo4 = TestFixtures.createTodo(4, "Todo 4", true);
            todoRepo.addTodos(todo4);

            // Then
            List<Todo> todos = todoRepo.getMyTodos();
            assertThat(todos)
                    .hasSize(3)
                    .containsExactly(todo1, todo3, todo4);
        }
    }
}

// Made with Bob

package com.geekster.project.ToDo.Application.unit.entity;

import com.geekster.project.ToDo.Application.Entity.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Todo entity.
 * Tests Lombok-generated methods and entity behavior.
 * Target Coverage: 75% line coverage
 */
@DisplayName("Todo Entity Unit Tests")
class TodoTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create todo with all-args constructor")
        void allArgsConstructor_ShouldCreateTodoWithAllFields() {
            // When
            Todo todo = new Todo(1, "Test Todo", false);

            // Then
            assertThat(todo).isNotNull();
            assertThat(todo.getTodoId()).isEqualTo(1);
            assertThat(todo.getName()).isEqualTo("Test Todo");
            assertThat(todo.isTodoDoneStatus()).isFalse();
        }

        @Test
        @DisplayName("Should create todo with no-args constructor")
        void noArgsConstructor_ShouldCreateEmptyTodo() {
            // When
            Todo todo = new Todo();

            // Then
            assertThat(todo).isNotNull();
            assertThat(todo.getTodoId()).isNull();
            assertThat(todo.getName()).isNull();
            assertThat(todo.isTodoDoneStatus()).isFalse();
        }
    }

    @Nested
    @DisplayName("Getter and Setter Tests")
    class GetterSetterTests {

        @Test
        @DisplayName("Should get and set todoId")
        void getTodoId_AndSetTodoId_ShouldWorkCorrectly() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoId(42);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(42);
        }

        @Test
        @DisplayName("Should get and set name")
        void getName_AndSetName_ShouldWorkCorrectly() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setName("Updated Name");

            // Then
            assertThat(todo.getName()).isEqualTo("Updated Name");
        }

        @Test
        @DisplayName("Should get and set todoDoneStatus")
        void isTodoDoneStatus_AndSetTodoDoneStatus_ShouldWorkCorrectly() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoDoneStatus(true);

            // Then
            assertThat(todo.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should handle null todoId")
        void setTodoId_WithNull_ShouldAcceptNull() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // When
            todo.setTodoId(null);

            // Then
            assertThat(todo.getTodoId()).isNull();
        }

        @Test
        @DisplayName("Should handle null name")
        void setName_WithNull_ShouldAcceptNull() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // When
            todo.setName(null);

            // Then
            assertThat(todo.getName()).isNull();
        }

        @Test
        @DisplayName("Should handle empty name")
        void setName_WithEmptyString_ShouldAcceptEmpty() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setName("");

            // Then
            assertThat(todo.getName()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Equals and HashCode Tests")
    class EqualsHashCodeTests {

        @Test
        @DisplayName("Should be equal when all fields match")
        void equals_WithSameFields_ShouldReturnTrue() {
            // Given
            Todo todo1 = new Todo(1, "Test", false);
            Todo todo2 = new Todo(1, "Test", false);

            // Then
            assertThat(todo1).isEqualTo(todo2);
            assertThat(todo1.hashCode()).isEqualTo(todo2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal when fields differ")
        void equals_WithDifferentFields_ShouldReturnFalse() {
            // Given
            Todo todo1 = new Todo(1, "Test", false);
            Todo todo2 = new Todo(2, "Test", false);

            // Then
            assertThat(todo1).isNotEqualTo(todo2);
        }

        @Test
        @DisplayName("Should be equal to itself")
        void equals_WithSameInstance_ShouldReturnTrue() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // Then
            assertThat(todo).isEqualTo(todo);
        }

        @Test
        @DisplayName("Should not be equal to null")
        void equals_WithNull_ShouldReturnFalse() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // Then
            assertThat(todo).isNotEqualTo(null);
        }

        @Test
        @DisplayName("Should not be equal to different class")
        void equals_WithDifferentClass_ShouldReturnFalse() {
            // Given
            Todo todo = new Todo(1, "Test", false);
            String notATodo = "Not a Todo";

            // Then
            assertThat(todo).isNotEqualTo(notATodo);
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("Should generate string representation")
        void toString_ShouldContainAllFields() {
            // Given
            Todo todo = new Todo(1, "Test Todo", false);

            // When
            String result = todo.toString();

            // Then
            assertThat(result)
                    .contains("Todo")
                    .contains("todoId=1")
                    .contains("name=Test Todo")
                    .contains("isTodoDoneStatus=false");
        }

        @Test
        @DisplayName("Should handle null values in toString")
        void toString_WithNullValues_ShouldNotThrowException() {
            // Given
            Todo todo = new Todo(null, null, false);

            // When & Then
            assertThat(todo.toString()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle very large ID")
        void setTodoId_WithMaxInteger_ShouldAccept() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoId(Integer.MAX_VALUE);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(Integer.MAX_VALUE);
        }

        @Test
        @DisplayName("Should handle negative ID")
        void setTodoId_WithNegativeValue_ShouldAccept() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoId(-1);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(-1);
        }

        @Test
        @DisplayName("Should handle very long name")
        void setName_WithVeryLongString_ShouldAccept() {
            // Given
            Todo todo = new Todo();
            String longName = "A".repeat(1000);

            // When
            todo.setName(longName);

            // Then
            assertThat(todo.getName()).hasSize(1000);
        }

        @Test
        @DisplayName("Should handle special characters in name")
        void setName_WithSpecialCharacters_ShouldAccept() {
            // Given
            Todo todo = new Todo();
            String specialName = "Test @#$%^&*() 你好 🎉";

            // When
            todo.setName(specialName);

            // Then
            assertThat(todo.getName()).isEqualTo(specialName);
        }

        @Test
        @DisplayName("Should toggle status multiple times")
        void setTodoDoneStatus_MultipleToggles_ShouldWork() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // When & Then
            assertThat(todo.isTodoDoneStatus()).isFalse();

            todo.setTodoDoneStatus(true);
            assertThat(todo.isTodoDoneStatus()).isTrue();

            todo.setTodoDoneStatus(false);
            assertThat(todo.isTodoDoneStatus()).isFalse();

            todo.setTodoDoneStatus(true);
            assertThat(todo.isTodoDoneStatus()).isTrue();
        }
    }

    @Nested
    @DisplayName("Builder Pattern Tests")
    class BuilderPatternTests {

        @Test
        @DisplayName("Should build todo step by step")
        void buildTodo_StepByStep_ShouldWork() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoId(1);
            todo.setName("Build Test");
            todo.setTodoDoneStatus(true);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(1);
            assertThat(todo.getName()).isEqualTo("Build Test");
            assertThat(todo.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should allow partial initialization")
        void buildTodo_PartialInitialization_ShouldWork() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoId(1);
            // name and status remain default

            // Then
            assertThat(todo.getTodoId()).isEqualTo(1);
            assertThat(todo.getName()).isNull();
            assertThat(todo.isTodoDoneStatus()).isFalse();
        }
    }

    @Nested
    @DisplayName("Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("Should allow modification after creation")
        void modifyTodo_AfterCreation_ShouldWork() {
            // Given
            Todo todo = new Todo(1, "Original", false);

            // When
            todo.setTodoId(2);
            todo.setName("Modified");
            todo.setTodoDoneStatus(true);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(2);
            assertThat(todo.getName()).isEqualTo("Modified");
            assertThat(todo.isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should create independent instances")
        void createMultipleTodos_ShouldBeIndependent() {
            // Given
            Todo todo1 = new Todo(1, "Todo 1", false);
            Todo todo2 = new Todo(2, "Todo 2", true);

            // When
            todo1.setName("Modified Todo 1");

            // Then
            assertThat(todo1.getName()).isEqualTo("Modified Todo 1");
            assertThat(todo2.getName()).isEqualTo("Todo 2");
        }
    }
}

// Made with Bob

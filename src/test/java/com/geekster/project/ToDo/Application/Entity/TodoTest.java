package com.geekster.project.ToDo.Application.Entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for Todo entity.
 * Tests cover constructors, getters, setters, equals, hashCode, and toString methods.
 * Includes edge cases and boundary conditions.
 */
@DisplayName("Todo Entity Tests")
class TodoTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create Todo with default constructor")
        void shouldCreateTodoWithDefaultConstructor() {
            // When
            Todo todo = new Todo();

            // Then
            assertThat(todo).isNotNull();
            assertThat(todo.getTodoId()).isNull();
            assertThat(todo.getName()).isNull();
            assertThat(todo.isTodoDoneStatus()).isFalse();
        }

        @Test
        @DisplayName("Should create Todo with all-args constructor")
        void shouldCreateTodoWithAllArgsConstructor() {
            // Given
            Integer id = 1;
            String name = "Test Todo";
            boolean status = true;

            // When
            Todo todo = new Todo(id, name, status);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(id);
            assertThat(todo.getName()).isEqualTo(name);
            assertThat(todo.isTodoDoneStatus()).isEqualTo(status);
        }

        @Test
        @DisplayName("Should create Todo with null values")
        void shouldCreateTodoWithNullValues() {
            // When
            Todo todo = new Todo(null, null, false);

            // Then
            assertThat(todo.getTodoId()).isNull();
            assertThat(todo.getName()).isNull();
            assertThat(todo.isTodoDoneStatus()).isFalse();
        }

        @Test
        @DisplayName("Should create Todo with empty name")
        void shouldCreateTodoWithEmptyName() {
            // When
            Todo todo = new Todo(1, "", false);

            // Then
            assertThat(todo.getName()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Getter and Setter Tests")
    class GetterSetterTests {

        @Test
        @DisplayName("Should get and set todoId")
        void shouldGetAndSetTodoId() {
            // Given
            Todo todo = new Todo();
            Integer id = 42;

            // When
            todo.setTodoId(id);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(id);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 100, Integer.MAX_VALUE, Integer.MIN_VALUE})
        @DisplayName("Should handle various todoId values")
        void shouldHandleVariousTodoIdValues(Integer id) {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoId(id);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(id);
        }

        @Test
        @DisplayName("Should get and set name")
        void shouldGetAndSetName() {
            // Given
            Todo todo = new Todo();
            String name = "Buy groceries";

            // When
            todo.setName(name);

            // Then
            assertThat(todo.getName()).isEqualTo(name);
        }

        @Test
        @DisplayName("Should handle long name")
        void shouldHandleLongName() {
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
        void shouldHandleSpecialCharactersInName() {
            // Given
            Todo todo = new Todo();
            String specialName = "Test @#$%^&*() 日本語 émojis 🎉";

            // When
            todo.setName(specialName);

            // Then
            assertThat(todo.getName()).isEqualTo(specialName);
        }

        @Test
        @DisplayName("Should get and set todoDoneStatus")
        void shouldGetAndSetTodoDoneStatus() {
            // Given
            Todo todo = new Todo();

            // When
            todo.setTodoDoneStatus(true);

            // Then
            assertThat(todo.isTodoDoneStatus()).isTrue();

            // When
            todo.setTodoDoneStatus(false);

            // Then
            assertThat(todo.isTodoDoneStatus()).isFalse();
        }
    }

    @Nested
    @DisplayName("Equals and HashCode Tests")
    class EqualsHashCodeTests {

        @Test
        @DisplayName("Should be equal when same object")
        void shouldBeEqualWhenSameObject() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // Then
            assertThat(todo).isEqualTo(todo);
            assertThat(todo.hashCode()).isEqualTo(todo.hashCode());
        }

        @Test
        @DisplayName("Should be equal when same todoId")
        void shouldBeEqualWhenSameTodoId() {
            // Given
            Todo todo1 = new Todo(1, "Test 1", false);
            Todo todo2 = new Todo(1, "Test 2", true);

            // Then
            assertThat(todo1).isEqualTo(todo2);
            assertThat(todo1.hashCode()).isEqualTo(todo2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal when different todoId")
        void shouldNotBeEqualWhenDifferentTodoId() {
            // Given
            Todo todo1 = new Todo(1, "Test", false);
            Todo todo2 = new Todo(2, "Test", false);

            // Then
            assertThat(todo1).isNotEqualTo(todo2);
        }

        @Test
        @DisplayName("Should not be equal when null todoId")
        void shouldNotBeEqualWhenNullTodoId() {
            // Given
            Todo todo1 = new Todo(null, "Test", false);
            Todo todo2 = new Todo(null, "Test", false);

            // Then
            assertThat(todo1).isNotEqualTo(todo2);
        }

        @Test
        @DisplayName("Should not be equal to null")
        void shouldNotBeEqualToNull() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // Then
            assertThat(todo).isNotEqualTo(null);
        }

        @Test
        @DisplayName("Should not be equal to different class")
        void shouldNotBeEqualToDifferentClass() {
            // Given
            Todo todo = new Todo(1, "Test", false);
            String notATodo = "Not a Todo";

            // Then
            assertThat(todo).isNotEqualTo(notATodo);
        }

        @Test
        @DisplayName("Should have consistent hashCode")
        void shouldHaveConsistentHashCode() {
            // Given
            Todo todo = new Todo(1, "Test", false);
            int hashCode1 = todo.hashCode();
            int hashCode2 = todo.hashCode();

            // Then
            assertThat(hashCode1).isEqualTo(hashCode2);
        }

        @Test
        @DisplayName("Should have zero hashCode when todoId is null")
        void shouldHaveZeroHashCodeWhenTodoIdIsNull() {
            // Given
            Todo todo = new Todo(null, "Test", false);

            // Then
            assertThat(todo.hashCode()).isZero();
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("Should generate correct toString")
        void shouldGenerateCorrectToString() {
            // Given
            Todo todo = new Todo(1, "Test Todo", true);

            // When
            String result = todo.toString();

            // Then
            assertThat(result)
                    .contains("Todo{")
                    .contains("todoId=1")
                    .contains("name='Test Todo'")
                    .contains("isTodoDoneStatus=true");
        }

        @Test
        @DisplayName("Should handle null values in toString")
        void shouldHandleNullValuesInToString() {
            // Given
            Todo todo = new Todo(null, null, false);

            // When
            String result = todo.toString();

            // Then
            assertThat(result)
                    .contains("Todo{")
                    .contains("todoId=null")
                    .contains("name='null'");
        }

        @Test
        @DisplayName("Should handle empty name in toString")
        void shouldHandleEmptyNameInToString() {
            // Given
            Todo todo = new Todo(1, "", false);

            // When
            String result = todo.toString();

            // Then
            assertThat(result).contains("name=''");
        }
    }

    @Nested
    @DisplayName("Edge Cases and Boundary Conditions")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle maximum integer value for todoId")
        void shouldHandleMaxIntegerValue() {
            // Given
            Todo todo = new Todo(Integer.MAX_VALUE, "Test", false);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(Integer.MAX_VALUE);
        }

        @Test
        @DisplayName("Should handle minimum integer value for todoId")
        void shouldHandleMinIntegerValue() {
            // Given
            Todo todo = new Todo(Integer.MIN_VALUE, "Test", false);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(Integer.MIN_VALUE);
        }

        @Test
        @DisplayName("Should handle zero as todoId")
        void shouldHandleZeroAsTodoId() {
            // Given
            Todo todo = new Todo(0, "Test", false);

            // Then
            assertThat(todo.getTodoId()).isZero();
        }

        @Test
        @DisplayName("Should handle negative todoId")
        void shouldHandleNegativeTodoId() {
            // Given
            Todo todo = new Todo(-1, "Test", false);

            // Then
            assertThat(todo.getTodoId()).isEqualTo(-1);
        }

        @Test
        @DisplayName("Should maintain immutability of status changes")
        void shouldMaintainImmutabilityOfStatusChanges() {
            // Given
            Todo todo = new Todo(1, "Test", false);

            // When
            todo.setTodoDoneStatus(true);
            boolean status1 = todo.isTodoDoneStatus();
            todo.setTodoDoneStatus(false);
            boolean status2 = todo.isTodoDoneStatus();

            // Then
            assertThat(status1).isTrue();
            assertThat(status2).isFalse();
        }
    }
}

// Made with Bob
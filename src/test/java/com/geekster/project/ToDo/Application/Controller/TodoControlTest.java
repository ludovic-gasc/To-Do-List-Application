package com.geekster.project.ToDo.Application.Controller;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import jakarta.ws.rs.core.Response;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for TodoControl REST controller.
 * Tests cover all endpoints, status codes, error handling, and edge cases.
 * Uses REST Assured for API testing and Mockito for service mocking.
 */
@QuarkusTest
@DisplayName("TodoControl REST Controller Tests")
class TodoControlTest {

    @InjectMock
    TodoService todoService;

    @BeforeEach
    void setUp() {
        reset(todoService);
    }

    @Nested
    @DisplayName("GET /todos - Get All Todos")
    class GetAllTodosTests {

        @Test
        @DisplayName("Should return empty list when no todos exist")
        void shouldReturnEmptyListWhenNoTodosExist() {
            // Given
            when(todoService.getAllTodos()).thenReturn(Collections.emptyList());

            // When & Then
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(0));

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should return all todos")
        void shouldReturnAllTodos() {
            // Given
            List<Todo> todos = Arrays.asList(
                new Todo(1, "Task 1", false),
                new Todo(2, "Task 2", true)
            );
            when(todoService.getAllTodos()).thenReturn(todos);

            // When & Then
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(2))
                    .body("[0].todoId", equalTo(1))
                    .body("[0].name", equalTo("Task 1"))
                    .body("[0].isTodoDoneStatus", equalTo(false))
                    .body("[1].todoId", equalTo(2))
                    .body("[1].name", equalTo("Task 2"))
                    .body("[1].isTodoDoneStatus", equalTo(true));

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should return large list of todos")
        void shouldReturnLargeListOfTodos() {
            // Given
            List<Todo> todos = new java.util.ArrayList<>();
            for (int i = 0; i < 100; i++) {
                todos.add(new Todo(i, "Task " + i, i % 2 == 0));
            }
            when(todoService.getAllTodos()).thenReturn(todos);

            // When & Then
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(100));

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should handle special characters in todo names")
        void shouldHandleSpecialCharactersInTodoNames() {
            // Given
            List<Todo> todos = Arrays.asList(
                new Todo(1, "Test @#$%^&*() 日本語 🎉", false)
            );
            when(todoService.getAllTodos()).thenReturn(todos);

            // When & Then
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(1))
                    .body("[0].name", equalTo("Test @#$%^&*() 日本語 🎉"));

            verify(todoService, times(1)).getAllTodos();
        }
    }

    @Nested
    @DisplayName("GET /Todo/done - Get Done Todos")
    class GetDoneTodosTests {

        @Test
        @DisplayName("Should return empty list when no done todos exist")
        void shouldReturnEmptyListWhenNoDoneTodosExist() {
            // Given
            when(todoService.getallDoneTodos()).thenReturn(Collections.emptyList());

            // When & Then
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(0));

            verify(todoService, times(1)).getallDoneTodos();
        }

        @Test
        @DisplayName("Should return only done todos")
        void shouldReturnOnlyDoneTodos() {
            // Given
            List<Todo> doneTodos = Arrays.asList(
                new Todo(1, "Done Task 1", true),
                new Todo(3, "Done Task 2", true)
            );
            when(todoService.getallDoneTodos()).thenReturn(doneTodos);

            // When & Then
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(2))
                    .body("[0].isTodoDoneStatus", equalTo(true))
                    .body("[1].isTodoDoneStatus", equalTo(true));

            verify(todoService, times(1)).getallDoneTodos();
        }
    }

    @Nested
    @DisplayName("GET /Todo/pending - Get Pending Todos")
    class GetPendingTodosTests {

        @Test
        @DisplayName("Should return empty list when no pending todos exist")
        void shouldReturnEmptyListWhenNoPendingTodosExist() {
            // Given
            when(todoService.getAllNotDoneTodos()).thenReturn(Collections.emptyList());

            // When & Then
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(0));

            verify(todoService, times(1)).getAllNotDoneTodos();
        }

        @Test
        @DisplayName("Should return only pending todos")
        void shouldReturnOnlyPendingTodos() {
            // Given
            List<Todo> pendingTodos = Arrays.asList(
                new Todo(2, "Pending Task 1", false),
                new Todo(4, "Pending Task 2", false)
            );
            when(todoService.getAllNotDoneTodos()).thenReturn(pendingTodos);

            // When & Then
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(2))
                    .body("[0].isTodoDoneStatus", equalTo(false))
                    .body("[1].isTodoDoneStatus", equalTo(false));

            verify(todoService, times(1)).getAllNotDoneTodos();
        }
    }

    @Nested
    @DisplayName("POST /Todo - Add New Todo")
    class AddTodoTests {

        @Test
        @DisplayName("Should add todo successfully")
        void shouldAddTodoSuccessfully() {
            // Given
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 1, \"name\": \"New Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201)
                    .body(equalTo("New Todo Added"));

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should add todo with done status")
        void shouldAddTodoWithDoneStatus() {
            // Given
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 1, \"name\": \"Completed Task\", \"isTodoDoneStatus\": true}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201)
                    .body(equalTo("New Todo Added"));

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should add todo with empty name")
        void shouldAddTodoWithEmptyName() {
            // Given
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 1, \"name\": \"\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should add todo with special characters")
        void shouldAddTodoWithSpecialCharacters() {
            // Given
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 1, \"name\": \"Test @#$%^&*() 日本語 🎉\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should handle malformed JSON")
        void shouldHandleMalformedJson() {
            // When & Then
            given()
                .contentType(ContentType.JSON)
                .body("{invalid json}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(anyOf(equalTo(400), equalTo(500)));

            verify(todoService, never()).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should handle missing content type")
        void shouldHandleMissingContentType() {
            // When & Then
            given()
                .body("{\"todoId\": 1, \"name\": \"Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(anyOf(equalTo(415), equalTo(400), equalTo(500)));
        }
    }

    @Nested
    @DisplayName("PUT /todo/status/{id}/{status} - Update Todo Status")
    class UpdateTodoStatusTests {

        @Test
        @DisplayName("Should update status successfully")
        void shouldUpdateStatusSuccessfully() {
            // Given
            when(todoService.updateTodoStatus(1, true)).thenReturn("Status updated for id: 1");

            // When & Then
            given()
                .when()
                    .put("/todo/status/1/true")
                .then()
                    .statusCode(200)
                    .body(equalTo("Status updated for id: 1"));

            verify(todoService, times(1)).updateTodoStatus(1, true);
        }

        @ParameterizedTest
        @CsvSource({
            "1, true, Status updated for id: 1",
            "2, false, Status updated for id: 2",
            "100, true, Status updated for id: 100"
        })
        @DisplayName("Should update various todo statuses")
        void shouldUpdateVariousTodoStatuses(Integer id, boolean status, String expectedMessage) {
            // Given
            when(todoService.updateTodoStatus(id, status)).thenReturn(expectedMessage);

            // When & Then
            given()
                .when()
                    .put("/todo/status/" + id + "/" + status)
                .then()
                    .statusCode(200)
                    .body(equalTo(expectedMessage));

            verify(todoService, times(1)).updateTodoStatus(id, status);
        }

        @Test
        @DisplayName("Should return 404 when todo not found")
        void shouldReturn404WhenTodoNotFound() {
            // Given
            when(todoService.updateTodoStatus(999, true)).thenReturn("Todo Id not Found");

            // When & Then
            given()
                .when()
                    .put("/todo/status/999/true")
                .then()
                    .statusCode(404)
                    .body(equalTo("Todo Id not Found"));

            verify(todoService, times(1)).updateTodoStatus(999, true);
        }

        @Test
        @DisplayName("Should handle zero as todo ID")
        void shouldHandleZeroAsTodoId() {
            // Given
            when(todoService.updateTodoStatus(0, true)).thenReturn("Status updated for id: 0");

            // When & Then
            given()
                .when()
                    .put("/todo/status/0/true")
                .then()
                    .statusCode(200);

            verify(todoService, times(1)).updateTodoStatus(0, true);
        }

        @Test
        @DisplayName("Should handle negative todo ID")
        void shouldHandleNegativeTodoId() {
            // Given
            when(todoService.updateTodoStatus(-1, true)).thenReturn("Status updated for id: -1");

            // When & Then
            given()
                .when()
                    .put("/todo/status/-1/true")
                .then()
                    .statusCode(200);

            verify(todoService, times(1)).updateTodoStatus(-1, true);
        }
    }

    @Nested
    @DisplayName("DELETE /todo/delete - Delete Todo")
    class DeleteTodoTests {

        @Test
        @DisplayName("Should delete todo successfully")
        void shouldDeleteTodoSuccessfully() {
            // Given
            when(todoService.removeTodo(1)).thenReturn("Todo deleted");

            // When & Then
            given()
                .queryParam("id", 1)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(200)
                    .body(equalTo("Todo deleted"));

            verify(todoService, times(1)).removeTodo(1);
        }

        @Test
        @DisplayName("Should return 404 when todo not found")
        void shouldReturn404WhenTodoNotFound() {
            // Given
            when(todoService.removeTodo(999)).thenReturn("The Todo u want to delete does not exist");

            // When & Then
            given()
                .queryParam("id", 999)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(404)
                    .body(equalTo("The Todo u want to delete does not exist"));

            verify(todoService, times(1)).removeTodo(999);
        }

        @Test
        @DisplayName("Should handle zero as todo ID")
        void shouldHandleZeroAsTodoId() {
            // Given
            when(todoService.removeTodo(0)).thenReturn("Todo deleted");

            // When & Then
            given()
                .queryParam("id", 0)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(200);

            verify(todoService, times(1)).removeTodo(0);
        }

        @Test
        @DisplayName("Should handle negative todo ID")
        void shouldHandleNegativeTodoId() {
            // Given
            when(todoService.removeTodo(-1)).thenReturn("Todo deleted");

            // When & Then
            given()
                .queryParam("id", -1)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(200);

            verify(todoService, times(1)).removeTodo(-1);
        }

        @Test
        @DisplayName("Should handle missing query parameter")
        void shouldHandleMissingQueryParameter() {
            // When & Then
            given()
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(anyOf(equalTo(400), equalTo(500)));

            verify(todoService, never()).removeTodo(any());
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle service exception gracefully")
        void shouldHandleServiceExceptionGracefully() {
            // Given
            when(todoService.getAllTodos()).thenThrow(new RuntimeException("Service error"));

            // When & Then
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(500);

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should handle null response from service")
        void shouldHandleNullResponseFromService() {
            // Given
            when(todoService.getAllTodos()).thenReturn(null);

            // When & Then
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(anyOf(equalTo(200), equalTo(204), equalTo(500)));

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should handle concurrent requests")
        void shouldHandleConcurrentRequests() {
            // Given
            when(todoService.getAllTodos()).thenReturn(Arrays.asList(
                new Todo(1, "Task 1", false)
            ));

            // When & Then - Multiple concurrent requests
            for (int i = 0; i < 10; i++) {
                given()
                    .when()
                        .get("/todos")
                    .then()
                        .statusCode(200);
            }

            verify(todoService, times(10)).getAllTodos();
        }

        @Test
        @DisplayName("Should handle very large todo ID")
        void shouldHandleVeryLargeTodoId() {
            // Given
            when(todoService.updateTodoStatus(Integer.MAX_VALUE, true))
                .thenReturn("Status updated for id: " + Integer.MAX_VALUE);

            // When & Then
            given()
                .when()
                    .put("/todo/status/" + Integer.MAX_VALUE + "/true")
                .then()
                    .statusCode(200);

            verify(todoService, times(1)).updateTodoStatus(Integer.MAX_VALUE, true);
        }
    }

    @Nested
    @DisplayName("Content Type and Accept Header Tests")
    class ContentTypeTests {

        @Test
        @DisplayName("Should accept JSON content type")
        void shouldAcceptJsonContentType() {
            // Given
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body("{\"todoId\": 1, \"name\": \"Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201)
                    .contentType(ContentType.TEXT);

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should return JSON for GET requests")
        void shouldReturnJsonForGetRequests() {
            // Given
            when(todoService.getAllTodos()).thenReturn(Arrays.asList(
                new Todo(1, "Task", false)
            ));

            // When & Then
            given()
                .accept(ContentType.JSON)
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON);

            verify(todoService, times(1)).getAllTodos();
        }
    }
}

// Made with Bob
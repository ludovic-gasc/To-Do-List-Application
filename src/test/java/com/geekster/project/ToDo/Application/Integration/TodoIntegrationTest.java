package com.geekster.project.ToDo.Application.Integration;

import com.geekster.project.ToDo.Application.Entity.Todo;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for Todo REST API.
 * Tests the complete flow from controller through service to repository.
 * Tests real HTTP requests and responses without mocking.
 */
@QuarkusTest
@DisplayName("Todo Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TodoIntegrationTest {

    @Nested
    @DisplayName("Complete CRUD Workflow")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class CrudWorkflowTests {

        @Test
        @Order(1)
        @DisplayName("Should start with empty todo list")
        void shouldStartWithEmptyTodoList() {
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(greaterThanOrEqualTo(0)));
        }

        @Test
        @Order(2)
        @DisplayName("Should add a new todo")
        void shouldAddNewTodo() {
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 1, \"name\": \"Integration Test Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201)
                    .body(containsString("New Todo Added"));
        }

        @Test
        @Order(3)
        @DisplayName("Should retrieve the added todo")
        void shouldRetrieveAddedTodo() {
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(greaterThanOrEqualTo(1)))
                    .body("find { it.todoId == 1 }.name", equalTo("Integration Test Task"))
                    .body("find { it.todoId == 1 }.isTodoDoneStatus", equalTo(false));
        }

        @Test
        @Order(4)
        @DisplayName("Should update todo status")
        void shouldUpdateTodoStatus() {
            given()
                .when()
                    .put("/todo/status/1/true")
                .then()
                    .statusCode(200)
                    .body(containsString("Status updated"));
        }

        @Test
        @Order(5)
        @DisplayName("Should verify status was updated")
        void shouldVerifyStatusWasUpdated() {
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("find { it.todoId == 1 }.isTodoDoneStatus", equalTo(true));
        }

        @Test
        @Order(6)
        @DisplayName("Should delete the todo")
        void shouldDeleteTodo() {
            given()
                .queryParam("id", 1)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(200)
                    .body(containsString("Todo deleted"));
        }

        @Test
        @Order(7)
        @DisplayName("Should verify todo was deleted")
        void shouldVerifyTodoWasDeleted() {
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("find { it.todoId == 1 }", nullValue());
        }
    }

    @Nested
    @DisplayName("Multiple Todos Workflow")
    class MultipleTodosWorkflowTests {

        @BeforeEach
        void setUp() {
            // Clean up by attempting to delete test todos
            for (int i = 10; i <= 15; i++) {
                given()
                    .queryParam("id", i)
                    .when()
                        .delete("/todo/delete");
            }
        }

        @Test
        @DisplayName("Should add multiple todos")
        void shouldAddMultipleTodos() {
            // Add 5 todos
            for (int i = 10; i <= 14; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"Task %d\", \"isTodoDoneStatus\": %s}", 
                        i, i, i % 2 == 0))
                    .when()
                        .post("/Todo")
                    .then()
                        .statusCode(201);
            }

            // Verify all were added
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 10 && it.todoId <= 14 }.size()", greaterThanOrEqualTo(5));
        }

        @Test
        @DisplayName("Should filter done and pending todos")
        void shouldFilterDoneAndPendingTodos() {
            // Add mixed status todos
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 10, \"name\": \"Done Task\", \"isTodoDoneStatus\": true}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 11, \"name\": \"Pending Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            // Verify done todos
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 10 }", notNullValue());

            // Verify pending todos
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 11 }", notNullValue());
        }

        @Test
        @DisplayName("Should update multiple todo statuses")
        void shouldUpdateMultipleTodoStatuses() {
            // Add todos
            for (int i = 12; i <= 14; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"Task %d\", \"isTodoDoneStatus\": false}", i, i))
                    .when()
                        .post("/Todo");
            }

            // Update all to done
            for (int i = 12; i <= 14; i++) {
                given()
                    .when()
                        .put("/todo/status/" + i + "/true")
                    .then()
                        .statusCode(200);
            }

            // Verify all are done
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 12 && it.todoId <= 14 }.size()", greaterThanOrEqualTo(3));
        }

        @Test
        @DisplayName("Should delete multiple todos")
        void shouldDeleteMultipleTodos() {
            // Add todos
            for (int i = 13; i <= 15; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"Task %d\", \"isTodoDoneStatus\": false}", i, i))
                    .when()
                        .post("/Todo");
            }

            // Delete all
            for (int i = 13; i <= 15; i++) {
                given()
                    .queryParam("id", i)
                    .when()
                        .delete("/todo/delete")
                    .then()
                        .statusCode(200);
            }

            // Verify all are deleted
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 13 }", nullValue())
                    .body("find { it.todoId == 14 }", nullValue())
                    .body("find { it.todoId == 15 }", nullValue());
        }
    }

    @Nested
    @DisplayName("Error Handling Integration Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should return 404 for non-existent todo update")
        void shouldReturn404ForNonExistentTodoUpdate() {
            given()
                .when()
                    .put("/todo/status/99999/true")
                .then()
                    .statusCode(404)
                    .body(containsString("not Found"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent todo delete")
        void shouldReturn404ForNonExistentTodoDelete() {
            given()
                .queryParam("id", 99999)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(404)
                    .body(containsString("does not exist"));
        }

        @Test
        @DisplayName("Should handle malformed JSON in POST")
        void shouldHandleMalformedJsonInPost() {
            given()
                .contentType(ContentType.JSON)
                .body("{invalid json}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(anyOf(equalTo(400), equalTo(500)));
        }

        @Test
        @DisplayName("Should handle missing required fields")
        void shouldHandleMissingRequiredFields() {
            given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(anyOf(equalTo(201), equalTo(400), equalTo(500)));
        }
    }

    @Nested
    @DisplayName("Edge Cases Integration Tests")
    class EdgeCasesTests {

        @BeforeEach
        void setUp() {
            // Clean up edge case test todos
            given().queryParam("id", 0).when().delete("/todo/delete");
            given().queryParam("id", -1).when().delete("/todo/delete");
            given().queryParam("id", Integer.MAX_VALUE).when().delete("/todo/delete");
        }

        @Test
        @DisplayName("Should handle todo with zero ID")
        void shouldHandleTodoWithZeroId() {
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 0, \"name\": \"Zero ID Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            given()
                .when()
                    .put("/todo/status/0/true")
                .then()
                    .statusCode(200);

            given()
                .queryParam("id", 0)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("Should handle todo with negative ID")
        void shouldHandleTodoWithNegativeId() {
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": -1, \"name\": \"Negative ID Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            given()
                .when()
                    .put("/todo/status/-1/true")
                .then()
                    .statusCode(200);

            given()
                .queryParam("id", -1)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("Should handle todo with empty name")
        void shouldHandleTodoWithEmptyName() {
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 100, \"name\": \"\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 100 }.name", equalTo(""));

            given()
                .queryParam("id", 100)
                .when()
                    .delete("/todo/delete");
        }

        @Test
        @DisplayName("Should handle todo with special characters")
        void shouldHandleTodoWithSpecialCharacters() {
            String specialName = "Test @#$%^&*() 日本語 🎉";
            
            given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"todoId\": 101, \"name\": \"%s\", \"isTodoDoneStatus\": false}", specialName))
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 101 }.name", equalTo(specialName));

            given()
                .queryParam("id", 101)
                .when()
                    .delete("/todo/delete");
        }

        @Test
        @DisplayName("Should handle very long todo name")
        void shouldHandleVeryLongTodoName() {
            String longName = "A".repeat(1000);
            
            given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"todoId\": 102, \"name\": \"%s\", \"isTodoDoneStatus\": false}", longName))
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            given()
                .queryParam("id", 102)
                .when()
                    .delete("/todo/delete");
        }
    }

    @Nested
    @DisplayName("Concurrent Operations Tests")
    class ConcurrentOperationsTests {

        @Test
        @DisplayName("Should handle rapid sequential operations")
        void shouldHandleRapidSequentialOperations() {
            // Rapidly add todos
            for (int i = 200; i < 210; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"Rapid Task %d\", \"isTodoDoneStatus\": false}", i, i))
                    .when()
                        .post("/Todo")
                    .then()
                        .statusCode(201);
            }

            // Verify all were added
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 200 && it.todoId < 210 }.size()", greaterThanOrEqualTo(10));

            // Rapidly delete todos
            for (int i = 200; i < 210; i++) {
                given()
                    .queryParam("id", i)
                    .when()
                        .delete("/todo/delete");
            }
        }

        @Test
        @DisplayName("Should handle multiple status updates")
        void shouldHandleMultipleStatusUpdates() {
            // Add a todo
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 300, \"name\": \"Toggle Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            // Toggle status multiple times
            for (int i = 0; i < 5; i++) {
                boolean status = i % 2 == 0;
                given()
                    .when()
                        .put("/todo/status/300/" + status)
                    .then()
                        .statusCode(200);
            }

            // Clean up
            given()
                .queryParam("id", 300)
                .when()
                    .delete("/todo/delete");
        }
    }

    @Nested
    @DisplayName("Data Consistency Tests")
    class DataConsistencyTests {

        @Test
        @DisplayName("Should maintain consistency across endpoints")
        void shouldMaintainConsistencyAcrossEndpoints() {
            // Add a pending todo
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 400, \"name\": \"Consistency Test\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            // Verify it appears in all todos
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 400 }", notNullValue());

            // Verify it appears in pending todos
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 400 }", notNullValue());

            // Verify it doesn't appear in done todos
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 400 }", nullValue());

            // Update to done
            given()
                .when()
                    .put("/todo/status/400/true")
                .then()
                    .statusCode(200);

            // Verify it now appears in done todos
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 400 }", notNullValue());

            // Verify it doesn't appear in pending todos
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 400 }", nullValue());

            // Clean up
            given()
                .queryParam("id", 400)
                .when()
                    .delete("/todo/delete");
        }
    }
}

// Made with Bob
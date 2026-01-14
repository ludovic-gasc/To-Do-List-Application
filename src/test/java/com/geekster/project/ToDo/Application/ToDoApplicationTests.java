package com.geekster.project.ToDo.Application;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

/**
 * Test class for Todo Application.
 * Migrated from Spring Boot Test (@SpringBootTest) to Quarkus Test (@QuarkusTest).
 * Uses REST Assured for testing REST endpoints.
 */
@QuarkusTest
class ToDoApplicationTests {

    @Test
    void contextLoads() {
        // Test that the application context loads successfully
        // In Quarkus, if the test runs, the context has loaded
    }

    @Test
    void testGetAllTodosEndpoint() {
        given()
            .when().get("/todos")
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON);
    }

    @Test
    void testGetDoneTodosEndpoint() {
        given()
            .when().get("/Todo/done")
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON);
    }

    @Test
    void testGetPendingTodosEndpoint() {
        given()
            .when().get("/Todo/pending")
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON);
    }

    @Test
    void testAddTodoEndpoint() {
        String todoJson = """
            {
                "todoId": 1,
                "name": "Test Todo",
                "isTodoDoneStatus": false
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .body(todoJson)
            .when().post("/Todo")
            .then()
            .statusCode(201);
    }

    @Test
    void testUpdateTodoStatusEndpoint() {
        // First add a todo
        String todoJson = """
            {
                "todoId": 2,
                "name": "Update Test Todo",
                "isTodoDoneStatus": false
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .body(todoJson)
            .when().post("/Todo")
            .then()
            .statusCode(201);

        // Then update its status
        given()
            .when().put("/todo/status/2/true")
            .then()
            .statusCode(200);
    }

    @Test
    void testDeleteTodoEndpoint() {
        // First add a todo
        String todoJson = """
            {
                "todoId": 3,
                "name": "Delete Test Todo",
                "isTodoDoneStatus": false
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .body(todoJson)
            .when().post("/Todo")
            .then()
            .statusCode(201);

        // Then delete it
        given()
            .queryParam("id", 3)
            .when().delete("/todo/delete")
            .then()
            .statusCode(200);
    }

    @Test
    void testHealthEndpoint() {
        given()
            .when().get("/health")
            .then()
            .statusCode(200);
    }

    @Test
    void testMetricsEndpoint() {
        given()
            .when().get("/metrics")
            .then()
            .statusCode(200);
    }
}

// Made with Bob

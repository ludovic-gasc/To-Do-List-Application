package com.geekster.project.ToDo.Application;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;

/**
 * Quarkus Test class.
 * 
 * Migration Notes:
 * - @SpringBootTest replaced with @QuarkusTest
 * - Quarkus uses REST Assured for testing REST endpoints
 * - Tests run with the application started in test mode
 * - Can use @TestHTTPEndpoint and @TestHTTPResource for endpoint testing
 * - Quarkus provides fast test startup with hot reload
 */
@QuarkusTest
class ToDoApplicationTests {

    @Test
    void contextLoads() {
        // Context loads successfully if this test runs
    }

    @Test
    void testGetAllTodosEndpoint() {
        given()
            .when().get("/todos")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    void testGetDoneTodosEndpoint() {
        given()
            .when().get("/Todo/done")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    void testGetPendingTodosEndpoint() {
        given()
            .when().get("/Todo/pending")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }
}

// Made with Bob

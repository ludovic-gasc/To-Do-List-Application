package com.geekster.project.ToDo.Application.E2E;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * End-to-End tests for Todo application.
 * Tests complete user scenarios from start to finish.
 * Simulates real-world usage patterns.
 */
@QuarkusTest
@DisplayName("Todo E2E Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TodoE2ETest {

    private static final String BASE_TODO_ID = "1000";

    @BeforeAll
    static void setupE2E() {
        System.out.println("Starting E2E Test Suite");
    }

    @AfterAll
    static void teardownE2E() {
        System.out.println("Completed E2E Test Suite");
    }

    @Nested
    @DisplayName("User Story: Daily Task Management")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class DailyTaskManagementStory {

        @Test
        @Order(1)
        @DisplayName("User starts their day and checks existing tasks")
        void userChecksExistingTasks() {
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON);
        }

        @Test
        @Order(2)
        @DisplayName("User adds morning tasks")
        void userAddsMorningTasks() {
            String[] morningTasks = {
                "Check emails",
                "Review pull requests",
                "Attend standup meeting"
            };

            for (int i = 0; i < morningTasks.length; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"%s\", \"isTodoDoneStatus\": false}", 
                        1000 + i, morningTasks[i]))
                    .when()
                        .post("/Todo")
                    .then()
                        .statusCode(201)
                        .body(containsString("New Todo Added"));
            }

            // Verify all tasks were added
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 1000 && it.todoId < 1003 }.size()", equalTo(3));
        }

        @Test
        @Order(3)
        @DisplayName("User checks pending tasks")
        void userChecksPendingTasks() {
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 1000 && it.todoId < 1003 }.size()", equalTo(3));
        }

        @Test
        @Order(4)
        @DisplayName("User completes first task")
        void userCompletesFirstTask() {
            given()
                .when()
                    .put("/todo/status/1000/true")
                .then()
                    .statusCode(200)
                    .body(containsString("Status updated"));

            // Verify task is now in done list
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 1000 }", notNullValue());
        }

        @Test
        @Order(5)
        @DisplayName("User adds afternoon tasks")
        void userAddsAfternoonTasks() {
            String[] afternoonTasks = {
                "Write documentation",
                "Fix bug #123"
            };

            for (int i = 0; i < afternoonTasks.length; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"%s\", \"isTodoDoneStatus\": false}", 
                        1003 + i, afternoonTasks[i]))
                    .when()
                        .post("/Todo")
                    .then()
                        .statusCode(201);
            }
        }

        @Test
        @Order(6)
        @DisplayName("User completes all morning tasks")
        void userCompletesAllMorningTasks() {
            // Complete remaining morning tasks
            given().when().put("/todo/status/1001/true").then().statusCode(200);
            given().when().put("/todo/status/1002/true").then().statusCode(200);

            // Verify all morning tasks are done
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 1000 && it.todoId < 1003 }.size()", equalTo(3));
        }

        @Test
        @Order(7)
        @DisplayName("User reviews end of day progress")
        void userReviewsEndOfDayProgress() {
            // Check all tasks
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 1000 && it.todoId < 1005 }.size()", equalTo(5));

            // Check completed tasks
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 1000 && it.todoId < 1003 }.size()", equalTo(3));

            // Check pending tasks
            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 1003 && it.todoId < 1005 }.size()", equalTo(2));
        }

        @Test
        @Order(8)
        @DisplayName("User cleans up completed tasks")
        void userCleansUpCompletedTasks() {
            // Delete completed morning tasks
            for (int i = 1000; i < 1003; i++) {
                given()
                    .queryParam("id", i)
                    .when()
                        .delete("/todo/delete")
                    .then()
                        .statusCode(200)
                        .body(containsString("Todo deleted"));
            }

            // Verify only afternoon tasks remain
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId == 1000 }", nullValue())
                    .body("find { it.todoId == 1001 }", nullValue())
                    .body("find { it.todoId == 1002 }", nullValue())
                    .body("find { it.todoId == 1003 }", notNullValue())
                    .body("find { it.todoId == 1004 }", notNullValue());
        }

        @Test
        @Order(9)
        @DisplayName("User completes and removes remaining tasks")
        void userCompletesAndRemovesRemainingTasks() {
            // Complete afternoon tasks
            given().when().put("/todo/status/1003/true").then().statusCode(200);
            given().when().put("/todo/status/1004/true").then().statusCode(200);

            // Remove all tasks
            given().queryParam("id", 1003).when().delete("/todo/delete").then().statusCode(200);
            given().queryParam("id", 1004).when().delete("/todo/delete").then().statusCode(200);

            // Verify cleanup
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId >= 1000 && it.todoId < 1005 }", nullValue());
        }
    }

    @Nested
    @DisplayName("User Story: Project Planning")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class ProjectPlanningStory {

        @Test
        @Order(1)
        @DisplayName("Project manager creates project tasks")
        void projectManagerCreatesProjectTasks() {
            String[] projectTasks = {
                "Define project scope",
                "Create technical design",
                "Set up development environment",
                "Implement core features",
                "Write unit tests",
                "Perform code review",
                "Deploy to staging",
                "User acceptance testing",
                "Deploy to production"
            };

            for (int i = 0; i < projectTasks.length; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"%s\", \"isTodoDoneStatus\": false}", 
                        2000 + i, projectTasks[i]))
                    .when()
                        .post("/Todo")
                    .then()
                        .statusCode(201);
            }

            // Verify all project tasks created
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 2000 && it.todoId < 2009 }.size()", equalTo(9));
        }

        @Test
        @Order(2)
        @DisplayName("Team completes planning phase")
        void teamCompletesPlanningPhase() {
            // Complete first two tasks
            given().when().put("/todo/status/2000/true").then().statusCode(200);
            given().when().put("/todo/status/2001/true").then().statusCode(200);

            // Verify planning tasks are done
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 2000 && it.todoId < 2002 }.size()", equalTo(2));
        }

        @Test
        @Order(3)
        @DisplayName("Team progresses through development")
        void teamProgressesThroughDevelopment() {
            // Complete development tasks
            for (int i = 2002; i <= 2004; i++) {
                given().when().put("/todo/status/" + i + "/true").then().statusCode(200);
            }

            // Check progress
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 2000 && it.todoId <= 2004 }.size()", equalTo(5));

            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 2005 && it.todoId < 2009 }.size()", equalTo(4));
        }

        @Test
        @Order(4)
        @DisplayName("Project reaches completion")
        void projectReachesCompletion() {
            // Complete all remaining tasks
            for (int i = 2005; i < 2009; i++) {
                given().when().put("/todo/status/" + i + "/true").then().statusCode(200);
            }

            // Verify all tasks completed
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 2000 && it.todoId < 2009 }.size()", equalTo(9));

            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 2000 && it.todoId < 2009 }.size()", equalTo(0));
        }

        @Test
        @Order(5)
        @DisplayName("Archive completed project")
        void archiveCompletedProject() {
            // Remove all project tasks
            for (int i = 2000; i < 2009; i++) {
                given()
                    .queryParam("id", i)
                    .when()
                        .delete("/todo/delete")
                    .then()
                        .statusCode(200);
            }

            // Verify project archived
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId >= 2000 && it.todoId < 2009 }", nullValue());
        }
    }

    @Nested
    @DisplayName("User Story: Error Recovery")
    class ErrorRecoveryStory {

        @Test
        @DisplayName("User attempts to update non-existent task")
        void userAttemptsToUpdateNonExistentTask() {
            given()
                .when()
                    .put("/todo/status/99999/true")
                .then()
                    .statusCode(404)
                    .body(containsString("not Found"));
        }

        @Test
        @DisplayName("User attempts to delete non-existent task")
        void userAttemptsToDeleteNonExistentTask() {
            given()
                .queryParam("id", 99999)
                .when()
                    .delete("/todo/delete")
                .then()
                    .statusCode(404)
                    .body(containsString("does not exist"));
        }

        @Test
        @DisplayName("User recovers from error and continues")
        void userRecoversFromErrorAndContinues() {
            // Try to update non-existent task
            given().when().put("/todo/status/99999/true").then().statusCode(404);

            // Create a valid task
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 3000, \"name\": \"Recovery Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            // Successfully update the valid task
            given()
                .when()
                    .put("/todo/status/3000/true")
                .then()
                    .statusCode(200);

            // Clean up
            given().queryParam("id", 3000).when().delete("/todo/delete").then().statusCode(200);
        }
    }

    @Nested
    @DisplayName("User Story: Bulk Operations")
    class BulkOperationsStory {

        @Test
        @DisplayName("User performs bulk task creation")
        void userPerformsBulkTaskCreation() {
            // Create 20 tasks rapidly
            for (int i = 4000; i < 4020; i++) {
                given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"todoId\": %d, \"name\": \"Bulk Task %d\", \"isTodoDoneStatus\": false}", 
                        i, i))
                    .when()
                        .post("/Todo")
                    .then()
                        .statusCode(201);
            }

            // Verify all created
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 4000 && it.todoId < 4020 }.size()", equalTo(20));
        }

        @Test
        @DisplayName("User performs bulk status updates")
        void userPerformsBulkStatusUpdates() {
            // Update first 10 to done
            for (int i = 4000; i < 4010; i++) {
                given().when().put("/todo/status/" + i + "/true").then().statusCode(200);
            }

            // Verify updates
            given()
                .when()
                    .get("/Todo/done")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 4000 && it.todoId < 4010 }.size()", equalTo(10));

            given()
                .when()
                    .get("/Todo/pending")
                .then()
                    .statusCode(200)
                    .body("findAll { it.todoId >= 4010 && it.todoId < 4020 }.size()", equalTo(10));
        }

        @Test
        @DisplayName("User performs bulk deletion")
        void userPerformsBulkDeletion() {
            // Delete all bulk tasks
            for (int i = 4000; i < 4020; i++) {
                given()
                    .queryParam("id", i)
                    .when()
                        .delete("/todo/delete")
                    .then()
                        .statusCode(200);
            }

            // Verify all deleted
            given()
                .when()
                    .get("/todos")
                .then()
                    .statusCode(200)
                    .body("find { it.todoId >= 4000 && it.todoId < 4020 }", nullValue());
        }
    }

    @Nested
    @DisplayName("Performance and Load Tests")
    class PerformanceTests {

        @Test
        @DisplayName("System handles high-frequency requests")
        void systemHandlesHighFrequencyRequests() {
            // Perform 50 rapid GET requests
            for (int i = 0; i < 50; i++) {
                given()
                    .when()
                        .get("/todos")
                    .then()
                        .statusCode(200)
                        .time(lessThan(1000L)); // Should respond within 1 second
            }
        }

        @Test
        @DisplayName("System maintains consistency under load")
        void systemMaintainsConsistencyUnderLoad() {
            // Create task
            given()
                .contentType(ContentType.JSON)
                .body("{\"todoId\": 5000, \"name\": \"Load Test Task\", \"isTodoDoneStatus\": false}")
                .when()
                    .post("/Todo")
                .then()
                    .statusCode(201);

            // Perform multiple reads
            for (int i = 0; i < 10; i++) {
                given()
                    .when()
                        .get("/todos")
                    .then()
                        .statusCode(200)
                        .body("find { it.todoId == 5000 }", notNullValue());
            }

            // Update and verify consistency
            given().when().put("/todo/status/5000/true").then().statusCode(200);

            for (int i = 0; i < 10; i++) {
                given()
                    .when()
                        .get("/Todo/done")
                    .then()
                        .statusCode(200)
                        .body("find { it.todoId == 5000 }", notNullValue());
            }

            // Clean up
            given().queryParam("id", 5000).when().delete("/todo/delete").then().statusCode(200);
        }
    }
}

// Made with Bob
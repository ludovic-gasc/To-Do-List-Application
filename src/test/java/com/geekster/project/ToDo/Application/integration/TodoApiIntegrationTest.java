package com.geekster.project.ToDo.Application.integration;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.fixtures.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Todo REST API endpoints.
 * Tests complete request-response flow with real Spring context.
 * Validates API contracts, error handling, and data persistence.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Todo API Integration Tests")
class TodoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepo todoRepo;

    @BeforeEach
    void setUp() {
        // Clear the in-memory list before each test
        todoRepo.getMyTodos().clear();
    }

    @Nested
    @DisplayName("GET /todos - Get All Todos")
    class GetAllTodosEndpointTests {

        @Test
        @DisplayName("Should return 200 OK with empty array initially")
        void getAllTodos_Initially_ShouldReturnEmptyArray() throws Exception {
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(0)))
                    .andExpect(jsonPath("$", is(empty())));
        }

        @Test
        @DisplayName("Should return 200 OK with all todos after adding some")
        void getAllTodos_AfterAddingTodos_ShouldReturnAllTodos() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Todo 1", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Todo 2", true));
            todoRepo.addTodos(TestFixtures.createTodo(3, "Todo 3", false));

            // When & Then
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].todoId", is(1)))
                    .andExpect(jsonPath("$[0].name", is("Todo 1")))
                    .andExpect(jsonPath("$[0].todoDoneStatus", is(false)))
                    .andExpect(jsonPath("$[1].todoId", is(2)))
                    .andExpect(jsonPath("$[1].name", is("Todo 2")))
                    .andExpect(jsonPath("$[1].todoDoneStatus", is(true)))
                    .andExpect(jsonPath("$[2].todoId", is(3)))
                    .andExpect(jsonPath("$[2].name", is("Todo 3")))
                    .andExpect(jsonPath("$[2].todoDoneStatus", is(false)));
        }

        @Test
        @DisplayName("Should return correct JSON structure")
        void getAllTodos_ShouldReturnCorrectJsonStructure() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createSinglePendingTodo());

            // When & Then
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].todoId").exists())
                    .andExpect(jsonPath("$[0].name").exists())
                    .andExpect(jsonPath("$[0].todoDoneStatus").exists())
                    .andExpect(jsonPath("$[0].todoId").isNumber())
                    .andExpect(jsonPath("$[0].name").isString())
                    .andExpect(jsonPath("$[0].todoDoneStatus").isBoolean());
        }

        @Test
        @DisplayName("Should handle large number of todos")
        void getAllTodos_WithManyTodos_ShouldReturnAll() throws Exception {
            // Given
            for (int i = 1; i <= 50; i++) {
                todoRepo.addTodos(TestFixtures.createTodo(i, "Todo " + i, i % 2 == 0));
            }

            // When & Then
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(50)));
        }
    }

    @Nested
    @DisplayName("GET /Todo/done - Get Completed Todos")
    class GetDoneTodosEndpointTests {

        @Test
        @DisplayName("Should return 200 OK with only completed todos")
        void getDoneTodos_ShouldReturnOnlyCompletedTodos() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Pending", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Done", true));
            todoRepo.addTodos(TestFixtures.createTodo(3, "Also Done", true));

            // When & Then
            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].todoDoneStatus", everyItem(is(true))))
                    .andExpect(jsonPath("$[0].todoId", is(2)))
                    .andExpect(jsonPath("$[1].todoId", is(3)));
        }

        @Test
        @DisplayName("Should return empty array when no completed todos")
        void getDoneTodos_WhenNoCompletedTodos_ShouldReturnEmptyArray() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Pending 1", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Pending 2", false));

            // When & Then
            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Should not include pending todos")
        void getDoneTodos_ShouldNotIncludePendingTodos() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Pending", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Done", true));

            // When & Then
            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].todoId", is(2)));
        }
    }

    @Nested
    @DisplayName("GET /Todo/pending - Get Pending Todos")
    class GetPendingTodosEndpointTests {

        @Test
        @DisplayName("Should return 200 OK with only pending todos")
        void getPendingTodos_ShouldReturnOnlyPendingTodos() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Pending 1", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Done", true));
            todoRepo.addTodos(TestFixtures.createTodo(3, "Pending 2", false));

            // When & Then
            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].todoDoneStatus", everyItem(is(false))))
                    .andExpect(jsonPath("$[0].todoId", is(1)))
                    .andExpect(jsonPath("$[1].todoId", is(3)));
        }

        @Test
        @DisplayName("Should return empty array when all todos are completed")
        void getPendingTodos_WhenAllCompleted_ShouldReturnEmptyArray() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Done 1", true));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Done 2", true));

            // When & Then
            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Should not include completed todos")
        void getPendingTodos_ShouldNotIncludeCompletedTodos() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Pending", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Done", true));

            // When & Then
            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].todoId", is(1)));
        }
    }

    @Nested
    @DisplayName("POST /Todo - Create New Todo")
    class CreateTodoEndpointTests {

        @Test
        @DisplayName("Should return 200 OK with success message and create todo")
        void createTodo_WithValidData_ShouldReturnSuccessAndCreateTodo() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "New Todo", false);

            // When & Then
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk())
                    .andExpect(content().string("New Todo Added"));

            // Verify todo was added
            assertThat(todoRepo.getMyTodos())
                    .hasSize(1)
                    .first()
                    .satisfies(todo -> {
                        assertThat(todo.getTodoId()).isEqualTo(1);
                        assertThat(todo.getName()).isEqualTo("New Todo");
                        assertThat(todo.isTodoDoneStatus()).isFalse();
                    });
        }

        @Test
        @DisplayName("Should create todo with completed status")
        void createTodo_WithCompletedStatus_ShouldCreateSuccessfully() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "Completed Todo", true);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos())
                    .hasSize(1)
                    .first()
                    .extracting(Todo::isTodoDoneStatus)
                    .isEqualTo(true);
        }

        @Test
        @DisplayName("Should accept all valid field values")
        void createTodo_WithAllValidFields_ShouldAccept() throws Exception {
            // Given
            String todoJson = """
                    {
                        "todoId": 42,
                        "name": "Valid Todo",
                        "todoDoneStatus": false
                    }
                    """;

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos()).hasSize(1);
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid JSON")
        void createTodo_WithInvalidJson_ShouldReturnBadRequest() throws Exception {
            // Given
            String invalidJson = TestFixtures.createInvalidJson();

            // When & Then
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            // Verify no todo was added
            assertThat(todoRepo.getMyTodos()).isEmpty();
        }

        @Test
        @DisplayName("Should handle special characters in name")
        void createTodo_WithSpecialCharacters_ShouldCreateSuccessfully() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "Todo @#$%^&*()", false);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos())
                    .hasSize(1)
                    .first()
                    .extracting(Todo::getName)
                    .isEqualTo("Todo @#$%^&*()");
        }

        @Test
        @DisplayName("Should handle very long names")
        void createTodo_WithLongName_ShouldCreateSuccessfully() throws Exception {
            // Given
            String longName = "A".repeat(500);
            String todoJson = TestFixtures.createTodoJson(1, longName, false);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos())
                    .hasSize(1)
                    .first()
                    .extracting(Todo::getName)
                    .asString()
                    .hasSize(500);
        }

        @Test
        @DisplayName("Should handle empty name string")
        void createTodo_WithEmptyName_ShouldCreateSuccessfully() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "", false);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos()).hasSize(1);
        }

        @Test
        @DisplayName("Should allow duplicate IDs")
        void createTodo_WithDuplicateId_ShouldCreateBoth() throws Exception {
            // Given
            String todo1Json = TestFixtures.createTodoJson(1, "First", false);
            String todo2Json = TestFixtures.createTodoJson(1, "Second", false);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todo1Json))
                    .andExpect(status().isOk());

            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todo2Json))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos()).hasSize(2);
        }

        @Test
        @DisplayName("Should handle negative IDs")
        void createTodo_WithNegativeId_ShouldCreateSuccessfully() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(-1, "Negative ID", false);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos()).hasSize(1);
        }

        @Test
        @DisplayName("Should handle zero ID")
        void createTodo_WithZeroId_ShouldCreateSuccessfully() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(0, "Zero ID", false);

            // When
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("PUT /todo/status/{id}/{status} - Update Todo Status")
    class UpdateTodoStatusEndpointTests {

        @Test
        @DisplayName("Should return 200 OK with success message and update status")
        void updateStatus_WithExistingId_ShouldReturnSuccessAndUpdate() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Test Todo", false));

            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Status updated for id: 1"));

            // Verify status was updated
            assertThat(todoRepo.getMyTodos())
                    .first()
                    .extracting(Todo::isTodoDoneStatus)
                    .isEqualTo(true);
        }

        @Test
        @DisplayName("Should return not found message for non-existent ID")
        void updateStatus_WithNonExistentId_ShouldReturnNotFound() throws Exception {
            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", 999, true))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Todo Id not Found"));
        }

        @Test
        @DisplayName("Should update status from false to true")
        void updateStatus_FromFalseToTrue_ShouldUpdate() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Pending", false));

            // When
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos().get(0).isTodoDoneStatus()).isTrue();
        }

        @Test
        @DisplayName("Should update status from true to false")
        void updateStatus_FromTrueToFalse_ShouldUpdate() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Done", true));

            // When
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, false))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos().get(0).isTodoDoneStatus()).isFalse();
        }

        @Test
        @DisplayName("Should update only the specified todo")
        void updateStatus_ShouldUpdateOnlySpecifiedTodo() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Todo 1", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Todo 2", false));
            todoRepo.addTodos(TestFixtures.createTodo(3, "Todo 3", false));

            // When
            mockMvc.perform(put("/todo/status/{id}/{status}", 2, true))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos().get(0).isTodoDoneStatus()).isFalse();
            assertThat(todoRepo.getMyTodos().get(1).isTodoDoneStatus()).isTrue();
            assertThat(todoRepo.getMyTodos().get(2).isTodoDoneStatus()).isFalse();
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid boolean value")
        void updateStatus_WithInvalidBoolean_ShouldReturnBadRequest() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Test", false));

            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, "invalid"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /todo/delete - Delete Todo")
    class DeleteTodoEndpointTests {

        @Test
        @DisplayName("Should return 200 OK with success message and delete todo")
        void deleteTodo_WithExistingId_ShouldReturnSuccessAndDelete() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "To Delete", false));

            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "1"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Todo deleted"));

            // Verify todo was deleted
            assertThat(todoRepo.getMyTodos()).isEmpty();
        }

        @Test
        @DisplayName("Should return error message for non-existent ID")
        void deleteTodo_WithNonExistentId_ShouldReturnError() throws Exception {
            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "999"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("The Todo u want to delete does not exist"));
        }

        @Test
        @DisplayName("Should not affect other todos when deleting")
        void deleteTodo_ShouldNotAffectOtherTodos() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Todo 1", false));
            todoRepo.addTodos(TestFixtures.createTodo(2, "Todo 2", false));
            todoRepo.addTodos(TestFixtures.createTodo(3, "Todo 3", false));

            // When
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "2"))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos())
                    .hasSize(2)
                    .extracting(Todo::getTodoId)
                    .containsExactly(1, 3);
        }

        @Test
        @DisplayName("Should return 400 Bad Request when id parameter is missing")
        void deleteTodo_WithoutIdParameter_ShouldReturnBadRequest() throws Exception {
            // When & Then
            mockMvc.perform(delete("/todo/delete"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid ID format")
        void deleteTodo_WithInvalidIdFormat_ShouldReturnBadRequest() throws Exception {
            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "invalid"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should handle deleting last todo")
        void deleteTodo_LastTodo_ShouldDeleteSuccessfully() throws Exception {
            // Given
            todoRepo.addTodos(TestFixtures.createTodo(1, "Only Todo", false));

            // When
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "1"))
                    .andExpect(status().isOk());

            // Then
            assertThat(todoRepo.getMyTodos()).isEmpty();
        }

        @Test
        @DisplayName("Should handle deleting from empty list")
        void deleteTodo_FromEmptyList_ShouldReturnError() throws Exception {
            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "1"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("The Todo u want to delete does not exist"));
        }
    }
}

// Made with Bob

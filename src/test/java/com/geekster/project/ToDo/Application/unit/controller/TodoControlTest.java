package com.geekster.project.ToDo.Application.unit.controller;

import com.geekster.project.ToDo.Application.Controller.TodoControl;
import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import com.geekster.project.ToDo.Application.fixtures.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for TodoControl REST controller.
 * Tests controller endpoints in isolation with mocked service layer.
 * Target Coverage: 85% line coverage
 */
@WebMvcTest(TodoControl.class)
@DisplayName("TodoControl Unit Tests")
class TodoControlTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TodoService todoService;

    @Nested
    @DisplayName("GET /todos - Get All Todos")
    class GetAllTodosTests {

        @Test
        @DisplayName("Should return 200 OK with all todos")
        void getAllTodos_ShouldReturnOkWithAllTodos() throws Exception {
            // Given
            List<Todo> todos = TestFixtures.createMixedTodos();
            when(todoService.getAllTodos()).thenReturn(todos);

            // When & Then
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].todoId", is(1)))
                    .andExpect(jsonPath("$[0].name", is("Buy groceries")))
                    .andExpect(jsonPath("$[0].todoDoneStatus", is(false)))
                    .andExpect(jsonPath("$[1].todoId", is(2)))
                    .andExpect(jsonPath("$[1].name", is("Complete project")))
                    .andExpect(jsonPath("$[1].todoDoneStatus", is(true)));

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should return 200 OK with empty array when no todos exist")
        void getAllTodos_WhenNoTodos_ShouldReturnEmptyArray() throws Exception {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoService.getAllTodos()).thenReturn(emptyList);

            // When & Then
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(0)))
                    .andExpect(jsonPath("$", is(empty())));

            verify(todoService, times(1)).getAllTodos();
        }

        @Test
        @DisplayName("Should call service method exactly once")
        void getAllTodos_ShouldCallServiceOnce() throws Exception {
            // Given
            when(todoService.getAllTodos()).thenReturn(TestFixtures.createEmptyTodoList());

            // When
            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk());

            // Then
            verify(todoService, times(1)).getAllTodos();
            verifyNoMoreInteractions(todoService);
        }
    }

    @Nested
    @DisplayName("GET /Todo/done - Get Completed Todos")
    class GetDoneTodosTests {

        @Test
        @DisplayName("Should return 200 OK with only completed todos")
        void getDoneTodos_ShouldReturnOnlyCompletedTodos() throws Exception {
            // Given
            List<Todo> completedTodos = TestFixtures.createCompletedTodos();
            when(todoService.getallDoneTodos()).thenReturn(completedTodos);

            // When & Then
            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[*].todoDoneStatus", everyItem(is(true))));

            verify(todoService, times(1)).getallDoneTodos();
        }

        @Test
        @DisplayName("Should return 200 OK with empty array when no completed todos")
        void getDoneTodos_WhenNoCompletedTodos_ShouldReturnEmptyArray() throws Exception {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoService.getallDoneTodos()).thenReturn(emptyList);

            // When & Then
            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(0)));

            verify(todoService, times(1)).getallDoneTodos();
        }

        @Test
        @DisplayName("Should call service getallDoneTodos method")
        void getDoneTodos_ShouldCallCorrectServiceMethod() throws Exception {
            // Given
            when(todoService.getallDoneTodos()).thenReturn(TestFixtures.createCompletedTodos());

            // When
            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk());

            // Then
            verify(todoService, times(1)).getallDoneTodos();
            verify(todoService, never()).getAllTodos();
            verify(todoService, never()).getAllNotDoneTodos();
        }
    }

    @Nested
    @DisplayName("GET /Todo/pending - Get Pending Todos")
    class GetPendingTodosTests {

        @Test
        @DisplayName("Should return 200 OK with only pending todos")
        void notDoneTodos_ShouldReturnOnlyPendingTodos() throws Exception {
            // Given
            List<Todo> pendingTodos = TestFixtures.createPendingTodos();
            when(todoService.getAllNotDoneTodos()).thenReturn(pendingTodos);

            // When & Then
            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[*].todoDoneStatus", everyItem(is(false))));

            verify(todoService, times(1)).getAllNotDoneTodos();
        }

        @Test
        @DisplayName("Should return 200 OK with empty array when no pending todos")
        void notDoneTodos_WhenNoPendingTodos_ShouldReturnEmptyArray() throws Exception {
            // Given
            List<Todo> emptyList = TestFixtures.createEmptyTodoList();
            when(todoService.getAllNotDoneTodos()).thenReturn(emptyList);

            // When & Then
            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(0)));

            verify(todoService, times(1)).getAllNotDoneTodos();
        }

        @Test
        @DisplayName("Should call service getAllNotDoneTodos method")
        void notDoneTodos_ShouldCallCorrectServiceMethod() throws Exception {
            // Given
            when(todoService.getAllNotDoneTodos()).thenReturn(TestFixtures.createPendingTodos());

            // When
            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk());

            // Then
            verify(todoService, times(1)).getAllNotDoneTodos();
            verify(todoService, never()).getAllTodos();
            verify(todoService, never()).getallDoneTodos();
        }
    }

    @Nested
    @DisplayName("POST /Todo - Create New Todo")
    class AddTodoTests {

        @Test
        @DisplayName("Should return 200 OK with success message when creating todo")
        void addTodo_WithValidData_ShouldReturnSuccessMessage() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "New Todo", false);
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk())
                    .andExpect(content().string("New Todo Added"));

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should accept todo with completed status")
        void addTodo_WithCompletedStatus_ShouldAccept() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "Completed Todo", true);
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk())
                    .andExpect(content().string("New Todo Added"));

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid JSON")
        void addTodo_WithInvalidJson_ShouldReturnBadRequest() throws Exception {
            // Given
            String invalidJson = TestFixtures.createInvalidJson();

            // When & Then
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verify(todoService, never()).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should accept todo with special characters in name")
        void addTodo_WithSpecialCharacters_ShouldAccept() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "Todo @#$%", false);
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            // When & Then
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }

        @Test
        @DisplayName("Should require Content-Type header")
        void addTodo_WithoutContentType_ShouldReturnUnsupportedMediaType() throws Exception {
            // Given
            String todoJson = TestFixtures.createTodoJson(1, "New Todo", false);

            // When & Then
            mockMvc.perform(post("/Todo")
                            .content(todoJson))
                    .andExpect(status().isUnsupportedMediaType());

            verify(todoService, never()).addTodos(any(Todo.class));
        }
    }

    @Nested
    @DisplayName("PUT /todo/status/{id}/{status} - Update Todo Status")
    class UpdateTodoStatusTests {

        @Test
        @DisplayName("Should return 200 OK with success message when updating status")
        void updateTodoStatus_WithValidId_ShouldReturnSuccessMessage() throws Exception {
            // Given
            Integer todoId = 1;
            boolean newStatus = true;
            when(todoService.updateTodoStatus(todoId, newStatus))
                    .thenReturn("Status updated for id: " + todoId);

            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", todoId, newStatus))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Status updated for id: " + todoId));

            verify(todoService, times(1)).updateTodoStatus(todoId, newStatus);
        }

        @Test
        @DisplayName("Should return not found message for non-existent ID")
        void updateTodoStatus_WithNonExistentId_ShouldReturnNotFoundMessage() throws Exception {
            // Given
            Integer nonExistentId = 999;
            when(todoService.updateTodoStatus(nonExistentId, true))
                    .thenReturn("Todo Id not Found");

            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", nonExistentId, true))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Todo Id not Found"));

            verify(todoService, times(1)).updateTodoStatus(nonExistentId, true);
        }

        @Test
        @DisplayName("Should accept status change to true")
        void updateTodoStatus_ToTrue_ShouldAccept() throws Exception {
            // Given
            when(todoService.updateTodoStatus(1, true))
                    .thenReturn("Status updated for id: 1");

            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                    .andExpect(status().isOk());

            verify(todoService, times(1)).updateTodoStatus(1, true);
        }

        @Test
        @DisplayName("Should accept status change to false")
        void updateTodoStatus_ToFalse_ShouldAccept() throws Exception {
            // Given
            when(todoService.updateTodoStatus(1, false))
                    .thenReturn("Status updated for id: 1");

            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, false))
                    .andExpect(status().isOk());

            verify(todoService, times(1)).updateTodoStatus(1, false);
        }

        @Test
        @DisplayName("Should pass correct parameters to service")
        void updateTodoStatus_ShouldPassCorrectParameters() throws Exception {
            // Given
            Integer todoId = 42;
            boolean status = true;
            when(todoService.updateTodoStatus(todoId, status))
                    .thenReturn("Status updated for id: " + todoId);

            // When
            mockMvc.perform(put("/todo/status/{id}/{status}", todoId, status))
                    .andExpect(status().isOk());

            // Then
            verify(todoService, times(1)).updateTodoStatus(todoId, status);
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid boolean value")
        void updateTodoStatus_WithInvalidBoolean_ShouldReturnBadRequest() throws Exception {
            // When & Then
            mockMvc.perform(put("/todo/status/{id}/{status}", 1, "invalid"))
                    .andExpect(status().isBadRequest());

            verify(todoService, never()).updateTodoStatus(anyInt(), anyBoolean());
        }
    }

    @Nested
    @DisplayName("DELETE /todo/delete - Delete Todo")
    class RemoveTodoTests {

        @Test
        @DisplayName("Should return 200 OK with success message when deleting todo")
        void removeTodo_WithValidId_ShouldReturnSuccessMessage() throws Exception {
            // Given
            Integer todoId = 1;
            when(todoService.removeTodo(todoId)).thenReturn("Todo deleted");

            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", String.valueOf(todoId)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Todo deleted"));

            verify(todoService, times(1)).removeTodo(todoId);
        }

        @Test
        @DisplayName("Should return error message for non-existent ID")
        void removeTodo_WithNonExistentId_ShouldReturnErrorMessage() throws Exception {
            // Given
            Integer nonExistentId = 999;
            when(todoService.removeTodo(nonExistentId))
                    .thenReturn("The Todo u want to delete does not exist");

            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", String.valueOf(nonExistentId)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("The Todo u want to delete does not exist"));

            verify(todoService, times(1)).removeTodo(nonExistentId);
        }

        @Test
        @DisplayName("Should require id query parameter")
        void removeTodo_WithoutIdParameter_ShouldReturnBadRequest() throws Exception {
            // When & Then
            mockMvc.perform(delete("/todo/delete"))
                    .andExpect(status().isBadRequest());

            verify(todoService, never()).removeTodo(anyInt());
        }

        @Test
        @DisplayName("Should pass correct ID to service")
        void removeTodo_ShouldPassCorrectIdToService() throws Exception {
            // Given
            Integer todoId = 42;
            when(todoService.removeTodo(todoId)).thenReturn("Todo deleted");

            // When
            mockMvc.perform(delete("/todo/delete")
                            .param("id", String.valueOf(todoId)))
                    .andExpect(status().isOk());

            // Then
            verify(todoService, times(1)).removeTodo(todoId);
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid ID format")
        void removeTodo_WithInvalidIdFormat_ShouldReturnBadRequest() throws Exception {
            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", "invalid"))
                    .andExpect(status().isBadRequest());

            verify(todoService, never()).removeTodo(anyInt());
        }

        @Test
        @DisplayName("Should handle large ID values")
        void removeTodo_WithLargeId_ShouldAccept() throws Exception {
            // Given
            Integer largeId = Integer.MAX_VALUE;
            when(todoService.removeTodo(largeId))
                    .thenReturn("The Todo u want to delete does not exist");

            // When & Then
            mockMvc.perform(delete("/todo/delete")
                            .param("id", String.valueOf(largeId)))
                    .andExpect(status().isOk());

            verify(todoService, times(1)).removeTodo(largeId);
        }
    }
}

// Made with Bob

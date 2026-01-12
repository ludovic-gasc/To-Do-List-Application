package com.geekster.project.ToDo.Application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.geekster.project.ToDo.Application.Controller.TodoControl;
import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour le Controller TodoControl
 * Objectif de couverture: 75%
 */
@WebMvcTest(TodoControl.class)
@DisplayName("Tests du Controller TodoControl")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TodoService todoService;

    @Autowired
    private ObjectMapper objectMapper;

    private List<Todo> sampleTodos;

    @BeforeEach
    void setUp() {
        sampleTodos = Arrays.asList(
            new Todo(1, "Task 1", false),
            new Todo(2, "Task 2", true),
            new Todo(3, "Task 3", false)
        );
    }

    @Test
    @DisplayName("GET /todos - Retourne toutes les tâches")
    void testGetAllTodos() throws Exception {
        // Given
        when(todoService.getAllTodos()).thenReturn(sampleTodos);

        // When & Then
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(jsonPath("$[0].todoId").value(1))
            .andExpect(jsonPath("$[0].name").value("Task 1"))
            .andExpect(jsonPath("$[0].todoDoneStatus").value(false))
            .andExpect(jsonPath("$[1].todoId").value(2))
            .andExpect(jsonPath("$[2].todoId").value(3));

        verify(todoService, times(1)).getAllTodos();
    }

    @Test
    @DisplayName("GET /todos - Retourne liste vide")
    void testGetAllTodosEmpty() throws Exception {
        // Given
        when(todoService.getAllTodos()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(0)));

        verify(todoService, times(1)).getAllTodos();
    }

    @Test
    @DisplayName("GET /Todo/done - Retourne tâches terminées")
    void testGetDoneTodos() throws Exception {
        // Given
        List<Todo> doneTodos = Arrays.asList(
            new Todo(2, "Task 2", true),
            new Todo(4, "Task 4", true)
        );
        when(todoService.getallDoneTodos()).thenReturn(doneTodos);

        // When & Then
        mockMvc.perform(get("/Todo/done"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].todoDoneStatus").value(true))
            .andExpect(jsonPath("$[1].todoDoneStatus").value(true));

        verify(todoService, times(1)).getallDoneTodos();
    }

    @Test
    @DisplayName("GET /Todo/done - Aucune tâche terminée")
    void testGetDoneTodosEmpty() throws Exception {
        // Given
        when(todoService.getallDoneTodos()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/Todo/done"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));

        verify(todoService, times(1)).getallDoneTodos();
    }

    @Test
    @DisplayName("GET /Todo/pending - Retourne tâches en attente")
    void testGetPendingTodos() throws Exception {
        // Given
        List<Todo> pendingTodos = Arrays.asList(
            new Todo(1, "Task 1", false),
            new Todo(3, "Task 3", false)
        );
        when(todoService.getAllNotDoneTodos()).thenReturn(pendingTodos);

        // When & Then
        mockMvc.perform(get("/Todo/pending"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].todoDoneStatus").value(false))
            .andExpect(jsonPath("$[1].todoDoneStatus").value(false));

        verify(todoService, times(1)).getAllNotDoneTodos();
    }

    @Test
    @DisplayName("GET /Todo/pending - Toutes les tâches terminées")
    void testGetPendingTodosEmpty() throws Exception {
        // Given
        when(todoService.getAllNotDoneTodos()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/Todo/pending"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));

        verify(todoService, times(1)).getAllNotDoneTodos();
    }

    @Test
    @DisplayName("POST /Todo - Crée une nouvelle tâche")
    void testAddTodo() throws Exception {
        // Given
        Todo newTodo = new Todo(1, "New Task", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newTodo)))
            .andExpect(status().isOk())
            .andExpect(content().string("New Todo Added"));

        verify(todoService, times(1)).addTodos(any(Todo.class));
    }

    @Test
    @DisplayName("POST /Todo - Avec données valides")
    void testAddTodoWithValidData() throws Exception {
        // Given
        Todo validTodo = new Todo(42, "Valid Task", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        String todoJson = objectMapper.writeValueAsString(validTodo);

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todoJson))
            .andExpect(status().isOk())
            .andExpect(content().string("New Todo Added"));
    }

    @Test
    @DisplayName("POST /Todo - Avec ID null")
    void testAddTodoWithNullId() throws Exception {
        // Given
        Todo todoWithNullId = new Todo(null, "Task", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(todoWithNullId)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /Todo - Avec name null")
    void testAddTodoWithNullName() throws Exception {
        // Given
        Todo todoWithNullName = new Todo(1, null, false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(todoWithNullName)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /Todo - Avec name vide")
    void testAddTodoWithEmptyName() throws Exception {
        // Given
        Todo todoWithEmptyName = new Todo(1, "", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(todoWithEmptyName)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /Todo - Avec caractères spéciaux")
    void testAddTodoWithSpecialCharacters() throws Exception {
        // Given
        Todo todoWithSpecialChars = new Todo(1, "Task with émojis 🎉 & <html>", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(todoWithSpecialChars)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /todo/status/{id}/{status} - Met à jour le statut avec succès")
    void testUpdateTodoStatus() throws Exception {
        // Given
        when(todoService.updateTodoStatus(1, true)).thenReturn("Status updated for id: 1");

        // When & Then
        mockMvc.perform(put("/todo/status/1/true"))
            .andExpect(status().isOk())
            .andExpect(content().string("Status updated for id: 1"));

        verify(todoService, times(1)).updateTodoStatus(1, true);
    }

    @Test
    @DisplayName("PUT /todo/status/{id}/{status} - ID inexistant")
    void testUpdateNonExistentTodo() throws Exception {
        // Given
        when(todoService.updateTodoStatus(999, true)).thenReturn("Todo Id not Found");

        // When & Then
        mockMvc.perform(put("/todo/status/999/true"))
            .andExpect(status().isOk())
            .andExpect(content().string("Todo Id not Found"));

        verify(todoService, times(1)).updateTodoStatus(999, true);
    }

    @Test
    @DisplayName("PUT /todo/status/{id}/{status} - Change à true")
    void testUpdateTodoStatusToTrue() throws Exception {
        // Given
        when(todoService.updateTodoStatus(1, true)).thenReturn("Status updated for id: 1");

        // When & Then
        mockMvc.perform(put("/todo/status/1/true"))
            .andExpect(status().isOk());

        verify(todoService, times(1)).updateTodoStatus(1, true);
    }

    @Test
    @DisplayName("PUT /todo/status/{id}/{status} - Change à false")
    void testUpdateTodoStatusToFalse() throws Exception {
        // Given
        when(todoService.updateTodoStatus(2, false)).thenReturn("Status updated for id: 2");

        // When & Then
        mockMvc.perform(put("/todo/status/2/false"))
            .andExpect(status().isOk());

        verify(todoService, times(1)).updateTodoStatus(2, false);
    }

    @Test
    @DisplayName("PUT /todo/status/{id}/{status} - Avec ID négatif")
    void testUpdateTodoStatusWithNegativeId() throws Exception {
        // Given
        when(todoService.updateTodoStatus(-1, true)).thenReturn("Status updated for id: -1");

        // When & Then
        mockMvc.perform(put("/todo/status/-1/true"))
            .andExpect(status().isOk());

        verify(todoService, times(1)).updateTodoStatus(-1, true);
    }

    @Test
    @DisplayName("DELETE /todo/delete?id={id} - Supprime avec succès")
    void testDeleteTodo() throws Exception {
        // Given
        when(todoService.removeTodo(1)).thenReturn("Todo deleted");

        // When & Then
        mockMvc.perform(delete("/todo/delete")
                .param("id", "1"))
            .andExpect(status().isOk())
            .andExpect(content().string("Todo deleted"));

        verify(todoService, times(1)).removeTodo(1);
    }

    @Test
    @DisplayName("DELETE /todo/delete?id={id} - ID inexistant")
    void testDeleteNonExistentTodo() throws Exception {
        // Given
        when(todoService.removeTodo(999)).thenReturn("The Todo u want to delete does not exist");

        // When & Then
        mockMvc.perform(delete("/todo/delete")
                .param("id", "999"))
            .andExpect(status().isOk())
            .andExpect(content().string("The Todo u want to delete does not exist"));

        verify(todoService, times(1)).removeTodo(999);
    }

    @Test
    @DisplayName("DELETE /todo/delete?id={id} - Avec ID négatif")
    void testDeleteTodoWithNegativeId() throws Exception {
        // Given
        when(todoService.removeTodo(-1)).thenReturn("Todo deleted");

        // When & Then
        mockMvc.perform(delete("/todo/delete")
                .param("id", "-1"))
            .andExpect(status().isOk());

        verify(todoService, times(1)).removeTodo(-1);
    }

    @Test
    @DisplayName("Test de tous les endpoints retournent JSON")
    void testAllEndpointsReturnJson() throws Exception {
        // Given
        when(todoService.getAllTodos()).thenReturn(sampleTodos);
        when(todoService.getallDoneTodos()).thenReturn(Collections.emptyList());
        when(todoService.getAllNotDoneTodos()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/todos"))
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/Todo/done"))
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/Todo/pending"))
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Test workflow complet via API")
    void testCompleteWorkflowViaApi() throws Exception {
        // Given
        Todo newTodo = new Todo(1, "Test Task", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");
        when(todoService.updateTodoStatus(1, true)).thenReturn("Status updated for id: 1");
        when(todoService.removeTodo(1)).thenReturn("Todo deleted");

        // When & Then
        // 1. Create
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newTodo)))
            .andExpect(status().isOk());

        // 2. Update
        mockMvc.perform(put("/todo/status/1/true"))
            .andExpect(status().isOk());

        // 3. Delete
        mockMvc.perform(delete("/todo/delete").param("id", "1"))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /Todo - Avec name très long")
    void testAddTodoWithVeryLongName() throws Exception {
        // Given
        String longName = "A".repeat(10000);
        Todo todoWithLongName = new Todo(1, longName, false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(todoWithLongName)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /todo/status/{id}/{status} - Plusieurs mises à jour")
    void testMultipleStatusUpdates() throws Exception {
        // Given
        when(todoService.updateTodoStatus(anyInt(), anyBoolean())).thenReturn("Status updated");

        // When & Then
        mockMvc.perform(put("/todo/status/1/true")).andExpect(status().isOk());
        mockMvc.perform(put("/todo/status/1/false")).andExpect(status().isOk());
        mockMvc.perform(put("/todo/status/1/true")).andExpect(status().isOk());

        verify(todoService, times(3)).updateTodoStatus(anyInt(), anyBoolean());
    }

    @Test
    @DisplayName("Test avec grande liste de tâches")
    void testWithLargeListOfTodos() throws Exception {
        // Given
        List<Todo> largeTodoList = new java.util.ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            largeTodoList.add(new Todo(i, "Task " + i, i % 2 == 0));
        }
        when(todoService.getAllTodos()).thenReturn(largeTodoList);

        // When & Then
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1000)));
    }

    @Test
    @DisplayName("POST /Todo - Avec ID maximum")
    void testAddTodoWithMaxId() throws Exception {
        // Given
        Todo todoWithMaxId = new Todo(Integer.MAX_VALUE, "Max ID Task", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(todoWithMaxId)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Test de la cohérence des réponses")
    void testResponseConsistency() throws Exception {
        // Given
        when(todoService.getAllTodos()).thenReturn(sampleTodos);

        // When & Then - Appeler plusieurs fois
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
        }

        verify(todoService, times(5)).getAllTodos();
    }

    @Test
    @DisplayName("Test des endpoints avec différentes casses")
    void testEndpointCaseSensitivity() throws Exception {
        // Given
        when(todoService.getAllTodos()).thenReturn(sampleTodos);

        // When & Then - /todos fonctionne
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk());

        // /Todo/done fonctionne
        when(todoService.getallDoneTodos()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/Todo/done"))
            .andExpect(status().isOk());
    }
}

// Made with Bob

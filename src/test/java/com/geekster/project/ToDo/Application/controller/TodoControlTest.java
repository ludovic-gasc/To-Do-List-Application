package com.geekster.project.ToDo.Application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.geekster.project.ToDo.Application.Controller.TodoControl;
import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoControl.class)
@DisplayName("TodoControl — MockMvc integration tests")
class TodoControlTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TodoService todoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Todo todoDone;
    private Todo todoPending;

    @BeforeEach
    void setUp() {
        todoDone    = new Todo(1, "Acheter du lait", true);
        todoPending = new Todo(2, "Faire du sport",  false);
    }

    // -------------------------------------------------------------------------
    // GET /todos
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("GET /todos")
    class GetAllTodos {

        @Test
        @DisplayName("200 OK — returns the full list as JSON")
        void shouldReturnAllTodosAsJson() throws Exception {
            List<Todo> todos = Arrays.asList(todoDone, todoPending);
            when(todoService.getAllTodos()).thenReturn(todos);

            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].todoId", is(1)))
                    .andExpect(jsonPath("$[0].name", is("Acheter du lait")))
                    .andExpect(jsonPath("$[0].todoDoneStatus", is(true)))
                    .andExpect(jsonPath("$[1].todoId", is(2)));
        }

        @Test
        @DisplayName("200 OK — returns an empty array when there are no todos")
        void shouldReturnEmptyArrayWhenNoTodos() throws Exception {
            when(todoService.getAllTodos()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/todos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    // -------------------------------------------------------------------------
    // GET /Todo/done
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("GET /Todo/done")
    class GetDoneTodos {

        @Test
        @DisplayName("200 OK — returns only completed todos")
        void shouldReturnDoneTodos() throws Exception {
            when(todoService.getallDoneTodos()).thenReturn(Collections.singletonList(todoDone));

            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].todoDoneStatus", is(true)));
        }

        @Test
        @DisplayName("200 OK — returns an empty array when no todo is completed")
        void shouldReturnEmptyWhenNoneDone() throws Exception {
            when(todoService.getallDoneTodos()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/Todo/done"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    // -------------------------------------------------------------------------
    // GET /Todo/pending
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("GET /Todo/pending")
    class GetPendingTodos {

        @Test
        @DisplayName("200 OK — returns only pending todos")
        void shouldReturnPendingTodos() throws Exception {
            when(todoService.getAllNotDoneTodos()).thenReturn(Collections.singletonList(todoPending));

            mockMvc.perform(get("/Todo/pending"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].todoDoneStatus", is(false)));
        }
    }

    // -------------------------------------------------------------------------
    // POST /Todo
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("POST /Todo")
    class AddTodo {

        @Test
        @DisplayName("200 OK — creates a todo and returns the confirmation message")
        void shouldAddTodoAndReturnMessage() throws Exception {
            Todo newTodo = new Todo(3, "Nouvelle tâche", false);
            when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");

            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(newTodo)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("New Todo Added"));

            verify(todoService, times(1)).addTodos(any(Todo.class));
        }
    }

    // -------------------------------------------------------------------------
    // PUT /todo/status/{id}/{status}
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("PUT /todo/status/{id}/{status}")
    class UpdateTodoStatus {

        @Test
        @DisplayName("200 OK — updates the status of an existing todo")
        void shouldUpdateStatusForExistingTodo() throws Exception {
            when(todoService.updateTodoStatus(eq(2), eq(true)))
                    .thenReturn("Status updated for id: 2");

            mockMvc.perform(put("/todo/status/2/true"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Status updated for id: 2"));
        }

        @Test
        @DisplayName("200 OK — returns an error message when the id does not exist")
        void shouldReturnErrorForUnknownId() throws Exception {
            when(todoService.updateTodoStatus(eq(99), eq(false)))
                    .thenReturn("Todo Id not Found");

            mockMvc.perform(put("/todo/status/99/false"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Todo Id not Found"));
        }
    }

    // -------------------------------------------------------------------------
    // DELETE /todo/delete?id={id}
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("DELETE /todo/delete")
    class DeleteTodo {

        @Test
        @DisplayName("200 OK — deletes an existing todo")
        void shouldDeleteExistingTodo() throws Exception {
            when(todoService.removeTodo(1)).thenReturn("Todo deleted");

            mockMvc.perform(delete("/todo/delete").param("id", "1"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Todo deleted"));
        }

        @Test
        @DisplayName("200 OK — returns an error message when the todo does not exist")
        void shouldReturnErrorForNonExistentTodo() throws Exception {
            when(todoService.removeTodo(42))
                    .thenReturn("The Todo u want to delete does not exist");

            mockMvc.perform(delete("/todo/delete").param("id", "42"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("The Todo u want to delete does not exist"));
        }
    }

    // -------------------------------------------------------------------------
    // GET /todos/search
    // -------------------------------------------------------------------------
    @Nested
    @DisplayName("GET /todos/search")
    class SearchTodos {
    
            @Test
            @DisplayName("200 OK — returns matching todos for a simple keyword")
            void shouldReturnMatchingTodos() throws Exception {
                when(todoService.searchTodos("sport")).thenReturn(Collections.singletonList(todoPending));
    
                mockMvc.perform(get("/todos/search").param("q", "sport"))
                        .andExpect(status().isOk())
                        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                        .andExpect(jsonPath("$", hasSize(1)))
                        .andExpect(jsonPath("$[0].todoId", is(2)))
                        .andExpect(jsonPath("$[0].name", is("Faire du sport")))
                        .andExpect(jsonPath("$[0].todoDoneStatus", is(false)));
            }
    
            @Test
            @DisplayName("200 OK — search is case-insensitive (SPORT matches 'Faire du sport')")
            void caseInsensitiveSearch() throws Exception {
                when(todoService.searchTodos("SPORT")).thenReturn(Collections.singletonList(todoPending));
    
                mockMvc.perform(get("/todos/search").param("q", "SPORT"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(1)))
                        .andExpect(jsonPath("$[0].name", is("Faire du sport")));
            }
    
            @Test
            @DisplayName("200 OK — returns empty array (not 404) when no todo matches")
            void noMatchReturns200EmptyArray() throws Exception {
                when(todoService.searchTodos("xyz123")).thenReturn(Collections.emptyList());
    
                mockMvc.perform(get("/todos/search").param("q", "xyz123"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(0)));
            }
    
            @Test
            @DisplayName("200 OK — blank keyword returns the full list")
            void blankQueryReturnsAll() throws Exception {
                List<Todo> all = Arrays.asList(todoDone, todoPending);
                when(todoService.searchTodos("")).thenReturn(all);
    
                mockMvc.perform(get("/todos/search").param("q", ""))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(2)));
            }
    
            @Test
            @DisplayName("200 OK — substring keyword matching a common word returns multiple todos")
            void substringQueryReturnsMultiple() throws Exception {
                List<Todo> both = Arrays.asList(todoDone, todoPending);
                when(todoService.searchTodos("du")).thenReturn(both);
    
                mockMvc.perform(get("/todos/search").param("q", "du"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(2)));
            }
    
            @Test
            @DisplayName("200 OK — service is called exactly once with the query parameter value")
            void serviceCalledOnceWithCorrectParam() throws Exception {
                when(todoService.searchTodos("lait")).thenReturn(Collections.singletonList(todoDone));
    
                mockMvc.perform(get("/todos/search").param("q", "lait"))
                        .andExpect(status().isOk());
    
                verify(todoService, times(1)).searchTodos("lait");
            }
    
            @Test
            @DisplayName("200 OK — Unicode emoji keyword is forwarded as-is to the service")
            void unicodeEmojiKeywordForwardedToService() throws Exception {
                Todo emojiTodo = new Todo(3, "🏋️ Aller à la salle de sport", false);
                when(todoService.searchTodos("🏋️")).thenReturn(Collections.singletonList(emojiTodo));
    
                mockMvc.perform(get("/todos/search").param("q", "🏋️"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(1)))
                        .andExpect(jsonPath("$[0].name", is("🏋️ Aller à la salle de sport")));
            }
    
            @Test
            @DisplayName("200 OK — Unicode CJK keyword (Japanese) is forwarded and matched correctly")
            void unicodeCJKKeywordForwardedToService() throws Exception {
                Todo japaneseTodo = new Todo(4, "日本語のタスク", false);
                when(todoService.searchTodos("タスク")).thenReturn(Collections.singletonList(japaneseTodo));
    
                mockMvc.perform(get("/todos/search").param("q", "タスク"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(1)))
                        .andExpect(jsonPath("$[0].name", is("日本語のタスク")));
            }
    
            @Test
            @DisplayName("200 OK — keyword with regex metacharacters is passed safely to the service")
            void regexMetacharactersInQueryParam() throws Exception {
                Todo specialTodo = new Todo(5, "Pay 100$ bill (urgent)", false);
                when(todoService.searchTodos("100$")).thenReturn(Collections.singletonList(specialTodo));
    
                mockMvc.perform(get("/todos/search").param("q", "100$"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$", hasSize(1)))
                        .andExpect(jsonPath("$[0].name", is("Pay 100$ bill (urgent)")));
        }
    }
}

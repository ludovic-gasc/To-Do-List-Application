package com.geekster.project.ToDo.Application.integration;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import com.geekster.project.ToDo.Application.fixtures.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
 * End-to-end workflow tests for Todo application.
 * Tests complete user scenarios and multi-step workflows.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Todo Workflow Integration Tests")
class TodoWorkflowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepo todoRepo;

    @BeforeEach
    void setUp() {
        todoRepo.getMyTodos().clear();
    }

    @Test
    @DisplayName("Complete Todo Lifecycle: Create → Verify → Update → Verify → Delete → Verify")
    void completeTodoLifecycle_ShouldWorkCorrectly() throws Exception {
        // Step 1: Create a new todo
        String todoJson = TestFixtures.createTodoJson(1, "Complete lifecycle test", false);
        
        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(todoJson))
                .andExpect(status().isOk())
                .andExpect(content().string("New Todo Added"));

        // Step 2: Verify todo appears in all todos list
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(1)))
                .andExpect(jsonPath("$[0].name", is("Complete lifecycle test")))
                .andExpect(jsonPath("$[0].todoDoneStatus", is(false)));

        // Step 3: Verify todo appears in pending list
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(1)));

        // Step 4: Verify todo does NOT appear in done list
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 5: Update todo status to completed
        mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                .andExpect(status().isOk())
                .andExpect(content().string("Status updated for id: 1"));

        // Step 6: Verify todo now appears in done list
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(1)))
                .andExpect(jsonPath("$[0].todoDoneStatus", is(true)));

        // Step 7: Verify todo does NOT appear in pending list anymore
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 8: Delete the todo
        mockMvc.perform(delete("/todo/delete")
                        .param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Todo deleted"));

        // Step 9: Verify todo is completely removed
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 10: Verify repository is empty
        assertThat(todoRepo.getMyTodos()).isEmpty();
    }

    @Test
    @DisplayName("Multiple Todos Management: Create → Filter → Update → Delete → Verify")
    void multipleTodosManagement_ShouldWorkCorrectly() throws Exception {
        // Step 1: Create multiple todos
        String todo1Json = TestFixtures.createTodoJson(1, "Buy groceries", false);
        String todo2Json = TestFixtures.createTodoJson(2, "Write report", false);
        String todo3Json = TestFixtures.createTodoJson(3, "Call client", true);
        String todo4Json = TestFixtures.createTodoJson(4, "Review code", false);

        mockMvc.perform(post("/Todo").contentType(MediaType.APPLICATION_JSON).content(todo1Json))
                .andExpect(status().isOk());
        mockMvc.perform(post("/Todo").contentType(MediaType.APPLICATION_JSON).content(todo2Json))
                .andExpect(status().isOk());
        mockMvc.perform(post("/Todo").contentType(MediaType.APPLICATION_JSON).content(todo3Json))
                .andExpect(status().isOk());
        mockMvc.perform(post("/Todo").contentType(MediaType.APPLICATION_JSON).content(todo4Json))
                .andExpect(status().isOk());

        // Step 2: Verify all todos are created
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        // Step 3: Filter by pending todos (should be 3)
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(1, 2, 4)));

        // Step 4: Filter by done todos (should be 1)
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(3)));

        // Step 5: Update some todos to completed
        mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                .andExpect(status().isOk());
        mockMvc.perform(put("/todo/status/{id}/{status}", 2, true))
                .andExpect(status().isOk());

        // Step 6: Verify updated filter results
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(1, 2, 3)));

        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(4)));

        // Step 7: Delete some todos
        mockMvc.perform(delete("/todo/delete").param("id", "1"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/todo/delete").param("id", "3"))
                .andExpect(status().isOk());

        // Step 8: Verify final state
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(2, 4)));

        // Step 9: Verify repository state
        assertThat(todoRepo.getMyTodos())
                .hasSize(2)
                .extracting(Todo::getTodoId)
                .containsExactlyInAnyOrder(2, 4);
    }

    @Test
    @DisplayName("Status Toggle Workflow: Pending → Done → Pending")
    void statusToggleWorkflow_ShouldWorkCorrectly() throws Exception {
        // Step 1: Create a pending todo
        String todoJson = TestFixtures.createTodoJson(1, "Toggle test", false);
        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(todoJson))
                .andExpect(status().isOk());

        // Step 2: Verify it's in pending list
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Step 3: Mark as done
        mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                .andExpect(status().isOk());

        // Step 4: Verify it's in done list
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Step 5: Mark as pending again
        mockMvc.perform(put("/todo/status/{id}/{status}", 1, false))
                .andExpect(status().isOk());

        // Step 6: Verify it's back in pending list
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Step 7: Verify it's not in done list
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Bulk Operations Workflow: Create Many → Update Many → Delete Many")
    void bulkOperationsWorkflow_ShouldWorkCorrectly() throws Exception {
        // Step 1: Create 10 todos
        for (int i = 1; i <= 10; i++) {
            String todoJson = TestFixtures.createTodoJson(i, "Todo " + i, false);
            mockMvc.perform(post("/Todo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(todoJson))
                    .andExpect(status().isOk());
        }

        // Step 2: Verify all created
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        // Step 3: Update even-numbered todos to completed
        for (int i = 2; i <= 10; i += 2) {
            mockMvc.perform(put("/todo/status/{id}/{status}", i, true))
                    .andExpect(status().isOk());
        }

        // Step 4: Verify filtering works correctly
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        // Step 5: Delete completed todos
        for (int i = 2; i <= 10; i += 2) {
            mockMvc.perform(delete("/todo/delete").param("id", String.valueOf(i)))
                    .andExpect(status().isOk());
        }

        // Step 6: Verify only pending todos remain
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Error Recovery Workflow: Invalid Operations Should Not Corrupt State")
    void errorRecoveryWorkflow_ShouldMaintainDataIntegrity() throws Exception {
        // Step 1: Create a valid todo
        String todoJson = TestFixtures.createTodoJson(1, "Valid todo", false);
        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(todoJson))
                .andExpect(status().isOk());

        // Step 2: Try to update non-existent todo (should fail gracefully)
        mockMvc.perform(put("/todo/status/{id}/{status}", 999, true))
                .andExpect(status().isOk())
                .andExpect(content().string("Todo Id not Found"));

        // Step 3: Verify original todo is unchanged
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(1)))
                .andExpect(jsonPath("$[0].todoDoneStatus", is(false)));

        // Step 4: Try to delete non-existent todo
        mockMvc.perform(delete("/todo/delete").param("id", "999"))
                .andExpect(status().isOk())
                .andExpect(content().string("The Todo u want to delete does not exist"));

        // Step 5: Verify original todo still exists
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Step 6: Try to create todo with invalid JSON
        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestFixtures.createInvalidJson()))
                .andExpect(status().isBadRequest());

        // Step 7: Verify original todo still exists and is the only one
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(1)));

        // Step 8: Verify repository integrity
        assertThat(todoRepo.getMyTodos())
                .hasSize(1)
                .first()
                .satisfies(todo -> {
                    assertThat(todo.getTodoId()).isEqualTo(1);
                    assertThat(todo.getName()).isEqualTo("Valid todo");
                    assertThat(todo.isTodoDoneStatus()).isFalse();
                });
    }

    @Test
    @DisplayName("Empty State Workflow: Operations on Empty List")
    void emptyStateWorkflow_ShouldHandleGracefully() throws Exception {
        // Step 1: Verify initial empty state
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 2: Try to get done todos from empty list
        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 3: Try to get pending todos from empty list
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 4: Try to update non-existent todo
        mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                .andExpect(status().isOk())
                .andExpect(content().string("Todo Id not Found"));

        // Step 5: Try to delete from empty list
        mockMvc.perform(delete("/todo/delete").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("The Todo u want to delete does not exist"));

        // Step 6: Verify list is still empty
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Step 7: Add a todo to recover from empty state
        String todoJson = TestFixtures.createTodoJson(1, "First todo", false);
        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(todoJson))
                .andExpect(status().isOk());

        // Step 8: Verify list now has one todo
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("Complex Filtering Workflow: Mixed Status Operations")
    void complexFilteringWorkflow_ShouldWorkCorrectly() throws Exception {
        // Step 1: Create todos with mixed statuses
        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestFixtures.createTodoJson(1, "Pending 1", false)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestFixtures.createTodoJson(2, "Done 1", true)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestFixtures.createTodoJson(3, "Pending 2", false)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/Todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestFixtures.createTodoJson(4, "Done 2", true)))
                .andExpect(status().isOk());

        // Step 2: Verify initial filtering
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(1, 3)));

        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(2, 4)));

        // Step 3: Change one pending to done
        mockMvc.perform(put("/todo/status/{id}/{status}", 1, true))
                .andExpect(status().isOk());

        // Step 4: Verify updated filtering
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].todoId", is(3)));

        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(1, 2, 4)));

        // Step 5: Change one done to pending
        mockMvc.perform(put("/todo/status/{id}/{status}", 2, false))
                .andExpect(status().isOk());

        // Step 6: Verify final filtering
        mockMvc.perform(get("/Todo/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(2, 3)));

        mockMvc.perform(get("/Todo/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].todoId", containsInAnyOrder(1, 4)));
    }
}

// Made with Bob

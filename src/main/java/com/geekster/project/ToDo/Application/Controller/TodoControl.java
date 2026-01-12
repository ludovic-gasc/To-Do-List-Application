package com.geekster.project.ToDo.Application.Controller;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/**
 * Todo REST Controller.
 * 
 * Migration Notes:
 * - @RestController replaced with @Path (JAX-RS)
 * - @Autowired replaced with @Inject (CDI injection)
 * - @GetMapping replaced with @GET
 * - @PostMapping replaced with @POST
 * - @PutMapping replaced with @PUT
 * - @DeleteMapping replaced with @DELETE
 * - @RequestBody replaced with method parameter (automatic in JAX-RS)
 * - @PathVariable replaced with @PathParam
 * - @RequestParam replaced with @QueryParam
 * - Added @Produces and @Consumes for content negotiation
 * - Added OpenAPI annotations for API documentation
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Todo API", description = "Operations for managing todos")
public class TodoControl {

    @Inject
    TodoService todoService;

    @GET
    @Path("/todos")
    @Operation(summary = "Get all todos", description = "Retrieves all todo items")
    public List<Todo> getAllTodos() {
        return todoService.getAllTodos();
    }

    @GET
    @Path("/Todo/done")
    @Operation(summary = "Get completed todos", description = "Retrieves all completed todo items")
    public List<Todo> getDoneTodos() {
        return todoService.getallDoneTodos();
    }

    @GET
    @Path("/Todo/pending")
    @Operation(summary = "Get pending todos", description = "Retrieves all pending todo items")
    public List<Todo> notDoneTodos() {
        return todoService.getAllNotDoneTodos();
    }

    @POST
    @Path("/Todo")
    @Operation(summary = "Add new todo", description = "Creates a new todo item")
    public String addTodo(Todo todo) {
        return todoService.addTodos(todo);
    }

    @PUT
    @Path("/todo/status/{id}/{status}")
    @Operation(summary = "Update todo status", description = "Updates the completion status of a todo item")
    public String updateTodoStatus(@PathParam("id") Integer id, @PathParam("status") boolean status) {
        return todoService.updateTodoStatus(id, status);
    }

    @DELETE
    @Path("/todo/delete")
    @Operation(summary = "Delete todo", description = "Deletes a todo item by ID")
    public String removeTodo(@QueryParam("id") Integer id) {
        return todoService.removeTodo(id);
    }
}

// Made with Bob

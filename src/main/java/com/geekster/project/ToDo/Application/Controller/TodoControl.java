package com.geekster.project.ToDo.Application.Controller;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/**
 * REST Controller for Todo operations.
 * Migrated from Spring @RestController to JAX-RS @Path.
 * Uses CDI @Inject instead of Spring @Autowired.
 * Uses JAX-RS annotations (@GET, @POST, @PUT, @DELETE) instead of Spring Web annotations.
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Todo API", description = "Operations for managing todos")
public class TodoControl {

    @Inject
    TodoService todoService;

    /**
     * Get all todos.
     * @return List of all todos
     */
    @GET
    @Path("/todos")
    @Operation(summary = "Get all todos", description = "Retrieve all todo items")
    public List<Todo> getAllTodos() {
        return todoService.getAllTodos();
    }

    /**
     * Get all completed todos.
     * @return List of completed todos
     */
    @GET
    @Path("/Todo/done")
    @Operation(summary = "Get completed todos", description = "Retrieve all completed todo items")
    public List<Todo> getDoneTodos() {
        return todoService.getallDoneTodos();
    }

    /**
     * Get all pending todos.
     * @return List of pending todos
     */
    @GET
    @Path("/Todo/pending")
    @Operation(summary = "Get pending todos", description = "Retrieve all pending todo items")
    public List<Todo> notDoneTodos() {
        return todoService.getAllNotDoneTodos();
    }

    /**
     * Add a new todo.
     * @param todo Todo to add
     * @return Response with success message
     */
    @POST
    @Path("/Todo")
    @Operation(summary = "Add new todo", description = "Create a new todo item")
    public Response addTodo(Todo todo) {
        String result = todoService.addTodos(todo);
        return Response.status(Response.Status.CREATED)
                .entity(result)
                .build();
    }

    /**
     * Update todo status.
     * @param id Todo ID
     * @param status New status
     * @return Response with status message
     */
    @PUT
    @Path("/todo/status/{id}/{status}")
    @Operation(summary = "Update todo status", description = "Update the completion status of a todo item")
    public Response updateTodoStatus(@PathParam("id") Integer id, @PathParam("status") boolean status) {
        String result = todoService.updateTodoStatus(id, status);
        if (result.contains("not Found")) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(result)
                    .build();
        }
        return Response.ok(result).build();
    }

    /**
     * Delete a todo by ID.
     * @param id Todo ID to delete
     * @return Response with status message
     */
    @DELETE
    @Path("/todo/delete")
    @Operation(summary = "Delete todo", description = "Delete a todo item by ID")
    public Response removeTodo(@QueryParam("id") Integer id) {
        String result = todoService.removeTodo(id);
        if (result.contains("does not exist")) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(result)
                    .build();
        }
        return Response.ok(result).build();
    }
}

// Made with Bob

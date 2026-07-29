package com.geekster.project.ToDo.Application.Controller;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Todos", description = "Operations for managing to-do items")
public class TodoControl {

    @Autowired
    TodoService todoService;

    @Operation(summary = "Get all todos", description = "Returns the complete list of todos regardless of their status.")
    @ApiResponse(responseCode = "200", description = "List of all todos",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = Todo.class)),
                    examples = @ExampleObject(name = "sample", value = """
                            [
                              { "todoId": 1, "name": "Buy groceries", "todoDoneStatus": false },
                              { "todoId": 2, "name": "Read a book",   "todoDoneStatus": true  }
                            ]""")))
    @GetMapping("todos")
    public List<Todo> getAllTodos() {
        return todoService.getAllTodos();
    }

    @Operation(summary = "Get completed todos", description = "Returns only todos whose status is marked as done.")
    @ApiResponse(responseCode = "200", description = "List of completed todos",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = Todo.class)),
                    examples = @ExampleObject(name = "sample", value = """
                            [
                              { "todoId": 2, "name": "Read a book", "todoDoneStatus": true }
                            ]""")))
    @GetMapping("todo/done")
    public List<Todo> getDoneTodos() {
        return todoService.getallDoneTodos();
    }

    @Operation(summary = "Get pending todos", description = "Returns only todos that are not yet done.")
    @ApiResponse(responseCode = "200", description = "List of pending todos",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = Todo.class)),
                    examples = @ExampleObject(name = "sample", value = """
                            [
                              { "todoId": 1, "name": "Buy groceries", "todoDoneStatus": false }
                            ]""")))
    @GetMapping("todo/pending")
    public List<Todo> notDoneTodos() {
        return todoService.getAllNotDoneTodos();
    }

    @Operation(summary = "Create a todo", description = "Adds a new todo item to the list.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Todo created successfully",
                    content = @Content(
                            schema = @Schema(type = "string"),
                            examples = @ExampleObject(value = "New Todo Added"))),
            @ApiResponse(responseCode = "400", description = "Invalid request body",
                    content = @Content(schema = @Schema(type = "object")))
    })
    @PostMapping("todo")
    public String addTodo(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Todo item to create", required = true,
                    content = @Content(
                            schema = @Schema(implementation = Todo.class),
                            examples = @ExampleObject(name = "new todo", value = """
                                    { "todoId": 3, "name": "Go for a run", "todoDoneStatus": false }""")))
            @RequestBody Todo todo) {
        return todoService.addTodos(todo);
    }

    @Operation(summary = "Update todo status", description = "Updates the done/pending status of a todo identified by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated",
                    content = @Content(
                            schema = @Schema(type = "string"),
                            examples = {
                                    @ExampleObject(name = "found",     value = "Status updated for id: 1"),
                                    @ExampleObject(name = "not found", value = "Todo Id not Found")
                            })),
            @ApiResponse(responseCode = "400", description = "Invalid path parameter",
                    content = @Content(schema = @Schema(type = "object")))
    })
    @PutMapping("todo/status/{id}/{status}")
    public String updateTodoStatus(
            @Parameter(description = "ID of the todo to update",               required = true, example = "1")     @PathVariable Integer id,
            @Parameter(description = "New status: true = done, false = pending", required = true, example = "true") @PathVariable boolean status) {
        return todoService.updateTodoStatus(id, status);
    }

    @Operation(summary = "Delete a todo", description = "Removes a todo item from the list by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Todo deleted",
                    content = @Content(
                            schema = @Schema(type = "string"),
                            examples = {
                                    @ExampleObject(name = "found",     value = "Todo deleted"),
                                    @ExampleObject(name = "not found", value = "The Todo u want to delete does not exist")
                            })),
            @ApiResponse(responseCode = "400", description = "Missing or invalid id parameter",
                    content = @Content(schema = @Schema(type = "object")))
    })
    @DeleteMapping("todo/delete")
    public String removeTodo(
            @Parameter(description = "ID of the todo to delete", required = true, example = "1") @RequestParam Integer id) {
        return todoService.removeTodo(id);
    }
}

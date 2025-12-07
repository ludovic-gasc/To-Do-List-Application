package com.geekster.project.ToDo.Application.fixtures;

import com.geekster.project.ToDo.Application.Entity.Todo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Test data fixtures for creating consistent test data across all test classes.
 * Provides factory methods for creating Todo entities with various states.
 */
public class TestFixtures {

    /**
     * Creates a single Todo with specified properties.
     *
     * @param id     The todo ID
     * @param name   The todo name/description
     * @param done   The completion status
     * @return A new Todo instance
     */
    public static Todo createTodo(Integer id, String name, boolean done) {
        return new Todo(id, name, done);
    }

    /**
     * Creates a list of mixed status todos for general testing.
     *
     * @return List containing 3 todos with mixed completion statuses
     */
    public static List<Todo> createMixedTodos() {
        return new ArrayList<>(Arrays.asList(
                createTodo(1, "Buy groceries", false),
                createTodo(2, "Complete project", true),
                createTodo(3, "Call dentist", false)
        ));
    }

    /**
     * Creates a list of completed todos only.
     *
     * @return List containing only completed todos
     */
    public static List<Todo> createCompletedTodos() {
        return new ArrayList<>(Arrays.asList(
                createTodo(1, "Completed task 1", true),
                createTodo(2, "Completed task 2", true),
                createTodo(3, "Completed task 3", true)
        ));
    }

    /**
     * Creates a list of pending todos only.
     *
     * @return List containing only pending todos
     */
    public static List<Todo> createPendingTodos() {
        return new ArrayList<>(Arrays.asList(
                createTodo(1, "Pending task 1", false),
                createTodo(2, "Pending task 2", false),
                createTodo(3, "Pending task 3", false)
        ));
    }

    /**
     * Creates an empty list of todos.
     *
     * @return Empty ArrayList
     */
    public static List<Todo> createEmptyTodoList() {
        return new ArrayList<>();
    }

    /**
     * Creates a single pending todo for simple test cases.
     *
     * @return A pending todo with ID 1
     */
    public static Todo createSinglePendingTodo() {
        return createTodo(1, "Test todo", false);
    }

    /**
     * Creates a single completed todo for simple test cases.
     *
     * @return A completed todo with ID 1
     */
    public static Todo createSingleCompletedTodo() {
        return createTodo(1, "Completed test todo", true);
    }

    /**
     * Creates a todo with edge case values for boundary testing.
     *
     * @return Todo with edge case values
     */
    public static Todo createEdgeCaseTodo() {
        return createTodo(Integer.MAX_VALUE, "Todo with max ID", false);
    }

    /**
     * Creates a todo with special characters in the name.
     *
     * @return Todo with special characters
     */
    public static Todo createTodoWithSpecialCharacters() {
        return createTodo(1, "Todo with special chars: @#$%^&*()", false);
    }

    /**
     * Creates a todo with a very long name for testing string limits.
     *
     * @return Todo with long name
     */
    public static Todo createTodoWithLongName() {
        String longName = "A".repeat(500);
        return createTodo(1, longName, false);
    }

    /**
     * Creates a todo with empty name for validation testing.
     *
     * @return Todo with empty name
     */
    public static Todo createTodoWithEmptyName() {
        return createTodo(1, "", false);
    }

    /**
     * Creates a todo with null ID for validation testing.
     *
     * @return Todo with null ID
     */
    public static Todo createTodoWithNullId() {
        return createTodo(null, "Todo with null ID", false);
    }

    /**
     * Creates a large list of todos for performance testing.
     *
     * @param count Number of todos to create
     * @return List of todos
     */
    public static List<Todo> createLargeTodoList(int count) {
        List<Todo> todos = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            boolean isDone = i % 2 == 0; // Alternate between done and pending
            todos.add(createTodo(i, "Todo " + i, isDone));
        }
        return todos;
    }

    /**
     * Creates a JSON string representation of a Todo for API testing.
     *
     * @param id     The todo ID
     * @param name   The todo name
     * @param done   The completion status
     * @return JSON string
     */
    public static String createTodoJson(Integer id, String name, boolean done) {
        return String.format("""
                {
                    "todoId": %s,
                    "name": "%s",
                    "todoDoneStatus": %b
                }
                """, id == null ? "null" : id, name, done);
    }

    /**
     * Creates a JSON string with invalid format for error testing.
     *
     * @return Invalid JSON string
     */
    public static String createInvalidJson() {
        return "{ invalid json structure }";
    }

    /**
     * Creates a JSON string with missing required fields.
     *
     * @return JSON with missing fields
     */
    public static String createIncompleteJson() {
        return """
                {
                    "name": "Incomplete todo"
                }
                """;
    }

    /**
     * Creates a JSON string with null values for testing.
     *
     * @return JSON with null values
     */
    public static String createJsonWithNulls() {
        return """
                {
                    "todoId": null,
                    "name": null,
                    "todoDoneStatus": false
                }
                """;
    }
}

// Made with Bob

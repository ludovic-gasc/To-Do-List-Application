package com.geekster.project.ToDo.Application.Service;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for Todo business logic.
 * Migrated from Spring @Service to Quarkus CDI @ApplicationScoped.
 * Uses CDI @Inject instead of Spring @Autowired.
 */
@ApplicationScoped
public class TodoService {
    
    @Inject
    TodoRepo todoRepo;

    /**
     * Get all todos.
     * @return List of all todos
     */
    public List<Todo> getAllTodos() {
        return todoRepo.getMyTodos();
    }

    /**
     * Get all completed todos.
     * @return List of completed todos
     */
    public List<Todo> getallDoneTodos() {
        List<Todo> done = new ArrayList<>();
        for (Todo i : todoRepo.getMyTodos()) {
            if (i.isTodoDoneStatus()) {
                done.add(i);
            }
        }
        return done;
    }

    /**
     * Get all pending (not done) todos.
     * @return List of pending todos
     */
    public List<Todo> getAllNotDoneTodos() {
        List<Todo> notDone = new ArrayList<>();
        for (Todo i : todoRepo.getMyTodos()) {
            if (!i.isTodoDoneStatus()) {
                notDone.add(i);
            }
        }
        return notDone;
    }

    /**
     * Add a new todo.
     * @param t Todo to add
     * @return Success message
     */
    public String addTodos(Todo t) {
        todoRepo.addTodos(t);
        return "New Todo Added";
    }

    /**
     * Delete a todo.
     * @param t Todo to delete
     */
    public void delTodos(Todo t) {
        todoRepo.deleteTodos(t);
    }

    /**
     * Update the status of a todo by ID.
     * @param id Todo ID
     * @param status New status
     * @return Status message
     */
    public String updateTodoStatus(Integer id, boolean status) {
        for (Todo i : getAllTodos()) {
            if (i.getTodoId().equals(id)) {
                i.setTodoDoneStatus(status);
                return "Status updated for id: " + id;
            }
        }
        return "Todo Id not Found";
    }

    /**
     * Remove a todo by ID.
     * @param id Todo ID to remove
     * @return Status message
     */
    public String removeTodo(Integer id) {
        for (Todo i : getAllTodos()) {
            if (i.getTodoId().equals(id)) {
                delTodos(i);
                return "Todo deleted";
            }
        }
        return "The Todo u want to delete does not exist";
    }
}

// Made with Bob

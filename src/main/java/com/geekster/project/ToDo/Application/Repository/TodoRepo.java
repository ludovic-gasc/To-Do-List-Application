package com.geekster.project.ToDo.Application.Repository;

import com.geekster.project.ToDo.Application.Entity.Todo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

/**
 * Repository class for managing Todo entities.
 * Migrated from Spring @Repository to Quarkus CDI @ApplicationScoped.
 * Uses CDI @Inject instead of Spring @Autowired.
 */
@ApplicationScoped
public class TodoRepo {

    @Inject
    List<Todo> myTodos;

    /**
     * Get all todos from the repository.
     * @return List of all todos
     */
    public List<Todo> getMyTodos() {
        return myTodos;
    }

    /**
     * Add a new todo to the repository.
     * @param t Todo to add
     */
    public void addTodos(Todo t) {
        myTodos.add(t);
    }

    /**
     * Delete a todo from the repository.
     * @param t Todo to delete
     */
    public void deleteTodos(Todo t) {
        myTodos.remove(t);
    }
}

// Made with Bob

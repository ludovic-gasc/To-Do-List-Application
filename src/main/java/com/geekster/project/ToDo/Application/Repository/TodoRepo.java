package com.geekster.project.ToDo.Application.Repository;

import com.geekster.project.ToDo.Application.Entity.Todo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

/**
 * Todo Repository class.
 * 
 * Migration Notes:
 * - @Repository replaced with @ApplicationScoped (CDI scope)
 * - @Autowired replaced with @Inject (CDI injection)
 * - In Quarkus, @ApplicationScoped makes this a singleton bean
 * - The List<Todo> is injected via CDI producer method
 */
@ApplicationScoped
public class TodoRepo {

    @Inject
    List<Todo> myTodos;

    public List<Todo> getMyTodos() {
        return myTodos;
    }

    public void addTodos(Todo t) {
        myTodos.add(t);
    }

    public void deleteTodos(Todo t) {
        myTodos.remove(t);
    }
}

// Made with Bob

package com.geekster.project.ToDo.Application.Service;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

/**
 * Todo Service class containing business logic.
 * 
 * Migration Notes:
 * - @Service replaced with @ApplicationScoped (CDI scope)
 * - @Autowired replaced with @Inject (CDI injection)
 * - Business logic remains unchanged
 * - In Quarkus, @ApplicationScoped creates a singleton bean
 */
@ApplicationScoped
public class TodoService {
    
    @Inject
    TodoRepo todoRepo;

    public List<Todo> getAllTodos() {
        return todoRepo.getMyTodos();
    }

    public List<Todo> getallDoneTodos() {
        List<Todo> done = new ArrayList<>();
        for (Todo i : todoRepo.getMyTodos()) {
            if (i.isTodoDoneStatus()) {
                done.add(i);
            }
        }
        return done;
    }

    public List<Todo> getAllNotDoneTodos() {
        List<Todo> notDone = new ArrayList<>();
        for (Todo i : todoRepo.getMyTodos()) {
            if (!i.isTodoDoneStatus()) {
                notDone.add(i);
            }
        }
        return notDone;
    }

    public String addTodos(Todo t) {
        todoRepo.addTodos(t);
        return "New Todo Added";
    }

    public void delTodos(Todo t) {
        todoRepo.deleteTodos(t);
    }

    public String updateTodoStatus(Integer id, boolean status) {
        for (Todo i : getAllTodos()) {
            if (i.getTodoId().equals(id)) {
                i.setTodoDoneStatus(status);
                return "Status updated for id: " + id;
            }
        }
        return "Todo Id not Found";
    }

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

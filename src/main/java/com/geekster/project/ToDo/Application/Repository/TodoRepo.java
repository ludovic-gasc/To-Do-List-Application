package com.geekster.project.ToDo.Application.Repository;


import com.geekster.project.ToDo.Application.Entity.Todo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository //This is also A component but for the Data source
public class TodoRepo {

    @Autowired
    private List<Todo> myTodos;

    /** Constructeur sans argument requis par Spring (injection de champ). */
    public TodoRepo() {}

    /** Constructeur avec injection directe, utilisé dans les tests unitaires. */
    public TodoRepo(List<Todo> myTodos) {
        this.myTodos = myTodos;
    }

    public List<Todo> getMyTodos() {
        return myTodos;
    }

    public void addTodos(Todo t){myTodos.add(t);}

    public void deleteTodos(Todo t){
        myTodos.remove(t);
    }
}

package com.geekster.project.ToDo.Application.Entity;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Todo entity representing a task item.
 * Migrated from Spring Boot with Lombok to Quarkus with standard Java.
 */
public class Todo {

    @JsonProperty("todoId")
    private Integer todoId;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("isTodoDoneStatus")
    private boolean isTodoDoneStatus;

    // Default constructor
    public Todo() {
    }

    // All-args constructor
    public Todo(Integer todoId, String name, boolean isTodoDoneStatus) {
        this.todoId = todoId;
        this.name = name;
        this.isTodoDoneStatus = isTodoDoneStatus;
    }

    // Getters and Setters
    public Integer getTodoId() {
        return todoId;
    }

    public void setTodoId(Integer todoId) {
        this.todoId = todoId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isTodoDoneStatus() {
        return isTodoDoneStatus;
    }

    public void setTodoDoneStatus(boolean todoDoneStatus) {
        isTodoDoneStatus = todoDoneStatus;
    }

    // toString for debugging
    @Override
    public String toString() {
        return "Todo{" +
                "todoId=" + todoId +
                ", name='" + name + '\'' +
                ", isTodoDoneStatus=" + isTodoDoneStatus +
                '}';
    }

    // equals and hashCode for proper collection handling
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Todo todo = (Todo) o;
        return todoId != null && todoId.equals(todo.todoId);
    }

    @Override
    public int hashCode() {
        return todoId != null ? todoId.hashCode() : 0;
    }
}

// Made with Bob

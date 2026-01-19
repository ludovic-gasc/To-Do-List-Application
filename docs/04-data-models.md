# Data Models

## Overview

The To-Do List Application uses a simple data model centered around a single entity: the `Todo` class. This document describes the data structures, their properties, relationships, and validation rules.

## Entity Model

### Todo Entity

**Location**: [`src/main/java/com/geekster/project/ToDo/Application/Entity/Todo.java`](../src/main/java/com/geekster/project/ToDo/Application/Entity/Todo.java)

The `Todo` class represents a single task item in the to-do list.

#### Class Definition

```java
package com.geekster.project.ToDo.Application.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Todo {
    private Integer todoId;
    private String name;
    private boolean isTodoDoneStatus;
}
```

#### Lombok Annotations

| Annotation | Purpose | Generated Methods |
|------------|---------|-------------------|
| `@Data` | Combines multiple annotations | `toString()`, `equals()`, `hashCode()`, getters, setters |
| `@AllArgsConstructor` | Constructor with all fields | `Todo(Integer, String, boolean)` |
| `@NoArgsConstructor` | Default constructor | `Todo()` |

**Equivalent Code Without Lombok**:
```java
public class Todo {
    private Integer todoId;
    private String name;
    private boolean isTodoDoneStatus;
    
    // No-args constructor
    public Todo() {}
    
    // All-args constructor
    public Todo(Integer todoId, String name, boolean isTodoDoneStatus) {
        this.todoId = todoId;
        this.name = name;
        this.isTodoDoneStatus = isTodoDoneStatus;
    }
    
    // Getters and Setters
    public Integer getTodoId() { return todoId; }
    public void setTodoId(Integer todoId) { this.todoId = todoId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public boolean isTodoDoneStatus() { return isTodoDoneStatus; }
    public void setTodoDoneStatus(boolean todoDoneStatus) { 
        this.isTodoDoneStatus = todoDoneStatus; 
    }
    
    // equals(), hashCode(), toString()
    // ... (implementations omitted for brevity)
}
```

#### Field Specifications

##### todoId

- **Type**: `Integer`
- **Purpose**: Unique identifier for the todo item
- **Constraints**: 
  - Should be unique across all todos
  - No automatic generation (client-provided)
  - Can be null (wrapper type)
- **Usage**: Primary key for CRUD operations

**Example Values**:
```java
1, 2, 3, 100, 9999
```

##### name

- **Type**: `String`
- **Purpose**: Description of the task
- **Constraints**:
  - No length restrictions (application level)
  - Can be null (no validation)
  - Supports Unicode characters
- **Usage**: Display text for the todo item

**Example Values**:
```java
"Complete project documentation"
"Review pull requests"
"Update dependencies to latest versions"
"🎯 Deploy to production"
```

##### isTodoDoneStatus

- **Type**: `boolean` (primitive)
- **Purpose**: Completion status of the task
- **Values**:
  - `true`: Task is complete
  - `false`: Task is pending/incomplete
- **Default**: `false` (when using primitive)
- **Usage**: Filtering and status tracking

**Naming Convention Note**: The field uses `is` prefix following JavaBeans convention for boolean properties. Lombok generates `isTodoDoneStatus()` getter and `setTodoDoneStatus()` setter.

## Data Structure Diagram

```mermaid
classDiagram
    class Todo {
        -Integer todoId
        -String name
        -boolean isTodoDoneStatus
        +Todo()
        +Todo(Integer, String, boolean)
        +getTodoId() Integer
        +setTodoId(Integer)
        +getName() String
        +setName(String)
        +isTodoDoneStatus() boolean
        +setTodoDoneStatus(boolean)
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }
    
    class TodoRepo {
        -List~Todo~ myTodos
        +getMyTodos() List~Todo~
        +addTodos(Todo)
        +deleteTodos(Todo)
    }
    
    class TodoService {
        +getAllTodos() List~Todo~
        +getallDoneTodos() List~Todo~
        +getAllNotDoneTodos() List~Todo~
        +addTodos(Todo) String
        +updateTodoStatus(Integer, boolean) String
        +removeTodo(Integer) String
    }
    
    TodoRepo "1" --> "*" Todo : manages
    TodoService "1" --> "1" TodoRepo : uses
```

## Storage Model

### In-Memory Storage

The application uses an `ArrayList<Todo>` for data storage, configured as a Spring bean.

```mermaid
graph TB
    A[BeanManufacturer] -->|Creates| B[ArrayList Bean]
    B -->|Injected into| C[TodoRepo]
    C -->|Stores| D[Todo Objects]
    
    D -->|Todo 1| E[todoId: 1<br/>name: Task 1<br/>status: false]
    D -->|Todo 2| F[todoId: 2<br/>name: Task 2<br/>status: true]
    D -->|Todo 3| G[todoId: 3<br/>name: Task 3<br/>status: false]
    
    style A fill:#4caf50
    style B fill:#2196f3
    style C fill:#ff9800
    style D fill:#9c27b0
```

**Bean Configuration**:
```java
@Configuration
public class BeanManufacturer {
    @Bean
    public List<Todo> getTodos() {
        return new ArrayList<>();
    }
}
```

**Characteristics**:
- **Scope**: Singleton (default)
- **Lifecycle**: Application lifetime
- **Persistence**: None (data lost on restart)
- **Concurrency**: Not thread-safe
- **Capacity**: Dynamic (grows as needed)

## JSON Representation

### Serialization Format

When transmitted via REST API, `Todo` objects are serialized to JSON:

**Single Todo**:
```json
{
  "todoId": 1,
  "name": "Complete project documentation",
  "todoDoneStatus": false
}
```

**Todo List**:
```json
[
  {
    "todoId": 1,
    "name": "Complete project documentation",
    "todoDoneStatus": false
  },
  {
    "todoId": 2,
    "name": "Review pull requests",
    "todoDoneStatus": true
  }
]
```

### Field Mapping

| Java Field | JSON Property | Type |
|------------|---------------|------|
| `todoId` | `todoId` | number |
| `name` | `name` | string |
| `isTodoDoneStatus` | `todoDoneStatus` | boolean |

**Note**: Jackson automatically converts `isTodoDoneStatus` to `todoDoneStatus` in JSON (removes `is` prefix).

## Data Validation

### Current State

**No Built-in Validation**: The application currently has no validation constraints.

**Potential Issues**:
- Duplicate `todoId` values allowed
- Null values accepted for all fields
- Empty strings accepted for `name`
- No length restrictions

### Recommended Validation

**Using Bean Validation (JSR-380)**:

```java
import jakarta.validation.constraints.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Todo {
    
    @NotNull(message = "Todo ID is required")
    @Positive(message = "Todo ID must be positive")
    private Integer todoId;
    
    @NotBlank(message = "Todo name is required")
    @Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    private String name;
    
    @NotNull(message = "Status is required")
    private Boolean isTodoDoneStatus;
}
```

**Controller Validation**:
```java
@PostMapping("Todo")
public String addTodo(@Valid @RequestBody Todo todo) {
    return todoService.addTodos(todo);
}
```

## Data Lifecycle

### Todo Lifecycle States

```mermaid
stateDiagram-v2
    [*] --> Created: POST /Todo
    Created --> Pending: isTodoDoneStatus = false
    Created --> Done: isTodoDoneStatus = true
    
    Pending --> Done: PUT /todo/status/{id}/true
    Done --> Pending: PUT /todo/status/{id}/false
    
    Pending --> Deleted: DELETE /todo/delete
    Done --> Deleted: DELETE /todo/delete
    
    Deleted --> [*]
```

### State Transitions

| From State | Action | To State | Endpoint |
|------------|--------|----------|----------|
| N/A | Create | Pending/Done | `POST /Todo` |
| Pending | Mark Complete | Done | `PUT /todo/status/{id}/true` |
| Done | Mark Incomplete | Pending | `PUT /todo/status/{id}/false` |
| Any | Delete | Deleted | `DELETE /todo/delete?id={id}` |

## Data Operations

### CRUD Operations

#### Create
```java
Todo todo = new Todo(1, "New Task", false);
todoRepo.addTodos(todo);
```

#### Read
```java
// Get all
List<Todo> allTodos = todoRepo.getMyTodos();

// Filter by status
List<Todo> doneTodos = allTodos.stream()
    .filter(Todo::isTodoDoneStatus)
    .collect(Collectors.toList());
```

#### Update
```java
for (Todo todo : todoRepo.getMyTodos()) {
    if (todo.getTodoId().equals(id)) {
        todo.setTodoDoneStatus(newStatus);
        break;
    }
}
```

#### Delete
```java
Todo todoToDelete = findById(id);
todoRepo.deleteTodos(todoToDelete);
```

## Data Relationships

### Current Model

**Single Entity**: The application currently has only one entity (`Todo`) with no relationships.

```mermaid
erDiagram
    TODO {
        Integer todoId PK
        String name
        boolean isTodoDoneStatus
    }
```

### Future Enhancements

**Potential Relationships**:

```mermaid
erDiagram
    USER ||--o{ TODO : creates
    TODO ||--o{ TAG : has
    TODO }o--|| CATEGORY : belongs_to
    TODO ||--o{ COMMENT : has
    
    USER {
        Long userId PK
        String username
        String email
    }
    
    TODO {
        Integer todoId PK
        String name
        boolean isTodoDoneStatus
        Long userId FK
        Long categoryId FK
        LocalDateTime createdAt
        LocalDateTime updatedAt
    }
    
    TAG {
        Long tagId PK
        String name
    }
    
    CATEGORY {
        Long categoryId PK
        String name
        String color
    }
    
    COMMENT {
        Long commentId PK
        Integer todoId FK
        String content
        LocalDateTime createdAt
    }
```

## Data Constraints

### Current Constraints

| Constraint Type | Applied | Details |
|----------------|---------|---------|
| Primary Key | ❌ No | `todoId` not enforced as unique |
| Not Null | ❌ No | All fields can be null |
| Unique | ❌ No | Duplicate IDs allowed |
| Length | ❌ No | No string length limits |
| Format | ❌ No | No format validation |

### Recommended Constraints

```java
@Entity
@Table(name = "todos")
public class Todo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer todoId;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(nullable = false)
    private boolean isTodoDoneStatus;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
```

## Data Examples

### Sample Dataset

```java
List<Todo> sampleTodos = Arrays.asList(
    new Todo(1, "Complete Spring Boot tutorial", false),
    new Todo(2, "Write unit tests", false),
    new Todo(3, "Review code changes", true),
    new Todo(4, "Update documentation", false),
    new Todo(5, "Deploy to staging", true),
    new Todo(6, "Fix bug #123", false),
    new Todo(7, "Refactor service layer", false),
    new Todo(8, "Add logging", true)
);
```

### JSON Dataset

```json
[
  {
    "todoId": 1,
    "name": "Complete Spring Boot tutorial",
    "todoDoneStatus": false
  },
  {
    "todoId": 2,
    "name": "Write unit tests",
    "todoDoneStatus": false
  },
  {
    "todoId": 3,
    "name": "Review code changes",
    "todoDoneStatus": true
  }
]
```

## Memory Footprint

### Size Estimation

**Per Todo Object**:
- Object header: 12 bytes
- `Integer todoId`: 16 bytes (object reference + Integer object)
- `String name`: 40+ bytes (depends on length)
- `boolean isTodoDoneStatus`: 1 byte (+ padding)
- **Total**: ~70-100 bytes per todo (varies with string length)

**For 1000 Todos**:
- Approximate memory: 70-100 KB
- ArrayList overhead: ~4 KB
- **Total**: ~75-105 KB

## Data Migration

### Future Database Schema

When migrating to a persistent database:

```sql
CREATE TABLE todos (
    todo_id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    is_todo_done_status BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_todos_status ON todos(is_todo_done_status);
```

## Related Documentation

- [API Reference](03-api-reference.md)
- [Architecture](02-architecture.md)
- [Code Examples](11-code-examples.md)
- [Technology Stack](05-technology-stack.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
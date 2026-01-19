# Testing Strategy

## Overview

This document outlines the testing strategy, test structure, and best practices for the To-Do List Application. It covers unit testing, integration testing, and end-to-end testing approaches.

## Test Structure

### Current Test Organization

```
src/test/java/com/geekster/project/ToDo/Application/
├── ToDoApplicationTests.java          # Application context test
├── Controller/                         # Controller tests
├── Service/                           # Service layer tests
├── Repository/                        # Repository tests
├── Entity/                            # Entity tests
├── Integration/                       # Integration tests
└── E2E/                              # End-to-end tests
```

## Testing Pyramid

```mermaid
graph TB
    A[Testing Pyramid]
    
    subgraph "Test Levels"
        B[E2E Tests<br/>Few, Slow, Expensive]
        C[Integration Tests<br/>Some, Medium Speed]
        D[Unit Tests<br/>Many, Fast, Cheap]
    end
    
    A --> B
    B --> C
    C --> D
    
    style B fill:#f44336
    style C fill:#ff9800
    style D fill:#4caf50
```

### Test Distribution

| Test Type | Quantity | Speed | Coverage |
|-----------|----------|-------|----------|
| Unit Tests | 70% | Fast (< 1s) | Individual methods |
| Integration Tests | 20% | Medium (1-5s) | Component interactions |
| E2E Tests | 10% | Slow (> 5s) | Full workflows |

## Unit Testing

### Testing Framework

**Dependencies**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

**Includes**:
- JUnit 5 (Jupiter)
- Mockito
- AssertJ
- Spring Test

### Entity Tests

**Test File**: `src/test/java/com/geekster/project/ToDo/Application/Entity/TodoTest.java`

```java
package com.geekster.project.ToDo.Application.Entity;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class TodoTest {
    
    @Test
    void testTodoCreation() {
        // Given
        Integer id = 1;
        String name = "Test Task";
        boolean status = false;
        
        // When
        Todo todo = new Todo(id, name, status);
        
        // Then
        assertThat(todo.getTodoId()).isEqualTo(id);
        assertThat(todo.getName()).isEqualTo(name);
        assertThat(todo.isTodoDoneStatus()).isEqualTo(status);
    }
    
    @Test
    void testTodoEquality() {
        // Given
        Todo todo1 = new Todo(1, "Task", false);
        Todo todo2 = new Todo(1, "Task", false);
        Todo todo3 = new Todo(2, "Task", false);
        
        // Then
        assertThat(todo1).isEqualTo(todo2);
        assertThat(todo1).isNotEqualTo(todo3);
    }
    
    @Test
    void testTodoSetters() {
        // Given
        Todo todo = new Todo();
        
        // When
        todo.setTodoId(1);
        todo.setName("Updated Task");
        todo.setTodoDoneStatus(true);
        
        // Then
        assertThat(todo.getTodoId()).isEqualTo(1);
        assertThat(todo.getName()).isEqualTo("Updated Task");
        assertThat(todo.isTodoDoneStatus()).isTrue();
    }
    
    @Test
    void testTodoToString() {
        // Given
        Todo todo = new Todo(1, "Task", false);
        
        // When
        String result = todo.toString();
        
        // Then
        assertThat(result).contains("todoId=1");
        assertThat(result).contains("name=Task");
        assertThat(result).contains("todoDoneStatus=false");
    }
}
```

### Repository Tests

**Test File**: `src/test/java/com/geekster/project/ToDo/Application/Repository/TodoRepoTest.java`

```java
package com.geekster.project.ToDo.Application.Repository;

import com.geekster.project.ToDo.Application.Entity.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class TodoRepoTest {
    
    @Autowired
    private TodoRepo todoRepo;
    
    @BeforeEach
    void setUp() {
        // Clear todos before each test
        todoRepo.getMyTodos().clear();
    }
    
    @Test
    void testAddTodo() {
        // Given
        Todo todo = new Todo(1, "Test Task", false);
        
        // When
        todoRepo.addTodos(todo);
        
        // Then
        List<Todo> todos = todoRepo.getMyTodos();
        assertThat(todos).hasSize(1);
        assertThat(todos.get(0)).isEqualTo(todo);
    }
    
    @Test
    void testDeleteTodo() {
        // Given
        Todo todo = new Todo(1, "Test Task", false);
        todoRepo.addTodos(todo);
        
        // When
        todoRepo.deleteTodos(todo);
        
        // Then
        assertThat(todoRepo.getMyTodos()).isEmpty();
    }
    
    @Test
    void testGetMyTodos() {
        // Given
        Todo todo1 = new Todo(1, "Task 1", false);
        Todo todo2 = new Todo(2, "Task 2", true);
        todoRepo.addTodos(todo1);
        todoRepo.addTodos(todo2);
        
        // When
        List<Todo> todos = todoRepo.getMyTodos();
        
        // Then
        assertThat(todos).hasSize(2);
        assertThat(todos).contains(todo1, todo2);
    }
}
```

### Service Tests

**Test File**: `src/test/java/com/geekster/project/ToDo/Application/Service/TodoServiceTest.java`

```java
package com.geekster.project.ToDo.Application.Service;

import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    
    @Mock
    private TodoRepo todoRepo;
    
    @InjectMocks
    private TodoService todoService;
    
    private List<Todo> testTodos;
    
    @BeforeEach
    void setUp() {
        testTodos = new ArrayList<>(Arrays.asList(
            new Todo(1, "Task 1", false),
            new Todo(2, "Task 2", true),
            new Todo(3, "Task 3", false)
        ));
    }
    
    @Test
    void testGetAllTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        List<Todo> result = todoService.getAllTodos();
        
        // Then
        assertThat(result).hasSize(3);
        verify(todoRepo, times(1)).getMyTodos();
    }
    
    @Test
    void testGetAllDoneTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        List<Todo> result = todoService.getallDoneTodos();
        
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTodoId()).isEqualTo(2);
        assertThat(result.get(0).isTodoDoneStatus()).isTrue();
    }
    
    @Test
    void testGetAllNotDoneTodos() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        List<Todo> result = todoService.getAllNotDoneTodos();
        
        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Todo::getTodoId)
            .containsExactly(1, 3);
    }
    
    @Test
    void testAddTodos() {
        // Given
        Todo newTodo = new Todo(4, "New Task", false);
        
        // When
        String result = todoService.addTodos(newTodo);
        
        // Then
        assertThat(result).isEqualTo("New Todo Added");
        verify(todoRepo, times(1)).addTodos(newTodo);
    }
    
    @Test
    void testUpdateTodoStatus_Success() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        String result = todoService.updateTodoStatus(1, true);
        
        // Then
        assertThat(result).isEqualTo("Status updated for id: 1");
        assertThat(testTodos.get(0).isTodoDoneStatus()).isTrue();
    }
    
    @Test
    void testUpdateTodoStatus_NotFound() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        String result = todoService.updateTodoStatus(999, true);
        
        // Then
        assertThat(result).isEqualTo("Todo Id not Found");
    }
    
    @Test
    void testRemoveTodo_Success() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        String result = todoService.removeTodo(1);
        
        // Then
        assertThat(result).isEqualTo("Todo deleted");
        verify(todoRepo, times(1)).deleteTodos(any(Todo.class));
    }
    
    @Test
    void testRemoveTodo_NotFound() {
        // Given
        when(todoRepo.getMyTodos()).thenReturn(testTodos);
        
        // When
        String result = todoService.removeTodo(999);
        
        // Then
        assertThat(result).isEqualTo("The Todo u want to delete does not exist");
        verify(todoRepo, never()).deleteTodos(any(Todo.class));
    }
}
```

### Controller Tests

**Test File**: `src/test/java/com/geekster/project/ToDo/Application/Controller/TodoControlTest.java`

```java
package com.geekster.project.ToDo.Application.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.geekster.project.ToDo.Application.Entity.Todo;
import com.geekster.project.ToDo.Application.Service.TodoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoControl.class)
class TodoControlTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private TodoService todoService;
    
    @Test
    void testGetAllTodos() throws Exception {
        // Given
        List<Todo> todos = Arrays.asList(
            new Todo(1, "Task 1", false),
            new Todo(2, "Task 2", true)
        );
        when(todoService.getAllTodos()).thenReturn(todos);
        
        // When & Then
        mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].todoId").value(1))
            .andExpect(jsonPath("$[0].name").value("Task 1"))
            .andExpect(jsonPath("$[1].todoDoneStatus").value(true));
        
        verify(todoService, times(1)).getAllTodos();
    }
    
    @Test
    void testGetDoneTodos() throws Exception {
        // Given
        List<Todo> doneTodos = Arrays.asList(
            new Todo(2, "Task 2", true)
        );
        when(todoService.getallDoneTodos()).thenReturn(doneTodos);
        
        // When & Then
        mockMvc.perform(get("/Todo/done"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].todoDoneStatus").value(true));
    }
    
    @Test
    void testGetPendingTodos() throws Exception {
        // Given
        List<Todo> pendingTodos = Arrays.asList(
            new Todo(1, "Task 1", false)
        );
        when(todoService.getAllNotDoneTodos()).thenReturn(pendingTodos);
        
        // When & Then
        mockMvc.perform(get("/Todo/pending"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].todoDoneStatus").value(false));
    }
    
    @Test
    void testAddTodo() throws Exception {
        // Given
        Todo newTodo = new Todo(1, "New Task", false);
        when(todoService.addTodos(any(Todo.class))).thenReturn("New Todo Added");
        
        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newTodo)))
            .andExpect(status().isOk())
            .andExpect(content().string("New Todo Added"));
        
        verify(todoService, times(1)).addTodos(any(Todo.class));
    }
    
    @Test
    void testUpdateTodoStatus() throws Exception {
        // Given
        when(todoService.updateTodoStatus(1, true))
            .thenReturn("Status updated for id: 1");
        
        // When & Then
        mockMvc.perform(put("/todo/status/1/true"))
            .andExpect(status().isOk())
            .andExpect(content().string("Status updated for id: 1"));
        
        verify(todoService, times(1)).updateTodoStatus(1, true);
    }
    
    @Test
    void testRemoveTodo() throws Exception {
        // Given
        when(todoService.removeTodo(1)).thenReturn("Todo deleted");
        
        // When & Then
        mockMvc.perform(delete("/todo/delete")
                .param("id", "1"))
            .andExpect(status().isOk())
            .andExpect(content().string("Todo deleted"));
        
        verify(todoService, times(1)).removeTodo(1);
    }
}
```

## Integration Testing

### Full Application Context Test

**Test File**: `src/test/java/com/geekster/project/ToDo/Application/Integration/TodoIntegrationTest.java`

```java
package com.geekster.project.ToDo.Application.Integration;

import com.geekster.project.ToDo.Application.Entity.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TodoIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @BeforeEach
    void setUp() {
        // Clear all todos before each test
        ResponseEntity<Todo[]> response = restTemplate.getForEntity("/todos", Todo[].class);
        Todo[] todos = response.getBody();
        if (todos != null) {
            for (Todo todo : todos) {
                restTemplate.delete("/todo/delete?id=" + todo.getTodoId());
            }
        }
    }
    
    @Test
    void testCompleteWorkflow() {
        // 1. Create a todo
        Todo newTodo = new Todo(1, "Integration Test Task", false);
        ResponseEntity<String> createResponse = restTemplate.postForEntity(
            "/Todo",
            newTodo,
            String.class
        );
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createResponse.getBody()).isEqualTo("New Todo Added");
        
        // 2. Get all todos
        ResponseEntity<Todo[]> getAllResponse = restTemplate.getForEntity(
            "/todos",
            Todo[].class
        );
        assertThat(getAllResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getAllResponse.getBody()).hasSize(1);
        
        // 3. Verify it's in pending list
        ResponseEntity<Todo[]> pendingResponse = restTemplate.getForEntity(
            "/Todo/pending",
            Todo[].class
        );
        assertThat(pendingResponse.getBody()).hasSize(1);
        
        // 4. Update status to done
        restTemplate.put("/todo/status/1/true", null);
        
        // 5. Verify it's in done list
        ResponseEntity<Todo[]> doneResponse = restTemplate.getForEntity(
            "/Todo/done",
            Todo[].class
        );
        assertThat(doneResponse.getBody()).hasSize(1);
        assertThat(doneResponse.getBody()[0].isTodoDoneStatus()).isTrue();
        
        // 6. Delete the todo
        restTemplate.delete("/todo/delete?id=1");
        
        // 7. Verify it's deleted
        ResponseEntity<Todo[]> finalResponse = restTemplate.getForEntity(
            "/todos",
            Todo[].class
        );
        assertThat(finalResponse.getBody()).isEmpty();
    }
    
    @Test
    void testMultipleTodos() {
        // Create multiple todos
        for (int i = 1; i <= 5; i++) {
            Todo todo = new Todo(i, "Task " + i, i % 2 == 0);
            restTemplate.postForEntity("/Todo", todo, String.class);
        }
        
        // Verify all created
        ResponseEntity<Todo[]> allResponse = restTemplate.getForEntity(
            "/todos",
            Todo[].class
        );
        assertThat(allResponse.getBody()).hasSize(5);
        
        // Verify done todos
        ResponseEntity<Todo[]> doneResponse = restTemplate.getForEntity(
            "/Todo/done",
            Todo[].class
        );
        assertThat(doneResponse.getBody()).hasSize(2);
        
        // Verify pending todos
        ResponseEntity<Todo[]> pendingResponse = restTemplate.getForEntity(
            "/Todo/pending",
            Todo[].class
        );
        assertThat(pendingResponse.getBody()).hasSize(3);
    }
}
```

## Running Tests

### Maven Commands

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=TodoServiceTest

# Run specific test method
./mvnw test -Dtest=TodoServiceTest#testGetAllTodos

# Run tests with coverage
./mvnw test jacoco:report

# Skip tests during build
./mvnw package -DskipTests

# Run only integration tests
./mvnw test -Dtest=*IntegrationTest

# Run tests in parallel
./mvnw test -T 4
```

### IDE Test Execution

**IntelliJ IDEA**:
- Right-click test class/method → Run
- Use keyboard shortcut: Ctrl+Shift+F10 (Windows/Linux) or Cmd+Shift+R (macOS)

**Eclipse**:
- Right-click test class → Run As → JUnit Test

**VS Code**:
- Click "Run Test" above test method
- Use Test Explorer panel

## Test Coverage

### JaCoCo Configuration

**Add to pom.xml**:
```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

### Generate Coverage Report

```bash
# Run tests with coverage
./mvnw clean test jacoco:report

# View report
open target/site/jacoco/index.html
```

### Coverage Goals

| Component | Target Coverage | Current |
|-----------|----------------|---------|
| Entity | 100% | TBD |
| Repository | 90% | TBD |
| Service | 85% | TBD |
| Controller | 80% | TBD |
| Overall | 85% | TBD |

## Best Practices

### 1. Test Naming

```java
// Good - descriptive names
@Test
void testGetAllTodos_ReturnsEmptyList_WhenNoTodosExist()

@Test
void testUpdateTodoStatus_ThrowsException_WhenTodoNotFound()

// Bad - unclear names
@Test
void test1()

@Test
void testMethod()
```

### 2. AAA Pattern

```java
@Test
void testExample() {
    // Arrange - Set up test data
    Todo todo = new Todo(1, "Task", false);
    when(todoRepo.getMyTodos()).thenReturn(List.of(todo));
    
    // Act - Execute the method under test
    List<Todo> result = todoService.getAllTodos();
    
    // Assert - Verify the results
    assertThat(result).hasSize(1);
}
```

### 3. Test Independence

```java
@BeforeEach
void setUp() {
    // Reset state before each test
    todoRepo.getMyTodos().clear();
}

@AfterEach
void tearDown() {
    // Clean up after each test
}
```

### 4. Use AssertJ

```java
// Good - fluent assertions
assertThat(todos)
    .hasSize(3)
    .extracting(Todo::getName)
    .contains("Task 1", "Task 2", "Task 3");

// Less readable
assertEquals(3, todos.size());
assertTrue(todos.stream().anyMatch(t -> t.getName().equals("Task 1")));
```

## Continuous Integration

### GitHub Actions Example

```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 21
      uses: actions/setup-java@v3
      with:
        java-version: '21'
        distribution: 'temurin'
    
    - name: Run tests
      run: ./mvnw test
    
    - name: Generate coverage report
      run: ./mvnw jacoco:report
    
    - name: Upload coverage to Codecov
      uses: codecov/codecov-action@v3
```

## Related Documentation

- [Code Examples](11-code-examples.md)
- [Architecture](02-architecture.md)
- [Contributing](14-contributing.md)
- [API Reference](03-api-reference.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
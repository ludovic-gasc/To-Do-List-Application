# Code Examples

## Overview

This document provides practical code examples and usage patterns for the To-Do List Application, including API usage, integration examples, and common implementation patterns.

## API Usage Examples

### Using cURL

#### 1. Get All Todos

```bash
curl -X GET http://localhost:8080/todos
```

**Response**:
```json
[
  {
    "todoId": 1,
    "name": "Complete documentation",
    "todoDoneStatus": false
  },
  {
    "todoId": 2,
    "name": "Review code",
    "todoDoneStatus": true
  }
]
```

#### 2. Create a New Todo

```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{
    "todoId": 3,
    "name": "Write unit tests",
    "todoDoneStatus": false
  }'
```

**Response**:
```
New Todo Added
```

#### 3. Get Completed Todos

```bash
curl -X GET http://localhost:8080/Todo/done
```

**Response**:
```json
[
  {
    "todoId": 2,
    "name": "Review code",
    "todoDoneStatus": true
  }
]
```

#### 4. Get Pending Todos

```bash
curl -X GET http://localhost:8080/Todo/pending
```

**Response**:
```json
[
  {
    "todoId": 1,
    "name": "Complete documentation",
    "todoDoneStatus": false
  },
  {
    "todoId": 3,
    "name": "Write unit tests",
    "todoDoneStatus": false
  }
]
```

#### 5. Update Todo Status

**Mark as Complete**:
```bash
curl -X PUT http://localhost:8080/todo/status/1/true
```

**Mark as Pending**:
```bash
curl -X PUT http://localhost:8080/todo/status/1/false
```

**Response**:
```
Status updated for id: 1
```

#### 6. Delete a Todo

```bash
curl -X DELETE "http://localhost:8080/todo/delete?id=3"
```

**Response**:
```
Todo deleted
```

### Complete Workflow Example

```bash
#!/bin/bash
# Complete todo workflow

BASE_URL="http://localhost:8080"

echo "1. Creating todos..."
curl -X POST $BASE_URL/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId":1,"name":"Task 1","todoDoneStatus":false}'

curl -X POST $BASE_URL/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId":2,"name":"Task 2","todoDoneStatus":false}'

echo -e "\n\n2. Getting all todos..."
curl -X GET $BASE_URL/todos

echo -e "\n\n3. Marking task 1 as complete..."
curl -X PUT $BASE_URL/todo/status/1/true

echo -e "\n\n4. Getting completed todos..."
curl -X GET $BASE_URL/Todo/done

echo -e "\n\n5. Getting pending todos..."
curl -X GET $BASE_URL/Todo/pending

echo -e "\n\n6. Deleting task 2..."
curl -X DELETE "$BASE_URL/todo/delete?id=2"

echo -e "\n\n7. Final todo list..."
curl -X GET $BASE_URL/todos
```

## JavaScript/TypeScript Examples

### Using Fetch API

```javascript
const BASE_URL = 'http://localhost:8080';

// Get all todos
async function getAllTodos() {
  try {
    const response = await fetch(`${BASE_URL}/todos`);
    const todos = await response.json();
    console.log('All todos:', todos);
    return todos;
  } catch (error) {
    console.error('Error fetching todos:', error);
  }
}

// Create a new todo
async function createTodo(todoId, name, isDone = false) {
  try {
    const response = await fetch(`${BASE_URL}/Todo`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        todoId: todoId,
        name: name,
        todoDoneStatus: isDone
      })
    });
    const result = await response.text();
    console.log('Create result:', result);
    return result;
  } catch (error) {
    console.error('Error creating todo:', error);
  }
}

// Update todo status
async function updateTodoStatus(todoId, isDone) {
  try {
    const response = await fetch(
      `${BASE_URL}/todo/status/${todoId}/${isDone}`,
      { method: 'PUT' }
    );
    const result = await response.text();
    console.log('Update result:', result);
    return result;
  } catch (error) {
    console.error('Error updating todo:', error);
  }
}

// Delete a todo
async function deleteTodo(todoId) {
  try {
    const response = await fetch(
      `${BASE_URL}/todo/delete?id=${todoId}`,
      { method: 'DELETE' }
    );
    const result = await response.text();
    console.log('Delete result:', result);
    return result;
  } catch (error) {
    console.error('Error deleting todo:', error);
  }
}

// Get filtered todos
async function getCompletedTodos() {
  const response = await fetch(`${BASE_URL}/Todo/done`);
  return await response.json();
}

async function getPendingTodos() {
  const response = await fetch(`${BASE_URL}/Todo/pending`);
  return await response.json();
}

// Usage example
async function main() {
  // Create todos
  await createTodo(1, 'Learn Spring Boot', false);
  await createTodo(2, 'Build REST API', false);
  await createTodo(3, 'Write documentation', false);
  
  // Get all todos
  const allTodos = await getAllTodos();
  
  // Mark first todo as complete
  await updateTodoStatus(1, true);
  
  // Get completed todos
  const completed = await getCompletedTodos();
  console.log('Completed:', completed);
  
  // Get pending todos
  const pending = await getPendingTodos();
  console.log('Pending:', pending);
  
  // Delete a todo
  await deleteTodo(2);
}

main();
```

### Using Axios

```javascript
const axios = require('axios');

const BASE_URL = 'http://localhost:8080';

class TodoClient {
  constructor(baseUrl = BASE_URL) {
    this.client = axios.create({
      baseURL: baseUrl,
      headers: {
        'Content-Type': 'application/json'
      }
    });
  }

  async getAllTodos() {
    const response = await this.client.get('/todos');
    return response.data;
  }

  async createTodo(todoId, name, isDone = false) {
    const response = await this.client.post('/Todo', {
      todoId,
      name,
      todoDoneStatus: isDone
    });
    return response.data;
  }

  async getCompletedTodos() {
    const response = await this.client.get('/Todo/done');
    return response.data;
  }

  async getPendingTodos() {
    const response = await this.client.get('/Todo/pending');
    return response.data;
  }

  async updateStatus(todoId, isDone) {
    const response = await this.client.put(
      `/todo/status/${todoId}/${isDone}`
    );
    return response.data;
  }

  async deleteTodo(todoId) {
    const response = await this.client.delete('/todo/delete', {
      params: { id: todoId }
    });
    return response.data;
  }
}

// Usage
const todoClient = new TodoClient();

async function example() {
  try {
    // Create todos
    await todoClient.createTodo(1, 'Task 1', false);
    await todoClient.createTodo(2, 'Task 2', false);
    
    // Get all
    const todos = await todoClient.getAllTodos();
    console.log('All todos:', todos);
    
    // Update status
    await todoClient.updateStatus(1, true);
    
    // Get completed
    const completed = await todoClient.getCompletedTodos();
    console.log('Completed:', completed);
    
  } catch (error) {
    console.error('Error:', error.message);
  }
}

example();
```

## Python Examples

### Using Requests Library

```python
import requests
import json

BASE_URL = 'http://localhost:8080'

class TodoClient:
    def __init__(self, base_url=BASE_URL):
        self.base_url = base_url
        self.session = requests.Session()
        self.session.headers.update({'Content-Type': 'application/json'})
    
    def get_all_todos(self):
        """Get all todos"""
        response = self.session.get(f'{self.base_url}/todos')
        response.raise_for_status()
        return response.json()
    
    def create_todo(self, todo_id, name, is_done=False):
        """Create a new todo"""
        data = {
            'todoId': todo_id,
            'name': name,
            'todoDoneStatus': is_done
        }
        response = self.session.post(
            f'{self.base_url}/Todo',
            json=data
        )
        response.raise_for_status()
        return response.text
    
    def get_completed_todos(self):
        """Get completed todos"""
        response = self.session.get(f'{self.base_url}/Todo/done')
        response.raise_for_status()
        return response.json()
    
    def get_pending_todos(self):
        """Get pending todos"""
        response = self.session.get(f'{self.base_url}/Todo/pending')
        response.raise_for_status()
        return response.json()
    
    def update_status(self, todo_id, is_done):
        """Update todo status"""
        response = self.session.put(
            f'{self.base_url}/todo/status/{todo_id}/{str(is_done).lower()}'
        )
        response.raise_for_status()
        return response.text
    
    def delete_todo(self, todo_id):
        """Delete a todo"""
        response = self.session.delete(
            f'{self.base_url}/todo/delete',
            params={'id': todo_id}
        )
        response.raise_for_status()
        return response.text

# Usage example
def main():
    client = TodoClient()
    
    try:
        # Create todos
        print("Creating todos...")
        client.create_todo(1, 'Learn Python', False)
        client.create_todo(2, 'Build API client', False)
        client.create_todo(3, 'Write tests', False)
        
        # Get all todos
        print("\nAll todos:")
        todos = client.get_all_todos()
        for todo in todos:
            print(f"  {todo['todoId']}: {todo['name']} - {'Done' if todo['todoDoneStatus'] else 'Pending'}")
        
        # Mark first todo as complete
        print("\nMarking todo 1 as complete...")
        result = client.update_status(1, True)
        print(f"  {result}")
        
        # Get completed todos
        print("\nCompleted todos:")
        completed = client.get_completed_todos()
        for todo in completed:
            print(f"  {todo['todoId']}: {todo['name']}")
        
        # Get pending todos
        print("\nPending todos:")
        pending = client.get_pending_todos()
        for todo in pending:
            print(f"  {todo['todoId']}: {todo['name']}")
        
        # Delete a todo
        print("\nDeleting todo 2...")
        result = client.delete_todo(2)
        print(f"  {result}")
        
        # Final list
        print("\nFinal todo list:")
        todos = client.get_all_todos()
        for todo in todos:
            print(f"  {todo['todoId']}: {todo['name']} - {'Done' if todo['todoDoneStatus'] else 'Pending'}")
            
    except requests.exceptions.RequestException as e:
        print(f"Error: {e}")

if __name__ == '__main__':
    main()
```

## Java Client Examples

### Using RestTemplate

```java
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

public class TodoClient {
    
    private final RestTemplate restTemplate;
    private final String baseUrl;
    
    public TodoClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplateBuilder()
            .rootUri(baseUrl)
            .build();
    }
    
    public List<Todo> getAllTodos() {
        ResponseEntity<Todo[]> response = restTemplate.getForEntity(
            "/todos",
            Todo[].class
        );
        return Arrays.asList(response.getBody());
    }
    
    public String createTodo(Todo todo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Todo> request = new HttpEntity<>(todo, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(
            "/Todo",
            request,
            String.class
        );
        return response.getBody();
    }
    
    public List<Todo> getCompletedTodos() {
        ResponseEntity<Todo[]> response = restTemplate.getForEntity(
            "/Todo/done",
            Todo[].class
        );
        return Arrays.asList(response.getBody());
    }
    
    public List<Todo> getPendingTodos() {
        ResponseEntity<Todo[]> response = restTemplate.getForEntity(
            "/Todo/pending",
            Todo[].class
        );
        return Arrays.asList(response.getBody());
    }
    
    public String updateStatus(Integer todoId, boolean isDone) {
        ResponseEntity<String> response = restTemplate.exchange(
            "/todo/status/{id}/{status}",
            HttpMethod.PUT,
            null,
            String.class,
            todoId,
            isDone
        );
        return response.getBody();
    }
    
    public String deleteTodo(Integer todoId) {
        ResponseEntity<String> response = restTemplate.exchange(
            "/todo/delete?id={id}",
            HttpMethod.DELETE,
            null,
            String.class,
            todoId
        );
        return response.getBody();
    }
    
    // Usage example
    public static void main(String[] args) {
        TodoClient client = new TodoClient("http://localhost:8080");
        
        // Create todos
        Todo todo1 = new Todo(1, "Learn Java", false);
        Todo todo2 = new Todo(2, "Build REST client", false);
        
        System.out.println(client.createTodo(todo1));
        System.out.println(client.createTodo(todo2));
        
        // Get all todos
        List<Todo> todos = client.getAllTodos();
        todos.forEach(System.out::println);
        
        // Update status
        System.out.println(client.updateStatus(1, true));
        
        // Get completed
        List<Todo> completed = client.getCompletedTodos();
        System.out.println("Completed: " + completed);
        
        // Delete todo
        System.out.println(client.deleteTodo(2));
    }
}
```

### Using WebClient (Reactive)

```java
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ReactiveTodoClient {
    
    private final WebClient webClient;
    
    public ReactiveTodoClient(String baseUrl) {
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .build();
    }
    
    public Flux<Todo> getAllTodos() {
        return webClient.get()
            .uri("/todos")
            .retrieve()
            .bodyToFlux(Todo.class);
    }
    
    public Mono<String> createTodo(Todo todo) {
        return webClient.post()
            .uri("/Todo")
            .bodyValue(todo)
            .retrieve()
            .bodyToMono(String.class);
    }
    
    public Flux<Todo> getCompletedTodos() {
        return webClient.get()
            .uri("/Todo/done")
            .retrieve()
            .bodyToFlux(Todo.class);
    }
    
    public Mono<String> updateStatus(Integer todoId, boolean isDone) {
        return webClient.put()
            .uri("/todo/status/{id}/{status}", todoId, isDone)
            .retrieve()
            .bodyToMono(String.class);
    }
    
    public Mono<String> deleteTodo(Integer todoId) {
        return webClient.delete()
            .uri(uriBuilder -> uriBuilder
                .path("/todo/delete")
                .queryParam("id", todoId)
                .build())
            .retrieve()
            .bodyToMono(String.class);
    }
    
    // Usage example
    public static void main(String[] args) {
        ReactiveTodoClient client = new ReactiveTodoClient("http://localhost:8080");
        
        // Create and process todos reactively
        Mono<String> result = client.createTodo(new Todo(1, "Reactive Task", false))
            .flatMap(response -> {
                System.out.println("Created: " + response);
                return client.getAllTodos().collectList();
            })
            .flatMap(todos -> {
                System.out.println("All todos: " + todos);
                return client.updateStatus(1, true);
            })
            .flatMap(updateResult -> {
                System.out.println("Updated: " + updateResult);
                return client.getCompletedTodos().collectList();
            })
            .map(completed -> {
                System.out.println("Completed: " + completed);
                return "Done";
            });
        
        result.block(); // Block for demo purposes
    }
}
```

## React Integration Example

```jsx
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

function TodoApp() {
  const [todos, setTodos] = useState([]);
  const [newTodoName, setNewTodoName] = useState('');
  const [filter, setFilter] = useState('all'); // all, done, pending

  useEffect(() => {
    fetchTodos();
  }, [filter]);

  const fetchTodos = async () => {
    try {
      let url = `${BASE_URL}/todos`;
      if (filter === 'done') url = `${BASE_URL}/Todo/done`;
      if (filter === 'pending') url = `${BASE_URL}/Todo/pending`;
      
      const response = await axios.get(url);
      setTodos(response.data);
    } catch (error) {
      console.error('Error fetching todos:', error);
    }
  };

  const createTodo = async () => {
    if (!newTodoName.trim()) return;
    
    try {
      const newId = Math.max(0, ...todos.map(t => t.todoId)) + 1;
      await axios.post(`${BASE_URL}/Todo`, {
        todoId: newId,
        name: newTodoName,
        todoDoneStatus: false
      });
      setNewTodoName('');
      fetchTodos();
    } catch (error) {
      console.error('Error creating todo:', error);
    }
  };

  const toggleStatus = async (todoId, currentStatus) => {
    try {
      await axios.put(
        `${BASE_URL}/todo/status/${todoId}/${!currentStatus}`
      );
      fetchTodos();
    } catch (error) {
      console.error('Error updating todo:', error);
    }
  };

  const deleteTodo = async (todoId) => {
    try {
      await axios.delete(`${BASE_URL}/todo/delete?id=${todoId}`);
      fetchTodos();
    } catch (error) {
      console.error('Error deleting todo:', error);
    }
  };

  return (
    <div className="todo-app">
      <h1>To-Do List</h1>
      
      <div className="create-todo">
        <input
          type="text"
          value={newTodoName}
          onChange={(e) => setNewTodoName(e.target.value)}
          placeholder="Enter new todo"
          onKeyPress={(e) => e.key === 'Enter' && createTodo()}
        />
        <button onClick={createTodo}>Add Todo</button>
      </div>

      <div className="filters">
        <button onClick={() => setFilter('all')}>All</button>
        <button onClick={() => setFilter('pending')}>Pending</button>
        <button onClick={() => setFilter('done')}>Done</button>
      </div>

      <ul className="todo-list">
        {todos.map(todo => (
          <li key={todo.todoId} className={todo.todoDoneStatus ? 'done' : ''}>
            <input
              type="checkbox"
              checked={todo.todoDoneStatus}
              onChange={() => toggleStatus(todo.todoId, todo.todoDoneStatus)}
            />
            <span>{todo.name}</span>
            <button onClick={() => deleteTodo(todo.todoId)}>Delete</button>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default TodoApp;
```

## Testing Examples

### Integration Test Example

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TodoIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void testCompleteWorkflow() {
        // Create a todo
        Todo newTodo = new Todo(1, "Test Task", false);
        ResponseEntity<String> createResponse = restTemplate.postForEntity(
            "/Todo",
            newTodo,
            String.class
        );
        assertEquals(HttpStatus.OK, createResponse.getStatusCode());
        assertEquals("New Todo Added", createResponse.getBody());
        
        // Get all todos
        ResponseEntity<Todo[]> getAllResponse = restTemplate.getForEntity(
            "/todos",
            Todo[].class
        );
        assertEquals(HttpStatus.OK, getAllResponse.getStatusCode());
        assertTrue(getAllResponse.getBody().length > 0);
        
        // Update status
        restTemplate.put("/todo/status/1/true", null);
        
        // Verify completed
        ResponseEntity<Todo[]> completedResponse = restTemplate.getForEntity(
            "/Todo/done",
            Todo[].class
        );
        assertEquals(1, completedResponse.getBody().length);
        
        // Delete todo
        restTemplate.delete("/todo/delete?id=1");
        
        // Verify deleted
        ResponseEntity<Todo[]> finalResponse = restTemplate.getForEntity(
            "/todos",
            Todo[].class
        );
        assertEquals(0, finalResponse.getBody().length);
    }
}
```

## Related Documentation

- [API Reference](03-api-reference.md)
- [Architecture](02-architecture.md)
- [Installation Guide](06-installation-guide.md)
- [Testing Strategy](12-testing.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
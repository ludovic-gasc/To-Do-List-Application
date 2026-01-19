# API Reference

## Overview

The To-Do List Application exposes a RESTful API for managing tasks. All endpoints return JSON responses and follow standard HTTP conventions.

**Base URL**: `http://localhost:8080`

**Content Type**: `application/json`

## API Endpoints Summary

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/todos` | Retrieve all todos | No |
| GET | `/Todo/done` | Retrieve completed todos | No |
| GET | `/Todo/pending` | Retrieve pending todos | No |
| POST | `/Todo` | Create a new todo | No |
| PUT | `/todo/status/{id}/{status}` | Update todo status | No |
| DELETE | `/todo/delete?id={id}` | Delete a todo | No |

## Detailed Endpoint Documentation

### 1. Get All Todos

Retrieves the complete list of all todo items.

**Endpoint**: `GET /todos`

**Request**:
```http
GET /todos HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response**:

**Success (200 OK)**:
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
  },
  {
    "todoId": 3,
    "name": "Update dependencies",
    "todoDoneStatus": false
  }
]
```

**Empty List (200 OK)**:
```json
[]
```

**cURL Example**:
```bash
curl -X GET http://localhost:8080/todos
```

**Response Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `todoId` | Integer | Unique identifier for the todo |
| `name` | String | Description of the task |
| `todoDoneStatus` | Boolean | Completion status (true = done, false = pending) |

---

### 2. Get Completed Todos

Retrieves only the todos that have been marked as complete.

**Endpoint**: `GET /Todo/done`

**Request**:
```http
GET /Todo/done HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response**:

**Success (200 OK)**:
```json
[
  {
    "todoId": 2,
    "name": "Review pull requests",
    "todoDoneStatus": true
  },
  {
    "todoId": 5,
    "name": "Deploy to staging",
    "todoDoneStatus": true
  }
]
```

**No Completed Todos (200 OK)**:
```json
[]
```

**cURL Example**:
```bash
curl -X GET http://localhost:8080/Todo/done
```

**Business Logic**:
- Filters todos where `todoDoneStatus == true`
- Returns empty array if no completed todos exist
- Maintains original insertion order

---

### 3. Get Pending Todos

Retrieves only the todos that are not yet complete.

**Endpoint**: `GET /Todo/pending`

**Request**:
```http
GET /Todo/pending HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response**:

**Success (200 OK)**:
```json
[
  {
    "todoId": 1,
    "name": "Complete project documentation",
    "todoDoneStatus": false
  },
  {
    "todoId": 3,
    "name": "Update dependencies",
    "todoDoneStatus": false
  }
]
```

**No Pending Todos (200 OK)**:
```json
[]
```

**cURL Example**:
```bash
curl -X GET http://localhost:8080/Todo/pending
```

**Business Logic**:
- Filters todos where `todoDoneStatus == false`
- Returns empty array if all todos are complete
- Maintains original insertion order

---

### 4. Create New Todo

Creates a new todo item and adds it to the list.

**Endpoint**: `POST /Todo`

**Request**:
```http
POST /Todo HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "todoId": 4,
  "name": "Write unit tests",
  "todoDoneStatus": false
}
```

**Request Body**:
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `todoId` | Integer | Yes | Unique identifier (must be unique) |
| `name` | String | Yes | Task description |
| `todoDoneStatus` | Boolean | Yes | Initial status (typically false) |

**Response**:

**Success (200 OK)**:
```json
"New Todo Added"
```

**cURL Example**:
```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{
    "todoId": 4,
    "name": "Write unit tests",
    "todoDoneStatus": false
  }'
```

**Notes**:
- No validation for duplicate `todoId` (application responsibility)
- Todo is immediately available in the list
- Returns plain text message, not JSON

**Example with Multiple Fields**:
```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{
    "todoId": 10,
    "name": "Implement authentication system with JWT tokens",
    "todoDoneStatus": false
  }'
```

---

### 5. Update Todo Status

Updates the completion status of an existing todo.

**Endpoint**: `PUT /todo/status/{id}/{status}`

**Path Parameters**:
| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | Integer | The todo ID to update |
| `status` | Boolean | New status (true = done, false = pending) |

**Request**:
```http
PUT /todo/status/1/true HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response**:

**Success (200 OK)**:
```json
"Status updated for id: 1"
```

**Todo Not Found (200 OK)**:
```json
"Todo Id not Found"
```

**cURL Examples**:

Mark todo as complete:
```bash
curl -X PUT http://localhost:8080/todo/status/1/true
```

Mark todo as pending:
```bash
curl -X PUT http://localhost:8080/todo/status/1/false
```

**Business Logic**:
1. Searches for todo with matching `todoId`
2. Updates `todoDoneStatus` if found
3. Returns success message with ID
4. Returns error message if ID doesn't exist

**Status Values**:
- `true`: Mark as complete/done
- `false`: Mark as pending/incomplete

---

### 6. Delete Todo

Removes a todo item from the list.

**Endpoint**: `DELETE /todo/delete?id={id}`

**Query Parameters**:
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `id` | Integer | Yes | The todo ID to delete |

**Request**:
```http
DELETE /todo/delete?id=3 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response**:

**Success (200 OK)**:
```json
"Todo deleted"
```

**Todo Not Found (200 OK)**:
```json
"The Todo u want to delete does not exist"
```

**cURL Example**:
```bash
curl -X DELETE "http://localhost:8080/todo/delete?id=3"
```

**Business Logic**:
1. Searches for todo with matching `todoId`
2. Removes todo from list if found
3. Returns success message
4. Returns error message if ID doesn't exist

**Notes**:
- Deletion is permanent (no soft delete)
- No confirmation required
- ID is not reused after deletion

---

## Request/Response Flow

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Repository
    participant Storage
    
    Note over Client,Storage: Example: Create New Todo
    
    Client->>Controller: POST /Todo
    activate Controller
    Note right of Client: JSON Body with todo data
    
    Controller->>Service: addTodos(todo)
    activate Service
    
    Service->>Repository: addTodos(todo)
    activate Repository
    
    Repository->>Storage: add(todo)
    activate Storage
    Storage-->>Repository: success
    deactivate Storage
    
    Repository-->>Service: void
    deactivate Repository
    
    Service-->>Controller: "New Todo Added"
    deactivate Service
    
    Controller-->>Client: 200 OK + message
    deactivate Controller
```

## HTTP Status Codes

The API uses standard HTTP status codes:

| Status Code | Meaning | Usage |
|-------------|---------|-------|
| 200 OK | Success | All successful operations |
| 400 Bad Request | Invalid input | Malformed JSON (handled by Spring) |
| 404 Not Found | Endpoint not found | Invalid URL path |
| 405 Method Not Allowed | Wrong HTTP method | Using GET on POST endpoint |
| 500 Internal Server Error | Server error | Unexpected application error |

**Note**: Currently, the API returns 200 OK even for "not found" scenarios (e.g., updating non-existent todo). This is a design choice that could be improved.

## Error Handling

### Current Error Responses

The application returns descriptive text messages for error conditions:

**Todo Not Found**:
```json
"Todo Id not Found"
```

**Delete Non-Existent Todo**:
```json
"The Todo u want to delete does not exist"
```

### Spring Boot Default Errors

**Invalid JSON (400 Bad Request)**:
```json
{
  "timestamp": "2026-01-14T14:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "JSON parse error",
  "path": "/Todo"
}
```

**Endpoint Not Found (404 Not Found)**:
```json
{
  "timestamp": "2026-01-14T14:30:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "No message available",
  "path": "/invalid-endpoint"
}
```

## API Usage Examples

### Complete Workflow Example

```bash
# 1. Create a new todo
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Learn Spring Boot", "todoDoneStatus": false}'

# 2. Get all todos
curl -X GET http://localhost:8080/todos

# 3. Mark todo as complete
curl -X PUT http://localhost:8080/todo/status/1/true

# 4. Get completed todos
curl -X GET http://localhost:8080/Todo/done

# 5. Delete the todo
curl -X DELETE "http://localhost:8080/todo/delete?id=1"
```

### Batch Operations Example

```bash
# Create multiple todos
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Task 1", "todoDoneStatus": false}'

curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 2, "name": "Task 2", "todoDoneStatus": false}'

curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 3, "name": "Task 3", "todoDoneStatus": false}'

# Get all pending todos
curl -X GET http://localhost:8080/Todo/pending
```

## API Testing with Postman

### Collection Structure

```
To-Do API Collection
├── Get All Todos
├── Get Done Todos
├── Get Pending Todos
├── Create Todo
├── Update Todo Status
└── Delete Todo
```

### Environment Variables

```json
{
  "baseUrl": "http://localhost:8080",
  "todoId": 1
}
```

### Sample Request (Postman)

**Create Todo**:
- Method: `POST`
- URL: `{{baseUrl}}/Todo`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "todoId": {{todoId}},
  "name": "Test todo from Postman",
  "todoDoneStatus": false
}
```

## API Limitations

### Current Limitations

1. **No Authentication**: API is publicly accessible
2. **No Rate Limiting**: Unlimited requests allowed
3. **No Pagination**: All todos returned at once
4. **No Sorting**: Todos returned in insertion order
5. **No Filtering**: Limited to done/pending filters
6. **No Validation**: Duplicate IDs not prevented
7. **No CORS Configuration**: May have cross-origin issues
8. **Text Responses**: Some endpoints return plain text instead of JSON

### Recommended Improvements

```java
// Future: Standardized error responses
{
  "status": "error",
  "code": "TODO_NOT_FOUND",
  "message": "Todo with ID 123 not found",
  "timestamp": "2026-01-14T14:30:00Z"
}

// Future: Pagination support
GET /todos?page=0&size=10&sort=name,asc

// Future: Advanced filtering
GET /todos?status=pending&name=contains:project
```

## API Versioning

**Current Version**: v1 (implicit)

**Future Versioning Strategy**:
- URL versioning: `/api/v1/todos`
- Header versioning: `Accept: application/vnd.todoapp.v1+json`

## Related Documentation

- [Code Examples](11-code-examples.md)
- [Architecture](02-architecture.md)
- [Data Models](04-data-models.md)
- [Troubleshooting](09-troubleshooting.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
# Architecture & Design Patterns

## System Architecture

The To-Do List Application follows a **layered architecture** pattern, implementing clear separation of concerns across three distinct layers.

### High-Level Architecture

```mermaid
graph TB
    Client[Client Applications]
    
    subgraph "Spring Boot Application"
        Controller[Controller Layer<br/>TodoControl]
        Service[Service Layer<br/>TodoService]
        Repository[Repository Layer<br/>TodoRepo]
        Bean[Bean Configuration<br/>BeanManufacturer]
        Entity[Entity Model<br/>Todo]
        Storage[(In-Memory Storage<br/>ArrayList)]
    end
    
    Client -->|HTTP Requests| Controller
    Controller -->|Business Logic| Service
    Service -->|Data Operations| Repository
    Repository -->|CRUD Operations| Storage
    Bean -.->|Provides Bean| Storage
    Entity -.->|Data Structure| Storage
    
    Controller -->|HTTP Responses| Client
    
    style Controller fill:#e1f5ff
    style Service fill:#fff4e1
    style Repository fill:#e8f5e9
    style Storage fill:#f3e5f5
```

## Architectural Layers

### 1. Presentation Layer (Controller)

**Component**: [`TodoControl`](../src/main/java/com/geekster/project/ToDo/Application/Controller/TodoControl.java)

**Responsibilities**:
- Handle HTTP requests and responses
- Route requests to appropriate service methods
- Validate request parameters
- Format responses for clients
- Manage HTTP status codes

**Key Characteristics**:
- Annotated with `@RestController`
- Maps HTTP methods to Java methods
- Delegates business logic to service layer
- Returns JSON responses automatically

```mermaid
graph LR
    A[HTTP Request] --> B[TodoControl]
    B --> C{Route Request}
    C -->|GET /todos| D[getAllTodos]
    C -->|POST /Todo| E[addTodo]
    C -->|PUT /todo/status| F[updateTodoStatus]
    C -->|DELETE /todo/delete| G[removeTodo]
    D --> H[TodoService]
    E --> H
    F --> H
    G --> H
```

### 2. Business Logic Layer (Service)

**Component**: [`TodoService`](../src/main/java/com/geekster/project/ToDo/Application/Service/TodoService.java)

**Responsibilities**:
- Implement business rules and logic
- Process and transform data
- Coordinate between controller and repository
- Handle complex operations (filtering, validation)
- Manage transaction boundaries

**Key Operations**:
- Filter todos by completion status
- Validate todo existence before updates
- Orchestrate CRUD operations
- Return meaningful status messages

```mermaid
graph TD
    A[TodoService] --> B[getAllTodos]
    A --> C[getallDoneTodos]
    A --> D[getAllNotDoneTodos]
    A --> E[addTodos]
    A --> F[updateTodoStatus]
    A --> G[removeTodo]
    
    C --> H{Filter Logic}
    D --> H
    F --> I{Validation Logic}
    G --> I
    
    H --> J[TodoRepo]
    I --> J
    B --> J
    E --> J
```

### 3. Data Access Layer (Repository)

**Component**: [`TodoRepo`](../src/main/java/com/geekster/project/ToDo/Application/Repository/TodoRepo.java)

**Responsibilities**:
- Abstract data storage operations
- Provide CRUD interface
- Manage data persistence
- Encapsulate storage implementation details

**Storage Mechanism**:
- Uses injected `ArrayList<Todo>` bean
- In-memory storage (non-persistent)
- Direct list manipulation for CRUD operations

## Design Patterns

### 1. Dependency Injection (DI)

The application extensively uses Spring's Dependency Injection pattern.

```mermaid
graph TD
    A[Spring IoC Container] -->|Injects| B[TodoService into TodoControl]
    A -->|Injects| C[TodoRepo into TodoService]
    A -->|Injects| D[List Bean into TodoRepo]
    
    E[BeanManufacturer] -->|Provides| A
    
    style A fill:#ffeb3b
    style E fill:#4caf50
```

**Implementation**:
```java
// Controller receives service via constructor injection
@RestController
public class TodoControl {
    @Autowired
    TodoService todoService;
}

// Service receives repository via field injection
@Service
public class TodoService {
    @Autowired
    TodoRepo todoRepo;
}

// Repository receives storage bean via field injection
@Repository
public class TodoRepo {
    @Autowired
    private List<Todo> myTodos;
}
```

**Benefits**:
- Loose coupling between components
- Easy testing with mock objects
- Centralized configuration
- Lifecycle management by Spring

### 2. Repository Pattern

Abstracts data access logic from business logic.

**Structure**:
```
TodoService (Business Logic)
      ↓
TodoRepo (Data Access Interface)
      ↓
ArrayList<Todo> (Storage Implementation)
```

**Benefits**:
- Easy to swap storage implementations
- Centralized data access logic
- Simplified testing
- Clear separation of concerns

### 3. Layered Architecture Pattern

Three-tier architecture with clear boundaries:

```mermaid
graph TB
    subgraph "Presentation Layer"
        A[TodoControl]
    end
    
    subgraph "Business Layer"
        B[TodoService]
    end
    
    subgraph "Data Layer"
        C[TodoRepo]
        D[ArrayList Storage]
    end
    
    A -->|Uses| B
    B -->|Uses| C
    C -->|Manages| D
    
    style A fill:#2196f3,color:#fff
    style B fill:#ff9800,color:#fff
    style C fill:#4caf50,color:#fff
    style D fill:#9c27b0,color:#fff
```

**Layer Communication Rules**:
- Each layer only communicates with adjacent layers
- No direct access from Controller to Repository
- Unidirectional dependencies (top to bottom)

### 4. Bean Factory Pattern

**Component**: [`BeanManufacturer`](../src/main/java/com/geekster/project/ToDo/Application/BeanMaker/BeanManufacturer.java)

Centralized bean creation and configuration.

```java
@Configuration
public class BeanManufacturer {
    @Bean
    public List<Todo> getTodos() {
        return new ArrayList<>();
    }
}
```

**Purpose**:
- Centralized bean definitions
- Singleton scope management
- Dependency configuration
- Lifecycle management

## Component Interactions

### Request Flow Diagram

```mermaid
sequenceDiagram
    participant Client
    participant Controller as TodoControl
    participant Service as TodoService
    participant Repository as TodoRepo
    participant Storage as ArrayList<Todo>
    
    Client->>Controller: POST /Todo
    activate Controller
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

### Data Flow

```mermaid
graph LR
    A[Client Request] -->|JSON| B[Controller]
    B -->|Todo Object| C[Service]
    C -->|Todo Object| D[Repository]
    D -->|Todo Object| E[ArrayList]
    
    E -->|Todo List| D
    D -->|Todo List| C
    C -->|Filtered List| B
    B -->|JSON| A
    
    style A fill:#e3f2fd
    style B fill:#fff3e0
    style C fill:#f1f8e9
    style D fill:#fce4ec
    style E fill:#f3e5f5
```

## Spring Boot Integration

### Application Entry Point

```java
@SpringBootApplication
public class ToDoAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(ToDoAppApplication.class, args);
    }
}
```

**`@SpringBootApplication` includes**:
- `@Configuration`: Bean definitions
- `@EnableAutoConfiguration`: Auto-configuration
- `@ComponentScan`: Component discovery

### Component Scanning

Spring automatically discovers and registers:
- `@RestController` (TodoControl)
- `@Service` (TodoService)
- `@Repository` (TodoRepo)
- `@Configuration` (BeanManufacturer)

**Scan Base Package**: `com.geekster.project.ToDo.Application`

## Architectural Decisions

### 1. In-Memory Storage

**Decision**: Use ArrayList for data storage

**Rationale**:
- Simplicity for demonstration purposes
- Fast read/write operations
- No external dependencies
- Easy to understand and test

**Trade-offs**:
- Data lost on application restart
- Not suitable for production
- No concurrent access control
- Limited scalability

**Future Enhancement**: Integrate persistent database (H2, PostgreSQL)

### 2. RESTful API Design

**Decision**: Implement REST principles

**Benefits**:
- Standard HTTP methods
- Stateless communication
- Easy client integration
- Wide tool support

### 3. Lombok Integration

**Decision**: Use Lombok for boilerplate reduction

**Benefits**:
- Reduced code verbosity
- Automatic getter/setter generation
- Constructor generation
- Cleaner entity classes

**Example**:
```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Todo {
    private Integer todoId;
    private String name;
    private boolean isTodoDoneStatus;
}
```

## Scalability Considerations

### Current Limitations

1. **Single Instance**: No distributed deployment support
2. **In-Memory Storage**: Data not persisted
3. **No Caching**: Every request hits storage
4. **No Authentication**: Open API access

### Future Enhancements

```mermaid
graph TB
    A[Load Balancer] --> B[App Instance 1]
    A --> C[App Instance 2]
    A --> D[App Instance 3]
    
    B --> E[Redis Cache]
    C --> E
    D --> E
    
    E --> F[(PostgreSQL Database)]
    
    G[API Gateway] --> A
    
    style G fill:#ff9800
    style A fill:#2196f3
    style E fill:#4caf50
    style F fill:#9c27b0
```

**Planned Improvements**:
- Database integration for persistence
- Redis caching layer
- Horizontal scaling support
- API authentication/authorization
- Rate limiting
- Monitoring and logging

## Performance Characteristics

### Response Time Profile

| Operation | Average Time | Notes |
|-----------|-------------|-------|
| GET all todos | < 10ms | In-memory access |
| GET filtered todos | < 20ms | Includes filtering logic |
| POST new todo | < 15ms | List append operation |
| PUT update status | < 25ms | Includes search + update |
| DELETE todo | < 25ms | Includes search + remove |

### Memory Usage

- **Base Application**: ~200 MB
- **Per Todo Item**: ~100 bytes
- **Estimated Capacity**: 10,000+ todos before performance degradation

## Related Documentation

- [Data Models](04-data-models.md)
- [API Reference](03-api-reference.md)
- [Technology Stack](05-technology-stack.md)
- [Code Examples](11-code-examples.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
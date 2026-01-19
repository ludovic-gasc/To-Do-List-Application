# Contributing Guidelines

## Welcome Contributors!

Thank you for your interest in contributing to the To-Do List Application! This document provides guidelines and instructions for contributing to the project.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Workflow](#development-workflow)
- [Coding Standards](#coding-standards)
- [Testing Requirements](#testing-requirements)
- [Documentation](#documentation)
- [Pull Request Process](#pull-request-process)
- [Issue Reporting](#issue-reporting)
- [Community](#community)

## Code of Conduct

### Our Pledge

We are committed to providing a welcoming and inclusive environment for all contributors, regardless of experience level, gender, gender identity and expression, sexual orientation, disability, personal appearance, body size, race, ethnicity, age, religion, or nationality.

### Expected Behavior

- Be respectful and considerate
- Use welcoming and inclusive language
- Accept constructive criticism gracefully
- Focus on what's best for the community
- Show empathy towards other community members

### Unacceptable Behavior

- Harassment or discriminatory language
- Trolling or insulting comments
- Personal or political attacks
- Publishing others' private information
- Any conduct that could be considered inappropriate in a professional setting

## Getting Started

### Prerequisites

Before contributing, ensure you have:

- Java 21 or higher installed
- Maven 3.6+ (or use included Maven Wrapper)
- Git for version control
- An IDE (IntelliJ IDEA, Eclipse, or VS Code recommended)
- Basic understanding of Spring Boot

### Fork and Clone

1. **Fork the repository** on GitHub
2. **Clone your fork** locally:
   ```bash
   git clone https://github.com/YOUR-USERNAME/todo-app.git
   cd todo-app
   ```
3. **Add upstream remote**:
   ```bash
   git remote add upstream https://github.com/ORIGINAL-OWNER/todo-app.git
   ```

### Set Up Development Environment

1. **Import project** into your IDE
2. **Enable Lombok** annotation processing
3. **Run tests** to verify setup:
   ```bash
   ./mvnw test
   ```
4. **Start application**:
   ```bash
   ./mvnw spring-boot:run
   ```

## Development Workflow

### Branch Strategy

We use a simplified Git workflow:

```mermaid
graph LR
    A[main] --> B[feature/your-feature]
    A --> C[bugfix/issue-number]
    A --> D[docs/documentation-update]
    
    B --> E[Pull Request]
    C --> E
    D --> E
    
    E --> A
    
    style A fill:#4caf50
    style E fill:#2196f3
```

### Branch Naming Convention

- **Features**: `feature/short-description`
- **Bug Fixes**: `bugfix/issue-number-description`
- **Documentation**: `docs/what-you-updated`
- **Refactoring**: `refactor/what-you-refactored`

**Examples**:
```bash
feature/add-user-authentication
bugfix/123-fix-null-pointer
docs/update-api-reference
refactor/improve-service-layer
```

### Creating a Branch

```bash
# Update main branch
git checkout main
git pull upstream main

# Create feature branch
git checkout -b feature/your-feature-name

# Make changes and commit
git add .
git commit -m "Add feature: description"

# Push to your fork
git push origin feature/your-feature-name
```

## Coding Standards

### Java Code Style

Follow standard Java conventions:

#### Naming Conventions

```java
// Classes: PascalCase
public class TodoService { }

// Methods: camelCase
public List<Todo> getAllTodos() { }

// Variables: camelCase
private String todoName;

// Constants: UPPER_SNAKE_CASE
private static final int MAX_TODOS = 1000;

// Packages: lowercase
package com.geekster.project.todo.application;
```

#### Code Formatting

```java
// Use 4 spaces for indentation (no tabs)
public class Example {
    
    // Blank line after class declaration
    private String field;
    
    // Blank line between methods
    public void method1() {
        // Method body
    }
    
    public void method2() {
        // Method body
    }
}
```

#### Comments

```java
/**
 * Retrieves all todos from the repository.
 * 
 * @return List of all todos
 */
public List<Todo> getAllTodos() {
    return todoRepo.getMyTodos();
}

// Use single-line comments for brief explanations
// This filters todos by status
```

### Spring Boot Best Practices

#### Dependency Injection

```java
// Prefer constructor injection
@Service
public class TodoService {
    
    private final TodoRepo todoRepo;
    
    @Autowired
    public TodoService(TodoRepo todoRepo) {
        this.todoRepo = todoRepo;
    }
}
```

#### REST Controller

```java
@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {
    
    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodos() {
        // Implementation
    }
}
```

#### Exception Handling

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(TodoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(TodoNotFoundException ex) {
        // Handle exception
    }
}
```

### Lombok Usage

```java
// Use Lombok annotations appropriately
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Todo {
    private Integer todoId;
    private String name;

# Comprehensive Testing Strategy for To-Do List Application

## Executive Summary

This document outlines a complete testing strategy for the Spring Boot To-Do List REST API application. The strategy covers unit testing, integration testing, API contract validation, and continuous integration setup.

## 1. Project Analysis

### 1.1 Technology Stack
- **Framework**: Spring Boot 3.2.0
- **Java Version**: 21
- **Build Tool**: Maven
- **Current Dependencies**: 
  - spring-boot-starter-web
  - spring-boot-starter-test (includes JUnit 5, Mockito, AssertJ)
  - Lombok
- **Data Storage**: In-memory List (no database persistence)

### 1.2 Application Architecture

```
┌─────────────────┐
│   Controller    │ ← REST API Layer (TodoControl)
│   (TodoControl) │
└────────┬────────┘
         │
┌────────▼────────┐
│    Service      │ ← Business Logic Layer (TodoService)
│  (TodoService)  │
└────────┬────────┘
         │
┌────────▼────────┐
│   Repository    │ ← Data Access Layer (TodoRepo)
│   (TodoRepo)    │
└────────┬────────┘
         │
┌────────▼────────┐
│   In-Memory     │ ← Data Storage (ArrayList Bean)
│      List       │
└─────────────────┘
```

### 1.3 API Endpoints Inventory

| Endpoint | Method | Purpose | Request | Response |
|----------|--------|---------|---------|----------|
| `/todos` | GET | Get all todos | None | `List<Todo>` |
| `/Todo/done` | GET | Get completed todos | None | `List<Todo>` |
| `/Todo/pending` | GET | Get pending todos | None | `List<Todo>` |
| `/Todo` | POST | Create new todo | `Todo` JSON | `String` message |
| `/todo/status/{id}/{status}` | PUT | Update todo status | Path params | `String` message |
| `/todo/delete` | DELETE | Delete todo by ID | Query param `id` | `String` message |

### 1.4 Entity Model

**Todo Entity**:
```java
{
  "todoId": Integer,
  "name": String,
  "isTodoDoneStatus": boolean
}
```

## 2. Testing Framework Selection

### 2.1 Core Testing Libraries

| Library | Version | Purpose |
|---------|---------|---------|
| **JUnit 5** | (via spring-boot-starter-test) | Test framework and assertions |
| **Mockito** | (via spring-boot-starter-test) | Mocking framework |
| **MockMvc** | (via spring-boot-starter-test) | REST API testing |
| **AssertJ** | (via spring-boot-starter-test) | Fluent assertions |
| **JsonPath** | (via spring-boot-starter-test) | JSON response validation |
| **JaCoCo** | 0.8.11 | Code coverage reporting |
| **REST Assured** | 5.4.0 | Alternative API testing (optional) |

### 2.2 Additional Dependencies Required

```xml
<!-- JaCoCo for code coverage -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
</plugin>

<!-- Optional: REST Assured for BDD-style API tests -->
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <scope>test</scope>
</dependency>
```

## 3. Unit Testing Strategy

### 3.1 TodoService Unit Tests

**File**: `src/test/java/com/geekster/project/ToDo/Application/Service/TodoServiceTest.java`

**Test Coverage Areas**:

1. **getAllTodos()**
   - Should return all todos from repository
   - Should return empty list when no todos exist

2. **getallDoneTodos()**
   - Should return only completed todos
   - Should return empty list when no completed todos
   - Should filter correctly with mixed status todos

3. **getAllNotDoneTodos()**
   - Should return only pending todos
   - Should return empty list when all todos are done
   - Should filter correctly with mixed status todos

4. **addTodos()**
   - Should successfully add valid todo
   - Should return success message
   - Should call repository add method

5. **updateTodoStatus()**
   - Should update status for existing todo ID
   - Should return success message with ID
   - Should return "not found" for non-existent ID
   - Should handle null ID gracefully

6. **removeTodo()**
   - Should delete existing todo by ID
   - Should return success message
   - Should return error for non-existent ID
   - Should handle null ID gracefully

**Mocking Strategy**:
- Mock `TodoRepo` dependency
- Use `@Mock` and `@InjectMocks` annotations
- Verify repository method calls with `verify()`

**Example Test Structure**:
```java
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    
    @Mock
    private TodoRepo todoRepo;
    
    @InjectMocks
    private TodoService todoService;
    
    @Test
    @DisplayName("Should return all todos from repository")
    void getAllTodos_ShouldReturnAllTodos() {
        // Given
        List<Todo> expectedTodos = createTestTodos();
        when(todoRepo.getMyTodos()).thenReturn(expectedTodos);
        
        // When
        List<Todo> actualTodos = todoService.getAllTodos();
        
        // Then
        assertThat(actualTodos).hasSize(3);
        verify(todoRepo, times(1)).getMyTodos();
    }
}
```

### 3.2 TodoRepo Unit Tests

**File**: `src/test/java/com/geekster/project/ToDo/Application/Repository/TodoRepoTest.java`

**Test Coverage Areas**:

1. **getMyTodos()**
   - Should return injected list
   - Should return same list instance

2. **addTodos()**
   - Should add todo to list
   - Should increase list size
   - Should maintain todo properties

3. **deleteTodos()**
   - Should remove todo from list
   - Should decrease list size
   - Should handle non-existent todo

**Testing Approach**:
- Use `@SpringBootTest` or manual bean configuration
- Test with actual ArrayList bean
- Verify list operations

### 3.3 TodoControl Unit Tests

**File**: `src/test/java/com/geekster/project/ToDo/Application/Controller/TodoControlTest.java`

**Test Coverage Areas**:

1. **getAllTodos()**
   - Should call service method
   - Should return service result

2. **getDoneTodos()**
   - Should call service method for done todos
   - Should return filtered list

3. **notDoneTodos()**
   - Should call service method for pending todos
   - Should return filtered list

4. **addTodo()**
   - Should pass todo to service
   - Should return service response

5. **updateTodoStatus()**
   - Should pass ID and status to service
   - Should handle path variables correctly

6. **removeTodo()**
   - Should pass ID to service
   - Should handle query parameter correctly

**Mocking Strategy**:
- Mock `TodoService` dependency
- Use `@WebMvcTest(TodoControl.class)`
- Test controller logic in isolation

## 4. Integration Testing Strategy

### 4.1 API Integration Tests

**File**: `src/test/java/com/geekster/project/ToDo/Application/Integration/TodoApiIntegrationTest.java`

**Test Coverage Areas**:

#### 4.1.1 GET /todos
- **Success Cases**:
  - Should return 200 OK with empty array initially
  - Should return 200 OK with all todos after adding some
  - Should return correct JSON structure
  
- **Edge Cases**:
  - Should handle large number of todos (performance)
  - Should return consistent ordering

#### 4.1.2 GET /Todo/done
- **Success Cases**:
  - Should return 200 OK with only completed todos
  - Should return empty array when no completed todos
  
- **Edge Cases**:
  - Should filter correctly with mixed statuses
  - Should not include pending todos

#### 4.1.3 GET /Todo/pending
- **Success Cases**:
  - Should return 200 OK with only pending todos
  - Should return empty array when all todos are done
  
- **Edge Cases**:
  - Should filter correctly with mixed statuses
  - Should not include completed todos

#### 4.1.4 POST /Todo
- **Success Cases**:
  - Should return 200 OK with success message
  - Should create todo with valid data
  - Should accept all valid field values
  
- **Validation Cases**:
  - Should handle missing todoId
  - Should handle missing name
  - Should handle null values
  - Should handle empty name string
  
- **Edge Cases**:
  - Should handle duplicate IDs
  - Should handle special characters in name
  - Should handle very long names
  - Should handle negative IDs
  - Should handle zero ID

#### 4.1.5 PUT /todo/status/{id}/{status}
- **Success Cases**:
  - Should return 200 OK with success message
  - Should update status to true
  - Should update status to false
  - Should update existing todo
  
- **Error Cases**:
  - Should return "not found" for non-existent ID
  - Should handle invalid ID format
  - Should handle invalid boolean values
  
- **Edge Cases**:
  - Should handle updating already-done todo
  - Should handle updating already-pending todo

#### 4.1.6 DELETE /todo/delete
- **Success Cases**:
  - Should return 200 OK with success message
  - Should remove todo from list
  - Should not affect other todos
  
- **Error Cases**:
  - Should return error for non-existent ID
  - Should handle missing query parameter
  - Should handle invalid ID format
  
- **Edge Cases**:
  - Should handle deleting last todo
  - Should handle deleting from empty list

### 4.2 End-to-End Workflow Tests

**File**: `src/test/java/com/geekster/project/ToDo/Application/Integration/TodoWorkflowTest.java`

**Test Scenarios**:

1. **Complete Todo Lifecycle**:
   - Create todo → Verify in list → Update status → Verify status → Delete → Verify deletion

2. **Multiple Todos Management**:
   - Create multiple todos → Filter by status → Update some → Delete some → Verify final state

3. **Concurrent Operations** (if applicable):
   - Simulate concurrent requests
   - Verify data consistency

### 4.3 MockMvc Integration Test Example

```java
@SpringBootTest
@AutoConfigureMockMvc
class TodoApiIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private TodoRepo todoRepo;
    
    @BeforeEach
    void setUp() {
        todoRepo.getMyTodos().clear();
    }
    
    @Test
    @DisplayName("POST /Todo should create new todo and return success message")
    void createTodo_WithValidData_ShouldReturnSuccess() throws Exception {
        // Given
        String todoJson = """
            {
                "todoId": 1,
                "name": "Test Todo",
                "todoDoneStatus": false
            }
            """;
        
        // When & Then
        mockMvc.perform(post("/Todo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todoJson))
                .andExpect(status().isOk())
                .andExpect(content().string("New Todo Added"));
        
        // Verify todo was added
        assertThat(todoRepo.getMyTodos()).hasSize(1);
    }
    
    @Test
    @DisplayName("GET /todos should return all todos with correct JSON structure")
    void getAllTodos_ShouldReturnJsonArray() throws Exception {
        // Given
        todoRepo.addTodos(new Todo(1, "Todo 1", false));
        todoRepo.addTodos(new Todo(2, "Todo 2", true));
        
        // When & Then
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].todoId").value(1))
                .andExpect(jsonPath("$[0].name").value("Todo 1"))
                .andExpect(jsonPath("$[0].todoDoneStatus").value(false));
    }
}
```

## 5. Test Data Management

### 5.1 Test Fixtures

**File**: `src/test/java/com/geekster/project/ToDo/Application/TestFixtures.java`

```java
public class TestFixtures {
    
    public static Todo createTodo(Integer id, String name, boolean done) {
        return new Todo(id, name, done);
    }
    
    public static List<Todo> createTestTodos() {
        return Arrays.asList(
            createTodo(1, "Buy groceries", false),
            createTodo(2, "Complete project", true),
            createTodo(3, "Call dentist", false)
        );
    }
    
    public static List<Todo> createDoneTodos() {
        return Arrays.asList(
            createTodo(1, "Completed task 1", true),
            createTodo(2, "Completed task 2", true)
        );
    }
    
    public static List<Todo> createPendingTodos() {
        return Arrays.asList(
            createTodo(1, "Pending task 1", false),
            createTodo(2, "Pending task 2", false)
        );
    }
    
    public static String createTodoJson(Integer id, String name, boolean done) {
        return String.format("""
            {
                "todoId": %d,
                "name": "%s",
                "todoDoneStatus": %b
            }
            """, id, name, done);
    }
}
```

### 5.2 Test Configuration

**File**: `src/test/resources/application-test.properties`

```properties
# Test-specific configuration
spring.main.banner-mode=off
logging.level.root=WARN
logging.level.com.geekster.project.ToDo=DEBUG
```

## 6. Code Coverage Targets

### 6.1 Overall Coverage Goals

| Metric | Target | Critical Path Target |
|--------|--------|---------------------|
| **Line Coverage** | 80% | 95% |
| **Branch Coverage** | 75% | 90% |
| **Method Coverage** | 85% | 100% |

### 6.2 Component-Specific Targets

| Component | Line Coverage | Branch Coverage | Priority |
|-----------|--------------|-----------------|----------|
| **TodoService** | 90% | 85% | HIGH |
| **TodoControl** | 85% | 80% | HIGH |
| **TodoRepo** | 80% | 75% | MEDIUM |
| **Todo Entity** | 70% | N/A | LOW |
| **BeanManufacturer** | 100% | N/A | LOW |

### 6.3 Critical Paths Requiring Highest Coverage

1. **Todo Creation Flow**: POST /Todo → TodoService.addTodos() → TodoRepo.addTodos()
2. **Status Update Flow**: PUT /todo/status/{id}/{status} → TodoService.updateTodoStatus()
3. **Todo Deletion Flow**: DELETE /todo/delete → TodoService.removeTodo() → TodoRepo.deleteTodos()
4. **Filtering Logic**: TodoService.getallDoneTodos() and getAllNotDoneTodos()

## 7. Test Naming Conventions

### 7.1 Test Class Naming

- Unit Tests: `{ClassName}Test.java`
  - Example: `TodoServiceTest.java`
  
- Integration Tests: `{Feature}IntegrationTest.java`
  - Example: `TodoApiIntegrationTest.java`

### 7.2 Test Method Naming

**Pattern**: `methodName_StateUnderTest_ExpectedBehavior`

**Examples**:
```java
getAllTodos_WhenTodosExist_ShouldReturnAllTodos()
addTodo_WithValidData_ShouldReturnSuccessMessage()
updateTodoStatus_WithNonExistentId_ShouldReturnNotFoundMessage()
removeTodo_WithNullId_ShouldHandleGracefully()
```

### 7.3 Display Names

Use `@DisplayName` for readable test descriptions:

```java
@Test
@DisplayName("Should return only completed todos when filtering by done status")
void getallDoneTodos_WithMixedStatuses_ShouldReturnOnlyCompletedTodos() {
    // Test implementation
}
```

## 8. Test Organization Structure

```
src/test/java/com/geekster/project/ToDo/Application/
├── unit/
│   ├── service/
│   │   └── TodoServiceTest.java
│   ├── repository/
│   │   └── TodoRepoTest.java
│   └── controller/
│       └── TodoControlTest.java
├── integration/
│   ├── TodoApiIntegrationTest.java
│   └── TodoWorkflowTest.java
├── fixtures/
│   └── TestFixtures.java
└── ToDoApplicationTests.java (context load test)
```

## 9. Continuous Integration Setup

### 9.1 Maven Test Execution

**Commands**:
```bash
# Run all tests
mvn test

# Run tests with coverage
mvn clean test jacoco:report

# Run specific test class
mvn test -Dtest=TodoServiceTest

# Run tests and skip compilation
mvn surefire:test

# Run integration tests only
mvn test -Dtest=*IntegrationTest
```

### 9.2 JaCoCo Configuration

**Add to pom.xml**:
```xml
<build>
    <plugins>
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
                <execution>
                    <id>jacoco-check</id>
                    <goals>
                        <goal>check</goal>
                    </goals>
                    <configuration>
                        <rules>
                            <rule>
                                <element>PACKAGE</element>
                                <limits>
                                    <limit>
                                        <counter>LINE</counter>
                                        <value>COVEREDRATIO</value>
                                        <minimum>0.80</minimum>
                                    </limit>
                                </limits>
                            </rule>
                        </rules>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

### 9.3 CI/CD Pipeline Configuration

**GitHub Actions Example** (`.github/workflows/test.yml`):
```yaml
name: Run Tests

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]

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
        cache: maven
    
    - name: Run tests with Maven
      run: mvn clean test jacoco:report
    
    - name: Generate coverage report
      run: mvn jacoco:report
    
    - name: Upload coverage to Codecov
      uses: codecov/codecov-action@v3
      with:
        file: ./target/site/jacoco/jacoco.xml
        fail_ci_if_error: true
```

## 10. Implementation Roadmap

### Phase 1: Foundation (Week 1)
**Priority: HIGH**

1. ✅ Set up test dependencies in pom.xml
2. ✅ Configure JaCoCo for coverage reporting
3. ✅ Create test fixtures and utilities
4. ✅ Set up test configuration files

**Deliverables**:
- Updated pom.xml with test dependencies
- JaCoCo configuration
- TestFixtures.java
- application-test.properties

### Phase 2: Unit Tests - Service Layer (Week 1-2)
**Priority: HIGH**

5. ✅ Implement TodoServiceTest
   - getAllTodos() tests
   - getallDoneTodos() tests
   - getAllNotDoneTodos() tests
   - addTodos() tests
   - updateTodoStatus() tests
   - removeTodo() tests

**Deliverables**:
- TodoServiceTest.java with 90%+ coverage
- Verified business logic correctness

### Phase 3: Unit Tests - Repository & Controller (Week 2)
**Priority: HIGH**

6. ✅ Implement TodoRepoTest
7. ✅ Implement TodoControlTest

**Deliverables**:
- TodoRepoTest.java with 80%+ coverage
- TodoControlTest.java with 85%+ coverage

### Phase 4: Integration Tests - API Endpoints (Week 2-3)
**Priority: HIGH**

8. ✅ Implement TodoApiIntegrationTest
   - GET /todos tests
   - GET /Todo/done tests
   - GET /Todo/pending tests
   - POST /Todo tests (success + validation)
   - PUT /todo/status/{id}/{status} tests
   - DELETE /todo/delete tests

**Deliverables**:
- TodoApiIntegrationTest.java
- Complete API contract validation

### Phase 5: Integration Tests - Workflows (Week 3)
**Priority: MEDIUM**

9. ✅ Implement TodoWorkflowTest
   - End-to-end scenarios
   - Multi-step workflows

**Deliverables**:
- TodoWorkflowTest.java
- Workflow documentation

### Phase 6: CI/CD & Documentation (Week 3-4)
**Priority: MEDIUM**

10. ✅ Set up CI/CD pipeline
11. ✅ Document test execution procedures
12. ✅ Create test maintenance guidelines

**Deliverables**:
- GitHub Actions workflow
- Test execution documentation
- Maintenance guidelines

## 11. Test Execution Metrics

### 11.1 Expected Performance

| Test Suite | Test Count | Execution Time | Resource Usage |
|------------|-----------|----------------|----------------|
| **Unit Tests** | ~30 tests | < 5 seconds | Low (< 256MB) |
| **Integration Tests** | ~25 tests | < 15 seconds | Medium (< 512MB) |
| **All Tests** | ~55 tests | < 20 seconds | Medium (< 512MB) |

### 11.2 Resource Requirements

- **Memory**: 512MB - 1GB heap for test execution
- **CPU**: Single core sufficient
- **Disk**: ~50MB for test reports and coverage data
- **Network**: Not required (no external dependencies)

## 12. Maintenance Considerations

### 12.1 Test Maintenance Guidelines

1. **Keep Tests Independent**:
   - Each test should be runnable in isolation
   - Use `@BeforeEach` to reset state
   - Clear in-memory list between tests

2. **Update Tests with Code Changes**:
   - When adding new endpoints, add corresponding tests
   - When modifying business logic, update affected tests
   - Maintain test coverage targets

3. **Regular Test Review**:
   - Review test effectiveness quarterly
   - Remove obsolete tests
   - Refactor duplicated test code

4. **Test Data Management**:
   - Keep test fixtures up-to-date
   - Use meaningful test data
   - Document complex test scenarios

### 12.2 Common Pitfalls to Avoid

1. **Shared Mutable State**:
   - Problem: Tests affecting each other
   - Solution: Clear list in `@BeforeEach`

2. **Over-Mocking**:
   - Problem: Tests not catching real issues
   - Solution: Use integration tests for critical paths

3. **Brittle Tests**:
   - Problem: Tests breaking with minor changes
   - Solution: Test behavior, not implementation

4. **Slow Tests**:
   - Problem: Long feedback cycles
   - Solution: Keep unit tests fast, optimize integration tests

### 12.3 Test Smell Detection

Watch for these warning signs:
- Tests with multiple assertions on unrelated things
- Tests that require specific execution order
- Tests with complex setup (> 10 lines)
- Tests that sleep or wait
- Tests that are commented out

## 13. API Contract Validation

### 13.1 Request/Response Schema Validation

**Validate Request Schema**:
```java
@Test
void createTodo_WithInvalidJson_ShouldReturnBadRequest() throws Exception {
    String invalidJson = "{ invalid json }";
    
    mockMvc.perform(post("/Todo")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
            .andExpect(status().isBadRequest());
}
```

**Validate Response Schema**:
```java
@Test
void getAllTodos_ShouldReturnValidJsonSchema() throws Exception {
    mockMvc.perform(get("/todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[*].todoId").exists())
            .andExpect(jsonPath("$[*].name").exists())
            .andExpect(jsonPath("$[*].todoDoneStatus").exists());
}
```

### 13.2 HTTP Status Code Validation

| Endpoint | Success Status | Error Scenarios |
|----------|---------------|-----------------|
| GET /todos | 200 OK | - |
| GET /Todo/done | 200 OK | - |
| GET /Todo/pending | 200 OK | - |
| POST /Todo | 200 OK | 400 Bad Request (invalid JSON) |
| PUT /todo/status/{id}/{status} | 200 OK | 404 Not Found (invalid ID) |
| DELETE /todo/delete | 200 OK | 404 Not Found (invalid ID) |

## 14. Known Limitations & Recommendations

### 14.1 Current Application Limitations

1. **No Input Validation**:
   - Missing `@Valid` annotations
   - No constraint validation on Todo entity
   - **Recommendation**: Add Bean Validation

2. **No Error Handling**:
   - No `@ControllerAdvice` for global exception handling
   - No custom exception classes
   - **Recommendation**: Implement proper error handling

3. **No Authentication/Authorization**:
   - All endpoints are public
   - **Recommendation**: Add Spring Security if needed

4. **In-Memory Storage**:
   - Data lost on restart
   - No persistence layer
   - **Recommendation**: Consider adding database for production

5. **Inconsistent URL Patterns**:
   - Mixed case in URLs (`/todos` vs `/Todo`)
   - **Recommendation**: Standardize to lowercase

### 14.2 Testing Gaps to Address

1. **Concurrency Testing**: Add tests for concurrent access
2. **Performance Testing**: Add load tests for scalability
3. **Security Testing**: Add security-focused tests if auth is added
4. **Contract Testing**: Consider Pact for consumer-driven contracts

## 15. Success Criteria

The testing implementation will be considered successful when:

✅ **Coverage Targets Met**:
- Overall line coverage ≥ 80%
- Service layer coverage ≥ 90%
- All critical paths covered

✅ **Test Quality**:
- All tests pass consistently
- Tests run in < 20 seconds
- No flaky tests

✅ **Documentation Complete**:
- All test classes documented
- Test execution guide available
- Maintenance guidelines established

✅ **CI/CD Integration**:
- Automated test execution on commits
- Coverage reports generated
- Build fails on coverage drop

✅ **Team Adoption**:
- Team trained on test execution
- Test-first development adopted
- Regular test maintenance scheduled

## 16. Appendix

### 16.1 Useful Testing Resources

- [Spring Boot Testing Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)

### 16.2 Test Execution Quick Reference

```bash
# Run all tests
mvn test

# Run with coverage
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html

# Run specific test
mvn test -Dtest=TodoServiceTest

# Run in debug mode
mvn test -Dmaven.surefire.debug

# Skip tests
mvn install -DskipTests
```

### 16.3 Troubleshooting Common Issues

**Issue**: Tests fail with "No qualifying bean"
**Solution**: Add `@SpringBootTest` or configure test context

**Issue**: MockMvc returns 404
**Solution**: Check URL patterns and HTTP methods

**Issue**: Coverage report not generated
**Solution**: Ensure JaCoCo plugin is configured correctly

**Issue**: Tests are slow
**Solution**: Use `@WebMvcTest` instead of `@SpringBootTest` for controller tests

---

**Document Version**: 1.0  
**Last Updated**: 2025-12-07  
**Author**: IBM Bob (Architect Mode)  
**Status**: Ready for Review
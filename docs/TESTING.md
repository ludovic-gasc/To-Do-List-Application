# Testing Documentation

## Overview

This document provides comprehensive information about the test suite for the To-Do List Application. The test suite includes unit tests, integration tests, and end-to-end tests with integrated code coverage reporting.

## Table of Contents

- [Test Structure](#test-structure)
- [Running Tests](#running-tests)
- [Code Coverage](#code-coverage)
- [Test Categories](#test-categories)
- [Writing Tests](#writing-tests)
- [CI/CD Integration](#cicd-integration)
- [Pre-commit Hooks](#pre-commit-hooks)
- [Troubleshooting](#troubleshooting)

## Test Structure

```
src/test/java/
├── com/geekster/project/ToDo/Application/
│   ├── Entity/
│   │   └── TodoTest.java                    # Entity unit tests
│   ├── Repository/
│   │   └── TodoRepoTest.java                # Repository unit tests
│   ├── Service/
│   │   └── TodoServiceTest.java             # Service unit tests (with mocking)
│   ├── Controller/
│   │   └── TodoControlTest.java             # Controller unit tests (REST API)
│   ├── Integration/
│   │   └── TodoIntegrationTest.java         # Integration tests
│   └── E2E/
│       └── TodoE2ETest.java                 # End-to-end tests
```

## Running Tests

### Run All Tests

```bash
# Run all tests with coverage
mvn clean verify

# Run only unit tests
mvn clean test

# Run only integration tests
mvn clean verify -DskipUTs=true
```

### Run Specific Test Classes

```bash
# Run a specific test class
mvn test -Dtest=TodoTest

# Run multiple test classes
mvn test -Dtest=TodoTest,TodoServiceTest

# Run tests matching a pattern
mvn test -Dtest=*IntegrationTest
```

### Run Specific Test Methods

```bash
# Run a specific test method
mvn test -Dtest=TodoTest#shouldCreateTodoWithAllArgsConstructor

# Run multiple test methods
mvn test -Dtest=TodoTest#shouldCreateTodoWithAllArgsConstructor+shouldGetAndSetTodoId
```

### Run Tests in Development Mode

```bash
# Run tests in Quarkus dev mode with continuous testing
mvn quarkus:dev

# Then press 'r' to run tests
```

## Code Coverage

### Coverage Thresholds

- **Overall Coverage**: Minimum 80%
  - Line Coverage: 80%
  - Branch Coverage: 80%
- **Critical Paths** (Service & Controller): Minimum 90%
  - Line Coverage: 90%
  - Branch Coverage: 90%

### Generate Coverage Reports

```bash
# Generate coverage report after running tests
mvn jacoco:report

# Generate merged coverage report (unit + integration)
mvn verify jacoco:report-integration

# View HTML report
open target/site/jacoco-merged/index.html
```

### Coverage Report Locations

- **Unit Test Coverage**: `target/site/jacoco/index.html`
- **Integration Test Coverage**: `target/site/jacoco-it/index.html`
- **Merged Coverage**: `target/site/jacoco-merged/index.html`
- **XML Report** (for CI/CD): `target/site/jacoco-merged/jacoco.xml`
- **CSV Report**: `target/site/jacoco-merged/jacoco.csv`

### Check Coverage Thresholds

```bash
# Check if coverage meets minimum thresholds
mvn jacoco:check

# This will fail the build if coverage is below thresholds
```

## Test Categories

### 1. Unit Tests

**Purpose**: Test individual components in isolation

**Characteristics**:
- Fast execution
- No external dependencies
- Use mocking for dependencies
- Focus on single class/method

**Examples**:
- `TodoTest.java`: Tests Todo entity (constructors, getters, setters, equals, hashCode)
- `TodoRepoTest.java`: Tests repository operations
- `TodoServiceTest.java`: Tests business logic with mocked repository
- `TodoControlTest.java`: Tests REST endpoints with mocked service

### 2. Integration Tests

**Purpose**: Test interaction between components

**Characteristics**:
- Test complete workflows
- Real component interactions
- No mocking of internal components
- Test data consistency

**Examples**:
- `TodoIntegrationTest.java`: Tests complete CRUD workflows, data consistency, error handling

### 3. End-to-End Tests

**Purpose**: Test complete user scenarios

**Characteristics**:
- Simulate real user workflows
- Test from API to data layer
- Validate business scenarios
- Performance testing

**Examples**:
- `TodoE2ETest.java`: Tests daily task management, project planning, bulk operations

## Writing Tests

### Test Naming Conventions

```java
// Use descriptive names that explain what is being tested
@Test
@DisplayName("Should return empty list when no todos exist")
void shouldReturnEmptyListWhenNoTodosExist() {
    // Test implementation
}
```

### Test Structure (AAA Pattern)

```java
@Test
void testMethod() {
    // Arrange - Set up test data and conditions
    Todo todo = new Todo(1, "Test Task", false);
    
    // Act - Execute the method being tested
    String result = todoService.addTodos(todo);
    
    // Assert - Verify the results
    assertThat(result).isEqualTo("New Todo Added");
}
```

### Using Assertions

```java
// AssertJ (preferred for fluent assertions)
assertThat(result).isNotNull();
assertThat(result).hasSize(2);
assertThat(result).contains(todo1, todo2);

// JUnit 5 assertions
assertEquals(expected, actual);
assertTrue(condition);
assertThrows(Exception.class, () -> method());
```

### Mocking with Mockito

```java
@InjectMock
TodoRepo todoRepo;

@BeforeEach
void setUp() {
    when(todoRepo.getMyTodos()).thenReturn(mockList);
}

@Test
void testWithMock() {
    // Test implementation
    verify(todoRepo, times(1)).getMyTodos();
}
```

### REST API Testing

```java
given()
    .contentType(ContentType.JSON)
    .body("{\"todoId\": 1, \"name\": \"Task\", \"isTodoDoneStatus\": false}")
    .when()
        .post("/Todo")
    .then()
        .statusCode(201)
        .body(containsString("New Todo Added"));
```

### Parameterized Tests

```java
@ParameterizedTest
@ValueSource(ints = {0, 1, 100, Integer.MAX_VALUE})
@DisplayName("Should handle various todoId values")
void shouldHandleVariousTodoIdValues(Integer id) {
    // Test implementation
}

@ParameterizedTest
@CsvSource({
    "1, true, Status updated for id: 1",
    "2, false, Status updated for id: 2"
})
void testWithMultipleParameters(Integer id, boolean status, String expected) {
    // Test implementation
}
```

## CI/CD Integration

### GitHub Actions Workflow

The project includes a comprehensive CI/CD pipeline that:

1. **Runs all tests** on every push and pull request
2. **Generates coverage reports** using JaCoCo
3. **Uploads coverage** to Codecov
4. **Creates coverage badges** automatically
5. **Comments on PRs** with coverage information
6. **Fails builds** if coverage drops below thresholds
7. **Runs security scans** with Trivy
8. **Performs code quality analysis** with SonarCloud

### Viewing CI/CD Results

- **GitHub Actions**: Check the "Actions" tab in your repository
- **Coverage Reports**: Download artifacts from workflow runs
- **PR Comments**: Coverage reports are automatically commented on PRs

## Pre-commit Hooks

### Setup

```bash
# Run the setup script
chmod +x setup-hooks.sh
./setup-hooks.sh
```

### What the Hook Does

1. Detects changed Java files
2. Runs tests automatically
3. Generates coverage report
4. Checks coverage thresholds
5. Blocks commit if coverage is below minimum
6. Provides detailed feedback

### Bypassing the Hook

```bash
# Not recommended, but possible in emergencies
git commit --no-verify -m "Emergency fix"
```

## Test Best Practices

### DO

✅ Write tests for all new code
✅ Test edge cases and boundary conditions
✅ Test error handling and exceptions
✅ Use descriptive test names
✅ Keep tests independent and isolated
✅ Mock external dependencies
✅ Test both happy path and error scenarios
✅ Maintain high code coverage
✅ Run tests before committing

### DON'T

❌ Write tests that depend on execution order
❌ Use hard-coded values that may change
❌ Test implementation details
❌ Write tests that are slow or flaky
❌ Skip writing tests for "simple" code
❌ Commit code without running tests
❌ Ignore failing tests
❌ Write tests just to increase coverage

## Coverage Badge

The project automatically generates a coverage badge that can be added to the README:

```markdown
![Coverage](.github/badges/jacoco.svg)
![Branches](.github/badges/branches.svg)
```

## Troubleshooting

### Tests Fail Locally But Pass in CI

1. Check Java version (should be 21)
2. Clear Maven cache: `mvn clean`
3. Update dependencies: `mvn clean install -U`
4. Check for environment-specific issues

### Coverage Report Not Generated

1. Ensure JaCoCo plugin is configured in `pom.xml`
2. Run tests first: `mvn test`
3. Then generate report: `mvn jacoco:report`
4. Check `target/site/jacoco/` directory

### Pre-commit Hook Not Working

1. Ensure hook is executable: `chmod +x .githooks/pre-commit`
2. Run setup script: `./setup-hooks.sh`
3. Check Git hooks path: `git config core.hooksPath`

### Tests Are Slow

1. Run only unit tests: `mvn test -DskipITs`
2. Run specific test class: `mvn test -Dtest=ClassName`
3. Use parallel execution: `mvn test -T 4` (4 threads)
4. Check for unnecessary @BeforeEach operations

### Mocking Issues

1. Ensure `@InjectMock` is used correctly
2. Reset mocks in `@BeforeEach`: `reset(mockObject)`
3. Verify mock interactions: `verify(mock, times(1)).method()`
4. Check mock return values: `when(mock.method()).thenReturn(value)`

## Additional Resources

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [REST Assured Documentation](https://rest-assured.io/)
- [JaCoCo Documentation](https://www.jacoco.org/jacoco/trunk/doc/)
- [Quarkus Testing Guide](https://quarkus.io/guides/getting-started-testing)

## Support

For questions or issues related to testing:

1. Check this documentation
2. Review existing test examples
3. Check CI/CD logs for detailed error messages
4. Open an issue in the repository

---

**Last Updated**: 2026-01-12

**Made with Bob**
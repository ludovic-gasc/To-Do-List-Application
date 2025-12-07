# Test Execution Guide

## Overview

This guide provides comprehensive instructions for executing tests, interpreting results, and maintaining the test suite for the To-Do List Application.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Running Tests](#running-tests)
3. [Test Categories](#test-categories)
4. [Code Coverage](#code-coverage)
5. [Interpreting Test Results](#interpreting-test-results)
6. [Troubleshooting](#troubleshooting)
7. [Continuous Integration](#continuous-integration)
8. [Maintenance Guidelines](#maintenance-guidelines)

## Prerequisites

### Required Software

- **Java Development Kit (JDK)**: Version 21 or higher
- **Maven**: Version 3.6+ (or use included Maven Wrapper)
- **IDE** (Optional): IntelliJ IDEA, Eclipse, or VS Code with Java extensions

### Verify Installation

```bash
# Check Java version
java -version

# Check Maven version (if not using wrapper)
mvn -version

# Using Maven Wrapper (recommended)
./mvnw -version        # Linux/Mac
mvnw.cmd -version      # Windows
```

## Running Tests

### Run All Tests

Execute the complete test suite including unit and integration tests:

```bash
# Using Maven Wrapper (recommended)
./mvnw test            # Linux/Mac
mvnw.cmd test          # Windows

# Using installed Maven
mvn test
```

**Expected Output:**
```
[INFO] Tests run: 85, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time: 15-20 seconds
```

### Run Tests with Coverage

Generate code coverage reports using JaCoCo:

```bash
# Clean, test, and generate coverage report
./mvnw clean test jacoco:report

# View coverage report
# Open: target/site/jacoco/index.html in your browser
```

### Run Specific Test Classes

Execute individual test classes:

```bash
# Run specific test class
./mvnw test -Dtest=TodoServiceTest

# Run multiple test classes
./mvnw test -Dtest=TodoServiceTest,TodoRepoTest

# Run all tests in a package
./mvnw test -Dtest=com.geekster.project.ToDo.Application.unit.service.*
```

### Run Specific Test Methods

Execute individual test methods:

```bash
# Run specific test method
./mvnw test -Dtest=TodoServiceTest#getAllTodos_WhenTodosExist_ShouldReturnAllTodos

# Run multiple test methods
./mvnw test -Dtest=TodoServiceTest#getAllTodos*
```

### Run Tests by Category

Execute tests based on their category:

```bash
# Run only unit tests
./mvnw test -Dtest=**/unit/**/*Test

# Run only integration tests
./mvnw test -Dtest=**/integration/**/*Test

# Run only service layer tests
./mvnw test -Dtest=**/service/*Test

# Run only controller tests
./mvnw test -Dtest=**/controller/*Test
```

### Skip Tests

Skip test execution during build:

```bash
# Skip tests completely
./mvnw install -DskipTests

# Compile tests but don't run them
./mvnw install -Dmaven.test.skip=true
```

## Test Categories

### Unit Tests (Target: 90% coverage)

**Location**: `src/test/java/com/geekster/project/ToDo/Application/unit/`

#### Service Layer Tests
- **File**: `TodoServiceTest.java`
- **Tests**: 30+ test methods
- **Coverage**: Business logic, filtering, CRUD operations
- **Execution Time**: ~3 seconds

```bash
./mvnw test -Dtest=TodoServiceTest
```

#### Repository Layer Tests
- **File**: `TodoRepoTest.java`
- **Tests**: 25+ test methods
- **Coverage**: Data access operations, list management
- **Execution Time**: ~2 seconds

```bash
./mvnw test -Dtest=TodoRepoTest
```

#### Controller Layer Tests
- **File**: `TodoControlTest.java`
- **Tests**: 30+ test methods
- **Coverage**: REST endpoints, request/response handling
- **Execution Time**: ~4 seconds

```bash
./mvnw test -Dtest=TodoControlTest
```

### Integration Tests (Target: 85% coverage)

**Location**: `src/test/java/com/geekster/project/ToDo/Application/integration/`

#### API Integration Tests
- **File**: `TodoApiIntegrationTest.java`
- **Tests**: 40+ test methods
- **Coverage**: All API endpoints, error handling, validation
- **Execution Time**: ~8 seconds

```bash
./mvnw test -Dtest=TodoApiIntegrationTest
```

#### Workflow Tests
- **File**: `TodoWorkflowTest.java`
- **Tests**: 7 end-to-end scenarios
- **Coverage**: Complete user workflows, multi-step operations
- **Execution Time**: ~5 seconds

```bash
./mvnw test -Dtest=TodoWorkflowTest
```

## Code Coverage

### Generate Coverage Report

```bash
# Generate HTML coverage report
./mvnw clean test jacoco:report

# Report location: target/site/jacoco/index.html
```

### View Coverage Report

**Windows:**
```bash
start target/site/jacoco/index.html
```

**Mac:**
```bash
open target/site/jacoco/index.html
```

**Linux:**
```bash
xdg-open target/site/jacoco/index.html
```

### Coverage Targets

| Component | Line Coverage | Branch Coverage | Status |
|-----------|--------------|-----------------|--------|
| **TodoService** | ≥ 90% | ≥ 85% | ✅ Required |
| **TodoControl** | ≥ 85% | ≥ 80% | ✅ Required |
| **TodoRepo** | ≥ 80% | ≥ 75% | ✅ Required |
| **Overall** | ≥ 80% | ≥ 75% | ✅ Required |

### Enforce Coverage Thresholds

The build will fail if coverage targets are not met:

```bash
# Run tests and enforce coverage
./mvnw clean test jacoco:check

# If coverage is below threshold:
[ERROR] Rule violated for package com.geekster.project.ToDo.Application:
        lines covered ratio is 0.75, but expected minimum is 0.80
```

## Interpreting Test Results

### Successful Test Run

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.geekster.project.ToDo.Application.unit.service.TodoServiceTest
[INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.5 s
[INFO] Running com.geekster.project.ToDo.Application.integration.TodoApiIntegrationTest
[INFO] Tests run: 40, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.2 s
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 85, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

### Failed Test Run

```
[ERROR] Failures: 
[ERROR]   TodoServiceTest.getAllTodos_WhenTodosExist_ShouldReturnAllTodos:45
    Expected size: 3 but was: 2
[ERROR] 
[ERROR] Tests run: 85, Failures: 1, Errors: 0, Skipped: 0
[ERROR] 
[ERROR] BUILD FAILURE
```

### Test Report Files

After running tests, detailed reports are available:

- **Surefire Reports**: `target/surefire-reports/`
  - XML format: `TEST-*.xml`
  - Text format: `*.txt`
  
- **JaCoCo Coverage**: `target/site/jacoco/`
  - HTML report: `index.html`
  - XML report: `jacoco.xml`
  - CSV report: `jacoco.csv`

## Troubleshooting

### Common Issues and Solutions

#### Issue 1: Tests Fail with "No qualifying bean"

**Symptom:**
```
org.springframework.beans.factory.NoSuchBeanDefinitionException: 
No qualifying bean of type 'java.util.List<Todo>' available
```

**Solution:**
- Ensure `@SpringBootTest` annotation is present
- Verify `BeanManufacturer` configuration class is in the component scan path
- Check that the test is using the correct Spring profile

#### Issue 2: Port Already in Use

**Symptom:**
```
Web server failed to start. Port 8080 was already in use.
```

**Solution:**
```bash
# Stop the running application first
# Then run tests with random port
./mvnw test -Dserver.port=0
```

Or use the test profile which sets `server.port=0`:
```bash
./mvnw test -Dspring.profiles.active=test
```

#### Issue 3: Tests Pass Individually but Fail Together

**Symptom:**
Tests pass when run individually but fail when run as a suite.

**Solution:**
- Check for shared state between tests
- Ensure `@BeforeEach` properly clears the todo list
- Verify test isolation

```java
@BeforeEach
void setUp() {
    todoRepo.getMyTodos().clear(); // Critical for test isolation
}
```

#### Issue 4: Slow Test Execution

**Symptom:**
Tests take longer than expected (> 30 seconds).

**Solution:**
```bash
# Run tests in parallel
./mvnw test -T 1C  # Use 1 thread per CPU core

# Skip integration tests for faster feedback
./mvnw test -Dtest=**/unit/**/*Test
```

#### Issue 5: Coverage Report Not Generated

**Symptom:**
`target/site/jacoco/` directory is empty or missing.

**Solution:**
```bash
# Ensure JaCoCo plugin is configured in pom.xml
# Run with explicit jacoco:report goal
./mvnw clean test jacoco:report

# Check for errors in the output
```

#### Issue 6: Maven Wrapper Not Executable

**Symptom (Linux/Mac):**
```
bash: ./mvnw: Permission denied
```

**Solution:**
```bash
chmod +x mvnw
./mvnw test
```

## Continuous Integration

### GitHub Actions

The project includes a GitHub Actions workflow that automatically runs tests on every push and pull request.

**Workflow File**: `.github/workflows/test.yml`

**Triggers:**
- Push to `main` or `develop` branches
- Pull requests to `main` or `develop` branches

**Actions Performed:**
1. Checkout code
2. Set up JDK 21
3. Run all tests
4. Generate coverage report
5. Upload coverage to Codecov
6. Archive test results and coverage reports

### View CI Results

1. Navigate to the **Actions** tab in your GitHub repository
2. Click on the latest workflow run
3. View test results and coverage reports in the artifacts

### Local CI Simulation

Simulate the CI environment locally:

```bash
# Clean build with all checks
./mvnw clean verify

# This runs:
# - Compilation
# - Unit tests
# - Integration tests
# - Code coverage
# - Coverage threshold checks
```

## Maintenance Guidelines

### Adding New Tests

#### 1. Create Test Class

Follow the naming convention: `{ClassName}Test.java`

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("New Feature Tests")
class NewFeatureTest {
    
    @Mock
    private Dependency dependency;
    
    @InjectMocks
    private ClassUnderTest classUnderTest;
    
    @Test
    @DisplayName("Should do something when condition is met")
    void methodName_StateUnderTest_ExpectedBehavior() {
        // Given
        // When
        // Then
    }
}
```

#### 2. Use Test Fixtures

Leverage existing test fixtures for consistency:

```java
Todo todo = TestFixtures.createSinglePendingTodo();
List<Todo> todos = TestFixtures.createMixedTodos();
String json = TestFixtures.createTodoJson(1, "Test", false);
```

#### 3. Follow Test Structure

Use the **Given-When-Then** pattern:

```java
@Test
void testMethod() {
    // Given - Set up test data and mocks
    Todo todo = TestFixtures.createSinglePendingTodo();
    when(repository.findById(1)).thenReturn(Optional.of(todo));
    
    // When - Execute the method under test
    Todo result = service.getTodoById(1);
    
    // Then - Verify the results
    assertThat(result).isNotNull();
    assertThat(result.getTodoId()).isEqualTo(1);
    verify(repository, times(1)).findById(1);
}
```

### Updating Existing Tests

#### When to Update Tests

- **Code changes**: Update tests when modifying business logic
- **New features**: Add tests for new functionality
- **Bug fixes**: Add regression tests
- **Refactoring**: Update tests to match new structure

#### Best Practices

1. **Keep tests independent**: Each test should run in isolation
2. **Use descriptive names**: Test names should explain what they test
3. **Test one thing**: Each test should verify a single behavior
4. **Avoid test duplication**: Use helper methods for common setup
5. **Keep tests fast**: Unit tests should run in milliseconds

### Test Maintenance Checklist

- [ ] All tests pass locally before committing
- [ ] New code has corresponding tests
- [ ] Coverage targets are met (80%+ overall)
- [ ] Test names follow naming conventions
- [ ] Tests use appropriate assertions (AssertJ preferred)
- [ ] Integration tests clean up state in `@BeforeEach`
- [ ] No commented-out tests
- [ ] No `@Disabled` tests without explanation
- [ ] Tests are organized in logical nested classes
- [ ] Test fixtures are used for common test data

### Reviewing Test Coverage

#### Weekly Review

```bash
# Generate coverage report
./mvnw clean test jacoco:report

# Review coverage by package
# Open: target/site/jacoco/index.html

# Focus on:
# 1. Uncovered lines in critical paths
# 2. Low branch coverage areas
# 3. Untested edge cases
```

#### Coverage Improvement Strategy

1. **Identify gaps**: Find uncovered code in coverage report
2. **Prioritize**: Focus on critical business logic first
3. **Add tests**: Write tests for uncovered scenarios
4. **Verify**: Re-run coverage to confirm improvement
5. **Document**: Update test documentation

### Performance Monitoring

Track test execution time to ensure tests remain fast:

```bash
# Run tests with timing information
./mvnw test | grep "Time elapsed"

# Expected times:
# - Unit tests: < 5 seconds total
# - Integration tests: < 15 seconds total
# - All tests: < 20 seconds total
```

If tests become slow:
1. Profile slow tests
2. Optimize test setup/teardown
3. Consider parallel execution
4. Review integration test scope

## Quick Reference

### Common Commands

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw clean test jacoco:report

# Run specific test
./mvnw test -Dtest=TodoServiceTest

# Run unit tests only
./mvnw test -Dtest=**/unit/**/*Test

# Run integration tests only
./mvnw test -Dtest=**/integration/**/*Test

# Skip tests
./mvnw install -DskipTests

# Clean and verify
./mvnw clean verify

# View coverage report
open target/site/jacoco/index.html
```

### Test Statistics

| Metric | Value |
|--------|-------|
| **Total Tests** | ~85 tests |
| **Unit Tests** | ~55 tests |
| **Integration Tests** | ~30 tests |
| **Execution Time** | < 20 seconds |
| **Coverage Target** | 80% lines, 75% branches |
| **Test Files** | 6 test classes |

## Support and Resources

### Documentation

- [Testing Strategy](TESTING_STRATEGY.md) - Comprehensive testing approach
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)

### Getting Help

If you encounter issues:

1. Check this guide's [Troubleshooting](#troubleshooting) section
2. Review test output and error messages
3. Consult the [Testing Strategy](TESTING_STRATEGY.md) document
4. Check Spring Boot and JUnit documentation
5. Review existing test examples in the codebase

---

**Last Updated**: 2025-12-07  
**Version**: 1.0  
**Maintained By**: Development Team
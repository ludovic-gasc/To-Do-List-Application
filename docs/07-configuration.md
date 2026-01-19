# Configuration Guide

## Overview

This guide covers all configuration options available for the To-Do List Application, including application properties, environment variables, Spring profiles, and bean configuration.

## Configuration Files

### Application Properties

**Location**: `src/main/resources/application.properties`

**Current State**: Empty file (using Spring Boot defaults)

### Default Configuration

When no custom configuration is provided, Spring Boot uses these defaults:

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/
server.compression.enabled=false

# Logging Configuration
logging.level.root=INFO
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n

# Spring Configuration
spring.application.name=TO-DOApp
spring.main.banner-mode=console
```

## Server Configuration

### Port Configuration

**Change Application Port**:

```properties
# application.properties
server.port=8081
```

**Via Command Line**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

**Via Environment Variable**:
```bash
export SERVER_PORT=8081
./mvnw spring-boot:run
```

### Context Path

**Set Base URL Path**:

```properties
# application.properties
server.servlet.context-path=/api
```

**Result**: All endpoints now accessible at `http://localhost:8080/api/todos`

### Connection Configuration

```properties
# Maximum number of connections
server.tomcat.max-connections=10000

# Maximum number of threads
server.tomcat.threads.max=200

# Minimum number of threads
server.tomcat.threads.min-spare=10

# Connection timeout
server.connection-timeout=20000
```

## Logging Configuration

### Log Levels

```properties
# Root logger level
logging.level.root=INFO

# Application package logging
logging.level.com.geekster.project.ToDo=DEBUG

# Spring framework logging
logging.level.org.springframework.web=DEBUG
logging.level.org.springframework.boot=INFO

# Hibernate logging (for future database integration)
logging.level.org.hibernate=INFO
```

**Available Levels**: `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`, `FATAL`, `OFF`

### Log Output

**Console Output Pattern**:
```properties
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n
```

**File Output**:
```properties
# Enable file logging
logging.file.name=logs/todo-app.log

# Log file size limit
logging.file.max-size=10MB

# Number of archived log files to keep
logging.file.max-history=30

# Total size of log archives
logging.file.total-size-cap=100MB
```

### Log Example Output

```
2026-01-14 14:30:00.123 [main] INFO  c.g.p.T.A.ToDoAppApplication - Starting ToDoAppApplication
2026-01-14 14:30:01.456 [main] INFO  o.s.b.w.e.tomcat.TomcatWebServer - Tomcat started on port(s): 8080 (http)
2026-01-14 14:30:01.789 [main] INFO  c.g.p.T.A.ToDoAppApplication - Started ToDoAppApplication in 2.345 seconds
```

## Jackson Configuration

### JSON Serialization

```properties
# Pretty print JSON output
spring.jackson.serialization.indent-output=true

# Include only non-null fields
spring.jackson.default-property-inclusion=non_null

# Date format
spring.jackson.date-format=yyyy-MM-dd HH:mm:ss

# Time zone
spring.jackson.time-zone=UTC

# Fail on unknown properties
spring.jackson.deserialization.fail-on-unknown-properties=false
```

**Example Output with Pretty Print**:
```json
[
  {
    "todoId": 1,
    "name": "Complete documentation",
    "todoDoneStatus": false
  }
]
```

## Spring Profiles

### Profile Configuration

Spring profiles allow environment-specific configurations.

#### Development Profile

**File**: `application-dev.properties`

```properties
# Development Configuration
server.port=8080
logging.level.root=DEBUG
logging.level.com.geekster.project.ToDo=TRACE
spring.jackson.serialization.indent-output=true
```

#### Production Profile

**File**: `application-prod.properties`

```properties
# Production Configuration
server.port=80
logging.level.root=WARN
logging.level.com.geekster.project.ToDo=INFO
spring.jackson.serialization.indent-output=false
server.compression.enabled=true
```

#### Test Profile

**File**: `application-test.properties`

```properties
# Test Configuration
server.port=0
logging.level.root=INFO
```

### Activating Profiles

**Via application.properties**:
```properties
spring.profiles.active=dev
```

**Via Command Line**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Via Environment Variable**:
```bash
export SPRING_PROFILES_ACTIVE=prod
./mvnw spring-boot:run
```

**Via JAR Execution**:
```bash
java -jar -Dspring.profiles.active=prod target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

### Multiple Profiles

```bash
# Activate multiple profiles
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev,debug
```

## Bean Configuration

### Current Bean Configuration

**Location**: [`BeanManufacturer.java`](../src/main/java/com/geekster/project/ToDo/Application/BeanMaker/BeanManufacturer.java)

```java
@Configuration
public class BeanManufacturer {
    
    @Bean
    public List<Todo> getTodos() {
        return new ArrayList<>();
    }
}
```

### Bean Scopes

**Available Scopes**:

| Scope | Description | Lifecycle |
|-------|-------------|-----------|
| `singleton` | Single instance (default) | Application lifetime |
| `prototype` | New instance per request | Per injection |
| `request` | Per HTTP request | HTTP request |
| `session` | Per HTTP session | HTTP session |
| `application` | Per ServletContext | ServletContext |

**Example with Scope**:
```java
@Bean
@Scope("prototype")
public List<Todo> getTodos() {
    return new ArrayList<>();
}
```

### Conditional Beans

**Create beans based on conditions**:

```java
@Configuration
public class BeanManufacturer {
    
    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "memory")
    public List<Todo> getInMemoryTodos() {
        return new ArrayList<>();
    }
    
    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "concurrent")
    public List<Todo> getConcurrentTodos() {
        return new CopyOnWriteArrayList<>();
    }
}
```

## Environment Variables

### System Environment Variables

**Set via OS**:

**Windows**:
```cmd
set SERVER_PORT=8081
set SPRING_PROFILES_ACTIVE=prod
```

**macOS/Linux**:
```bash
export SERVER_PORT=8081
export SPRING_PROFILES_ACTIVE=prod
```

### Application Properties from Environment

Spring Boot automatically maps environment variables:

| Environment Variable | Property |
|---------------------|----------|
| `SERVER_PORT` | `server.port` |
| `SPRING_PROFILES_ACTIVE` | `spring.profiles.active` |
| `LOGGING_LEVEL_ROOT` | `logging.level.root` |

**Naming Convention**: 
- Uppercase
- Underscores instead of dots
- Hyphens become underscores

## YAML Configuration (Alternative)

### Convert to YAML

**File**: `application.yml`

```yaml
server:
  port: 8080
  servlet:
    context-path: /
  compression:
    enabled: true

spring:
  application:
    name: TO-DOApp
  jackson:
    serialization:
      indent-output: true
    default-property-inclusion: non_null

logging:
  level:
    root: INFO
    com.geekster.project.ToDo: DEBUG
  file:
    name: logs/todo-app.log
    max-size: 10MB
```

### Profile-Specific YAML

```yaml
spring:
  profiles:
    active: dev

---
spring:
  config:
    activate:
      on-profile: dev
server:
  port: 8080
logging:
  level:
    root: DEBUG

---
spring:
  config:
    activate:
      on-profile: prod
server:
  port: 80
logging:
  level:
    root: WARN
```

## Custom Configuration Properties

### Create Configuration Class

```java
@Configuration
@ConfigurationProperties(prefix = "todo.app")
public class TodoAppConfig {
    
    private int maxTodos = 1000;
    private boolean enableValidation = false;
    private String defaultStatus = "pending";
    
    // Getters and setters
}
```

### Use in application.properties

```properties
todo.app.max-todos=500
todo.app.enable-validation=true
todo.app.default-status=pending
```

### Inject Configuration

```java
@Service
public class TodoService {
    
    @Autowired
    private TodoAppConfig config;
    
    public void validateTodoCount() {
        if (getAllTodos().size() >= config.getMaxTodos()) {
            throw new IllegalStateException("Maximum todos reached");
        }
    }
}
```

## CORS Configuration

### Enable CORS

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

### CORS via Properties

```properties
# Allow all origins (not recommended for production)
spring.web.cors.allowed-origins=*
spring.web.cors.allowed-methods=GET,POST,PUT,DELETE
spring.web.cors.allowed-headers=*
```

## Actuator Configuration (Future)

### Enable Actuator

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

### Actuator Properties

```properties
# Enable all endpoints
management.endpoints.web.exposure.include=*

# Customize base path
management.endpoints.web.base-path=/actuator

# Health endpoint details
management.endpoint.health.show-details=always

# Info endpoint
info.app.name=To-Do List Application
info.app.version=0.0.1-SNAPSHOT
info.app.description=Simple task management API
```

## Database Configuration (Future)

### H2 Database

```properties
# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Datasource
spring.datasource.url=jdbc:h2:mem:tododb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

### PostgreSQL

```properties
# Datasource
spring.datasource.url=jdbc:postgresql://localhost:5432/tododb
spring.datasource.username=postgres
spring.datasource.password=password
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
```

## Configuration Priority

Spring Boot loads configuration in this order (highest to lowest priority):

1. Command line arguments
2. Java System properties (`System.getProperties()`)
3. OS environment variables
4. Profile-specific properties (`application-{profile}.properties`)
5. Application properties (`application.properties`)
6. Default properties

**Example**:
```bash
# Command line overrides application.properties
java -jar app.jar --server.port=9090
```

## Configuration Best Practices

### 1. Use Profiles for Environments

```
application.properties          # Common configuration
application-dev.properties      # Development overrides
application-test.properties     # Test overrides
application-prod.properties     # Production overrides
```

### 2. Externalize Sensitive Data

**Don't commit**:
```properties
# BAD - Don't commit passwords
database.password=secret123
```

**Use environment variables**:
```properties
# GOOD - Reference environment variable
database.password=${DB_PASSWORD}
```

### 3. Document Custom Properties

```properties
# Maximum number of todos allowed per user
# Default: 1000
# Range: 1-10000
todo.app.max-todos=1000
```

### 4. Use Type-Safe Configuration

```java
@ConfigurationProperties(prefix = "todo.app")
@Validated
public class TodoAppConfig {
    
    @Min(1)
    @Max(10000)
    private int maxTodos = 1000;
    
    @NotBlank
    private String defaultStatus = "pending";
}
```

## Configuration Examples

### Development Configuration

```properties
# application-dev.properties
server.port=8080
logging.level.root=DEBUG
logging.level.com.geekster.project.ToDo=TRACE
spring.jackson.serialization.indent-output=true
management.endpoints.web.exposure.include=*
```

### Production Configuration

```properties
# application-prod.properties
server.port=80
logging.level.root=WARN
logging.level.com.geekster.project.ToDo=INFO
spring.jackson.serialization.indent-output=false
server.compression.enabled=true
management.endpoints.web.exposure.include=health,info
```

### Docker Configuration

```properties
# application-docker.properties
server.port=8080
logging.level.root=INFO
spring.jackson.serialization.indent-output=false
```

## Troubleshooting Configuration

### View Active Configuration

**Enable debug logging**:
```properties
logging.level.org.springframework.boot.context.config=DEBUG
```

**View all properties**:
```bash
./mvnw spring-boot:run -Ddebug
```

### Common Issues

**Issue**: Configuration not loading

**Solution**: Check file location and naming:
- Must be in `src/main/resources/`
- Must be named `application.properties` or `application.yml`
- Profile files: `application-{profile}.properties`

**Issue**: Property not recognized

**Solution**: Verify property name and syntax:
```properties
# Correct
server.port=8080

# Incorrect
server-port=8080
```

## Related Documentation

- [Installation Guide](06-installation-guide.md)
- [Deployment Guide](08-deployment.md)
- [Technology Stack](05-technology-stack.md)
- [Troubleshooting](09-troubleshooting.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
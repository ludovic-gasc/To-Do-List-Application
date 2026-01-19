# Technology Stack

## Overview

The To-Do List Application is built using modern Java technologies with Spring Boot as the core framework. This document provides detailed information about all technologies, frameworks, libraries, and tools used in the project.

## Core Technologies

### Java

**Version**: 21 (LTS)  
**Purpose**: Primary programming language  
**Release Date**: September 2023

**Key Features Used**:
- Records (for potential future use)
- Pattern matching
- Text blocks
- Enhanced switch expressions
- Sealed classes support

**Why Java 21?**
- Long-term support (LTS) release
- Latest performance improvements
- Modern language features
- Strong ecosystem support
- Enterprise-grade stability

**Compatibility**:
- Minimum required: Java 21
- Recommended: Java 21 or higher
- Tested on: OpenJDK 21, Oracle JDK 21

### Spring Boot

**Version**: 3.2.0  
**Purpose**: Application framework  
**Release Date**: November 2023

**Core Modules Used**:

#### 1. Spring Boot Starter Web
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

**Provides**:
- Embedded Tomcat server
- Spring MVC for REST APIs
- Jackson for JSON serialization
- Validation framework
- Auto-configuration

**Key Features**:
- RESTful web services
- HTTP request/response handling
- Content negotiation
- Exception handling
- CORS support

#### 2. Spring Boot Starter Test
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

**Includes**:
- JUnit 5 (Jupiter)
- Spring Test & Spring Boot Test
- AssertJ
- Hamcrest
- Mockito
- JSONassert
- JsonPath

### Build Tool

#### Apache Maven

**Version**: 4.0 (POM model version)  
**Maven Wrapper**: Included (mvnw, mvnw.cmd)

**Configuration**: [`pom.xml`](../pom.xml)

**Key Plugins**:

1. **Spring Boot Maven Plugin**
```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
</plugin>
```
- Creates executable JAR
- Manages dependencies
- Provides build lifecycle

2. **Maven Compiler Plugin**
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.13.0</version>
    <configuration>
        <source>21</source>
        <target>21</target>
    </configuration>
</plugin>
```
- Compiles Java source code
- Targets Java 21 bytecode

**Maven Lifecycle Phases**:
```bash
mvn clean          # Clean build artifacts
mvn compile        # Compile source code
mvn test           # Run tests
mvn package        # Create JAR file
mvn install        # Install to local repository
mvn spring-boot:run # Run application
```

## Libraries & Dependencies

### Lombok

**Version**: Managed by Spring Boot (latest compatible)  
**Purpose**: Reduce boilerplate code

**Annotations Used**:

| Annotation | Purpose | Generated Code |
|------------|---------|----------------|
| `@Data` | Complete data class | Getters, setters, toString, equals, hashCode |
| `@AllArgsConstructor` | Full constructor | Constructor with all fields |
| `@NoArgsConstructor` | Default constructor | No-args constructor |
| `@Getter` | Getter methods | Individual getters |
| `@Setter` | Setter methods | Individual setters |

**Configuration**:
```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

**IDE Setup Required**:
- IntelliJ IDEA: Enable annotation processing
- Eclipse: Install Lombok plugin
- VS Code: Install Lombok extension

**Example Usage**:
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

### Jackson

**Version**: Managed by Spring Boot  
**Purpose**: JSON serialization/deserialization

**Included via**: `spring-boot-starter-web`

**Features Used**:
- Automatic JSON conversion
- Property naming strategies
- Date/time formatting
- Custom serializers (potential)

**Configuration**:
```properties
# application.properties (if needed)
spring.jackson.serialization.indent-output=true
spring.jackson.default-property-inclusion=non_null
```

### Embedded Tomcat

**Version**: Managed by Spring Boot (10.1.x)  
**Purpose**: Web server

**Features**:
- HTTP/1.1 support
- Servlet 6.0 API
- WebSocket support
- Default port: 8080

**Configuration**:
```properties
# application.properties
server.port=8080
server.servlet.context-path=/
```

## Dependency Tree

```mermaid
graph TD
    A[Spring Boot 3.2.0] --> B[Spring Boot Starter Web]
    A --> C[Spring Boot Starter Test]
    
    B --> D[Spring Web MVC]
    B --> E[Embedded Tomcat]
    B --> F[Jackson]
    B --> G[Spring Core]
    
    C --> H[JUnit 5]
    C --> I[Mockito]
    C --> J[AssertJ]
    C --> K[Spring Test]
    
    L[Lombok] -.-> M[Compile-time Processing]
    
    N[Maven] --> O[Build Management]
    N --> P[Dependency Resolution]
    
    style A fill:#6db33f
    style B fill:#68bd45
    style C fill:#68bd45
    style L fill:#bc5a45
    style N fill:#c71a36
```

## Version Compatibility Matrix

| Component | Version | Java Requirement | Notes |
|-----------|---------|------------------|-------|
| Java | 21 | - | LTS release |
| Spring Boot | 3.2.0 | 17+ | Requires Java 17 minimum |
| Maven | 3.6+ | 8+ | Wrapper included |
| Lombok | Latest | 8+ | Compile-time only |
| JUnit | 5.x | 8+ | Via Spring Boot Test |

## Runtime Environment

### JVM Configuration

**Recommended JVM Options**:
```bash
java -Xms256m -Xmx512m -jar todo-app.jar
```

**Parameters**:
- `-Xms256m`: Initial heap size
- `-Xmx512m`: Maximum heap size
- `-XX:+UseG1GC`: Use G1 garbage collector (default in Java 21)

### System Requirements

**Minimum**:
- CPU: 1 core
- RAM: 512 MB
- Disk: 100 MB
- OS: Windows, Linux, macOS

**Recommended**:
- CPU: 2+ cores
- RAM: 1 GB
- Disk: 500 MB
- OS: Any with Java 21 support

## Development Tools

### Supported IDEs

#### IntelliJ IDEA
- **Version**: 2023.2+
- **Plugins**: Lombok, Spring Boot
- **Configuration**: Enable annotation processing

#### Eclipse
- **Version**: 2023-09+
- **Plugins**: Spring Tools 4, Lombok
- **Configuration**: Install Lombok JAR

#### Visual Studio Code
- **Extensions**:
  - Spring Boot Extension Pack
  - Java Extension Pack
  - Lombok Annotations Support

### Testing Frameworks

#### JUnit 5 (Jupiter)
**Version**: 5.10.x (via Spring Boot)

**Features**:
- Parameterized tests
- Dynamic tests
- Test lifecycle callbacks
- Assertions and assumptions

**Example**:
```java
@SpringBootTest
class TodoServiceTest {
    @Test
    void testGetAllTodos() {
        // Test implementation
    }
}
```

#### Mockito
**Version**: 5.x (via Spring Boot)

**Purpose**: Mocking framework for unit tests

**Example**:
```java
@Mock
private TodoRepo todoRepo;

@InjectMocks
private TodoService todoService;
```

#### AssertJ
**Version**: 3.24.x (via Spring Boot)

**Purpose**: Fluent assertions

**Example**:
```java
assertThat(todos)
    .hasSize(3)
    .extracting(Todo::getName)
    .contains("Task 1", "Task 2");
```

## Spring Framework Components

### Core Spring Features Used

```mermaid
graph LR
    A[Spring Core] --> B[IoC Container]
    A --> C[Dependency Injection]
    A --> D[Bean Management]
    
    E[Spring Web] --> F[REST Controllers]
    E --> G[Request Mapping]
    E --> H[Exception Handling]
    
    I[Spring Boot] --> J[Auto-configuration]
    I --> K[Embedded Server]
    I --> L[Actuator Ready]
    
    style A fill:#6db33f
    style E fill:#68bd45
    style I fill:#5fa134
```

### Annotations Reference

| Annotation | Module | Purpose |
|------------|--------|---------|
| `@SpringBootApplication` | Spring Boot | Main application class |
| `@RestController` | Spring Web | REST endpoint controller |
| `@Service` | Spring Core | Business logic component |
| `@Repository` | Spring Data | Data access component |
| `@Configuration` | Spring Core | Bean configuration |
| `@Bean` | Spring Core | Bean definition |
| `@Autowired` | Spring Core | Dependency injection |
| `@GetMapping` | Spring Web | HTTP GET endpoint |
| `@PostMapping` | Spring Web | HTTP POST endpoint |
| `@PutMapping` | Spring Web | HTTP PUT endpoint |
| `@DeleteMapping` | Spring Web | HTTP DELETE endpoint |
| `@RequestBody` | Spring Web | Request body binding |
| `@PathVariable` | Spring Web | URL path variable |
| `@RequestParam` | Spring Web | Query parameter |

## Transitive Dependencies

### Key Transitive Dependencies

Spring Boot Starter Web brings in:

```
spring-boot-starter-web
├── spring-boot-starter
│   ├── spring-boot
│   ├── spring-boot-autoconfigure
│   └── spring-core
├── spring-boot-starter-json
│   └── jackson-databind
├── spring-boot-starter-tomcat
│   └── tomcat-embed-core
└── spring-web
    └── spring-webmvc
```

### Dependency Management

**Spring Boot BOM** (Bill of Materials):
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.0</version>
</parent>
```

**Benefits**:
- Consistent version management
- Tested dependency combinations
- No version conflicts
- Simplified POM

## Technology Decisions

### Why Spring Boot?

**Advantages**:
- ✅ Rapid development
- ✅ Convention over configuration
- ✅ Embedded server (no deployment complexity)
- ✅ Production-ready features
- ✅ Large ecosystem
- ✅ Excellent documentation

**Trade-offs**:
- ⚠️ Larger application size
- ⚠️ Some "magic" via auto-configuration
- ⚠️ Learning curve for beginners

### Why In-Memory Storage?

**Current Choice**: ArrayList

**Rationale**:
- Simplicity for demonstration
- No external dependencies
- Fast development
- Easy to understand

**Future Migration Path**:
- H2 Database (embedded)
- PostgreSQL (production)
- MongoDB (NoSQL option)

## Future Technology Enhancements

### Planned Additions

```mermaid
graph TB
    A[Current Stack] --> B[Database Layer]
    A --> C[Security Layer]
    A --> D[Caching Layer]
    A --> E[Monitoring]
    
    B --> F[Spring Data JPA]
    B --> G[PostgreSQL Driver]
    
    C --> H[Spring Security]
    C --> I[JWT]
    
    D --> J[Redis]
    D --> K[Caffeine Cache]
    
    E --> L[Spring Boot Actuator]
    E --> M[Micrometer]
    
    style A fill:#6db33f
    style B fill:#2196f3
    style C fill:#ff9800
    style D fill:#4caf50
    style E fill:#9c27b0
```

### Potential Dependencies

**Database**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
```

**Security**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

**Monitoring**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

## License Information

| Component | License | Commercial Use |
|-----------|---------|----------------|
| Spring Boot | Apache 2.0 | ✅ Yes |
| Java (OpenJDK) | GPL v2 + CPE | ✅ Yes |
| Lombok | MIT | ✅ Yes |
| Jackson | Apache 2.0 | ✅ Yes |
| JUnit 5 | EPL 2.0 | ✅ Yes |
| Mockito | MIT | ✅ Yes |

## Related Documentation

- [Installation Guide](06-installation-guide.md)
- [Architecture](02-architecture.md)
- [Configuration](07-configuration.md)
- [Contributing](14-contributing.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
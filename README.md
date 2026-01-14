# Todo Application - Quarkus Edition

[![Quarkus](https://img.shields.io/badge/Quarkus-3.17.3-blue)](https://quarkus.io/)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Coverage](.github/badges/jacoco.svg)](.github/badges/jacoco.svg)
[![Branches](.github/badges/branches.svg)](.github/badges/branches.svg)
[![CI/CD](https://github.com/YOUR_USERNAME/YOUR_REPO/workflows/CI/CD%20Pipeline%20with%20Coverage/badge.svg)](https://github.com/YOUR_USERNAME/YOUR_REPO/actions)

A modern, cloud-native Todo application built with Red Hat Quarkus, migrated from Spring Boot for superior performance and cloud-native capabilities.

## 🚀 Features

- ✅ RESTful API for Todo management
- ✅ Health checks (liveness & readiness)
- ✅ Prometheus metrics
- ✅ OpenAPI/Swagger documentation
- ✅ Native compilation support (GraalVM)
- ✅ Container-ready with multiple Dockerfile options
- ✅ Ultra-fast startup (0.05s in native mode)
- ✅ Low memory footprint (20-30 MB in native mode)

## 📋 Prerequisites

- Java 21 or later
- Maven 3.9+
- Docker (optional, for containerization)
- GraalVM (optional, for native compilation)

## 🏃 Quick Start

### Development Mode

Start the application in dev mode with live reload:

```bash
./mvnw quarkus:dev
```

The application will be available at `http://localhost:8080`

**Dev Mode Features:**
- Live reload - changes are reflected immediately
- Continuous testing - tests run automatically
- Dev UI - available at `http://localhost:8080/q/dev`

### Running Tests

```bash
./mvnw test
```

### Building the Application

#### JVM Mode (Traditional JAR)

```bash
./mvnw clean package
java -jar target/quarkus-app/quarkus-run.jar
```

#### Native Mode (GraalVM)

```bash
./mvnw package -Pnative
./target/TO-DOApp-0.0.1-SNAPSHOT-runner
```

## 🐳 Docker Deployment

### JVM Container

```bash
# Build
docker build -f src/main/docker/Dockerfile.jvm -t todo-app:jvm .

# Run
docker run -i --rm -p 8080:8080 todo-app:jvm
```

### Native Container

```bash
# Build native executable first
./mvnw package -Pnative

# Build container
docker build -f src/main/docker/Dockerfile.native -t todo-app:native .

# Run
docker run -i --rm -p 8080:8080 todo-app:native
```

### Native Micro Container (Smallest Size)

```bash
docker build -f src/main/docker/Dockerfile.native-micro -t todo-app:native-micro .
docker run -i --rm -p 8080:8080 todo-app:native-micro
```

## 📚 API Documentation

### Swagger UI
Access the interactive API documentation at:
- **URL:** `http://localhost:8080/swagger-ui`

### OpenAPI Specification
- **URL:** `http://localhost:8080/openapi`

### Available Endpoints

#### Todo Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/todos` | Get all todos |
| GET | `/Todo/done` | Get completed todos |
| GET | `/Todo/pending` | Get pending todos |
| POST | `/Todo` | Create a new todo |
| PUT | `/todo/status/{id}/{status}` | Update todo status |
| DELETE | `/todo/delete?id={id}` | Delete a todo |

#### Health & Monitoring

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Overall health status |
| GET | `/health/live` | Liveness probe |
| GET | `/health/ready` | Readiness probe |
| GET | `/metrics` | Prometheus metrics |

### Example API Calls

#### Get All Todos
```bash
curl http://localhost:8080/todos
```

#### Create a Todo
```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{
    "todoId": 1,
    "name": "Learn Quarkus",
    "isTodoDoneStatus": false
  }'
```

#### Update Todo Status
```bash
curl -X PUT http://localhost:8080/todo/status/1/true
```

#### Delete a Todo
```bash
curl -X DELETE "http://localhost:8080/todo/delete?id=1"
```

#### Check Health
```bash
curl http://localhost:8080/health
```

## 🎯 Performance Comparison

### Spring Boot vs Quarkus

| Metric | Spring Boot | Quarkus JVM | Quarkus Native |
|--------|-------------|-------------|----------------|
| Startup Time | ~2-3 seconds | ~1 second | ~0.05 seconds |
| Memory Usage | ~200-300 MB | ~100-150 MB | ~20-30 MB |
| First Request | ~500ms | ~200ms | ~1ms |
| Container Size | ~300-400 MB | ~200-250 MB | ~40-50 MB |

## 🏗️ Architecture

### Technology Stack

- **Framework:** Red Hat Quarkus 3.17.3
- **Language:** Java 21
- **Dependency Injection:** CDI (Jakarta EE)
- **REST Framework:** JAX-RS (RESTEasy Reactive)
- **JSON Processing:** Jackson
- **Health Checks:** SmallRye Health
- **Metrics:** Micrometer + Prometheus
- **API Documentation:** SmallRye OpenAPI
- **Testing:** JUnit 5 + REST Assured

### Project Structure

```
src/
├── main/
│   ├── docker/
│   │   ├── Dockerfile.jvm              # JVM container
│   │   ├── Dockerfile.native           # Native container
│   │   └── Dockerfile.native-micro     # Smallest native container
│   ├── java/
│   │   └── com/geekster/project/ToDo/Application/
│   │       ├── BeanMaker/
│   │       │   └── BeanManufacturer.java    # CDI bean producer
│   │       ├── Controller/
│   │       │   └── TodoControl.java         # REST endpoints
│   │       ├── Entity/
│   │       │   └── Todo.java                # Todo entity
│   │       ├── Health/
│   │       │   ├── TodoHealthCheck.java     # Liveness probe
│   │       │   └── TodoReadinessCheck.java  # Readiness probe
│   │       ├── Repository/
│   │       │   └── TodoRepo.java            # Data access
│   │       └── Service/
│   │           └── TodoService.java         # Business logic
│   └── resources/
│       └── application.properties           # Configuration
└── test/
    └── java/
        └── com/geekster/project/ToDo/Application/
            └── ToDoApplicationTests.java    # Tests
```

## 🔧 Configuration

Key configuration properties in `src/main/resources/application.properties`:

```properties
# Application
quarkus.application.name=TO-DOApp
quarkus.http.port=8080

# CORS
quarkus.http.cors=true

# Health Checks
quarkus.smallrye-health.root-path=/health

# Metrics
quarkus.micrometer.export.prometheus.path=/metrics

# Swagger UI
quarkus.swagger-ui.path=/swagger-ui
```

## 📖 Migration from Spring Boot

This application was migrated from Spring Boot 3.2.0 to Quarkus 3.17.3. For detailed migration information, see [MIGRATION_GUIDE.md](docs/MIGRATION_GUIDE.md).

### Key Changes

- **Annotations:** `@Autowired` → `@Inject`, `@RestController` → `@Path`
- **Framework:** Spring DI → CDI, Spring Web → JAX-RS
- **Testing:** `@SpringBootTest` → `@QuarkusTest`
- **Configuration:** Spring Boot properties → Quarkus properties
- **Removed:** Lombok dependency (replaced with standard Java)

## 🚀 Deployment

### Kubernetes/OpenShift

Quarkus provides excellent Kubernetes integration. Add the extension:

```bash
./mvnw quarkus:add-extension -Dextensions="kubernetes"
```

Then build and deploy:

```bash
./mvnw clean package -Dquarkus.kubernetes.deploy=true
```

### Cloud Platforms

The native executable is perfect for:
- **AWS Lambda** - Ultra-fast cold starts
- **Azure Functions** - Low memory footprint
- **Google Cloud Run** - Instant scale-up
- **Red Hat OpenShift** - Native Kubernetes support

## 🧪 Testing

### Comprehensive Test Suite

This project includes a comprehensive test suite with **80%+ code coverage**:

- ✅ **Unit Tests** - Test individual components in isolation
- ✅ **Integration Tests** - Test component interactions
- ✅ **End-to-End Tests** - Test complete user workflows
- ✅ **Code Coverage** - JaCoCo with 80% overall, 90% critical path coverage
- ✅ **CI/CD Integration** - Automated testing on every commit
- ✅ **Pre-commit Hooks** - Prevent commits that reduce coverage

### Quick Start

```bash
# Run all tests
./mvnw clean verify

# Run only unit tests
./mvnw test

# Run with coverage report
./mvnw clean verify jacoco:report

# View coverage report
open target/site/jacoco-merged/index.html
```

### Test Structure

```
src/test/java/
├── Entity/TodoTest.java              # 50+ unit tests for Todo entity
├── Repository/TodoRepoTest.java      # 40+ tests for repository layer
├── Service/TodoServiceTest.java      # 60+ tests with mocking
├── Controller/TodoControlTest.java   # 50+ REST API tests
├── Integration/TodoIntegrationTest.java  # Complete workflow tests
└── E2E/TodoE2ETest.java             # User scenario tests
```

### Coverage Thresholds

- **Overall Coverage**: 80% minimum (line and branch)
- **Critical Paths** (Service & Controller): 90% minimum
- **Pre-commit Hook**: Blocks commits below thresholds

### Continuous Testing (Dev Mode)

Tests run automatically when code changes:
```bash
./mvnw quarkus:dev
# Press 'r' to run tests
```

### Setup Pre-commit Hooks

```bash
chmod +x setup-hooks.sh
./setup-hooks.sh
```

For detailed testing documentation, see [TESTING.md](docs/TESTING.md).

## 📊 Monitoring

### Prometheus Metrics
Metrics are exposed at `/metrics` in Prometheus format.

**Example metrics:**
- HTTP request counts
- Response times
- JVM memory usage
- Thread counts

### Health Checks
- **Liveness:** `/health/live` - Is the application running?
- **Readiness:** `/health/ready` - Is the application ready to serve traffic?

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🔗 Resources

### Quarkus
- [Quarkus Official Website](https://quarkus.io/)
- [Quarkus Guides](https://quarkus.io/guides/)
- [Quarkus GitHub](https://github.com/quarkusio/quarkus)

### Red Hat
- [Red Hat Build of Quarkus](https://access.redhat.com/products/quarkus)
- [Red Hat Developer](https://developers.redhat.com/)

### Community
- [Quarkus Zulip Chat](https://quarkusio.zulipchat.com/)
- [Stack Overflow - Quarkus Tag](https://stackoverflow.com/questions/tagged/quarkus)

## 👥 Authors

- **Original Spring Boot Version:** Geekster Team
- **Quarkus Migration:** Migration Team

## 🙏 Acknowledgments

- Red Hat for creating Quarkus
- The Quarkus community for excellent documentation
- Spring Boot team for the original framework inspiration

---

**Built with ❤️ using Quarkus - Supersonic Subatomic Java**

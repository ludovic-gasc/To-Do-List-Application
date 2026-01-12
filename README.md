# Todo Application - Quarkus Edition

A RESTful Todo application migrated from Spring Boot to Red Hat Quarkus, demonstrating cloud-native Java development with supersonic startup times and minimal memory footprint.

## 🚀 Features

- ✅ RESTful API for managing todo items
- ✅ Create, read, update, and delete todos
- ✅ Filter todos by completion status
- ✅ Health checks (liveness and readiness probes)
- ✅ Prometheus metrics
- ✅ OpenAPI/Swagger documentation
- ✅ Native compilation support
- ✅ Docker containerization
- ✅ Fast startup and low memory usage

## 🛠️ Technology Stack

- **Framework**: Red Hat Quarkus 3.6.4
- **Java Version**: 21
- **Build Tool**: Maven
- **REST**: JAX-RS (RESTEasy Reactive)
- **CDI**: Jakarta CDI (Quarkus Arc)
- **Testing**: JUnit 5, REST Assured
- **API Documentation**: OpenAPI, Swagger UI
- **Monitoring**: SmallRye Health, Micrometer Prometheus

## 📋 Prerequisites

- Java 21 or later
- Maven 3.8.1 or later
- Docker (optional, for containerization)
- GraalVM (optional, for native compilation)

## 🏃 Running the Application

### Development Mode (with live reload)

```bash
./mvnw quarkus:dev
```

The application will start on `http://localhost:8080`

**Dev Mode Features**:
- Live reload on code changes
- Dev UI available at `http://localhost:8080/q/dev`
- Continuous testing
- Debug mode enabled

### Package and Run (JVM mode)

```bash
# Package the application
./mvnw clean package

# Run the application
java -jar target/quarkus-app/quarkus-run.jar
```

### Native Executable

```bash
# Build native executable (requires GraalVM)
./mvnw package -Pnative

# Run native executable
./target/TO-DOApp-0.0.1-SNAPSHOT-runner
```

**Native Benefits**:
- Startup time: ~50ms
- Memory footprint: ~20-30 MB
- Ideal for containers and serverless

## 🐳 Docker

### Build JVM Container

```bash
# Build the application
./mvnw clean package

# Build Docker image
docker build -f src/main/docker/Dockerfile.jvm -t quarkus/to-do-app-jvm .

# Run container
docker run -i --rm -p 8080:8080 quarkus/to-do-app-jvm
```

### Build Native Container

```bash
# Build native executable
./mvnw package -Pnative

# Build Docker image
docker build -f src/main/docker/Dockerfile.native -t quarkus/to-do-app-native .

# Run container
docker run -i --rm -p 8080:8080 quarkus/to-do-app-native
```

## 📡 API Endpoints

### Todo Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/todos` | Get all todos |
| GET | `/Todo/done` | Get completed todos |
| GET | `/Todo/pending` | Get pending todos |
| POST | `/Todo` | Create new todo |
| PUT | `/todo/status/{id}/{status}` | Update todo status |
| DELETE | `/todo/delete?id={id}` | Delete todo by ID |

### Example Requests

**Create a Todo**:
```bash
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{
    "todoId": 1,
    "name": "Learn Quarkus",
    "todoDoneStatus": false
  }'
```

**Get All Todos**:
```bash
curl http://localhost:8080/todos
```

**Update Todo Status**:
```bash
curl -X PUT http://localhost:8080/todo/status/1/true
```

**Delete Todo**:
```bash
curl -X DELETE "http://localhost:8080/todo/delete?id=1"
```

## 📊 Monitoring & Health

### Health Checks

- **Overall Health**: `http://localhost:8080/health`
- **Liveness Probe**: `http://localhost:8080/health/live`
- **Readiness Probe**: `http://localhost:8080/health/ready`

### Metrics

- **Prometheus Metrics**: `http://localhost:8080/metrics`

### API Documentation

- **Swagger UI**: `http://localhost:8080/q/swagger-ui`
- **OpenAPI Spec**: `http://localhost:8080/q/openapi`

### Dev UI (Development Mode Only)

- **Dev UI**: `http://localhost:8080/q/dev`

## 🧪 Testing

### Run All Tests

```bash
./mvnw test
```

### Continuous Testing (Dev Mode)

```bash
./mvnw quarkus:test
```

### Test Coverage

The application includes:
- Unit tests for business logic
- Integration tests for REST endpoints
- Health check validation

## 📁 Project Structure

```
.
├── src/
│   ├── main/
│   │   ├── docker/
│   │   │   ├── Dockerfile.jvm          # JVM container
│   │   │   └── Dockerfile.native       # Native container
│   │   ├── java/
│   │   │   └── com/geekster/project/ToDo/Application/
│   │   │       ├── ToDoAppApplication.java      # Main application
│   │   │       ├── BeanMaker/
│   │   │       │   └── BeanManufacturer.java    # CDI producers
│   │   │       ├── Controller/
│   │   │       │   └── TodoControl.java         # REST endpoints
│   │   │       ├── Entity/
│   │   │       │   └── Todo.java                # Todo entity
│   │   │       ├── Health/
│   │   │       │   ├── TodoHealthCheck.java     # Liveness check
│   │   │       │   └── TodoReadinessCheck.java  # Readiness check
│   │   │       ├── Repository/
│   │   │       │   └── TodoRepo.java            # Data access
│   │   │       └── Service/
│   │   │           └── TodoService.java         # Business logic
│   │   └── resources/
│   │       ├── application.properties           # Main config
│   │       ├── application-dev.properties       # Dev profile
│   │       └── application-prod.properties      # Prod profile
│   └── test/
│       └── java/
│           └── com/geekster/project/ToDo/Application/
│               └── ToDoApplicationTests.java    # Tests
├── pom.xml                              # Maven configuration
├── MIGRATION_GUIDE.md                   # Detailed migration guide
└── README.md                            # This file
```

## ⚙️ Configuration

### Profiles

The application supports multiple profiles:

- **Default**: Base configuration
- **Dev** (`%dev`): Development settings with debug logging
- **Prod** (`%prod`): Production settings with security headers

### Environment Variables

Key configuration properties:

```properties
# HTTP Configuration
quarkus.http.port=8080
quarkus.http.host=0.0.0.0

# CORS
quarkus.http.cors=true
quarkus.http.cors.origins=*

# Logging
quarkus.log.level=INFO
quarkus.log.category."com.geekster".level=DEBUG
```

## 🔄 Migration from Spring Boot

This application was migrated from Spring Boot to Quarkus. Key changes:

- `@SpringBootApplication` → Removed (not needed)
- `@RestController` → `@Path`
- `@Service` → `@ApplicationScoped`
- `@Autowired` → `@Inject`
- `@GetMapping` → `@GET` + `@Path`
- `@SpringBootTest` → `@QuarkusTest`

See [MIGRATION_GUIDE.md](MIGRATION_GUIDE.md) for complete migration details.

## 📈 Performance Comparison

| Metric | Spring Boot | Quarkus JVM | Quarkus Native |
|--------|-------------|-------------|----------------|
| Startup Time | ~2-3s | ~1s | ~0.05s |
| Memory Usage | ~150-200 MB | ~80-100 MB | ~20-30 MB |
| First Response | ~3s | ~1.5s | ~0.1s |

## 🚢 Deployment

### Kubernetes/OpenShift

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: todo-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: todo-app
  template:
    metadata:
      labels:
        app: todo-app
    spec:
      containers:
      - name: todo-app
        image: quarkus/to-do-app-native:latest
        ports:
        - containerPort: 8080
        livenessProbe:
          httpGet:
            path: /health/live
            port: 8080
        readinessProbe:
          httpGet:
            path: /health/ready
            port: 8080
```

### Cloud Platforms

- **AWS Lambda**: Use Quarkus AWS Lambda extension
- **Azure Functions**: Use Quarkus Azure Functions extension
- **Google Cloud Run**: Deploy native container
- **Knative**: Deploy as serverless workload

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📝 License

This project is licensed under the terms specified in the LICENSE file.

## 📚 Additional Resources

- [Quarkus Documentation](https://quarkus.io/guides/)
- [Quarkus Extensions](https://quarkus.io/extensions/)
- [Quarkus Blog](https://quarkus.io/blog/)
- [Migration Guide](MIGRATION_GUIDE.md)

## 🆘 Support

For issues and questions:
- Check the [Migration Guide](MIGRATION_GUIDE.md)
- Review [Quarkus Documentation](https://quarkus.io/guides/)
- Open an issue in the repository

---

**Built with ❤️ using Red Hat Quarkus - Supersonic Subatomic Java**

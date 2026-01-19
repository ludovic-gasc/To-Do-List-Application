# Installation Guide

## Overview

This guide provides step-by-step instructions for setting up and running the To-Do List Application on your local machine. Follow these instructions to get the application up and running quickly.

## Prerequisites

Before you begin, ensure you have the following installed on your system:

### Required Software

#### 1. Java Development Kit (JDK)

**Version Required**: Java 21 or higher

**Download**:
- [Oracle JDK 21](https://www.oracle.com/java/technologies/downloads/#java21)
- [OpenJDK 21](https://adoptium.net/) (Recommended - Free & Open Source)

**Verify Installation**:
```bash
java -version
```

**Expected Output**:
```
openjdk version "21.0.1" 2023-10-17 LTS
OpenJDK Runtime Environment (build 21.0.1+12-LTS)
OpenJDK 64-Bit Server VM (build 21.0.1+12-LTS, mixed mode, sharing)
```

#### 2. Maven (Optional)

**Version Required**: Maven 3.6 or higher

**Note**: The project includes Maven Wrapper (`mvnw`/`mvnw.cmd`), so Maven installation is optional.

**Download**: [Apache Maven](https://maven.apache.org/download.cgi)

**Verify Installation**:
```bash
mvn -version
```

**Expected Output**:
```
Apache Maven 3.9.5
Maven home: /usr/local/maven
Java version: 21.0.1, vendor: Eclipse Adoptium
```

#### 3. Git

**Version Required**: Any recent version

**Download**: [Git SCM](https://git-scm.com/downloads)

**Verify Installation**:
```bash
git --version
```

### Optional Tools

- **IDE**: IntelliJ IDEA, Eclipse, or VS Code
- **API Testing**: Postman, Insomnia, or cURL
- **Database Client**: For future database integration

## System Requirements

| Component | Minimum | Recommended |
|-----------|---------|-------------|
| **OS** | Windows 10, macOS 10.14, Linux | Any modern OS |
| **CPU** | 1 core | 2+ cores |
| **RAM** | 512 MB | 1 GB |
| **Disk Space** | 100 MB | 500 MB |
| **Java** | JDK 21 | JDK 21 |
| **Network** | Port 8080 available | - |

## Installation Steps

### Step 1: Clone the Repository

```bash
# Clone the repository
git clone https://github.com/yourusername/todo-app.git

# Navigate to project directory
cd todo-app
```

**Alternative**: Download ZIP from GitHub and extract it.

### Step 2: Verify Project Structure

Ensure the following structure exists:

```
todo-app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

### Step 3: Build the Project

#### Using Maven Wrapper (Recommended)

**On Windows**:
```cmd
mvnw.cmd clean install
```

**On macOS/Linux**:
```bash
./mvnw clean install
```

#### Using Installed Maven

```bash
mvn clean install
```

**Expected Output**:
```
[INFO] BUILD SUCCESS
[INFO] Total time: 15.234 s
[INFO] Finished at: 2026-01-14T14:30:00+01:00
```

### Step 4: Run the Application

#### Option 1: Using Maven Wrapper

**Windows**:
```cmd
mvnw.cmd spring-boot:run
```

**macOS/Linux**:
```bash
./mvnw spring-boot:run
```

#### Option 2: Using Installed Maven

```bash
mvn spring-boot:run
```

#### Option 3: Run JAR File

```bash
# Build JAR
./mvnw clean package

# Run JAR
java -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

**Expected Output**:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

2026-01-14T14:30:00.000+01:00  INFO 12345 --- [main] c.g.p.T.A.ToDoAppApplication : Starting ToDoAppApplication
2026-01-14T14:30:02.000+01:00  INFO 12345 --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8080 (http)
2026-01-14T14:30:02.000+01:00  INFO 12345 --- [main] c.g.p.T.A.ToDoAppApplication : Started ToDoAppApplication in 2.345 seconds
```

### Step 5: Verify Installation

#### Test with Browser

Open your browser and navigate to:
```
http://localhost:8080/todos
```

**Expected Response**:
```json
[]
```

#### Test with cURL

```bash
curl http://localhost:8080/todos
```

**Expected Response**:
```json
[]
```

## IDE Setup

### IntelliJ IDEA

#### 1. Import Project

1. Open IntelliJ IDEA
2. Select **File → Open**
3. Navigate to project directory
4. Select `pom.xml`
5. Click **Open as Project**

#### 2. Enable Lombok

1. Go to **File → Settings** (Windows/Linux) or **IntelliJ IDEA → Preferences** (macOS)
2. Navigate to **Build, Execution, Deployment → Compiler → Annotation Processors**
3. Check **Enable annotation processing**
4. Click **Apply** and **OK**

#### 3. Install Lombok Plugin

1. Go to **File → Settings → Plugins**
2. Search for "Lombok"
3. Install the plugin
4. Restart IntelliJ IDEA

#### 4. Run Configuration

1. Right-click on `ToDoAppApplication.java`
2. Select **Run 'ToDoAppApplication'**

### Eclipse

#### 1. Import Project

1. Open Eclipse
2. Select **File → Import**
3. Choose **Maven → Existing Maven Projects**
4. Browse to project directory
5. Click **Finish**

#### 2. Install Lombok

1. Download `lombok.jar` from [projectlombok.org](https://projectlombok.org/download)
2. Run: `java -jar lombok.jar`
3. Select Eclipse installation directory
4. Click **Install/Update**
5. Restart Eclipse

#### 3. Run Application

1. Right-click on project
2. Select **Run As → Spring Boot App**

### Visual Studio Code

#### 1. Install Extensions

Required extensions:
- Java Extension Pack
- Spring Boot Extension Pack
- Lombok Annotations Support

#### 2. Open Project

1. Open VS Code
2. Select **File → Open Folder**
3. Navigate to project directory
4. Click **Select Folder**

#### 3. Run Application

1. Open `ToDoAppApplication.java`
2. Click **Run** above the `main` method
3. Or use Command Palette: **Spring Boot Dashboard: Run**

## Configuration

### Default Configuration

The application uses default Spring Boot configuration:

**Port**: 8080  
**Context Path**: `/`  
**Profile**: default

### Custom Configuration

Create `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/

# Logging Configuration
logging.level.root=INFO
logging.level.com.geekster.project.ToDo=DEBUG

# Jackson Configuration
spring.jackson.serialization.indent-output=true
```

### Environment-Specific Configuration

Create profile-specific files:

**Development** (`application-dev.properties`):
```properties
server.port=8080
logging.level.root=DEBUG
```

**Production** (`application-prod.properties`):
```properties
server.port=80
logging.level.root=WARN
```

**Run with Profile**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Troubleshooting Installation

### Common Issues

#### Issue 1: Port 8080 Already in Use

**Error**:
```
Web server failed to start. Port 8080 was already in use.
```

**Solution 1**: Change port in `application.properties`:
```properties
server.port=8081
```

**Solution 2**: Kill process using port 8080:

**Windows**:
```cmd
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**macOS/Linux**:
```bash
lsof -i :8080
kill -9 <PID>
```

#### Issue 2: Java Version Mismatch

**Error**:
```
Unsupported class file major version 65
```

**Solution**: Ensure Java 21 is installed and set as default:
```bash
java -version
echo $JAVA_HOME
```

Set `JAVA_HOME`:

**Windows**:
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
```

**macOS/Linux**:
```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
```

#### Issue 3: Maven Build Fails

**Error**:
```
Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin
```

**Solution**: Clean and rebuild:
```bash
./mvnw clean install -U
```

#### Issue 4: Lombok Not Working

**Error**: Getters/setters not found

**Solution**:
1. Verify Lombok plugin is installed in IDE
2. Enable annotation processing
3. Rebuild project
4. Restart IDE

#### Issue 5: Cannot Access Application

**Error**: Connection refused

**Solution**:
1. Verify application is running
2. Check firewall settings
3. Ensure correct URL: `http://localhost:8080`
4. Check application logs for errors

## Verification Checklist

After installation, verify the following:

- [ ] Application starts without errors
- [ ] Port 8080 is accessible
- [ ] GET `/todos` returns empty array `[]`
- [ ] Can create a todo via POST `/Todo`
- [ ] Can retrieve todos via GET `/todos`
- [ ] Application logs are visible
- [ ] No error messages in console

## Quick Start Commands

```bash
# Clone repository
git clone https://github.com/yourusername/todo-app.git
cd todo-app

# Build project
./mvnw clean install

# Run application
./mvnw spring-boot:run

# Test application
curl http://localhost:8080/todos

# Create a todo
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId":1,"name":"Test Task","todoDoneStatus":false}'

# Verify todo was created
curl http://localhost:8080/todos
```

## Docker Installation (Optional)

### Create Dockerfile

```dockerfile
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY target/TO-DOApp-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Build and Run

```bash
# Build JAR
./mvnw clean package

# Build Docker image
docker build -t todo-app:latest .

# Run container
docker run -p 8080:8080 todo-app:latest
```

## Next Steps

After successful installation:

1. Review [API Reference](03-api-reference.md)
2. Explore [Code Examples](11-code-examples.md)
3. Read [Configuration Guide](07-configuration.md)
4. Check [Troubleshooting Guide](09-troubleshooting.md)

## Getting Help

If you encounter issues:

1. Check [Troubleshooting Guide](09-troubleshooting.md)
2. Review application logs
3. Search [GitHub Issues](https://github.com/yourusername/todo-app/issues)
4. Contact: [Amit Ashok Swain](mailto:business.amitswain@gmail.com)

## Related Documentation

- [Technology Stack](05-technology-stack.md)
- [Configuration](07-configuration.md)
- [Deployment](08-deployment.md)
- [API Reference](03-api-reference.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
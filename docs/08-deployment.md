# Deployment Guide

## Overview

This guide covers various deployment strategies for the To-Do List Application, from local development to production environments, including traditional servers, containers, and cloud platforms.

## Deployment Options

```mermaid
graph TB
    A[To-Do Application] --> B[Local Development]
    A --> C[Traditional Server]
    A --> D[Docker Container]
    A --> E[Cloud Platform]
    
    B --> B1[IDE Run]
    B --> B2[Maven Run]
    
    C --> C1[Standalone JAR]
    C --> C2[System Service]
    
    D --> D1[Docker]
    D --> D2[Docker Compose]
    
    E --> E1[AWS]
    E --> E2[Azure]
    E --> E3[Heroku]
    
    style A fill:#6db33f
    style B fill:#2196f3
    style C fill:#ff9800
    style D fill:#4caf50
    style E fill:#9c27b0
```

## Local Development Deployment

### Option 1: Maven Spring Boot Plugin

**Quick Start**:
```bash
./mvnw spring-boot:run
```

**With Profile**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**With Custom Port**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

**With JVM Options**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx512m -Xms256m"
```

### Option 2: IDE Deployment

#### IntelliJ IDEA
1. Right-click `ToDoAppApplication.java`
2. Select **Run 'ToDoAppApplication'**
3. Configure run settings if needed

#### Eclipse
1. Right-click project
2. Select **Run As → Spring Boot App**

#### VS Code
1. Open `ToDoAppApplication.java`
2. Click **Run** above `main` method

## Production JAR Deployment

### Build Executable JAR

```bash
# Clean and build
./mvnw clean package

# Skip tests for faster build
./mvnw clean package -DskipTests

# Build with specific profile
./mvnw clean package -Pprod
```

**Output**: `target/TO-DOApp-0.0.1-SNAPSHOT.jar`

### Run JAR File

**Basic Execution**:
```bash
java -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

**With Profile**:
```bash
java -jar -Dspring.profiles.active=prod target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

**With Custom Configuration**:
```bash
java -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar \
  --server.port=8081 \
  --logging.level.root=INFO
```

**With JVM Options**:
```bash
java -Xms256m -Xmx512m -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

### Recommended JVM Settings

**Production Settings**:
```bash
java \
  -Xms512m \
  -Xmx1024m \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -Dspring.profiles.active=prod \
  -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

**Parameters Explained**:
- `-Xms512m`: Initial heap size
- `-Xmx1024m`: Maximum heap size
- `-XX:+UseG1GC`: Use G1 garbage collector
- `-XX:MaxGCPauseMillis=200`: Target max GC pause time

## System Service Deployment

### Linux Systemd Service

#### Create Service File

**File**: `/etc/systemd/system/todo-app.service`

```ini
[Unit]
Description=To-Do List Application
After=syslog.target network.target

[Service]
User=todoapp
Group=todoapp
Type=simple
WorkingDirectory=/opt/todo-app
ExecStart=/usr/bin/java \
  -Xms256m \
  -Xmx512m \
  -Dspring.profiles.active=prod \
  -jar /opt/todo-app/TO-DOApp-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=todo-app

[Install]
WantedBy=multi-user.target
```

#### Deploy Application

```bash
# Create application directory
sudo mkdir -p /opt/todo-app

# Copy JAR file
sudo cp target/TO-DOApp-0.0.1-SNAPSHOT.jar /opt/todo-app/

# Create application user
sudo useradd -r -s /bin/false todoapp

# Set permissions
sudo chown -R todoapp:todoapp /opt/todo-app

# Reload systemd
sudo systemctl daemon-reload

# Enable service
sudo systemctl enable todo-app

# Start service
sudo systemctl start todo-app

# Check status
sudo systemctl status todo-app
```

#### Service Management

```bash
# Start service
sudo systemctl start todo-app

# Stop service
sudo systemctl stop todo-app

# Restart service
sudo systemctl restart todo-app

# View logs
sudo journalctl -u todo-app -f

# View recent logs
sudo journalctl -u todo-app --since "1 hour ago"
```

### Windows Service

#### Using NSSM (Non-Sucking Service Manager)

```cmd
# Download NSSM from https://nssm.cc/

# Install service
nssm install TodoApp "C:\Program Files\Java\jdk-21\bin\java.exe"
nssm set TodoApp AppParameters "-jar C:\todo-app\TO-DOApp-0.0.1-SNAPSHOT.jar"
nssm set TodoApp AppDirectory "C:\todo-app"
nssm set TodoApp DisplayName "To-Do List Application"
nssm set TodoApp Description "Spring Boot To-Do Application"
nssm set TodoApp Start SERVICE_AUTO_START

# Start service
nssm start TodoApp

# Stop service
nssm stop TodoApp

# Remove service
nssm remove TodoApp confirm
```

## Docker Deployment

### Create Dockerfile

**File**: `Dockerfile`

```dockerfile
# Multi-stage build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src
RUN ./mvnw clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/TO-DOApp-0.0.1-SNAPSHOT.jar app.jar

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java", \
  "-Xms256m", \
  "-Xmx512m", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", \
  "app.jar"]
```

### Build Docker Image

```bash
# Build image
docker build -t todo-app:latest .

# Build with tag
docker build -t todo-app:0.0.1 .

# Build with custom name
docker build -t myorg/todo-app:latest .
```

### Run Docker Container

**Basic Run**:
```bash
docker run -p 8080:8080 todo-app:latest
```

**With Environment Variables**:
```bash
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e SERVER_PORT=8080 \
  todo-app:latest
```

**Detached Mode**:
```bash
docker run -d \
  --name todo-app \
  -p 8080:8080 \
  --restart unless-stopped \
  todo-app:latest
```

**With Volume for Logs**:
```bash
docker run -d \
  --name todo-app \
  -p 8080:8080 \
  -v $(pwd)/logs:/app/logs \
  todo-app:latest
```

### Docker Compose

**File**: `docker-compose.yml`

```yaml
version: '3.8'

services:
  todo-app:
    build: .
    image: todo-app:latest
    container_name: todo-app
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - JAVA_OPTS=-Xms256m -Xmx512m
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "wget", "--quiet", "--tries=1", "--spider", "http://localhost:8080/todos"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"
```

**Deploy with Docker Compose**:
```bash
# Start services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild and restart
docker-compose up -d --build
```

### Docker with Database (Future)

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: todo-postgres
    environment:
      POSTGRES_DB: tododb
      POSTGRES_USER: todouser
      POSTGRES_PASSWORD: todopass
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
    restart: unless-stopped

  todo-app:
    build: .
    image: todo-app:latest
    container_name: todo-app
    depends_on:
      - postgres
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/tododb
      - SPRING_DATASOURCE_USERNAME=todouser
      - SPRING_DATASOURCE_PASSWORD=todopass
    restart: unless-stopped

volumes:
  postgres-data:
```

## Cloud Platform Deployment

### AWS Elastic Beanstalk

#### Prepare Application

```bash
# Build JAR
./mvnw clean package

# Create application.properties for AWS
echo "server.port=5000" > src/main/resources/application-aws.properties
```

#### Deploy to Elastic Beanstalk

```bash
# Install EB CLI
pip install awsebcli

# Initialize EB application
eb init -p "Corretto 21" todo-app --region us-east-1

# Create environment
eb create todo-app-env

# Deploy application
eb deploy

# Open application
eb open

# View logs
eb logs

# Terminate environment
eb terminate todo-app-env
```

### AWS EC2 Deployment

```bash
# Connect to EC2 instance
ssh -i your-key.pem ec2-user@your-instance-ip

# Install Java 21
sudo yum install java-21-amazon-corretto

# Upload JAR file
scp -i your-key.pem target/TO-DOApp-0.0.1-SNAPSHOT.jar ec2-user@your-instance-ip:~/

# Run application
nohup java -jar TO-DOApp-0.0.1-SNAPSHOT.jar > app.log 2>&1 &

# Or create systemd service (see Linux Systemd section)
```

### Heroku Deployment

#### Create Procfile

**File**: `Procfile`

```
web: java -Dserver.port=$PORT -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

#### Deploy to Heroku

```bash
# Login to Heroku
heroku login

# Create Heroku app
heroku create todo-app-unique-name

# Set Java version
echo "java.runtime.version=21" > system.properties

# Deploy
git push heroku main

# Open application
heroku open

# View logs
heroku logs --tail

# Scale dynos
heroku ps:scale web=1
```

### Azure App Service

```bash
# Install Azure CLI
# https://docs.microsoft.com/en-us/cli/azure/install-azure-cli

# Login
az login

# Create resource group
az group create --name todo-app-rg --location eastus

# Create App Service plan
az appservice plan create \
  --name todo-app-plan \
  --resource-group todo-app-rg \
  --sku B1 \
  --is-linux

# Create web app
az webapp create \
  --resource-group todo-app-rg \
  --plan todo-app-plan \
  --name todo-app-unique \
  --runtime "JAVA:21-java21"

# Deploy JAR
az webapp deploy \
  --resource-group todo-app-rg \
  --name todo-app-unique \
  --src-path target/TO-DOApp-0.0.1-SNAPSHOT.jar \
  --type jar

# View logs
az webapp log tail \
  --resource-group todo-app-rg \
  --name todo-app-unique
```

## Kubernetes Deployment

### Create Kubernetes Manifests

**File**: `k8s/deployment.yaml`

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: todo-app
  labels:
    app: todo-app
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
        image: todo-app:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        resources:
          requests:
            memory: "256Mi"
            cpu: "250m"
          limits:
            memory: "512Mi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /todos
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /todos
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: todo-app-service
spec:
  selector:
    app: todo-app
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
  type: LoadBalancer
```

**Deploy to Kubernetes**:
```bash
# Apply deployment
kubectl apply -f k8s/deployment.yaml

# Check deployment
kubectl get deployments

# Check pods
kubectl get pods

# Check service
kubectl get services

# View logs
kubectl logs -f deployment/todo-app

# Scale deployment
kubectl scale deployment todo-app --replicas=5
```

## Deployment Checklist

### Pre-Deployment

- [ ] Run all tests: `./mvnw test`
- [ ] Build production JAR: `./mvnw clean package`
- [ ] Verify JAR size and contents
- [ ] Test JAR locally: `java -jar target/*.jar`
- [ ] Review configuration for target environment
- [ ] Update version numbers
- [ ] Create deployment documentation

### Deployment

- [ ] Backup existing deployment (if applicable)
- [ ] Deploy new version
- [ ] Verify application starts successfully
- [ ] Check application logs for errors
- [ ] Test API endpoints
- [ ] Monitor resource usage (CPU, memory)
- [ ] Verify external connectivity

### Post-Deployment

- [ ] Smoke test critical functionality
- [ ] Monitor application logs
- [ ] Check performance metrics
- [ ] Verify no error spikes
- [ ] Update documentation
- [ ] Notify stakeholders
- [ ] Keep rollback plan ready

## Monitoring and Health Checks

### Health Check Endpoint

**Simple Health Check**:
```bash
curl http://localhost:8080/todos
```

**Expected Response**: `[]` or list of todos

### Application Monitoring

**View Logs**:
```bash
# Systemd service
sudo journalctl -u todo-app -f

# Docker container
docker logs -f todo-app

# Kubernetes
kubectl logs -f deployment/todo-app
```

**Resource Monitoring**:
```bash
# System resources
top
htop

# Docker stats
docker stats todo-app

# Kubernetes resources
kubectl top pods
```

## Rollback Procedures

### JAR Deployment Rollback

```bash
# Stop current version
sudo systemctl stop todo-app

# Restore previous JAR
sudo cp /opt/todo-app/backup/TO-DOApp-previous.jar /opt/todo-app/TO-DOApp-0.0.1-SNAPSHOT.jar

# Start service
sudo systemctl start todo-app
```

### Docker Rollback

```bash
# Stop current container
docker stop todo-app

# Remove current container
docker rm todo-app

# Run previous version
docker run -d --name todo-app -p 8080:8080 todo-app:previous-tag
```

### Kubernetes Rollback

```bash
# Rollback to previous revision
kubectl rollout undo deployment/todo-app

# Rollback to specific revision
kubectl rollout undo deployment/todo-app --to-revision=2

# Check rollout status
kubectl rollout status deployment/todo-app
```

## Security Considerations

### Production Security

1. **Use HTTPS**: Configure SSL/TLS certificates
2. **Firewall Rules**: Restrict access to necessary ports
3. **Environment Variables**: Never commit secrets
4. **User Permissions**: Run as non-root user
5. **Regular Updates**: Keep dependencies updated

### Secure Configuration

```properties
# application-prod.properties
server.port=8080
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${SSL_PASSWORD}
server.ssl.key-store-type=PKCS12
```

## Related Documentation

- [Configuration Guide](07-configuration.md)
- [Installation Guide](06-installation-guide.md)
- [Security](10-security.md)
- [Troubleshooting](09-troubleshooting.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
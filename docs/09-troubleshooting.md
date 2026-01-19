# Troubleshooting Guide

## Overview

This guide helps you diagnose and resolve common issues encountered when developing, deploying, or running the To-Do List Application.

## Quick Diagnostic Steps

```mermaid
graph TD
    A[Issue Detected] --> B{Application Starting?}
    B -->|No| C[Check Startup Errors]
    B -->|Yes| D{API Responding?}
    
    C --> E[Port Conflict?]
    C --> F[Java Version?]
    C --> G[Dependencies?]
    
    D -->|No| H[Check Logs]
    D -->|Yes| I{Correct Response?}
    
    I -->|No| J[Check Business Logic]
    I -->|Yes| K[Performance Issue?]
    
    style A fill:#ff9800
    style B fill:#2196f3
    style D fill:#2196f3
    style I fill:#2196f3
    style K fill:#4caf50
```

## Common Issues and Solutions

### 1. Application Won't Start

#### Issue: Port Already in Use

**Error Message**:
```
***************************
APPLICATION FAILED TO START
***************************

Description:
Web server failed to start. Port 8080 was already in use.

Action:
Identify and stop the process that's listening on port 8080 or configure this application to listen on another port.
```

**Solution 1: Change Port**

Edit `application.properties`:
```properties
server.port=8081
```

Or use command line:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

**Solution 2: Kill Process Using Port**

**Windows**:
```cmd
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

**macOS/Linux**:
```bash
# Find process using port 8080
lsof -i :8080

# Kill process (replace PID with actual process ID)
kill -9 <PID>

# Or use one-liner
kill -9 $(lsof -t -i:8080)
```

#### Issue: Java Version Mismatch

**Error Message**:
```
Error: LinkageError occurred while loading main class
java.lang.UnsupportedClassVersionError: ... has been compiled by a more recent version of the Java Runtime
```

**Diagnosis**:
```bash
# Check Java version
java -version

# Check JAVA_HOME
echo $JAVA_HOME  # macOS/Linux
echo %JAVA_HOME% # Windows
```

**Solution**:

1. Install Java 21 or higher
2. Set JAVA_HOME correctly:

**Windows**:
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%
```

**macOS/Linux**:
```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH=$JAVA_HOME/bin:$PATH
```

3. Verify:
```bash
java -version
# Should show version 21 or higher
```

#### Issue: Maven Build Fails

**Error Message**:
```
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.13.0:compile
```

**Solution 1: Clean Build**:
```bash
./mvnw clean install -U
```

**Solution 2: Clear Maven Cache**:
```bash
# Delete .m2 repository cache
rm -rf ~/.m2/repository  # macOS/Linux
rmdir /s %USERPROFILE%\.m2\repository  # Windows

# Rebuild
./mvnw clean install
```

**Solution 3: Check Internet Connection**:
```bash
# Test Maven repository access
curl -I https://repo.maven.apache.org/maven2/
```

### 2. Lombok Issues

#### Issue: Getters/Setters Not Found

**Error Message**:
```
Cannot resolve method 'getTodoId()'
Cannot resolve method 'setName(String)'
```

**Solution for IntelliJ IDEA**:

1. Install Lombok Plugin:
   - Go to **File → Settings → Plugins**
   - Search for "Lombok"
   - Install and restart

2. Enable Annotation Processing:
   - Go to **File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors**
   - Check **Enable annotation processing**
   - Click **Apply**

3. Rebuild Project:
   - **Build → Rebuild Project**

**Solution for Eclipse**:

1. Download lombok.jar from [projectlombok.org](https://projectlombok.org/download)
2. Run: `java -jar lombok.jar`
3. Select Eclipse installation
4. Click **Install/Update**
5. Restart Eclipse

**Solution for VS Code**:

1. Install "Lombok Annotations Support" extension
2. Reload VS Code
3. Rebuild project

### 3. API Issues

#### Issue: 404 Not Found

**Error Response**:
```json
{
  "timestamp": "2026-01-14T14:30:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "path": "/todo"
}
```

**Common Causes**:

1. **Wrong URL**: Check endpoint spelling
   - Correct: `/todos` (plural)
   - Wrong: `/todo` (singular)

2. **Wrong HTTP Method**:
   - Use GET for `/todos`
   - Use POST for `/Todo`

3. **Context Path**: Check if context path is configured
   ```properties
   # If this is set
   server.servlet.context-path=/api
   # Then use: http://localhost:8080/api/todos
   ```

**Verification**:
```bash
# List all endpoints
curl http://localhost:8080/actuator/mappings

# Or check application logs for mapped endpoints
```

#### Issue: 400 Bad Request

**Error Response**:
```json
{
  "timestamp": "2026-01-14T14:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "JSON parse error"
}
```

**Common Causes**:

1. **Invalid JSON**:
```bash
# Wrong - missing quotes
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{todoId: 1, name: Test}'

# Correct
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Test", "todoDoneStatus": false}'
```

2. **Missing Content-Type Header**:
```bash
# Add Content-Type header
-H "Content-Type: application/json"
```

3. **Wrong Field Names**:
```json
{
  "todoId": 1,
  "name": "Task",
  "todoDoneStatus": false  // Correct field name
}
```

#### Issue: Empty Response

**Symptom**: API returns `[]` when data should exist

**Diagnosis**:
```bash
# Check if todos exist
curl http://localhost:8080/todos

# Try to add a todo
curl -X POST http://localhost:8080/Todo \
  -H "Content-Type: application/json" \
  -d '{"todoId": 1, "name": "Test", "todoDoneStatus": false}'

# Check again
curl http://localhost:8080/todos
```

**Cause**: In-memory storage - data lost on restart

**Solution**: This is expected behavior. Data is stored in memory and cleared when application restarts.

### 4. Performance Issues

#### Issue: Slow Response Times

**Diagnosis**:
```bash
# Measure response time
time curl http://localhost:8080/todos

# Check with verbose output
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/todos
```

**curl-format.txt**:
```
time_namelookup:  %{time_namelookup}\n
time_connect:  %{time_connect}\n
time_starttransfer:  %{time_starttransfer}\n
time_total:  %{time_total}\n
```

**Common Causes**:

1. **Insufficient Memory**:
```bash
# Check memory usage
free -h  # Linux
top      # macOS/Linux
```

**Solution**: Increase heap size:
```bash
java -Xms512m -Xmx1024m -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

2. **Too Many Todos**: Large list causing slow filtering

**Solution**: Implement pagination (future enhancement)

#### Issue: High CPU Usage

**Diagnosis**:
```bash
# Check CPU usage
top
htop

# For Java process
jps  # Get process ID
jstack <PID>  # Thread dump
```

**Solution**: Check for infinite loops or inefficient algorithms in service layer

### 5. Deployment Issues

#### Issue: Docker Container Won't Start

**Error**:
```
Error response from daemon: driver failed programming external connectivity
```

**Solution 1: Port Conflict**:
```bash
# Use different port
docker run -p 8081:8080 todo-app:latest
```

**Solution 2: Remove Conflicting Container**:
```bash
# List containers
docker ps -a

# Remove container
docker rm -f <container-id>
```

#### Issue: Systemd Service Fails

**Check Status**:
```bash
sudo systemctl status todo-app
```

**View Logs**:
```bash
sudo journalctl -u todo-app -n 50 --no-pager
```

**Common Issues**:

1. **Wrong Java Path**:
```bash
# Find Java location
which java

# Update service file with correct path
sudo nano /etc/systemd/system/todo-app.service
```

2. **Permission Issues**:
```bash
# Check file permissions
ls -l /opt/todo-app/

# Fix permissions
sudo chown -R todoapp:todoapp /opt/todo-app
```

3. **Missing JAR File**:
```bash
# Verify JAR exists
ls -l /opt/todo-app/TO-DOApp-0.0.1-SNAPSHOT.jar
```

### 6. Connection Issues

#### Issue: Connection Refused

**Error**:
```
curl: (7) Failed to connect to localhost port 8080: Connection refused
```

**Diagnosis**:
```bash
# Check if application is running
ps aux | grep java

# Check if port is listening
netstat -tuln | grep 8080  # Linux
lsof -i :8080              # macOS
```

**Solutions**:

1. **Application Not Running**: Start the application
2. **Firewall Blocking**: Configure firewall
3. **Wrong Host**: Use correct hostname/IP

#### Issue: Timeout

**Error**:
```
curl: (28) Operation timed out after 30000 milliseconds
```

**Solutions**:

1. **Increase Timeout**:
```bash
curl --max-time 60 http://localhost:8080/todos
```

2. **Check Network**:
```bash
ping localhost
telnet localhost 8080
```

3. **Check Application Logs**: Look for slow operations

## Logging and Debugging

### Enable Debug Logging

**application.properties**:
```properties
# Enable debug logging
logging.level.root=DEBUG
logging.level.com.geekster.project.ToDo=TRACE

# Log HTTP requests
logging.level.org.springframework.web=DEBUG

# Log to file
logging.file.name=logs/debug.log
```

### View Application Logs

**Console Output**:
```bash
# Maven run
./mvnw spring-boot:run

# JAR execution
java -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

**File Logs**:
```bash
# Tail log file
tail -f logs/todo-app.log

# Search logs
grep "ERROR" logs/todo-app.log
```

**Docker Logs**:
```bash
# View logs
docker logs todo-app

# Follow logs
docker logs -f todo-app

# Last 100 lines
docker logs --tail 100 todo-app
```

**Systemd Logs**:
```bash
# View logs
sudo journalctl -u todo-app

# Follow logs
sudo journalctl -u todo-app -f

# Since specific time
sudo journalctl -u todo-app --since "1 hour ago"
```

### Thread Dump

**Generate Thread Dump**:
```bash
# Find Java process ID
jps

# Generate thread dump
jstack <PID> > thread-dump.txt

# Or use kill signal (Linux/macOS)
kill -3 <PID>
```

### Heap Dump

**Generate Heap Dump**:
```bash
# Generate heap dump
jmap -dump:format=b,file=heap-dump.hprof <PID>

# Or enable on OutOfMemoryError
java -XX:+HeapDumpOnOutOfMemoryError \
     -XX:HeapDumpPath=/tmp/heap-dump.hprof \
     -jar target/TO-DOApp-0.0.1-SNAPSHOT.jar
```

## Error Messages Reference

### Common Error Messages

| Error | Cause | Solution |
|-------|-------|----------|
| `Port 8080 was already in use` | Port conflict | Change port or kill process |
| `UnsupportedClassVersionError` | Wrong Java version | Install Java 21+ |
| `ClassNotFoundException` | Missing dependency | Run `mvn clean install` |
| `NoSuchMethodError` | Version conflict | Clean Maven cache |
| `Cannot resolve method` | Lombok not working | Enable annotation processing |
| `Connection refused` | App not running | Start application |
| `404 Not Found` | Wrong endpoint | Check URL spelling |
| `400 Bad Request` | Invalid JSON | Validate JSON format |

## Diagnostic Commands

### System Information

```bash
# Java version
java -version

# Maven version
mvn -version

# Check running Java processes
jps -l

# Check port usage
netstat -tuln | grep 8080  # Linux
lsof -i :8080              # macOS
netstat -ano | findstr 8080 # Windows
```

### Application Health

```bash
# Test API
curl http://localhost:8080/todos

# Check response time
time curl http://localhost:8080/todos

# Test with verbose output
curl -v http://localhost:8080/todos
```

### Resource Usage

```bash
# Memory usage
free -h

# CPU usage
top
htop

# Disk usage
df -h

# Java process memory
jstat -gc <PID>
```

## Getting Help

### Before Asking for Help

1. **Check Logs**: Review application logs for error messages
2. **Search Documentation**: Check this troubleshooting guide
3. **Verify Configuration**: Ensure correct configuration
4. **Test Locally**: Try to reproduce the issue locally
5. **Gather Information**: Collect error messages, logs, and system info

### Information to Provide

When reporting an issue, include:

- **Error Message**: Complete error message and stack trace
- **Environment**: OS, Java version, Maven version
- **Configuration**: Relevant configuration files
- **Steps to Reproduce**: Detailed steps to reproduce the issue
- **Expected vs Actual**: What you expected vs what happened
- **Logs**: Relevant log excerpts

### Support Channels

1. **GitHub Issues**: [Report bugs and issues](https://github.com/yourusername/todo-app/issues)
2. **Email**: [Amit Ashok Swain](mailto:business.amitswain@gmail.com)
3. **Documentation**: Review all documentation files

## Prevention Best Practices

### Development

- ✅ Use version control (Git)
- ✅ Write tests before deploying
- ✅ Keep dependencies updated
- ✅ Follow coding standards
- ✅ Review code before committing

### Deployment

- ✅ Test in staging environment first
- ✅ Use configuration profiles
- ✅ Monitor application logs
- ✅ Have rollback plan ready
- ✅ Document deployment steps

### Operations

- ✅ Set up monitoring and alerts
- ✅ Regular backups (when using database)
- ✅ Keep logs for analysis
- ✅ Monitor resource usage
- ✅ Plan for scaling

## Related Documentation

- [Installation Guide](06-installation-guide.md)
- [Configuration](07-configuration.md)
- [Deployment](08-deployment.md)
- [API Reference](03-api-reference.md)

---

**Last Updated**: 2026-01-14  
**Document Version**: 1.0
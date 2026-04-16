# Stage 1: Build
FROM registry.access.redhat.com/ubi9/openjdk-21:1.20 AS builder

# Set working directory
USER 0
WORKDIR /app

# Copy pom.xml first for better caching
COPY --chown=185:0 pom.xml .

# Copy source code
COPY --chown=185:0 src ./src

# Build the application using Maven (already installed in the base image)
RUN mvn clean package -DskipTests && \
    chmod -R g+rwX /app

# Stage 2: Runtime
FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.20

# Set working directory
WORKDIR /deployments

# Copy the built artifact from builder stage
COPY --from=builder --chown=185:0 /app/target/*.jar app.jar

# Switch to non-root user
USER 185

# Expose port
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "app.jar"]
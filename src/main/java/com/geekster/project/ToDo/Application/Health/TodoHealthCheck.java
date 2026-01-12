package com.geekster.project.ToDo.Application.Health;

import com.geekster.project.ToDo.Application.Service.TodoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

/**
 * Custom Health Check for Todo Application.
 * 
 * Quarkus provides SmallRye Health for health checks:
 * - @Liveness: Indicates if the application is running
 * - @Readiness: Indicates if the application is ready to serve requests
 * 
 * Health endpoints:
 * - /health - Overall health status
 * - /health/live - Liveness probe
 * - /health/ready - Readiness probe
 */
@Liveness
@ApplicationScoped
public class TodoHealthCheck implements HealthCheck {

    @Inject
    TodoService todoService;

    @Override
    public HealthCheckResponse call() {
        try {
            // Check if the service is accessible
            todoService.getAllTodos();
            return HealthCheckResponse.up("Todo Service is healthy");
        } catch (Exception e) {
            return HealthCheckResponse.down("Todo Service is not healthy: " + e.getMessage());
        }
    }
}

// Made with Bob

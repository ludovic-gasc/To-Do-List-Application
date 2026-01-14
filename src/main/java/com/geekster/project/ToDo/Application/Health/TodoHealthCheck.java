package com.geekster.project.ToDo.Application.Health;

import com.geekster.project.ToDo.Application.Service.TodoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

/**
 * Custom health check for the Todo application.
 * Provides liveness and readiness probes for Kubernetes/OpenShift deployments.
 * Replaces Spring Boot Actuator health endpoints.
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
            
            return HealthCheckResponse.up("Todo Application is running");
        } catch (Exception e) {
            return HealthCheckResponse.down("Todo Application is not available: " + e.getMessage());
        }
    }
}

// Made with Bob

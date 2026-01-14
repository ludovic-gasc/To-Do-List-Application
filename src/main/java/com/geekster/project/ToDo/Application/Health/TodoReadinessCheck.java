package com.geekster.project.ToDo.Application.Health;

import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/**
 * Readiness health check for the Todo application.
 * Indicates when the application is ready to accept traffic.
 * Replaces Spring Boot Actuator readiness probe.
 */
@Readiness
@ApplicationScoped
public class TodoReadinessCheck implements HealthCheck {

    @Inject
    TodoRepo todoRepo;

    @Override
    public HealthCheckResponse call() {
        try {
            // Check if the repository is accessible
            todoRepo.getMyTodos();
            
            return HealthCheckResponse.up("Todo Application is ready to accept requests");
        } catch (Exception e) {
            return HealthCheckResponse.down("Todo Application is not ready: " + e.getMessage());
        }
    }
}

// Made with Bob

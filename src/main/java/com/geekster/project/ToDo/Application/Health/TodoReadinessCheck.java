package com.geekster.project.ToDo.Application.Health;

import com.geekster.project.ToDo.Application.Repository.TodoRepo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/**
 * Readiness Health Check for Todo Application.
 * 
 * This check verifies that the application is ready to serve requests.
 * It checks if the repository is accessible and initialized.
 */
@Readiness
@ApplicationScoped
public class TodoReadinessCheck implements HealthCheck {

    @Inject
    TodoRepo todoRepo;

    @Override
    public HealthCheckResponse call() {
        try {
            // Check if repository is accessible
            if (todoRepo.getMyTodos() != null) {
                return HealthCheckResponse.up("Todo Repository is ready");
            } else {
                return HealthCheckResponse.down("Todo Repository is not initialized");
            }
        } catch (Exception e) {
            return HealthCheckResponse.down("Todo Repository check failed: " + e.getMessage());
        }
    }
}

// Made with Bob

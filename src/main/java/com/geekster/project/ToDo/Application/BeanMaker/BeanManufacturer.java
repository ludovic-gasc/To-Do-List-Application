package com.geekster.project.ToDo.Application.BeanMaker;

import com.geekster.project.ToDo.Application.Entity.Todo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import java.util.ArrayList;
import java.util.List;

/**
 * Bean producer class for creating CDI beans.
 * Migrated from Spring @Configuration to Quarkus CDI @ApplicationScoped.
 * Uses CDI @Produces instead of Spring @Bean.
 */
@ApplicationScoped
public class BeanManufacturer {

    /**
     * Produces a singleton List of Todo items for the application.
     * This list is injected into TodoRepo.
     * @return Empty ArrayList of Todo items
     */
    @Produces
    @ApplicationScoped
    public List<Todo> getTodos() {
        return new ArrayList<>();
    }
}

// Made with Bob

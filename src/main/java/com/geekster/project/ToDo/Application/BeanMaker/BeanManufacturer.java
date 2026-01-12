package com.geekster.project.ToDo.Application.BeanMaker;

import com.geekster.project.ToDo.Application.Entity.Todo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import java.util.ArrayList;
import java.util.List;

/**
 * CDI Bean Producer class.
 * 
 * Migration Notes:
 * - @Configuration replaced with @ApplicationScoped
 * - @Bean replaced with @Produces (CDI producer method)
 * - In Quarkus, @Produces methods create beans that can be injected
 * - The @ApplicationScoped on the class makes it a CDI bean
 * - Producer methods are automatically discovered by Quarkus Arc
 */
@ApplicationScoped
public class BeanManufacturer {

    @Produces
    @ApplicationScoped
    public List<Todo> getTodos() {
        return new ArrayList<>();
    }
}

// Made with Bob

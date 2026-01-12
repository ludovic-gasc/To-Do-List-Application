package com.geekster.project.ToDo.Application;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;

/**
 * Main application class for Quarkus Todo Application.
 * 
 * Note: In Quarkus, there's no need for @SpringBootApplication annotation.
 * Quarkus automatically scans and registers beans, REST endpoints, and other components.
 * 
 * The @QuarkusMain annotation is optional and only needed if you want to customize
 * the application startup behavior. For most applications, you can simply run
 * the application without any main class annotation.
 */
@QuarkusMain
public class ToDoAppApplication implements QuarkusApplication {

    public static void main(String... args) {
        Quarkus.run(ToDoAppApplication.class, args);
    }

    @Override
    public int run(String... args) throws Exception {
        System.out.println("Todo Application started successfully!");
        Quarkus.waitForExit();
        return 0;
    }
}

// Made with Bob

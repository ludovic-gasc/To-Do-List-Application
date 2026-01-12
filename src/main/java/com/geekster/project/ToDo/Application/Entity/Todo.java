package com.geekster.project.ToDo.Application.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Todo entity class.
 * 
 * Migration Notes:
 * - Lombok annotations work the same in Quarkus as in Spring Boot
 * - No changes needed for basic POJO entities
 * - If using JPA/Hibernate, would add @Entity annotation
 * - For Panache entities, would extend PanacheEntity or PanacheEntityBase
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Todo {

    private Integer todoId;
    private String name;
    private boolean todoDoneStatus;

}

// Made with Bob

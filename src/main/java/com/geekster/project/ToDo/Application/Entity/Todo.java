package com.geekster.project.ToDo.Application.Entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Represents a to-do item")
public class Todo {

    @Schema(description = "Unique identifier of the todo", example = "1")
    private Integer todoId;

    @Schema(description = "Title or description of the todo", example = "Buy groceries")
    private String name;

    @Schema(description = "Completion status: true if done, false if pending", example = "false")
    private boolean isTodoDoneStatus;
}

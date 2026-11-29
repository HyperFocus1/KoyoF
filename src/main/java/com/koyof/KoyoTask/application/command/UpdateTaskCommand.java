package com.koyof.KoyoTask.application.command;

import com.koyof.KoyoTask.domain.model.Task;
import com.koyof.KoyoTask.domain.model.TaskPriority;
import jakarta.validation.constraints.*;

public record UpdateTaskCommand(
        @NotNull @Positive Long taskId,
        @NotBlank @Size(max = Task.MAX_TITLE) String title,
        @Size(max = Task.MAX_DESCRIPTION) String description,
        TaskPriority priority) {}

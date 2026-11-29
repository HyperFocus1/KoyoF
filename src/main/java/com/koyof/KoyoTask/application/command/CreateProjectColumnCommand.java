package com.koyof.KoyoTask.application.command;

import com.koyof.KoyoTask.domain.model.ProjectColumn;
import jakarta.validation.constraints.*;

public record CreateProjectColumnCommand(
        @NotNull @Positive Long projectId,
        @NotBlank @Size(max = ProjectColumn.MAX_NAME) String name,
        @Size(max = 7) String color) {}

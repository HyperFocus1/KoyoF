package com.koyof.KoyoTask.application.command;

import com.koyof.KoyoTask.domain.model.Project;
import jakarta.validation.constraints.*;

public record UpdateProjectCommand(
        @NotNull @Positive Long projectId,
        @NotBlank @Size(max = Project.MAX_TITLE) String title,
        @NotBlank @Size(min = Project.MIN_DESCRIPTION, max = Project.MAX_DESCRIPTION) String description) {}

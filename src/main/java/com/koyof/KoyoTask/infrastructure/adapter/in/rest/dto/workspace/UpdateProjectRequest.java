package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace;

import com.koyof.KoyoTask.domain.model.Project;
import jakarta.validation.constraints.*;

public record UpdateProjectRequest(
        @NotBlank @Size(max = Project.MAX_TITLE) String title,
        @NotBlank @Size(min = Project.MIN_DESCRIPTION, max = Project.MAX_DESCRIPTION) String description) {}

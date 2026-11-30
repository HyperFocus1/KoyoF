package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace;

import com.koyof.KoyoTask.domain.model.ProjectColumn;
import jakarta.validation.constraints.*;

public record ProjectColumnRequest(
        @NotBlank @Size(max = ProjectColumn.MAX_NAME) String name,
        @Size(max = 7) String color) {
    public ProjectColumn toDomain(Long projectId) {
        return ProjectColumn.builder().projectId(projectId).name(name).color(color).build();
    }
}

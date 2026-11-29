package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.domain.model.Project;
import jakarta.validation.constraints.*;

public record CreateProjectRequest(
        @NotNull @Positive Long userId,
        @NotBlank @Size(max = Project.MAX_TITLE) String title,
        @NotBlank @Size(min = Project.MIN_DESCRIPTION, max = Project.MAX_DESCRIPTION) String description) {
    public Project toDomain() {
        return Project.builder().userId(userId).title(title).description(description).build();
    }
}

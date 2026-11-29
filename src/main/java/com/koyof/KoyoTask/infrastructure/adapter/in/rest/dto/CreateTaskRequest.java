package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.domain.model.Task;
import com.koyof.KoyoTask.domain.model.TaskPriority;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTaskRequest(
        @NotNull @Positive Long projectId,
        @NotNull @Positive Long columnId,
        @NotNull @Positive Long userId,
        String title,
        String description,
        TaskPriority priority) {
    public Task toDomain() {
        return Task.builder().projectId(projectId).columnId(columnId).userId(userId)
                .title(title).description(description).priority(priority).build();
    }
}

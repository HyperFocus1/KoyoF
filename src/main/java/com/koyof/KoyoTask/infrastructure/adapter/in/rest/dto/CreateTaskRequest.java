package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.CreateTaskCommand;
import com.koyof.KoyoTask.domain.model.TaskPriority;

public record CreateTaskRequest(
        Long projectId,
        Long columnId,
        Long userId,
        String title,
        String description,
        TaskPriority priority) {
    public CreateTaskCommand toCommand() {
        return new CreateTaskCommand(projectId, columnId, userId, title, description, priority);
    }
}

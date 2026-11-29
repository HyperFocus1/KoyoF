package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.UpdateTaskCommand;
import com.koyof.KoyoTask.domain.model.TaskPriority;

public record UpdateTaskRequest(
        String title,
        String description,
        TaskPriority priority) {
    public UpdateTaskCommand toCommand(Long taskId) {
        return new UpdateTaskCommand(taskId, title, description, priority);
    }
}

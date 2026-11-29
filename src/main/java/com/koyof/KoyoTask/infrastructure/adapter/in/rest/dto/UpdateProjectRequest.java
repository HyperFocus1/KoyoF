package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.UpdateProjectCommand;

public record UpdateProjectRequest(
        String title,
        String description) {
    public UpdateProjectCommand toCommand(Long projectId) {
        return new UpdateProjectCommand(projectId, title, description);
    }
}

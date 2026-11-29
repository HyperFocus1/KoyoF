package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.CreateProjectColumnCommand;
import com.koyof.KoyoTask.application.command.UpdateProjectColumnCommand;

public record ProjectColumnRequest(
        String name,
        String color) {
    public CreateProjectColumnCommand toCreateCommand(Long projectId) {
        return new CreateProjectColumnCommand(projectId, name, color);
    }

    public UpdateProjectColumnCommand toUpdateCommand(Long projectId, Long columnId) {
        return new UpdateProjectColumnCommand(projectId, columnId, name, color);
    }
}

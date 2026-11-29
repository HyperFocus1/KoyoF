package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.CreateProjectCommand;

public record CreateProjectRequest(
        Long userId,
        String title,
        String description) {
    public CreateProjectCommand toCommand() {
        return new CreateProjectCommand(userId, title, description);
    }
}

package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.MoveProjectColumnCommand;

public record MoveProjectColumnRequest(
        Integer positionOrder) {
    public MoveProjectColumnCommand toCommand(Long projectId, Long columnId) {
        return new MoveProjectColumnCommand(projectId, columnId, positionOrder);
    }
}

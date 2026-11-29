package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import com.koyof.KoyoTask.application.command.MoveTaskCommand;

public record MoveTaskRequest(
        Long columnId,
        Integer positionOrder) {
    public MoveTaskCommand toCommand(Long taskId) {
        return new MoveTaskCommand(taskId, columnId, positionOrder);
    }
}

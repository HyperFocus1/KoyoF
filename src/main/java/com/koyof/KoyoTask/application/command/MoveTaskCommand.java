package com.koyof.KoyoTask.application.command;

import jakarta.validation.constraints.*;

public record MoveTaskCommand(
        @NotNull @Positive Long taskId,
        @NotNull @Positive Long columnId,
        @NotNull @PositiveOrZero Integer positionOrder) {}

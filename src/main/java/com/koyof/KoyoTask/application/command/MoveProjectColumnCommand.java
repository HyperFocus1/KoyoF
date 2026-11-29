package com.koyof.KoyoTask.application.command;

import jakarta.validation.constraints.*;

public record MoveProjectColumnCommand(
        @NotNull @Positive Long projectId,
        @NotNull @Positive Long columnId,
        @NotNull @PositiveOrZero Integer positionOrder) {}

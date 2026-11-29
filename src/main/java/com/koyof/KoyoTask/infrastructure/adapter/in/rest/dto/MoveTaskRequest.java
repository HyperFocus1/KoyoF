package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.*;

public record MoveTaskRequest(
        @NotNull @Positive Long columnId,
        @NotNull @PositiveOrZero Integer positionOrder) {}

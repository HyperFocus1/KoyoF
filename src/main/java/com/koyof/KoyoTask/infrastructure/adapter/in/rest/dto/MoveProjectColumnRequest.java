package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.*;

public record MoveProjectColumnRequest(
        @NotNull @PositiveOrZero Integer positionOrder) {}

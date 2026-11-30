package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace;

import com.koyof.KoyoTask.domain.model.TaskStatus;
import jakarta.validation.constraints.*;

public record MoveTaskRequest(
        @NotNull @Positive Long columnId,
        @NotNull @PositiveOrZero Integer positionOrder,
        TaskStatus status) {}

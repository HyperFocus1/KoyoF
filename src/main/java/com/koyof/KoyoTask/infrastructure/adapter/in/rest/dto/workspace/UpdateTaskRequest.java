package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace;

import com.koyof.KoyoTask.domain.model.TaskPriority;

public record UpdateTaskRequest(
        String title,
        String description,
        TaskPriority priority) {}

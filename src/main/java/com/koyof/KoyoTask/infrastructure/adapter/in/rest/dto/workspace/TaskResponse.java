package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace;
import com.koyof.KoyoTask.domain.model.*;
import java.time.LocalDateTime;

public record TaskResponse(Long id, Long projectId, Long columnId, Long userId, String code,
        String title, String description, TaskStatus status, TaskPriority priority,
        Double positionY, LocalDateTime createdAt, LocalDateTime completedAt) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getProjectId(), task.getColumnId(), task.getUserId(),
                task.getCode(), task.getTitle(), task.getDescription(), task.getStatus(),
                task.getPriority(), task.getPositionY(), task.getCreatedAt(), task.getCompletedAt());
    }
}

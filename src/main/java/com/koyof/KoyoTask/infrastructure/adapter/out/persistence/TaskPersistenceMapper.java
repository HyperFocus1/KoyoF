package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.domain.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskPersistenceMapper {
    public Task toDomain(TaskJpaEntity entity) {
        return Task.builder().id(entity.getId())
                .projectId(entity.getProject().getId())
                .columnId(entity.getColumn().getId())
                .userId(entity.getUser().getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .code(entity.getCode())
                .priority(entity.getPriority())
                .positionY(entity.getPositionY())
                .createdAt(entity.getCreatedAt())
                .completedAt(entity.getCompletedAt())
                .build();
    }
    public TaskJpaEntity toJpaEntity(Task model) {
        return TaskJpaEntity.builder().id(model.getId())
                .title(model.getTitle())
                .description(model.getDescription())
                .status(model.getStatus())
                .code(model.getCode())
                .priority(model.getPriority())
                .positionY(model.getPositionY())
                .createdAt(model.getCreatedAt())
                .completedAt(model.getCompletedAt())
                .build();
    }
}

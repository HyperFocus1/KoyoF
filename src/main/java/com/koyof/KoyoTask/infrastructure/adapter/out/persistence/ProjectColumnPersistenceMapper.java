package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import org.springframework.stereotype.Component;

@Component
public class ProjectColumnPersistenceMapper {
    public ProjectColumn toDomain(ProjectColumnJpaEntity entity) {
        return ProjectColumn.builder().id(entity.getId())
                .projectId(entity.getProject().getId())
                .name(entity.getName())
                .color(entity.getColor())
                .positionY(entity.getPositionY())
                .build();
    }
    public ProjectColumnJpaEntity toJpaEntity(ProjectColumn model) {
        return ProjectColumnJpaEntity.builder().id(model.getId())
                .name(model.getName())
                .color(model.getColor())
                .positionY(model.getPositionY())
                .build();
    }
}

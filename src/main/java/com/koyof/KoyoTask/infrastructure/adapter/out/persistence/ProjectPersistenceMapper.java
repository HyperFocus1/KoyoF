package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.domain.model.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectPersistenceMapper {
    public Project toDomain(ProjectJpaEntity entity) {
        return Project.builder().id(entity.getId())
                .userId(entity.getUser().getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .build();
    }
    public ProjectJpaEntity toJpaEntity(Project model) {
        return ProjectJpaEntity.builder().id(model.getId())
                .title(model.getTitle())
                .description(model.getDescription())
                .build();
    }
}

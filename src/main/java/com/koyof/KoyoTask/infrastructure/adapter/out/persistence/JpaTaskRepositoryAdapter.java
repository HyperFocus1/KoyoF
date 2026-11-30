package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.application.port.out.TaskRepositoryPort;
import com.koyof.KoyoTask.domain.model.Task;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
import jakarta.persistence.EntityManager;

@Repository
@RequiredArgsConstructor
public class JpaTaskRepositoryAdapter implements TaskRepositoryPort {
    private final SpringDataTaskRepository repository;
    private final TaskPersistenceMapper mapper;
    private final EntityManager entityManager;

    @Override
    public Task save(Task model) {
        TaskJpaEntity entity = mapper.toJpaEntity(model);
        entity.setUser(entityManager.getReference(UserJpaEntity.class, model.getUserId()));
        entity.setProject(entityManager.getReference(ProjectJpaEntity.class, model.getProjectId()));
        entity.setColumn(entityManager.getReference(ProjectColumnJpaEntity.class, model.getColumnId()));
        return mapper.toDomain(repository.save(entity));
    }
    @Override
    public Optional<Task> findById(Long id) { return repository.findById(id).map(mapper::toDomain); }
    @Override public List<Task> findByProjectId(Long projectId) { return repository.findByProject_IdOrderByColumn_PositionXAscPositionYAscIdAsc(projectId).stream().map(mapper::toDomain).toList(); }
    @Override public List<Task> findByColumnId(Long columnId) { return repository.findByColumn_IdOrderByPositionYAscIdAsc(columnId).stream().map(mapper::toDomain).toList(); }
    @Override public boolean existsByProjectId(Long projectId) { return repository.existsByProject_Id(projectId); }
    @Override public boolean existsByColumnId(Long columnId) { return repository.existsByColumn_Id(columnId); }
    @Override public void deleteById(Long taskId) { repository.deleteById(taskId); }
}

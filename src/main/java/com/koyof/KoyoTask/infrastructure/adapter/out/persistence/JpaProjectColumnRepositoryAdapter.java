package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.application.port.out.ProjectColumnRepositoryPort;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
import jakarta.persistence.EntityManager;

@Repository
@RequiredArgsConstructor
public class JpaProjectColumnRepositoryAdapter implements ProjectColumnRepositoryPort {
    private final SpringDataProjectColumnRepository repository;
    private final ProjectColumnPersistenceMapper mapper;
    private final EntityManager entityManager;

    @Override
    public ProjectColumn save(ProjectColumn model) {
        ProjectColumnJpaEntity entity = mapper.toJpaEntity(model);
        entity.setProject(entityManager.getReference(ProjectJpaEntity.class, model.getProjectId()));
        return mapper.toDomain(repository.save(entity));
    }
    @Override
    public Optional<ProjectColumn> findById(Long id) { return repository.findById(id).map(mapper::toDomain); }
    @Override public List<ProjectColumn> findByProjectId(Long projectId) { return repository.findByProject_IdOrderByPositionXAscIdAsc(projectId).stream().map(mapper::toDomain).toList(); }
    @Override public void deleteById(Long columnId) { repository.deleteById(columnId); }
    @Override public void deleteByProjectId(Long projectId) { repository.deleteByProject_Id(projectId); }
}

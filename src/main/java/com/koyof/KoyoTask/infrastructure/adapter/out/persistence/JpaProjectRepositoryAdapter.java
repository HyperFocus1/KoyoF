package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.application.port.out.ProjectRepositoryPort;
import com.koyof.KoyoTask.domain.model.Project;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
import jakarta.persistence.EntityManager;

@Repository
@RequiredArgsConstructor
public class JpaProjectRepositoryAdapter implements ProjectRepositoryPort {
    private final SpringDataProjectRepository repository;
    private final ProjectPersistenceMapper mapper;
    private final EntityManager entityManager;

    @Override
    public Project save(Project model) {
        ProjectJpaEntity entity = mapper.toJpaEntity(model);
        entity.setUser(entityManager.getReference(UserJpaEntity.class, model.getUserId()));
        return mapper.toDomain(repository.save(entity));
    }
    @Override
    public Optional<Project> findById(Long id) { return repository.findById(id).map(mapper::toDomain); }
    @Override public List<Project> findByUserId(Long userId) { return repository.findByUser_IdOrderByIdAsc(userId).stream().map(mapper::toDomain).toList(); }
    @Override public boolean existsByUserId(Long userId) { return repository.existsByUser_Id(userId); }
    @Override public void deleteById(Long projectId) { repository.deleteById(projectId); }
}

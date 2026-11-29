package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SpringDataProjectColumnRepository extends JpaRepository<ProjectColumnJpaEntity, Long> {
    List<ProjectColumnJpaEntity> findByProject_IdOrderByPositionYAscIdAsc(Long projectId);
    void deleteByProject_Id(Long projectId);
}

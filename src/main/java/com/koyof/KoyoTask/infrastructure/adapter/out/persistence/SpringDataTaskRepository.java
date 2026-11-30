package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface SpringDataTaskRepository extends JpaRepository<TaskJpaEntity, Long> {
    List<TaskJpaEntity> findByProject_IdOrderByColumn_PositionYAscPositionYAscIdAsc(Long projectId);
    List<TaskJpaEntity> findByColumn_IdOrderByPositionYAscIdAsc(Long columnId);
    boolean existsByProject_Id(Long projectId);
    boolean existsByColumn_Id(Long columnId);
}

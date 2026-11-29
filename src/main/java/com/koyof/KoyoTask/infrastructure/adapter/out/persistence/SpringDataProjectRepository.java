package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SpringDataProjectRepository extends JpaRepository<ProjectJpaEntity, Long> {
    List<ProjectJpaEntity> findByUser_IdOrderByIdAsc(Long userId);
}

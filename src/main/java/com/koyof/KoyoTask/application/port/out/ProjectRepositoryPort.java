package com.koyof.KoyoTask.application.port.out;
import com.koyof.KoyoTask.domain.model.Project;
import java.util.Optional;
import java.util.List;

public interface ProjectRepositoryPort {
    Project save(Project project);
    Optional<Project> findById(Long projectId);
    List<Project> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    void deleteById(Long projectId);
}

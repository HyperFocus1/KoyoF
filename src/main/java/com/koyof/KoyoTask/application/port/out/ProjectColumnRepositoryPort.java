package com.koyof.KoyoTask.application.port.out;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import java.util.Optional;
import java.util.List;

public interface ProjectColumnRepositoryPort {
    ProjectColumn save(ProjectColumn column);
    Optional<ProjectColumn> findById(Long columnId);
    List<ProjectColumn> findByProjectId(Long projectId);
    void deleteById(Long columnId);
    void deleteByProjectId(Long projectId);
}

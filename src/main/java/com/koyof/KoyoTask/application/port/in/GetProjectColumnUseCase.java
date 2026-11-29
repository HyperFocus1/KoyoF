package com.koyof.KoyoTask.application.port.in;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import java.util.List;

public interface GetProjectColumnUseCase {
    ProjectColumn getById(Long projectId, Long columnId);
    List<ProjectColumn> findByProjectId(Long projectId);
}

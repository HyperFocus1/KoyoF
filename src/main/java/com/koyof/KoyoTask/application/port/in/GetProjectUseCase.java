package com.koyof.KoyoTask.application.port.in;
import com.koyof.KoyoTask.domain.model.Project;
import java.util.List;

public interface GetProjectUseCase {
    Project getById(Long projectId);
    List<Project> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}

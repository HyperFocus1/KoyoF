package com.koyof.KoyoTask.application.port.out;
import com.koyof.KoyoTask.domain.model.Task;
import java.util.Optional;
import java.util.List;

public interface TaskRepositoryPort {
    Task save(Task task);
    Optional<Task> findById(Long taskId);
    List<Task> findByProjectId(Long projectId);
    List<Task> findByColumnId(Long columnId);
    boolean existsByProjectId(Long projectId);
    boolean existsByColumnId(Long columnId);
    void deleteById(Long taskId);
}

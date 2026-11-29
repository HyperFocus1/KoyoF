package com.koyof.KoyoTask.application.port.in;
import com.koyof.KoyoTask.domain.model.Task;
import java.util.List;

public interface GetTaskUseCase {
    Task getById(Long taskId);
    List<Task> findByProjectId(Long projectId);
}

package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.Task;
import com.koyof.KoyoTask.domain.model.TaskPriority;

public interface UpdateTaskUseCase {
    Task update(Long taskId, String title, String description, TaskPriority priority);
}

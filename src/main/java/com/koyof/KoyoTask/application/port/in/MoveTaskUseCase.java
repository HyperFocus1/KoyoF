package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.Task;
import com.koyof.KoyoTask.domain.model.TaskStatus;

public interface MoveTaskUseCase {
    Task move(Long taskId, Long columnId, int positionOrder, TaskStatus status);
}

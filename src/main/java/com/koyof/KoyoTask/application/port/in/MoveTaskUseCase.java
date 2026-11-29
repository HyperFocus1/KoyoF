package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.Task;

public interface MoveTaskUseCase {
    Task move(Long taskId, Long columnId, int positionOrder);
}

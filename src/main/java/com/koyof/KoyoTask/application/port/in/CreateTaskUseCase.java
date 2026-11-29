package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.Task;

public interface CreateTaskUseCase {
    Task create(Task task);
}

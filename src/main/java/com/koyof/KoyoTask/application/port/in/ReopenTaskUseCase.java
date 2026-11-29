package com.koyof.KoyoTask.application.port.in;
import com.koyof.KoyoTask.domain.model.Task;

public interface ReopenTaskUseCase {
    Task reopen(Long taskId);
}

package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.UpdateTaskCommand;
import com.koyof.KoyoTask.domain.model.Task;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface UpdateTaskUseCase {
    Task update(@NotNull @Valid UpdateTaskCommand command);
}

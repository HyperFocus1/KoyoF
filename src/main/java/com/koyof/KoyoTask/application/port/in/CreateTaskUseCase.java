package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.CreateTaskCommand;
import com.koyof.KoyoTask.domain.model.Task;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CreateTaskUseCase {
    Task create(@NotNull @Valid CreateTaskCommand command);
}

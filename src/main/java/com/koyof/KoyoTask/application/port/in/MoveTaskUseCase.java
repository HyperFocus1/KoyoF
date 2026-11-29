package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.MoveTaskCommand;
import com.koyof.KoyoTask.domain.model.Task;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface MoveTaskUseCase {
    Task move(@NotNull @Valid MoveTaskCommand command);
}

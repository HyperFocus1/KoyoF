package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.MoveProjectColumnCommand;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface MoveProjectColumnUseCase {
    ProjectColumn move(@NotNull @Valid MoveProjectColumnCommand command);
}

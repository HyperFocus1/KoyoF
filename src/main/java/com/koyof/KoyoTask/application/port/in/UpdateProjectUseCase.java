package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.UpdateProjectCommand;
import com.koyof.KoyoTask.domain.model.Project;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface UpdateProjectUseCase {
    Project update(@NotNull @Valid UpdateProjectCommand command);
}

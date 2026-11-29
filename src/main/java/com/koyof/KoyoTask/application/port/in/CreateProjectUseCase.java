package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.CreateProjectCommand;
import com.koyof.KoyoTask.domain.model.Project;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CreateProjectUseCase {
    Project create(@NotNull @Valid CreateProjectCommand command);
}

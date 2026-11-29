package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.CreateProjectColumnCommand;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CreateProjectColumnUseCase {
    ProjectColumn create(@NotNull @Valid CreateProjectColumnCommand command);
}

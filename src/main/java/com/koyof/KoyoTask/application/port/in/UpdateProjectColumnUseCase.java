package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.UpdateProjectColumnCommand;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface UpdateProjectColumnUseCase {
    ProjectColumn update(@NotNull @Valid UpdateProjectColumnCommand command);
}

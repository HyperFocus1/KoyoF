package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.application.command.CreateUserCommand;
import com.koyof.KoyoTask.domain.model.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CreateUserUseCase {
    User create(@NotNull @Valid CreateUserCommand command);
}

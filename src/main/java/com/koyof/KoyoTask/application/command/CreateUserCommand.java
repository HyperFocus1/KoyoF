package com.koyof.KoyoTask.application.command;

import com.koyof.KoyoTask.domain.model.User;
import jakarta.validation.constraints.*;

public record CreateUserCommand(
        @NotBlank @Email @Size(max = User.MAX_EMAIL) String email,
        @NotBlank @Size(max = User.MAX_NAME) String name,
        @NotBlank @Size(max = User.MAX_NAME) String lastName) {}

package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth;

import com.koyof.KoyoTask.domain.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Email @Size(max = User.MAX_EMAIL) String email,
        @NotBlank @Size(max = 128) String password) {
}

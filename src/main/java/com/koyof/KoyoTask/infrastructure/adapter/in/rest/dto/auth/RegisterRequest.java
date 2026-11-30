package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.koyof.KoyoTask.domain.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = User.MAX_NAME) String name,
        @JsonProperty("last_name") @NotBlank @Size(max = User.MAX_NAME) String lastName,
        @NotBlank @Email @Size(max = User.MAX_EMAIL) String email,
        @NotBlank @Size(min = 15, max = 128) String password) {
}

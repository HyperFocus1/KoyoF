package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth;

import com.koyof.KoyoTask.infrastructure.security.UserPrincipal;

public record SessionUserResponse(Long id, String email, String name, String lastName) {
    public static SessionUserResponse from(UserPrincipal principal) {
        return new SessionUserResponse(
                principal.getId(), principal.getEmail(), principal.getName(), principal.getLastName());
    }
}

package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth;

import org.jspecify.annotations.Nullable;

public record SessionResponse(@Nullable SessionUserResponse user) {
    public static SessionResponse anonymous() {
        return new SessionResponse(null);
    }

    public static SessionResponse authenticated(SessionUserResponse user) {
        return new SessionResponse(user);
    }
}

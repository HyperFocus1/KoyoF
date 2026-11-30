package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth;

import org.jspecify.annotations.Nullable;

public record SessionResponse(@Nullable SessionUserResponse user, boolean hasProjectInitializer) {
    public static SessionResponse anonymous() {
        return new SessionResponse(null, false);
    }

    public static SessionResponse authenticated(SessionUserResponse user, boolean hasProjectInitializer) {
        return new SessionResponse(user, hasProjectInitializer);
    }
}

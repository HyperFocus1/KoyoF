package com.koyof.KoyoTask.application.port.in;
import com.koyof.KoyoTask.domain.model.User;

import java.util.Optional;

public interface GetUserUseCase {
    User getById(Long userId);
    Optional<User> getByEmail(String email);
}

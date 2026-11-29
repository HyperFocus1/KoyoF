package com.koyof.KoyoTask.application.port.in;
import com.koyof.KoyoTask.domain.model.User;

public interface GetUserUseCase {
    User getById(Long userId);
}

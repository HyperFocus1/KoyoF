package com.koyof.KoyoTask.application.port.out;
import com.koyof.KoyoTask.domain.model.User;
import java.util.Optional;

public interface UserRepositoryPort {
    User save(User user);
    Optional<User> findById(Long userId);
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
}

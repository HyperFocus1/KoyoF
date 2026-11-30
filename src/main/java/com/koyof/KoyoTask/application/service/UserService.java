package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.port.in.CreateUserUseCase;
import com.koyof.KoyoTask.application.port.in.GetUserUseCase;
import com.koyof.KoyoTask.application.port.out.UserRepositoryPort;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements CreateUserUseCase, GetUserUseCase {
    private final UserRepositoryPort users;

    @Override
    public User create(User user) {
        if (user == null) throw new IllegalArgumentException("El usuario es obligatorio");
        if (user.getId() != null) throw new IllegalArgumentException("Un usuario nuevo no puede tener ID");
        if (users.existsByEmail(user.getEmail())) throw new DomainConflictException("El correo ya está registrado");
        return users.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long userId) {
        return users.findById(userId).orElseThrow(() -> new ResourceNotFoundException("el usuario", userId));
    }

    @Override
    public Optional<User> getByEmail(String email) {
        return users.findByEmail(email);
    }
}

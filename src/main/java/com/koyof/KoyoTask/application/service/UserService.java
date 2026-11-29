package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.command.CreateUserCommand;
import com.koyof.KoyoTask.application.port.in.CreateUserUseCase;
import com.koyof.KoyoTask.application.port.in.GetUserUseCase;
import com.koyof.KoyoTask.application.port.out.UserRepositoryPort;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

@Service
@Validated
@RequiredArgsConstructor
@Transactional
public class UserService implements CreateUserUseCase, GetUserUseCase {
    private final UserRepositoryPort users;

    @Override
    public User create(CreateUserCommand command) {
        User user = User.builder().email(command.email()).name(command.name()).lastName(command.lastName()).build();
        if (users.existsByEmail(user.getEmail())) throw new DomainConflictException("El correo ya está registrado");
        return users.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long userId) {
        return users.findById(userId).orElseThrow(() -> new ResourceNotFoundException("el usuario", userId));
    }
}

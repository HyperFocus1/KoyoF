package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.domain.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {
    public User toDomain(UserJpaEntity entity) {
        return User.builder().id(entity.getId())
                .email(entity.getEmail())
                .name(entity.getName())
                .lastName(entity.getLastName())
                .password(entity.getPasswordHash())
                .build();
    }
    public UserJpaEntity toJpaEntity(User model) {
        return UserJpaEntity.builder().id(model.getId())
                .email(model.getEmail())
                .name(model.getName())
                .lastName(model.getLastName())
                .passwordHash(model.getPassword())
                .build();
    }
}

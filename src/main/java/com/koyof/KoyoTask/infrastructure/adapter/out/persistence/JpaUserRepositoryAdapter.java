package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import com.koyof.KoyoTask.application.port.in.GetUserUseCase;
import com.koyof.KoyoTask.application.port.out.UserRepositoryPort;
import com.koyof.KoyoTask.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaUserRepositoryAdapter implements UserRepositoryPort {
    private final SpringDataUserRepository repository;
    private final UserPersistenceMapper mapper;


    @Override
    public User save(User model) {
        UserJpaEntity entity = mapper.toJpaEntity(model);

        return mapper.toDomain(repository.save(entity));
    }
    @Override
    public Optional<User> findById(Long id) { return repository.findById(id).map(mapper::toDomain); }
    @Override public boolean existsByEmail(String email) { return repository.existsByEmail(email); }

    @Override
    public Optional<User> findByEmail(String email) {
            return repository.findByEmail(email).map(mapper::toDomain);
    }
}

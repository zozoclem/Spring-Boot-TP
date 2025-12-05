package com.ynov.tp.infrastructure.driven.jpa;

import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.model.User;
import com.ynov.tp.domain.model.User.Login;
import com.ynov.tp.domain.model.User.Password;
import com.ynov.tp.domain.model.User.UserId;
import com.ynov.tp.domain.port.driven.UserRepository;
import com.ynov.tp.infrastructure.driven.jpa.entity.UserEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaUserRepository implements UserRepository {

    private final JpaUserSpringRepository springRepository;

    public JpaUserRepository(JpaUserSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public User save(User user) {
        UserEntity entity = toEntity(user);
        UserEntity saved = springRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<User> findByLogin(Login login) {
        return springRepository.findByLogin(login.value())
                .map(JpaUserRepository::toDomain);
    }

    private static UserEntity toEntity(User user) {
        return new UserEntity(
                user.id().value(),
                user.login().value(),
                user.password().value(),
                user.clientId().value()
        );
    }

    private static User toDomain(UserEntity entity) {
        return new User(
                new UserId(entity.getId()),
                new Login(entity.getLogin()),
                new Password(entity.getPassword()),
                new ClientId(entity.getClientId())
        );
    }
}

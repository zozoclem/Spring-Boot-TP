package com.ynov.tp.domain.port.driven;

import com.ynov.tp.domain.model.User;
import com.ynov.tp.domain.model.User.Login;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findByLogin(Login login);
}
